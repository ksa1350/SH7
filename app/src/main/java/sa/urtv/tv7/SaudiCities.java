package sa.urtv.tv7;

import android.content.Context;

public class SaudiCities {

    public static class City {
        public final String nameAr;
        public final String nameEn;
        public final double lat;
        public final double lon;
        public final double tz;

        public City(String nameAr, String nameEn, double lat, double lon, double tz) {
            this.nameAr = nameAr;
            this.nameEn = nameEn;
            this.lat = lat;
            this.lon = lon;
            this.tz = tz;
        }
    }

    public static final City[] CITIES = {
            // المملكة العربية السعودية
            new City("جدة", "Jeddah", 21.4858, 39.1925, 3.0),
            new City("الرياض", "Riyadh", 24.7136, 46.6753, 3.0),
            new City("مكة المكرمة", "Makkah", 21.3891, 39.8579, 3.0),
            new City("المدينة المنورة", "Madinah", 24.5247, 39.5692, 3.0),
            new City("أبها", "Abha", 18.2164, 42.5053, 3.0),
            new City("خميس مشيط", "Khamis Mushait", 18.3060, 42.7297, 3.0),
            new City("الدمام", "Dammam", 26.4207, 50.0888, 3.0),
            new City("الخبر", "Khobar", 26.2172, 50.1971, 3.0),
            new City("الأحساء", "Al-Ahsa", 25.3800, 49.5888, 3.0),
            new City("القطيف", "Qatif", 26.5196, 50.0115, 3.0),
            new City("الجبيل", "Jubail", 27.0174, 49.6225, 3.0),
            new City("الطائف", "Taif", 21.2703, 40.4158, 3.0),
            new City("بريدة (القصيم)", "Buraidah", 26.3260, 43.9750, 3.0),
            new City("تبوك", "Tabuk", 28.3838, 36.5550, 3.0),
            new City("حائل", "Hail", 27.5114, 41.7208, 3.0),
            new City("جازان", "Jazan", 16.8892, 42.5511, 3.0),
            new City("نجران", "Najran", 17.4924, 44.1277, 3.0),
            new City("الباحة", "Al-Baha", 20.0129, 41.4677, 3.0),
            new City("ينبع", "Yanbu", 24.0895, 38.0618, 3.0),
            new City("عرعر", "Arar", 30.9753, 41.0381, 3.0),
            new City("سكاكا (الجوف)", "Sakaka", 29.9697, 40.2064, 3.0),
            // دول الخليج والعالم العربي
            new City("الكويت", "Kuwait", 29.3759, 47.9774, 3.0),
            new City("الدوحة (قطر)", "Doha", 25.2854, 51.5310, 3.0),
            new City("دبي (الإمارات)", "Dubai", 25.2048, 55.2708, 4.0),
            new City("المنامة (البحرين)", "Manama", 26.2285, 50.5860, 3.0),
            new City("مسقط (عُمان)", "Muscat", 23.5880, 58.3829, 4.0),
            new City("القاهرة (مصر)", "Cairo", 30.0444, 31.2357, 2.0),
            new City("بغداد (العراق)", "Baghdad", 33.3152, 44.3661, 3.0),
            new City("عمّان (الأردن)", "Amman", 31.9454, 35.9284, 3.0),
            new City("الجزائر", "Algiers", 36.7538, 3.0588, 1.0),
            new City("طرابلس (ليبيا)", "Tripoli", 32.8872, 13.1913, 2.0),
            new City("الدار البيضاء (المغرب)", "Casablanca", 33.5731, -7.5898, 1.0),
            new City("الرباط (المغرب)", "Rabat", 34.0209, -6.8416, 1.0),
            new City("تونس", "Tunis", 36.8065, 10.1815, 1.0),
            new City("صنعاء (اليمن)", "Sanaa", 15.3694, 44.1910, 3.0),
            new City("الخرطوم (السودان)", "Khartoum", 15.5007, 32.5599, 2.0),
            new City("بيروت (لبنان)", "Beirut", 33.8938, 35.5018, 2.0),
            new City("دمشق (سوريا)", "Damascus", 33.5138, 36.2765, 3.0),
            new City("القدس (فلسطين)", "Jerusalem", 31.7683, 35.2137, 2.0)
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
