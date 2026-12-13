package sa.urtv.tv7;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.util.Calendar;
import java.util.Locale;

public class PrayerCalculator {

    public static final String[] NAMES = {"الفجر", "الظهر", "العصر", "المغرب", "العشاء"};
    public static final int[] IQAMA_WAIT = {20, 15, 15, 10, 15};

    public static class PrayerInfo {
        public final String summaryLine;
        public final String nextLine;
        public final String activeAlert;

        public PrayerInfo(String summaryLine, String nextLine, String activeAlert) {
            this.summaryLine = summaryLine;
            this.nextLine = nextLine;
            this.activeAlert = activeAlert;
        }
    }

    private static final double TZ = 3.0;

    public static String todayKey() {
        Calendar cal = Calendar.getInstance();
        return cal.get(Calendar.YEAR) + "-" + (cal.get(Calendar.MONTH) + 1) + "-" + cal.get(Calendar.DAY_OF_MONTH);
    }

    public static String cacheKey(Context ctx) {
        int cityIdx = ctx == null ? 0 : Prefs.getCityIndex(ctx);
        return todayKey() + ":c" + cityIdx;
    }

    public static int[] getIqamaWaitArray(Context ctx) {
        int mode = ctx == null ? 0 : Prefs.getIqamaMode(ctx);
        if (mode == 1) return new int[]{10, 10, 10, 10, 10};
        if (mode == 2) return new int[]{15, 15, 15, 15, 15};
        if (mode == 3) return new int[]{20, 20, 20, 20, 20};
        return IQAMA_WAIT;
    }

