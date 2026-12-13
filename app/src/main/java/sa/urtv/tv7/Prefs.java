package sa.urtv.tv7;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static final String NAME = "urtv7_prefs";

    public static SharedPreferences get(Context c) {
        return c.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    public static int getVersion(Context c) {
        return get(c).getInt("prefs_ver", 0);
    }

    public static void bumpVersion(Context c) {
        if (c == null) return;
        SharedPreferences p = get(c);
        p.edit().putInt("prefs_ver", p.getInt("prefs_ver", 0) + 1).apply();
    }

    public static int getPhotoUploadVer(Context c) {
        return get(c).getInt("photo_upload_ver", 0);
    }

    public static void bumpPhotoUpload(Context c) {
        if (c == null) return;
        SharedPreferences p = get(c);
        p.edit()
                .putInt("photo_upload_ver", p.getInt("photo_upload_ver", 0) + 1)
                .putInt("prefs_ver", p.getInt("prefs_ver", 0) + 1)
                .apply();
    }

    private static void putBool(Context c, String k, boolean v) {
        SharedPreferences p = get(c);
        p.edit().putBoolean(k, v).putInt("prefs_ver", p.getInt("prefs_ver", 0) + 1).apply();
    }

    private static void putInt(Context c, String k, int v) {
        SharedPreferences p = get(c);
        p.edit().putInt(k, v).putInt("prefs_ver", p.getInt("prefs_ver", 0) + 1).apply();
    }

    private static void putStr(Context c, String k, String v) {
        SharedPreferences p = get(c);
        p.edit().putString(k, v).putInt("prefs_ver", p.getInt("prefs_ver", 0) + 1).apply();
    }

    // Clock & Home Layout
    public static boolean is24h(Context c) { return get(c).getBoolean("clock_24h", false); }
    public static void set24h(Context c, boolean v) { putBool(c, "clock_24h", v); }

    public static boolean isShowSeconds(Context c) { return get(c).getBoolean("clock_seconds", false); }
    public static void setShowSeconds(Context c, boolean v) { putBool(c, "clock_seconds", v); }

    public static int getClockSize(Context c) { return get(c).getInt("clock_size", 0); } // 0 big, 1 med, 2 compact
    public static void setClockSize(Context c, int v) { putInt(c, "clock_size", v); }

    public static int getThemeColor(Context c) { return get(c).getInt("theme_color", 0); } // 0..5
    public static void setThemeColor(Context c, int v) { putInt(c, "theme_color", v); }

    public static int getCardShape(Context c) { return get(c).getInt("card_shape", 0); } // 0..3
    public static void setCardShape(Context c, int v) { putInt(c, "card_shape", v); }

    public static int getWallSource(Context c) { return get(c).getInt("wall_source", 0); } // 0 all, 1 built-in, 2 custom
    public static void setWallSource(Context c, int v) { putInt(c, "wall_source", v); }

    public static int getTransition(Context c) { return get(c).getInt("wall_transition", 0); } // 0 fade, 1 slide, 2 zoom, 3 static
    public static void setTransition(Context c, int v) { putInt(c, "wall_transition", v); }

    public static int getWallIntervalSec(Context c) { return get(c).getInt("wall_interval", 20); }
    public static void setWallIntervalSec(Context c, int v) { putInt(c, "wall_interval", v); }

    public static int getIdleScreensaverMin(Context c) { return get(c).getInt("idle_saver_min", 10); }
    public static void setIdleScreensaverMin(Context c, int v) { putInt(c, "idle_saver_min", v); }

    public static int getWallDimmer(Context c) { return get(c).getInt("wall_dimmer", 1); } // 0 light, 1 balanced, 2 dark
    public static void setWallDimmer(Context c, int v) { putInt(c, "wall_dimmer", v); }

    public static boolean showMarkets(Context c) { return get(c).getBoolean("show_markets", true); }
    public static void setShowMarkets(Context c, boolean v) { putBool(c, "show_markets", v); }

    public static boolean showHadith(Context c) { return get(c).getBoolean("show_hadith", true); }
    public static void setShowHadith(Context c, boolean v) { putBool(c, "show_hadith", v); }

    public static boolean showClub(Context c) { return get(c).getBoolean("show_club", true); }
    public static void setShowClub(Context c, boolean v) { putBool(c, "show_club", v); }

    public static boolean showPhoneHint(Context c) { return get(c).getBoolean("show_phone_hint", false); }
    public static void setShowPhoneHint(Context c, boolean v) { putBool(c, "show_phone_hint", v); }

    public static String getClubTitle(Context c) { return get(c).getString("club_title", "⚽ نادي الاتحاد • جدة"); }
    public static void setClubTitle(Context c, String v) { putStr(c, "club_title", v == null || v.trim().isEmpty() ? "⚽ نادي الاتحاد • جدة" : v.trim()); }

    // Adhan, Iqama, City & Ramadan
    public static int getCityIndex(Context c) { return get(c).getInt("saudi_city_idx", 0); }
    public static void setCityIndex(Context c, int v) {
        int safe = Math.abs(v) % SaudiCities.CITIES.length;
        putInt(c, "saudi_city_idx", safe);
    }

    public static boolean isAdhanSound(Context c) { return get(c).getBoolean("adhan_sound", true); }
    public static void setAdhanSound(Context c, boolean v) { putBool(c, "adhan_sound", v); }

    public static boolean isIqamaSound(Context c) { return get(c).getBoolean("iqama_sound", true); }
    public static void setIqamaSound(Context c, boolean v) { putBool(c, "iqama_sound", v); }

    public static int getAdhanVoice(Context c) { return get(c).getInt("adhan_voice", 0); }
    public static void setAdhanVoice(Context c, int v) { putInt(c, "adhan_voice", v); }

    public static int getAdhanVolume(Context c) { return get(c).getInt("adhan_volume", 100); } // 50, 75, 90, 100
    public static void setAdhanVolume(Context c, int v) { putInt(c, "adhan_volume", Math.max(25, Math.min(100, v))); }

    public static int getIqamaMode(Context c) { return get(c).getInt("iqama_mode", 0); } // 0 standard, 1 10m, 2 15m, 3 20m
    public static void setIqamaMode(Context c, int v) { putInt(c, "iqama_mode", v); }

    public static boolean isPreAdhanAlert(Context c) { return get(c).getBoolean("pre_adhan_alert", true); }
    public static void setPreAdhanAlert(Context c, boolean v) { putBool(c, "pre_adhan_alert", v); }

    public static boolean isRamadanMode(Context c) { return get(c).getBoolean("ramadan_mode", false); }
    public static void setRamadanMode(Context c, boolean v) { putBool(c, "ramadan_mode", v); }

    public static boolean isPauseMediaOnAdhan(Context c) { return get(c).getBoolean("pause_media_adhan", true); }
    public static void setPauseMediaOnAdhan(Context c, boolean v) { putBool(c, "pause_media_adhan", v); }

    // Games Settings
    public static int getQuizRevealStaySec(Context c) { return get(c).getInt("quiz_reveal_stay_sec", 5); }
    public static void setQuizRevealStaySec(Context c, int v) { putInt(c, "quiz_reveal_stay_sec", v); }

    public static int getGameDefaultPlayers(Context c) { return get(c).getInt("game_def_players", 8); }
    public static void setGameDefaultPlayers(Context c, int v) { putInt(c, "game_def_players", v); }

    public static int getGameDefaultRounds(Context c) { return get(c).getInt("game_def_rounds", 5); }
    public static void setGameDefaultRounds(Context c, int v) { putInt(c, "game_def_rounds", v); }

    public static int getGameDefaultTime(Context c) { return get(c).getInt("game_def_time", 20); }
    public static void setGameDefaultTime(Context c, int v) { putInt(c, "game_def_time", v); }

    public static boolean isGameDefaultSfx(Context c) { return get(c).getBoolean("game_def_sfx", true); }
    public static void setGameDefaultSfx(Context c, boolean v) { putBool(c, "game_def_sfx", v); }

    // Internal/Non-UI versioned keys
    public static String getLastAlertKey(Context c) { return get(c).getString("last_alert_key", ""); }
    public static void setLastAlertKey(Context c, String key) { get(c).edit().putString("last_alert_key", key).apply(); }

    public static String getPublicBaseUrl(Context c) { return get(c).getString("public_base_url", ""); }
    public static void setPublicBaseUrl(Context c, String url) { putStr(c, "public_base_url", url == null ? "" : url.trim()); }

    public static String getCustomServerUrl(Context c) { return get(c).getString("custom_server_url", ""); }
    public static void setCustomServerUrl(Context c, String url) { putStr(c, "custom_server_url", url == null ? "" : url.trim()); }

    public static String getGroqApiKey(Context c) {
        String k = get(c).getString("groq_api_key", "");
        if (k != null && !k.trim().isEmpty()) return k.trim();
        return BuildConfig.GROQ_API_KEY == null ? "" : BuildConfig.GROQ_API_KEY.trim();
    }
    public static void setGroqApiKey(Context c, String k) { putStr(c, "groq_api_key", k == null ? "" : k.trim()); }

    public static String getClubLiveUrl(Context c) { return get(c).getString("club_live_url", ""); }
    public static void setClubLiveUrl(Context c, String u) { putStr(c, "club_live_url", u == null ? "" : u.trim()); }

    public static String getSeenQuestions(Context c) { return get(c).getString("seen_qs_v2", ""); }
    public static void setSeenQuestions(Context c, String joined) { get(c).edit().putString("seen_qs_v2", joined == null ? "" : joined).apply(); }

    public static String detectLocalIp() {
        try {
            java.util.Enumeration<java.net.NetworkInterface> ifaces = java.net.NetworkInterface.getNetworkInterfaces();
            String fallback = "";
            while (ifaces != null && ifaces.hasMoreElements()) {
                java.net.NetworkInterface nif = ifaces.nextElement();
                if (!nif.isUp() || nif.isLoopback()) continue;
                String nName = nif.getName() == null ? "" : nif.getName().toLowerCase(java.util.Locale.US);
                if (nName.contains("tun") || nName.contains("vpn") || nName.contains("docker") || nName.contains("dummy") || nName.contains("rmnet")) continue;
                java.util.Enumeration<java.net.InetAddress> addrs = nif.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    java.net.InetAddress addr = addrs.nextElement();
                    if (addr instanceof java.net.Inet4Address && !addr.isLoopbackAddress()) {
                        String ip = addr.getHostAddress();
                        if (ip == null || ip.startsWith("169.254.")) continue;
                        if (ip.startsWith("192.168.")) return ip;
                        if (ip.startsWith("10.") || ip.startsWith("172.")) {
                            if (fallback.isEmpty()) fallback = ip;
                        }
                    }
                }
            }
            return fallback;
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static boolean isBehindLocalRelay() {
        String ip = detectLocalIp();
        return ip.startsWith("10.42.0.");
    }

    public static String detectLocalBaseUrl() {
        String ip = detectLocalIp();
        if (ip.isEmpty()) return "http://127.0.0.1:8765";
        return "http://" + ip + ":8765";
    }

    public static String effectiveBaseUrl(Context c) {
        String custom = getCustomServerUrl(c);
        if (!custom.isEmpty()) return custom.replaceAll("/+$", "");
        String pub = getPublicBaseUrl(c);
        if (!pub.isEmpty()) return pub.replaceAll("/+$", "");
        return detectLocalBaseUrl();
    }

    /**
     * Base URL to encode in QR codes. When this TV has a public tunnel AND it has been registered with the
     * stable play-link Worker, returns the permanent link (survives tunnel/server restarts); otherwise the
     * normal effective URL.
     */
    public static String qrBaseUrl(Context c) {
        if (getCustomServerUrl(c).isEmpty() && !getPublicBaseUrl(c).isEmpty()) {
            String reported = get(c).getString("pub_reported_url", "");
            String cur = getPublicBaseUrl(c).replaceAll("/+$", "");
            if (cur.equals(reported)) {
                return TelemetryHelper.PLAY_BASE + TelemetryHelper.getOrCreateAnonId(c);
            }
        }
        return effectiveBaseUrl(c);
    }

    public static void cachePrayerTimes(Context c, String dateKey, int[] mins) {
        get(c).edit()
                .putString("prayer_date", dateKey)
                .putInt("p0", mins[0])
                .putInt("p1", mins[1])
                .putInt("p2", mins[2])
                .putInt("p3", mins[3])
                .putInt("p4", mins[4])
                .apply();
    }

    public static int[] getCachedPrayerTimes(Context c, String dateKey) {
        SharedPreferences p = get(c);
        if (!dateKey.equals(p.getString("prayer_date", ""))) return null;
        return new int[]{p.getInt("p0", -1), p.getInt("p1", -1), p.getInt("p2", -1), p.getInt("p3", -1), p.getInt("p4", -1)};
    }
}
