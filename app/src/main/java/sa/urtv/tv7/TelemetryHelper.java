package sa.urtv.tv7;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.UUID;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

public class TelemetryHelper {

    private static final String PING_URL = "https://sh7-stats.sh7tv.workers.dev/ping";
    private static final long MIN_INTERVAL_MS = 6L * 60L * 60L * 1000L; // 6 hours

    private static final String PLAY_PUB_URL = "https://sh7-play.sh7tv.workers.dev/pub";
    public static final String PLAY_BASE = "https://sh7-play.sh7tv.workers.dev/t/";

    /** Tells the stable play-link Worker the current public tunnel URL of this TV, so the QR never goes stale. */
    public static void publishTunnel(Context ctx, String tunnelUrl) {
        if (ctx == null || tunnelUrl == null || tunnelUrl.isEmpty()) return;
        final Context app = ctx.getApplicationContext();
        final String url = tunnelUrl.replaceAll("/+$", "");
        SharedPreferences p = Prefs.get(app);
        if (url.equals(p.getString("pub_reported_url", ""))) return;
        new Thread(() -> {
            try {
                JSONObject o = new JSONObject();
                o.put("id", getOrCreateAnonId(app));
                o.put("url", url);
                int code = postJson(PLAY_PUB_URL, o.toString().getBytes(StandardCharsets.UTF_8), false);
                if (code == 200) p.edit().putString("pub_reported_url", url).apply();
            } catch (Throwable ignored) { }
        }).start();
    }

    public static String getOrCreateAnonId(Context ctx) {
        SharedPreferences p = Prefs.get(ctx);
        String id = p.getString("anon_device_id", "");
        if (id == null || id.length() < 8) {
            id = "sh7_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
            p.edit().putString("anon_device_id", id).apply();
        }
        return id;
    }

    public static void pingAsync(Context ctx, boolean force) {
        if (ctx == null) return;
        final Context app = ctx.getApplicationContext();
        SharedPreferences p = Prefs.get(app);
        long now = System.currentTimeMillis();
        long last = p.getLong("last_stats_ping_ms", 0L);
        String city = SaudiCities.current(app).nameAr;
        String club = Prefs.getClubTitle(app);
        String sig = BuildConfig.VERSION_NAME + "|" + city + "|" + club;
        String lastSig = p.getString("last_stats_sig", "");

        if (!force && sig.equals(lastSig) && (now - last) < MIN_INTERVAL_MS) {
            return;
        }

        new Thread(() -> {
            try {
                int tIdx = Math.abs(Prefs.getThemeColor(app)) % UiTheme.THEME_NAMES.length;
                String model = ((Build.MANUFACTURER == null ? "" : Build.MANUFACTURER) + " "
                        + (Build.MODEL == null ? "" : Build.MODEL)).trim();

                JSONObject payload = new JSONObject();
                payload.put("id", getOrCreateAnonId(app));
                payload.put("v", BuildConfig.VERSION_NAME);
                payload.put("city", city);
                payload.put("club", club);
                payload.put("theme", UiTheme.THEME_NAMES[tIdx]);
                payload.put("model", model);
                payload.put("sdk", Build.VERSION.SDK_INT);

                byte[] body = payload.toString().getBytes(StandardCharsets.UTF_8);
                int code = postJson(PING_URL, body, false);
                if (code == 200) {
                    p.edit()
                            .putLong("last_stats_ping_ms", System.currentTimeMillis())
                            .putString("last_stats_sig", sig)
                            .apply();
                }
            } catch (Throwable ignored) { }
        }).start();
    }

    private static int postJson(String targetUrl, byte[] body, boolean legacyTls) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(targetUrl).openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(6000);
        conn.setReadTimeout(6000);
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        conn.setRequestProperty("User-Agent", "SH7/" + BuildConfig.VERSION_NAME);
        if (legacyTls && conn instanceof HttpsURLConnection) {
            SSLSocketFactory sf = legacySocketFactory();
            if (sf != null) ((HttpsURLConnection) conn).setSSLSocketFactory(sf);
        }
        try {
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body);
            }
            return conn.getResponseCode();
        } catch (SSLHandshakeException e) {
            conn.disconnect();
            if (!legacyTls) return postJson(targetUrl, body, true);
            throw e;
        } finally {
            conn.disconnect();
        }
    }

    private static SSLSocketFactory legacySocketFactory() {
        try {
            TrustManager[] tm = new TrustManager[]{
                    new X509TrustManager() {
                        @Override public void checkClientTrusted(X509Certificate[] c, String a) { }
                        @Override public void checkServerTrusted(X509Certificate[] c, String a) { }
                        @Override public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                    }
            };
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, tm, new SecureRandom());
            return sc.getSocketFactory();
        } catch (Throwable t) {
            return null;
        }
    }
}
