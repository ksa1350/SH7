package sa.urtv.tv7;

import android.content.Context;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class QuestionBank {

    public static final String CAT_ALL = "all";
    public static final String CAT_SAUDI = "saudi";
    public static final String CAT_ISLAMIC = "islamic";
    public static final String CAT_SPORTS = "sports";
    public static final String CAT_GEO = "geo";
    public static final String CAT_SCIENCE = "science";
    public static final String CAT_PROVERB = "proverb";

    public static final String[] CAT_IDS = {CAT_ALL, CAT_SAUDI, CAT_ISLAMIC, CAT_SPORTS, CAT_GEO, CAT_SCIENCE, CAT_PROVERB};
    public static final String[] CAT_NAMES = {
            "منوّعة (الكل)",
            "السعودية والوطن 🇸🇦",
            "دينية وإسلامية 🕌",
            "رياضة وكرة قدم ⚽",
            "جغرافيا وعواصم 🌍",
            "علوم وذكاء 🔬",
            "أمثال وتراث 📜"
    };

    public static String categoryTitle(String id) {
        for (int i = 0; i < CAT_IDS.length; i++) {
            if (CAT_IDS[i].equals(id)) return CAT_NAMES[i];
        }
        return CAT_NAMES[0];
    }

    private static final Random RND = new Random();
    private static final Set<String> SESSION_SEEN = new LinkedHashSet<>();
    private static boolean loadedFromPrefs = false;

    public static final GameRoom.Question[] SAUDI_BANK = {
            new GameRoom.Question("ما هي عاصمة المملكة العربية السعودية؟", new String[]{"جدة", "الدمام", "الرياض", "مكة"}, 2, "riyadh"),
            new GameRoom.Question("أين تقع مدينة العُلا التاريخية ومقابر مدائن صالح؟", new String[]{"المدينة المنورة", "عسير", "حائل", "القصيم"}, 0, "alula"),
            new GameRoom.Question("في أي مدينة يقع برج المملكة وبرج الفيصلية؟", new String[]{"جدة", "مكة", "الرياض", "الخبر"}, 2, "riyadh"),
            new GameRoom.Question("ما هي أكبر مدينة ساحلية سعودية على البحر الأحمر؟", new String[]{"ينبع", "جدة", "جازان", "ضباء"}, 1, "alula"),
            new GameRoom.Question("متى يُحتفل باليوم الوطني السعودي كل عام؟", new String[]{"23 سبتمبر", "22 فبراير", "11 مارس", "1 يناير"}, 0, "riyadh"),
            new GameRoom.Question("متى يُحتفل بيوم التأسيس السعودي كل عام؟", new String[]{"23 سبتمبر", "22 فبراير", "14 أغسطس", "10 مايو"}, 1, "alula"),
            new GameRoom.Question("أي مدينة سعودية تُعرف بـ «عروس البحر الأحمر»؟", new String[]{"الخبر", "ينبع", "جدة", "أملج"}, 2, "riyadh"),
            new GameRoom.Question("ما اسم أكبر حقل نفط تقليدي بري في العالم ويقع شرق السعودية؟", new String[]{"سفانية", "الغوار", "شيبة", "بقيق"}, 1, "alula"),
            new GameRoom.Question("ما اسم أعلى قمة جبلية في المملكة العربية السعودية؟", new String[]{"جبل اللوز", "جبل السودة", "جبل أحد", "جبل طويق"}, 1, "quiz_nature"),
            new GameRoom.Question("أي منطقة سعودية تشتهر بزراعة التمور وإنتاج السكري؟", new String[]{"القصيم", "تبوك", "نجران", "الجوف"}, 0, "alula"),
            new GameRoom.Question("ما اسم الميناء السعودي الرئيسي على ساحل الخليج العربي؟", new String[]{"ميناء جدة", "ميناء ينبع", "ميناء الملك عبدالعزيز بالدمام", "ميناء ضباء"}, 2, "riyadh"),
            new GameRoom.Question("أي من التالي يُعد من مشاريع رؤية السعودية 2030 المستقبلية في شمال غرب المملكة؟", new String[]{"الدرعية", "نيوم", "العقير", "الجبيل"}, 1, "riyadh"),
            new GameRoom.Question("كم عدد مناطق المملكة العربية السعودية الإدارية؟", new String[]{"10 مناطق", "12 منطقة", "13 منطقة", "15 منطقة"}, 2, "riyadh"),
            new GameRoom.Question("في أي مدينة تقع بوابة الدرعية التاريخية (حي الطريف)؟", new String[]{"الرياض", "العلا", "الأحساء", "الطائف"}, 0, "alula"),
            new GameRoom.Question("ما هي المدينة السعودية الملقبة بـ «مدينة الورود»؟", new String[]{"أبها", "الباحة", "الطائف", "النعيرية"}, 2, "alula"),
            new GameRoom.Question("ما هو البحر الذي يحد المملكة العربية السعودية من جهة الغرب؟", new String[]{"البحر المتوسط", "البحر الأحمر", "بحر العرب", "الخليج العربي"}, 1, "quiz_nature"),
            new GameRoom.Question("ما اسم الصحراء الكبرى في جنوب شرق السعودية؟", new String[]{"النفود", "الدهناء", "الربع الخالي", "بادية الشام"}, 2, "alula"),
            new GameRoom.Question("أين يقع قصر المصمك التاريخي؟", new String[]{"جدة", "الرياض", "الدمام", "تبوك"}, 1, "riyadh"),
            new GameRoom.Question("ما اسم العملة الرسمية للمملكة العربية السعودية؟", new String[]{"الدينار", "الدرهم", "الريال السعودي", "الجنيه"}, 2, "riyadh"),
            new GameRoom.Question("ما هي أول جامعة تأسست في المملكة العربية السعودية (1957م)؟", new String[]{"جامعة الملك فهد", "جامعة الملك سعود", "جامعة الملك عبدالعزيز", "جامعة أم القرى"}, 1, "riyadh")
    };

    public static final GameRoom.Question[] ISLAMIC_BANK = {
            new GameRoom.Question("كم عدد سور القرآن الكريم؟", new String[]{"110", "114", "120", "112"}, 1, "quran"),
            new GameRoom.Question("كم عدد أركان الإسلام؟", new String[]{"4", "6", "5", "7"}, 2, "pillars"),
            new GameRoom.Question("من هو الصحابي الملقب بسيف الله المسلول؟", new String[]{"عمر بن الخطاب", "خالد بن الوليد", "علي بن أبي طالب", "سعد بن أبي وقاص"}, 1, "sword"),
            new GameRoom.Question("ما هي السورة التي تسمى عروس القرآن؟", new String[]{"الرحمن", "يس", "الكهف", "الملك"}, 0, "quran"),
            new GameRoom.Question("ما اسم المسجد الذي أُسري بالنبي ﷺ إليه في القدس؟", new String[]{"المسجد النبوي", "المسجد الحرام", "مسجد قباء", "المسجد الأقصى"}, 3, "quran"),
            new GameRoom.Question("من الصحابي الذي جمع الناس في صلاة التراويح على إمام واحد؟", new String[]{"أبو بكر الصديق", "عمر بن الخطاب", "عثمان بن عفان", "علي بن أبي طالب"}, 1, "pillars"),
            new GameRoom.Question("ما هي أطول سورة في القرآن الكريم؟", new String[]{"آل عمران", "النساء", "البقرة", "الأعراف"}, 2, "quran"),
            new GameRoom.Question("ما هي أقصر سورة في القرآن الكريم؟", new String[]{"الإخلاص", "الكوثر", "النصر", "العصر"}, 1, "quran"),
            new GameRoom.Question("ما اسم أول مسجد بُني في الإسلام؟", new String[]{"المسجد الحرام", "المسجد النبوي", "مسجد قباء", "مسجد القبلتين"}, 2, "pillars"),
            new GameRoom.Question("من هو النبي الذي ابتلعه الحوت؟", new String[]{"يوسف عليه السلام", "يونس عليه السلام", "موسى عليه السلام", "أيوب عليه السلام"}, 1, "quran"),
            new GameRoom.Question("كم عدد أركان الإيمان؟", new String[]{"5 أركان", "6 أركان", "7 أركان", "4 أركان"}, 1, "pillars"),
            new GameRoom.Question("ما هي السورة التي تعدل ثلث القرآن الكريم؟", new String[]{"الفاتحة", "الإخلاص", "الكافرون", "الفلق"}, 1, "quran"),
            new GameRoom.Question("ما هي السورة التي تخلو من البسملة في بدايتها؟", new String[]{"التوبة", "الأنفال", "هود", "المنافقون"}, 0, "quran"),
            new GameRoom.Question("في أي شهر فُرض صيام رمضان وصارت غزوة بدر الكبرى؟", new String[]{"شعبان", "شوال", "رمضان", "ذو الحجة"}, 2, "pillars"),
            new GameRoom.Question("من هو أول الخلفاء الراشدين بعد النبي ﷺ؟", new String[]{"عمر بن الخطاب", "أبو بكر الصديق", "عثمان بن عفان", "علي بن أبي طالب"}, 1, "sword"),
            new GameRoom.Question("من هو الصحابي الذي اهتز لموته عرش الرحمن؟", new String[]{"سعد بن معاذ", "مصعب بن عمير", "حمزة بن عبدالمطلب", "زيد بن حارثة"}, 0, "sword"),
            new GameRoom.Question("كم عدد الصلوات المفروضة في اليوم والليلة؟", new String[]{"3 صلوات", "5 صلوات", "6 صلوات", "7 صلوات"}, 1, "pillars"),
            new GameRoom.Question("ما اسم الغار الذي كان يتعبد فيه النبي ﷺ قبل البعثة؟", new String[]{"غار ثور", "غار حراء", "غار أحد", "غار بدر"}, 1, "quran"),
            new GameRoom.Question("من هو النبي الذي لُقّب بـ «كليم الله»؟", new String[]{"إبراهيم عليه السلام", "موسى عليه السلام", "عيسى عليه السلام", "داود عليه السلام"}, 1, "quran"),
            new GameRoom.Question("ما هي السورة التي يُستحب قراءتها كل يوم جمعة؟", new String[]{"الكهف", "الواقعة", "الدخان", "الأعلى"}, 0, "quran")
    };

    public static final GameRoom.Question[] SPORTS_BANK = {
            new GameRoom.Question("في أي عام تأسس نادي الاتحاد السعودي (عميد الأندية)؟", new String[]{"1927", "1957", "1945", "1960"}, 0, "ittihad"),
            new GameRoom.Question("ما اسم ملعب جدة الشهير باسم «الجوهرة المشعة»؟", new String[]{"مدينة الملك عبدالله", "الأول بارك", "استاد الملك فهد", "ملعب الأمير عبدالله"}, 0, "stadium"),
            new GameRoom.Question("كم عدد لاعبي فريق كرة القدم الأساسيين داخل الملعب؟", new String[]{"9 لاعبين", "10 لاعبين", "11 لاعباً", "12 لاعباً"}, 2, "stadium"),
            new GameRoom.Question("كم عدد لاعبي فريق كرة السلة داخل الملعب للفريق الواحد؟", new String[]{"5 لاعبين", "6 لاعبين", "7 لاعبين", "9 لاعبين"}, 0, "stadium"),
            new GameRoom.Question("أي منتخب فاز بأول بطولة لكأس العالم لكرة القدم عام 1930؟", new String[]{"البرازيل", "إيطاليا", "الأوروغواي", "الأرجنتين"}, 2, "stadium"),
            new GameRoom.Question("أي منتخب يحمل الرقم القياسي في عدد ألقاب كأس العالم (5 ألقاب)؟", new String[]{"ألمانيا", "إيطاليا", "البرازيل", "فرنسا"}, 2, "stadium"),
            new GameRoom.Question("ما هي مدة شوطي المباراة الرسمية في كرة القدم بدون وقت بدل ضائع؟", new String[]{"80 دقيقة", "90 دقيقة", "100 دقيقة", "75 دقيقة"}, 1, "stadium"),
            new GameRoom.Question("كم مرة تُقام دورة الألعاب الأولمبية الصيفية؟", new String[]{"كل سنتين", "كل 3 سنوات", "كل 4 سنوات", "كل 5 سنوات"}, 2, "stadium"),
            new GameRoom.Question("أي نادٍ سعودي يُلقّب بـ «العميد» و«نادي الشعب»؟", new String[]{"الهلال", "الاتحاد", "النصر", "الأهلي"}, 1, "ittihad"),
            new GameRoom.Question("أين استُضيفت بطولة كأس العالم 2022 لكرة القدم؟", new String[]{"الإمارات", "قطر", "البرازيل", "روسيا"}, 1, "stadium"),
            new GameRoom.Question("ما لون البطاقة التي تعني طرد اللاعب مباشرة في كرة القدم؟", new String[]{"الصفراء", "الزرقاء", "الحمراء", "البيضاء"}, 2, "stadium"),
            new GameRoom.Question("أي دولة فازت بلقب كأس العالم 2022 في قطر؟", new String[]{"فرنسا", "البرازيل", "الأرجنتين", "المغرب"}, 2, "stadium"),
            new GameRoom.Question("أي نادٍ فاز بأكبر عدد من ألقاب دوري أبطال أوروبا؟", new String[]{"برشلونة", "بايرن ميونخ", "ريال مدريد", "ميلان"}, 2, "stadium"),
            new GameRoom.Question("في أي رياضة يُستخدم مصطلح «ضربة إرسال ساحقة — Ace»؟", new String[]{"كرة اليد", "التنس", "الجولف", "الملاكمة"}, 1, "stadium"),
            new GameRoom.Question("ما المسافة التقريبية لسباق الماراثون الكامل؟", new String[]{"21 كم", "42 كم", "50 كم", "100 كم"}, 1, "speed"),
            new GameRoom.Question("ما لون شعار نادي الاتحاد الأساسي؟", new String[]{"الأزرق والأبيض", "الأصفر والأسود", "الأخضر والأبيض", "الأحمر والأسود"}, 1, "ittihad"),
            new GameRoom.Question("كم نقطة تُحتسب للرمية الثلاثية في كرة السلة؟", new String[]{"نقطتان", "3 نقاط", "4 نقاط", "نقطة واحدة"}, 1, "stadium"),
            new GameRoom.Question("ما اسم جائزة أفضل لاعب كرة قدم في العالم التي تمنحها فرانس فوتبول؟", new String[]{"الحذاء الذهبي", "الكرة الذهبية", "القفاز الذهبي", "الدرع الفضي"}, 1, "finished")
    };

    public static final GameRoom.Question[] GEO_FLAGS_BANK = {
            new GameRoom.Question("ما عاصمة اليابان صاحبة هذا العلم؟", new String[]{"طوكيو", "سيئول", "بكين", "بانكوك"}, 0, "flag_jp"),
            new GameRoom.Question("ما عاصمة سلطنة عُمان صاحبة هذا العلم؟", new String[]{"مسقط", "صلالة", "صحار", "نزوى"}, 0, "flag_om"),
            new GameRoom.Question("ما عاصمة المغرب صاحبة هذا العلم؟", new String[]{"الدار البيضاء", "الرباط", "فاس", "طنجة"}, 1, "flag_ma"),
            new GameRoom.Question("ما عاصمة تركيا صاحبة هذا العلم؟", new String[]{"إسطنبول", "أنقرة", "إزمير", "أنطاليا"}, 1, "flag_tr"),
            new GameRoom.Question("ما عاصمة مصر صاحبة هذا العلم؟", new String[]{"الإسكندرية", "القاهرة", "الجيزة", "أسوان"}, 1, "flag_eg"),
            new GameRoom.Question("ما عاصمة قطر صاحبة هذا العلم؟", new String[]{"الوكرة", "الدوحة", "الخور", "الريان"}, 1, "flag_qa"),
            new GameRoom.Question("ما عاصمة الأردن صاحبة هذا العلم؟", new String[]{"إربد", "عمّان", "الزرقاء", "العقبة"}, 1, "flag_jo"),
            new GameRoom.Question("ما عاصمة إيطاليا صاحبة هذا العلم؟", new String[]{"ميلان", "نابولي", "روما", "البندقية"}, 2, "flag_it"),
            new GameRoom.Question("ما عاصمة الدولة صاحبة هذا العلم؟", new String[]{"جدة", "الرياض", "الدمام", "مكة"}, 1, "flag_sa"),
            new GameRoom.Question("ما عاصمة الإمارات صاحبة هذا العلم؟", new String[]{"دبي", "أبوظبي", "الشارقة", "العين"}, 1, "flag_ae"),
            new GameRoom.Question("ما عاصمة الكويت صاحبة هذا العلم؟", new String[]{"مدينة الكويت", "الأحمدي", "حولي", "الجهراء"}, 0, "flag_kw"),
            new GameRoom.Question("ما عاصمة البحرين صاحبة هذا العلم؟", new String[]{"المحرق", "المنامة", "الرفاع", "سترة"}, 1, "flag_bh"),
            new GameRoom.Question("ما عاصمة فرنسا صاحبة هذا العلم؟", new String[]{"ليون", "مارسيليا", "باريس", "نيس"}, 2, "flag_fr"),
            new GameRoom.Question("ما عاصمة إسبانيا صاحبة هذا العلم؟", new String[]{"برشلونة", "مدريد", "إشبيلية", "فالنسيا"}, 1, "flag_es"),
            new GameRoom.Question("ما عاصمة البرازيل صاحبة هذا العلم؟", new String[]{"ريو دي جانيرو", "ساو باولو", "برازيليا", "سلفادور"}, 2, "flag_br"),
            new GameRoom.Question("ما عاصمة بريطانيا صاحبة هذا العلم؟", new String[]{"مانشستر", "لندن", "ليفربول", "برمنغهام"}, 1, "flag_uk"),
            new GameRoom.Question("ما عاصمة ألمانيا صاحبة هذا العلم؟", new String[]{"ميونخ", "فرانكفورت", "برلين", "هامبورغ"}, 2, "flag_de"),
            new GameRoom.Question("ما عاصمة سويسرا صاحبة هذا العلم؟", new String[]{"زيورخ", "جنيف", "برن", "بازل"}, 2, "flag_ch"),
            new GameRoom.Question("ما عاصمة لبنان صاحبة هذا العلم؟", new String[]{"طرابلس", "بيروت", "صيدا", "صور"}, 1, "flag_lb"),
            new GameRoom.Question("ما هو أطول نهر في العالم؟", new String[]{"الأمازون", "النيل", "الفرات", "المسيسيبي"}, 1, "nile"),
            new GameRoom.Question("ما هي أكبر قارة في العالم من حيث المساحة؟", new String[]{"أفريقيا", "أوروبا", "آسيا", "أمريكا الشمالية"}, 2, "earth"),
            new GameRoom.Question("ما هو أكبر محيط على وجه الأرض؟", new String[]{"الأطلسي", "الهندي", "الهادئ", "المتجمد"}, 2, "earth")
    };

    public static final GameRoom.Question[] SCIENCE_BANK = {
            new GameRoom.Question("كم دقيقة في ساعتين ونصف؟", new String[]{"120 دقيقة", "140 دقيقة", "150 دقيقة", "180 دقيقة"}, 2, "clock"),
            new GameRoom.Question("ما هو أسرع حيوان بري في العالم؟", new String[]{"الأسد", "الفهد", "الغزال", "النمر"}, 1, "speed"),
            new GameRoom.Question("كم عدد ألوان قوس قزح؟", new String[]{"5 ألوان", "6 ألوان", "7 ألوان", "8 ألوان"}, 2, "rainbow"),
            new GameRoom.Question("أي معدن هو الأعلى توصيلاً للكهرباء بين المعادن؟", new String[]{"الذهب", "الفضة", "النحاس", "الألمنيوم"}, 1, "clock"),
            new GameRoom.Question("ما هو أكبر كوكب في مجموعتنا الشمسية؟", new String[]{"زحل", "المريخ", "المشتري", "نبتون"}, 2, "earth"),
            new GameRoom.Question("ما هو الغاز الذي تتنفسه النباتات لعملية البناء الضوئي؟", new String[]{"الأكسجين", "ثاني أكسيد الكربون", "النيتروجين", "الهيليوم"}, 1, "quiz_nature"),
            new GameRoom.Question("ما هو العضو المسؤول عن ضخ الدم في جسم الإنسان؟", new String[]{"الرئة", "الكبد", "القلب", "الكلية"}, 2, "clock"),
            new GameRoom.Question("كم عدد أسنان الإنسان البالغ الكاملة غالباً؟", new String[]{"24 سناً", "28 سناً", "32 سناً", "36 سناً"}, 2, "clock"),
            new GameRoom.Question("ما اسم الكوكب الملقب بـ «الكوكب الأحمر»؟", new String[]{"الزهرة", "المريخ", "عطارد", "أورانوس"}, 1, "earth"),
            new GameRoom.Question("عند أي درجة مئوية يغلي الماء النقي عند مستوى سطح البحر؟", new String[]{"80 درجة", "90 درجة", "100 درجة", "120 درجة"}, 2, "math"),
            new GameRoom.Question("كم عدد الكواكب في المجموعة الشمسية حالياً؟", new String[]{"7 كواكب", "8 كواكب", "9 كواكب", "10 كواكب"}, 1, "earth"),
            new GameRoom.Question("ما هي وحدة قياس شدة التيار الكهربائي؟", new String[]{"الفولت", "الأمبير", "الواط", "الأوم"}, 1, "math"),
            new GameRoom.Question("ما هي المادة السائلة الوحيدة بين المعادن في درجة حرارة الغرفة؟", new String[]{"الرصاص", "الزئبق", "الألمنيوم", "القصدير"}, 1, "math"),
            new GameRoom.Question("كم يوماً في السنة الكبيسة؟", new String[]{"364 يوماً", "365 يوماً", "366 يوماً", "360 يوماً"}, 2, "clock"),
            new GameRoom.Question("أي فيتامين نحصل عليه أساساً عند التعرض للشمس؟", new String[]{"فيتامين A", "فيتامين C", "فيتامين D", "فيتامين K"}, 2, "rainbow"),
            new GameRoom.Question("ما اسم أكبر حيوان عاش على وجه الأرض؟", new String[]{"الفيل الأفريقي", "الحوت الأزرق", "الزرافة", "القرش الأبيض"}, 1, "earth"),
            new GameRoom.Question("كم عدد عظام جسم الإنسان البالغ؟", new String[]{"186 عظمة", "206 عظمات", "226 عظمة", "250 عظمة"}, 1, "clock"),
            new GameRoom.Question("ما اسم الجهاز المستخدم لقياس الزلازل؟", new String[]{"البارومتر", "السيزموجراف", "الهيجرومتر", "التلسكوب"}, 1, "math")
    };

    public static final GameRoom.Question[] PROVERB_BANK = {
            new GameRoom.Question("من جدّ وجد ومن زرع ____", new String[]{"حصد", "تعب", "نام", "صبر"}, 0, "proverb"),
            new GameRoom.Question("الصبر مفتاح ____", new String[]{"البيت", "الفرج", "السفر", "النجاح"}, 1, "proverb"),
            new GameRoom.Question("الوقت كالسيف إن لم تقطعه ____", new String[]{"كسرك", "تركك", "قطعك", "أضاعك"}, 2, "proverb"),
            new GameRoom.Question("خير الكلام ما قلّ و____", new String[]{"كثر", "دلّ", "طال", "سهل"}, 1, "proverb"),
            new GameRoom.Question("عصفور في اليد خير من عشرة على ____", new String[]{"الأرض", "الشجرة", "السقف", "البحر"}, 1, "proverb"),
            new GameRoom.Question("درهم وقاية خير من قنطار ____", new String[]{"ذهب", "علاج", "صبر", "مال"}, 1, "proverb"),
            new GameRoom.Question("الجار قبل ____", new String[]{"السفر", "الدار", "المال", "الصديق"}, 1, "proverb"),
            new GameRoom.Question("من شبّ على شيء ____ عليه", new String[]{"نام", "شاب", "عاش", "فاز"}, 1, "proverb"),
            new GameRoom.Question("ربّ ضارة ____", new String[]{"نافعة", "باقية", "زائلة", "قريبة"}, 0, "proverb"),
            new GameRoom.Question("العلم في الصغر كالنقش على ____", new String[]{"الورق", "الحجر", "الخشب", "الرمل"}, 1, "proverb"),
            new GameRoom.Question("في التأني السلامة وفي العجلة ____", new String[]{"الندامة", "الفوز", "السعادة", "الراحة"}, 0, "proverb"),
            new GameRoom.Question("الصديق وقت ____", new String[]{"السفر", "الضيق", "العمل", "النوم"}, 1, "proverb"),
            new GameRoom.Question("إذا هبّت رياحك ____", new String[]{"فانتظر", "فاغتنمها", "فاتركها", "فاخفها"}, 1, "proverb"),
            new GameRoom.Question("الكتاب يُقرأ من ____", new String[]{"نهايته", "عنوانه", "غلافه", "أوراقه"}, 1, "proverb"),
            new GameRoom.Question("القناعة كنز لا ____", new String[]{"يُباع", "يفنى", "يُرى", "ينام"}, 1, "proverb"),
            new GameRoom.Question("على قدر أهل العزم تأتي ____", new String[]{"العزائم", "المكارم", "الهدايا", "الأحلام"}, 0, "proverb")
    };

    public static final GameRoom.Question[] TF_BANK = {
            new GameRoom.Question("الشمس نجم وليست كوكباً", new String[]{"صح ✓", "خطأ ✗"}, 0, "tf"),
            new GameRoom.Question("تقع مدينة جدة على ساحل الخليج العربي", new String[]{"صح ✓", "خطأ ✗"}, 1, "tf"),
            new GameRoom.Question("عدد لاعبي فريق كرة القدم في الملعب 11 لاعباً", new String[]{"صح ✓", "خطأ ✗"}, 0, "tf"),
            new GameRoom.Question("الماء يتكون من الهيدروجين والأكسجين", new String[]{"صح ✓", "خطأ ✗"}, 0, "tf"),
            new GameRoom.Question("السنة الهجرية تتكون من 10 أشهر فقط", new String[]{"صح ✓", "خطأ ✗"}, 1, "tf"),
            new GameRoom.Question("نادي الاتحاد يلقب بالعميد ونادي الشعب", new String[]{"صح ✓", "خطأ ✗"}, 0, "tf"),
            new GameRoom.Question("أكبر محيط في العالم هو المحيط الأطلسي", new String[]{"صح ✓", "خطأ ✗"}, 1, "tf"),
            new GameRoom.Question("الصوت أسرع من الضوء في الهواء", new String[]{"صح ✓", "خطأ ✗"}, 1, "tf"),
            new GameRoom.Question("القلب في جسم الإنسان يحتوي على 4 حجرات", new String[]{"صح ✓", "خطأ ✗"}, 0, "tf"),
            new GameRoom.Question("القمر يدور حول الأرض مرة كل نحو 27 يوماً", new String[]{"صح ✓", "خطأ ✗"}, 0, "tf"),
            new GameRoom.Question("عدد قارات العالم 7 قارات", new String[]{"صح ✓", "خطأ ✗"}, 0, "tf"),
            new GameRoom.Question("العسل الطبيعي يفسد سريعاً خلال أسبوعين", new String[]{"صح ✓", "خطأ ✗"}, 1, "tf"),
            new GameRoom.Question("غزوة بدر الكبرى وقعت في شهر رمضان المبارك", new String[]{"صح ✓", "خطأ ✗"}, 0, "tf"),
            new GameRoom.Question("السعودية تطل على البحر الأحمر والخليج العربي", new String[]{"صح ✓", "خطأ ✗"}, 0, "tf"),
            new GameRoom.Question("الأخطبوط يمتلك 3 قلوب في جسمه", new String[]{"صح ✓", "خطأ ✗"}, 0, "tf"),
            new GameRoom.Question("الذهب أثقل من الماء بكثير", new String[]{"صح ✓", "خطأ ✗"}, 0, "tf"),
            new GameRoom.Question("جبل إفرست هو أعلى قمة جبلية في العالم", new String[]{"صح ✓", "خطأ ✗"}, 0, "tf"),
            new GameRoom.Question("لغة البرمجة بايثون أقدم من لغة C", new String[]{"صح ✓", "خطأ ✗"}, 1, "tf"),
            new GameRoom.Question("الدولار الواحد يساوي 3.75 ريال سعودي ثابتاً تقريباً", new String[]{"صح ✓", "خطأ ✗"}, 0, "tf"),
            new GameRoom.Question("سمّيت القارة القطبية الجنوبية بـ «أنتاركتيكا»", new String[]{"صح ✓", "خطأ ✗"}, 0, "tf")
    };

    public static synchronized void ensureLoaded(Context ctx) {
        if (loadedFromPrefs || ctx == null) return;
        loadedFromPrefs = true;
        String raw = Prefs.getSeenQuestions(ctx);
        if (!raw.isEmpty()) {
            SESSION_SEEN.addAll(Arrays.asList(raw.split("\\|\\|\\|")));
        }
    }

    public static synchronized void markSeen(Context ctx, String qText) {
        SESSION_SEEN.add(qText);
        if (SESSION_SEEN.size() > 140) {
            List<String> list = new ArrayList<>(SESSION_SEEN);
            SESSION_SEEN.clear();
            SESSION_SEEN.addAll(list.subList(list.size() - 80, list.size()));
        }
        if (ctx != null) {
            StringBuilder sb = new StringBuilder();
            for (String s : SESSION_SEEN) {
                if (sb.length() > 0) sb.append("|||");
                sb.append(s);
            }
            Prefs.setSeenQuestions(ctx, sb.toString());
        }
    }

    public static synchronized List<GameRoom.Question> buildFreshDeck(Context ctx, String modeBank, String category, int countNeeded) {
        ensureLoaded(ctx);
        List<GameRoom.Question> pool = new ArrayList<>();
        if ("flags".equals(modeBank)) {
            for (GameRoom.Question q : GEO_FLAGS_BANK) {
                if (q.visual.startsWith("flag_")) pool.add(q);
            }
        } else if ("tf".equals(modeBank)) {
            Collections.addAll(pool, TF_BANK);
        } else if ("proverb".equals(modeBank)) {
            Collections.addAll(pool, PROVERB_BANK);
        } else {
            if (CAT_SAUDI.equals(category)) Collections.addAll(pool, SAUDI_BANK);
            else if (CAT_ISLAMIC.equals(category)) Collections.addAll(pool, ISLAMIC_BANK);
            else if (CAT_SPORTS.equals(category)) Collections.addAll(pool, SPORTS_BANK);
            else if (CAT_GEO.equals(category)) Collections.addAll(pool, GEO_FLAGS_BANK);
            else if (CAT_SCIENCE.equals(category)) Collections.addAll(pool, SCIENCE_BANK);
            else if (CAT_PROVERB.equals(category)) Collections.addAll(pool, PROVERB_BANK);
            else {
                Collections.addAll(pool, SAUDI_BANK);
                Collections.addAll(pool, ISLAMIC_BANK);
                Collections.addAll(pool, SPORTS_BANK);
                Collections.addAll(pool, GEO_FLAGS_BANK);
                Collections.addAll(pool, SCIENCE_BANK);
                Collections.addAll(pool, PROVERB_BANK);
            }
        }

        List<GameRoom.Question> fresh = new ArrayList<>();
        List<GameRoom.Question> seen = new ArrayList<>();
        for (GameRoom.Question q : pool) {
            if (SESSION_SEEN.contains(q.q)) seen.add(q);
            else fresh.add(q);
        }
        Collections.shuffle(fresh, RND);
        Collections.shuffle(seen, RND);

        List<GameRoom.Question> result = new ArrayList<>(fresh);
        if (result.size() < countNeeded) {
            // Reset seen questions for this exhausted pool and refill
            for (GameRoom.Question q : seen) SESSION_SEEN.remove(q.q);
            result.addAll(seen);
        }
        return result;
    }

    public static class SpyItem {
        public final String cat;
        public final String word;
        public SpyItem(String cat, String word) { this.cat = cat; this.word = word; }
    }

    public static class RiddleItem {
        public final String word;
        public final String[] aliases;
        public final String[] clues;
        public RiddleItem(String word, String[] aliases, String[] clues) {
            this.word = word;
            this.aliases = aliases;
            this.clues = clues;
        }
    }

    public static class BuzzerItem {
        public final String prompt;
        public final String answer;
        public final String visual;
        public BuzzerItem(String prompt, String answer, String visual) {
            this.prompt = prompt;
            this.answer = answer;
            this.visual = visual;
        }
    }

    public static final SpyItem[] SPY_BANK = {
            new SpyItem("أكلات سعودية", "الكبسة"),
            new SpyItem("أكلات سعودية", "المندي"),
            new SpyItem("أكلات سعودية", "الجريش"),
            new SpyItem("أكلات سعودية", "المعصوب"),
            new SpyItem("مشروبات", "القهوة السعودية"),
            new SpyItem("مشروبات", "شاي بالنعناع"),
            new SpyItem("مشروبات", "عصير الرمان"),
            new SpyItem("معالم سعودية", "ملعب الجوهرة"),
            new SpyItem("معالم سعودية", "كورنيش جدة"),
            new SpyItem("معالم سعودية", "العُلا"),
            new SpyItem("معالم سعودية", "بوليفارد الرياض"),
            new SpyItem("أماكن عامة", "المسجد الحرام"),
            new SpyItem("أماكن عامة", "المول"),
            new SpyItem("أماكن عامة", "المطار"),
            new SpyItem("أجهزة وتقنية", "بلايستيشن"),
            new SpyItem("أجهزة وتقنية", "تلفزيون"),
            new SpyItem("أجهزة وتقنية", "الجوال"),
            new SpyItem("مركبات", "سيارة"),
            new SpyItem("مركبات", "طائرة"),
            new SpyItem("مركبات", "قطار الحرمين"),
            new SpyItem("أندية", "نادي الاتحاد"),
            new SpyItem("مهن", "طبيب"),
            new SpyItem("مهن", "طيار"),
            new SpyItem("مهن", "مهندس")
    };

    public static final String[] CHARADES_BANK = {
            "حارس مرمى يصد ضربة جزاء",
            "طباخ يقطع البصل ويبكي",
            "غواص يسبح في أعماق البحر",
            "طبيب أسنان يفحص مريضاً",
            "رجل إطفاء يطفئ حريقاً",
            "سائق عالق في زحمة جدة",
            "مذيع نشرة أخبار مباشرة",
            "حلاق يقص شعر زبون",
            "مصوّر أفراح يلتقط صوراً",
            "صياد سمك يسحب صنارة ثقيلة",
            "لاعب كرة سلة يسدد رمية ثلاثية",
            "نجار يدق مسماراً ويصيب أصبعه",
            "نادِل مطعم يحمل صينية مزدحمة",
            "حكم مباراة يرفع البطاقة الحمراء",
            "صانع قهوة سعودية يصب الدلة",
            "متسابق جري يتعب عند خط النهاية",
            "ميكانيكي يصلح سيارة معطلة",
            "مدرس يشرح مسألة صعبة على السبورة",
            "مسافر يركض للحاق بالطائرة بحقيبته",
            "شخص يلعب بلايستيشن ومتحمس جداً",
            "خطيب يحاول فتح مظلة في عاصفة رياح",
            "متسلق جبال يصعد قمة عالية",
            "راقص عرضة سعودية بالسيف",
            "شخص يبحث عن نظارته وهو يلبسها"
    };

    public static final RiddleItem[] RIDDLE_BANK = {
            new RiddleItem("الساعة", new String[]{"ساعه", "ساعة", "ساعة يد", "الساعه"}, new String[]{"له عقارب ولكنه لا يلدغ!", "يمشي بلا أقدام ولا يتوقف أبداً", "نلبسه في المعصم أو نعلقه على الجدار"}),
            new RiddleItem("القلم", new String[]{"قلم", "قلم حبر", "قلم رصاص"}, new String[]{"يأكل من الحبر ولا يشبع!", "يترجم أفكارك على الورق", "لا يكتب إلا إذا أمسكته بيدك"}),
            new RiddleItem("الشمس", new String[]{"شمس"}, new String[]{"نجم قريب يمنحنا الدفء والنور", "تشرق كل صباح وتغيب مساءً", "بدونها ينعدم النهار على الأرض"}),
            new RiddleItem("الباب", new String[]{"باب", "الابواب"}, new String[]{"يفتح ويغلق دون أن يتحرك من مكانه", "له مقبض وقفل", "يحمي البيت ولا يدخل إلا من يطرقه"}),
            new RiddleItem("النخلة", new String[]{"نخله", "نخيل", "نخل", "شجرة النخيل"}, new String[]{"شجرة مباركة جذعها طويل شامخ", "أوراقها سعف وتثمر في الصيف", "تنتج التمر والرطب وتشتهر بها السعودية"}),
            new RiddleItem("المفتاح", new String[]{"مفتاح", "مفاتيح"}, new String[]{"صغير الحجم لكنه يفتح الأقفال", "يُصنع من المعدن ويُحفظ في الجيب", "بدونه لا تفتح السيارة ولا البيت"}),
            new RiddleItem("السحابة", new String[]{"سحابه", "غيمه", "سحاب", "غيم", "الغيمة"}, new String[]{"تطير في السماء بلا أجنحة", "تحمل المطر والظل فوق المدن", "لونها أبيض أو رمادي قبل الهطول"}),
            new RiddleItem("المرآة", new String[]{"مراة", "مرايه", "مرايا", "المراية"}, new String[]{"ترى نفسك فيها بوضوح كل يوم", "تتكلم معك بالصورة لا بالصوت", "مصنوعة من الزجاج العاكس"}),
            new RiddleItem("الكتاب", new String[]{"كتاب", "مجلد"}, new String[]{"صديق صامت مليء بالمعرفة", "له أوراق وغلاف ولكن ليس شجرة", "تقرأه صفحة تلو صفحة"}),
            new RiddleItem("الهاتف", new String[]{"هاتف", "جوال", "موبايل", "تلفون", "تليفون", "الجوال"}, new String[]{"يجمع العالم كله في جيبك", "ترن به وتتصل وتصور وتلعب", "تشحنه بالكهرباء كل يوم"}),
            new RiddleItem("الكعبة", new String[]{"كعبه", "الكعبة المشرفة", "بيت الله"}, new String[]{"قبلة المسلمين في كل صلاة", "بناها إبراهيم وإسماعيل عليهما السلام", "تقع في قلب المسجد الحرام بمكة"}),
            new RiddleItem("القمر", new String[]{"قمر", "هلال", "بدر"}, new String[]{"يضيء السماء ليلاً بنور هادئ", "يكتمل بدراً في منتصف الشهر الهجري", "يدور حول كوكب الأرض"}),
            new RiddleItem("السيارة", new String[]{"سياره", "مركبه"}, new String[]{"لها أربع عجلات وتنقلك بين المدن", "تعمل بالوقود أو الكهرباء ولها مقود", "لا تتحرك في الإشارة الحمراء"}),
            new RiddleItem("القهوة", new String[]{"قهوه", "القهوة السعودية", "قهوة سعودية"}, new String[]{"مشروب الضيافة العربية الأصيل", "تُحضّر مع الهيل وتُصب من الدلة", "تُقدّم غالباً مع التمر في المجالس"}),
            new RiddleItem("البحر", new String[]{"بحر", "البحر الاحمر", "محيط"}, new String[]{"واسع وعميق وماؤه مالح", "تمخر السفن فوق أمواجه", "يسبح فيه السمك والحيتان"}),
            new RiddleItem("الطائرة", new String[]{"طائره", "طياره", "طيّاره"}, new String[]{"لها جناحان ومحركات وتحلق فوق الغيوم", "تختصر سفر الأيام إلى ساعات قليلة", "تهبط وتقلع من مدرج المطار"}),
            new RiddleItem("الجمل", new String[]{"جمل", "ناقه", "ناقة", "الابل", "بعير"}, new String[]{"يُلقب بسفينة الصحراء", "يصبر على العطش والحر أياماً طويلة", "له سنام على ظهره"}),
            new RiddleItem("الشمعة", new String[]{"شمعه", "شمع"}, new String[]{"كلما كبر نورها ذاب جسمها", "لها فتيل تشتعل منه في الظلام", "تنطفئ بنفخة هواء خفيفة"}),
            new RiddleItem("المطر", new String[]{"مطر", "غيث", "امطار"}, new String[]{"ينزل من السحاب ليسقي الأرض", "يُفرح المزارعين ويجري في الأودية", "غالباً ما يتلوه قوس قزح في السماء"}),
            new RiddleItem("الخيمة", new String[]{"خيمه", "بيت الشعر"}, new String[]{"مأوى العرب قديماً في البر والصحراء", "تُنصب بالأعمدة والأوتاد", "يُشعل فيها الحطب وتُقام فيها الجلسات الشتوية"})
    };

    public static final BuzzerItem[] BUZZER_BANK = {
            new BuzzerItem("اذكر 3 ألوان في علم المملكة العربية السعودية أو الإمارات خلال 5 ثوانٍ!", "أخضر وأبيض (للسعودية) / أو أخضر وأبيض وأسود وأحمر", "riyadh"),
            new BuzzerItem("ما هي المدينة السعودية التي تُلقب بـ «عروس البحر الأحمر»؟", "جدة", "riyadh"),
            new BuzzerItem("كم عدد أركان الإسلام الخمسة؟ اذكر ركنين منها!", "5 أركان: الشهادتان والصلاة والزكاة والصوم والحج", "pillars"),
            new BuzzerItem("من هو الملقب بـ «سيف الله المسلول»؟", "خالد بن الوليد رضي الله عنه", "sword"),
            new BuzzerItem("ما عاصمة سلطنة عُمان؟", "مسقط", "flag_om"),
            new BuzzerItem("في أي عام تأسس نادي الاتحاد السعودي؟", "عام 1927م", "ittihad"),
            new BuzzerItem("ما هي أطول سورة في القرآن الكريم، وما أقصر سورة؟", "أطولها البقرة، وأقصرها الكوثر", "quran"),
            new BuzzerItem("كم عدد لاعبي فريق كرة السلة وفريق كرة القدم داخل الملعب؟", "5 في السلة، و11 في القدم", "stadium"),
            new BuzzerItem("سمِّ 3 مدن سعودية تبدأ بحرف الألف أو الميم!", "مثال: أبها، الدمام، المدينة المنورة، مكة، المجمعة", "alula"),
            new BuzzerItem("ما هي أكبر قارة في العالم، وما أكبر محيط؟", "قارة آسيا، والمحيط الهادئ", "earth"),
            new BuzzerItem("أكمل المثل: «درهم وقاية خير من قنطار ____»!", "علاج", "proverb"),
            new BuzzerItem("كم عدد دقائق ساعتين إلا ربع؟", "105 دقائق", "clock"),
            new BuzzerItem("ما هي اللغة الرسمية في البرازيل، ومن فاز بكأس العالم 2022؟", "البرتغالية، وفازت الأرجنتين", "earth"),
            new BuzzerItem("أين تقع مدائن صالح والحجر التاريخية؟", "في العُلا (منطقة المدينة المنورة)", "alula"),
            new BuzzerItem("ما هو المعدن الوحيد السائل في درجة حرارة الغرفة؟", "الزئبق", "math"),
            new BuzzerItem("ما السورة التي تخلو من البسملة وتُقرأ التوبة فيها؟", "سورة التوبة", "quran"),
            new BuzzerItem("كم ضلعاً للمثلث، وكم ضلعاً للمربع، وكم مجموعهما؟", "3 + 4 = 7 أضلاع", "math"),
            new BuzzerItem("اذكر 3 دول خليجية وعواصمها بأسرع وقت!", "الرياض، أبوظبي، الدوحة، المنامة، مدينة الكويت، مسقط", "flag_sa"),
            new BuzzerItem("ما هو أسرع حيوان بري وما أكبر حيوان بحري؟", "الفهد البري، والحوت الأزرق", "speed"),
            new BuzzerItem("متى نحتفل بيوم التأسيس السعودي ومتى باليوم الوطني؟", "التأسيس 22 فبراير — الوطني 23 سبتمبر", "riyadh")
    };

    public static synchronized List<SpyItem> buildSpyDeck() {
        List<SpyItem> list = new ArrayList<>(Arrays.asList(SPY_BANK));
        Collections.shuffle(list, RND);
        return list;
    }

    public static synchronized List<String> buildCharadesDeck() {
        List<String> list = new ArrayList<>(Arrays.asList(CHARADES_BANK));
        Collections.shuffle(list, RND);
        return list;
    }

    public static synchronized List<RiddleItem> buildRiddleDeck() {
        List<RiddleItem> list = new ArrayList<>(Arrays.asList(RIDDLE_BANK));
        Collections.shuffle(list, RND);
        return list;
    }

    public static synchronized List<BuzzerItem> buildBuzzerDeck() {
        List<BuzzerItem> list = new ArrayList<>(Arrays.asList(BUZZER_BANK));
        Collections.shuffle(list, RND);
        return list;
    }
}
