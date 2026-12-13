package sa.urtv.tv7;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeActivity extends AppCompatActivity {

    public static volatile boolean isForeground = false;

    public static class AppItem {
        public final String label;
        public final String packageName;
        public final Drawable icon;

        public AppItem(String label, String packageName, Drawable icon) {
            this.label = label;
            this.packageName = packageName;
            this.icon = icon;
        }
    }

    private static final String[] VERSES_HADITH = {
            "قال رسول الله ﷺ: «يسروا ولا تعسروا، وبشروا ولا تنفروا»",
            "قال تعالى: ﴿أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ﴾",
            "قال رسول الله ﷺ: «خيركم من تعلّم القرآن وعلّمه»",
            "قال تعالى: ﴿فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا﴾",
            "قال رسول الله ﷺ: «الكلمة الطيبة صدقة»",
            "قال تعالى: ﴿وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ﴾",
            "قال رسول الله ﷺ: «أحبّ الأعمال إلى الله أدومها وإن قلّ»"
    };

    private ImageView ivWallpaper;
    private View rootOverlay;
    private LinearLayout cardHadith;
    private LinearLayout cardBottom;
    private LinearLayout clubBox;
    private TextView tvClock;
    private TextView tvDate;
    private TextView tvPhoneUrl;
    private TextView tvMarkets;
    private TextView tvVerse;
    private TextView tvNextPrayer;
    private TextView tvPrayer;
    private TextView tvClub;
    private Button btnStopAudio;
    private Button btnAdhkar;
    private Button btnQuran;
    private Button btnGames;
    private Button btnHdmi;
    private Button btnSettings;
    private Button btnClubLive;
    private RecyclerView rvApps;
    private String aiDuaText = "";
    private String aiClubNote = "";

    private PhoneRemoteServer phoneServer;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final int[] wallpapers = {R.drawable.bg_alula, R.drawable.bg_saudi1, R.drawable.bg_saudi2, R.drawable.bg_saudi3};
    private int wallIdx = 0;
    private String lastFetchedDate = "";
    private long lastFetchMs = 0L;
    private int lastAppliedPrefVer = -1;
    private int lastAppliedUploadVer = -1;
    private int lastAppliedWallSrc = -1;
    private int lastAppliedCityIdx = -1;
    private String lastShownCustomPath = null;
    private int lastShownResId = R.drawable.bg_alula;
    private int verseIdx = 0;
    private int tickCounter = 0;
    private int loadedAppCount = -1;

    private final Runnable clockTick = new Runnable() {
        @Override
        public void run() {
            int ver = Prefs.getVersion(HomeActivity.this);
            if (ver != lastAppliedPrefVer) {
                lastAppliedPrefVer = ver;
                applyAppearance();
                rescheduleWallpaperTick();
            }
            int upVer = Prefs.getPhotoUploadVer(HomeActivity.this);
            if (upVer != lastAppliedUploadVer) {
                lastAppliedUploadVer = upVer;
                showLatestUploadedPhoto();
                rescheduleWallpaperTick();
            }
            tickCounter++;
            if (tickCounter <= 30 && tickCounter % 3 == 0 && loadedAppCount < 6) {
                loadApps();
            }
            if (tickCounter % 45 == 0) {
                verseIdx = (verseIdx + 1) % (VERSES_HADITH.length + (aiDuaText.isEmpty() ? 0 : 1));
                if (tvVerse != null) {
                    if (!aiDuaText.isEmpty() && verseIdx == VERSES_HADITH.length) {
                        tvVerse.setText("🤲  " + aiDuaText);
                    } else {
                        tvVerse.setText(VERSES_HADITH[verseIdx % VERSES_HADITH.length]);
                    }
                }
            }
            updateClockAndPrayers();
            syncAudioIndicator();
            handler.postDelayed(this, 1000);
        }
    };

    private final Runnable wallTick = new Runnable() {
        @Override
        public void run() {
            cycleWallpaper();
            handler.postDelayed(this, Prefs.getWallIntervalSec(HomeActivity.this) * 1000L);
        }
    };

    private final Runnable idleScreensaverTask = () -> {
        if (isForeground && Prefs.getIdleScreensaverMin(HomeActivity.this) > 0) {
            try {
                startActivity(new Intent(HomeActivity.this, AdhkarRelaxActivity.class));
            } catch (Throwable ignored) { }
        }
    };

    private void resetIdleScreensaver() {
        handler.removeCallbacks(idleScreensaverTask);
        int mins = Prefs.getIdleScreensaverMin(this);
        if (mins > 0) {
            handler.postDelayed(idleScreensaverTask, mins * 60L * 1000L);
        }
    }

    @Override
    public boolean dispatchKeyEvent(android.view.KeyEvent event) {
        resetIdleScreensaver();
        return super.dispatchKeyEvent(event);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setVolumeControlStream(android.media.AudioManager.STREAM_MUSIC);
        android.util.Log.i("UrTV7", "HomeActivity onCreate instance=" + System.identityHashCode(this));
        setContentView(R.layout.activity_home);

        ivWallpaper = findViewById(R.id.ivWallpaper);
        rootOverlay = findViewById(R.id.rootOverlay);
        cardHadith = findViewById(R.id.cardHadith);
        cardBottom = findViewById(R.id.cardBottom);
        clubBox = findViewById(R.id.clubBox);
        tvClock = findViewById(R.id.tvClock);
        tvDate = findViewById(R.id.tvDate);
        tvPhoneUrl = findViewById(R.id.tvPhoneUrl);
        tvMarkets = findViewById(R.id.tvMarkets);
        tvVerse = findViewById(R.id.tvVerse);
        tvNextPrayer = findViewById(R.id.tvNextPrayer);
        tvPrayer = findViewById(R.id.tvPrayer);
        tvClub = findViewById(R.id.tvClub);
        rvApps = findViewById(R.id.rvApps);

        btnStopAudio = findViewById(R.id.btnStopAudio);
        btnStopAudio.setOnClickListener(v -> {
            PcmAudioEngine.stop();
            syncAudioIndicator();
        });

        btnAdhkar = findViewById(R.id.btnAdhkar);
        if (btnAdhkar != null) {
            btnAdhkar.setOnClickListener(v -> startActivity(new Intent(this, AdhkarRelaxActivity.class)));
        }

        btnQuran = findViewById(R.id.btnQuran);
        btnQuran.setOnClickListener(v -> startActivity(new Intent(this, TilawahActivity.class)));

        btnGames = findViewById(R.id.btnGames);
        btnGames.setOnClickListener(v -> startActivity(new Intent(this, GamesActivity.class)));

        btnHdmi = findViewById(R.id.btnHdmi);
        btnHdmi.setOnClickListener(v -> openHdmiInputs());

        btnSettings = findViewById(R.id.btnSettings);
        btnSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));

        if (clubBox != null) {
            btnClubLive = new Button(this);
            btnClubLive.setText("📺  البث المباشر");
            btnClubLive.setTextColor(0xFFFFFFFF);
            btnClubLive.setTextSize(13f);
            btnClubLive.setFocusable(true);
            btnClubLive.setPadding(16, 6, 16, 6);
            btnClubLive.setBackground(UiTheme.makeCardBg(this, true));
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            blp.setMarginStart(10);
            clubBox.addView(btnClubLive, blp);
            btnClubLive.setVisibility(View.GONE);
            btnClubLive.setOnClickListener(v -> openClubLiveStream());
        }

        rvApps.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        loadApps();
        lastAppliedUploadVer = Prefs.getPhotoUploadVer(this);
        showInitialWallpaper();
        updateClockAndPrayers();
        AdhanScheduler.scheduleAll(this);
        fetchLiveTopData();
        fetchAiWidgetsAsync();
        TelemetryHelper.pingAsync(this, false);
        TelemetryHelper.publishTunnel(this, Prefs.getPublicBaseUrl(this));

        phoneServer = new PhoneRemoteServer(this);
        phoneServer.start();
    }

    private void openHdmiInputs() {
        PackageManager pm = getPackageManager();
        Intent tvUi = pm.getLaunchIntentForPackage("com.hisilicon.tvui");
        if (tvUi != null) {
            startActivity(tvUi);
            return;
        }
        try {
            startActivity(new Intent("com.android.tv.action.VIEW_INPUTS"));
        } catch (Exception e) {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    private void openClubLiveStream() {
        try {
            String url = Prefs.getClubLiveUrl(this);
            if (url.isEmpty()) {
                String q = Prefs.getClubTitle(this).replaceAll("[^\\p{L}0-9\\s]", "").trim() + " بث مباشر";
                url = "https://www.youtube.com/results?search_query=" + android.net.Uri.encode(q);
            }
            Intent i = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Throwable ignored) { }
    }

    private void fetchAiWidgetsAsync() {
        executor.execute(() -> {
            String dua = AiHelper.fetchTimeAwareDua(this);
            AiHelper.ClubMatchInfo club = AiHelper.fetchClubMatchInfo(this, Prefs.getClubTitle(this));
            handler.post(() -> {
                if (!dua.isEmpty()) {
                    aiDuaText = dua;
                    if (tvVerse != null) tvVerse.setText("🤲  " + aiDuaText);
                }
                if (club != null && !club.summary.isEmpty()) {
                    aiClubNote = club.summary;
                    if (tvClub != null) tvClub.setText(Prefs.getClubTitle(this) + "\n" + aiClubNote);
                }
                if (btnClubLive != null) {
                    btnClubLive.setVisibility(club != null && club.isLive ? View.VISIBLE : View.GONE);
                }
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        isForeground = true;
        lastAppliedPrefVer = Prefs.getVersion(this);
        applyAppearance();
        if (ivWallpaper != null && ivWallpaper.getDrawable() == null) {
            restoreCurrentWallpaper();
        }
        syncAudioIndicator();
        int upVer = Prefs.getPhotoUploadVer(this);
        if (upVer != lastAppliedUploadVer) {
            lastAppliedUploadVer = upVer;
            showLatestUploadedPhoto();
        }
        loadApps();
        if (!PrayerCalculator.todayKey().equals(lastFetchedDate)
                || System.currentTimeMillis() - lastFetchMs > 30 * 60 * 1000L) {
            fetchLiveTopData();
        }
        AdhanScheduler.scheduleAll(this);
        handler.removeCallbacks(clockTick);
        handler.post(clockTick);
        rescheduleWallpaperTick();
        resetIdleScreensaver();
    }

    private void rescheduleWallpaperTick() {
        handler.removeCallbacks(wallTick);
        if (Prefs.getTransition(this) != 3) {
            handler.postDelayed(wallTick, Prefs.getWallIntervalSec(this) * 1000L);
        }
    }

    @Override
    protected void onPause() {
        isForeground = false;
        super.onPause();
        handler.removeCallbacks(clockTick);
        handler.removeCallbacks(wallTick);
        handler.removeCallbacks(idleScreensaverTask);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (ivWallpaper != null && ivWallpaper.getDrawable() == null) {
            restoreCurrentWallpaper();
        }
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        // Only free wallpaper bitmap when the entire app is backgrounded (e.g. YouTube/SmartTube is open)
        if (level >= TRIM_MEMORY_UI_HIDDEN && ivWallpaper != null) {
            ivWallpaper.animate().cancel();
            ivWallpaper.setImageDrawable(null);
        }
    }

    private void syncAudioIndicator() {
        if (btnStopAudio == null) return;
        boolean playing = PcmAudioEngine.isPlaying();
        btnStopAudio.setVisibility(playing ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onDestroy() {
        if (phoneServer != null) phoneServer.stop();
        super.onDestroy();
    }

    private void applyAppearance() {
        UiTheme.Palette p = UiTheme.palette(this);
        if (rootOverlay != null) {
            rootOverlay.setBackgroundColor(UiTheme.dimmerScrimColor(this));
        }
        tvMarkets.setVisibility(Prefs.showMarkets(this) ? View.VISIBLE : View.GONE);
        cardHadith.setVisibility(Prefs.showHadith(this) ? View.VISIBLE : View.GONE);
        clubBox.setVisibility(Prefs.showClub(this) ? View.VISIBLE : View.GONE);
        if (tvClub != null) {
            String baseClub = Prefs.getClubTitle(this);
            tvClub.setText(aiClubNote.isEmpty() ? baseClub : (baseClub + "\n" + aiClubNote));
        }

        cardHadith.setBackground(UiTheme.makeCardBg(this, false));
        cardBottom.setBackground(UiTheme.makeCardBg(this, false));
        tvNextPrayer.setTextColor(p.accent);
        tvMarkets.setTextColor(p.accent);

        int cSize = Prefs.getClockSize(this);
        tvClock.setTextSize(cSize == 2 ? 50f : (cSize == 1 ? 62f : 74f));

        if (tvPhoneUrl != null) {
            tvPhoneUrl.setVisibility(View.VISIBLE);
            String cityName = SaudiCities.current(this).nameAr;
            if (Prefs.showPhoneHint(this)) {
                tvPhoneUrl.setText("بتوقيت " + cityName + "  •  📱 " + Prefs.effectiveBaseUrl(this));
            } else {
                tvPhoneUrl.setText("بتوقيت " + cityName);
            }
            tvPhoneUrl.setTextColor(0xFF94A3B8);
        }

        int curCity = Prefs.getCityIndex(this);
        if (lastAppliedCityIdx != curCity) {
            int prevCity = lastAppliedCityIdx;
            lastAppliedCityIdx = curCity;
            if (prevCity != -1) {
                fetchLiveTopData();
                TelemetryHelper.pingAsync(this, true);
            }
        }

        int curSrc = Prefs.getWallSource(this);
        if (lastAppliedWallSrc != curSrc) {
            int prev = lastAppliedWallSrc;
            lastAppliedWallSrc = curSrc;
            if (prev != -1) {
                if (curSrc == 1) {
                    ivWallpaper.setImageResource(wallpapers[0]);
                } else if (curSrc == 2) {
                    showLatestUploadedPhoto();
                }
            }
        }

        styleTopButton(btnStopAudio, p, 0xFFFCA5A5);
        styleTopButton(btnAdhkar, p, 0xFF86EFAC);
        styleTopButton(btnQuran, p, 0xFF34D399);
        styleTopButton(btnGames, p, 0xFFA7F3D0);
        styleTopButton(btnHdmi, p, p.accent);
        styleTopButton(btnSettings, p, 0xFFF8FAFC);

        if (rvApps.getAdapter() != null) {
            rvApps.getAdapter().notifyDataSetChanged();
        }
    }

    private void styleTopButton(Button b, UiTheme.Palette p, int textColor) {
        if (b == null) return;
        int shape = Prefs.getCardShape(this);
        float r = shape == 1 ? 10f : (shape == 3 ? 40f : 18f);
        StateListDrawable sld = new StateListDrawable();
        GradientDrawable focused = new GradientDrawable();
        focused.setColor((p.bgFill & 0x00FFFFFF) | 0xE6000000);
        focused.setStroke(3, p.accent);
        focused.setCornerRadius(r);
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(UiTheme.cardFillForShape(p, shape));
        normal.setStroke(shape == 2 ? 2 : 1, p.stroke);
        normal.setCornerRadius(r);
        sld.addState(new int[]{android.R.attr.state_focused}, focused);
        sld.addState(new int[]{}, normal);
        b.setBackground(sld);
        b.setTextColor(textColor);
    }

    private void resetWallpaperTransform() {
        if (ivWallpaper == null) return;
        ivWallpaper.animate().cancel();
        ivWallpaper.setAlpha(1f);
        ivWallpaper.setTranslationX(0f);
        ivWallpaper.setScaleX(1f);
        ivWallpaper.setScaleY(1f);
    }

    private void showInitialWallpaper() {
        resetWallpaperTransform();
        int srcMode = Prefs.getWallSource(this);
        List<File> custom = PhoneRemoteServer.sortedWallpapers(this);
        if (!custom.isEmpty() && (srcMode == 2 || (srcMode == 0 && Prefs.getPhotoUploadVer(this) > 0))) {
            loadCustomIntoWallpaper(custom.get(0), false);
        } else {
            lastShownCustomPath = null;
            lastShownResId = wallpapers[Math.abs(wallIdx) % wallpapers.length];
            ivWallpaper.setImageResource(lastShownResId);
        }
    }

    private void restoreCurrentWallpaper() {
        resetWallpaperTransform();
        if (lastShownCustomPath != null) {
            File f = new File(lastShownCustomPath);
            if (f.exists()) {
                loadCustomIntoWallpaper(f, false);
                return;
            }
        }
        showInitialWallpaper();
    }

    private void showLatestUploadedPhoto() {
        List<File> custom = PhoneRemoteServer.sortedWallpapers(this);
        if (custom.isEmpty()) {
            lastShownCustomPath = null;
            lastShownResId = wallpapers[0];
            resetWallpaperTransform();
            ivWallpaper.setImageResource(lastShownResId);
            return;
        }
        loadCustomIntoWallpaper(custom.get(0), true);
    }

    private void loadCustomIntoWallpaper(File file, boolean animate) {
        executor.execute(() -> {
            Bitmap bmp = PhoneRemoteServer.decodeScaledBitmap(file.getAbsolutePath(), 1280);
            handler.post(() -> {
                if (bmp == null) {
                    lastShownCustomPath = null;
                    lastShownResId = wallpapers[0];
                    resetWallpaperTransform();
                    ivWallpaper.setImageResource(lastShownResId);
                    return;
                }
                lastShownCustomPath = file.getAbsolutePath();
                if (!animate) {
                    resetWallpaperTransform();
                    ivWallpaper.setImageBitmap(bmp);
                    return;
                }
                animateWallpaperSwap(() -> ivWallpaper.setImageBitmap(bmp), 0);
            });
        });
    }

    private void cycleWallpaper() {
        int mode = Prefs.getTransition(this);
        if (mode == 3) return;
        int srcMode = Prefs.getWallSource(this);
        List<File> custom = PhoneRemoteServer.sortedWallpapers(this);
        int customLen = custom.size();

        final boolean pickCustom;
        final int chosenIdx;
        if (srcMode == 2 && customLen > 0) {
            wallIdx = (wallIdx + 1) % customLen;
            pickCustom = true;
            chosenIdx = wallIdx;
        } else if (srcMode == 1 || customLen == 0) {
            wallIdx = (wallIdx + 1) % wallpapers.length;
            pickCustom = false;
            chosenIdx = wallIdx;
        } else {
            int total = wallpapers.length + customLen;
            wallIdx = (wallIdx + 1) % total;
            pickCustom = wallIdx >= wallpapers.length;
            chosenIdx = pickCustom ? (wallIdx - wallpapers.length) : wallIdx;
        }

        if (!pickCustom) {
            final int resId = wallpapers[chosenIdx];
            animateWallpaperSwap(() -> {
                lastShownCustomPath = null;
                lastShownResId = resId;
                ivWallpaper.setImageResource(resId);
            }, mode);
        } else {
            File target = custom.get(chosenIdx);
            executor.execute(() -> {
                Bitmap bmp = PhoneRemoteServer.decodeScaledBitmap(target.getAbsolutePath(), 1280);
                handler.post(() -> animateWallpaperSwap(() -> {
                    if (bmp != null) {
                        lastShownCustomPath = target.getAbsolutePath();
                        ivWallpaper.setImageBitmap(bmp);
                    } else {
                        lastShownCustomPath = null;
                        lastShownResId = wallpapers[0];
                        ivWallpaper.setImageResource(lastShownResId);
                    }
                }, mode));
            });
        }
    }

    private void animateWallpaperSwap(Runnable swap, int mode) {
        ivWallpaper.animate().cancel();
        if (mode == 1) {
            ivWallpaper.setScaleX(1f);
            ivWallpaper.setScaleY(1f);
            ivWallpaper.animate().translationX(-90f).alpha(0.3f).setDuration(320).withEndAction(() -> {
                swap.run();
                ivWallpaper.setTranslationX(90f);
                ivWallpaper.animate().translationX(0f).alpha(1f).setDuration(420).start();
            }).start();
        } else if (mode == 2) {
            ivWallpaper.setTranslationX(0f);
            ivWallpaper.animate().alpha(0.35f).setDuration(300).withEndAction(() -> {
                swap.run();
                ivWallpaper.setScaleX(1.0f);
                ivWallpaper.setScaleY(1.0f);
                ivWallpaper.animate().alpha(1f).scaleX(1.06f).scaleY(1.06f).setDuration(3200).start();
            }).start();
        } else {
            ivWallpaper.setTranslationX(0f);
            ivWallpaper.setScaleX(1f);
            ivWallpaper.setScaleY(1f);
            ivWallpaper.animate().alpha(0.68f).setDuration(300).withEndAction(() -> {
                swap.run();
                ivWallpaper.animate().alpha(1f).setDuration(420).start();
            }).start();
        }
    }

    private void updateClockAndPrayers() {
        Date now = new Date();
        boolean use24h = Prefs.is24h(this);
        boolean sec = Prefs.isShowSeconds(this);
        String pattern = use24h ? (sec ? "HH:mm:ss" : "HH:mm") : (sec ? "hh:mm:ss a" : "hh:mm a");
        SimpleDateFormat tf = new SimpleDateFormat(pattern, new Locale("ar"));
        SimpleDateFormat df = new SimpleDateFormat("EEEE، d MMMM yyyy", new Locale("ar"));
        tvClock.setText(tf.format(now));
        String hijri = HijriDate.todayArabic();
        tvDate.setText(SaudiCities.current(this).nameAr + " • " + df.format(now) + (hijri.isEmpty() ? "" : "  |  " + hijri));

        PrayerCalculator.PrayerInfo info = PrayerCalculator.calculateToday(this);
        tvNextPrayer.setText(info.nextLine);
        tvPrayer.setText(info.summaryLine);

        if (info.activeAlert != null) {
            PrayerCalculator.triggerAlertTag(this, info.activeAlert);
        }
        if (!PrayerCalculator.todayKey().equals(lastFetchedDate)) {
            fetchLiveTopData();
        }
    }

    private void loadApps() {
        PackageManager pm = getPackageManager();
        List<AppItem> items = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();

        Intent leanback = new Intent(Intent.ACTION_MAIN);
        leanback.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> tvList = pm.queryIntentActivities(leanback, 0);

        Intent main = new Intent(Intent.ACTION_MAIN);
        main.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> normalList = pm.queryIntentActivities(main, 0);

        List<ResolveInfo> all = new ArrayList<>();
        all.addAll(tvList);
        all.addAll(normalList);

        for (ResolveInfo ri : all) {
            String pkg = ri.activityInfo.packageName;
            if (pkg.equals(getPackageName()) || seen.contains(pkg) || !isAllowedApp(pkg)) {
                continue;
            }
            seen.add(pkg);
            String label = ri.loadLabel(pm).toString();
            Drawable icon = ri.loadIcon(pm);
            if (pkg.toLowerCase(Locale.US).contains("smarttube") || pkg.toLowerCase(Locale.US).contains("teamsmart")) {
                label = "YouTube";
                Drawable yt = ContextCompat.getDrawable(this, R.drawable.ic_youtube);
                if (yt != null) icon = yt;
            }
            items.add(new AppItem(label, pkg, icon));
        }

        Collections.sort(items, (a, b) -> {
            int pa = priority(a.packageName);
            int pb = priority(b.packageName);
            if (pa != pb) return Integer.compare(pa, pb);
            return a.label.compareToIgnoreCase(b.label);
        });

        if (rvApps.getAdapter() != null && items.size() == loadedAppCount) {
            return;
        }
        loadedAppCount = items.size();
        android.util.Log.i("UrTV7", "loadApps loaded=" + loadedAppCount);

        rvApps.setAdapter(new AppAdapter(items, item -> {
            Intent launch = pm.getLeanbackLaunchIntentForPackage(item.packageName);
            if (launch == null) {
                launch = pm.getLaunchIntentForPackage(item.packageName);
            }
            if (launch != null) {
                startActivity(launch);
            }
        }));
        if (getCurrentFocus() == null || getCurrentFocus() == rvApps) {
            rvApps.requestFocus();
        }
    }

    private boolean isAllowedApp(String pkg) {
        String p = pkg.toLowerCase(Locale.US);
        // Hide internal system clutter & stock launchers, but allow all real TV/user apps!
        if (p.contains("picture")
                || p.contains("quicksettings")
                || p.contains("setupwizard")
                || p.contains("launcher")
                || p.contains("inputmethod")
                || p.contains("keyboard")
                || p.contains("factory")
                || p.contains("hisilicon.tvui")
                || p.contains("cultraview.file")
                || p.contains("cultraview.tv")
                || p.contains("documentsui")
                || p.contains("downloads.ui")
                || p.contains("packageinstaller")
                || p.contains("stk")
                || p.equals("com.android.tv.settings")
                || p.equals("com.android.settings")) {
            return false;
        }
        // Always allow user-installed & popular streaming/TV apps
        try {
            android.content.pm.ApplicationInfo ai = getPackageManager().getApplicationInfo(pkg, 0);
            boolean isSystem = (ai.flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0;
            if (!isSystem) return true;
        } catch (Throwable ignored) { }
        // For system apps, only show useful ones (YouTube, Netflix, Play Store, Chrome, TV Settings, Prime, etc.)
        return p.contains("youtube")
                || p.contains("smarttube")
                || p.contains("teamsmart")
                || p.contains("netflix")
                || p.contains("shahid")
                || p.contains("amazon")
                || p.contains("primevideo")
                || p.contains("disney")
                || p.contains("spotify")
                || p.contains("airpin")
                || p.contains("airplay")
                || p.equals("com.android.vending")
                || p.equals("com.cultraview.hictvsetting")
                || p.equals("com.android.chrome");
    }

    private int priority(String pkg) {
        String p = pkg.toLowerCase(Locale.US);
        if (p.contains("smarttube") || p.contains("teamsmart") || p.contains("youtube")) return 0;
        if (p.contains("shahid")) return 1;
        if (p.contains("netflix")) return 2;
        if (p.contains("prime") || p.contains("disney") || p.contains("osn") || p.contains("tod")) return 3;
        if (p.contains("airpin") || p.contains("airplay")) return 4;
        if (p.contains("downloader")) return 5;
        if (p.equals("com.android.vending")) return 6;
        if (p.equals("com.cultraview.hictvsetting")) return 7;
        return 8;
    }

    private void fetchLiveTopData() {
        lastFetchedDate = PrayerCalculator.todayKey();
        lastFetchMs = System.currentTimeMillis();
        executor.execute(() -> {
            String relayWeather = PrayerSyncHelper.syncFromRelayOrDirect(this);
            String weather = (relayWeather != null) ? relayWeather : fetchWeather();
            String goldAndFx = fetchMarkets();
            String combined = weather + "   |   " + goldAndFx;
            handler.post(() -> {
                tvMarkets.setText(combined);
                if (tvPhoneUrl != null) {
                    tvPhoneUrl.setVisibility(View.VISIBLE);
                    String cityName = SaudiCities.current(this).nameAr;
                    if (Prefs.showPhoneHint(this)) {
                        tvPhoneUrl.setText("بتوقيت " + cityName + "  •  📱 " + Prefs.effectiveBaseUrl(this));
                    } else {
                        tvPhoneUrl.setText("بتوقيت " + cityName);
                    }
                }
                updateClockAndPrayers();
            });
        });
    }

    private String fetchWeather() {
        SaudiCities.City city = SaudiCities.current(this);
        try {
            String url = String.format(Locale.US,
                    "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current_weather=true",
                    city.lat, city.lon);
            JSONObject obj = new JSONObject(httpGet(url));
            double temp = obj.getJSONObject("current_weather").getDouble("temperature");
            return String.format(Locale.US, "%s • %.0f°C", city.nameAr, temp);
        } catch (Exception e) {
            return city.nameAr + " • متصل";
        }
    }

    private String fetchMarkets() {
        String usdSar = "3.75";
        double sarRate = 3.75;
        String goldSar = "--";
        String btcUsd = "--";
        try {
            JSONObject fx = new JSONObject(httpGet("https://open.er-api.com/v6/latest/USD"));
            sarRate = fx.getJSONObject("rates").getDouble("SAR");
            usdSar = String.format(Locale.US, "%.2f", sarRate);
        } catch (Exception ignored) { }
        try {
            JSONObject gp = new JSONObject(httpGet("https://data-asg.goldprice.org/dbXRates/SAR"));
            JSONArray items = gp.getJSONArray("items");
            if (items.length() > 0) {
                double xauOunceSar = items.getJSONObject(0).getDouble("xauPrice");
                double gram24 = xauOunceSar / 31.1035;
                goldSar = String.format(Locale.US, "%.0f", gram24);
            }
        } catch (Exception ignored) { }
        if ("--".equals(goldSar)) {
            try {
                JSONObject paxg = new JSONObject(httpGet("https://api.coinbase.com/v2/prices/PAXG-USD/spot"));
                double ounceUsd = Double.parseDouble(paxg.getJSONObject("data").getString("amount"));
                double gram24 = (ounceUsd * sarRate) / 31.1035;
                goldSar = String.format(Locale.US, "%.0f", gram24);
            } catch (Exception ignored) { }
        }
        try {
            JSONObject btc = new JSONObject(httpGet("https://api.coinbase.com/v2/prices/BTC-USD/spot"));
            double price = Double.parseDouble(btc.getJSONObject("data").getString("amount"));
            btcUsd = String.format(Locale.US, "$%,.0f", price);
        } catch (Exception ignored) { }
        return "الدولار " + usdSar + " ر.س  •  الذهب 24: " + goldSar + " ر.س/غ  •  BTC " + btcUsd;
    }

    private String httpGet(String urlStr) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");
        conn.setConnectTimeout(6000);
        conn.setReadTimeout(6000);
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        } finally {
            conn.disconnect();
        }
    }
}
