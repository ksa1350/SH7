package sa.urtv.tv7;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import java.util.Calendar;

public class AdhanScheduler {

    private static final String TAG = "UrTV7Scheduler";
    public static final String ACTION_PRAYER_ALARM = "sa.urtv.tv7.ACTION_PRAYER_ALARM";
    public static final String ACTION_MIDNIGHT_RESYNC = "sa.urtv.tv7.ACTION_MIDNIGHT_RESYNC";

    public static void scheduleAll(Context ctx) {
        Context app = ctx.getApplicationContext();
        AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        long now = System.currentTimeMillis();
        Calendar cal = Calendar.getInstance();
        int[] todayMins = PrayerCalculator.getTodayMinutes(app);

        long nextTrigger = Long.MAX_VALUE;
        boolean nextIsAdhan = true;
        String nextPrayer = "";

        int[] iqamaWait = PrayerCalculator.getIqamaWaitArray(app);
        for (int i = 0; i < todayMins.length; i++) {
            long adhanMs = minuteOfDayToMs(cal, todayMins[i]);
            if (adhanMs > now + 1500L && adhanMs < nextTrigger) {
                nextTrigger = adhanMs;
                nextIsAdhan = true;
                nextPrayer = PrayerCalculator.NAMES[i];
            }
            long iqamaMs = minuteOfDayToMs(cal, todayMins[i] + iqamaWait[i]);
            if (iqamaMs > now + 1500L && iqamaMs < nextTrigger) {
                nextTrigger = iqamaMs;
                nextIsAdhan = false;
                nextPrayer = PrayerCalculator.NAMES[i];
            }
        }

        if (nextTrigger == Long.MAX_VALUE) {
            Calendar tmr = (Calendar) cal.clone();
            tmr.add(Calendar.DAY_OF_MONTH, 1);
            int[] tmrMins = PrayerCalculator.computeAstroFor(app, tmr);
            nextTrigger = minuteOfDayToMs(tmr, tmrMins[0]);
            nextIsAdhan = true;
            nextPrayer = PrayerCalculator.NAMES[0];
        }

        Intent intent = new Intent(app, AdhanAlarmReceiver.class);
        intent.setAction(ACTION_PRAYER_ALARM);
        intent.putExtra("isAdhan", nextIsAdhan);
        intent.putExtra("prayerName", nextPrayer);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getBroadcast(app, 9000, intent, flags);
        setExactAlarm(am, nextTrigger, pi);
        Log.i(TAG, "Scheduled next " + (nextIsAdhan ? "ADHAN" : "IQAMA") + " (" + nextPrayer + ") in " + ((nextTrigger - now) / 1000L) + "s");

        // Daily resync at 00:05
        Calendar midnight = (Calendar) cal.clone();
        midnight.add(Calendar.DAY_OF_MONTH, 1);
        midnight.set(Calendar.HOUR_OF_DAY, 0);
        midnight.set(Calendar.MINUTE, 5);
        midnight.set(Calendar.SECOND, 0);
        midnight.set(Calendar.MILLISECOND, 0);
        Intent mIntent = new Intent(app, AdhanAlarmReceiver.class);
        mIntent.setAction(ACTION_MIDNIGHT_RESYNC);
        PendingIntent mpi = PendingIntent.getBroadcast(app, 9001, mIntent, flags);
        setExactAlarm(am, midnight.getTimeInMillis(), mpi);
    }

    private static void setExactAlarm(AlarmManager am, long whenMs, PendingIntent pi) {
        try {
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenMs, pi);
                } else {
                    am.set(AlarmManager.RTC_WAKEUP, whenMs, pi);
                }
                return;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenMs, pi);
            } else {
                am.setExact(AlarmManager.RTC_WAKEUP, whenMs, pi);
            }
        } catch (Throwable t) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenMs, pi);
                } else {
                    am.set(AlarmManager.RTC_WAKEUP, whenMs, pi);
                }
            } catch (Throwable ignored) { }
        }
    }

    private static long minuteOfDayToMs(Calendar baseDay, int totalMin) {
        Calendar c = (Calendar) baseDay.clone();
        c.set(Calendar.HOUR_OF_DAY, (totalMin / 60) % 24);
        c.set(Calendar.MINUTE, totalMin % 60);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }
}
