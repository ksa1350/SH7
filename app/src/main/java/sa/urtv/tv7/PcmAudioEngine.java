package sa.urtv.tv7;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.MediaCodec;
import android.media.MediaFormat;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.PushbackInputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicInteger;

public class PcmAudioEngine {

    private static final String TAG = "UrTV7Audio";

    public static final int SFX_NEXT = 1;
    public static final int SFX_BUZZ = 2;
    public static final int SFX_WIN = 3;
    public static final int SFX_IQAMA = 4;
    public static final int SFX_PRE_ADHAN = 5;

    public interface Callback {
        void onStarted();
        void onCompleted();
        void onError(String reason);
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicInteger SESSION = new AtomicInteger(0);
    private static volatile InputStream activeInput;
    private static volatile HttpURLConnection activeConn;
    private static volatile boolean playingNow = false;
    private static volatile int activeStationIdx = -1;
    private static volatile String activeTitle = "";

    public static void setActiveMeta(int idx, String title) {
        activeStationIdx = idx;
        activeTitle = title == null ? "" : title;
    }

    public static int getActiveStationIdx() {
        return playingNow ? activeStationIdx : -1;
    }

    public static String getActiveTitle() {
        return playingNow ? activeTitle : "";
    }

    private static final int[] BITRATES_V1_L3 = {0, 32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320, 0};
    private static final int[] BITRATES_V2_L3 = {0, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160, 0};
    private static final int[] BITRATES_V1_L2 = {0, 32, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320, 384, 0};
    private static final int[] SR_BASE = {44100, 48000, 32000};

    public static boolean isPlaying() {
        return playingNow;
    }

    public static void stop() {
        playingNow = false;
        activeStationIdx = -1;
        activeTitle = "";
        SESSION.incrementAndGet();
        closeActiveNetwork();
    }

    private static void closeActiveNetwork() {
        InputStream in = activeInput;
        activeInput = null;
        if (in != null) {
            try { in.close(); } catch (Exception ignored) { }
        }
        HttpURLConnection c = activeConn;
        activeConn = null;
        if (c != null) {
            try { c.disconnect(); } catch (Exception ignored) { }
        }
    }

    public static void playRawMp3(Context ctx, int rawResId, Callback cb) {
        playRawMp3(ctx, rawResId, 100, cb);
    }

    public static void playRawMp3(Context ctx, int rawResId, int volPercent, Callback cb) {
        final int seq = SESSION.incrementAndGet();
        closeActiveNetwork();
        Context appCtx = ctx.getApplicationContext();
        playingNow = true;
        final float gain = Math.max(0.15f, Math.min(1.0f, volPercent / 100.0f));
        new Thread(() -> {
            try {
                requestFocus(appCtx);
                InputStream raw = appCtx.getResources().openRawResource(rawResId);
                activeInput = raw;
                decodeAndPlay(raw, seq, gain, cb);
            } catch (Throwable t) {
                Log.e(TAG, "playRawMp3 failed", t);
                notifyError(seq, cb, t.getMessage());
            } finally {
                if (seq == SESSION.get()) {
                    playingNow = false;
                    activeStationIdx = -1;
                    activeTitle = "";
                    abandonFocus(appCtx);
                }
            }
        }, "urtv7-mp3-raw").start();
    }

    public static void playUrlMp3(Context ctx, String urlStr, Callback cb) {
        playUrlMp3(ctx, urlStr, false, cb);
    }

