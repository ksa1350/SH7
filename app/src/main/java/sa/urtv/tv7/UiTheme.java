package sa.urtv.tv7;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;

public class UiTheme {

    public static final String[] THEME_NAMES = {
            "أزرق ليلي هادئ (الكلاسيكي)",
            "نيون أزرق ملكي (سفير)",
            "سماوي ضبابي هادئ",
            "أخضر مريمية هادئ",
            "لافندر ليلي هادئ",
            "رملي لؤلؤي هادئ",
            "وردي غباري هادئ",
            "أزرق بترولي هادئ",
            "رمادي سحابي هادئ",
            "ذهبي الاتحاد الملكي",
            "أسود سينمائي فخم (OLED)"
    };

    public static final String[] SHAPE_NAMES = {
            "زجاجي مستدير",
            "مربع منحني حديث",
            "شفاف نيون",
            "كبسولة دائرية"
    };

    public static final String[] TRANS_NAMES = {
            "تلاشي ناعم (Fade)",
            "انزلاق جانبي (Slide)",
            "تكبير سينمائي (Zoom)",
            "خلفية ثابتة (Static)"
    };

    public static final String[] WALL_SOURCE_NAMES = {
            "الكل (التراث + صورك)",
            "الخلفيات السعودية فقط",
            "صورك المرفوعة فقط"
    };

    public static final String[] DIMMER_NAMES = {
            "فاتح مشرق",
            "متوازن (افتراضي)",
            "داكن مريح للعين"
    };

    public static final String[] CLOCK_SIZE_NAMES = {
            "كبير بارز",
            "متوسط أنيق",
            "مدمج"
    };

    public static final String[] VOICE_NAMES = {
            "الحرم المكي — رمضان سعد",
            "الحرم المكي — نايف فيده",
            "الشيخ ناصر القطامي"
    };

    public static final String[] IQAMA_MODE_NAMES = {
            "القياسي (20ف / 15ظ / 10م)",
            "سريع (10 د للكل)",
            "متوسط (15 د للكل)",
            "ممتد (20 د للكل)"
    };

    public static final String[] CLUB_PRESETS = {
            "⚽ نادي الاتحاد • جدة",
            "⚽ نادي الهلال • الرياض",
            "⚽ نادي النصر • الرياض",
            "⚽ نادي الأهلي • جدة",
            "🇸🇦 المنتخب السعودي"
    };

    public static class Palette {
        public final int bgFill;
        public final int stroke;
        public final int accent;
        public final int panelTop;
        public final int panelBot;

        public Palette(int bgFill, int stroke, int accent, int panelTop, int panelBot) {
            this.bgFill = bgFill;
            this.stroke = stroke;
            this.accent = accent;
            this.panelTop = panelTop;
            this.panelBot = panelBot;
        }
    }

    private static final Palette[] PALETTES = {
            new Palette(0x9E0B1424, 0x3893C5FD, 0xFF60A5FA, 0xFF061021, 0xFF0C1D3A), // 0 Classic Night Blue (calm frosted)
            new Palette(0x9609235C, 0x6860A5FA, 0xFF7DD3FC, 0xFF05153D, 0xFF0B2F78), // 1 Electric Sapphire Neon
            new Palette(0x96111E2D, 0x3A93C5FD, 0xFF93C5FD, 0xFF0B1522, 0xFF15273D), // 2 Misty Glacier Sky
            new Palette(0x960E1F1B, 0x3A86EFAC, 0xFFA7F3D0, 0xFF081411, 0xFF102822), // 3 Calm Sage Mint
            new Palette(0x9618142B, 0x3AC4B5FD, 0xFFDDD6FE, 0xFF0E0B1D, 0xFF1D173A), // 4 Calm Dusk Lavender
            new Palette(0x961D1712, 0x3AE7D3B8, 0xFFE7D3B8, 0xFF140F0B, 0xFF281F16), // 5 Calm Pearl Sand
            new Palette(0x9620141B, 0x3AF4B6C2, 0xFFFBCFE8, 0xFF160B11, 0xFF2B1722), // 6 Calm Dusty Rose
            new Palette(0x960C1E24, 0x3A5EEAD4, 0xFF99F6E4, 0xFF07151A, 0xFF0F2B33), // 7 Calm Teal Mist
            new Palette(0x9E141821, 0x36CBD5E1, 0xFFE2E8F0, 0xFF0B0E14, 0xFF181E2B), // 8 Nordic Slate Gray
            new Palette(0x9C17130A, 0x44FBBF24, 0xFFFBBF24, 0xFF120E06, 0xFF251B0A), // 9 Royal Ittihad Gold
            new Palette(0xD605070B, 0x2EFFFFFF, 0xFFF8FAFC, 0xFF030508, 0xFF0C1018)  // 10 OLED Cinema Black
    };

    public static Palette palette(Context c) {
        int idx = Math.abs(Prefs.getThemeColor(c)) % PALETTES.length;
        return PALETTES[idx];
    }

    public static float cardCornerRadius(int shape) {
        if (shape == 1) return 10f;
        if (shape == 3) return 44f;
        if (shape == 2) return 22f;
        return 26f;
    }

    public static int cardFillForShape(Palette p, int shape) {
        if (shape == 2) return (p.bgFill & 0x00FFFFFF) | 0x42000000;
        return p.bgFill;
    }

    public static GradientDrawable makeCardBg(Context c, boolean focused) {
        Palette p = palette(c);
        int shape = Prefs.getCardShape(c);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(focused ? ((p.bgFill & 0x00FFFFFF) | 0xE6000000) : cardFillForShape(p, shape));
        int normalW = (shape == 2) ? 2 : 1;
        gd.setStroke(focused ? 3 : normalW, focused ? p.accent : p.stroke);
        gd.setCornerRadius(cardCornerRadius(shape));
        return gd;
    }

    public static GradientDrawable makeDockCardBg(Context c, boolean focused) {
        Palette p = palette(c);
        int shape = Prefs.getCardShape(c);
        float r = shape == 1 ? 10f : (shape == 3 ? 52f : (shape == 2 ? 20f : 24f));
        GradientDrawable gd = new GradientDrawable();
        int normalFill = (shape == 2) ? 0x330B1220 : cardFillForShape(p, shape);
        int focusFill = (p.bgFill & 0x00FFFFFF) | 0xE6000000;
        gd.setColor(focused ? focusFill : normalFill);
        int normalW = (shape == 2) ? 2 : 1;
        gd.setStroke(focused ? 3 : normalW, focused ? p.accent : p.stroke);
        gd.setCornerRadius(r);
        return gd;
    }

    public static int dimmerScrimColor(Context c) {
        int d = Prefs.getWallDimmer(c);
        if (d == 0) return 0x38050810;
        if (d == 2) return 0xB804060D;
        return 0x72050810;
    }
}
