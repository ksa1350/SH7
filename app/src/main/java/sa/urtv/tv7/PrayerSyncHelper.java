package sa.urtv.tv7;

import android.content.Context;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class PrayerSyncHelper {

    public static String syncFromRelayOrDirect(Context ctx) {
        String weather = null;
        boolean syncedPrayers = false;

        // 1. Primary: fast LAN HTTP relay (bypasses Android 7.0 Let's Encrypt root expiry)
        try {
            JSONObject info = new JSONObject(httpGet("http://10.42.0.1:8766/info"));
            if (info.has("timings")) {
                JSONObject t = info.getJSONObject("timings");
                int[] mins = new int[]{
                        PrayerCalculator.parseHHMM(t.getString("Fajr")),
                        PrayerCalculator.parseHHMM(t.getString("Dhuhr")),
                        PrayerCalculator.parseHHMM(t.getString("Asr")),
                        PrayerCalculator.parseHHMM(t.getString("Maghrib")),
                        PrayerCalculator.parseHHMM(t.getString("Isha"))
                };
                Prefs.cachePrayerTimes(ctx, PrayerCalculator.todayKey(), mins);
                syncedPrayers = true;
            }
            if (info.has("tempC")) {
                weather = "جدة • " + Math.round(info.getDouble("tempC")) + "°C";
            }
            if (info.has("publicUrl")) {
                String pub = info.optString("publicUrl", "");
                if (!pub.isEmpty()) Prefs.setPublicBaseUrl(ctx, pub);
            }
        } catch (Exception ignored) { }

        // 2. Fallback: direct Aladhan API
        if (!syncedPrayers) {
            try {
                String url = "https://api.aladhan.com/v1/timingsByCity?city=Jeddah&country=Saudi%20Arabia&method=4";
                JSONObject obj = new JSONObject(httpGet(url));
                JSONObject t = obj.getJSONObject("data").getJSONObject("timings");
                int[] mins = new int[]{
                        PrayerCalculator.parseHHMM(t.getString("Fajr")),
                        PrayerCalculator.parseHHMM(t.getString("Dhuhr")),
                        PrayerCalculator.parseHHMM(t.getString("Asr")),
                        PrayerCalculator.parseHHMM(t.getString("Maghrib")),
                        PrayerCalculator.parseHHMM(t.getString("Isha"))
                };
                Prefs.cachePrayerTimes(ctx, PrayerCalculator.todayKey(), mins);
            } catch (Exception ignored) { }
        }

        AdhanScheduler.scheduleAll(ctx);
        return weather;
    }

    public static String httpGet(String urlStr) throws Exception {
        String cur = urlStr;
        for (int hop = 0; hop < 4; hop++) {
            HttpURLConnection conn = (HttpURLConnection) new URL(cur).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);
            int code = conn.getResponseCode();
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.isEmpty()) break;
                cur = new URL(new URL(cur), loc).toString();
                continue;
            }
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                return sb.toString();
            } finally {
                conn.disconnect();
            }
        }
        throw new Exception("HTTP failed");
    }
}
