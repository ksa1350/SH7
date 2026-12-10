package sa.urtv.tv7;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.List;
import java.util.Map;

public class GamesActivity extends AppCompatActivity {

    private static class GameDef {
        final String id;
        final String title;
        final String shortSub;
        final String rules;
        final int artRes;
        final int defaultTime;
        final int accent;

        GameDef(String id, String title, String shortSub, String rules, int artRes, int defaultTime, int accent) {
            this.id = id;
            this.title = title;
            this.shortSub = shortSub;
            this.rules = rules;
            this.artRes = artRes;
            this.defaultTime = defaultTime;
            this.accent = accent;
        }
    }

    private static final GameDef[] GAMES = {
            new GameDef("quiz", "الأسرع", "تحدي المعلومات والصور",
                    "مسابقة ثقافية حماسية بصور متغيرة في كل سؤال — الأسرع بالإجابة الصحيحة يجمع أعلى النقاط!",
                    R.drawable.quiz_riyadh, 20, 0xFF0E7490),
            new GameDef("flags", "أعلام وعواصم", "أعلام ودول متنوعة",
                    "تظهر أعلام الدول على الشاشة وكل لاعب يختار العاصمة الصحيحة من جواله قبل انتهاء الوقت.",
                    R.drawable.quiz_lobby, 20, 0xFF1D4ED8),
            new GameDef("proverb", "الكلمة المفقودة", "أكمل المثل العربي",
                    "أمثال عربية أصيلة تنقصها كلمة واحدة — اختبر سرعة بديهتك واختر الكلمة الصحيحة.",
                    R.drawable.quiz_proverb, 20, 0xFFB45309),
            new GameDef("tf", "صح أم خطأ", "سرعة البديهة والثقافة",
                    "معلومات سريعة ومخادعة — قرر خلال ثوانٍ معدودة من جوالك هل العبارة صحيحة أم خاطئة.",
                    R.drawable.quiz_tf, 15, 0xFF047857),
            new GameDef("math", "تحدي الرياضيات", "مسائل ذكية لا نهائية",
                    "مسائل حسابية متجددة تلقائياً في كل جولة — احسب بسرعة واختر الناتج الصحيح قبل الجميع.",
                    R.drawable.quiz_math, 20, 0xFF4338CA),
            new GameDef("spy", "واحد مو معنا", "تحقيق وتصويت مباشر",
                    "جميع اللاعبين تظهر لهم نفس الكلمة في جوالاتهم عدا شخص واحد (المخفي)! تناقشوا ثم صوّتوا على الجوال.",
                    R.drawable.quiz_spy, 30, 0xFF991B1B),
            new GameDef("five", "خمس خانات", "إنسان حيوان نبات جماد بلاد",
                    "حرف عشوائي على الشاشة و5 خانات تكتبها كل أسرة أو فريق من جواله بأسرع وقت!",
                    R.drawable.quiz_islamic, 45, 0xFF7C3AED),
            new GameDef("buzzer", "أسرع زر", "جرس المسابقات المباشر",
                    "اسمعوا السؤال واضغطوا الزر الأحمر على الجوالات! الشاشة تسجل الأسرع مع تحكيم فوري للنقاط.",
                    R.drawable.quiz_buzzer, 35, 0xFFBE123C),
            new GameDef("charades", "بدون كلام", "تمثيل وتخمين الفريق",
                    "يختار النظام ممثلاً وتظهر الجملة على جواله فقط ليمثلها، والبقية يكتبون التخمين من جوالاتهم.",
                    R.drawable.quiz_charades, 45, 0xFF0F766E),
            new GameDef("guess", "خمّن الكلمة", "ألغاز وتلميحات متدرجة",
                    "تظهر تلميحات متتالية كل بضع ثوانٍ على الشاشة — من يكتب الكلمة الصحيحة في جواله أولاً يفوز!",
                    R.drawable.quiz_nature, 45, 0xFF6D28D9)
    };

    private static final int SCR_SHOWCASE = 0;
    private static final int SCR_SETUP = 1;
    private static final int SCR_QR = 2;
    private static final int SCR_ARENA = 3;

    private int screen = SCR_SHOWCASE;
    private GameDef selected = GAMES[0];

    private ImageView ivBackdrop;
    private LinearLayout viewShowcase;
    private GridLayout showcaseGrid;

    private LinearLayout viewSetup;
    private ImageView ivSetupArt;
    private TextView tvSetupTitle;
    private TextView tvSetupRules;
    private Button btnOptPlayers;
    private Button btnOptSound;
    private Button btnOptCategory;
    private Button btnOptRounds;
    private Button btnOptTime;
    private Button btnOptReveal;
    private GridLayout setupOptsGrid;
    private Button btnSetupDone;
    private int categoryIdx = 0;

    private LinearLayout viewQrLobby;
    private TextView tvQrHeader;
    private ImageView ivBigQr;
    private TextView tvQrUrl;
    private TextView tvQrPlayersCount;
    private LinearLayout qrPlayersBox;
    private Button btnQrStart;

    private LinearLayout viewArena;
    private TextView tvArenaHeader;
    private LinearLayout arenaScoreStrip;
    private ImageView ivMiniQr;
    private GameVisualView arenaVisual;
    private TextView arenaTitle;
    private TextView tvTimer;
    private ProgressBar timerBar;
    private TextView arenaQuestion;
    private LinearLayout arenaContent;
    private Button btnJudgeOk;
    private Button btnJudgeBad;
    private Button btnPrimary;
    private Button btnPause;
    private Button btnSecondary;
    private Button btnQrBack;
    private Button btnArenaExit;

    private String lastPlayUrl = "";
    private String lastMode = "";
    private String lastWinner = "";
    private boolean lastRevealed = false;
    private int lastPlayerCount = 0;
    private String lastArenaSig = "";
    private boolean lastJudgeWaiting = false;
    private int lastSoloRound = -1;
    private String lastQrSig = "";
    private String lastScoreStripSig = "";
    private int lastPauseState = -1;
    private int lastTimerProgress = -1;
    private int lastVisualRound = -1;
    private String lastVisualKey = "";

