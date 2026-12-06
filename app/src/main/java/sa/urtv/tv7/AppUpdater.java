package sa.urtv.tv7;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.StrictMode;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class AppUpdater {

    public static final String REPO = "ksa1350/SH7";
    private static final String LATEST_API = "https://api.github.com/repos/" + REPO + "/releases/latest";

    public static class ReleaseInfo {
        public final String tag;
        public final String cleanVersion;
        public final String apkUrl;
        public final String notes;
        public final boolean updateAvailable;

        public ReleaseInfo(String tag, String cleanVersion, String apkUrl, String notes, boolean updateAvailable) {
            this.tag = tag;
            this.cleanVersion = cleanVersion;
            this.apkUrl = apkUrl;
            this.notes = notes;
            this.updateAvailable = updateAvailable;
        }
    }

    public static ReleaseInfo checkLatest() {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(LATEST_API).openConnection();
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(7000);
            conn.setRequestProperty("User-Agent", "SH7/" + BuildConfig.VERSION_NAME);
            conn.setRequestProperty("Accept", "application/vnd.github+json");
            if (conn.getResponseCode() != 200) return null;

            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
            JSONObject obj = new JSONObject(sb.toString());
            String tag = obj.optString("tag_name", "").trim();
            String clean = tag.startsWith("v") || tag.startsWith("V") ? tag.substring(1) : tag;
            String notes = obj.optString("body", "").trim();
            String apkUrl = "";
            JSONArray assets = obj.optJSONArray("assets");
            if (assets != null) {
                for (int i = 0; i < assets.length(); i++) {
                    JSONObject a = assets.getJSONObject(i);
                    String name = a.optString("name", "");
                    if (name.endsWith(".apk")) {
                        apkUrl = a.optString("browser_download_url", "");
                        break;
                    }
                }
            }
            if (apkUrl.isEmpty()) {
                apkUrl = "https://github.com/" + REPO + "/releases/latest/download/SH7.apk";
            }
            boolean newer = !clean.isEmpty() && compareVersions(clean, BuildConfig.VERSION_NAME) > 0;
            return new ReleaseInfo(tag, clean, apkUrl, notes, newer);
        } catch (Throwable t) {
            return null;
        }
    }

    public static String downloadAndInstall(Context ctx, String apkUrl) {
        try {
            // Auto-backup settings before updating!
            BackupHelper.saveBackupToDevice(ctx);

            File outDir = ctx.getExternalCacheDir();
            if (outDir == null) outDir = ctx.getCacheDir();
            File apkFile = new File(outDir, "SH7_update.apk");

            String cur = apkUrl;
            HttpURLConnection conn = null;
            for (int hop = 0; hop < 5; hop++) {
                conn = (HttpURLConnection) new URL(cur).openConnection();
                conn.setInstanceFollowRedirects(false);
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(25000);
                conn.setRequestProperty("User-Agent", "SH7/" + BuildConfig.VERSION_NAME);
                int code = conn.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    String loc = conn.getHeaderField("Location");
                    conn.disconnect();
                    if (loc == null || loc.isEmpty()) break;
                    cur = new URL(new URL(cur), loc).toString();
                    continue;
                }
                break;
            }
            if (conn == null || conn.getResponseCode() != 200) {
                return "فشل تحميل ملف التحديث من GitHub";
            }
            try (InputStream is = conn.getInputStream(); FileOutputStream fos = new FileOutputStream(apkFile)) {
                byte[] buf = new byte[16384];
                int n;
                while ((n = is.read(buf)) > 0) fos.write(buf, 0, n);
            } finally {
                conn.disconnect();
            }
            if (apkFile.length() < 100_000) {
                return "ملف التحديث غير مكتمل";
            }

            // Try silent install first if running on rooted/priv-app device
            try {
                Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", "pm install -r " + apkFile.getAbsolutePath()});
                if (p.waitFor() == 0) {
                    return "OK_SILENT";
                }
            } catch (Throwable ignored) { }

            // Fallback: standard Android APK installer UI (preserves all settings!)
            if (Build.VERSION.SDK_INT >= 24) {
                try {
                    StrictMode.VmPolicy.Builder b = new StrictMode.VmPolicy.Builder();
                    StrictMode.setVmPolicy(b.build());
                } catch (Throwable ignored) { }
            }
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(Uri.fromFile(apkFile), "application/vnd.android.package-archive");
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            ctx.startActivity(intent);
            return "OK_INSTALLER";
        } catch (Throwable t) {
            return "تعذر التحديث: " + t.getMessage();
        }
    }

    private static int compareVersions(String a, String b) {
        String[] pa = a.split("\\.");
        String[] pb = b.split("\\.");
        int len = Math.max(pa.length, pb.length);
        for (int i = 0; i < len; i++) {
            int va = i < pa.length ? parseIntSafe(pa[i]) : 0;
            int vb = i < pb.length ? parseIntSafe(pb[i]) : 0;
            if (va != vb) return Integer.compare(va, vb);
        }
        return 0;
    }

    private static int parseIntSafe(String s) {
        try { return Integer.parseInt(s.replaceAll("[^0-9]", "")); }
        catch (Throwable t) { return 0; }
    }
}
