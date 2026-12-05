package sa.urtv.tv7;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.PowerManager;

public class AdhanAlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        Context app = context.getApplicationContext();

        PowerManager pm = (PowerManager) app.getSystemService(Context.POWER_SERVICE);
        PowerManager.WakeLock wl = pm != null
                ? pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "urtv7:adhan")
                : null;
        if (wl != null) {
            try { wl.acquire(10000L); } catch (Exception ignored) { }
        }

        if (AdhanScheduler.ACTION_PRAYER_ALARM.equals(action)) {
            boolean isAdhan = intent.getBooleanExtra("isAdhan", true);
            String prayerName = intent.getStringExtra("prayerName");
            if (prayerName == null) prayerName = "الصلاة";
            PrayerCalculator.triggerAlert(app, isAdhan, prayerName);
            AdhanScheduler.scheduleAll(app);
        } else {
            new Thread(() -> PrayerSyncHelper.syncFromRelayOrDirect(app), "urtv7-prayer-sync").start();
            AdhanScheduler.scheduleAll(app);
        }
    }
}
