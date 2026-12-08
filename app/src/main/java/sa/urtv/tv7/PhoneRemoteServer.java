package sa.urtv.tv7;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PhoneRemoteServer {

    public static final int PORT = 8765;
    private final Context ctx;
    private final Handler main = new Handler(Looper.getMainLooper());
    private ExecutorService pool;
    private ServerSocket server;
    private volatile boolean running;

    public PhoneRemoteServer(Context ctx) {
        this.ctx = ctx.getApplicationContext();
        GameRoom.initContext(this.ctx);
    }

    public static File wallpapersDir(Context c) {
        File d = new File(c.getFilesDir(), "wallpapers");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public static List<File> sortedWallpapers(Context c) {
        List<File> list = new ArrayList<>();
        File[] files = wallpapersDir(c).listFiles();
        if (files != null) {
            Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
            for (File f : files) {
                if (f != null && f.isFile() && f.length() > 64) {
                    list.add(f);
                }
            }
        }
        return list;
    }

    public static Bitmap decodeScaledBitmap(String path, int maxSide) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, o);
            if (o.outWidth <= 0 || o.outHeight <= 0) return null;
            int scale = 1;
            int largest = Math.max(o.outWidth, o.outHeight);
            while (largest / scale > maxSide) scale *= 2;
            o.inJustDecodeBounds = false;
            o.inSampleSize = scale;
            return BitmapFactory.decodeFile(path, o);
        } catch (Exception | OutOfMemoryError e) {
            return null;
        }
    }

    public void start() {
        if (running) return;
        running = true;
        pool = Executors.newFixedThreadPool(8);
        new Thread(() -> {
            try {
                server = new ServerSocket(PORT);
                while (running) {
                    Socket s = server.accept();
                    ExecutorService p = pool;
                    if (p != null && !p.isShutdown()) {
                        p.submit(() -> handle(s));
                    } else {
                        try { s.close(); } catch (Exception ignored) { }
                    }
                }
            } catch (Exception ignored) { }
        }, "urtv7-phone").start();
    }

    public void stop() {
        running = false;
        try { if (server != null) server.close(); } catch (Exception ignored) { }
        if (pool != null) {
            pool.shutdownNow();
            pool = null;
        }
    }

    private void handle(Socket s) {
        try (Socket sock = s) {
            sock.setSoTimeout(30000);
            InputStream rawIn = new BufferedInputStream(sock.getInputStream());
            String reqLine = readLine(rawIn);
            if (reqLine == null) return;
            String[] parts = reqLine.split(" ");
            String method = parts.length >= 1 ? parts[0] : "GET";
            String path = parts.length >= 2 ? parts[1] : "/";

            int contentLen = 0;
            boolean chunked = false;
            String hdr;
            while ((hdr = readLine(rawIn)) != null && !hdr.isEmpty()) {
                String lh = hdr.toLowerCase();
                if (lh.startsWith("content-length:")) {
                    try { contentLen = Integer.parseInt(hdr.substring(15).trim()); } catch (Exception ignored) { }
                } else if (lh.startsWith("transfer-encoding:") && lh.contains("chunked")) {
                    chunked = true;
                }
            }

            String body;
            String contentType = "text/html; charset=utf-8";

            if ("POST".equalsIgnoreCase(method) && path.startsWith("/api/upload")) {
                int maxBytes = 20 * 1024 * 1024;
                byte[] data = chunked
                        ? readChunkedBytes(rawIn, maxBytes)
                        : readBytes(rawIn, Math.min(Math.max(0, contentLen), maxBytes));
                boolean valid = false;
                if (data.length > 64) {
                    BitmapFactory.Options o = new BitmapFactory.Options();
                    o.inJustDecodeBounds = true;
                    BitmapFactory.decodeByteArray(data, 0, data.length, o);
                    valid = o.outWidth > 0 && o.outHeight > 0;
                }
                if (valid) {
                    File outFile = new File(wallpapersDir(ctx), "photo_" + System.currentTimeMillis() + ".jpg");
                    try (FileOutputStream fos = new FileOutputStream(outFile)) {
                        fos.write(data);
                    }
                    if (Prefs.getWallSource(ctx) == 1) {
                        Prefs.setWallSource(ctx, 0);
                    }
                    Prefs.bumpPhotoUpload(ctx);
                    main.post(() -> Toast.makeText(ctx, "تم حفظ وعرض صورتك على الشاشة ✅", Toast.LENGTH_LONG).show());
                    body = new JSONObject().put("ok", true).put("count", sortedWallpapers(ctx).size()).toString();
                } else {
                    body = new JSONObject().put("ok", false).put("err", data.length == 0 ? "empty" : "invalid_image").toString();
                }
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/api/clearphotos")) {
                File[] files = wallpapersDir(ctx).listFiles();
                if (files != null) for (File f : files) f.delete();
                Prefs.bumpPhotoUpload(ctx);
                body = "{\"ok\":true}";
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/api/backup")) {
                BackupHelper.saveBackupToDevice(ctx);
                body = BackupHelper.exportJson(ctx);
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/api/restore") && "POST".equalsIgnoreCase(method)) {
                byte[] data = chunked
                        ? readChunkedBytes(rawIn, 256 * 1024)
                        : readBytes(rawIn, Math.min(Math.max(0, contentLen), 256 * 1024));
                boolean ok = BackupHelper.importJson(ctx, new String(data, StandardCharsets.UTF_8));
                body = new JSONObject().put("ok", ok).toString();
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/api/checkupdate")) {
                AppUpdater.ReleaseInfo rel = AppUpdater.checkLatest();
                JSONObject uo = new JSONObject();
                uo.put("current", BuildConfig.VERSION_NAME);
                if (rel != null) {
                    uo.put("ok", true).put("latest", rel.cleanVersion).put("tag", rel.tag)
                            .put("updateAvailable", rel.updateAvailable).put("apkUrl", rel.apkUrl);
                } else {
                    uo.put("ok", false);
                }
                body = uo.toString();
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/api/doupdate")) {
                String apkUrl = extractParam(path, "url");
                if (apkUrl.isEmpty()) apkUrl = "https://github.com/ksa1350/SH7/releases/latest/download/SH7.apk";
                final String finalUrl = apkUrl;
                new Thread(() -> {
                    String res = AppUpdater.downloadAndInstall(ctx, finalUrl);
                    main.post(() -> Toast.makeText(ctx,
                            "OK_SILENT".equals(res) ? "✅ تم تحديث SH7 بنجاح!"
                                    : ("OK_INSTALLER".equals(res) ? "📦 اضغط تثبيت على التلفزيون لإكمال التحديث" : "⚠️ " + res),
                            Toast.LENGTH_LONG).show());
                }).start();
                body = "{\"ok\":true}";
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/api/prefs")) {
                body = prefsJson();
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/api/setpref?")) {
                applyPref(extractParam(path, "k"), extractParam(path, "v"));
                body = prefsJson();
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/api/adhan?")) {
                String act = extractParam(path, "action");
                if ("stop".equals(act)) {
                    AdhanPlayer.stop();
                } else if ("iqama".equals(act)) {
                    AdhanPlayer.playIqama(ctx);
                } else {
                    AdhanPlayer.playAdhan(ctx);
                }
                body = new JSONObject().put("ok", true).put("playing", AdhanPlayer.isPlaying()).toString();
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/api/gamehost?")) {
                String cmd = extractParam(path, "cmd");
                String val = extractParam(path, "val");
                if ("pause".equals(cmd)) GameRoom.togglePause();
                else if ("reveal".equals(cmd)) GameRoom.revealCurrentRound();
                else if ("next".equals(cmd)) GameRoom.revealOrNextQuiz();
                else if ("finish".equals(cmd)) GameRoom.finishNow();
                else if ("judge_ok".equals(cmd)) GameRoom.judgeBuzzer(true);
                else if ("judge_bad".equals(cmd)) GameRoom.judgeBuzzer(false);
                else if ("clue_next".equals(cmd)) GameRoom.advanceGuessClueOrReveal();
                else if ("spy_turn".equals(cmd)) GameRoom.advanceSpyTurn();
                else if ("charades_win".equals(cmd)) GameRoom.awardCharadesWinner(val);
                else if ("cat".equals(cmd)) GameRoom.quizCategory = val;
                body = stateJson("", false);
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/api/charades_win?")) {
                String actor = extractParam(path, "name").trim();
                String winner = extractParam(path, "winner").trim();
                String res = "ignored";
                if ("charades".equals(GameRoom.mode) && !GameRoom.revealed && actor.equals(GameRoom.actorPlayer)) {
                    GameRoom.awardCharadesWinner(winner);
                    res = "ok";
                }
                body = new JSONObject().put("result", res).toString();
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/api/leave?")) {
                GameRoom.leave(extractParam(path, "name"));
                body = "{\"ok\":true}";
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/cmd?")) {
                executeCommand(extractParam(path, "a"), extractParam(path, "m"));
                body = "{\"ok\":true}";
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/play")) {
                body = buildPlayHtml();
            } else if (path.startsWith("/photos")) {
                body = buildPhotosHtml();
            } else if (path.startsWith("/api/join?")) {
                String jName = extractParam(path, "name").trim().replaceAll("\\s+", " ");
                if (jName.length() > 24) jName = jName.substring(0, 24).trim();
                boolean ok = GameRoom.join(jName);
                body = stateJson(jName, ok);
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/api/answer?")) {
                String name = extractParam(path, "name");
                int idx = 0;
                try { idx = Integer.parseInt(extractParam(path, "idx")); } catch (Exception ignored) { }
                String res = GameRoom.submitAnswer(name, idx);
                body = new JSONObject().put("result", res).toString();
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/api/vote?")) {
                String name = extractParam(path, "name");
                String target = extractParam(path, "target");
                String res = GameRoom.submitSpyVote(name, target);
                body = new JSONObject().put("result", res).toString();
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/api/five?")) {
                String name = extractParam(path, "name");
                String[] words = {
                        extractParam(path, "w0"),
                        extractParam(path, "w1"),
                        extractParam(path, "w2"),
                        extractParam(path, "w3"),
                        extractParam(path, "w4")
                };
                String res = GameRoom.submitFive(name, words);
                body = new JSONObject().put("result", res).toString();
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/api/guess?")) {
                String name = extractParam(path, "name");
                String text = extractParam(path, "text");
                String res = GameRoom.submitTextGuess(name, text);
                body = new JSONObject().put("result", res).toString();
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/api/setserver?")) {
                String url = extractParam(path, "url");
                Prefs.setCustomServerUrl(ctx, url);
                main.post(() -> Toast.makeText(ctx, url.isEmpty() ? "تم الرجوع للرابط التلقائي" : "تم ربط السيرفر العام ✅", Toast.LENGTH_LONG).show());
                body = new JSONObject().put("ok", true).put("base", Prefs.effectiveBaseUrl(ctx)).toString();
                contentType = "application/json; charset=utf-8";
            } else if (path.startsWith("/api/state")) {
                String sName = extractParam(path, "name").trim().replaceAll("\\s+", " ");
                body = stateJson(sName, !sName.isEmpty() && GameRoom.scores.containsKey(sName));
                contentType = "application/json; charset=utf-8";
            } else {
                body = buildControlCenterHtml();
            }

            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            OutputStream out = sock.getOutputStream();
            String headers = "HTTP/1.1 200 OK\r\n"
                    + "Content-Type: " + contentType + "\r\n"
                    + "Content-Length: " + bytes.length + "\r\n"
                    + "Cache-Control: no-store\r\n"
                    + "Connection: close\r\n\r\n";
            out.write(headers.getBytes(StandardCharsets.US_ASCII));
            out.write(bytes);
            out.flush();
        } catch (Exception ignored) { }
    }

    private void applyPref(String k, String v) {
        if (k == null || k.isEmpty()) return;
        int iv = 0;
        try { iv = Integer.parseInt(v); } catch (Exception ignored) { }
        boolean bv = "1".equals(v) || "true".equalsIgnoreCase(v);
        boolean prayerChanged = false;

        switch (k) {
            case "theme": Prefs.setThemeColor(ctx, Math.max(0, iv)); break;
            case "shape": Prefs.setCardShape(ctx, Math.max(0, iv)); break;
            case "trans": Prefs.setTransition(ctx, Math.max(0, iv)); break;
            case "source":
                Prefs.setWallSource(ctx, Math.max(0, iv));
                if (iv == 2 && !sortedWallpapers(ctx).isEmpty()) Prefs.bumpPhotoUpload(ctx);
                break;
            case "interval": Prefs.setWallIntervalSec(ctx, Math.max(5, iv)); break;
            case "dimmer": Prefs.setWallDimmer(ctx, Math.max(0, iv)); break;
            case "clock24": Prefs.set24h(ctx, bv); break;
            case "seconds": Prefs.setShowSeconds(ctx, bv); break;
            case "clockSize": Prefs.setClockSize(ctx, Math.max(0, iv)); break;
            case "markets": Prefs.setShowMarkets(ctx, bv); break;
            case "hadith": Prefs.setShowHadith(ctx, bv); break;
            case "club": Prefs.setShowClub(ctx, bv); break;
            case "clubTitle": Prefs.setClubTitle(ctx, v); break;
            case "phoneHint": Prefs.setShowPhoneHint(ctx, bv); break;
            case "adhan": Prefs.setAdhanSound(ctx, bv); prayerChanged = true; break;
            case "iqama": Prefs.setIqamaSound(ctx, bv); prayerChanged = true; break;
            case "city":
                Prefs.setCityIndex(ctx, Math.max(0, iv));
                prayerChanged = true;
                new Thread(() -> PrayerSyncHelper.syncFromRelayOrDirect(ctx)).start();
                break;
            case "voice": Prefs.setAdhanVoice(ctx, Math.max(0, iv)); break;
            case "vol": Prefs.setAdhanVolume(ctx, iv > 0 ? iv : 100); break;
            case "iqamaMode": Prefs.setIqamaMode(ctx, Math.max(0, iv)); prayerChanged = true; break;
            case "preAdhan": Prefs.setPreAdhanAlert(ctx, bv); break;
            case "ramadan": Prefs.setRamadanMode(ctx, bv); break;
            case "pauseMedia": Prefs.setPauseMediaOnAdhan(ctx, bv); break;
            case "staySec":
                Prefs.setQuizRevealStaySec(ctx, Math.max(0, iv));
                GameRoom.revealStaySetting = Math.max(0, iv);
                break;
            case "defPlayers": Prefs.setGameDefaultPlayers(ctx, Math.max(0, iv)); break;
            case "defRounds": Prefs.setGameDefaultRounds(ctx, Math.max(1, iv)); break;
            case "defTime": Prefs.setGameDefaultTime(ctx, Math.max(10, iv)); break;
            case "defSfx": Prefs.setGameDefaultSfx(ctx, bv); GameRoom.sfxEnabled = bv; break;
            case "groqKey": Prefs.setGroqApiKey(ctx, v); break;
            case "clubLiveUrl": Prefs.setClubLiveUrl(ctx, v); break;
        }
        if (prayerChanged) {
            AdhanScheduler.scheduleAll(ctx);
        }
    }

    private String prefsJson() {
        try {
            JSONObject o = new JSONObject();
            o.put("theme", Prefs.getThemeColor(ctx));
            o.put("shape", Prefs.getCardShape(ctx));
            o.put("trans", Prefs.getTransition(ctx));
            o.put("source", Prefs.getWallSource(ctx));
            o.put("interval", Prefs.getWallIntervalSec(ctx));
            o.put("dimmer", Prefs.getWallDimmer(ctx));
            o.put("clock24", Prefs.is24h(ctx));
            o.put("seconds", Prefs.isShowSeconds(ctx));
            o.put("clockSize", Prefs.getClockSize(ctx));
            o.put("markets", Prefs.showMarkets(ctx));
            o.put("hadith", Prefs.showHadith(ctx));
            o.put("club", Prefs.showClub(ctx));
            o.put("clubTitle", Prefs.getClubTitle(ctx));
            o.put("phoneHint", Prefs.showPhoneHint(ctx));

            o.put("city", Prefs.getCityIndex(ctx));
            o.put("cityName", SaudiCities.current(ctx).nameAr);
            o.put("adhan", Prefs.isAdhanSound(ctx));
            o.put("iqama", Prefs.isIqamaSound(ctx));
            o.put("voice", Prefs.getAdhanVoice(ctx));
            o.put("vol", Prefs.getAdhanVolume(ctx));
            o.put("iqamaMode", Prefs.getIqamaMode(ctx));
            o.put("preAdhan", Prefs.isPreAdhanAlert(ctx));
            o.put("ramadan", Prefs.isRamadanMode(ctx));
            o.put("pauseMedia", Prefs.isPauseMediaOnAdhan(ctx));
            o.put("adhanPlaying", AdhanPlayer.isPlaying());

            o.put("staySec", Prefs.getQuizRevealStaySec(ctx));
            o.put("defPlayers", Prefs.getGameDefaultPlayers(ctx));
            o.put("defRounds", Prefs.getGameDefaultRounds(ctx));
            o.put("defTime", Prefs.getGameDefaultTime(ctx));
            o.put("defSfx", Prefs.isGameDefaultSfx(ctx));

            File[] photos = wallpapersDir(ctx).listFiles();
            o.put("photoCount", photos == null ? 0 : photos.length);
            o.put("baseUrl", Prefs.effectiveBaseUrl(ctx));
            o.put("customUrl", Prefs.getCustomServerUrl(ctx));
            o.put("hasGroqKey", !Prefs.getGroqApiKey(ctx).isEmpty());
            o.put("clubLiveUrl", Prefs.getClubLiveUrl(ctx));
            o.put("gamePaused", GameRoom.paused);
            o.put("gameMode", GameRoom.mode);

            JSONArray sched = new JSONArray();
            for (String s : PrayerCalculator.getFormattedSchedule(ctx)) sched.put(s);
            o.put("prayers", sched);
            return o.toString();
        } catch (Exception e) {
            return "{}";
        }
    }

    private String readLine(InputStream in) throws Exception {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        int b;
        while ((b = in.read()) != -1) {
            if (b == '\n') break;
            if (b != '\r') buf.write(b);
            if (buf.size() > 8192) break;
        }
        if (b == -1 && buf.size() == 0) return null;
        return new String(buf.toByteArray(), StandardCharsets.UTF_8);
    }

    private byte[] readBytes(InputStream in, int len) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int rem = len;
        while (rem > 0) {
            int n = in.read(buf, 0, Math.min(buf.length, rem));
            if (n < 0) break;
            out.write(buf, 0, n);
            rem -= n;
        }
        return out.toByteArray();
    }

    private byte[] readChunkedBytes(InputStream in, int maxLen) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        while (out.size() < maxLen) {
            String line = readLine(in);
            if (line == null) break;
            int semi = line.indexOf(';');
            String hex = (semi >= 0 ? line.substring(0, semi) : line).trim();
            if (hex.isEmpty()) continue;
            int chunkLen = Integer.parseInt(hex, 16);
            if (chunkLen <= 0) {
                readLine(in);
                break;
            }
            byte[] part = readBytes(in, Math.min(chunkLen, maxLen - out.size()));
            out.write(part);
            readLine(in);
        }
        return out.toByteArray();
    }

    private String stateJson(String playerName, boolean joined) {
        try {
            GameRoom.tick();
            JSONObject o = new JSONObject();
            String cleanName = playerName == null ? "" : playerName.trim();
            o.put("joined", joined);
            o.put("maxPlayers", GameRoom.maxPlayers);
            o.put("playerCount", GameRoom.realPlayers().size());
            o.put("gameId", GameRoom.selectedGameId);
            o.put("mode", GameRoom.mode);
            o.put("subPhase", GameRoom.subPhase);
            o.put("title", GameRoom.gameTitle);
            o.put("round", GameRoom.round);
            o.put("maxRounds", GameRoom.maxRounds);
            o.put("timeLeft", GameRoom.timeLeftSec());
            o.put("revealLeft", GameRoom.revealTimeLeftSec());
            o.put("paused", GameRoom.paused);
            o.put("revealed", GameRoom.revealed);
            o.put("q", GameRoom.currentQ.q);
            o.put("correctIdx", GameRoom.revealed ? GameRoom.currentQ.ans : -1);
            o.put("correctText", GameRoom.revealed && GameRoom.currentQ.ans < GameRoom.currentQ.opts.length
                    ? GameRoom.currentQ.opts[GameRoom.currentQ.ans] : "");
            JSONArray opts = new JSONArray();
            for (String op : GameRoom.currentQ.opts) opts.put(op);
            o.put("opts", opts);
            o.put("answered", GameRoom.answered.containsKey(cleanName));
            o.put("myCorrect", Boolean.TRUE.equals(GameRoom.answeredCorrect.get(cleanName)));
            boolean showWinner = GameRoom.revealed || "buzzer".equals(GameRoom.mode);
            o.put("roundWinner", showWinner ? GameRoom.roundWinner : "");
            o.put("buzzWinner", "buzzer".equals(GameRoom.mode) ? GameRoom.roundWinner : "");
            o.put("buzzRank", GameRoom.buzzList.indexOf(cleanName) + 1);
            o.put("buzzEliminated", GameRoom.buzzerEliminated.contains(cleanName));
            o.put("buzzAnswer", "buzzer".equals(GameRoom.mode) && GameRoom.revealed ? GameRoom.buzzerAnswer : "");
            o.put("isSpy", cleanName.equals(GameRoom.spyPlayer));
            o.put("spyCategory", GameRoom.spyCategory);
            o.put("spyWord", cleanName.equals(GameRoom.spyPlayer) && !GameRoom.revealed ? "" : GameRoom.spyWord);
            o.put("spyPlayer", GameRoom.revealed ? GameRoom.spyPlayer : "");
            o.put("spyVoteSummary", GameRoom.revealed ? GameRoom.spyVoteSummary : "");
            o.put("spyVoteCount", GameRoom.spyVotes.size());
            o.put("voted", GameRoom.spyVotes.containsKey(cleanName));
            o.put("letter", GameRoom.letter);
            o.put("fiveDone", GameRoom.fiveSubmissions.containsKey(cleanName));
            o.put("fiveMine", GameRoom.revealed ? GameRoom.fiveSubmissions.getOrDefault(cleanName, "") : "");
            o.put("actor", GameRoom.actorPlayer);
            o.put("secretWord", ("charades".equals(GameRoom.mode) && cleanName.equals(GameRoom.actorPlayer)) || GameRoom.revealed ? GameRoom.secretWord : "");
            o.put("clueStep", GameRoom.clueStep);
            JSONArray gf = new JSONArray();
            for (String g : GameRoom.guessFeed) gf.put(g);
            o.put("guessFeed", gf);
            o.put("promptText", GameRoom.promptText);
            o.put("lastActivity", GameRoom.lastActivityMsg);

            JSONArray board = new JSONArray();
            for (Map.Entry<String, Integer> e : GameRoom.sortedLeaderboard()) {
                JSONObject p = new JSONObject();
                p.put("name", e.getKey());
                p.put("score", e.getValue());
                board.put(p);
            }
            o.put("board", board);
            return o.toString();
        } catch (Exception e) {
            return "{}";
        }
    }

    private String extractParam(String path, String key) {
        int q = path.indexOf('?');
        if (q < 0) return "";
        for (String pair : path.substring(q + 1).split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0 && pair.substring(0, eq).equals(key)) {
                try { return URLDecoder.decode(pair.substring(eq + 1), "UTF-8"); }
                catch (Exception e) { return ""; }
            }
        }
        return "";
    }

    private void executeCommand(String action, String msg) {
        main.post(() -> {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            switch (action) {
                case "home": HomeKeyAccessibilityService.goHome(ctx); break;
                case "back": HomeKeyAccessibilityService.performBack(); break;
                case "volup": if (am != null) am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI); break;
                case "voldown": if (am != null) am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI); break;
                case "mute": if (am != null) am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE, AudioManager.FLAG_SHOW_UI); break;
                case "youtube": launchPkg("org.smarttube.stable"); break;
                case "netflix": launchPkg("com.netflix.mediaclient"); break;
                case "quran": ctx.startActivity(new Intent(ctx, TilawahActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); break;
                case "games": ctx.startActivity(new Intent(ctx, GamesActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); break;
                case "settings": ctx.startActivity(new Intent(ctx, SettingsActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); break;
                case "nextwall": Prefs.bumpPhotoUpload(ctx); break;
                case "msg": if (!msg.isEmpty()) Toast.makeText(ctx, "رسالة: " + msg, Toast.LENGTH_LONG).show(); break;
            }
        });
    }

    private void launchPkg(String pkg) {
        PackageManager pm = ctx.getPackageManager();
        Intent i = pm.getLeanbackLaunchIntentForPackage(pkg);
        if (i == null) i = pm.getLaunchIntentForPackage(pkg);
        if (i != null) { i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); ctx.startActivity(i); }
    }

    private static String buildCityOptionsHtml() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < SaudiCities.CITIES.length; i++) {
            sb.append("<option value='").append(i).append("'>").append(SaudiCities.CITIES[i].nameAr).append("</option>");
        }
        return sb.toString();
    }

    private String buildControlCenterHtml() {
        return "<!DOCTYPE html><html lang='ar' dir='rtl'><head><meta charset='utf-8'>"
                + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
                + "<title>تحكم تلفزيونك الشامل</title>"
                + "<style>"
                + "body{font-family:system-ui,-apple-system,sans-serif;background:#070d18;color:#f8fafc;margin:0;padding:14px 14px 40px}"
                + ".wrap{max-width:480px;margin:0 auto}"
                + "h2{color:#fbbf24;text-align:center;margin:6px 0 4px;font-size:21px}"
                + ".sub{color:#94a3b8;text-align:center;font-size:12px;margin-bottom:14px}"
                + ".tabs{display:grid;grid-template-columns:repeat(4,1fr);gap:6px;margin-bottom:14px;background:#0e1729;padding:5px;border-radius:14px;border:1px solid #1e293b}"
                + ".tb{background:transparent;color:#94a3b8;border:none;border-radius:10px;padding:10px 4px;font-size:12px;font-weight:bold;cursor:pointer}"
                + ".tb.act{background:#1d4ed8;color:#fff}"
                + ".panel{display:none}.panel.act{display:block}"
                + ".card{background:#0f192b;border:1px solid #1e293b;border-radius:16px;padding:14px;margin-bottom:12px}"
                + ".ctitle{color:#38bdf8;font-weight:bold;font-size:14px;margin-bottom:10px}"
                + ".grid2{display:grid;grid-template-columns:1fr 1fr;gap:8px}"
                + ".grid3{display:grid;grid-template-columns:repeat(3,1fr);gap:8px}"
                + "button.btn,a.btn{display:block;text-align:center;text-decoration:none;background:#16233a;color:#fff;border:1px solid #2c3e5e;border-radius:12px;padding:12px 8px;font-size:14px;font-weight:bold;cursor:pointer;width:100%;box-sizing:border-box}"
                + ".btn.gold{background:#92400e;border-color:#f59e0b}.btn.green{background:#065f46;border-color:#10b981}.btn.red{background:#7f1d1d;border-color:#ef4444}.btn.blue{background:#1e3a8a;border-color:#3b82f6}"
                + ".row{display:flex;justify-content:space-between;align-items:center;padding:8px 0;border-bottom:1px solid #1e293b}"
                + ".row:last-child{border-bottom:none}"
                + "select,input[type=text]{background:#091120;color:#fff;border:1px solid #334155;border-radius:10px;padding:8px 10px;font-size:13px}"
                + ".tog{padding:7px 14px;border-radius:20px;border:none;font-weight:bold;cursor:pointer;font-size:12px}"
                + ".tog.on{background:#10b981;color:#052e16}.tog.off{background:#334155;color:#cbd5e1}"
                + ".swatches{display:grid;grid-template-columns:repeat(2,1fr);gap:8px}"
                + ".sw{padding:10px 6px;border-radius:12px;border:2px solid #334155;font-size:12px;font-weight:bold;cursor:pointer;color:#fff}"
                + ".sw.act{border-color:#fbbf24;box-shadow:0 0 10px #fbbf2466}"
                + ".sched{font-size:12px;color:#cbd5e1;line-height:1.8}"
                + "#toast{position:fixed;bottom:16px;left:50%;transform:translateX(-50%);background:#065f46;color:#fff;border:1px solid #34d399;padding:8px 18px;border-radius:20px;font-size:13px;font-weight:bold;opacity:0;transition:opacity .25s;pointer-events:none;z-index:99}"
                + "</style></head><body><div id='toast'></div><div class='wrap'>"
                + "<h2>📱 تحكم تلفزيونك الشامل</h2>"
                + "<div class='sub'>كل تغيير هنا يطبّق مباشرة على شاشة التلفزيون خلال ثانية</div>"
                + "<div class='tabs'>"
                + "<button class='tb act' onclick='sw(0,this)'>🎛️ الريموت</button>"
                + "<button class='tb' onclick='sw(1,this)'>🎨 المظهر</button>"
                + "<button class='tb' onclick='sw(2,this)'>🕌 الأذان</button>"
                + "<button class='tb' onclick='sw(3,this)'>🎮 الألعاب</button>"
                + "</div>"

                // TAB 0: REMOTE
                + "<div id='p0' class='panel act'>"
                + "<div class='card'><div class='grid2'>"
                + "<a class='btn gold' style='grid-column:span 2' href='/play'>🎮 دخول ألعاب الجوال الجماعية (/play)</a>"
                + "<button class='btn' onclick=\"cmd('home')\">🏠 الرئيسية</button>"
                + "<button class='btn' onclick=\"cmd('back')\">↩️ رجوع</button>"
                + "<button class='btn' onclick=\"cmd('volup')\">🔊 رفع الصوت</button>"
                + "<button class='btn' onclick=\"cmd('voldown')\">🔉 خفض الصوت</button>"
                + "<button class='btn' onclick=\"cmd('youtube')\">▶️ يوتيوب</button>"
                + "<button class='btn' onclick=\"cmd('netflix')\">🎬 نتفليكس</button>"
                + "<button class='btn' onclick=\"cmd('quran')\">📖 التلاوة</button>"
                + "<button class='btn' onclick=\"cmd('games')\">🕹️ الألعاب</button>"
                + "<button class='btn' onclick=\"cmd('settings')\">⚙️ الإعدادات</button>"
                + "<button class='btn red' onclick=\"cmd('mute')\">🔇 كتم الصوت</button>"
                + "</div></div>"
                + "<div class='card'><div class='ctitle'>💬 إرسال رسالة لشاشة التلفزيون</div>"
                + "<input type='text' id='msg' style='width:100%;box-sizing:border-box' placeholder='اكتب رسالتك هنا...'>"
                + "<button class='btn blue' style='margin-top:8px' onclick='sendMsg()'>إرسال للشاشة</button></div>"
                + "</div>"

                // TAB 1: APPEARANCE & WALLPAPERS
                + "<div id='p1' class='panel'>"
                + "<div class='card'><div class='ctitle'>🎨 لون وثيم الواجهة</div><div class='swatches' id='themes'></div></div>"
                + "<div class='card'><div class='ctitle'>💠 شكل البطاقات والتطبيقات</div><div class='grid2' id='shapes'></div></div>"
                + "<div class='card'><div class='ctitle'>🕰️ الساعة والخلفيات</div>"
                + "<div class='row'><span>نظام الساعة 24 ساعة</span><button id='t_c24' class='tog' onclick=\"tog('clock24')\"></button></div>"
                + "<div class='row'><span>إظهار الثواني</span><button id='t_sec' class='tog' onclick=\"tog('seconds')\"></button></div>"
                + "<div class='row'><span>حجم الساعة</span><select id='s_csz' onchange=\"setp('clockSize',this.value)\"><option value='0'>كبير</option><option value='1'>متوسط</option><option value='2'>مدمج</option></select></div>"
                + "<div class='row'><span>حركة انتقال الخلفية</span><select id='s_tr' onchange=\"setp('trans',this.value)\"><option value='0'>تلاشي ناعم</option><option value='1'>انزلاق</option><option value='2'>تكبير سينمائي</option><option value='3'>ثابت</option></select></div>"
                + "<div class='row'><span>مصدر الخلفيات</span><select id='s_src' onchange=\"setp('source',this.value)\"><option value='0'>الكل (تراث+صورك)</option><option value='1'>السعودية فقط</option><option value='2'>صورك فقط</option></select></div>"
                + "<div class='row'><span>إعتام الخلفية</span><select id='s_dim' onchange=\"setp('dimmer',this.value)\"><option value='0'>فاتح</option><option value='1'>متوازن</option><option value='2'>داكن</option></select></div>"
                + "<div class='row'><span>سرعة التبديل (ث)</span><select id='s_int' onchange=\"setp('interval',this.value)\"><option value='10'>10 ث</option><option value='15'>15 ث</option><option value='20'>20 ث</option><option value='30'>30 ث</option><option value='60'>60 ث</option></select></div>"
                + "<div class='row'><span>بطاقة الحديث</span><button id='t_had' class='tog' onclick=\"tog('hadith')\"></button></div>"
                + "<div class='row'><span>الطقس والعملات</span><button id='t_mkt' class='tog' onclick=\"tog('markets')\"></button></div>"
                + "<div class='row'><span>بطاقة النادي</span><button id='t_clb' class='tog' onclick=\"tog('club')\"></button></div>"
                + "</div>"
                + "<div class='card'><div class='ctitle'>🖼️ صورك للخلفية (<span id='pcnt'>0</span> صورة)</div>"
                + "<input id='fup' type='file' accept='image/*' multiple style='width:100%;margin-bottom:8px'>"
                + "<div class='grid2'><button class='btn green' onclick='upPhotos()'>📤 رفع الصور</button><button class='btn red' onclick='clrPhotos()'>🗑️ مسح الصور</button></div>"
                + "<div id='upst' style='font-size:12px;color:#fbbf24;margin-top:6px'></div></div>"
                + "</div>"

                // TAB 2: ADHAN & PRAYER
                + "<div id='p2' class='panel'>"
                + "<div class='card'><div class='ctitle'>🕌 التحكم الفوري بالأذان والمؤذن</div>"
                + "<div class='grid3' style='margin-bottom:10px'>"
                + "<button class='btn green' onclick=\"adhanAct('play')\">▶️ تجربة الأذان</button>"
                + "<button class='btn gold' onclick=\"adhanAct('iqama')\">🕌 تجربة الإقامة</button>"
                + "<button class='btn red' onclick=\"adhanAct('stop')\">⏹️ إيقاف</button></div>"
                + "<div class='row'><span>📍 المدينة (مواقيت السعودية)</span><select id='s_city' onchange=\"setp('city',this.value)\">"
                + buildCityOptionsHtml() + "</select></div>"
                + "<div class='row'><span>المؤذن</span><select id='s_voc' onchange=\"setp('voice',this.value)\"><option value='0'>الحرم (رمضان سعد)</option><option value='1'>الحرم (نايف فيده)</option><option value='2'>الشيخ ناصر القطامي</option></select></div>"
                + "<div class='row'><span>مستوى صوت الأذان</span><select id='s_vol' onchange=\"setp('vol',this.value)\"><option value='50'>50%</option><option value='75'>75%</option><option value='90'>90%</option><option value='100'>100%</option></select></div>"
                + "<div class='row'><span>الأذان التلقائي</span><button id='t_adh' class='tog' onclick=\"tog('adhan')\"></button></div>"
                + "<div class='row'><span>صوت الإقامة</span><button id='t_iqm' class='tog' onclick=\"tog('iqama')\"></button></div>"
                + "<div class='row'><span>فارق الإقامة</span><select id='s_iqm' onchange=\"setp('iqamaMode',this.value)\"><option value='0'>القياسي</option><option value='1'>10 د</option><option value='2'>15 د</option><option value='3'>20 د</option></select></div>"
                + "<div class='row'><span>تنبيه قبل الأذان 5 د</span><button id='t_pre' class='tog' onclick=\"tog('preAdhan')\"></button></div>"
                + "<div class='row'><span>وضع رمضان (الإفطار/الإمساك)</span><button id='t_ram' class='tog' onclick=\"tog('ramadan')\"></button></div>"
                + "<div class='row'><span>كتم اليوتيوب وقت الأذان</span><button id='t_pm' class='tog' onclick=\"tog('pauseMedia')\"></button></div>"
                + "</div>"
                + "<div class='card'><div class='ctitle'>📅 مواقيت جدة اليوم</div><div id='psched' class='sched'></div></div>"
                + "</div>"

                // TAB 3: GAMES HOST & SERVER
                + "<div id='p3' class='panel'>"
                + "<div class='card'><div class='ctitle'>🕹️ تحكم المضيف باللعبة الحالية</div>"
                + "<div class='grid2'>"
                + "<button id='btnPauseHost' class='btn gold' onclick=\"ghost('pause')\">⏸️ إيقاف / استئناف</button>"
                + "<button class='btn blue' onclick=\"ghost('next')\">⏭️ كشف / التالي</button>"
                + "<button class='btn red' style='grid-column:span 2' onclick=\"ghost('finish')\">🏆 إنهاء وإعلان الفائز</button>"
                + "</div></div>"
                + "<div class='card'><div class='ctitle'>⚙️ إعدادات الألعاب الافتراضية</div>"
                + "<div class='row'><span>الانتقال بعد كشف الإجابة</span><select id='s_stay' onchange=\"setp('staySec',this.value)\"><option value='3'>3 ثوانٍ</option><option value='5'>5 ثوانٍ</option><option value='8'>8 ثوانٍ</option><option value='0'>يدوي بالريموت</option></select></div>"
                + "<div class='row'><span>وقت السؤال (ث)</span><select id='s_gtm' onchange=\"setp('defTime',this.value)\"><option value='15'>15 ث</option><option value='20'>20 ث</option><option value='30'>30 ث</option><option value='45'>45 ث</option></select></div>"
                + "<div class='row'><span>المؤثرات الصوتية</span><button id='t_gsfx' class='tog' onclick=\"tog('defSfx')\"></button></div>"
                + "</div>"
                + "<div class='card'><div class='ctitle'>🤖 الذكاء الاصطناعي (Groq API) وبث النادي</div>"
                + "<div id='aist' style='font-size:12px;color:#34d399;margin-bottom:6px'></div>"
                + "<input type='text' id='gkey' style='width:100%;box-sizing:border-box;margin-bottom:8px' placeholder='gsk_... (مفتاح Groq للتحكيم الذكي والأدعية)'>"
                + "<button class='btn green' onclick=\"setp('groqKey',document.getElementById('gkey').value.trim())\">حفظ مفتاح الذكاء الاصطناعي</button>"
                + "<input type='text' id='clurl' style='width:100%;box-sizing:border-box;margin:10px 0 8px' placeholder='رابط البث المباشر للمباراة (اختياري)'>"
                + "<button class='btn blue' onclick=\"setp('clubLiveUrl',document.getElementById('clurl').value.trim())\">حفظ رابط البث المباشر</button></div>"
                + "<div class='card'><div class='ctitle'>🚀 تحديث SH7 والنسخ الاحتياطي (v" + BuildConfig.VERSION_NAME + ")</div>"
                + "<div class='grid2'>"
                + "<button class='btn green' onclick='chkUpd()'>🔄 فحص وتحديث SH7</button>"
                + "<a class='btn blue' href='/api/backup' download='SH7_backup.json'>💾 حفظ نسخة احتياطية</a>"
                + "</div>"
                + "<div id='updst' style='font-size:12px;color:#fbbf24;margin-top:6px'></div>"
                + "<input id='bkfile' type='file' accept='.json,application/json' style='width:100%;margin:8px 0 6px'>"
                + "<button class='btn' onclick='restBk()'>♻️ استعادة نسخة احتياطية من الجوال</button></div>"
                + "<div class='card'><div class='ctitle'>🔗 رابط السيرفر العام</div>"
                + "<input type='text' id='srv' style='width:100%;box-sizing:border-box' placeholder='https://your-server.com'>"
                + "<button class='btn' style='margin-top:8px' onclick='saveSrv()'>حفظ رابط السيرفر</button>"
                + "<div id='srvst' style='font-size:12px;color:#34d399;margin-top:6px'></div></div>"
                + "</div>"
                + "</div>"

                + "<script>"
                + "var P={};var thN=['أزرق ليلي هادئ','نيون أزرق ملكي','سماوي ضبابي هادئ','أخضر مريمية هادئ','لافندر ليلي هادئ','رملي لؤلؤي هادئ','وردي غباري هادئ','بترولي هادئ','رمادي سحابي هادئ','ذهبي الاتحاد','أسود سينمائي OLED'];var thC=['#0b1424','#09235c','#111e2d','#0e1f1b','#18142b','#1d1712','#20141b','#0c1e24','#141821','#17130a','#05070b'];var thA=['#60a5fa','#7dd3fc','#93c5fd','#a7f3d0','#ddd6fe','#e7d3b8','#fbcfe8','#99f6e4','#e2e8f0','#fbbf24','#f8fafc'];"
                + "var shN=['زجاجي مستدير','مربع منحني','شفاف نيون','كبسولة دائرية'];"
                + "var toastT;function msgToast(t){var el=document.getElementById('toast');el.innerText=t;el.style.opacity='1';clearTimeout(toastT);toastT=setTimeout(()=>{el.style.opacity='0';},1800);}"
                + "function sw(i,b){document.querySelectorAll('.panel').forEach((e,k)=>e.classList.toggle('act',k===i));document.querySelectorAll('.tb').forEach(e=>e.classList.remove('act'));b.classList.add('act');loadPrefs();}"
                + "function cmd(a){fetch('/cmd?a='+a).then(()=>msgToast('تم الإرسال للتلفزيون ✅'));}"
                + "function sendMsg(){var v=document.getElementById('msg').value.trim();if(v){fetch('/cmd?a=msg&m='+encodeURIComponent(v)).then(()=>msgToast('ظهرت الرسالة على الشاشة ✅'));document.getElementById('msg').value='';}}"
                + "function setp(k,v){fetch('/api/setpref?k='+k+'&v='+encodeURIComponent(v)).then(r=>r.json()).then(d=>{applyUI(d);msgToast('تم التحديث مباشرة على الشاشة ✅');});}"
                + "function tog(k){var map={clock24:'clock24',seconds:'seconds',markets:'markets',hadith:'hadith',club:'club',adhan:'adhan',iqama:'iqama',preAdhan:'preAdhan',ramadan:'ramadan',pauseMedia:'pauseMedia',defSfx:'defSfx'};setp(k,P[map[k]]?0:1);}"
                + "function adhanAct(a){fetch('/api/adhan?action='+a).then(()=>msgToast(a==='stop'?'⏹️ تم إيقاف الصوت':'🔊 تم التشغيل على التلفزيون'));}"
                + "function ghost(c){fetch('/api/gamehost?cmd='+c).then(()=>{loadPrefs();msgToast('🎮 تم تنفيذ أمر اللعبة');});}"
                + "function saveSrv(){var u=document.getElementById('srv').value.trim();fetch('/api/setserver?url='+encodeURIComponent(u)).then(r=>r.json()).then(d=>{document.getElementById('srvst').innerText='✅ الفعّال الآن: '+d.base;});}"
                + "function chkUpd(){var st=document.getElementById('updst');st.innerText='⏳ جاري فحص التحديثات...';fetch('/api/checkupdate').then(r=>r.json()).then(d=>{if(!d.ok){st.innerText='⚠️ تعذر فحص التحديثات';return;}if(!d.updateAvailable){st.innerText='✅ أنت على أحدث إصدار (v'+d.current+')';return;}st.innerText='⬇️ جاري تحديث SH7 إلى '+d.tag+'...';fetch('/api/doupdate?url='+encodeURIComponent(d.apkUrl));});}"
                + "function restBk(){var f=document.getElementById('bkfile').files[0];if(!f){msgToast('اختر ملف SH7_backup.json أولاً');return;}f.text().then(t=>fetch('/api/restore',{method:'POST',body:t}).then(r=>r.json()).then(d=>{msgToast(d.ok?'✅ تمت استعادة الإعدادات!':'❌ ملف غير صالح');loadPrefs();}));}"
                + "async function prepPhoto(file){try{var url=URL.createObjectURL(file);var img=await new Promise((res,rej)=>{var im=new Image();im.onload=()=>res(im);im.onerror=rej;im.src=url;});var sc=Math.min(1,1920/Math.max(img.width,img.height));var cv=document.createElement('canvas');cv.width=Math.max(1,Math.round(img.width*sc));cv.height=Math.max(1,Math.round(img.height*sc));cv.getContext('2d').drawImage(img,0,0,cv.width,cv.height);URL.revokeObjectURL(url);var blob=await new Promise(r=>cv.toBlob(r,'image/jpeg',0.9));return blob||file;}catch(e){return file;}}"
                + "async function upPhotos(){var f=document.getElementById('fup').files;if(!f.length){msgToast('اختر صورة أولاً');return;}var st=document.getElementById('upst');st.innerText='جاري تجهيز ورفع الصور...';var okc=0;for(var i=0;i<f.length;i++){var body=await prepPhoto(f[i]);var r=await fetch('/api/upload?n='+i,{method:'POST',body:body});var j=await r.json().catch(()=>({ok:false}));if(j.ok)okc++;}st.innerText=okc?('✅ تم رفع '+okc+' صورة وظهرت على الشاشة!'):'❌ فشل الرفع أو صيغة الصورة غير مدعومة';loadPrefs();}"
                + "function clrPhotos(){fetch('/api/clearphotos').then(()=>{document.getElementById('upst').innerText='تم المسح';loadPrefs();});}"
                + "function setTog(id,v){var el=document.getElementById(id);if(!el)return;el.className='tog '+(v?'on':'off');el.innerText=v?'شغال':'مقفول';}"
                + "function applyUI(d){P=d;"
                + "var th='';for(var i=0;i<thN.length;i++){th+='<button class=\"sw '+(d.theme===i?'act':'')+'\" style=\"background:'+thC[i]+';border-color:'+(d.theme===i?'#fbbf24':thA[i]+'88')+'\" onclick=\"setp(\\'theme\\','+i+')\"><span style=\"display:inline-block;width:9px;height:9px;border-radius:50%;background:'+thA[i]+';margin-left:6px\"></span>'+thN[i]+'</button>';}document.getElementById('themes').innerHTML=th;"
                + "var sh='';for(var j=0;j<shN.length;j++){sh+='<button class=\"btn '+(d.shape===j?'blue':'')+'\" onclick=\"setp(\\'shape\\','+j+')\">'+shN[j]+'</button>';}document.getElementById('shapes').innerHTML=sh;"
                + "setTog('t_c24',d.clock24);setTog('t_sec',d.seconds);setTog('t_had',d.hadith);setTog('t_mkt',d.markets);setTog('t_clb',d.club);"
                + "setTog('t_adh',d.adhan);setTog('t_iqm',d.iqama);setTog('t_pre',d.preAdhan);setTog('t_ram',d.ramadan);setTog('t_pm',d.pauseMedia);setTog('t_gsfx',d.defSfx);"
                + "document.getElementById('s_csz').value=d.clockSize;document.getElementById('s_tr').value=d.trans;document.getElementById('s_src').value=d.source;"
                + "document.getElementById('s_dim').value=d.dimmer;document.getElementById('s_int').value=d.interval;document.getElementById('s_voc').value=d.voice;if(document.getElementById('s_city'))document.getElementById('s_city').value=d.city||0;"
                + "document.getElementById('s_vol').value=d.vol;document.getElementById('s_iqm').value=d.iqamaMode;document.getElementById('s_stay').value=d.staySec;document.getElementById('s_gtm').value=d.defTime;"
                + "document.getElementById('pcnt').innerText=d.photoCount;document.getElementById('srv').value=d.customUrl||'';"
                + "document.getElementById('clurl').value=d.clubLiveUrl||'';"
                + "document.getElementById('aist').innerText=d.hasGroqKey?'✅ مفتاح Groq AI مفعّل وجاهز':'⚠️ أضف مفتاح Groq لتفعيل التحكيم الذكي';"
                + "document.getElementById('srvst').innerText='🌐 الرابط الفعّال: '+d.baseUrl;"
                + "document.getElementById('btnPauseHost').innerText=d.gamePaused?'▶️ استئناف اللعبة':'⏸️ إيقاف مؤقت للعبة';"
                + "if(d.prayers)document.getElementById('psched').innerHTML=d.prayers.join('<br>');"
                + "}"
                + "function loadPrefs(){fetch('/api/prefs').then(r=>r.json()).then(applyUI);}"
                + "loadPrefs();</script></body></html>";
    }

    private String buildPhotosHtml() {
        return "<!DOCTYPE html><html lang='ar' dir='rtl'><head><meta charset='utf-8'>"
                + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
                + "<title>رفع صورك للتلفزيون</title>"
                + "<style>body{font-family:sans-serif;background:#090d16;color:#f8fafc;margin:0;padding:24px;text-align:center}"
                + ".box{max-width:420px;margin:0 auto;background:#131c2e;border:1px solid #334155;border-radius:16px;padding:20px}"
                + "button{width:100%;padding:16px;margin-top:12px;border:none;border-radius:14px;background:#0f766e;color:#fff;font-size:17px;font-weight:bold;cursor:pointer}"
                + ".del{background:#991b1b}</style></head><body>"
                + "<div class='box'><h2>🖼️ رفع صور للخلفية</h2>"
                + "<p>اختر صورة أو أكثر من جوالك لإضافتها إلى خلفيات التلفزيون المتبدلة:</p>"
                + "<input id='f' type='file' accept='image/*' multiple style='margin:14px 0;color:#cbd5e1'>"
                + "<button onclick='up()'>رفع وعرض على الشاشة الآن</button>"
                + "<button style='background:#1d4ed8' onclick=\"fetch('/cmd?a=nextwall').then(()=>{document.getElementById('st').innerText='تم عرض صورتك على الشاشة ✅';})\">🖼️ إظهار صورتي على الشاشة</button>"
                + "<button class='del' onclick='clr()'>مسح الصور المرفوعة</button>"
                + "<p id='st' style='color:#fbbf24;margin-top:14px'></p>"
                + "<p style='margin-top:14px'><a href='/' style='color:#93c5fd;text-decoration:none'>⬅️ العودة للوحة التحكم الشاملة</a></p></div>"
                + "<script>"
                + "async function prep(file){try{var url=URL.createObjectURL(file);var img=await new Promise((res,rej)=>{var im=new Image();im.onload=()=>res(im);im.onerror=rej;im.src=url;});var sc=Math.min(1,1920/Math.max(img.width,img.height));var cv=document.createElement('canvas');cv.width=Math.max(1,Math.round(img.width*sc));cv.height=Math.max(1,Math.round(img.height*sc));cv.getContext('2d').drawImage(img,0,0,cv.width,cv.height);URL.revokeObjectURL(url);var blob=await new Promise(r=>cv.toBlob(r,'image/jpeg',0.9));return blob||file;}catch(e){return file;}}"
                + "async function up(){var files=document.getElementById('f').files;if(!files.length)return;"
                + "var st=document.getElementById('st');st.innerText='جاري تجهيز ورفع الصور...';var okc=0;"
                + "for(var i=0;i<files.length;i++){var body=await prep(files[i]);var r=await fetch('/api/upload?n='+i,{method:'POST',body:body});var j=await r.json().catch(()=>({ok:false}));if(j.ok)okc++;}"
                + "st.innerText=okc?('✅ تم رفع '+okc+' صورة وظهرت على الشاشة!'):'❌ تعذر رفع الصورة، تأكد من الصيغة أو الاتصال';}"
                + "function clr(){fetch('/api/clearphotos').then(()=>{document.getElementById('st').innerText='تم مسح الصور';});}</script></body></html>";
    }

    private String buildPlayHtml() {
        return "<!DOCTYPE html><html lang='ar' dir='rtl'><head><meta charset='utf-8'>"
                + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
                + "<title>ألعاب الجوال — تلفزيونك</title>"
                + "<style>body{font-family:system-ui,-apple-system,sans-serif;background:#091316;color:#f8fafc;margin:0;padding:14px;text-align:center}"
                + "h2{color:#34d399;margin:6px 0 12px}.box{max-width:460px;margin:0 auto;background:#112226;border:1px solid #2dd4bf44;border-radius:18px;padding:16px}"
                + "input{width:100%;box-sizing:border-box;padding:12px;border-radius:12px;border:1px solid #334155;background:#0b1518;color:#fff;font-size:16px;margin-bottom:8px}"
                + "label.flbl{display:block;text-align:right;font-size:12px;color:#fbbf24;margin:4px 2px 3px}"
                + "button{width:100%;padding:14px;margin:6px 0;border-radius:14px;border:none;font-size:17px;font-weight:bold;cursor:pointer;color:#fff;background:#0d9488}"
                + ".opt{border:1px solid #ffffff33}.buzz{background:#dc2626;padding:34px;font-size:24px;border-radius:20px;box-shadow:0 6px 20px #dc262666}"
                + ".spy{background:#991b1b;padding:20px;border-radius:14px;font-size:20px;font-weight:bold}"
                + ".ok{background:#065f46;padding:16px;border-radius:14px;font-size:17px}.warn{background:#78350f;padding:14px;border-radius:14px;font-size:16px}"
                + ".badge{display:inline-block;background:#1e293b;padding:5px 12px;border-radius:20px;color:#fbbf24;font-size:13px;margin:3px}"
                + ".hdr{display:flex;justify-content:space-between;align-items:center;margin-bottom:10px;padding-bottom:8px;border-bottom:1px solid #1e293b;font-size:13px}"
                + ".exit{width:auto;padding:5px 12px;margin:0;background:#334155;font-size:12px;border-radius:10px}"
                + "</style></head><body><h2>🎮 صالة الألعاب الجماعية</h2>"
                + "<div id='joinBox' class='box'><input id='pname' placeholder='اكتب اسمك هنا...' onkeydown=\"if(event.key==='Enter')joinGame()\">"
                + "<button onclick='joinGame()'>انضمام للعبة على التلفزيون</button>"
                + "<p id='jerr' style='color:#f87171;font-weight:bold;display:none'></p></div>"
                + "<div id='gameBox' class='box' style='display:none'>"
                + "<div class='hdr'><span id='mePill'></span><div><span id='scbadge' class='badge' style='background:#065f46'>🏅 0 ن</span> <button class='exit' onclick='leaveGame()'>خروج</button></div></div>"
                + "<div id='stage'></div></div>"
                + "<script>var me='';var cols=['#1d4ed8','#047857','#b45309','#991b1b'];var renderedKey='';var pollTimer=null;var spyPeek=false;var lastSpyRnd=-1;"
                + "function esc(s){return String(s||'').replace(/[&<>\"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','\"':'&quot;',\"'\":'&#39;'}[c]));}"
                + "function joinGame(autoName){var n=(autoName||document.getElementById('pname').value||'').trim();if(!n)return;"
                + "fetch('/api/join?name='+encodeURIComponent(n)).then(r=>r.json()).then(d=>{"
                + "if(!d.joined){if(!autoName){var el=document.getElementById('jerr');el.style.display='block';el.innerText='اكتمل عدد اللاعبين في الغرفة ('+d.playerCount+'/'+d.maxPlayers+')!';}else{try{localStorage.removeItem('urtv_play_name');}catch(e){}}return;}"
                + "me=n;try{localStorage.setItem('urtv_play_name',me);}catch(e){}"
                + "document.getElementById('jerr').style.display='none';"
                + "document.getElementById('joinBox').style.display='none';document.getElementById('gameBox').style.display='block';"
                + "renderedKey='';render(d);if(!pollTimer)pollTimer=setInterval(poll,850);});}"
                + "function leaveGame(){fetch('/api/leave?name='+encodeURIComponent(me)).finally(()=>{me='';renderedKey='';try{localStorage.removeItem('urtv_play_name');}catch(e){}if(pollTimer){clearInterval(pollTimer);pollTimer=null;}document.getElementById('gameBox').style.display='none';document.getElementById('joinBox').style.display='block';});}"
                + "function poll(){if(!me)return;fetch('/api/state?name='+encodeURIComponent(me)).then(r=>r.json()).then(render).catch(()=>{});}"
                + "function ans(i){fetch('/api/answer?name='+encodeURIComponent(me)+'&idx='+i).then(r=>r.json()).then(()=>poll());}"
                + "function voteEl(b){fetch('/api/vote?name='+encodeURIComponent(me)+'&target='+b.getAttribute('data-n')).then(()=>poll());}"
                + "function awardCharEl(b){fetch('/api/charades_win?name='+encodeURIComponent(me)+'&winner='+b.getAttribute('data-n')).then(()=>poll());}"
                + "function sendFive(){var w=[];for(var i=0;i<5;i++)w.push(encodeURIComponent(document.getElementById('fw'+i).value||''));"
                + "fetch('/api/five?name='+encodeURIComponent(me)+'&w0='+w[0]+'&w1='+w[1]+'&w2='+w[2]+'&w3='+w[3]+'&w4='+w[4]).then(()=>poll());}"
                + "function sendGuess(){var el=document.getElementById('gtxt');var v=el?el.value.trim():'';if(!v)return;"
                + "fetch('/api/guess?name='+encodeURIComponent(me)+'&text='+encodeURIComponent(v)).then(r=>r.json()).then(x=>{var m=document.getElementById('gmsg');if(x.result==='miss'){if(m)m.innerText='❌ ليست الكلمة — حاول مرة أخرى!';el.value='';}else if(x.result==='paused'){if(m)m.innerText='⏸️ اللعبة متوقفة مؤقتاً';}poll();});}"
                + "function toggleSpyPeek(){spyPeek=!spyPeek;renderedKey='';poll();}"
                + "function render(d){if(!d||typeof d.mode==='undefined')return;"
                + "if(!d.joined){me='';renderedKey='';if(pollTimer){clearInterval(pollTimer);pollTimer=null;}document.getElementById('gameBox').style.display='none';document.getElementById('joinBox').style.display='block';var je=document.getElementById('jerr');je.style.display='block';je.innerText='تم إعادة ضبط الغرفة على التلفزيون — اضغط انضمام للدخول!';return;}"
                + "if(d.round!==lastSpyRnd||d.subPhase!=='reveal'){spyPeek=false;lastSpyRnd=d.round;}"
                + "var g=document.getElementById('stage');var mySc=0;if(d.board){d.board.forEach(p=>{if(p.name===me)mySc=p.score;});}"
                + "document.getElementById('mePill').innerText='👤 '+me;document.getElementById('scbadge').innerText='🏅 '+mySc+' ن';"
                + "var tb=d.paused?'⏸️ متوقفة مؤقتاً':(d.revealed&&d.revealLeft>=0?'⏭️ التالي خلال '+d.revealLeft+'ث':'⏳ '+d.timeLeft+'ث');"
                + "var key=d.mode+':'+d.subPhase+':'+d.round+':'+d.letter+':'+(d.actor===me)+':'+d.answered+':'+d.revealed+':'+d.paused+':'+d.voted+':'+d.fiveDone+':'+d.buzzWinner+':'+d.buzzRank+':'+d.buzzEliminated+':'+spyPeek+':'+(d.board?d.board.length:0);"
                + "if(key===renderedKey){"
                + "var tm=document.getElementById('tmbadge');if(tm)tm.innerText=tb;"
                + "var cl=document.getElementById('clueTxt');if(cl)cl.innerText=d.promptText;"
                + "var st=document.getElementById('clueStepTxt');if(st)st.innerText='💡 تلميح '+d.clueStep+' من 3';"
                + "var am=document.getElementById('actMsg');if(am)am.innerText=d.lastActivity||'';"
                + "var vc=document.getElementById('voteCnt');if(vc)vc.innerText='صوّت '+(d.spyVoteCount||0)+' من '+(d.playerCount||0);"
                + "return;}"
                + "renderedKey=key;"
                + "if(d.mode==='lobby'){var maxT=d.maxPlayers>0?d.maxPlayers:'مفتوح';var ps=(d.board||[]).map(p=>'<span class=\"badge\">👤 '+esc(p.name)+'</span>').join(' ');g.innerHTML='<h3>أهلاً '+esc(me)+' 👋</h3><p>بانتظار بدء «'+esc(d.title)+'» من التلفزيون...</p><p>اللاعبون ('+d.playerCount+' / '+maxT+'):</p><div>'+ps+'</div>';}"
                + "else if(d.mode==='quiz'){"
                + "var h='<span id=\"tmbadge\" class=\"badge\">'+tb+'</span><h3>'+esc(d.title)+' ('+d.round+'/'+d.maxRounds+')</h3><p>'+esc(d.q)+'</p>';"
                + "if(d.revealed){h+='<div class=\"ok\">'+(d.answered?(d.myCorrect?'🎉 إجابة صحيحة!':'❌ حظاً أوفر'):'⏰ انتهى الوقت')+'<br><b>الصحيحة: '+esc(d.correctText)+'</b>'+(d.roundWinner?'<br>⚡ الأسرع: '+esc(d.roundWinner):'')+'</div>';}"
                + "else if(d.paused){h+='<p style=\"color:#fbbf24\">⏸️ أوقف المضيف الجولة مؤقتاً — انتظر الاستئناف</p>';}"
                + "else if(d.answered){h+='<p style=\"color:#34d399\">✅ تم استلام إجابتك! انتظر البقية</p>';}"
                + "else{d.opts.forEach((o,i)=>{h+='<button class=\"opt\" style=\"background:'+cols[i%4]+'\" onclick=\"ans('+i+')\">'+(i+1)+') '+esc(o)+'</button>';});}g.innerHTML=h;}"
                + "else if(d.mode==='buzzer'){"
                + "var h='<span id=\"tmbadge\" class=\"badge\">'+tb+'</span><h3>⚡ أسرع زر ('+d.round+'/'+d.maxRounds+')</h3><p>'+esc(d.promptText)+'</p>';"
                + "if(d.revealed){h+='<div class=\"ok\">✅ الإجابة: <b>'+esc(d.buzzAnswer)+'</b>'+(d.buzzWinner?'<br>🏆 الفائز: '+esc(d.buzzWinner):'')+'</div>';}"
                + "else if(d.paused){h+='<p style=\"color:#fbbf24\">⏸️ متوقف مؤقتاً</p>';}"
                + "else if(d.buzzWinner===me){h+='<div class=\"ok\" style=\"border:2px solid #fbbf24\">🎤 <b>الدور لك الآن! (#1)</b><br>أجب بصوتك أمام الجميع</div>';}"
                + "else if(d.buzzEliminated){h+='<div class=\"spy\">❌ تم استبعادك لهذه الجولة (-50)</div>';}"
                + "else if(d.buzzRank>0){h+='<div class=\"warn\">⏳ ترتيبك في الطابور: <b>#'+d.buzzRank+'</b><br>الدور الآن لـ: '+esc(d.buzzWinner)+'</div>';}"
                + "else{h+=(d.buzzWinner?'<p style=\"color:#fbbf24\">الدور الحالي لـ '+esc(d.buzzWinner)+' — يمكنك الحجز بالاحتياط:</p>':'')+'<button class=\"buzz\" onclick=\"ans(0)\">🔴 اضغط للإجابة الآن!</button>';}"
                + "g.innerHTML=h;}"
                + "else if(d.mode==='spy'){"
                + "var h='<span id=\"tmbadge\" class=\"badge\">'+tb+'</span><h3>🕵️ واحد مو معنا ('+d.round+'/'+d.maxRounds+')</h3><p>التصنيف: <b>'+esc(d.spyCategory)+'</b></p>';"
                + "if(d.subPhase==='reveal'){h+='<button style=\"background:'+(spyPeek?'#334155':'#b45309')+'\" onclick=\"toggleSpyPeek()\">'+(spyPeek?'🙈 إخفاء بطاقتي':'👁️ اضغط لكشف بطاقتك سراً')+'</button>';"
                + "if(spyPeek){h+=(d.isSpy?'<div class=\"spy\">🤫 أنت المخفي!<br>حاول التمويه دون أن يكتشفوك</div>':'<div class=\"ok\">الكلمة السرية:<br><b style=\"font-size:24px\">'+esc(d.spyWord)+'</b></div>');}"
                + "else{h+='<p style=\"color:#94a3b8\">تأكد أن لا أحد ينظر لشاشة جوالك ثم اضغط للكشف</p>';}}"
                + "else if(d.subPhase==='vote'){if(d.voted){h+='<div class=\"ok\">✅ تم تسجيل تصويتك<br><span id=\"voteCnt\">صوّت '+(d.spyVoteCount||0)+'</span></div>';}else{h+='<h4>🗳️ صوّت على المخفي الآن:</h4>';d.board.forEach(p=>{if(p.name!==me)h+='<button data-n=\"'+encodeURIComponent(p.name)+'\" onclick=\"voteEl(this)\">👤 '+esc(p.name)+'</button>';});}}"
                + "else{h+='<div class=\"ok\">👀 المخفي كان: <b>'+esc(d.spyPlayer)+'</b><br>الكلمة: <b>'+esc(d.spyWord)+'</b></div><p>'+esc(d.lastActivity)+'</p>';}g.innerHTML=h;}"
                + "else if(d.mode==='five'){"
                + "var h='<span id=\"tmbadge\" class=\"badge\">'+tb+'</span><h3>📝 خمس خانات ('+d.round+'/'+d.maxRounds+') — حرف «'+esc(d.letter)+'»</h3>';"
                + "if(d.revealed){h+='<div class=\"ok\">'+esc(d.fiveMine||d.promptText)+'</div><p id=\"actMsg\">'+esc(d.lastActivity)+'</p>';}"
                + "else if(d.fiveDone){h+='<div class=\"ok\">✅ تم إرسال كلماتك سراً!</div><p id=\"actMsg\">'+esc(d.lastActivity||'بانتظار بقية اللاعبين...')+'</p>';}"
                + "else if(d.paused){h+='<p style=\"color:#fbbf24\">⏸️ متوقف مؤقتاً</p>';}"
                + "else{var cs=['👤 إنسان','🐾 حيوان','🌿 نبات','📦 جماد','🌍 بلاد'];for(var k=0;k<5;k++)h+='<label class=\"flbl\">'+cs[k]+' بحرف '+esc(d.letter)+'</label><input id=\"fw'+k+'\" placeholder=\"اكتب هنا...\">';h+='<button onclick=\"sendFive()\">✅ إرسال الخانات الخمس</button>';}"
                + "g.innerHTML=h;}"
                + "else if(d.mode==='charades'){"
                + "var h='<span id=\"tmbadge\" class=\"badge\">'+tb+'</span><h3>🎭 بدون كلام ('+d.round+'/'+d.maxRounds+')</h3>';"
                + "if(d.revealed){h+='<div class=\"ok\">'+esc(d.promptText)+'</div><p>'+esc(d.lastActivity)+'</p>';}"
                + "else if(me===d.actor){h+='<div class=\"ok\" style=\"font-size:21px\">🎭 أنت الممثل!<br><br><b>'+esc(d.secretWord)+'</b></div><p style=\"color:#fbbf24\">مثّل بالحركات بدون كلام — أو اختر الفائز إذا خمنها أحد:</p>';d.board.forEach(p=>{if(p.name!==me)h+='<button style=\"background:#047857\" data-n=\"'+encodeURIComponent(p.name)+'\" onclick=\"awardCharEl(this)\">🏆 أصابها '+esc(p.name)+'</button>';});}"
                + "else if(d.paused){h+='<p style=\"color:#fbbf24\">⏸️ متوقف مؤقتاً</p>';}"
                + "else{h+='<p>الممثل الآن: <b>'+esc(d.actor)+'</b></p><input id=\"gtxt\" placeholder=\"اكتب تخمينك هنا...\" onkeydown=\"if(event.key===\\'Enter\\')sendGuess()\"><button onclick=\"sendGuess()\">إرسال التخمين</button><p id=\"gmsg\" style=\"color:#f87171\"></p><p id=\"actMsg\" style=\"color:#fbbf24;font-size:13px\">'+esc(d.lastActivity)+'</p>';}"
                + "g.innerHTML=h;}"
                + "else if(d.mode==='guess'){"
                + "var h='<span id=\"tmbadge\" class=\"badge\">'+tb+'</span> <span id=\"clueStepTxt\" class=\"badge\">💡 تلميح '+d.clueStep+' من 3</span><h3>'+esc(d.title)+' ('+d.round+'/'+d.maxRounds+')</h3>';"
                + "if(d.revealed){h+='<div class=\"ok\">'+esc(d.promptText)+'</div><p>'+esc(d.lastActivity)+'</p>';}"
                + "else if(d.paused){h+='<p id=\"clueTxt\" style=\"font-size:18px\">'+esc(d.promptText)+'</p><p style=\"color:#fbbf24\">⏸️ متوقف مؤقتاً</p>';}"
                + "else{h+='<p id=\"clueTxt\" style=\"font-size:18px;color:#fef08a\">'+esc(d.promptText)+'</p><input id=\"gtxt\" placeholder=\"اكتب الإجابة هنا...\" onkeydown=\"if(event.key===\\'Enter\\')sendGuess()\"><button onclick=\"sendGuess()\">إرسال الإجابة</button><p id=\"gmsg\" style=\"color:#f87171\"></p><p id=\"actMsg\" style=\"color:#94a3b8;font-size:13px\">'+esc(d.lastActivity)+'</p>';}"
                + "g.innerHTML=h;}"
                + "else if(d.mode==='finished'){var lb='<h3>🏆 الترتيب النهائي للأبطال</h3>';var ms=['🥇','🥈','🥉'];d.board.forEach((p,i)=>{lb+='<div class=\"badge\" style=\"display:block;padding:10px;margin:6px 0;font-size:16px\">'+(ms[i]||'🏅')+' '+(i+1)+'. '+esc(p.name)+' — <b>'+p.score+'</b> نقطة</div>';});lb+='<p style=\"color:#94a3b8\">اختر لعبة جديدة من التلفزيون أو اضغط «لعب مرة أخرى»</p>';g.innerHTML=lb;}}"
                + "try{var sv=localStorage.getItem('urtv_play_name');if(sv){document.getElementById('pname').value=sv;joinGame(sv);}}catch(e){}"
                + "</script></body></html>";
    }
}