    public static void playUrlMp3(Context ctx, String urlStr, boolean autoReconnect, Callback cb) {
        final int seq = SESSION.incrementAndGet();
        closeActiveNetwork();
        Context appCtx = ctx.getApplicationContext();
        playingNow = true;
        new Thread(() -> {
            final boolean[] startedNotified = {false};
            Callback wrappedCb = new Callback() {
                @Override
                public void onStarted() {
                    if (!startedNotified[0]) {
                        startedNotified[0] = true;
                        if (cb != null && seq == SESSION.get()) MAIN.post(cb::onStarted);
                    }
                }
                @Override public void onCompleted() { }
                @Override public void onError(String reason) { }
            };
            String lastErr = null;
            int maxAttempts = autoReconnect ? 12 : 1;
            try {
                requestFocus(appCtx);
                for (int attempt = 0; attempt < maxAttempts && seq == SESSION.get(); attempt++) {
                    if (attempt > 0) {
                        try { Thread.sleep(500); } catch (InterruptedException ignored) { break; }
                        if (seq != SESSION.get()) break;
                    }
                    try {
                        InputStream net = openFollowRedirects(urlStr, seq);
                        activeInput = net;
                        decodeAndPlay(net, seq, 1.0f, wrappedCb);
                        lastErr = null;
                        if (!autoReconnect) break;
                    } catch (Throwable t) {
                        Log.e(TAG, "playUrlMp3 attempt " + attempt + " failed: " + urlStr, t);
                        lastErr = t.getMessage();
                    } finally {
                        closeActiveNetwork();
                    }
                }
                if (seq == SESSION.get()) {
                    if (lastErr != null && (!autoReconnect || !startedNotified[0])) {
                        notifyError(seq, cb, lastErr);
                    } else if (lastErr != null) {
                        notifyError(seq, cb, lastErr);
                    } else {
                        notifyCompleted(seq, cb);
                    }
                }
            } finally {
                if (seq == SESSION.get()) {
                    playingNow = false;
                    activeStationIdx = -1;
                    activeTitle = "";
                    closeActiveNetwork();
                    abandonFocus(appCtx);
                }
            }
        }, "urtv7-mp3-url").start();
    }

    public static void playSfx(Context ctx, int type) {
        Context appCtx = ctx.getApplicationContext();
        new Thread(() -> {
            AudioTrack track = null;
            try {
                int sr = 48000;
                double[] freqs;
                int noteMs;
                if (type == SFX_BUZZ) {
                    freqs = new double[]{523.25, 659.25, 783.99};
                    noteMs = 95;
                } else if (type == SFX_WIN) {
                    freqs = new double[]{523.25, 659.25, 783.99, 1046.50};
                    noteMs = 150;
                } else if (type == SFX_IQAMA) {
                    freqs = new double[]{440.0, 554.37, 659.25, 880.0};
                    noteMs = 260;
                } else if (type == SFX_PRE_ADHAN) {
                    freqs = new double[]{523.25, 659.25, 783.99};
                    noteMs = 210;
                } else {
                    freqs = new double[]{587.33, 880.0};
                    noteMs = 80;
                }

                int samplesPerNote = (sr * noteMs) / 1000;
                int totalSamples = samplesPerNote * freqs.length;
                short[] pcm = new short[totalSamples * 2];

                for (int n = 0; n < freqs.length; n++) {
                    double f = freqs[n];
                    for (int i = 0; i < samplesPerNote; i++) {
                        double t = (double) i / sr;
                        double env = Math.min(1.0, i / 300.0) * Math.exp(-3.0 * i / samplesPerNote);
                        double wave = Math.sin(2.0 * Math.PI * f * t) + 0.20 * Math.sin(4.0 * Math.PI * f * t);
                        short val = (short) Math.max(-30000, Math.min(30000, wave * env * 13000.0));
                        int idx = (n * samplesPerNote + i) * 2;
                        pcm[idx] = val;
                        pcm[idx + 1] = val;
                    }
                }

                int byteCount = pcm.length * 2;
                AudioAttributes attrs = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build();
                AudioFormat fmt = new AudioFormat.Builder()
                        .setSampleRate(sr)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .build();
                track = new AudioTrack(attrs, fmt, Math.max(byteCount, 8192), AudioTrack.MODE_STATIC, AudioManager.AUDIO_SESSION_ID_GENERATE);
                track.write(pcm, 0, pcm.length);
                track.play();
                Thread.sleep((long) freqs.length * noteMs + 140L);
            } catch (Throwable ignored) {
            } finally {
                if (track != null) {
                    try { track.stop(); } catch (Exception ignored) { }
                    try { track.release(); } catch (Exception ignored) { }
                }
            }
        }, "urtv7-sfx").start();
    }

