package sa.urtv.tv7;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdhkarRelaxActivity extends AppCompatActivity {

    public static class Dhikr {
        public final String title;
        public final String text;
        public final String note;
        public final int cat; // 1=Morning, 2=Evening, 3=Tasbih

        public Dhikr(String title, String text, String note, int cat) {
            this.title = title;
            this.text = text;
            this.note = note;
            this.cat = cat;
        }
    }

    private static final String[] CAT_NAMES = {
            "🌿 كل الأذكار",
            "☀️ أذكار الصباح",
            "🌙 أذكار المساء",
            "📿 تسبيح واستغفار"
    };

    public static final Dhikr[] ALL_ADHKAR = {
            new Dhikr("آية الكرسي", "﴿اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ﴾", "حرزٌ من الشيطان • مرة واحدة", 1),
            new Dhikr("سيد الاستغفار", "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ", "من قالها موقناً بها دخل الجنة", 1),
            new Dhikr("أذكار الصباح", "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ", "صباح مبارك • مرة واحدة", 1),
            new Dhikr("أذكار الصباح", "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ", "مرة واحدة", 1),
            new Dhikr("العافية في الدنيا والآخرة", "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ، اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي دِينِي وَدُنْيَايَ وَأَهْلِي وَمَالِي", "صباحاً ومساءً", 1),
            new Dhikr("التوكل على الله", "حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ", "٧ مرات • يكفيه الله ما أهمّه", 1),
            new Dhikr("أذكار المساء", "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ", "مساء هادئ • مرة واحدة", 2),
            new Dhikr("أذكار المساء", "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ", "مرة واحدة", 2),
            new Dhikr("التحصين", "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ", "٣ مرات • لا يضرّه شيء بإذن الله", 2),
            new Dhikr("الحفظ والسكينة", "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ", "٣ مرات مساءً", 2),
            new Dhikr("الرضا بالله", "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ ﷺ نَبِيًّا وَرَسُولًا", "٣ مرات • حق على الله أن يرضيه", 2),
            new Dhikr("يا حي يا قيوم", "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ وَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ", "دعاء تفريج الهم", 2),
            new Dhikr("تسبيح وذكر", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ", "كلمتان خفيفتان على اللسان ثقيلتان في الميزان", 3),
            new Dhikr("الباقيات الصالحات", "سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَٰهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ", "أحب الكلام إلى الله", 3),
            new Dhikr("كنز من كنوز الجنة", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ", "كنز من كنوز الجنة", 3),
            new Dhikr("الصلاة على النبي ﷺ", "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِينَ", "من صلى عليّ صلاة صلى الله عليه بها عشراً", 3),
            new Dhikr("الاستغفار", "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لَا إِلَٰهَ إِلَّا هُوَ الْحَيَّ الْقَيُّومَ وَأَتُوبُ إِلَيْهِ", "تُغفر ذنوبه وإن فرّ من الزحف", 3),
            new Dhikr("التهليل", "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ", "١٠٠ مرة • حرز من الشيطان طوال اليوم", 3),
            new Dhikr("دعاء السكينة", "﴿أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ﴾", "سورة الرعد • آية ٢٨", 3),
            new Dhikr("دعاء الفرج", "لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ", "دعوة ذي النون • ما دعا بها مسلم إلا استجاب الله له", 3)
    };

    public static Dhikr getDhikrAt(int index) {
        return ALL_ADHKAR[Math.abs(index) % ALL_ADHKAR.length];
    }

    private final int[] wallpapers = {R.drawable.bg_alula, R.drawable.bg_saudi1, R.drawable.bg_saudi2, R.drawable.bg_saudi3};
    private ImageView ivBg;
    private TextView tvClock;
    private TextView tvMeta;
    private TextView tvCatBadge;
    private TextView tvAudioBadge;
    private TextView tvDhikrTitle;
    private TextView tvDhikrBody;
    private TextView tvDhikrNote;
    private LinearLayout dhikrCard;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private int catMode = 0; // 0=All, 1=Morning, 2=Evening, 3=Tasbih
    private int dhikrIdx = 0;
    private int wallIdx = 0;

    private final Runnable clockTick = new Runnable() {
        @Override
        public void run() {
            updateClock();
            syncAudioBadge();
            handler.postDelayed(this, 1000);
        }
    };

    private final Runnable dhikrTick = new Runnable() {
        @Override
        public void run() {
            stepDhikr(1);
            handler.postDelayed(this, 15000);
        }
    };

    private final Runnable wallTick = new Runnable() {
        @Override
        public void run() {
            cycleWallpaper();
            handler.postDelayed(this, Math.max(15, Prefs.getWallIntervalSec(AdhkarRelaxActivity.this)) * 1000L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setVolumeControlStream(android.media.AudioManager.STREAM_MUSIC);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        // Auto-select morning or evening category softly if preferred, default 0 (All) starting at time-appropriate dhikr
        int hr = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        dhikrIdx = (hr >= 5 && hr < 15) ? 0 : 6;

        buildUi();
        loadWallpaper(false);
        showCurrentDhikr(false);
        updateClock();
        syncAudioBadge();
    }

    private void buildUi() {
        UiTheme.Palette pal = UiTheme.palette(this);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF030508);

        ivBg = new ImageView(this);
        ivBg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        ivBg.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        root.addView(ivBg);

        // Calm cinematic gradient scrim
        View scrim = new View(this);
        GradientDrawable scrimGrad = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x7A04060B, 0x4504060B, 0xCC04060B});
        scrim.setBackground(scrimGrad);
        scrim.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        root.addView(scrim);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(44), dp(28), dp(44), dp(26));
        content.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        // Top Bar: Right = Clock + Prayer | Left = Category & Quran Audio badges
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout leftBadges = new LinearLayout(this);
        leftBadges.setOrientation(LinearLayout.HORIZONTAL);
        leftBadges.setGravity(Gravity.CENTER_VERTICAL);

        tvCatBadge = makePill(CAT_NAMES[catMode], 0xFFFBBF24, pal);
        tvAudioBadge = makePill("🔇 اضغط OK لتشغيل إذاعة القرآن", 0xFF94A3B8, pal);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        alp.setMarginStart(dp(10));
        leftBadges.addView(tvCatBadge);
        leftBadges.addView(tvAudioBadge, alp);

        View spacer = new View(this);
        topBar.addView(leftBadges);
        topBar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        LinearLayout clockCol = new LinearLayout(this);
        clockCol.setOrientation(LinearLayout.VERTICAL);
        clockCol.setGravity(Gravity.END);

        tvClock = new TextView(this);
        tvClock.setTextColor(0xFFF8FAFC);
        tvClock.setTextSize(42f);
        tvClock.setTypeface(Typeface.DEFAULT_BOLD);
        tvClock.setShadowLayer(8f, 0f, 2f, 0xCC000000);

        tvMeta = new TextView(this);
        tvMeta.setTextColor(0xFFCBD5E1);
        tvMeta.setTextSize(14f);
        tvMeta.setShadowLayer(4f, 0f, 1f, 0xCC000000);

        clockCol.addView(tvClock);
        clockCol.addView(tvMeta);
        topBar.addView(clockCol);

        content.addView(topBar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // Flexible middle space so nature scenery breathes!
        content.addView(new View(this), new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        // Serene Glassmorphic Dhikr Card
        dhikrCard = new LinearLayout(this);
        dhikrCard.setOrientation(LinearLayout.VERTICAL);
        dhikrCard.setGravity(Gravity.CENTER_HORIZONTAL);
        dhikrCard.setPadding(dp(36), dp(24), dp(36), dp(24));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(0xC805070B);
        cardBg.setStroke(dp(1), 0x55FBBF24);
        cardBg.setCornerRadius(dp(26));
        dhikrCard.setBackground(cardBg);

        tvDhikrTitle = new TextView(this);
        tvDhikrTitle.setTextColor(0xFFFBBF24);
        tvDhikrTitle.setTextSize(17f);
        tvDhikrTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvDhikrTitle.setGravity(Gravity.CENTER);

        tvDhikrBody = new TextView(this);
        tvDhikrBody.setTextColor(0xFFF8FAFC);
        tvDhikrBody.setTextSize(26f);
        tvDhikrBody.setLineSpacing(dp(6), 1.0f);
        tvDhikrBody.setTypeface(Typeface.DEFAULT_BOLD);
        tvDhikrBody.setGravity(Gravity.CENTER);
        tvDhikrBody.setShadowLayer(6f, 0f, 2f, 0x99000000);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(10);
        blp.bottomMargin = dp(10);

        tvDhikrNote = new TextView(this);
        tvDhikrNote.setTextColor(0xFF94A3B8);
        tvDhikrNote.setTextSize(14f);
        tvDhikrNote.setGravity(Gravity.CENTER);

        dhikrCard.addView(tvDhikrTitle);
        dhikrCard.addView(tvDhikrBody, blp);
        dhikrCard.addView(tvDhikrNote);

        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = dp(14);
        content.addView(dhikrCard, clp);

        // Minimal remote hint bar
        TextView tvHint = new TextView(this);
        tvHint.setText("◀ ▶ تبديل الذكر   •   ▲ ▼ تغيير القسم   •   OK تشغيل/إيقاف إذاعة القرآن   •   رجوع للرئيسية");
        tvHint.setTextColor(0xAA94A3B8);
        tvHint.setTextSize(12.5f);
        tvHint.setGravity(Gravity.CENTER);
        content.addView(tvHint, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        root.addView(content);
        setContentView(root);
    }

    private TextView makePill(String text, int color, UiTheme.Palette pal) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(14f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(16), dp(8), dp(16), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xBA05070B);
        bg.setStroke(1, 0x44FFFFFF);
        bg.setCornerRadius(dp(18));
        tv.setBackground(bg);
        return tv;
    }

    private List<Dhikr> filteredAdhkar() {
        List<Dhikr> list = new ArrayList<>();
        for (Dhikr d : ALL_ADHKAR) {
            if (catMode == 0 || d.cat == catMode) list.add(d);
        }
        return list;
    }

    private void stepDhikr(int delta) {
        List<Dhikr> list = filteredAdhkar();
        if (list.isEmpty()) return;
        dhikrIdx = (dhikrIdx + delta + list.size()) % list.size();
        showCurrentDhikr(true);
    }

    private void showCurrentDhikr(boolean animate) {
        List<Dhikr> list = filteredAdhkar();
        if (list.isEmpty()) return;
        Dhikr d = list.get(Math.abs(dhikrIdx) % list.size());
        String pos = (Math.abs(dhikrIdx) % list.size() + 1) + " / " + list.size();
        Runnable apply = () -> {
            tvCatBadge.setText(CAT_NAMES[catMode]);
            tvDhikrTitle.setText("✦  " + d.title + "  ✦");
            tvDhikrBody.setText(d.text);
            tvDhikrNote.setText(d.note + "   •   " + pos);
        };
        if (!animate) {
            apply.run();
            return;
        }
        dhikrCard.animate().alpha(0.15f).setDuration(280).withEndAction(() -> {
            apply.run();
            dhikrCard.animate().alpha(1f).setDuration(420).start();
        }).start();
    }

    private void updateClock() {
        Date now = new Date();
        boolean use24 = Prefs.is24h(this);
        SimpleDateFormat tf = new SimpleDateFormat(use24 ? "HH:mm" : "hh:mm a", new Locale("ar"));
        SimpleDateFormat df = new SimpleDateFormat("EEEE، d MMMM", new Locale("ar"));
        tvClock.setText(tf.format(now));
        PrayerCalculator.PrayerInfo info = PrayerCalculator.calculateToday(this);
        String hijri = HijriDate.todayArabic();
        tvMeta.setText(df.format(now) + (hijri.isEmpty() ? "" : "  •  " + hijri) + "  •  " + info.nextLine);
    }

    private void syncAudioBadge() {
        if (PcmAudioEngine.isPlaying()) {
            tvAudioBadge.setText("🔊 إذاعة القرآن تعمل  •  OK للإيقاف");
            tvAudioBadge.setTextColor(0xFF34D399);
        } else {
            tvAudioBadge.setText("🔇 اضغط OK لتشغيل إذاعة القرآن");
            tvAudioBadge.setTextColor(0xFFCBD5E1);
        }
    }

    private void toggleQuranRadio() {
        if (PcmAudioEngine.isPlaying()) {
            PcmAudioEngine.stop();
            Toast.makeText(this, "تم إيقاف الصوت", Toast.LENGTH_SHORT).show();
            syncAudioBadge();
        } else {
            tvAudioBadge.setText("⏳ جاري تشغيل إذاعة القرآن...");
            tvAudioBadge.setTextColor(0xFFFBBF24);
            PcmAudioEngine.setActiveMeta(5, "إذاعة القرآن الكريم — السعودية");
            PcmAudioEngine.playUrlMp3(this, "https://stream.radiojar.com/0tpy1h0kxtzuv", true, new PcmAudioEngine.Callback() {
                @Override public void onStarted() {
                    runOnUiThread(() -> syncAudioBadge());
                }
                @Override public void onCompleted() {
                    runOnUiThread(() -> syncAudioBadge());
                }
                @Override public void onError(String msg) {
                    // Automatic fallback to Makkah stream
                    PcmAudioEngine.playUrlMp3(AdhkarRelaxActivity.this, "https://stream.radiojar.com/4wqre23fytzuv", true, new PcmAudioEngine.Callback() {
                        @Override public void onStarted() { runOnUiThread(() -> syncAudioBadge()); }
                        @Override public void onCompleted() { runOnUiThread(() -> syncAudioBadge()); }
                        @Override public void onError(String m2) {
                            runOnUiThread(() -> {
                                syncAudioBadge();
                                Toast.makeText(AdhkarRelaxActivity.this, "تعذر تشغيل الإذاعة — تأكد من الإنترنت", Toast.LENGTH_SHORT).show();
                            });
                        }
                    });
                }
            });
        }
    }

    private void cycleWallpaper() {
        wallIdx++;
        loadWallpaper(true);
    }

    private void loadWallpaper(boolean animate) {
        List<File> custom = PhoneRemoteServer.sortedWallpapers(this);
        int src = Prefs.getWallSource(this);
        boolean pickCustom = false;
        File customFile = null;
        int resId = wallpapers[Math.abs(wallIdx) % wallpapers.length];

        if (!custom.isEmpty() && src != 1) {
            if (src == 2) {
                pickCustom = true;
                customFile = custom.get(Math.abs(wallIdx) % custom.size());
            } else {
                int total = wallpapers.length + custom.size();
                int pos = Math.abs(wallIdx) % total;
                if (pos >= wallpapers.length) {
                    pickCustom = true;
                    customFile = custom.get(pos - wallpapers.length);
                } else {
                    resId = wallpapers[pos];
                }
            }
        }

        if (!pickCustom) {
            final int targetRes = resId;
            swapBg(() -> ivBg.setImageResource(targetRes), animate);
        } else {
            final File f = customFile;
            executor.execute(() -> {
                Bitmap bmp = PhoneRemoteServer.decodeScaledBitmap(f.getAbsolutePath(), 1280);
                handler.post(() -> swapBg(() -> {
                    if (bmp != null) ivBg.setImageBitmap(bmp);
                    else ivBg.setImageResource(wallpapers[0]);
                }, animate));
            });
        }
    }

    private void swapBg(Runnable apply, boolean animate) {
        ivBg.animate().cancel();
        if (!animate) {
            apply.run();
            ivBg.setAlpha(1f);
            ivBg.setScaleX(1.0f);
            ivBg.setScaleY(1.0f);
            ivBg.animate().scaleX(1.07f).scaleY(1.07f).setDuration(14000).start();
            return;
        }
        ivBg.animate().alpha(0.2f).setDuration(450).withEndAction(() -> {
            apply.run();
            ivBg.setScaleX(1.0f);
            ivBg.setScaleY(1.0f);
            ivBg.animate().alpha(1f).scaleX(1.07f).scaleY(1.07f).setDuration(14000).start();
        }).start();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
            handler.removeCallbacks(dhikrTick);
            stepDhikr(1);
            handler.postDelayed(dhikrTick, 15000);
            return true;
        } else if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
            handler.removeCallbacks(dhikrTick);
            stepDhikr(-1);
            handler.postDelayed(dhikrTick, 15000);
            return true;
        } else if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN || keyCode == KeyEvent.KEYCODE_DPAD_UP) {
            catMode = (catMode + (keyCode == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : -1) + CAT_NAMES.length) % CAT_NAMES.length;
            dhikrIdx = 0;
            showCurrentDhikr(true);
            return true;
        } else if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) {
            toggleQuranRadio();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.removeCallbacks(clockTick);
        handler.removeCallbacks(dhikrTick);
        handler.removeCallbacks(wallTick);
        handler.post(clockTick);
        handler.postDelayed(dhikrTick, 15000);
        handler.postDelayed(wallTick, Math.max(15, Prefs.getWallIntervalSec(this)) * 1000L);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(clockTick);
        handler.removeCallbacks(dhikrTick);
        handler.removeCallbacks(wallTick);
    }

    @Override
    protected void onDestroy() {
        if (ivBg != null) {
            ivBg.animate().cancel();
            ivBg.setImageDrawable(null);
        }
        executor.shutdownNow();
        super.onDestroy();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