    private final int[] playerLimits = {2, 3, 4, 5, 6, 8, 10, 12, 0};
    private final int[] roundLimits = {3, 5, 8, 10, 15, 20, 25, 30};
    private final int[] timeLimits = {15, 20, 30, 45};
    private final int[] revealStayLimits = {5, 3, 8, 0};

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable poll = new Runnable() {
        @Override
        public void run() {
            if (screen == SCR_QR || screen == SCR_ARENA) {
                syncState();
            }
            handler.postDelayed(this, 650);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setVolumeControlStream(android.media.AudioManager.STREAM_MUSIC);
        GameRoom.loadDefaults(this);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF050A14);

        ivBackdrop = new ImageView(this);
        ivBackdrop.setScaleType(ImageView.ScaleType.CENTER_CROP);
        ivBackdrop.setImageBitmap(decodeThumb(R.drawable.quiz_lobby, 2));
        root.addView(ivBackdrop, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        View scrim = new View(this);
        scrim.setBackgroundColor(0xC8050B16);
        root.addView(scrim, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        buildShowcaseView();
        buildSetupView();
        buildQrLobbyView();
        buildArenaView();

        root.addView(viewShowcase);
        root.addView(viewSetup);
        root.addView(viewQrLobby);
        root.addView(viewArena);

        setContentView(root);
        refreshPublicUrlAsync();
        switchScreen(SCR_SHOWCASE);
    }

    private void buildShowcaseView() {
        viewShowcase = new LinearLayout(this);
        viewShowcase.setOrientation(LinearLayout.VERTICAL);
        viewShowcase.setClipChildren(false);
        viewShowcase.setPadding(36, 22, 36, 24);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(8, 0, 8, 16);

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView h = new TextView(this);
        h.setText("🎮  عالم الألعاب الجماعية");
        h.setTextColor(0xFFFFFFFF);
        h.setTextSize(28);
        titles.addView(h);

        TextView sub = new TextView(this);
        sub.setText("اختر اللعبة للدخول إلى غرفتها الخاصة وتخصيص اللاعبين والصوت وعرض الباركود");
        sub.setTextColor(0xFFCBD5E1);
        sub.setTextSize(14);
        titles.addView(sub);
        top.addView(titles, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button btnHome = makeGlassBtn("↩️  العودة للرئيسية", 0x661E293B, this::finish);
        top.addView(btnHome);
        viewShowcase.addView(top);

        showcaseGrid = new GridLayout(this);
        showcaseGrid.setColumnCount(5);
        showcaseGrid.setRowCount(2);
        showcaseGrid.setClipChildren(false);

        for (GameDef g : GAMES) {
            showcaseGrid.addView(createPosterCard(g));
        }
        viewShowcase.addView(showcaseGrid, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private View createPosterCard(GameDef g) {
        FrameLayout card = new FrameLayout(this);
        card.setFocusable(true);
        card.setClickable(true);
        card.setClipToPadding(false);

        StateListDrawable sld = new StateListDrawable();
        GradientDrawable focused = new GradientDrawable();
        focused.setColor(0xFF0F172A);
        focused.setStroke(5, 0xFFFBBF24);
        focused.setCornerRadius(24f);
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(0xEE0B1324);
        normal.setStroke(2, 0x33FFFFFF);
        normal.setCornerRadius(24f);
        sld.addState(new int[]{android.R.attr.state_focused}, focused);
        sld.addState(new int[]{}, normal);
        card.setBackground(sld);
        card.setPadding(4, 4, 4, 4);

        CardView clipCard = new CardView(this);
        clipCard.setRadius(20f);
        clipCard.setCardElevation(0f);
        clipCard.setCardBackgroundColor(0xFF0A1120);

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);

        ImageView art = new ImageView(this);
        art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        art.setImageBitmap(decodeThumb(g.artRes, 4));
        inner.addView(art, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout cap = new LinearLayout(this);
        cap.setOrientation(LinearLayout.VERTICAL);
        cap.setGravity(Gravity.CENTER);
        cap.setBackgroundColor(0xEE0A1120);
        cap.setPadding(10, 10, 10, 12);

        TextView tvT = new TextView(this);
        tvT.setText(g.title);
        tvT.setTextColor(0xFFFFFFFF);
        tvT.setTextSize(17);
        tvT.setGravity(Gravity.CENTER);
        tvT.setSingleLine(true);
        tvT.setEllipsize(TextUtils.TruncateAt.END);
        cap.addView(tvT);

        TextView tvS = new TextView(this);
        tvS.setText(g.shortSub);
        tvS.setTextColor(0xFFFBBF24);
        tvS.setTextSize(12);
        tvS.setGravity(Gravity.CENTER);
        tvS.setSingleLine(true);
        cap.addView(tvS);

        inner.addView(cap);
        clipCard.addView(inner, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        card.addView(clipCard, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        card.setOnFocusChangeListener((v, hasFocus) -> {
            v.animate().scaleX(hasFocus ? 1.05f : 1f).scaleY(hasFocus ? 1.05f : 1f).setDuration(110).start();
        });
        card.setOnClickListener(v -> openSetupFor(g));

        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0;
        lp.height = 0;
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        lp.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        lp.setMargins(8, 8, 8, 8);
        card.setLayoutParams(lp);
        return card;
    }

    private void buildSetupView() {
        viewSetup = new LinearLayout(this);
        viewSetup.setOrientation(LinearLayout.VERTICAL);
        viewSetup.setGravity(Gravity.CENTER);
        viewSetup.setPadding(80, 32, 80, 32);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable pbg = new GradientDrawable();
        pbg.setColor(0xEE0B1424);
        pbg.setStroke(2, 0x55FBBF24);
        pbg.setCornerRadius(28f);
        panel.setBackground(pbg);
        panel.setPadding(34, 28, 34, 28);

        // Hero Row
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.HORIZONTAL);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        hero.setPadding(0, 0, 0, 22);

        ivSetupArt = new ImageView(this);
        ivSetupArt.setScaleType(ImageView.ScaleType.CENTER_CROP);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(280, 158);
        ilp.setMarginEnd(24);
        hero.addView(ivSetupArt, ilp);

        LinearLayout hTxt = new LinearLayout(this);
        hTxt.setOrientation(LinearLayout.VERTICAL);
        tvSetupTitle = new TextView(this);
        tvSetupTitle.setTextColor(0xFFFBBF24);
        tvSetupTitle.setTextSize(30);
        hTxt.addView(tvSetupTitle);

        tvSetupRules = new TextView(this);
        tvSetupRules.setTextColor(0xFFE2E8F0);
        tvSetupRules.setTextSize(16);
        tvSetupRules.setPadding(0, 8, 0, 0);
        hTxt.addView(tvSetupRules);

        hero.addView(hTxt, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        panel.addView(hero);

        // Setup Grid
        GridLayout opts = new GridLayout(this);
        opts.setColumnCount(2);
        setupOptsGrid = opts;

        btnOptPlayers = makeSetupTile(() -> {
            for (int i = 0; i < playerLimits.length; i++) {
                if (playerLimits[i] == GameRoom.maxPlayers) {
                    GameRoom.maxPlayers = playerLimits[(i + 1) % playerLimits.length];
                    break;
                }
            }
            refreshSetupLabels();
        });
        btnOptSound = makeSetupTile(() -> {
            GameRoom.sfxEnabled = !GameRoom.sfxEnabled;
            playSfxIfOn(PcmAudioEngine.SFX_NEXT);
            refreshSetupLabels();
        });
        btnOptCategory = makeSetupTile(() -> {
            categoryIdx = (categoryIdx + 1) % QuestionBank.CAT_IDS.length;
            GameRoom.quizCategory = QuestionBank.CAT_IDS[categoryIdx];
            int catArt = categoryArtRes(GameRoom.quizCategory);
            ivBackdrop.setImageBitmap(decodeThumb(catArt, 2));
            ivSetupArt.setImageBitmap(decodeThumb(catArt, 2));
            refreshSetupLabels();
        });
        btnOptRounds = makeSetupTile(() -> {
            for (int i = 0; i < roundLimits.length; i++) {
                if (roundLimits[i] == GameRoom.maxRounds) {
                    GameRoom.maxRounds = roundLimits[(i + 1) % roundLimits.length];
                    break;
                }
            }
            refreshSetupLabels();
        });
        btnOptTime = makeSetupTile(() -> {
            for (int i = 0; i < timeLimits.length; i++) {
                if (timeLimits[i] == GameRoom.roundTimeSetting) {
                    GameRoom.roundTimeSetting = timeLimits[(i + 1) % timeLimits.length];
                    break;
                }
            }
            refreshSetupLabels();
        });
        btnOptReveal = makeSetupTile(() -> {
            int nxt = revealStayLimits[0];
            for (int i = 0; i < revealStayLimits.length; i++) {
                if (revealStayLimits[i] == GameRoom.revealStaySetting) {
                    nxt = revealStayLimits[(i + 1) % revealStayLimits.length];
                    break;
                }
            }
            GameRoom.revealStaySetting = nxt;
            GameRoom.autoReveal = true;
            Prefs.setQuizRevealStaySec(this, nxt);
            refreshSetupLabels();
        });

        opts.addView(btnOptPlayers);
        opts.addView(btnOptSound);
        opts.addView(btnOptCategory);
        opts.addView(btnOptRounds);
        opts.addView(btnOptTime);
        opts.addView(btnOptReveal);

        panel.addView(opts, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // Bottom CTA
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER);
        actions.setPadding(0, 24, 0, 0);

        btnSetupDone = makeCtaBtn("✅  تـــم — عرض الباركود ودخول اللاعبين", 0xFF047857, () -> {
            playSfxIfOn(PcmAudioEngine.SFX_BUZZ);
            GameRoom.prepareRoom(this, selected.id, selected.title);
            refreshPublicUrlAsync();
            updateQrImage();
            switchScreen(SCR_QR);
        });
        Button btnBack = makeCtaBtn("↩️  تغيير اللعبة", 0xFF334155, () -> switchScreen(SCR_SHOWCASE));

        actions.addView(btnSetupDone, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2f));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        blp.setMarginStart(14);
        actions.addView(btnBack, blp);

        panel.addView(actions);
        viewSetup.addView(panel, new LinearLayout.LayoutParams(1260, LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private void buildQrLobbyView() {
        viewQrLobby = new LinearLayout(this);
        viewQrLobby.setOrientation(LinearLayout.VERTICAL);
        viewQrLobby.setGravity(Gravity.CENTER);
        viewQrLobby.setPadding(48, 22, 48, 22);

        tvQrHeader = new TextView(this);
        tvQrHeader.setTextColor(0xFF34D399);
        tvQrHeader.setTextSize(24);
        tvQrHeader.setGravity(Gravity.CENTER);
        tvQrHeader.setPadding(0, 0, 0, 14);
        viewQrLobby.addView(tvQrHeader);

        // Centered QR Card
        LinearLayout qrFrame = new LinearLayout(this);
        qrFrame.setOrientation(LinearLayout.VERTICAL);
        qrFrame.setGravity(Gravity.CENTER);
        GradientDrawable qbg = new GradientDrawable();
        qbg.setColor(0xEE0B1424);
        qbg.setStroke(3, 0xFFFBBF24);
        qbg.setCornerRadius(28f);
        qrFrame.setBackground(qbg);
        qrFrame.setPadding(32, 22, 32, 22);

        FrameLayout whiteWrap = new FrameLayout(this);
        GradientDrawable wbg = new GradientDrawable();
        wbg.setColor(Color.WHITE);
        wbg.setCornerRadius(18f);
        whiteWrap.setBackground(wbg);
        whiteWrap.setPadding(12, 12, 12, 12);

        ivBigQr = new ImageView(this);
        FrameLayout.LayoutParams bqlp = new FrameLayout.LayoutParams(290, 290);
        bqlp.gravity = Gravity.CENTER;
        whiteWrap.addView(ivBigQr, bqlp);
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(314, 314);
        wlp.gravity = Gravity.CENTER_HORIZONTAL;
        qrFrame.addView(whiteWrap, wlp);

        tvQrUrl = new TextView(this);
        tvQrUrl.setTextColor(0xFFFEF08A);
        tvQrUrl.setTextSize(19);
        tvQrUrl.setGravity(Gravity.CENTER);
        tvQrUrl.setPadding(0, 14, 0, 4);
        qrFrame.addView(tvQrUrl);

        TextView qrHint = new TextView(this);
        qrHint.setText("📱 امسح الباركود بكاميرا الجوال للدخول • أو ابدأ مباشرة للعب بالريموت");
        qrHint.setTextColor(0xFFCBD5E1);
        qrHint.setTextSize(14);
        qrHint.setGravity(Gravity.CENTER);
        qrFrame.addView(qrHint);

        viewQrLobby.addView(qrFrame);

        tvQrPlayersCount = new TextView(this);
        tvQrPlayersCount.setTextColor(0xFFFFFFFF);
        tvQrPlayersCount.setTextSize(18);
        tvQrPlayersCount.setGravity(Gravity.CENTER);
        tvQrPlayersCount.setPadding(0, 14, 0, 8);
        viewQrLobby.addView(tvQrPlayersCount);

        qrPlayersBox = new LinearLayout(this);
        qrPlayersBox.setOrientation(LinearLayout.HORIZONTAL);
        qrPlayersBox.setGravity(Gravity.CENTER);
        viewQrLobby.addView(qrPlayersBox, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 58));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        row.setPadding(0, 12, 0, 0);

        btnQrStart = makeCtaBtn("🚀  ابدأ اللعب الآن!", 0xFF0E7490, () -> {
            playSfxIfOn(PcmAudioEngine.SFX_BUZZ);
            GameRoom.beginSelectedGame();
            lastMode = "";
            lastArenaSig = "";
            lastSoloRound = -1;
            switchScreen(SCR_ARENA);
        });
        Button btnQrClear = makeCtaBtn("🗑️  مسح اللاعبين", 0xFF334155, () -> {
            playSfxIfOn(PcmAudioEngine.SFX_NEXT);
            GameRoom.clearPlayers();
            syncState();
        });
        Button btnQrEdit = makeCtaBtn("⚙️  الإعدادات", 0xFF1E293B, () -> switchScreen(SCR_SETUP));

        row.addView(btnQrStart, new LinearLayout.LayoutParams(420, LinearLayout.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(240, LinearLayout.LayoutParams.WRAP_CONTENT);
        ml.setMarginStart(14);
        row.addView(btnQrClear, ml);
        row.addView(btnQrEdit, ml);
        viewQrLobby.addView(row);
    }

    private void buildArenaView() {
        viewArena = new LinearLayout(this);
        viewArena.setOrientation(LinearLayout.VERTICAL);
        viewArena.setPadding(30, 16, 30, 16);

        // Top Bar: Game Title | Score Pills | Mini QR
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable tbg = new GradientDrawable();
        tbg.setColor(0xDD0B1525);
        tbg.setCornerRadius(20f);
        topBar.setBackground(tbg);
        topBar.setPadding(18, 8, 18, 8);

        tvArenaHeader = new TextView(this);
        tvArenaHeader.setTextColor(0xFFFBBF24);
        tvArenaHeader.setTextSize(19);
        topBar.addView(tvArenaHeader);

        arenaScoreStrip = new LinearLayout(this);
        arenaScoreStrip.setOrientation(LinearLayout.HORIZONTAL);
        arenaScoreStrip.setGravity(Gravity.CENTER);
        topBar.addView(arenaScoreStrip, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        ivMiniQr = new ImageView(this);
        ivMiniQr.setBackgroundColor(Color.WHITE);
        ivMiniQr.setPadding(3, 3, 3, 3);
        topBar.addView(ivMiniQr, new LinearLayout.LayoutParams(62, 62));

        viewArena.addView(topBar);

        // Arena Main Card
        LinearLayout stage = new LinearLayout(this);
        stage.setOrientation(LinearLayout.VERTICAL);
        stage.setBackgroundResource(R.drawable.card_bg);
        stage.setPadding(22, 14, 22, 14);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = 10;

        arenaVisual = new GameVisualView(this);
        stage.addView(arenaVisual, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 185));

        LinearLayout meta = new LinearLayout(this);
        meta.setOrientation(LinearLayout.HORIZONTAL);
        meta.setGravity(Gravity.CENTER_VERTICAL);
        meta.setPadding(4, 8, 4, 4);

        arenaTitle = new TextView(this);
        arenaTitle.setTextColor(0xFF34D399);
        arenaTitle.setTextSize(17);
        meta.addView(arenaTitle, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        tvTimer = new TextView(this);
        tvTimer.setTextColor(0xFFFEF08A);
        tvTimer.setTextSize(18);
        meta.addView(tvTimer);
        stage.addView(meta);

        timerBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        timerBar.setMax(100);
        LinearLayout.LayoutParams tbp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 10);
        tbp.bottomMargin = 4;
        stage.addView(timerBar, tbp);

        arenaQuestion = new TextView(this);
        arenaQuestion.setTextColor(0xFFFFFFFF);
        arenaQuestion.setTextSize(23);
        arenaQuestion.setMaxLines(2);
        arenaQuestion.setEllipsize(TextUtils.TruncateAt.END);
        arenaQuestion.setGravity(Gravity.CENTER);
        arenaQuestion.setPadding(12, 2, 12, 8);
        stage.addView(arenaQuestion);

        arenaContent = new LinearLayout(this);
        arenaContent.setOrientation(LinearLayout.HORIZONTAL);
        arenaContent.setGravity(Gravity.CENTER);
        stage.addView(arenaContent, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        // Footer controls
        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 10, 0, 0);

        btnJudgeOk = makeCtaBtn("✅  صح (+150)", 0xFF047857, () -> {
            playSfxIfOn(PcmAudioEngine.SFX_WIN);
            GameRoom.judgeBuzzer(true);
            syncState();
        });
        btnJudgeBad = makeCtaBtn("❌  خطأ (-50)", 0xFF991B1B, () -> {
            playSfxIfOn(PcmAudioEngine.SFX_NEXT);
            GameRoom.judgeBuzzer(false);
            syncState();
        });
        btnPrimary = makeCtaBtn("⏭️  التالي", 0xFF0E7490, () -> {
            playSfxIfOn(PcmAudioEngine.SFX_NEXT);
            if ("finished".equals(GameRoom.mode)) {
                GameRoom.beginSelectedGame();
                lastMode = "";
                lastArenaSig = "";
                lastSoloRound = -1;
                btnPrimary.requestFocus();
            } else {
                GameRoom.revealOrNextQuiz();
            }
            syncState();
        });
        btnPause = makeCtaBtn("⏸️  إيقاف مؤقت", 0xFF475569, () -> {
            playSfxIfOn(PcmAudioEngine.SFX_NEXT);
            GameRoom.togglePause();
            syncState();
        });
        btnSecondary = makeCtaBtn("🏆  إعلان الفائز", 0xFFB45309, () -> {
            playSfxIfOn(PcmAudioEngine.SFX_WIN);
            GameRoom.finishNow();
            syncState();
        });
        btnQrBack = makeCtaBtn("📱  الباركود", 0xFF1E293B, () -> {
            updateQrImage();
            switchScreen(SCR_QR);
        });
        btnArenaExit = makeCtaBtn("🚪  خروج", 0xFF334155, () -> {
            GameRoom.backToLobby();
            switchScreen(SCR_SHOWCASE);
        });

        footer.addView(makeWrapWeight(btnJudgeOk));
        footer.addView(makeWrapWeight(btnJudgeBad));
        footer.addView(makeWrapWeight(btnPrimary));
        footer.addView(makeWrapWeight(btnPause));
        footer.addView(makeWrapWeight(btnSecondary));
        footer.addView(makeWrapWeight(btnQrBack));
        footer.addView(makeWrapWeight(btnArenaExit));
        stage.addView(footer);

        viewArena.addView(stage, slp);
    }

    private View makeWrapWeight(Button b) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMarginStart(6);
        lp.setMarginEnd(6);
        b.setLayoutParams(lp);
        return b;
    }

    private Button makeGlassBtn(String txt, int fill, Runnable action) {
        Button b = new Button(this);
        b.setText(txt);
        b.setTextColor(0xFFFFFFFF);
        b.setTextSize(15);
        b.setFocusable(true);
        b.setPadding(20, 10, 20, 10);
        b.setBackground(makeStateBg(fill, 18f));
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private Button makeSetupTile(Runnable action) {
        Button b = new Button(this);
        b.setTextColor(0xFFFFFFFF);
        b.setTextSize(17);
        b.setFocusable(true);
        b.setPadding(22, 18, 22, 18);
        b.setBackground(makeStateBg(0xFF162238, 20f));
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0;
        lp.height = GridLayout.LayoutParams.WRAP_CONTENT;
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        lp.setMargins(8, 8, 8, 8);
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> {
            playSfxIfOn(PcmAudioEngine.SFX_NEXT);
            action.run();
        });
        return b;
    }

    private Button makeCtaBtn(String txt, int fill, Runnable action) {
        Button b = new Button(this);
        b.setText(txt);
        b.setTextColor(0xFFFFFFFF);
        b.setTextSize(17);
        b.setFocusable(true);
        b.setPadding(20, 15, 20, 15);
        b.setBackground(makeStateBg(fill, 20f));
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private StateListDrawable makeStateBg(int fill, float radius) {
        StateListDrawable sld = new StateListDrawable();
        GradientDrawable focused = new GradientDrawable();
        focused.setColor(fill);
        focused.setStroke(4, 0xFFFBBF24);
        focused.setCornerRadius(radius);
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(fill);
        normal.setStroke(2, 0x44FFFFFF);
        normal.setCornerRadius(radius);
        sld.addState(new int[]{android.R.attr.state_focused}, focused);
        sld.addState(new int[]{}, normal);
        return sld;
    }

    private void openSetupFor(GameDef g) {
        selected = g;
        if ("quiz".equals(g.id)) {
            GameRoom.roundTimeSetting = Prefs.getGameDefaultTime(this);
        } else {
            GameRoom.roundTimeSetting = g.defaultTime;
        }
        GameRoom.revealStaySetting = Prefs.getQuizRevealStaySec(this);
        playSfxIfOn(PcmAudioEngine.SFX_NEXT);
        boolean showCat = "quiz".equals(g.id);
        int art = showCat ? categoryArtRes(GameRoom.quizCategory) : g.artRes;
        ivBackdrop.setImageBitmap(decodeThumb(art, 2));
        ivSetupArt.setImageBitmap(decodeThumb(art, 2));
        tvSetupTitle.setText(g.title);
        tvSetupRules.setText(g.rules);
        setupOptsGrid.removeAllViews();
        setupOptsGrid.addView(btnOptPlayers);
        setupOptsGrid.addView(btnOptSound);
        if (showCat) setupOptsGrid.addView(btnOptCategory);
        setupOptsGrid.addView(btnOptRounds);
        setupOptsGrid.addView(btnOptTime);
        GridLayout.LayoutParams rlp = new GridLayout.LayoutParams();
        rlp.width = 0;
        rlp.height = GridLayout.LayoutParams.WRAP_CONTENT;
        rlp.columnSpec = showCat ? GridLayout.spec(GridLayout.UNDEFINED, 1f) : GridLayout.spec(0, 2, 1f);
        rlp.setMargins(8, 8, 8, 8);
        btnOptReveal.setLayoutParams(rlp);
        setupOptsGrid.addView(btnOptReveal);
        refreshSetupLabels();
        switchScreen(SCR_SETUP);
    }

    private int categoryArtRes(String catId) {
        if (QuestionBank.CAT_SAUDI.equals(catId)) return R.drawable.quiz_riyadh;
        if (QuestionBank.CAT_ISLAMIC.equals(catId)) return R.drawable.quiz_islamic;
        if (QuestionBank.CAT_SPORTS.equals(catId)) return R.drawable.quiz_sports;
        if (QuestionBank.CAT_GEO.equals(catId)) return R.drawable.quiz_nature;
        if (QuestionBank.CAT_SCIENCE.equals(catId)) return R.drawable.quiz_math;
        if (QuestionBank.CAT_PROVERB.equals(catId)) return R.drawable.quiz_proverb;
        return R.drawable.quiz_lobby;
    }

    private void refreshSetupLabels() {
        String pTxt = GameRoom.maxPlayers == 0 ? "مفتوح (بدون حد)" : GameRoom.maxPlayers + " لاعبين";
        btnOptPlayers.setText("👥  عدد اللاعبين:  " + pTxt);
        btnOptSound.setText("🔊  الصوت:  " + (GameRoom.sfxEnabled ? "بصوت تفاعلي 🔊" : "بدون صوت 🔇"));
        btnOptCategory.setText("📚  نوع الأسئلة:  " + QuestionBank.categoryTitle(GameRoom.quizCategory));
        btnOptRounds.setText("🔁  عدد الجولات:  " + GameRoom.maxRounds + " جولات");
        btnOptTime.setText("⏱️  مدة الجولة:  " + GameRoom.roundTimeSetting + " ثانية");
        String stayTxt = GameRoom.revealStaySetting > 0
                ? ("تلقائي (" + GameRoom.revealStaySetting + " ثوانٍ)")
                : "يدوي بالريموت 🎮";
        btnOptReveal.setText("⏭️  الانتقال بعد الإجابة:  " + stayTxt);
    }

    private void switchScreen(int next) {
        screen = next;
        viewShowcase.setVisibility(next == SCR_SHOWCASE ? View.VISIBLE : View.GONE);
        viewSetup.setVisibility(next == SCR_SETUP ? View.VISIBLE : View.GONE);
        viewQrLobby.setVisibility(next == SCR_QR ? View.VISIBLE : View.GONE);
        viewArena.setVisibility(next == SCR_ARENA ? View.VISIBLE : View.GONE);

        View active = next == SCR_SHOWCASE ? viewShowcase : (next == SCR_SETUP ? viewSetup : (next == SCR_QR ? viewQrLobby : viewArena));
        active.setAlpha(0.2f);
        active.animate().alpha(1f).setDuration(220).start();

        if (next == SCR_SHOWCASE && showcaseGrid.getChildCount() > 0) {
            showcaseGrid.post(() -> showcaseGrid.getChildAt(0).requestFocus());
        } else if (next == SCR_SETUP) {
            btnSetupDone.post(btnSetupDone::requestFocus);
        } else if (next == SCR_QR) {
            lastQrSig = "";
            updateQrImage();
            btnQrStart.post(btnQrStart::requestFocus);
        } else if (next == SCR_ARENA) {
            lastArenaSig = "";
            lastScoreStripSig = "";
            lastPauseState = -1;
            lastTimerProgress = -1;
            lastSoloRound = -1;
            updateQrImage();
            btnPrimary.post(btnPrimary::requestFocus);
        }
        syncState();
    }

    private void refreshPublicUrlAsync() {
        new Thread(() -> {
            PrayerSyncHelper.syncFromRelayOrDirect(this);
            runOnUiThread(this::updateQrImage);
        }).start();
    }

    private void updateQrImage() {
        String playUrl = Prefs.effectiveBaseUrl(this) + "/play";
        if (!playUrl.equals(lastPlayUrl)) {
            lastPlayUrl = playUrl;
            Bitmap big = QrHelper.toBitmap(playUrl, 290);
            if (big != null) ivBigQr.setImageBitmap(big);
            Bitmap mini = QrHelper.toBitmap(playUrl, 64);
            if (mini != null) ivMiniQr.setImageBitmap(mini);
        }
        tvQrUrl.setText("🌐  " + playUrl);
        String pCap = GameRoom.maxPlayers == 0 ? "مفتوح" : String.valueOf(GameRoom.maxPlayers);
        tvQrHeader.setText("🎮  غرفة: " + selected.title + "   •   الحد: " + pCap
                + "   •   " + (GameRoom.sfxEnabled ? "بصوت 🔊" : "صامت 🔇"));
    }

    private void playSfxIfOn(int type) {
        if (GameRoom.sfxEnabled) {
            PcmAudioEngine.playSfx(this, type);
        }
    }

    private void setTextIfChanged(TextView tv, String s) {
        String safe = s == null ? "" : s;
        CharSequence cur = tv.getText();
        if (cur == null || !safe.equals(cur.toString())) {
            tv.setText(safe);
        }
    }

    private void syncState() {
        List<Map.Entry<String, Integer>> list = GameRoom.sortedLeaderboard();
        if (list.size() > lastPlayerCount) {
            playSfxIfOn(PcmAudioEngine.SFX_NEXT);
        }
        lastPlayerCount = list.size();

        if (screen == SCR_QR) {
            String cap = GameRoom.maxPlayers == 0 ? "مفتوح" : String.valueOf(GameRoom.maxPlayers);
            StringBuilder qSig = new StringBuilder(cap).append('|').append(list.size());
            for (Map.Entry<String, Integer> e : list) qSig.append('|').append(e.getKey());
            String curQrSig = qSig.toString();
            if (!curQrSig.equals(lastQrSig)) {
                lastQrSig = curQrSig;
                setTextIfChanged(tvQrPlayersCount, "👥 اللاعبون المسجلون الآن:  " + list.size() + " / " + cap);
                qrPlayersBox.removeAllViews();
                if (list.isEmpty()) {
                    TextView empty = new TextView(this);
                    empty.setText("بانتظار دخول أول لاعب من الباركود...");
                    empty.setTextColor(0xFF94A3B8);
                    empty.setTextSize(16);
                    qrPlayersBox.addView(empty);
                } else {
                    for (int i = 0; i < Math.min(8, list.size()); i++) {
                        TextView chip = new TextView(this);
                        chip.setText("👤  " + list.get(i).getKey());
                        chip.setTextColor(0xFFFFFFFF);
                        chip.setTextSize(16);
                        GradientDrawable cbg = new GradientDrawable();
                        cbg.setColor(0xAA0D6E5D);
                        cbg.setStroke(2, 0xFFFBBF24);
                        cbg.setCornerRadius(24f);
                        chip.setBackground(cbg);
                        chip.setPadding(20, 10, 20, 10);
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                        lp.setMarginStart(6);
                        lp.setMarginEnd(6);
                        qrPlayersBox.addView(chip, lp);
                    }
                }
            }
            return;
        }

        if (screen != SCR_ARENA) return;

        GameRoom.tick();
        String mode = GameRoom.mode;

        if (!mode.equals(lastMode)) {
            if ("finished".equals(mode)) playSfxIfOn(PcmAudioEngine.SFX_WIN);
            lastMode = mode;
        }
        if (!GameRoom.roundWinner.isEmpty() && !GameRoom.roundWinner.equals(lastWinner)) {
            playSfxIfOn(PcmAudioEngine.SFX_BUZZ);
        }
        lastWinner = GameRoom.roundWinner;
        if (GameRoom.revealed && !lastRevealed && !"finished".equals(mode)) {
            playSfxIfOn(PcmAudioEngine.SFX_NEXT);
        }
        lastRevealed = GameRoom.revealed;

        setTextIfChanged(tvArenaHeader, "🎮 " + GameRoom.gameTitle
                + (!"lobby".equals(mode) && !"finished".equals(mode) ? "  (" + GameRoom.round + "/" + GameRoom.maxRounds + ")" : ""));

        StringBuilder ssSig = new StringBuilder();
        for (int i = 0; i < Math.min(5, list.size()); i++) {
            Map.Entry<String, Integer> e = list.get(i);
            boolean done = GameRoom.answered.containsKey(e.getKey())
                    || GameRoom.spyVotes.containsKey(e.getKey())
                    || GameRoom.fiveSubmissions.containsKey(e.getKey());
            ssSig.append(e.getKey()).append(':').append(e.getValue()).append(':').append(done).append('|');
        }
        String curSs = ssSig.toString();
        if (!curSs.equals(lastScoreStripSig)) {
            lastScoreStripSig = curSs;
            arenaScoreStrip.removeAllViews();
            for (int i = 0; i < Math.min(5, list.size()); i++) {
                Map.Entry<String, Integer> e = list.get(i);
                boolean done = GameRoom.answered.containsKey(e.getKey())
                        || GameRoom.spyVotes.containsKey(e.getKey())
                        || GameRoom.fiveSubmissions.containsKey(e.getKey());
                TextView pill = new TextView(this);
                pill.setText((i == 0 ? "🥇 " : "") + e.getKey() + ": " + e.getValue() + (done ? " ✅" : ""));
                pill.setTextColor(0xFFFFFFFF);
                pill.setTextSize(14);
                GradientDrawable pbg = new GradientDrawable();
                pbg.setColor(i == 0 ? 0x88B45309 : 0x551E293B);
                pbg.setCornerRadius(16f);
                pill.setBackground(pbg);
                pill.setPadding(12, 6, 12, 6);
                LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                plp.setMarginStart(5);
                plp.setMarginEnd(5);
                arenaScoreStrip.addView(pill, plp);
            }
        }

        boolean isBuzzerWaiting = "buzzer".equals(mode) && !GameRoom.roundWinner.isEmpty() && !GameRoom.revealed;
        int rem = GameRoom.timeLeftSec();
        int dur = Math.max(1, GameRoom.roundDurationSec);
        int revRem = GameRoom.revealTimeLeftSec();
        boolean showRevCountdown = !"lobby".equals(mode) && !"finished".equals(mode) && GameRoom.revealed && revRem >= 0;
        boolean showTimer = !"finished".equals(mode) && !"lobby".equals(mode) && (!GameRoom.revealed || showRevCountdown);
        int timerVis = showTimer ? View.VISIBLE : View.GONE;
        if (tvTimer.getVisibility() != timerVis) tvTimer.setVisibility(timerVis);
        if (timerBar.getVisibility() != timerVis) timerBar.setVisibility(timerVis);
        if (showTimer) {
            int prog;
            int col;
            String tTxt;
            if (GameRoom.paused) {
                tTxt = "⏸️  متوقف مؤقتاً (" + (showRevCountdown ? revRem : rem) + " ث)";
                col = 0xFFFBBF24;
                prog = showRevCountdown ? (revRem * 100) / Math.max(1, GameRoom.revealStaySetting) : (rem * 100) / dur;
            } else if (isBuzzerWaiting) {
                tTxt = "⚡ الدور على " + GameRoom.roundWinner + " — احكم الآن!";
                col = 0xFFFCA5A5;
                prog = (rem * 100) / dur;
            } else if (showRevCountdown) {
                String revVerb = GameRoom.round >= GameRoom.maxRounds ? "🏆 النتائج النهائية خلال " : "⏭️ الجولة التالية خلال ";
                tTxt = revVerb + revRem + " ث";
                col = 0xFF6EE7B7;
                prog = (revRem * 100) / Math.max(1, GameRoom.revealStaySetting);
            } else {
                String prefix = "spy".equals(mode) && "reveal".equals(GameRoom.subPhase) ? "💬 وقت النقاش: " : "⏳ ";
                tTxt = prefix + rem + " ثانية";
                col = rem <= 5 ? 0xFFFCA5A5 : 0xFFFEF08A;
                prog = (rem * 100) / dur;
            }
            setTextIfChanged(tvTimer, tTxt);
            tvTimer.setTextColor(col);
            if (prog != lastTimerProgress) {
                lastTimerProgress = prog;
                timerBar.setProgress(prog);
            }
        }

        int jVis = isBuzzerWaiting ? View.VISIBLE : View.GONE;
        if (btnJudgeOk.getVisibility() != jVis) btnJudgeOk.setVisibility(jVis);
        if (btnJudgeBad.getVisibility() != jVis) btnJudgeBad.setVisibility(jVis);
        if (isBuzzerWaiting && !lastJudgeWaiting) {
            btnJudgeOk.post(() -> btnJudgeOk.requestFocus());
        } else if (!isBuzzerWaiting && lastJudgeWaiting && GameRoom.revealed) {
            btnPrimary.post(() -> btnPrimary.requestFocus());
        }
        lastJudgeWaiting = isBuzzerWaiting;

        int finVis = "finished".equals(mode) ? View.GONE : View.VISIBLE;
        if (btnPause.getVisibility() != finVis) btnPause.setVisibility(finVis);
        if (btnPause.getVisibility() == View.VISIBLE) {
            int pState = GameRoom.paused ? 1 : 0;
            if (pState != lastPauseState) {
                lastPauseState = pState;
                setTextIfChanged(btnPause, GameRoom.paused ? "▶️  استئناف" : "⏸️  إيقاف مؤقت");
                btnPause.setBackground(makeStateBg(GameRoom.paused ? 0xFF047857 : 0xFF475569, 20f));
            }
        }
        if (btnSecondary.getVisibility() != finVis) btnSecondary.setVisibility(finVis);

        boolean lastRnd = GameRoom.round >= GameRoom.maxRounds;
        String priTxt;
        if ("quiz".equals(mode)) {
            if (GameRoom.revealed) {
                priTxt = revRem >= 0 ? ("⏭️  التالي الآن (" + revRem + ")") : (lastRnd ? "🏆  عرض النتائج" : "⏭️  السؤال التالي");
            } else {
                priTxt = "👁️  كشف الإجابة";
            }
        } else if ("spy".equals(mode)) {
            if ("reveal".equals(GameRoom.subPhase)) priTxt = "🗳️  بدء التصويت";
            else if ("vote".equals(GameRoom.subPhase)) priTxt = "👀  كشف المخفي";
            else priTxt = revRem >= 0 ? "⏭️  التالي الآن (" + revRem + ")" : (lastRnd ? "🏆  عرض النتائج" : "🔄  الجولة التالية");
        } else if ("finished".equals(mode)) {
            priTxt = "🔄  لعب مرة أخرى";
        } else {
            if (GameRoom.revealed) {
                priTxt = revRem >= 0 ? "⏭️  التالي الآن (" + revRem + ")" : (lastRnd ? "🏆  عرض النتائج" : "⏭️  الجولة التالية");
            } else {
                priTxt = "👁️  كشف وإنهاء الجولة";
            }
        }
        setTextIfChanged(btnPrimary, priTxt);

        // Update titles & visual scene (setScene already deduplicates animations cleanly)
        if ("quiz".equals(mode)) {
            setTextIfChanged(arenaTitle, GameRoom.gameTitle + "  •  سؤال " + GameRoom.round + " من " + GameRoom.maxRounds
                    + (GameRoom.roundWinner.isEmpty() ? "" : "   |   ⚡ الأسرع: " + GameRoom.roundWinner));
            setTextIfChanged(arenaQuestion, GameRoom.currentQ.q);
            arenaVisual.setScene(GameRoom.currentQ.visual,
                    GameRoom.gameTitle + " • " + GameRoom.round + "/" + GameRoom.maxRounds,
                    GameRoom.round, "");
        } else if ("five".equals(mode)) {
            setTextIfChanged(arenaTitle, "خمس خانات  •  جولة " + GameRoom.round + " من " + GameRoom.maxRounds + "  •  الحرف: «" + GameRoom.letter + "»");
            setTextIfChanged(arenaQuestion, GameRoom.promptText);
            arenaVisual.setScene("five", "حرف: " + GameRoom.letter + " • " + GameRoom.round + "/" + GameRoom.maxRounds, GameRoom.round, GameRoom.letter);
        } else if ("buzzer".equals(mode)) {
            setTextIfChanged(arenaTitle, "أسرع زر (" + GameRoom.round + "/" + GameRoom.maxRounds + ")  •  " + GameRoom.lastActivityMsg);
            setTextIfChanged(arenaQuestion, GameRoom.promptText);
            arenaVisual.setScene(GameRoom.currentVisual, "جولة " + GameRoom.round + " من " + GameRoom.maxRounds, GameRoom.round, "");
        } else if ("spy".equals(mode)) {
            setTextIfChanged(arenaTitle, "واحد مو معنا (" + GameRoom.round + "/" + GameRoom.maxRounds + ")  •  " + GameRoom.lastActivityMsg);
            setTextIfChanged(arenaQuestion, GameRoom.promptText);
            arenaVisual.setScene("spy", GameRoom.spyCategory + " • " + GameRoom.round + "/" + GameRoom.maxRounds, GameRoom.round, "");
        } else if ("finished".equals(mode)) {
            String w = list.isEmpty() ? "لا يوجد لاعبون بعد" : list.get(0).getKey() + " (" + list.get(0).getValue() + " نقطة)";
            setTextIfChanged(arenaTitle, "🏆 النتائج النهائية");
            setTextIfChanged(arenaQuestion, "البطل الفائز: " + w);
            arenaVisual.setScene("finished", "النتيجة النهائية", GameRoom.maxRounds, "");
        } else {
            setTextIfChanged(arenaTitle, GameRoom.gameTitle + " (" + GameRoom.round + "/" + GameRoom.maxRounds + ")  •  " + GameRoom.lastActivityMsg);
            setTextIfChanged(arenaQuestion, GameRoom.promptText);
            arenaVisual.setScene(mode, GameRoom.gameTitle + " • " + GameRoom.round + "/" + GameRoom.maxRounds, GameRoom.round, "");
        }

        // Rebuild arenaContent ONLY when structural state changes (preserves DPAD focus & avoids flicker!)
        String sig = mode + "|" + GameRoom.subPhase + "|" + GameRoom.round + "|" + GameRoom.revealed + "|" + GameRoom.paused
                + "|" + GameRoom.clueStep + "|" + GameRoom.soloWordPeek + "|" + GameRoom.roundWinner + "|" + GameRoom.letter
                + "|" + list.size() + "|" + GameRoom.answered.size() + "|" + GameRoom.spyVotes.size()
                + "|" + GameRoom.fiveSubmissions.size() + "|" + GameRoom.buzzList.size() + "|" + GameRoom.buzzerEliminated.size()
                + "|" + GameRoom.guessFeed.size() + "|" + (GameRoom.guessFeed.isEmpty() ? "" : GameRoom.guessFeed.get(0))
                + "|" + GameRoom.lastActivityMsg;
        if (sig.equals(lastArenaSig)) return;
        lastArenaSig = sig;

        arenaContent.removeAllViews();
        if ("quiz".equals(mode)) {
            renderQuizArena(list);
        } else if ("five".equals(mode)) {
            renderFiveArena(list);
        } else if ("buzzer".equals(mode)) {
            renderBuzzerArena();
        } else if ("spy".equals(mode)) {
            renderSpyArena(list);
        } else if ("charades".equals(mode)) {
            renderCharadesArena(list);
        } else if ("guess".equals(mode)) {
            renderGuessArena();
        } else if ("finished".equals(mode)) {
            renderPodium(list);
        }
    }

    private void renderQuizArena(List<Map.Entry<String, Integer>> list) {
        LinearLayout host = new LinearLayout(this);
        host.setOrientation(LinearLayout.VERTICAL);
        host.setGravity(Gravity.CENTER);

        String[] opts = GameRoom.currentQ.opts;
        int ansIdx = GameRoom.currentQ.ans;
        int[] baseColors = {0xCC1E3A8A, 0xCC065F46, 0xCC92400E, 0xCC7F1D1D};
        boolean soloPlayable = !GameRoom.revealed && !GameRoom.paused && GameRoom.realPlayers().isEmpty();

        GridLayout optGrid = new GridLayout(this);
        optGrid.setColumnCount(2);
        Button firstSoloBtn = null;

        for (int i = 0; i < opts.length; i++) {
            final int choice = i;
            boolean isCorrect = (i == ansIdx);
            int bgCol;
            int strokeCol;
            int strokeW;
            if (GameRoom.revealed) {
                bgCol = isCorrect ? 0xEE15803D : 0x881E293B;
                strokeCol = isCorrect ? 0xFFFBBF24 : 0x3394A3B8;
                strokeW = isCorrect ? 5 : 2;
            } else {
                bgCol = baseColors[i % baseColors.length];
                strokeCol = 0x55FFFFFF;
                strokeW = 2;
            }

            Button optBtn = new Button(this);
            String mark = GameRoom.revealed && isCorrect ? " ✅" : "";
            optBtn.setText((i + 1) + ")  " + opts[i] + mark);
            optBtn.setTextColor(GameRoom.revealed && !isCorrect ? 0xFF94A3B8 : 0xFFFFFFFF);
            optBtn.setTextSize(opts.length == 2 ? 22 : 18);
            optBtn.setTypeface(Typeface.DEFAULT_BOLD);
            optBtn.setSingleLine(true);
            optBtn.setEllipsize(TextUtils.TruncateAt.END);
            optBtn.setPadding(16, opts.length == 2 ? 20 : 12, 16, opts.length == 2 ? 20 : 12);

            if (soloPlayable) {
                optBtn.setFocusable(true);
                optBtn.setClickable(true);
                optBtn.setBackground(makeStateBg(bgCol, 16f));
                optBtn.setOnClickListener(v -> {
                    playSfxIfOn(choice == ansIdx ? PcmAudioEngine.SFX_WIN : PcmAudioEngine.SFX_NEXT);
                    GameRoom.submitTvChoice(choice);
                    syncState();
                    btnPrimary.postDelayed(btnPrimary::requestFocus, 60);
                });
                if (firstSoloBtn == null) firstSoloBtn = optBtn;
            } else {
                optBtn.setFocusable(false);
                optBtn.setClickable(false);
                GradientDrawable gd = new GradientDrawable();
                gd.setColor(bgCol);
                gd.setStroke(strokeW, strokeCol);
                gd.setCornerRadius(16f);
                optBtn.setBackground(gd);
            }

            GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
            glp.width = 0;
            glp.height = GridLayout.LayoutParams.WRAP_CONTENT;
            glp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            glp.setMargins(7, 5, 7, 5);
            optGrid.addView(optBtn, glp);
        }

        host.addView(optGrid, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        if (soloPlayable && firstSoloBtn != null && lastSoloRound != GameRoom.round) {
            lastSoloRound = GameRoom.round;
            final Button focusTarget = firstSoloBtn;
            focusTarget.post(focusTarget::requestFocus);
        }

        if (list.isEmpty()) {
            TextView hint = new TextView(this);
            hint.setText("🎮 اختر الإجابة بالريموت مباشرة، أو امسح الباركود للمنافسة مع العائلة على الجوال!");
            hint.setTextColor(0xFFFEF08A);
            hint.setTextSize(15);
            hint.setGravity(Gravity.CENTER);
            hint.setPadding(0, 10, 0, 0);
            host.addView(hint);
        } else {
            LinearLayout statusRow = new LinearLayout(this);
            statusRow.setOrientation(LinearLayout.HORIZONTAL);
            statusRow.setGravity(Gravity.CENTER);
            statusRow.setPadding(0, 10, 0, 0);

            for (int i = 0; i < Math.min(6, list.size()); i++) {
                Map.Entry<String, Integer> e = list.get(i);
                String name = e.getKey();
                boolean hasAns = GameRoom.answered.containsKey(name);
                boolean isRight = Boolean.TRUE.equals(GameRoom.answeredCorrect.get(name));

                int fill = GameRoom.revealed
                        ? (isRight ? 0xFF065F46 : (hasAns ? 0xCC7F1D1D : 0xAA1E293B))
                        : (hasAns ? 0xFF065F46 : 0xCC1E293B);
                int stroke = GameRoom.revealed
                        ? (isRight ? 0xFF34D399 : (hasAns ? 0xFFF87171 : 0x6694A3B8))
                        : (hasAns ? 0xFF34D399 : 0x99FBBF24);
                String icon = GameRoom.revealed
                        ? (isRight ? "🎉" : (hasAns ? "❌" : "⏰"))
                        : (hasAns ? "✅" : "⏳");

                TextView chip = new TextView(this);
                chip.setText(icon + " " + name + " (" + e.getValue() + ")");
                chip.setTextColor(0xFFFFFFFF);
                chip.setTextSize(14);
                chip.setTypeface(Typeface.DEFAULT_BOLD);
                GradientDrawable cgd = new GradientDrawable();
                cgd.setColor(fill);
                cgd.setStroke(2, stroke);
                cgd.setCornerRadius(14f);
                chip.setBackground(cgd);
                chip.setPadding(14, 7, 14, 7);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                clp.setMarginStart(6);
                clp.setMarginEnd(6);
                statusRow.addView(chip, clp);
            }
            host.addView(statusRow);
        }

        arenaContent.addView(host, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
    }

    private void renderFiveArena(List<Map.Entry<String, Integer>> list) {
        LinearLayout host = new LinearLayout(this);
        host.setOrientation(LinearLayout.VERTICAL);
        host.setGravity(Gravity.CENTER);

        // 5 category badges bar
        LinearLayout catBar = new LinearLayout(this);
        catBar.setOrientation(LinearLayout.HORIZONTAL);
        catBar.setGravity(Gravity.CENTER);
        String[] catLabels = {"👤 إنسان", "🐾 حيوان", "🌿 نبات", "📦 جماد", "🌍 بلاد"};
        for (String cl : catLabels) {
            TextView tv = new TextView(this);
            tv.setText(cl);
            tv.setTextColor(0xFFFEF08A);
            tv.setTextSize(14);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tv.setGravity(Gravity.CENTER);
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(0x884C1D95);
            gd.setStroke(2, 0x66FBBF24);
            gd.setCornerRadius(12f);
            tv.setBackground(gd);
            tv.setPadding(12, 6, 12, 6);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMarginStart(4);
            lp.setMarginEnd(4);
            catBar.addView(tv, lp);
        }
        LinearLayout.LayoutParams cblp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cblp.bottomMargin = 10;
        host.addView(catBar, cblp);

        if (!GameRoom.revealed) {
            if (list.isEmpty()) {
                TextView tv = new TextView(this);
                tv.setText("📱 اكتبوا الكلمات من جوالاتكم بحرف «" + GameRoom.letter + "» (تظهر مخفية حتى انتهاء الجولة للعدالة!)");
                tv.setTextColor(0xFFFEF08A);
                tv.setTextSize(18);
                tv.setGravity(Gravity.CENTER);
                tv.setPadding(16, 16, 16, 16);
                host.addView(tv);
            } else {
                GridLayout statusGrid = new GridLayout(this);
                statusGrid.setColumnCount(Math.min(4, Math.max(1, list.size())));
                for (Map.Entry<String, Integer> e : list) {
                    boolean done = GameRoom.fiveSubmissions.containsKey(e.getKey());
                    TextView p = new TextView(this);
                    p.setText((done ? "✅ " : "⏳ ") + e.getKey() + "\n" + (done ? "أرسل إجاباته سراً" : "يكتب الآن..."));
                    p.setTextColor(0xFFFFFFFF);
                    p.setTextSize(15);
                    p.setGravity(Gravity.CENTER);
                    GradientDrawable gd = new GradientDrawable();
                    gd.setColor(done ? 0xAA065F46 : 0xCC1E293B);
                    gd.setStroke(2, done ? 0xFF34D399 : 0x88FBBF24);
                    gd.setCornerRadius(14f);
                    p.setBackground(gd);
                    p.setPadding(12, 10, 12, 10);
                    GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
                    glp.width = 0;
                    glp.height = GridLayout.LayoutParams.WRAP_CONTENT;
                    glp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
                    glp.setMargins(6, 4, 6, 4);
                    statusGrid.addView(p, glp);
                }
                host.addView(statusGrid, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            }
        } else if (GameRoom.fiveRawWords.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("⏰ انتهى الوقت ولم يرسل أي لاعب كلمات في هذه الجولة");
            tv.setTextColor(0xFFFCA5A5);
            tv.setTextSize(20);
            tv.setGravity(Gravity.CENTER);
            host.addView(tv);
        } else {
            int shown = 0;
            for (Map.Entry<String, String[]> entry : GameRoom.fiveRawWords.entrySet()) {
                if (shown >= 4) break;
                shown++;
                String pName = entry.getKey();
                String[] words = entry.getValue();
                int[] pts = GameRoom.fiveWordPts.get(pName);
                int total = GameRoom.fiveRoundTotals.getOrDefault(pName, 0);

                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                GradientDrawable rgd = new GradientDrawable();
                rgd.setColor(pName.equals(GameRoom.roundWinner) ? 0xAA065F46 : 0xAA0F172A);
                rgd.setStroke(2, pName.equals(GameRoom.roundWinner) ? 0xFFFBBF24 : 0x44FFFFFF);
                rgd.setCornerRadius(12f);
                row.setBackground(rgd);
                row.setPadding(12, 7, 12, 7);

                TextView nm = new TextView(this);
                nm.setText("👤 " + pName + " (+" + total + ")");
                nm.setTextColor(0xFFFBBF24);
                nm.setTextSize(15);
                nm.setTypeface(Typeface.DEFAULT_BOLD);
                nm.setSingleLine(true);
                row.addView(nm, new LinearLayout.LayoutParams(210, LinearLayout.LayoutParams.WRAP_CONTENT));

                for (int i = 0; i < 5; i++) {
                    int wPts = pts != null && i < pts.length ? pts[i] : 0;
                    TextView cell = new TextView(this);
                    cell.setText((words[i].isEmpty() ? "—" : words[i]) + (wPts > 0 ? " +" + wPts : " ✗"));
                    cell.setTextColor(wPts >= 25 ? 0xFFA7F3D0 : (wPts > 0 ? 0xFFFDE047 : 0xFFFCA5A5));
                    cell.setTextSize(13);
                    cell.setGravity(Gravity.CENTER);
                    cell.setSingleLine(true);
                    cell.setEllipsize(TextUtils.TruncateAt.END);
                    row.addView(cell, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                }
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                rlp.bottomMargin = 6;
                host.addView(row, rlp);
            }
        }

        arenaContent.addView(host, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
    }

    private void renderBuzzerArena() {
        LinearLayout host = new LinearLayout(this);
        host.setOrientation(LinearLayout.VERTICAL);
        host.setGravity(Gravity.CENTER);

        if (GameRoom.revealed) {
            TextView ansBox = new TextView(this);
            ansBox.setText("✅  الإجابة:  " + GameRoom.buzzerAnswer
                    + (GameRoom.roundWinner.isEmpty() ? "" : "\n🏆 الفائز بالنقطة: " + GameRoom.roundWinner + " (+150)"));
            ansBox.setTextColor(0xFFFFFFFF);
            ansBox.setTextSize(21);
            ansBox.setTypeface(Typeface.DEFAULT_BOLD);
            ansBox.setGravity(Gravity.CENTER);
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(0xFF15803D);
            gd.setStroke(4, 0xFFFBBF24);
            gd.setCornerRadius(18f);
            ansBox.setBackground(gd);
            ansBox.setPadding(24, 18, 24, 18);
            host.addView(ansBox, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        } else if (!GameRoom.buzzList.isEmpty()) {
            for (int i = 0; i < Math.min(4, GameRoom.buzzList.size()); i++) {
                TextView tv = new TextView(this);
                tv.setText((i == 0 ? "⚡ 1. الدور الآن: " : (i + 1) + ". في الطابور: ") + GameRoom.buzzList.get(i));
                tv.setTextColor(0xFFFFFFFF);
                tv.setTextSize(i == 0 ? 21 : 17);
                tv.setTypeface(Typeface.DEFAULT_BOLD);
                GradientDrawable gd = new GradientDrawable();
                gd.setColor(i == 0 ? 0xCC991B1B : 0x771E293B);
                gd.setStroke(i == 0 ? 3 : 1, i == 0 ? 0xFFFBBF24 : 0x44FFFFFF);
                gd.setCornerRadius(14f);
                tv.setBackground(gd);
                tv.setPadding(18, 10, 18, 10);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = 6;
                host.addView(tv, lp);
            }
        } else if (GameRoom.realPlayers().isEmpty()) {
            Button buzzRevealBtn = makeCtaBtn("🔔  جرس التلفزيون — اضغط لكشف الإجابة الآن", 0xFFBE123C, () -> {
                playSfxIfOn(PcmAudioEngine.SFX_BUZZ);
                GameRoom.buzzerTvReveal();
                btnPrimary.post(() -> btnPrimary.requestFocus());
                syncState();
            });
            host.addView(buzzRevealBtn, new LinearLayout.LayoutParams(620, LinearLayout.LayoutParams.WRAP_CONTENT));
            buzzRevealBtn.post(buzzRevealBtn::requestFocus);
        } else {
            TextView tv = new TextView(this);
            String elimNote = GameRoom.buzzerEliminated.isEmpty() ? ""
                    : ("\nالمستبعدون في هذه الجولة: " + TextUtils.join("، ", GameRoom.buzzerEliminated));
            tv.setText("🔴 السؤال مفتوح الآن — أسرع ضغطة من الجوال تفوز!" + elimNote);
            tv.setTextColor(0xFFFEF08A);
            tv.setTextSize(20);
            tv.setGravity(Gravity.CENTER);
            host.addView(tv);
        }

        arenaContent.addView(host, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
    }

    private void renderSpyArena(List<Map.Entry<String, Integer>> list) {
        LinearLayout host = new LinearLayout(this);
        host.setOrientation(LinearLayout.VERTICAL);
        host.setGravity(Gravity.CENTER);

        String sub = GameRoom.subPhase;
        TextView mainBanner = new TextView(this);
        mainBanner.setGravity(Gravity.CENTER);
        mainBanner.setTextColor(0xFFFFFFFF);
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(18f);

        if ("result".equals(sub)) {
            gd.setColor(0xDD065F46);
            gd.setStroke(4, 0xFFFBBF24);
            String details = GameRoom.spyVoteSummary.isEmpty() ? "لم تُسجل أصوات" : ("🗳️ الأصوات: " + GameRoom.spyVoteSummary);
            mainBanner.setText(GameRoom.lastActivityMsg + "\n" + details);
            mainBanner.setTextSize(19);
        } else if ("vote".equals(sub)) {
            gd.setColor(0xAA7F1D1D);
            gd.setStroke(3, 0xFFFBBF24);
            mainBanner.setText("🗳️ صوّتوا على المشبوه من جوالاتكم الآن (" + GameRoom.spyVotes.size() + " / " + Math.max(1, GameRoom.realPlayers().size()) + ")");
            mainBanner.setTextSize(20);
        } else {
            int pCount = GameRoom.realPlayers().size();
            gd.setColor(0x880F172A);
            gd.setStroke(2, 0x8834D399);
            if (pCount < 2) {
                mainBanner.setText("⚠️ امسحوا الباركود للدخول من جوالين أو أكثر (يفضّل 3+ لاعبين) لتوزيع البطاقات السرية!");
            } else if (!GameRoom.spyTurnAsker.isEmpty()) {
                mainBanner.setText("💬 الدور " + GameRoom.spyTurnStep + ": «" + GameRoom.spyTurnAsker
                        + "» يسأل «" + GameRoom.spyTurnTarget + "»\n"
                        + "اسألوا بعضكم لاكتشاف «المخفي» دون كشف الكلمة!");
            } else {
                mainBanner.setText("💬 كل لاعب تفحّص بطاقته في جواله — اسألوا بعضكم لاكتشاف «المخفي»!");
            }
            mainBanner.setTextSize(19);
        }
        mainBanner.setBackground(gd);
        mainBanner.setPadding(22, 16, 22, 16);
        host.addView(mainBanner, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        if ("reveal".equals(sub) && GameRoom.realPlayers().size() >= 2) {
            Button nextTurnBtn = makeCtaBtn("🔄  السؤال التالي (نقل الدور)", 0xFF0E7490, () -> {
                playSfxIfOn(PcmAudioEngine.SFX_NEXT);
                GameRoom.advanceSpyTurn();
                syncState();
            });
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(440, LinearLayout.LayoutParams.WRAP_CONTENT);
            nlp.topMargin = 12;
            host.addView(nextTurnBtn, nlp);
            nextTurnBtn.post(nextTurnBtn::requestFocus);
        }

        if (!list.isEmpty() && "vote".equals(sub)) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER);
            row.setPadding(0, 10, 0, 0);
            for (Map.Entry<String, Integer> e : list) {
                boolean voted = GameRoom.spyVotes.containsKey(e.getKey());
                TextView c = new TextView(this);
                c.setText((voted ? "✅ " : "⏳ ") + e.getKey());
                c.setTextColor(0xFFFFFFFF);
                c.setTextSize(15);
                GradientDrawable cgd = new GradientDrawable();
                cgd.setColor(voted ? 0xFF065F46 : 0xCC1E293B);
                cgd.setCornerRadius(14f);
                c.setBackground(cgd);
                c.setPadding(14, 7, 14, 7);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.setMarginStart(6);
                lp.setMarginEnd(6);
                row.addView(c, lp);
            }
            host.addView(row);
        }

        arenaContent.addView(host, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
    }

    private void renderCharadesArena(List<Map.Entry<String, Integer>> list) {
        LinearLayout host = new LinearLayout(this);
        host.setOrientation(LinearLayout.VERTICAL);
        host.setGravity(Gravity.CENTER);

        if (GameRoom.revealed) {
            renderTextBanner(GameRoom.promptText + "\n" + GameRoom.lastActivityMsg);
            return;
        }

        List<String> players = GameRoom.realPlayers();
        if (players.isEmpty()) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER);

            if (GameRoom.soloWordPeek) {
                TextView secretCard = new TextView(this);
                secretCard.setText("🤫 المطلوب تمثيله: «" + GameRoom.secretWord + "»");
                secretCard.setTextColor(0xFFFEF08A);
                secretCard.setTextSize(21);
                secretCard.setTypeface(Typeface.DEFAULT_BOLD);
                secretCard.setGravity(Gravity.CENTER);
                secretCard.setPadding(20, 12, 20, 12);
                host.addView(secretCard);
            }

            Button peekBtn = makeCtaBtn(GameRoom.soloWordPeek ? "🙈  إخفاء الكلمة عن الغرفة" : "👁️  كشف المشهد للممثل فقط", 0xFF0F766E, () -> {
                playSfxIfOn(PcmAudioEngine.SFX_NEXT);
                GameRoom.toggleSoloWordPeek();
                syncState();
            });
            Button winBtn = makeCtaBtn("✅  تم التخمين بنجاح!", 0xFF047857, () -> {
                playSfxIfOn(PcmAudioEngine.SFX_WIN);
                GameRoom.awardCharadesWinner("");
                btnPrimary.post(() -> btnPrimary.requestFocus());
                syncState();
            });
            row.addView(peekBtn, new LinearLayout.LayoutParams(360, LinearLayout.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(320, LinearLayout.LayoutParams.WRAP_CONTENT);
            wlp.setMarginStart(14);
            row.addView(winBtn, wlp);
            host.addView(row);
            peekBtn.post(peekBtn::requestFocus);
        } else {
            if (!GameRoom.guessFeed.isEmpty()) {
                TextView feed = new TextView(this);
                feed.setText("💬 آخر تخمينات الجوال:  " + TextUtils.join("   |   ", GameRoom.guessFeed.subList(0, Math.min(3, GameRoom.guessFeed.size()))));
                feed.setTextColor(0xFFFEF08A);
                feed.setTextSize(17);
                feed.setGravity(Gravity.CENTER);
                feed.setPadding(8, 4, 8, 12);
                host.addView(feed);
            }
            TextView lbl = new TextView(this);
            lbl.setText("🎤 أو اضغط باسم من خمّن الإجابة شفهياً في الغرفة لمنحه +150 والممثل +100:");
            lbl.setTextColor(0xFFCBD5E1);
            lbl.setTextSize(15);
            lbl.setGravity(Gravity.CENTER);
            lbl.setPadding(0, 0, 0, 8);
            host.addView(lbl);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER);
            int added = 0;
            for (String pName : players) {
                if (pName.equals(GameRoom.actorPlayer) || added >= 5) continue;
                added++;
                Button winBtn = makeCtaBtn("🏆 " + pName, 0xFF047857, () -> {
                    playSfxIfOn(PcmAudioEngine.SFX_WIN);
                    GameRoom.awardCharadesWinner(pName);
                    btnPrimary.post(() -> btnPrimary.requestFocus());
                    syncState();
                });
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                blp.setMarginStart(6);
                blp.setMarginEnd(6);
                row.addView(winBtn, blp);
            }
            if (added > 0) host.addView(row);
        }

        arenaContent.addView(host, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
    }

    private void renderGuessArena() {
        LinearLayout host = new LinearLayout(this);
        host.setOrientation(LinearLayout.VERTICAL);
        host.setGravity(Gravity.CENTER);

        if (GameRoom.revealed) {
            TextView ansBanner = new TextView(this);
            ansBanner.setText(GameRoom.promptText + (GameRoom.lastActivityMsg.isEmpty() ? "" : "\n" + GameRoom.lastActivityMsg));
            ansBanner.setTextColor(0xFFFFFFFF);
            ansBanner.setTextSize(21);
            ansBanner.setTypeface(Typeface.DEFAULT_BOLD);
            ansBanner.setGravity(Gravity.CENTER);
            GradientDrawable agd = new GradientDrawable();
            agd.setColor(0xFF15803D);
            agd.setStroke(4, 0xFFFBBF24);
            agd.setCornerRadius(18f);
            ansBanner.setBackground(agd);
            ansBanner.setPadding(24, 16, 24, 16);
            host.addView(ansBanner, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        } else {
            TextView stepBadge = new TextView(this);
            stepBadge.setText("💡  تلميح " + GameRoom.clueStep + " من 3");
            stepBadge.setTextColor(0xFFFEF08A);
            stepBadge.setTextSize(18);
            stepBadge.setTypeface(Typeface.DEFAULT_BOLD);
            stepBadge.setGravity(Gravity.CENTER);
            stepBadge.setPadding(0, 0, 0, 10);
            host.addView(stepBadge);

            if (!GameRoom.guessFeed.isEmpty()) {
                LinearLayout feedCol = new LinearLayout(this);
                feedCol.setOrientation(LinearLayout.VERTICAL);
                for (int i = 0; i < Math.min(3, GameRoom.guessFeed.size()); i++) {
                    TextView tv = new TextView(this);
                    tv.setText("💬  " + GameRoom.guessFeed.get(i));
                    tv.setTextColor(0xFFFFFFFF);
                    tv.setTextSize(17);
                    GradientDrawable fgd = new GradientDrawable();
                    fgd.setColor(0x661E293B);
                    fgd.setStroke(1, 0x44FBBF24);
                    fgd.setCornerRadius(12f);
                    tv.setBackground(fgd);
                    tv.setPadding(16, 8, 16, 8);
                    LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    flp.bottomMargin = 5;
                    feedCol.addView(tv, flp);
                }
                host.addView(feedCol, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            } else if (GameRoom.realPlayers().isEmpty()) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER);
                Button nextClueBtn = makeCtaBtn(GameRoom.clueStep < 3 ? "💡  إظهار التلميح التالي" : "👁️  كشف الإجابة الآن", 0xFF6D28D9, () -> {
                    playSfxIfOn(PcmAudioEngine.SFX_NEXT);
                    GameRoom.advanceGuessClueOrReveal();
                    syncState();
                });
                row.addView(nextClueBtn, new LinearLayout.LayoutParams(440, LinearLayout.LayoutParams.WRAP_CONTENT));
                host.addView(row);
                nextClueBtn.post(nextClueBtn::requestFocus);
            } else {
                TextView waitTxt = new TextView(this);
                waitTxt.setText("📱 اكتبوا تخمينكم في الجوال — أول من يكتب الكلمة الصحيحة يحصد +150 نقطة!");
                waitTxt.setTextColor(0xFFCBD5E1);
                waitTxt.setTextSize(18);
                waitTxt.setGravity(Gravity.CENTER);
                host.addView(waitTxt);
            }
        }

        arenaContent.addView(host, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
    }

    private void renderTextBanner(String msg) {
        TextView tv = new TextView(this);
        tv.setText(msg);
        tv.setTextColor(0xFFFEF08A);
        tv.setTextSize(21);
        tv.setGravity(Gravity.CENTER);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(0x440F172A);
        gd.setStroke(2, 0x44FBBF24);
        gd.setCornerRadius(20f);
        tv.setBackground(gd);
        tv.setPadding(24, 18, 24, 18);
        arenaContent.addView(tv, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
    }

    private void renderPodium(List<Map.Entry<String, Integer>> b) {
        if (b.isEmpty()) {
            renderTextBanner("لا يوجد لاعبون مسجلون في هذه الجولة!");
            return;
        }
        int[] cols = {0xFFB45309, 0xFF475569, 0xFF78350F};
        String[] medals = {"🥇 المركز الأول", "🥈 المركز الثاني", "🥉 المركز الثالث"};
        for (int i = 0; i < Math.min(3, b.size()); i++) {
            TextView tv = new TextView(this);
            tv.setText(medals[i] + "\n" + b.get(i).getKey() + "\n" + b.get(i).getValue() + " نقطة");
            tv.setTextColor(0xFFFFFFFF);
            tv.setTextSize(20);
            tv.setGravity(Gravity.CENTER);
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(cols[i]);
            gd.setStroke(3, i == 0 ? 0xFFFBBF24 : 0x55FFFFFF);
            gd.setCornerRadius(20f);
            tv.setBackground(gd);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
            lp.setMarginStart(10);
            lp.setMarginEnd(10);
            arenaContent.addView(tv, lp);
        }
    }

    private Bitmap decodeThumb(int resId, int sampleSize) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inPreferredConfig = Bitmap.Config.RGB_565;
            o.inSampleSize = sampleSize;
            return BitmapFactory.decodeResource(getResources(), resId, o);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Override
    public void onBackPressed() {
        if (screen == SCR_ARENA) {
            GameRoom.backToLobby();
            switchScreen(SCR_SHOWCASE);
            return;
        }
        if (screen == SCR_QR) {
            switchScreen(SCR_SETUP);
            return;
        }
        if (screen == SCR_SETUP) {
            switchScreen(SCR_SHOWCASE);
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.post(poll);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(poll);
    }
}