    public static int[] getTodayMinutes(Context ctx) {
        Calendar cal = Calendar.getInstance();
        int[] mins = Prefs.getCachedPrayerTimes(ctx, cacheKey(ctx));
        if (mins == null || mins[0] < 0) {
            SaudiCities.City city = SaudiCities.current(ctx);
            mins = computeAstro(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH), city);
        }
        return mins;
    }

    public static int[] computeAstroFor(Calendar cal) {
        SaudiCities.City city = SaudiCities.get(0);
        return computeAstro(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH), city);
    }

    public static int[] computeAstroFor(Context ctx, Calendar cal) {
        SaudiCities.City city = SaudiCities.current(ctx);
        return computeAstro(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH), city);
    }

    public static String[] getFormattedSchedule(Context ctx) {
        int[] mins = getTodayMinutes(ctx);
        int[] iqama = getIqamaWaitArray(ctx);
        boolean use24h = Prefs.is24h(ctx);
        String[] rows = new String[NAMES.length];
        for (int i = 0; i < NAMES.length; i++) {
            rows[i] = NAMES[i] + "   |   الأذان: " + fmt(mins[i], use24h)
                    + "   •   الإقامة: " + fmt(mins[i] + iqama[i], use24h);
        }
        return rows;
    }

    public static void triggerAlert(Context ctx, boolean isAdhan, String prayerName) {
        triggerAlertTag(ctx, (isAdhan ? "ADHAN:" : "IQAMA:") + prayerName);
    }

    public static void triggerAlertTag(Context ctx, String alertTag) {
        Context app = ctx.getApplicationContext();
        String key = todayKey() + ":" + alertTag;
        if (key.equals(Prefs.getLastAlertKey(app))) return;
        Prefs.setLastAlertKey(app, key);

        if (alertTag.startsWith("ADHAN:")) {
            String prayerName = alertTag.substring(6);
            if (Prefs.isAdhanSound(app)) {
                AdhanPlayer.playAdhan(app);
                boolean isIftar = Prefs.isRamadanMode(app) && "المغرب".equals(prayerName);
                try {
                    android.content.Intent oi = new android.content.Intent(app, AdhanOverlayActivity.class);
                    oi.putExtra(AdhanOverlayActivity.EXTRA_PRAYER, prayerName);
                    oi.putExtra(AdhanOverlayActivity.EXTRA_RAMADAN_IFTAR, isIftar);
                    oi.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    app.startActivity(oi);
                } catch (Throwable ignored) { }
            }
        } else if (alertTag.startsWith("IQAMA:")) {
            String prayerName = alertTag.substring(6);
            if (Prefs.isIqamaSound(app)) {
                PcmAudioEngine.playSfx(app, PcmAudioEngine.SFX_IQAMA);
                showToast(app, "🕌 حان الآن وقت إقامة صلاة " + prayerName);
            }
        } else if (alertTag.startsWith("PRE:")) {
            String prayerName = alertTag.substring(4);
            if (Prefs.isPreAdhanAlert(app)) {
                PcmAudioEngine.playSfx(app, PcmAudioEngine.SFX_PRE_ADHAN);
                showToast(app, "⏰ باقي 5 دقائق على أذان " + prayerName);
            }
        } else if (alertTag.startsWith("IMSAK:")) {
            if (Prefs.isRamadanMode(app)) {
                PcmAudioEngine.playSfx(app, PcmAudioEngine.SFX_PRE_ADHAN);
                showToast(app, "🌙 تنبيه الإمساك — باقي 15 دقيقة على أذان الفجر");
            }
        }
    }

    private static void showToast(Context app, String msg) {
        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(app, msg, Toast.LENGTH_LONG).show());
    }

    public static void checkAndTriggerIfDue(Context ctx) {
        PrayerInfo info = calculateToday(ctx);
        if (info.activeAlert != null) {
            triggerAlertTag(ctx, info.activeAlert);
        }
    }

    public static PrayerInfo calculateToday(Context ctx) {
        Calendar cal = Calendar.getInstance();
        int nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
        int nowSec = cal.get(Calendar.SECOND);
        boolean use24h = Prefs.is24h(ctx);
        boolean ramadan = Prefs.isRamadanMode(ctx);
        boolean preAlert = Prefs.isPreAdhanAlert(ctx);

        int[] mins = getTodayMinutes(ctx);
        int[] iqamaWait = getIqamaWaitArray(ctx);

        String summary = String.format(Locale.US,
                "الفجر %s  •  الظهر %s  •  العصر %s  •  المغرب %s  •  العشاء %s",
                fmt(mins[0], use24h), fmt(mins[1], use24h), fmt(mins[2], use24h),
                fmt(mins[3], use24h), fmt(mins[4], use24h));

        String activeAlert = null;
        String nextLine = null;

        for (int i = 0; i < mins.length; i++) {
            int diffSince = nowMin - mins[i];
            if (diffSince == 0 && nowSec < 45) {
                activeAlert = "ADHAN:" + NAMES[i];
            } else if (diffSince == iqamaWait[i] && nowSec < 45) {
                activeAlert = "IQAMA:" + NAMES[i];
            } else if (preAlert && diffSince == -5 && nowSec < 45) {
                activeAlert = "PRE:" + NAMES[i];
            } else if (ramadan && i == 0 && diffSince == -15 && nowSec < 45) {
                activeAlert = "IMSAK:الفجر";
            }

            if (diffSince >= 0 && diffSince < iqamaWait[i]) {
                int remMin = iqamaWait[i] - diffSince - 1;
                int remSec = 60 - nowSec;
                if (remSec == 60) { remSec = 0; remMin++; }
                nextLine = String.format(Locale.US,
                        "🕌 حان وقت %s  •  متبقي على الإقامة: %d:%02d د",
                        NAMES[i], remMin, remSec);
                break;
            }
        }

        if (nextLine == null) {
            int nextIdx = 0;
            int diffMin = -1;
            for (int i = 0; i < mins.length; i++) {
                if (mins[i] > nowMin) {
                    nextIdx = i;
                    diffMin = mins[i] - nowMin;
                    break;
                }
            }
            if (diffMin < 0) {
                nextIdx = 0;
                diffMin = (24 * 60 - nowMin) + mins[0];
            }
            int h = diffMin / 60;
            int m = diffMin % 60;
            String remStr = (h > 0 ? h + " س و " : "") + m + " د";
            String prefix = "الصلاة القادمة: ";
            if (ramadan && nextIdx == 3) prefix = "🌙 متبقي على الإفطار (";
            else if (ramadan && nextIdx == 0) prefix = "🌙 الإمساك والفجر (";

            if (ramadan && (nextIdx == 3 || nextIdx == 0)) {
                nextLine = prefix + fmt(mins[nextIdx], use24h) + ") • بعد " + remStr;
            } else {
                nextLine = "الصلاة القادمة: " + NAMES[nextIdx] + " (" + fmt(mins[nextIdx], use24h) + ") • بعد " + remStr;
            }
        }

        return new PrayerInfo(summary, nextLine, activeAlert);
    }

    public static int parseHHMM(String hhmm) {
        String clean = hhmm.trim().split(" ")[0];
        String[] p = clean.split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }

    private static int[] computeAstro(int year, int month, int day, SaudiCities.City city) {
        double jd = julianDay(year, month, day) - city.lon / 360.0;
        double[] sun = sunPosition(jd);
        double decl = sun[0];
        double eqt = sun[1];

        double noon = 12.0 + city.tz - city.lon / 15.0 - eqt;
        double fajr = noon - hourAngle(city.fajrAngle, decl, city.lat) / 15.0;
        double dhuhr = noon + (1.0 / 60.0);
        double asr = noon + asrHourAngle(decl, city.lat) / 15.0;
        double maghrib = noon + hourAngle(0.833, decl, city.lat) / 15.0;
        double isha = city.ishaMinAfterMaghrib > 0
                ? (maghrib + city.ishaMinAfterMaghrib / 60.0)
                : (noon + hourAngle(city.ishaAngle > 0 ? city.ishaAngle : 17.5, decl, city.lat) / 15.0);

        return new int[]{
                toMinutes(fajr),
                toMinutes(dhuhr),
                toMinutes(asr),
                toMinutes(maghrib),
                toMinutes(isha)
        };
    }

    private static int toMinutes(double hours) {
        double h = ((hours % 24.0) + 24.0) % 24.0;
        return (int) Math.round(h * 60.0) % 1440;
    }

    public static String fmt(int totalMin, boolean use24h) {
        int m24 = ((totalMin % 1440) + 1440) % 1440;
        int h = m24 / 60;
        int m = m24 % 60;
        if (use24h) {
            return String.format(Locale.US, "%02d:%02d", h, m);
        }
        String ampm = (h >= 12) ? "م" : "ص";
        int h12 = h % 12;
        if (h12 == 0) h12 = 12;
        return String.format(Locale.US, "%d:%02d %s", h12, m, ampm);
    }

    private static double julianDay(int y, int m, int d) {
        if (m <= 2) { y -= 1; m += 12; }
        int a = y / 100;
        int b = 2 - a + a / 4;
        return Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + d + b - 1524.5;
    }

    private static double[] sunPosition(double jd) {
        double d = jd - 2451545.0;
        double g = Math.toRadians(fixDeg(357.529 + 0.98560028 * d));
        double q = fixDeg(280.459 + 0.98564736 * d);
        double l = Math.toRadians(fixDeg(q + 1.915 * Math.sin(g) + 0.020 * Math.sin(2 * g)));
        double e = Math.toRadians(23.439 - 0.00000036 * d);
        double ra = Math.toDegrees(Math.atan2(Math.cos(e) * Math.sin(l), Math.cos(l))) / 15.0;
        double decl = Math.asin(Math.sin(e) * Math.sin(l));
        double eqt = q / 15.0 - fixHour(ra);
        if (eqt > 12.0) eqt -= 24.0;
        if (eqt < -12.0) eqt += 24.0;
        return new double[]{decl, eqt};
    }

    private static double hourAngle(double angleDeg, double declRad, double latDeg) {
        double latRad = Math.toRadians(latDeg);
        double num = -Math.sin(Math.toRadians(angleDeg)) - Math.sin(latRad) * Math.sin(declRad);
        double den = Math.cos(latRad) * Math.cos(declRad);
        double val = Math.max(-1.0, Math.min(1.0, num / den));
        return Math.toDegrees(Math.acos(val));
    }

    private static double asrHourAngle(double declRad, double latDeg) {
        double latRad = Math.toRadians(latDeg);
        double angle = -Math.atan(1.0 / (1.0 + Math.tan(Math.abs(latRad - declRad))));
        double num = Math.sin(angle) - Math.sin(latRad) * Math.sin(declRad);
        double den = Math.cos(latRad) * Math.cos(declRad);
        double val = Math.max(-1.0, Math.min(1.0, num / den));
        return Math.toDegrees(Math.acos(val));
    }

    private static double fixDeg(double a) {
        a = a % 360.0;
        return a < 0 ? a + 360.0 : a;
    }

    private static double fixHour(double a) {
        a = a % 24.0;
        return a < 0 ? a + 24.0 : a;
    }
}