    private static void requestFocus(Context ctx) {
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
            }
        } catch (Exception ignored) { }
    }

    private static void abandonFocus(Context ctx) {
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) am.abandonAudioFocus(null);
        } catch (Exception ignored) { }
    }

    private static InputStream openFollowRedirects(String urlStr, int seq) throws IOException {
        String current = urlStr;
        for (int hop = 0; hop < 5; hop++) {
            if (seq != SESSION.get()) throw new IOException("cancelled");
            HttpURLConnection conn = (HttpURLConnection) new URL(current).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(22000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setRequestProperty("Icy-MetaData", "0");
            activeConn = conn;
            int code;
            try {
                code = conn.getResponseCode();
            } catch (javax.net.ssl.SSLHandshakeException sslEx) {
                conn.disconnect();
                HttpURLConnection retry = (HttpURLConnection) new URL(current).openConnection();
                retry.setInstanceFollowRedirects(false);
                retry.setConnectTimeout(8000);
                retry.setReadTimeout(22000);
                retry.setRequestProperty("User-Agent", "Mozilla/5.0");
                retry.setRequestProperty("Icy-MetaData", "0");
                if (retry instanceof javax.net.ssl.HttpsURLConnection) {
                    try {
                        javax.net.ssl.TrustManager[] tm = new javax.net.ssl.TrustManager[]{
                                new javax.net.ssl.X509TrustManager() {
                                    @Override public void checkClientTrusted(java.security.cert.X509Certificate[] c, String a) { }
                                    @Override public void checkServerTrusted(java.security.cert.X509Certificate[] c, String a) { }
                                    @Override public java.security.cert.X509Certificate[] getAcceptedIssuers() { return new java.security.cert.X509Certificate[0]; }
                                }
                        };
                        javax.net.ssl.SSLContext sc = javax.net.ssl.SSLContext.getInstance("TLS");
                        sc.init(null, tm, new java.security.SecureRandom());
                        ((javax.net.ssl.HttpsURLConnection) retry).setSSLSocketFactory(sc.getSocketFactory());
                    } catch (Throwable ignored) { }
                }
                conn = retry;
                activeConn = conn;
                code = conn.getResponseCode();
            }
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.isEmpty()) throw new IOException("Empty redirect");
                current = new URL(new URL(current), loc).toString();
                continue;
            }
            if (code < 200 || code >= 300) {
                conn.disconnect();
                throw new IOException("HTTP " + code);
            }
            return conn.getInputStream();
        }
        throw new IOException("Too many redirects");
    }

    private static void decodeAndPlay(InputStream rawIn, int seq, float gain, Callback cb) throws Exception {
        PushbackInputStream in = new PushbackInputStream(new BufferedInputStream(rawIn, 16384), 4096);
        skipId3Tags(in);

        MediaCodec codec = null;
        AudioTrack track = null;
        boolean trackPlaying = false;
        boolean started = false;
        long ptsUs = 0;
        int curSr = 44100;
        int curCh = 2;

        byte[] frame = new byte[2048];
        int[] hdrInfo = new int[4];
        MediaCodec.BufferInfo bufInfo = new MediaCodec.BufferInfo();
        ByteArrayOutputStream preBuf = new ByteArrayOutputStream(40960);

        try {
            while (seq == SESSION.get()) {
                if (!readNextFrame(in, frame, hdrInfo, !started)) {
                    break;
                }
                int frameLen = hdrInfo[0];
                int frameSr = hdrInfo[1];
                int frameCh = hdrInfo[2];
                int frameSamples = hdrInfo[3];

                if (codec == null) {
                    curSr = frameSr;
                    curCh = frameCh;
                    try {
                        codec = MediaCodec.createByCodecName("OMX.google.mp3.decoder");
                    } catch (Throwable e) {
                        codec = MediaCodec.createDecoderByType("audio/mpeg");
                    }
                    MediaFormat fmt = MediaFormat.createAudioFormat("audio/mpeg", curSr, curCh);
                    codec.configure(fmt, null, null, 0);
                    codec.start();
                }

                int inIdx = codec.dequeueInputBuffer(20000);
                if (inIdx >= 0) {
                    ByteBuffer inBuf = codec.getInputBuffer(inIdx);
                    if (inBuf != null) {
                        inBuf.clear();
                        inBuf.put(frame, 0, frameLen);
                        codec.queueInputBuffer(inIdx, 0, frameLen, ptsUs, 0);
                        ptsUs += (frameSamples * 1000000L) / Math.max(8000, frameSr);
                    }
                }

                while (seq == SESSION.get()) {
                    int outIdx = codec.dequeueOutputBuffer(bufInfo, 2000);
                    if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        MediaFormat outFmt = codec.getOutputFormat();
                        if (outFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                            curSr = outFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE);
                        }
                        if (outFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                            curCh = outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
                        }
                        if (track != null) {
                            try { track.stop(); track.release(); } catch (Exception ignored) { }
                            track = null;
                            trackPlaying = false;
                            preBuf.reset();
                        }
                        track = createAudioTrack(curSr, curCh, gain);
                    } else if (outIdx >= 0) {
                        if (track == null) {
                            track = createAudioTrack(curSr, curCh, gain);
                        }
                        ByteBuffer outBuf = codec.getOutputBuffer(outIdx);
                        if (outBuf != null && bufInfo.size > 0) {
                            byte[] pcm = new byte[bufInfo.size];
                            outBuf.position(bufInfo.offset);
                            outBuf.get(pcm);

                            if (!trackPlaying) {
                                preBuf.write(pcm, 0, pcm.length);
                                if (preBuf.size() >= 16384) {
                                    byte[] initial = preBuf.toByteArray();
                                    preBuf.reset();
                                    track.play();
                                    trackPlaying = true;
                                    track.write(initial, 0, initial.length);
                                    if (!started) {
                                        started = true;
                                        notifyStarted(seq, cb);
                                    }
                                }
                            } else {
                                track.write(pcm, 0, pcm.length);
                            }
                        }
                        codec.releaseOutputBuffer(outIdx, false);
                    } else {
                        break;
                    }
                }
            }

            if (seq == SESSION.get() && track != null && !trackPlaying && preBuf.size() > 0) {
                byte[] initial = preBuf.toByteArray();
                track.play();
                trackPlaying = true;
                track.write(initial, 0, initial.length);
                if (!started) {
                    started = true;
                    notifyStarted(seq, cb);
                }
            }

            if (seq == SESSION.get()) {
                notifyCompleted(seq, cb);
            }
        } finally {
            if (track != null) {
                try { track.stop(); } catch (Exception ignored) { }
                try { track.release(); } catch (Exception ignored) { }
            }
            if (codec != null) {
                try { codec.stop(); } catch (Exception ignored) { }
                try { codec.release(); } catch (Exception ignored) { }
            }
            try { in.close(); } catch (Exception ignored) { }
        }
    }

    private static AudioTrack createAudioTrack(int sr, int ch, float gain) {
        int chMask = (ch <= 1) ? AudioFormat.CHANNEL_OUT_MONO : AudioFormat.CHANNEL_OUT_STEREO;
        int minBuf = AudioTrack.getMinBufferSize(sr, chMask, AudioFormat.ENCODING_PCM_16BIT);
        int bufSize = Math.max(minBuf * 4, 65536);
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build();
        AudioFormat fmt = new AudioFormat.Builder()
                .setSampleRate(sr)
                .setChannelMask(chMask)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .build();
        AudioTrack t = new AudioTrack(attrs, fmt, bufSize, AudioTrack.MODE_STREAM, AudioManager.AUDIO_SESSION_ID_GENERATE);
        t.setVolume(gain);
        Log.i(TAG, "AudioTrack created sr=" + sr + " ch=" + ch + " buf=" + bufSize + " gain=" + gain);
        return t;
    }

    private static void skipId3Tags(PushbackInputStream in) throws IOException {
        byte[] hdr = new byte[10];
        while (true) {
            int n = readUpTo(in, hdr, 0, 10);
            if (n < 10) {
                if (n > 0) in.unread(hdr, 0, n);
                return;
            }
            if (hdr[0] == 'I' && hdr[1] == 'D' && hdr[2] == '3') {
                int sz = ((hdr[6] & 0x7F) << 21) | ((hdr[7] & 0x7F) << 14)
                        | ((hdr[8] & 0x7F) << 7) | (hdr[9] & 0x7F);
                skipExact(in, sz);
            } else {
                in.unread(hdr, 0, 10);
                return;
            }
        }
    }

    private static boolean readNextFrame(PushbackInputStream in, byte[] out, int[] info, boolean verifySecond) throws IOException {
        int b0 = in.read();
        while (b0 != -1) {
            if (b0 == 'I') {
                int c1 = in.read();
                int c2 = (c1 == 'D') ? in.read() : -1;
                if (c1 == 'D' && c2 == '3') {
                    in.unread(new byte[]{'I', 'D', '3'});
                    skipId3Tags(in);
                    b0 = in.read();
                    continue;
                }
                if (c2 != -1) in.unread(c2);
                if (c1 != -1) in.unread(c1);
            }
            if (b0 == 0xFF) {
                int b1 = in.read();
                if (b1 == -1) return false;
                if ((b1 & 0xE0) == 0xE0) {
                    int b2 = in.read();
                    int b3 = in.read();
                    if (b2 == -1 || b3 == -1) return false;
                    if (parseHeader(b0, b1, b2, b3, info)) {
                        int frameLen = info[0];
                        out[0] = (byte) b0;
                        out[1] = (byte) b1;
                        out[2] = (byte) b2;
                        out[3] = (byte) b3;
                        if (!readFully(in, out, 4, frameLen - 4)) return false;

                        if (verifySecond) {
                            byte[] nextHdr = new byte[4];
                            int r = readUpTo(in, nextHdr, 0, 4);
                            if (r == 4) {
                                in.unread(nextHdr, 0, 4);
                                int[] dummy = new int[4];
                                if (!parseHeader(nextHdr[0] & 0xFF, nextHdr[1] & 0xFF, nextHdr[2] & 0xFF, nextHdr[3] & 0xFF, dummy)) {
                                    in.unread(out, 1, frameLen - 1);
                                    b0 = in.read();
                                    continue;
                                }
                            }
                        }
                        return true;
                    }
                    byte[] back = new byte[]{(byte) b1, (byte) b2, (byte) b3};
                    in.unread(back);
                } else {
                    in.unread(b1);
                }
            }
            b0 = in.read();
        }
        return false;
    }

    private static boolean parseHeader(int b0, int b1, int b2, int b3, int[] info) {
        if (b0 != 0xFF || (b1 & 0xE0) != 0xE0) return false;
        int ver = (b1 >> 3) & 0x03;
        int layer = (b1 >> 1) & 0x03;
        int brIdx = (b2 >> 4) & 0x0F;
        int srIdx = (b2 >> 2) & 0x03;
        int pad = (b2 >> 1) & 0x01;
        int chMode = (b3 >> 6) & 0x03;

        if (ver == 1 || layer == 0 || brIdx == 0 || brIdx == 15 || srIdx == 3) return false;

        int br;
        if (ver == 3) {
            if (layer == 1) br = BITRATES_V1_L3[brIdx];
            else if (layer == 2) br = BITRATES_V1_L2[brIdx];
            else return false;
        } else {
            if (layer == 1) br = BITRATES_V2_L3[brIdx];
            else return false;
        }
        if (br == 0) return false;

        int sr = SR_BASE[srIdx];
        if (ver == 2) sr >>= 1;
        else if (ver == 0) sr >>= 2;

        int samplesPerFrame = (ver == 3 || layer == 2) ? 1152 : 576;
        int coef = (ver == 3 || layer == 2) ? 144 : 72;
        int frameLen = (coef * br * 1000) / sr + pad;
        if (frameLen < 21 || frameLen > 1900) return false;

        info[0] = frameLen;
        info[1] = sr;
        info[2] = (chMode == 3) ? 1 : 2;
        info[3] = samplesPerFrame;
        return true;
    }

    private static void skipExact(InputStream in, long n) throws IOException {
        long rem = n;
        while (rem > 0) {
            long s = in.skip(rem);
            if (s <= 0) {
                if (in.read() == -1) throw new EOFException();
                rem--;
            } else {
                rem -= s;
            }
        }
    }

    private static int readUpTo(InputStream in, byte[] buf, int off, int len) throws IOException {
        int tot = 0;
        while (tot < len) {
            int n = in.read(buf, off + tot, len - tot);
            if (n < 0) break;
            tot += n;
        }
        return tot;
    }

    private static boolean readFully(InputStream in, byte[] buf, int off, int len) throws IOException {
        return readUpTo(in, buf, off, len) == len;
    }

    private static void notifyStarted(int seq, Callback cb) {
        if (cb != null && seq == SESSION.get()) MAIN.post(cb::onStarted);
    }

    private static void notifyCompleted(int seq, Callback cb) {
        if (cb != null && seq == SESSION.get()) MAIN.post(cb::onCompleted);
    }

    private static void notifyError(int seq, Callback cb, String err) {
        if (cb != null && seq == SESSION.get()) MAIN.post(() -> cb.onError(err == null ? "audio error" : err));
    }
}
