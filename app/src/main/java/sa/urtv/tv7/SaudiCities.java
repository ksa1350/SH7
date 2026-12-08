package sa.urtv.tv7;

import android.content.Context;

public class SaudiCities {

    public static class City {
        public final String nameAr;
        public final String nameEn;
        public final double lat;
        public final double lon;

        public City(String nameAr, String nameEn, double lat, double lon) {
            this.nameAr = nameAr;
            this.nameEn = nameEn;
            this.lat = lat;
            this.lon = lon;
        }
    }

    public static final City[] CITIES = {
            new City("جدة", "Jeddah", 21.4858, 39.1925),
            new City("الرياض", "Riyadh", 24.7136, 46.6753),
            new City("مكة المكرمة", "Makkah", 21.3891, 39.8579),
            new City("المدينة المنورة", "Madinah", 24.5247, 39.5692),
            new City("أبها", "Abha", 18.2164, 42.5053),
            new City("خميس مشيط", "Khamis Mushait", 18.3060, 42.7297),
            new City("الدمام", "Dammam", 26.4207, 50.0888),
            new City("الخبر", "Khobar", 26.2172, 50.1971),
            new City("الأحساء", "Al-Ahsa", 25.3800, 49.5888),
            new City("الجبيل", "Jubail", 27.0174, 49.6225),
            new City("الطائف", "Taif", 21.2703, 40.4158),
            new City("بريدة (القصيم)", "Buraidah", 26.3260, 43.9750),
            new City("تبوك", "Tabuk", 28.3838, 36.5550),
            new City("حائل", "Hail", 27.5114, 41.7208),
            new City("جازان", "Jazan", 16.8892, 42.5511),
            new City("نجران", "Najran", 17.4924, 44.1277),
            new City("الباحة", "Al-Baha", 20.0129, 41.4677),
            new City("ينبع", "Yanbu", 24.0895, 38.0618),
            new City("عرعر", "Arar", 30.9753, 41.0381),
            new City("سكاكا (الجوف)", "Sakaka", 29.9697, 40.2064)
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
