package sa.urtv.tv7;

import android.icu.util.IslamicCalendar;

import java.util.Calendar;

public class HijriDate {

    private static final String[] MONTHS = {
            "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
            "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
            "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    };

    public static String todayArabic() {
        try {
            IslamicCalendar ic = new IslamicCalendar();
            ic.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
            int day = ic.get(Calendar.DAY_OF_MONTH);
            int month = ic.get(Calendar.MONTH);
            int year = ic.get(Calendar.YEAR);
            String mName = (month >= 0 && month < MONTHS.length) ? MONTHS[month] : "";
            return day + " " + mName + " " + year + " هـ";
        } catch (Throwable t) {
            return "";
        }
    }
}
