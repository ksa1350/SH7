package sa.urtv.tv7;

import android.content.Context;

public class SaudiCities {

    public static class City {
        public final String nameAr;
        public final String nameEn;
        public final double lat;
        public final double lon;
        public final double tz;
        public final int aladhanMethod;   // Official Aladhan API method ID
        public final double fajrAngle;    // Offline astronomical Fajr angle
        public final double ishaAngle;    // Offline astronomical Isha angle (if ishaMin == 0)
        public final int ishaMinAfterMaghrib; // >0 for Umm Al-Qura / Qatar (90 min)

        public City(String nameAr, String nameEn, double lat, double lon, double tz,
                    int aladhanMethod, double fajrAngle, double ishaAngle, int ishaMinAfterMaghrib) {
            this.nameAr = nameAr;
            this.nameEn = nameEn;
            this.lat = lat;
            this.lon = lon;
            this.tz = tz;
            this.aladhanMethod = aladhanMethod;
            this.fajrAngle = fajrAngle;
            this.ishaAngle = ishaAngle;
            this.ishaMinAfterMaghrib = ishaMinAfterMaghrib;
        }
    }

    private static City ksa(String ar, String en, double lat, double lon) {
        return new City(ar, en, lat, lon, 3.0, 4, 18.5, 0.0, 90);
    }

    public static final City[] CITIES = {
            // المملكة العربية السعودية (تقويم أم القرى — Method 4)
            ksa("جدة", "Jeddah", 21.4858, 39.1925),
            ksa("الرياض", "Riyadh", 24.7136, 46.6753),
            ksa("مكة المكرمة", "Makkah", 21.3891, 39.8579),
            ksa("المدينة المنورة", "Madinah", 24.5247, 39.5692),
            ksa("أبها", "Abha", 18.2164, 42.5053),
            ksa("خميس مشيط", "Khamis Mushait", 18.3060, 42.7297),
            ksa("الدمام", "Dammam", 26.4207, 50.0888),
            ksa("الخبر", "Khobar", 26.2172, 50.1971),
            ksa("الأحساء", "Al-Ahsa", 25.3800, 49.5888),
            ksa("القطيف", "Qatif", 26.5196, 50.0115),
            ksa("الجبيل", "Jubail", 27.0174, 49.6225),
            ksa("الطائف", "Taif", 21.2703, 40.4158),
            ksa("بريدة (القصيم)", "Buraidah", 26.3260, 43.9750),
            ksa("تبوك", "Tabuk", 28.3838, 36.5550),
            ksa("حائل", "Hail", 27.5114, 41.7208),
            ksa("جازان", "Jazan", 16.8892, 42.5511),
            ksa("نجران", "Najran", 17.4924, 44.1277),
            ksa("الباحة", "Al-Baha", 20.0129, 41.4677),
            ksa("ينبع", "Yanbu", 24.0895, 38.0618),
            ksa("عرعر", "Arar", 30.9753, 41.0381),
            ksa("سكاكا (الجوف)", "Sakaka", 29.9697, 40.2064),
            // دول الخليج
            new City("الكويت", "Kuwait", 29.3759, 47.9774, 3.0, 9, 18.0, 17.5, 0),
            new City("الدوحة (قطر)", "Doha", 25.2854, 51.5310, 3.0, 10, 18.0, 0.0, 90),
            new City("دبي (الإمارات)", "Dubai", 25.2048, 55.2708, 4.0, 16, 18.2, 18.2, 0),
            new City("المنامة (البحرين)", "Manama", 26.2285, 50.5860, 3.0, 4, 18.5, 0.0, 90),
            new City("مسقط (عُمان)", "Muscat", 23.5880, 58.3829, 4.0, 16, 18.2, 18.2, 0),
            // العراق والشام واليمن
            new City("بغداد (العراق)", "Baghdad", 33.3152, 44.3661, 3.0, 3, 18.0, 17.0, 0),
            new City("البصرة (العراق)", "Basra", 30.5085, 47.7804, 3.0, 3, 18.0, 17.0, 0),
            new City("عمّان (الأردن)", "Amman", 31.9454, 35.9284, 3.0, 23, 18.0, 18.0, 0),
            new City("صنعاء (اليمن)", "Sanaa", 15.3694, 44.1910, 3.0, 4, 18.5, 0.0, 90),
            new City("بيروت (لبنان)", "Beirut", 33.8938, 35.5018, 2.0, 5, 19.5, 17.5, 0),
            new City("دمشق (سوريا)", "Damascus", 33.5138, 36.2765, 3.0, 5, 19.5, 17.5, 0),
            new City("القدس (فلسطين)", "Jerusalem", 31.7683, 35.2137, 2.0, 5, 19.5, 17.5, 0),
            // مصر والسودان والمغرب العربي
            new City("القاهرة (مصر)", "Cairo", 30.0444, 31.2357, 2.0, 5, 19.5, 17.5, 0),
            new City("الخرطوم (السودان)", "Khartoum", 15.5007, 32.5599, 2.0, 5, 19.5, 17.5, 0),
            new City("طرابلس (ليبيا)", "Tripoli", 32.8872, 13.1913, 2.0, 5, 19.5, 17.5, 0),
            new City("تونس", "Tunis", 36.8065, 10.1815, 1.0, 18, 18.0, 18.0, 0),
            new City("الجزائر", "Algiers", 36.7538, 3.0588, 1.0, 19, 18.0, 17.0, 0),
            new City("الدار البيضاء (المغرب)", "Casablanca", 33.5731, -7.5898, 1.0, 21, 19.0, 17.0, 0),
            new City("الرباط (المغرب)", "Rabat", 34.0209, -6.8416, 1.0, 21, 19.0, 17.0, 0)
    };

    public static City get(int idx) {
        if (idx < 0 || idx >= CITIES.length) return CITIES[0];
        return CITIES[idx];
    }

    public static City current(Context ctx) {
        return get(ctx == null ? 0 : Prefs.getCityIndex(ctx));
    }

    public static String[] namesAr() {
        String[] arr = new String[CITIES.length];
        for (int i = 0; i < CITIES.length; i++) arr[i] = CITIES[i].nameAr;
        return arr;
    }
}
