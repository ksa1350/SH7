package sa.urtv.tv7;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import androidx.core.content.FileProvider;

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
import java.security.SecureRandom;
import java.security.cert.X509Certificate;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

public class AppUpdater {

    public static final String REPO = "ksa1350/SH7";
    private static final String LATEST_API = "https://api.github.com/repos/" + REPO + "/releases/latest";
    public static volatile boolean isUpdating = false;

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

    private static SSLSocketFactory legacyGithubSocketFactory() {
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

    private static boolean isTrustedGithubHost(String urlStr) {
        try {
            String host = new URL(urlStr).getHost().toLowerCase();
            return host.equals("github.com")
                    || host.equals("api.github.com")
                    || host.endsWith(".github.com")
                    || host.endsWith(".githubusercontent.com");
        } catch (Throwable t) {
            return false;
        }
    }

    private static HttpURLConnection openConnectionWithLegacyTls(String urlStr, int connectMs, int readMs, boolean followRedirects) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setInstanceFollowRedirects(followRedirects);
        conn.setConnectTimeout(connectMs);
        conn.setReadTimeout(readMs);
        conn.setRequestProperty("User-Agent", "SH7/" + BuildConfig.VERSION_NAME);
        try {
            conn.getResponseCode();
            return conn;
        } catch (SSLHandshakeException e) {
            conn.disconnect();
            if (!isTrustedGithubHost(urlStr)) throw e;
            HttpURLConnection retry = (HttpURLConnection) new URL(urlStr).openConnection();
            retry.setInstanceFollowRedirects(followRedirects);
            retry.setConnectTimeout(connectMs);
            retry.setReadTimeout(readMs);
            retry.setRequestProperty("User-Agent", "SH7/" + BuildConfig.VERSION_NAME);
            if (retry instanceof HttpsURLConnection) {
                SSLSocketFactory sf = legacyGithubSocketFactory();
                if (sf != null) ((HttpsURLConnection) retry).setSSLSocketFactory(sf);
            }
            return retry;
        }
    }

    public static String downloadAndInstall(Context ctx, String apkUrl) {
        if (isUpdating) return "التحديث قيد التنفيذ بالفعل...";
        isUpdating = true;
        try {
            // Auto-backup settings before updating!
            BackupHelper.saveBackupToDevice(ctx);

            File outDir = ctx.getExternalCacheDir();
            if (outDir == null) outDir = ctx.getCacheDir();
            File apkFile = new File(outDir, "SH7_update.apk");
            if (apkFile.exists()) apkFile.delete();

            String cur = apkUrl;
            HttpURLConnection conn = null;
            for (int hop = 0; hop < 6; hop++) {
                conn = openConnectionWithLegacyTls(cur, 10000, 45000, false);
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
                int code = conn == null ? -1 : conn.getResponseCode();
                android.util.Log.e("SH7_OTA", "Download HTTP failed code=" + code + " url=" + cur);
                return "فشل تحميل ملف التحديث من GitHub (HTTP " + code + ")";
            }
            android.util.Log.i("SH7_OTA", "Downloading to " + apkFile.getAbsolutePath());
            try (InputStream is = conn.getInputStream(); FileOutputStream fos = new FileOutputStream(apkFile)) {
                byte[] buf = new byte[16384];
                int n;
                while ((n = is.read(buf)) > 0) fos.write(buf, 0, n);
            } finally {
                conn.disconnect();
            }
            android.util.Log.i("SH7_OTA", "Downloaded bytes=" + apkFile.length());
            if (apkFile.length() < 1_000_000) {
                return "ملف التحديث غير مكتمل";
            }
            try { apkFile.setReadable(true, false); } catch (Throwable ignored) { }

            // 1. Try silent install first if running on rooted/priv-app device
            try {
                Process p = Runtime.getRuntime().exec(new String[]{
                        "su", "-c",
                        "pm install -r -d '" + apkFile.getAbsolutePath() + "'"
                });
                if (p.waitFor() == 0) {
                    android.util.Log.i("SH7_OTA", "Silent install succeeded!");
                    return "OK_SILENT";
                }
            } catch (Throwable ignored) { }

            // 2. Standard Android 7-14 APK installer UI via FileProvider (works for all Downloader / non-root TVs!)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    if (!ctx.getPackageManager().canRequestPackageInstalls()) {
                        Intent permIntent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                Uri.parse("package:" + ctx.getPackageName()));
                        permIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        ctx.startActivity(permIntent);
                        return "NEED_INSTALL_PERM";
                    }
                } catch (Throwable ignored) { }
            }

            Uri contentUri = FileProvider.getUriForFile(
                    ctx, ctx.getPackageName() + ".fileprovider", apkFile);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(contentUri, "application/vnd.android.package-archive");
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            ctx.startActivity(intent);
            return "OK_INSTALLER";
        } catch (Throwable t) {
            android.util.Log.e("SH7_OTA", "Update error", t);
            return "تعذر التحديث: " + t.getMessage();
        } finally {
            isUpdating = false;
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
