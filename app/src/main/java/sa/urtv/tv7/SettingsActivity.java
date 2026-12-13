package sa.urtv.tv7;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SettingsActivity extends AppCompatActivity {

    private static final int TAB_APPEARANCE = 0;
    private static final int TAB_CLOCK_LAYOUT = 1;
    private static final int TAB_ADHAN = 2;
    private static final int TAB_GAMES = 3;
    private static final int TAB_MOBILE = 4;
    private static final int TAB_SYSTEM = 5;

    private static final String[] TABS = {
            "🎨 المظهر",
            "🕰️ الساعة",
            "🕌 الصلاة",
            "🎮 الألعاب",
            "📱 الجوال",
            "⚡ النظام"
    };

    private LinearLayout rootBg;
    private TextView tvHeaderSub;
    private LinearLayout navColumn;
    private LinearLayout optionsColumn;
    private LinearLayout previewPanel;

    private final List<Button> navButtons = new ArrayList<>();
    private final List<LinearLayout> optionRows = new ArrayList<>();
    private int currentTab = TAB_APPEARANCE;
    private int previewWallStep = 0;
    private int mobileQrTarget = 0;
    private int lastSeenPrefVer = -1;

    private ImageView ivMiniWall;
    private View miniScrim;
    private TextView tvMiniMarkets;
    private TextView tvMiniClock;
    private LinearLayout miniHadithCard;
    private LinearLayout miniPrayerCard;
    private TextView tvMiniPrayerTxt;
    private TextView tvMiniClubTxt;
    private LinearLayout miniDockRow;
    private TextView tvMiniCaption;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable liveTick = new Runnable() {
        @Override
        public void run() {
            int ver = Prefs.getVersion(SettingsActivity.this);
            if (ver != lastSeenPrefVer) {
                lastSeenPrefVer = ver;
                refreshBackground();
                renderOptions(false);
                renderPreview();
            } else if (currentTab == TAB_APPEARANCE || currentTab == TAB_CLOCK_LAYOUT) {
                updateMiniPreviewValues();
            }
            handler.postDelayed(this, 1000L);
        }
    };

    private final int[] wallIntervals = {10, 15, 20, 30, 60, 120};
    private final int[] adhanVolumes = {50, 75, 90, 100};
    private final int[] gamePlayerLimits = {2, 4, 6, 8, 12, 0};
    private final int[] gameRoundLimits = {3, 5, 8, 10, 15};
    private final int[] gameTimeLimits = {15, 20, 30, 45};
    private final int[] gameStayLimits = {5, 3, 8, 0};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setVolumeControlStream(android.media.AudioManager.STREAM_MUSIC);
        lastSeenPrefVer = Prefs.getVersion(this);

        rootBg = new LinearLayout(this);
        rootBg.setOrientation(LinearLayout.VERTICAL);
        rootBg.setPadding(36, 22, 36, 20);
        refreshBackground();

        // Modern Top Bar: Brand | Horizontal Pill Tabs | Back Pill
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(4, 0, 4, 16);

        LinearLayout hTitles = new LinearLayout(this);
        hTitles.setOrientation(LinearLayout.VERTICAL);

        TextView hTitle = new TextView(this);
        hTitle.setText("SH7  •  الإعدادات");
        hTitle.setTextColor(0xFFF8FAFC);
        hTitle.setTypeface(Typeface.DEFAULT_BOLD);
        hTitle.setTextSize(23);
        hTitles.addView(hTitle);

        tvHeaderSub = new TextView(this);
        tvHeaderSub.setTextColor(0xFF94A3B8);
        tvHeaderSub.setTextSize(12);
        hTitles.addView(tvHeaderSub);
        header.addView(hTitles, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // Sleek Horizontal Navigation Pill Strip
        navColumn = new LinearLayout(this);
        navColumn.setOrientation(LinearLayout.HORIZONTAL);
        navColumn.setGravity(Gravity.CENTER);
        GradientDrawable nbg = new GradientDrawable();
        nbg.setColor(0xAA0A0E17);
        nbg.setStroke(1, 0x26FFFFFF);
        nbg.setCornerRadius(28f);
        navColumn.setBackground(nbg);
        navColumn.setPadding(8, 6, 8, 6);

        for (int i = 0; i < TABS.length; i++) {
            final int tabIdx = i;
            Button nb = new Button(this);
            nb.setText(TABS[i]);
            nb.setGravity(Gravity.CENTER);
            nb.setTextSize(14);
            nb.setTypeface(Typeface.DEFAULT_BOLD);
            nb.setFocusable(true);
            nb.setPadding(18, 10, 18, 10);
            nb.setMinHeight(0);
            nb.setMinimumHeight(0);
            nb.setOnClickListener(v -> selectTab(tabIdx, true));
            nb.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus && currentTab != tabIdx) {
                    selectTab(tabIdx, false);
                }
            });
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            nlp.setMarginStart(4);
            nlp.setMarginEnd(4);
            navColumn.addView(nb, nlp);
            navButtons.add(nb);
        }
        LinearLayout.LayoutParams navWrapLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        navWrapLp.setMarginStart(18);
        navWrapLp.setMarginEnd(18);
        header.addView(navColumn, navWrapLp);

        Button btnClose = makeActionPill("↩️  الرئيسية", 0xFF141B29, this::finish);
        header.addView(btnClose);
        rootBg.addView(header);

        // Spacious 2-Pane Body: Wide Options Cards (62%) | Sleek Live Preview Panel (38%)
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);

        // 1) Wide Options Scroll List
        ScrollView optScroll = new ScrollView(this);
        optScroll.setVerticalScrollBarEnabled(false);
        optionsColumn = new LinearLayout(this);
        optionsColumn.setOrientation(LinearLayout.VERTICAL);
        optionsColumn.setPadding(4, 2, 4, 16);
        optScroll.addView(optionsColumn);
        LinearLayout.LayoutParams oslp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1.48f);
        oslp.setMarginEnd(18);
        body.addView(optScroll, oslp);

        // 2) Sleek Frosted Live Preview Panel
        previewPanel = new LinearLayout(this);
        previewPanel.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable pbg = new GradientDrawable();
        pbg.setColor(0xC00A0E17);
        pbg.setStroke(1, 0x33FFFFFF);
        pbg.setCornerRadius(26f);
        previewPanel.setBackground(pbg);
        previewPanel.setPadding(20, 18, 20, 18);
        body.addView(previewPanel, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 0.92f));

        rootBg.addView(body, blp);
        setContentView(rootBg);

        selectTab(TAB_APPEARANCE, false);
        if (!navButtons.isEmpty()) navButtons.get(0).requestFocus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentTab == TAB_SYSTEM) {
            renderOptions(false);
        }
        handler.removeCallbacks(liveTick);
        handler.post(liveTick);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(liveTick);
        super.onPause();
    }

    private void refreshBackground() {
        UiTheme.Palette p = UiTheme.palette(this);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{p.panelTop, p.panelBot, 0xFF040811});
        rootBg.setBackground(bg);
        if (tvHeaderSub != null) {
            tvHeaderSub.setText("تنقل بين القوائم وشاهد المعاينة الحية فوراً   •   التحكم من الجوال: " + Prefs.effectiveBaseUrl(this));
        }
    }

    private void selectTab(int idx, boolean focusFirstOption) {
        currentTab = idx;
        refreshNavStyles();
        renderOptions(focusFirstOption);
        renderPreview();
    }

    private void refreshNavStyles() {
        UiTheme.Palette p = UiTheme.palette(this);
        for (int i = 0; i < navButtons.size(); i++) {
            Button b = navButtons.get(i);
            boolean active = (i == currentTab);
            StateListDrawable sld = new StateListDrawable();
            GradientDrawable focused = new GradientDrawable();
            focused.setColor(active ? p.bgFill : 0xFF17253D);
            focused.setStroke(3, 0xFFFBBF24);
            focused.setCornerRadius(16f);

            GradientDrawable normal = new GradientDrawable();
            normal.setColor(active ? (p.bgFill & 0x00FFFFFF | 0xDF000000) : 0x331E293B);
            normal.setStroke(active ? 2 : 1, active ? p.accent : 0x22FFFFFF);
            normal.setCornerRadius(16f);

            sld.addState(new int[]{android.R.attr.state_focused}, focused);
            sld.addState(new int[]{}, normal);
            b.setBackground(sld);
            b.setTextColor(active ? 0xFFFBBF24 : 0xFFE2E8F0);
        }
    }

    private void renderOptions(boolean focusFirst) {
        int prevFocusIdx = -1;
        for (int i = 0; i < optionRows.size(); i++) {
            if (optionRows.get(i).hasFocus()) {
                prevFocusIdx = i;
                break;
            }
        }
        optionsColumn.removeAllViews();
        optionRows.clear();

        if (currentTab == TAB_APPEARANCE) {
            addSectionLabel("🎨 المظهر العام والخلفيات");
            addOption("🎨 لون وثيم الواجهة", UiTheme.THEME_NAMES[Prefs.getThemeColor(this) % UiTheme.THEME_NAMES.length], () -> {
                Prefs.setThemeColor(this, (Prefs.getThemeColor(this) + 1) % UiTheme.THEME_NAMES.length);
                onSettingChanged();
            });
            addOption("💠 شكل البطاقات والتطبيقات", UiTheme.SHAPE_NAMES[Prefs.getCardShape(this) % UiTheme.SHAPE_NAMES.length], () -> {
                Prefs.setCardShape(this, (Prefs.getCardShape(this) + 1) % UiTheme.SHAPE_NAMES.length);
                onSettingChanged();
            });
            addOption("🖼️ مصدر الخلفيات", UiTheme.WALL_SOURCE_NAMES[Prefs.getWallSource(this) % UiTheme.WALL_SOURCE_NAMES.length], () -> {
                Prefs.setWallSource(this, (Prefs.getWallSource(this) + 1) % UiTheme.WALL_SOURCE_NAMES.length);
                onSettingChanged();
            });
            addOption("✨ حركة انتقال الصور", UiTheme.TRANS_NAMES[Prefs.getTransition(this) % UiTheme.TRANS_NAMES.length], () -> {
                Prefs.setTransition(this, (Prefs.getTransition(this) + 1) % UiTheme.TRANS_NAMES.length);
                animateMiniWallpaper();
                onSettingChanged();
            });
            int curInt = Prefs.getWallIntervalSec(this);
            addOption("⏱️ سرعة تبديل الخلفية", curInt + " ثانية", () -> {
                int nxt = wallIntervals[0];
                for (int i = 0; i < wallIntervals.length; i++) {
                    if (wallIntervals[i] == curInt) nxt = wallIntervals[(i + 1) % wallIntervals.length];
                }
                Prefs.setWallIntervalSec(this, nxt);
                onSettingChanged();
            });
            addOption("🌗 إعتام الخلفية (الوضوح)", UiTheme.DIMMER_NAMES[Prefs.getWallDimmer(this) % UiTheme.DIMMER_NAMES.length], () -> {
                Prefs.setWallDimmer(this, (Prefs.getWallDimmer(this) + 1) % UiTheme.DIMMER_NAMES.length);
                onSettingChanged();
            });
            int idleMin = Prefs.getIdleScreensaverMin(this);
            addOption("⏳ شاشة السكون التلقائي (الأذكار)", idleMin == 0 ? "مقفولة ❌" : ("بعد " + idleMin + " دقائق"), () -> {
                int[] opts = {0, 5, 10, 15, 30};
                int nxt = opts[0];
                for (int i = 0; i < opts.length; i++) {
                    if (opts[i] == idleMin) { nxt = opts[(i + 1) % opts.length]; break; }
                }
                Prefs.setIdleScreensaverMin(this, nxt);
                onSettingChanged();
            });
            addOption("▶️ معاينة حركة وتبديل الخلفية", "معاينة الحركة الآن", this::animateMiniWallpaper);

        } else if (currentTab == TAB_CLOCK_LAYOUT) {
            addSectionLabel("🕰️ الساعة وعناصر الشاشة الرئيسية");
            addOption("🕒 نظام الوقت", Prefs.is24h(this) ? "24 ساعة (14:30)" : "12 ساعة (02:30 م)", () -> {
                Prefs.set24h(this, !Prefs.is24h(this));
                onSettingChanged();
            });
            addOption("⏱️ إظهار الثواني في الساعة", Prefs.isShowSeconds(this) ? "مفعّل ✅" : "مخفي ❌", () -> {
                Prefs.setShowSeconds(this, !Prefs.isShowSeconds(this));
                onSettingChanged();
            });
            addOption("🔠 حجم الساعة", UiTheme.CLOCK_SIZE_NAMES[Prefs.getClockSize(this) % UiTheme.CLOCK_SIZE_NAMES.length], () -> {
                Prefs.setClockSize(this, (Prefs.getClockSize(this) + 1) % UiTheme.CLOCK_SIZE_NAMES.length);
                onSettingChanged();
            });
            addOption("📿 بطاقة الحديث وآية اليوم", Prefs.showHadith(this) ? "ظاهرة ✅" : "مخفية ❌", () -> {
                Prefs.setShowHadith(this, !Prefs.showHadith(this));
                onSettingChanged();
            });
            addOption("💰 الطقس والعملات والذهب", Prefs.showMarkets(this) ? "ظاهر ✅" : "مخفي ❌", () -> {
                Prefs.setShowMarkets(this, !Prefs.showMarkets(this));
                onSettingChanged();
            });
            addOption("⚽ بطاقة النادي المفضل", Prefs.showClub(this) ? "ظاهرة ✅" : "مخفية ❌", () -> {
                Prefs.setShowClub(this, !Prefs.showClub(this));
                onSettingChanged();
            });
            addOption("🏆 اختيار النادي", Prefs.getClubTitle(this), () -> {
                String cur = Prefs.getClubTitle(this);
                int idx = 0;
                for (int i = 0; i < UiTheme.CLUB_PRESETS.length; i++) {
                    if (UiTheme.CLUB_PRESETS[i].equals(cur)) {
                        idx = (i + 1) % UiTheme.CLUB_PRESETS.length;
                        break;
                    }
                }
                Prefs.setClubTitle(this, UiTheme.CLUB_PRESETS[idx]);
                onSettingChanged();
            });
            addOption("🌐 شريط رابط الجوال بالرئيسية", Prefs.showPhoneHint(this) ? "ظاهر ✅" : "مخفي ❌", () -> {
                Prefs.setShowPhoneHint(this, !Prefs.showPhoneHint(this));
                onSettingChanged();
            });

        } else if (currentTab == TAB_ADHAN) {
            addSectionLabel("🕌 المدينة ومواقيت السعودية والأذان");
            SaudiCities.City curCity = SaudiCities.current(this);
            addOption("📍 المدينة والدولة (" + SaudiCities.CITIES.length + " مدينة عربية)", curCity.nameAr, () -> {
                String[] cityNames = SaudiCities.namesAr();
                int curIdx = Prefs.getCityIndex(this);
                new android.app.AlertDialog.Builder(this)
                        .setTitle("📍 اختر مدينتك (السعودية والدول العربية)")
                        .setSingleChoiceItems(cityNames, curIdx, (dlg, which) -> {
                            Prefs.setCityIndex(this, which);
                            AdhanScheduler.scheduleAll(this);
                            dlg.dismiss();
                            onSettingChanged();
                            new Thread(() -> {
                                PrayerSyncHelper.syncFromRelayOrDirect(this);
                                runOnUiThread(this::renderPreview);
                            }).start();
                        })
                        .setNegativeButton("إغلاق", null)
                        .show();
            });
            addOption("🕌 الأذان التلقائي في وقته", Prefs.isAdhanSound(this) ? "شغال ✅" : "مقفول ❌", () -> {
                Prefs.setAdhanSound(this, !Prefs.isAdhanSound(this));
                AdhanScheduler.scheduleAll(this);
                onSettingChanged();
            });
            addOption("🎙️ اختيار صوت المؤذن", UiTheme.VOICE_NAMES[Prefs.getAdhanVoice(this) % UiTheme.VOICE_NAMES.length], () -> {
                Prefs.setAdhanVoice(this, (Prefs.getAdhanVoice(this) + 1) % UiTheme.VOICE_NAMES.length);
                onSettingChanged();
            });
            addOption(AdhanPlayer.isPlaying() ? "⏹️ إيقاف صوت الأذان الآن" : "▶️ تجربة صوت الأذان المختار",
                    AdhanPlayer.isPlaying() ? "يشتغل الآن — إيقاف" : "تشغيل المعاينة الآن", () -> {
                if (AdhanPlayer.isPlaying()) {
                    AdhanPlayer.stop();
                    Toast.makeText(this, "⏹ تم إيقاف الصوت", Toast.LENGTH_SHORT).show();
                } else {
                    AdhanPlayer.playAdhan(this);
                    Intent oi = new Intent(this, AdhanOverlayActivity.class);
                    oi.putExtra(AdhanOverlayActivity.EXTRA_PRAYER, "المعاينة");
                    startActivity(oi);
                    Toast.makeText(this, "🕌 تجربة: " + UiTheme.VOICE_NAMES[Prefs.getAdhanVoice(this) % UiTheme.VOICE_NAMES.length], Toast.LENGTH_SHORT).show();
                }
                renderOptions(false);
                renderPreview();
            });
            int curVol = Prefs.getAdhanVolume(this);
            addOption("🔊 مستوى صوت الأذان", curVol + "%", () -> {
                int nxt = adhanVolumes[0];
                for (int i = 0; i < adhanVolumes.length; i++) {
                    if (adhanVolumes[i] == curVol) nxt = adhanVolumes[(i + 1) % adhanVolumes.length];
                }
                Prefs.setAdhanVolume(this, nxt);
                onSettingChanged();
            });
            addOption("🔔 تنبيه وقت الإقامة", Prefs.isIqamaSound(this) ? "شغال ✅" : "مقفول ❌", () -> {
                Prefs.setIqamaSound(this, !Prefs.isIqamaSound(this));
                AdhanScheduler.scheduleAll(this);
                onSettingChanged();
            });
            addOption("⏳ فارق الإقامة عن الأذان", UiTheme.IQAMA_MODE_NAMES[Prefs.getIqamaMode(this) % UiTheme.IQAMA_MODE_NAMES.length], () -> {
                Prefs.setIqamaMode(this, (Prefs.getIqamaMode(this) + 1) % UiTheme.IQAMA_MODE_NAMES.length);
                AdhanScheduler.scheduleAll(this);
                onSettingChanged();
            });
            addOption(AdhanPlayer.isPlaying() ? "⏹️ إيقاف الصوت الآن" : "🕌 تجربة صوت الإقامة الكاملة",
                    AdhanPlayer.isPlaying() ? "يشتغل الآن — إيقاف" : "تشغيل إقامة الصلاة الآن", () -> {
                if (AdhanPlayer.isPlaying()) {
                    AdhanPlayer.stop();
                    Toast.makeText(this, "⏹ تم إيقاف الصوت", Toast.LENGTH_SHORT).show();
                } else {
                    AdhanPlayer.playIqama(this);
                    Toast.makeText(this, "🕌 قد قامت الصلاة — تشغيل الإقامة", Toast.LENGTH_SHORT).show();
                }
                renderOptions(false);
                renderPreview();
            });
            addOption("⏰ تنبيه قبل الأذان بـ 5 دقائق", Prefs.isPreAdhanAlert(this) ? "مفعّل ✅" : "مقفول ❌", () -> {
                Prefs.setPreAdhanAlert(this, !Prefs.isPreAdhanAlert(this));
                onSettingChanged();
            });
            addOption("🌙 وضع رمضان (الإفطار والإمساك)", Prefs.isRamadanMode(this) ? "مفعّل ✅" : "عادي ❌", () -> {
                Prefs.setRamadanMode(this, !Prefs.isRamadanMode(this));
                onSettingChanged();
            });
            addOption("🔇 إسكات اليوتيوب أثناء الأذان", Prefs.isPauseMediaOnAdhan(this) ? "نعم ✅" : "دمج فقط ❌", () -> {
                Prefs.setPauseMediaOnAdhan(this, !Prefs.isPauseMediaOnAdhan(this));
                onSettingChanged();
            });

        } else if (currentTab == TAB_GAMES) {
            addSectionLabel("🎮 الإعدادات الافتراضية للألعاب الجماعية");
            int stay = Prefs.getQuizRevealStaySec(this);
            addOption("⏭️ الانتقال بعد كشف الإجابة", stay > 0 ? ("تلقائي بعد " + stay + " ثوانٍ") : "يدوي بالريموت فقط", () -> {
                int nxt = gameStayLimits[0];
                for (int i = 0; i < gameStayLimits.length; i++) {
                    if (gameStayLimits[i] == stay) nxt = gameStayLimits[(i + 1) % gameStayLimits.length];
                }
                Prefs.setQuizRevealStaySec(this, nxt);
                GameRoom.revealStaySetting = nxt;
                onSettingChanged();
            });
            int defP = Prefs.getGameDefaultPlayers(this);
            addOption("👥 الحد الافتراضي للاعبين", defP == 0 ? "مفتوح (بدون حد)" : defP + " لاعبين", () -> {
                int nxt = gamePlayerLimits[0];
                for (int i = 0; i < gamePlayerLimits.length; i++) {
                    if (gamePlayerLimits[i] == defP) nxt = gamePlayerLimits[(i + 1) % gamePlayerLimits.length];
                }
                Prefs.setGameDefaultPlayers(this, nxt);
                onSettingChanged();
            });
            int defR = Prefs.getGameDefaultRounds(this);
            addOption("🔁 عدد الجولات الافتراضي", defR + " جولات", () -> {
                int nxt = gameRoundLimits[0];
                for (int i = 0; i < gameRoundLimits.length; i++) {
                    if (gameRoundLimits[i] == defR) nxt = gameRoundLimits[(i + 1) % gameRoundLimits.length];
                }
                Prefs.setGameDefaultRounds(this, nxt);
                onSettingChanged();
            });
            int defT = Prefs.getGameDefaultTime(this);
            addOption("⏱️ وقت السؤال الافتراضي", defT + " ثانية", () -> {
                int nxt = gameTimeLimits[0];
                for (int i = 0; i < gameTimeLimits.length; i++) {
                    if (gameTimeLimits[i] == defT) nxt = gameTimeLimits[(i + 1) % gameTimeLimits.length];
                }
                Prefs.setGameDefaultTime(this, nxt);
                onSettingChanged();
            });
            addOption("🔊 المؤثرات الصوتية في الألعاب", Prefs.isGameDefaultSfx(this) ? "شغالة ✅" : "صامت ❌", () -> {
                Prefs.setGameDefaultSfx(this, !Prefs.isGameDefaultSfx(this));
                onSettingChanged();
            });
            addOption("🕹️ فتح صالة الألعاب الآن", "الانتقال المباشر لقائمة الألعاب", () ->
                    startActivity(new Intent(this, GamesActivity.class)));

        } else if (currentTab == TAB_MOBILE) {
            File[] custom = PhoneRemoteServer.wallpapersDir(this).listFiles();
            int photoCount = custom == null ? 0 : custom.length;
            String[] qrLabels = {"لوحة التحكم الكاملة (/)", "رفع صور الخلفية (/photos)", "ألعاب الجوال (/play)", "الرابط المنزلي المباشر (LAN)"};
            addSectionLabel("📱 التحكم الشامل من الجوال والصور");
            addOption("🎯 باركود الجوال المعروض", qrLabels[mobileQrTarget % qrLabels.length], () -> {
                mobileQrTarget = (mobileQrTarget + 1) % qrLabels.length;
                onSettingChanged();
            });
            addOption("🌐 تحديث الرابط العام الآن", "مزامنة من السيرفر 🔄", () -> {
                new Thread(() -> {
                    PrayerSyncHelper.syncFromRelayOrDirect(this);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "تم تحديث الرابط: " + Prefs.effectiveBaseUrl(this), Toast.LENGTH_SHORT).show();
                        onSettingChanged();
                    });
                }).start();
            });
            addOption("📸 الصور المرفوعة للخلفية", photoCount + " صورة محفوظة", () -> {
                mobileQrTarget = 1;
                onSettingChanged();
                Toast.makeText(this, "امسح الباركود لرفع الصور من جوالك", Toast.LENGTH_LONG).show();
            });
            addOption("🗑️ حذف الصور المرفوعة", photoCount > 0 ? "حذف (" + photoCount + ") صورة" : "لا توجد صور مرفوعة", () -> {
                if (custom != null) for (File f : custom) f.delete();
                Prefs.bumpVersion(this);
                Toast.makeText(this, "تم مسح الصور المرفوعة ✅", Toast.LENGTH_SHORT).show();
                onSettingChanged();
            });
            addOption("🔄 إعادة السيرفر للرابط التلقائي", Prefs.getCustomServerUrl(this).isEmpty() ? "تلقائي (Cloudflare)" : "مسح الرابط المخصص", () -> {
                Prefs.setCustomServerUrl(this, "");
                onSettingChanged();
            });

        } else if (currentTab == TAB_SYSTEM) {
            addSectionLabel("🚀 تحديث SH7 والنسخ الاحتياطي والنظام");
            addOption("🔄 تحديث SH7 (الإصدار v" + BuildConfig.VERSION_NAME + ")", "فحص وتحديث مباشر من GitHub بدون حذف الإعدادات", () -> {
                Toast.makeText(this, "⏳ جاري البحث عن تحديثات SH7...", Toast.LENGTH_SHORT).show();
                new Thread(() -> {
                    AppUpdater.ReleaseInfo info = AppUpdater.checkLatest();
                    if (info == null) {
                        runOnUiThread(() -> Toast.makeText(this, "⚠️ تعذر الاتصال بـ GitHub — تأكد من الإنترنت", Toast.LENGTH_LONG).show());
                        return;
                    }
                    if (!info.updateAvailable) {
                        runOnUiThread(() -> Toast.makeText(this, "✅ لديك أحدث إصدار بالفعل (v" + BuildConfig.VERSION_NAME + ")", Toast.LENGTH_LONG).show());
                        return;
                    }
                    runOnUiThread(() -> Toast.makeText(this, "⬇️ يتوفر تحديث " + info.tag + " — جاري التحميل والنسخ الاحتياطي...", Toast.LENGTH_LONG).show());
                    String res = AppUpdater.downloadAndInstall(this, info.apkUrl);
                    runOnUiThread(() -> {
                        if ("OK_SILENT".equals(res)) {
                            Toast.makeText(this, "✅ تم تحديث SH7 إلى " + info.tag + " بنجاح!", Toast.LENGTH_LONG).show();
                        } else if ("OK_INSTALLER".equals(res)) {
                            Toast.makeText(this, "📦 اختر «تثبيت» لإكمال التحديث بدون فقدان إعداداتك", Toast.LENGTH_LONG).show();
                        } else if ("NEED_INSTALL_PERM".equals(res)) {
                            Toast.makeText(this, "🔓 فعّل خيار «السماح من هذا المصدر» لـ SH7 ثم اضغط تحديث مرة أخرى", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(this, "⚠️ " + res, Toast.LENGTH_LONG).show();
                        }
                    });
                }).start();
            });
            addOption("💾 حفظ نسخة احتياطية للإعدادات", "حفظ الثيم والأذان والنادي في SH7_backup.json", () -> {
                String path = BackupHelper.saveBackupToDevice(this);
                Toast.makeText(this, path.isEmpty() ? "⚠️ تعذر الحفظ" : ("✅ تم حفظ النسخة الاحتياطية: " + path), Toast.LENGTH_LONG).show();
            });
            addOption("♻️ استعادة النسخة الاحتياطية", "استرجاع جميع إعداداتك المحفوظة بضغطة واحدة", () -> {
                boolean ok = BackupHelper.restoreFromDevice(this);
                Toast.makeText(this, ok ? "✅ تم استعادة الإعدادات بنجاح!" : "⚠️ لا توجد نسخة احتياطية محفوظة بعد", Toast.LENGTH_LONG).show();
                if (ok) onSettingChanged();
            });
            boolean isDefHome = isSh7DefaultHome() || isHomeKeyServiceEnabled();
            addOption("🏠 تعيين SH7 كواجهة رئيسية",
                    isDefHome ? "✅ SH7 هي الواجهة الرئيسية حالياً" : "تعيين SH7 كشاشة التلفزيون الرئيسية", () -> {
                activateDefaultLauncherDirect();
            });
            boolean homeKeyOn = isHomeKeyServiceEnabled();
            addOption("🎮 تفعيل زر الهوم لنظام SH7",
                    homeKeyOn ? "✅ مفعّل حالياً" : "تفعيل مباشر لزر الهوم", () -> {
                activateHomeKeyDirect();
            });
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                addOption("🔓 السماح بالإعدادات المحظورة (أندرويد 13/14)", "افتح معلومات SH7 إذا رفض التلفزيون تفعيل زر الهوم", () -> {
                    try {
                        startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                android.net.Uri.parse("package:" + getPackageName())));
                    } catch (Exception e) {
                        startActivity(new Intent(Settings.ACTION_SETTINGS));
                    }
                });
            }
            addOption("↩️ استرجاع الواجهة القديمة للتلفزيون", "إعادة تفعيل واجهة المصنع الأصلية بأمان", () -> {
                Toast.makeText(this, "⏳ جاري استرجاع الواجهة القديمة...", Toast.LENGTH_SHORT).show();
                new Thread(() -> {
                    boolean restoredViaRoot = restoreOldLaunchersViaRoot();
                    runOnUiThread(() -> {
                        if (restoredViaRoot) {
                            Toast.makeText(this, "✅ تمت إعادة تفعيل واجهة المصنع الأصلية بنجاح!", Toast.LENGTH_LONG).show();
                            try {
                                startActivity(new Intent(Settings.ACTION_HOME_SETTINGS));
                            } catch (Exception ignored) { }
                        } else {
                            try {
                                Toast.makeText(this, "اختر واجهة التلفزيون الأصلية (أو استخدم reset.ps1 من الكمبيوتر)", Toast.LENGTH_LONG).show();
                                startActivity(new Intent(Settings.ACTION_HOME_SETTINGS));
                            } catch (Exception e) {
                                Toast.makeText(this, "لاسترجاع الواجهة المعطّلة عبر ADB شغّل: irm https://ksa1350.github.io/SH7/reset.ps1 | iex", Toast.LENGTH_LONG).show();
                            }
                        }
                    });
                }).start();
            });
            addOption("🌐 إعدادات الشبكة والواي فاي", "فتح إعداد الإيثرنت والواي فاي", () -> {
                try {
                    startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
                } catch (Exception e) {
                    startActivity(new Intent(Settings.ACTION_SETTINGS));
                }
            });
            addOption("📺 إعدادات التلفزيون الأصلية", "الصوت والصورة والـ HDMI", () -> {
                PackageManager pm = getPackageManager();
                Intent tvSet = pm.getLaunchIntentForPackage("com.cultraview.hictvsetting");
                if (tvSet != null) startActivity(tvSet);
                else startActivity(new Intent(Settings.ACTION_SETTINGS));
            });
            addOption("🔄 تحديث مواقيت الصلاة والطقس الآن", "مزامنة مباشرة مع السيرفر", () -> {
                new Thread(() -> {
                    PrayerSyncHelper.syncFromRelayOrDirect(this);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "✅ تم تحديث المواقيت والطقس", Toast.LENGTH_SHORT).show();
                        renderPreview();
                    });
                }).start();
            });
            addOption("⚡ تفريغ الذاكرة المؤقتة للتطبيق", "تحرير الذاكرة والتخزين المؤقت", () -> {
                System.gc();
                Toast.makeText(this, "⚡ تم تنظيف الذاكرة المؤقتة", Toast.LENGTH_SHORT).show();
                renderPreview();
            });
        }

        if (focusFirst && !optionRows.isEmpty()) {
            optionRows.get(0).requestFocus();
        } else if (prevFocusIdx >= 0 && prevFocusIdx < optionRows.size()) {
            optionRows.get(prevFocusIdx).requestFocus();
        }
    }

    private void onSettingChanged() {
        lastSeenPrefVer = Prefs.getVersion(this);
        refreshBackground();
        refreshNavStyles();
        renderOptions(false);
        renderPreview();
    }

    private void addSectionLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(0xFF94A3B8);
        tv.setTextSize(14);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(6, 2, 6, 8);
        optionsColumn.addView(tv);
    }

    private void addOption(String title, String val, Runnable onClick) {
        UiTheme.Palette p = UiTheme.palette(this);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setFocusable(true);
        row.setPadding(22, 16, 22, 16);

        StateListDrawable sld = new StateListDrawable();
        GradientDrawable focused = new GradientDrawable();
        focused.setColor(0xF0151C2B);
        focused.setStroke(3, 0xFFFBBF24);
        focused.setCornerRadius(20f);

        GradientDrawable normal = new GradientDrawable();
        normal.setColor(0xAA0C111C);
        normal.setStroke(1, 0x1FFFFFFF);
        normal.setCornerRadius(20f);

        sld.addState(new int[]{android.R.attr.state_focused}, focused);
        sld.addState(new int[]{}, normal);
        row.setBackground(sld);
        row.setOnFocusChangeListener((v, hasFocus) -> {
            v.animate().scaleX(hasFocus ? 1.015f : 1f).scaleY(hasFocus ? 1.015f : 1f).setDuration(140).start();
        });

        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextColor(0xFFF8FAFC);
        tvTitle.setTextSize(15.5f);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(tvTitle, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvVal = new TextView(this);
        tvVal.setText(val);
        tvVal.setTextColor(0xFFFDE68A);
        tvVal.setTextSize(14f);
        tvVal.setTypeface(Typeface.DEFAULT_BOLD);
        tvVal.setMaxWidth(420);
        tvVal.setSingleLine(true);
        tvVal.setEllipsize(TextUtils.TruncateAt.END);
        GradientDrawable vbg = new GradientDrawable();
        vbg.setColor(0x66050810);
        vbg.setStroke(1, 0x33FBBF24);
        vbg.setCornerRadius(16f);
        tvVal.setBackground(vbg);
        tvVal.setPadding(16, 7, 16, 7);
        row.addView(tvVal);

        row.setOnClickListener(v -> {
            PcmAudioEngine.playSfx(this, PcmAudioEngine.SFX_NEXT);
            onClick.run();
        });

        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = 10;
        optionsColumn.addView(row, rlp);
        optionRows.add(row);
    }

    private void renderPreview() {
        previewPanel.removeAllViews();
        UiTheme.Palette p = UiTheme.palette(this);

        TextView pHdr = new TextView(this);
        pHdr.setText("👁️  المعاينة الحية المباشرة");
        pHdr.setTextColor(0xFFFBBF24);
        pHdr.setTypeface(Typeface.DEFAULT_BOLD);
        pHdr.setTextSize(17);
        pHdr.setPadding(0, 0, 0, 10);
        previewPanel.addView(pHdr);

        if (currentTab == TAB_APPEARANCE || currentTab == TAB_CLOCK_LAYOUT) {
            buildMiniHomePreview(p);
        } else if (currentTab == TAB_ADHAN) {
            buildPrayerPreview(p);
        } else if (currentTab == TAB_GAMES) {
            buildGamesPreview(p);
        } else if (currentTab == TAB_MOBILE) {
            buildMobileQrPreview(p);
        } else {
            buildSystemHealthPreview(p);
        }
    }

    private void buildMiniHomePreview(UiTheme.Palette p) {
        FrameLayout tvScreen = new FrameLayout(this);
        GradientDrawable frameBg = new GradientDrawable();
        frameBg.setColor(0xFF040811);
        frameBg.setStroke(3, p.accent);
        frameBg.setCornerRadius(18f);
        tvScreen.setBackground(frameBg);
        tvScreen.setPadding(3, 3, 3, 3);

        ivMiniWall = new ImageView(this);
        ivMiniWall.setScaleType(ImageView.ScaleType.CENTER_CROP);
        setMiniWallpaperImage(0);
        tvScreen.addView(ivMiniWall, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        miniScrim = new View(this);
        tvScreen.addView(miniScrim, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(16, 10, 16, 12);

        tvMiniMarkets = new TextView(this);
        tvMiniMarkets.setText("جدة • 24°C   |   الدولار 3.75 ر.س   •   الذهب");
        tvMiniMarkets.setTextSize(10);
        tvMiniMarkets.setTypeface(Typeface.DEFAULT_BOLD);
        inner.addView(tvMiniMarkets);

        // Top mini row
        LinearLayout mid = new LinearLayout(this);
        mid.setOrientation(LinearLayout.HORIZONTAL);
        mid.setGravity(Gravity.CENTER_VERTICAL);

        tvMiniClock = new TextView(this);
        tvMiniClock.setTextColor(Color.WHITE);
        tvMiniClock.setTypeface(Typeface.DEFAULT_BOLD);
        mid.addView(tvMiniClock, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        miniHadithCard = new LinearLayout(this);
        miniHadithCard.setOrientation(LinearLayout.VERTICAL);
        miniHadithCard.setPadding(12, 8, 12, 8);
        TextView mhT = new TextView(this);
        mhT.setText("حديث اليوم");
        mhT.setTextColor(p.accent);
        mhT.setTextSize(10);
        mhT.setTypeface(Typeface.DEFAULT_BOLD);
        TextView mhB = new TextView(this);
        mhB.setText("يسروا ولا تعسروا وبشروا ولا تنفروا");
        mhB.setTextColor(0xFFF8FAFC);
        mhB.setTextSize(11);
        miniHadithCard.addView(mhT);
        miniHadithCard.addView(mhB);
        mid.addView(miniHadithCard, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        inner.addView(mid, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        // Prayer bar preview
        miniPrayerCard = new LinearLayout(this);
        miniPrayerCard.setOrientation(LinearLayout.HORIZONTAL);
        miniPrayerCard.setGravity(Gravity.CENTER_VERTICAL);
        miniPrayerCard.setPadding(12, 7, 12, 7);
        tvMiniPrayerTxt = new TextView(this);
        tvMiniPrayerTxt.setTextSize(10);
        tvMiniPrayerTxt.setTypeface(Typeface.DEFAULT_BOLD);
        tvMiniPrayerTxt.setSingleLine(true);
        tvMiniPrayerTxt.setEllipsize(TextUtils.TruncateAt.END);
        miniPrayerCard.addView(tvMiniPrayerTxt, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        tvMiniClubTxt = new TextView(this);
        tvMiniClubTxt.setTextColor(0xFFFBBF24);
        tvMiniClubTxt.setTextSize(10);
        tvMiniClubTxt.setTypeface(Typeface.DEFAULT_BOLD);
        tvMiniClubTxt.setPadding(8, 0, 0, 0);
        miniPrayerCard.addView(tvMiniClubTxt);

        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        plp.bottomMargin = 8;
        inner.addView(miniPrayerCard, plp);

        // Dock shape preview
        miniDockRow = new LinearLayout(this);
        miniDockRow.setOrientation(LinearLayout.HORIZONTAL);
        inner.addView(miniDockRow, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 54));

        tvScreen.addView(inner, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        previewPanel.addView(tvScreen, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 290));

        tvMiniCaption = new TextView(this);
        tvMiniCaption.setTextColor(0xFFCBD5E1);
        tvMiniCaption.setTextSize(13);
        tvMiniCaption.setPadding(6, 12, 6, 0);
        previewPanel.addView(tvMiniCaption);

        updateMiniPreviewValues();
    }

    private void updateMiniPreviewValues() {
        if (tvMiniClock == null) return;
        setMiniWallpaperImage(previewWallStep);
        UiTheme.Palette p = UiTheme.palette(this);
        miniScrim.setBackgroundColor(UiTheme.dimmerScrimColor(this));

        boolean use24h = Prefs.is24h(this);
        boolean sec = Prefs.isShowSeconds(this);
        String pattern = use24h ? (sec ? "HH:mm:ss" : "HH:mm") : (sec ? "hh:mm:ss a" : "hh:mm a");
        tvMiniClock.setText(new SimpleDateFormat(pattern, new Locale("ar")).format(new Date()));
        int cSize = Prefs.getClockSize(this);
        tvMiniClock.setTextSize(cSize == 2 ? 22 : (cSize == 1 ? 26 : 31));

        tvMiniMarkets.setVisibility(Prefs.showMarkets(this) ? View.VISIBLE : View.INVISIBLE);
        tvMiniMarkets.setTextColor(p.accent);
        miniHadithCard.setVisibility(Prefs.showHadith(this) ? View.VISIBLE : View.INVISIBLE);
        miniHadithCard.setBackground(UiTheme.makeCardBg(this, false));
        miniPrayerCard.setBackground(UiTheme.makeCardBg(this, true));

        PrayerCalculator.PrayerInfo info = PrayerCalculator.calculateToday(this);
        tvMiniPrayerTxt.setText(info.nextLine);
        tvMiniPrayerTxt.setTextColor(p.accent);
        tvMiniClubTxt.setVisibility(Prefs.showClub(this) ? View.VISIBLE : View.GONE);
        tvMiniClubTxt.setText(Prefs.getClubTitle(this));

        miniDockRow.removeAllViews();
        String[] sampleApps = {"▶ YouTube", "🎬 Netflix", "🎮 الألعاب"};
        for (int i = 0; i < sampleApps.length; i++) {
            TextView pill = new TextView(this);
            pill.setText(sampleApps[i]);
            pill.setTextColor(Color.WHITE);
            pill.setTextSize(11);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setGravity(Gravity.CENTER);
            pill.setBackground(UiTheme.makeDockCardBg(this, i == 0));
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
            if (i < 2) dlp.setMarginEnd(8);
            miniDockRow.addView(pill, dlp);
        }

        if (tvMiniCaption != null) {
            tvMiniCaption.setText("• الثيم: " + UiTheme.THEME_NAMES[Prefs.getThemeColor(this) % UiTheme.THEME_NAMES.length]
                    + "\n• الشكل: " + UiTheme.SHAPE_NAMES[Prefs.getCardShape(this) % UiTheme.SHAPE_NAMES.length]
                    + "\n• الانتقال: " + UiTheme.TRANS_NAMES[Prefs.getTransition(this) % UiTheme.TRANS_NAMES.length]
                    + "   |   كل " + Prefs.getWallIntervalSec(this) + " ث");
        }
    }

    private void setMiniWallpaperImage(int step) {
        if (ivMiniWall == null) return;
        int src = Prefs.getWallSource(this);
        java.util.List<File> custom = PhoneRemoteServer.sortedWallpapers(this);
        if (src != 1 && !custom.isEmpty() && (src == 2 || step % (custom.size() + 4) < custom.size())) {
            Bitmap bmp = PhoneRemoteServer.decodeScaledBitmap(custom.get(step % custom.size()).getAbsolutePath(), 640);
            if (bmp != null) {
                ivMiniWall.setImageBitmap(bmp);
                return;
            }
        }
        int[] walls = {R.drawable.bg_alula, R.drawable.bg_saudi1, R.drawable.bg_saudi2, R.drawable.bg_saudi3};
        ivMiniWall.setImageResource(walls[step % walls.length]);
    }

    private void animateMiniWallpaper() {
        if (ivMiniWall == null) return;
        previewWallStep++;
        int trans = Prefs.getTransition(this);
        if (trans == 1) {
            ivMiniWall.animate().translationX(-60f).alpha(0.25f).setDuration(250).withEndAction(() -> {
                setMiniWallpaperImage(previewWallStep);
                ivMiniWall.setTranslationX(60f);
                ivMiniWall.animate().translationX(0f).alpha(1f).setDuration(300).start();
            }).start();
        } else if (trans == 2) {
            setMiniWallpaperImage(previewWallStep);
            ivMiniWall.setScaleX(1.0f);
            ivMiniWall.setScaleY(1.0f);
            ivMiniWall.animate().scaleX(1.1f).scaleY(1.1f).setDuration(700).start();
        } else {
            ivMiniWall.setScaleX(1f);
            ivMiniWall.setScaleY(1f);
            ivMiniWall.animate().alpha(0.2f).setDuration(250).withEndAction(() -> {
                setMiniWallpaperImage(previewWallStep);
                ivMiniWall.animate().alpha(1f).setDuration(350).start();
            }).start();
        }
    }

    private void buildPrayerPreview(UiTheme.Palette p) {
        PrayerCalculator.PrayerInfo info = PrayerCalculator.calculateToday(this);
        TextView nextTv = new TextView(this);
        nextTv.setText("🕌  " + info.nextLine);
        nextTv.setTextColor(p.accent);
        nextTv.setTypeface(Typeface.DEFAULT_BOLD);
        nextTv.setTextSize(15);
        nextTv.setPadding(12, 10, 12, 10);
        nextTv.setBackground(UiTheme.makeCardBg(this, true));
        previewPanel.addView(nextTv);

        TextView voiceTv = new TextView(this);
        voiceTv.setText("🎙️ المؤذن: " + UiTheme.VOICE_NAMES[Prefs.getAdhanVoice(this) % UiTheme.VOICE_NAMES.length]
                + "  •  الصوت: " + Prefs.getAdhanVolume(this) + "%"
                + (AdhanPlayer.isPlaying() ? "  (🔊 يصدح الآن)" : ""));
        voiceTv.setTextColor(0xFFFDE047);
        voiceTv.setTextSize(13);
        voiceTv.setPadding(6, 12, 6, 8);
        previewPanel.addView(voiceTv);

        String[] rows = PrayerCalculator.getFormattedSchedule(this);
        for (String r : rows) {
            TextView tv = new TextView(this);
            tv.setText(r);
            tv.setTextColor(0xFFF8FAFC);
            tv.setTextSize(14);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tv.setPadding(14, 10, 14, 10);
            GradientDrawable rbg = new GradientDrawable();
            rbg.setColor(0x5513233A);
            rbg.setStroke(1, 0x33FFFFFF);
            rbg.setCornerRadius(12f);
            tv.setBackground(rbg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = 6;
            previewPanel.addView(tv, lp);
        }
    }

    private void buildGamesPreview(UiTheme.Palette p) {
        int stay = Prefs.getQuizRevealStaySec(this);
        TextView flow = new TextView(this);
        flow.setText("🕹️ مسار السؤال التلقائي:\n\n"
                + "1️⃣ يظهر السؤال فقط على التلفزيون + حالة اللاعبين (✅ جاوب / ⏳ لسا)\n\n"
                + "2️⃣ عند إجابة الجميع أو انتهاء (" + Prefs.getGameDefaultTime(this) + " ث) تظهر الإجابة والنتائج\n\n"
                + "3️⃣ " + (stay > 0 ? "تبقى النتيجة " + stay + " ثوانٍ ثم تنتقل تلقائياً للسؤال التالي" : "تنتظر ضغطة الريموت للانتقال") + "\n\n"
                + "⏸️ يتوفر زر «إيقاف مؤقت» في أي لحظة + 134 سؤالاً متجدداً لا تتكرر");
        flow.setTextColor(0xFFE2E8F0);
        flow.setTextSize(14);
        flow.setLineSpacing(4f, 1.1f);
        flow.setPadding(16, 16, 16, 16);
        flow.setBackground(UiTheme.makeCardBg(this, false));
        previewPanel.addView(flow);
    }

    private void buildMobileQrPreview(UiTheme.Palette p) {
        String base = Prefs.qrBaseUrl(this);
        String lan = Prefs.detectLocalBaseUrl();
        String targetUrl = base;
        String targetTitle = "⚙️ لوحة التحكم الشاملة";
        int mode = mobileQrTarget % 4;
        if (mode == 1) {
            targetUrl = base + "/photos";
            targetTitle = "🖼️ صفحة رفع الصور للخلفية";
        } else if (mode == 2) {
            targetUrl = base + "/play";
            targetTitle = "🎮 صالة ألعاب الجوال";
        } else if (mode == 3) {
            targetUrl = lan;
            targetTitle = "🏠 الرابط المحلي السريع (المنزل)";
        }

        LinearLayout qrBox = new LinearLayout(this);
        qrBox.setOrientation(LinearLayout.VERTICAL);
        qrBox.setGravity(Gravity.CENTER);
        qrBox.setBackground(UiTheme.makeCardBg(this, true));
        qrBox.setPadding(16, 14, 16, 14);

        TextView tHdr = new TextView(this);
        tHdr.setText(targetTitle);
        tHdr.setTextColor(0xFFFBBF24);
        tHdr.setTypeface(Typeface.DEFAULT_BOLD);
        tHdr.setTextSize(15);
        tHdr.setPadding(0, 0, 0, 10);
        qrBox.addView(tHdr);

        ImageView iv = new ImageView(this);
        iv.setBackgroundColor(Color.WHITE);
        iv.setPadding(10, 10, 10, 10);
        Bitmap bmp = QrHelper.toBitmap(targetUrl, 230);
        if (bmp != null) iv.setImageBitmap(bmp);
        qrBox.addView(iv, new LinearLayout.LayoutParams(245, 245));

        TextView urlTv = new TextView(this);
        urlTv.setText("🌐 رابط الباركود:\n" + targetUrl + "\n\n🏠 رابط المنزل المباشر:\n" + lan);
        urlTv.setTextColor(p.accent);
        urlTv.setTextSize(12);
        urlTv.setTypeface(Typeface.DEFAULT_BOLD);
        urlTv.setGravity(Gravity.CENTER);
        urlTv.setPadding(0, 10, 0, 4);
        qrBox.addView(urlTv);

        previewPanel.addView(qrBox);
    }

    private void buildSystemHealthPreview(UiTheme.Palette p) {
        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        if (am != null) am.getMemoryInfo(mi);
        long freeMb = mi.availMem / (1024L * 1024L);
        long totMb = mi.totalMem / (1024L * 1024L);

        boolean stockPresent = new File("/system/app/TvLauncher_Cetus_1_A/TvLauncher_Cetus_1_A.apk").exists();
        boolean backupOk = new File("/sdcard/UrTV7_Backup/TvLauncher_Cetus_1_A.apk").exists();
        String ethIp = getIfaceIp("eth0");
        String wlanIp = getIfaceIp("wlan0");
        String netLine = !ethIp.isEmpty()
                ? ("✅ كابل الشبكة متصل (eth0): " + ethIp)
                : (!wlanIp.isEmpty() ? ("✅ واي فاي متصل (wlan0): " + wlanIp) : "⚠️ غير متصل — افتح إعدادات الشبكة");

        TextView tv = new TextView(this);
        tv.setText("📊 الذاكرة المتاحة:  " + freeMb + " / " + totMb + " ميجابايت\n\n"
                + "🌐 حالة الشبكة:\n"
                + netLine + "\n\n"
                + "🏠 الواجهة الأساسية للتلفزيون:\n"
                + (stockPresent ? "⚠️ الواجهة القديمة ما زالت في /system" : "✅ محذوفة ومحرّرة — واجهة تلفزيونك هي الوحيدة") + "\n\n"
                + "♿ خدمة التوجيه السريع لزر الهوم:\n"
                + (HomeKeyAccessibilityService.isConnected() ? "✅ متصلة وتعيدك فوراً بدون الواجهة القديمة" : "⚠️ تحتاج تفعيل من الخيار المجاور") + "\n\n"
                + "💾 ملف الاسترداد (Backup):\n"
                + (backupOk ? "✅ محفوظ في /sdcard/UrTV7_Backup + Desktop" : "ℹ️ غير موجود في الذاكرة الداخلية") + "\n\n"
                + "🔊 محرك الصوت + بنك الأسئلة:\n"
                + "✅ PcmAudioEngine 44.1kHz  •  134 سؤالاً متجدداً");
        tv.setTextColor(0xFFF8FAFC);
        tv.setTextSize(14);
        tv.setLineSpacing(4f, 1.1f);
        tv.setPadding(16, 16, 16, 16);
        tv.setBackground(UiTheme.makeCardBg(this, false));
        previewPanel.addView(tv);
    }

    private String getIfaceIp(String ifaceName) {
        try {
            NetworkInterface nif = NetworkInterface.getByName(ifaceName);
            if (nif == null || !nif.isUp()) return "";
            for (InetAddress addr : Collections.list(nif.getInetAddresses())) {
                if (!addr.isLoopbackAddress() && addr instanceof Inet4Address) {
                    return addr.getHostAddress();
                }
            }
        } catch (Exception ignored) { }
        return "";
    }

    private Button makeActionPill(String text, int fill, Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setFocusable(true);
        b.setPadding(20, 10, 20, 10);
        StateListDrawable sld = new StateListDrawable();
        GradientDrawable focused = new GradientDrawable();
        focused.setColor(fill);
        focused.setStroke(3, 0xFFFBBF24);
        focused.setCornerRadius(16f);
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(fill);
        normal.setStroke(1, 0x44FFFFFF);
        normal.setCornerRadius(16f);
        sld.addState(new int[]{android.R.attr.state_focused}, focused);
        sld.addState(new int[]{}, normal);
        b.setBackground(sld);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private void activateDefaultLauncherDirect() {
        if (isSh7DefaultHome()) {
            Toast.makeText(this, "✅ SH7 هي الواجهة الرئيسية بالفعل!", Toast.LENGTH_SHORT).show();
            renderOptions(false);
            return;
        }
        // 1. Try instant silent root assignment first
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", "cmd package set-home-activity sa.urtv.tv7/.HomeActivity"});
            if (p.waitFor() == 0) {
                Toast.makeText(this, "✅ تم تعيين SH7 كواجهة رئيسية بنجاح!", Toast.LENGTH_LONG).show();
                renderOptions(false);
                return;
            }
        } catch (Throwable ignored) { }
        // 2. Try official Android 10+ RoleManager system picker
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            try {
                android.app.role.RoleManager rm = (android.app.role.RoleManager) getSystemService(ROLE_SERVICE);
                if (rm != null && rm.isRoleAvailable(android.app.role.RoleManager.ROLE_HOME)
                        && !rm.isRoleHeld(android.app.role.RoleManager.ROLE_HOME)) {
                    Intent ri = rm.createRequestRoleIntent(android.app.role.RoleManager.ROLE_HOME);
                    if (ri.resolveActivity(getPackageManager()) != null) {
                        startActivityForResult(ri, 901);
                        return;
                    }
                }
            } catch (Throwable ignored) { }
        }
        // 3. Try system Home Settings if supported and >1 launcher
        try {
            Intent hs = new Intent(Settings.ACTION_HOME_SETTINGS);
            Intent hq = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
            List<android.content.pm.ResolveInfo> homes = getPackageManager().queryIntentActivities(hq, 0);
            if (homes != null && homes.size() > 1 && hs.resolveActivity(getPackageManager()) != null) {
                startActivity(hs);
                return;
            }
        } catch (Throwable ignored) { }
        // 4. Fallback on restricted Google TV / Xiaomi: activate Home Key service directly
        activateHomeKeyDirect();
    }

    private void activateHomeKeyDirect() {
        if (isHomeKeyServiceEnabled()) {
            Toast.makeText(this, "✅ زر الهوم مفعّل ويعمل بالفعل!", Toast.LENGTH_SHORT).show();
            renderOptions(false);
            return;
        }
        // 1. Try instant silent root enable (zero extra screens!)
        try {
            Process p = Runtime.getRuntime().exec(new String[]{
                    "su", "-c",
                    "settings put secure enabled_accessibility_services sa.urtv.tv7/sa.urtv.tv7.HomeKeyAccessibilityService; settings put secure accessibility_enabled 1"
            });
            if (p.waitFor() == 0) {
                Toast.makeText(this, "✅ تم تفعيل زر الهوم لنظام SH7 تلقائياً!", Toast.LENGTH_LONG).show();
                renderOptions(false);
                return;
            }
        } catch (Throwable ignored) { }
        // 2. Non-root TV: jump straight into Accessibility Settings
        try {
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        } catch (Exception e) {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        }
    }

    private boolean restoreOldLaunchersViaRoot() {
        try {
            StringBuilder cmd = new StringBuilder();
            cmd.append("SAVED=$(cat /sdcard/SH7_old_launchers.txt 2>/dev/null); ");
            cmd.append("for P in $SAVED com.google.android.tvlauncher com.google.android.apps.tv.launcherx com.google.android.leanbacklauncher com.cultraview.launcher.technical.hs551 com.mitv.tvhome com.xiaomi.tv.launcher com.tcl.tv.launcher com.hisense.tv.launcher com.android.tv.launcher; do ");
            cmd.append("pm enable \"$P\" 2>/dev/null || true; done");
            Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", cmd.toString()});
            return p.waitFor() == 0;
        } catch (Throwable t) {
            return false;
        }
    }

    private boolean isSh7DefaultHome() {
        try {
            Intent home = new Intent(Intent.ACTION_MAIN);
            home.addCategory(Intent.CATEGORY_HOME);
            android.content.pm.ResolveInfo ri = getPackageManager().resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY);
            if (ri != null && ri.activityInfo != null && getPackageName().equals(ri.activityInfo.packageName)) {
                return true;
            }
            List<android.content.pm.ResolveInfo> all = getPackageManager().queryIntentActivities(home, 0);
            if (all != null && all.size() == 1 && getPackageName().equals(all.get(0).activityInfo.packageName)) {
                return true;
            }
        } catch (Throwable ignored) { }
        return false;
    }

    private boolean isHomeKeyServiceEnabled() {
        if (HomeKeyAccessibilityService.isConnected()) return true;
        try {
            android.view.accessibility.AccessibilityManager am =
                    (android.view.accessibility.AccessibilityManager) getSystemService(ACCESSIBILITY_SERVICE);
            if (am != null) {
                List<android.accessibilityservice.AccessibilityServiceInfo> list =
                        am.getEnabledAccessibilityServiceList(android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK);
                if (list != null) {
                    for (android.accessibilityservice.AccessibilityServiceInfo info : list) {
                        if (info.getId() != null && info.getId().contains(getPackageName())) return true;
                    }
                }
            }
        } catch (Throwable ignored) { }
        try {
            String enabled = Settings.Secure.getString(getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            return enabled != null && (enabled.contains("HomeKeyAccessibilityService") || enabled.contains(getPackageName()));
        } catch (Throwable t) {
            return false;
        }
    }
}
