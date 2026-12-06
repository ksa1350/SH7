package sa.urtv.tv7;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Environment;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;

public class BackupHelper {

    public static String exportJson(Context ctx) {
        try {
            SharedPreferences sp = ctx.getSharedPreferences("urtv7_prefs", Context.MODE_PRIVATE);
            JSONObject root = new JSONObject();
            root.put("_app", "SH7");
            root.put("_version", BuildConfig.VERSION_NAME);
            root.put("_timestamp", System.currentTimeMillis());

            JSONObject prefsObj = new JSONObject();
            JSONObject typesObj = new JSONObject();
            for (Map.Entry<String, ?> e : sp.getAll().entrySet()) {
                String k = e.getKey();
                Object v = e.getValue();
                if (v instanceof Boolean) {
                    prefsObj.put(k, v);
                    typesObj.put(k, "bool");
                } else if (v instanceof Integer) {
                    prefsObj.put(k, v);
                    typesObj.put(k, "int");
                } else if (v instanceof Long) {
                    prefsObj.put(k, v);
                    typesObj.put(k, "long");
                } else if (v instanceof String) {
                    prefsObj.put(k, v);
                    typesObj.put(k, "str");
                }
            }
            root.put("prefs", prefsObj);
            root.put("types", typesObj);
            return root.toString(2);
        } catch (Throwable t) {
            return "{}";
        }
    }

    public static String saveBackupToDevice(Context ctx) {
        String json = exportJson(ctx);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        String savedPath = "";
        try {
            File internal = new File(ctx.getFilesDir(), "SH7_backup.json");
            try (FileOutputStream fos = new FileOutputStream(internal)) {
                fos.write(bytes);
            }
            savedPath = internal.getAbsolutePath();
        } catch (Throwable ignored) { }

        try {
            File ext = new File(Environment.getExternalStorageDirectory(), "SH7_backup.json");
            try (FileOutputStream fos = new FileOutputStream(ext)) {
                fos.write(bytes);
            }
            savedPath = ext.getAbsolutePath();
        } catch (Throwable ignored) { }

        return savedPath;
    }

    public static boolean restoreFromDevice(Context ctx) {
        File[] candidates = {
                new File(Environment.getExternalStorageDirectory(), "SH7_backup.json"),
                new File(ctx.getFilesDir(), "SH7_backup.json")
        };
        for (File f : candidates) {
            if (f.exists() && f.length() > 10) {
                try (FileInputStream fis = new FileInputStream(f)) {
                    byte[] data = new byte[(int) f.length()];
                    int n = fis.read(data);
                    if (n > 0 && importJson(ctx, new String(data, 0, n, StandardCharsets.UTF_8))) {
                        return true;
                    }
                } catch (Throwable ignored) { }
            }
        }
        return false;
    }

    public static boolean importJson(Context ctx, String rawJson) {
        try {
            JSONObject root = new JSONObject(rawJson);
            JSONObject prefsObj = root.optJSONObject("prefs");
            JSONObject typesObj = root.optJSONObject("types");
            if (prefsObj == null) return false;

            SharedPreferences sp = ctx.getSharedPreferences("urtv7_prefs", Context.MODE_PRIVATE);
            SharedPreferences.Editor ed = sp.edit();
            Iterator<String> keys = prefsObj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                String t = typesObj != null ? typesObj.optString(k, "") : "";
                Object v = prefsObj.get(k);
                if ("bool".equals(t) || v instanceof Boolean) {
                    ed.putBoolean(k, prefsObj.getBoolean(k));
                } else if ("int".equals(t) || v instanceof Integer) {
                    ed.putInt(k, prefsObj.getInt(k));
                } else if ("long".equals(t) || v instanceof Long) {
                    ed.putLong(k, prefsObj.getLong(k));
                } else if (v instanceof String) {
                    ed.putString(k, (String) v);
                }
            }
            ed.apply();
            Prefs.bumpPhotoUpload(ctx);
            AdhanScheduler.scheduleAll(ctx);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }
}
