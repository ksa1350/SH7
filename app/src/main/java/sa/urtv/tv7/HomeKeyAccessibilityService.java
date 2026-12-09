package sa.urtv.tv7;

import android.accessibilityservice.AccessibilityService;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

public class HomeKeyAccessibilityService extends AccessibilityService {

    private static volatile HomeKeyAccessibilityService instance;
    private final Handler main = new Handler(Looper.getMainLooper());
    private BroadcastReceiver homeReceiver;
    private long lastRedirectMs = 0L;

    private final Runnable bgPrayerCheck = new Runnable() {
        @Override
        public void run() {
            PrayerCalculator.checkAndTriggerIfDue(HomeKeyAccessibilityService.this);
            main.postDelayed(this, 20000L);
        }
    };

    public static boolean isConnected() {
        return instance != null;
    }

    public static void goHome(Context c) {
        if (HomeActivity.isForeground) return;
        Intent home = new Intent(Intent.ACTION_MAIN);
        home.addCategory(Intent.CATEGORY_HOME);
        home.setClass(c, HomeActivity.class);
        home.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        c.startActivity(home);
    }

    public static void performBack() {
        HomeKeyAccessibilityService s = instance;
        if (s != null) {
            s.performGlobalAction(GLOBAL_ACTION_BACK);
        }
    }

    @Override
    protected void onServiceConnected() {
        instance = this;
        AdhanScheduler.scheduleAll(this);
        main.removeCallbacks(bgPrayerCheck);
        main.postDelayed(bgPrayerCheck, 5000L);

        if (homeReceiver == null) {
            homeReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context c, Intent i) {
                    if (Intent.ACTION_CLOSE_SYSTEM_DIALOGS.equals(i.getAction())
                            && "homekey".equals(i.getStringExtra("reason"))) {
                        // Let the system HOME resolver bring HomeActivity to front; only recover if hijacked.
                        main.postDelayed(() -> {
                            if (!HomeActivity.isForeground) {
                                goHome(HomeKeyAccessibilityService.this);
                            }
                        }, 380);
                    }
                }
            };
            try {
                IntentFilter f = new IntentFilter(Intent.ACTION_CLOSE_SYSTEM_DIALOGS);
                if (android.os.Build.VERSION.SDK_INT >= 33) {
                    registerReceiver(homeReceiver, f, Context.RECEIVER_EXPORTED);
                } else {
                    registerReceiver(homeReceiver, f);
                }
            } catch (Throwable ignored) { }
        }
    }

    private void triggerGoHome() {
        if (HomeActivity.isForeground) return;
        long now = System.currentTimeMillis();
        if (now - lastRedirectMs < 1800L) return;
        lastRedirectMs = now;
        main.post(() -> goHome(this));
    }

    @Override
    protected boolean onKeyEvent(KeyEvent event) {
        return false;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        if (event.getPackageName() != null && event.getClassName() != null) {
            String pkg = event.getPackageName().toString();
            String cls = event.getClassName().toString();
            // Never fight with our own app screens or Android system dialogs/volume/overlays!
            if (getPackageName().equals(pkg) || cls.contains("Dialog") || cls.contains("Toast") || cls.contains("Popup") || cls.contains("Volume")) {
                return;
            }
            boolean isStockLauncherPkg = "com.cultraview.launcher.technical.hs551".equals(pkg)
                    || "com.google.android.tvlauncher".equals(pkg)
                    || "com.google.android.apps.tv.launcherx".equals(pkg)
                    || "com.google.android.leanbacklauncher".equals(pkg)
                    || "com.mitv.tvhome".equals(pkg)
                    || "com.xiaomi.tv.launcher".equals(pkg);
            boolean isMainActivity = cls.contains("MainActivity") || cls.contains("Launcher") || cls.contains("HomeActivity");
            if (("com.google.android.gms".equals(pkg) && cls.contains("LockscreenActivity"))
                    || (isStockLauncherPkg && isMainActivity)) {
                triggerGoHome();
            }
        }
    }

    @Override
    public void onInterrupt() { }

    @Override
    public boolean onUnbind(Intent intent) {
        instance = null;
        main.removeCallbacks(bgPrayerCheck);
        if (homeReceiver != null) {
            try { unregisterReceiver(homeReceiver); } catch (RuntimeException ignored) {}
            homeReceiver = null;
        }
        return super.onUnbind(intent);
    }
}
