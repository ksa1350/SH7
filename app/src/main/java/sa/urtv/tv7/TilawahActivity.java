package sa.urtv.tv7;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class TilawahActivity extends AppCompatActivity {

    private TextView tvStatus;
    private final List<Button> stationBtns = new ArrayList<>();
    private int activeIdx = -1;

    private static final String[][] STATIONS = {
            {"🕌  أذان الحرم المكي — رمضان سعد (بدون إنترنت)", "raw:adhan0", ""},
            {"🕌  أذان الحرم المكي — نايف فيده (بدون إنترنت)", "raw:adhan1", ""},
            {"🕌  أذان الشيخ ناصر القطامي (بدون إنترنت)", "raw:adhan2", ""},
            {"🕌  إقامة الصلاة الكاملة — الحرم المدني (بدون إنترنت)", "raw:iqama", ""},
            {"📖  سورة الفاتحة — مشاري العفاسي (بدون إنترنت)", "raw:fatiha", ""},
            {"📻  إذاعة القرآن الكريم — السعودية (الرياض)", "live:https://stream.radiojar.com/0tpy1h0kxtzuv", "live:https://stream.radiojar.com/4wqre23fytzuv"},
            {"📻  إذاعة القرآن الكريم — مكة المكرمة (مباشر)", "live:https://stream.radiojar.com/4wqre23fytzuv", "live:https://stream.radiojar.com/0tpy1h0kxtzuv"},
            {"📻  إذاعة القرآن الكريم — القاهرة (مصر)", "live:https://stream.radiojar.com/8s5u5tpdtwzuv", "live:https://stream.radiojar.com/8s5u5tpdtwzuv"},
            {"📻  إذاعة الشيخ ماهر المعيقلي (مباشر)", "live:http://10.42.0.1:8766/quran/maher", "live:https://backup.qurango.net/radio/maher"},
            {"📻  إذاعة الشيخ سعود الشريم (مباشر)", "live:http://10.42.0.1:8766/quran/shuraim", "live:https://backup.qurango.net/radio/saud_alshuraim"},
            {"📻  إذاعة الشيخ عبدالرحمن السديس (مباشر)", "live:http://10.42.0.1:8766/quran/sudais", "live:https://qurango.net/radio/abdulrahman_alsudaes"},
            {"📻  إذاعة الشيخ أحمد العجمي (مباشر)", "live:http://10.42.0.1:8766/quran/ajmy", "live:https://backup.qurango.net/radio/ahmad_alajmy"},
            {"📻  إذاعة الشيخ مشاري العفاسي (مباشر)", "live:http://10.42.0.1:8766/quran/afasy", "live:https://backup.qurango.net/radio/mishary_alafasi"},
            {"📻  إذاعة الشيخ ياسر الدوسري (مباشر)", "live:http://10.42.0.1:8766/quran/dosari", "live:https://backup.qurango.net/radio/yasser_aldosari"},
            {"📖  سورة الكهف — ماهر المعيقلي", "http://10.42.0.1:8766/quran/kahf", "https://server12.mp3quran.net/maher/018.mp3"},
            {"📖  سورة البقرة — ياسر الدوسري", "http://10.42.0.1:8766/quran/baqara", "https://server11.mp3quran.net/yasser/002.mp3"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setVolumeControlStream(android.media.AudioManager.STREAM_MUSIC);

        UiTheme.Palette p = UiTheme.palette(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{p.panelTop, p.panelBot, 0xFF040811});
        root.setBackground(bg);
        root.setPadding(44, 24, 44, 22);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText("📖  التلاوة والقرآن الكريم والأذان والإقامة");
        title.setTextColor(p.accent);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextSize(25);
        header.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button btnBack = makeBtn("🏠  للرئيسية (مع استمرار الصوت)", 0xFF1E293B, p.accent, this::finish);
        header.addView(btnBack);
        root.addView(header);

        tvStatus = new TextView(this);
        if (PcmAudioEngine.isPlaying() && !PcmAudioEngine.getActiveTitle().isEmpty()) {
            activeIdx = PcmAudioEngine.getActiveStationIdx();
            tvStatus.setText("🔊 يُتلى الآن: " + PcmAudioEngine.getActiveTitle());
        } else {
            tvStatus.setText("اختر القارئ أو الإذاعة أو المؤذن أو الإقامة للتشغيل الفوري • يستمر بالخلفية عند العودة");
        }
        tvStatus.setTextColor(0xFFFDE047);
        tvStatus.setTypeface(Typeface.DEFAULT_BOLD);
        tvStatus.setTextSize(15);
        tvStatus.setBackground(UiTheme.makeCardBg(this, false));
        tvStatus.setPadding(20, 12, 20, 12);
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        stLp.topMargin = 10;
        stLp.bottomMargin = 12;
        root.addView(tvStatus, stLp);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(2);

        for (int i = 0; i < STATIONS.length; i++) {
            final int idx = i;
            final String label = STATIONS[i][0];
            final String relaySrc = STATIONS[i][1];
            final String directSrc = STATIONS[i][2];
            Button btn = new Button(this);
            btn.setText(label);
            btn.setTextColor(i < 4 ? 0xFFFDE047 : 0xFFF8FAFC);
            btn.setTypeface(Typeface.DEFAULT_BOLD);
            btn.setTextSize(15);
            btn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            btn.setFocusable(true);
            btn.setPadding(20, 14, 20, 14);
            btn.setOnClickListener(v -> {
                String primary = (Prefs.isBehindLocalRelay() || directSrc.isEmpty()) ? relaySrc : directSrc;
                String fallback = primary.equals(relaySrc) ? directSrc : "";
                startSource(idx, label, primary, fallback);
            });

            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = 0;
            lp.height = GridLayout.LayoutParams.WRAP_CONTENT;
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            lp.setMargins(7, 7, 7, 7);
            grid.addView(btn, lp);
            stationBtns.add(btn);
        }
        refreshStationStyles();
        scroll.addView(grid);
        root.addView(scroll, slp);

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        bottom.setPadding(0, 10, 0, 0);

        Button btnStop = makeBtn("⏹  إيقاف الصوت الآن", 0xFF7F1D1D, 0xFFFBBF24, this::stopAudioUi);
        bottom.addView(btnStop);

        TextView note = new TextView(this);
        note.setText("   ⚡ يستمر صوت الإذاعة والقرآن بالعمل في الخلفية عند الضغط على الهوم أو الرجوع للرئيسية");
        note.setTextColor(0xFF94A3B8);
        note.setTextSize(13);
        bottom.addView(note);
        root.addView(bottom);

        setContentView(root);
        if (!stationBtns.isEmpty()) stationBtns.get(0).requestFocus();
    }

    private void stopAudioUi() {
        PcmAudioEngine.stop();
        activeIdx = -1;
        refreshStationStyles();
        if (tvStatus != null) tvStatus.setText("⏹  تم إيقاف الصوت بنجاح");
    }

    private void refreshStationStyles() {
        UiTheme.Palette p = UiTheme.palette(this);
        for (int i = 0; i < stationBtns.size(); i++) {
            boolean active = (i == activeIdx);
            Button b = stationBtns.get(i);
            StateListDrawable sld = new StateListDrawable();
            GradientDrawable focused = new GradientDrawable();
            focused.setColor(active ? 0xFF065F46 : ((p.bgFill & 0x00FFFFFF) | 0xEA000000));
            focused.setStroke(3, 0xFFFBBF24);
            focused.setCornerRadius(16f);

            GradientDrawable normal = new GradientDrawable();
            normal.setColor(active ? 0xCC065F46 : UiTheme.cardFillForShape(p, Prefs.getCardShape(this)));
            normal.setStroke(active ? 3 : 1, active ? 0xFF34D399 : p.stroke);
            normal.setCornerRadius(16f);

            sld.addState(new int[]{android.R.attr.state_focused}, focused);
            sld.addState(new int[]{}, normal);
            b.setBackground(sld);
        }
    }

    private Button makeBtn(String txt, int fill, int focusStroke, Runnable action) {
        Button b = new Button(this);
        b.setText(txt);
        b.setTextColor(Color.WHITE);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextSize(15);
        b.setFocusable(true);
        b.setPadding(24, 12, 24, 12);
        StateListDrawable sld = new StateListDrawable();
        GradientDrawable focused = new GradientDrawable();
        focused.setColor(fill);
        focused.setStroke(3, focusStroke);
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

    private void startSource(int idx, String name, String src, String fallbackSrc) {
        activeIdx = idx;
        PcmAudioEngine.setActiveMeta(idx, name);
        refreshStationStyles();
        tvStatus.setText("⏳ جاري تشغيل: " + name + " ...");
        PcmAudioEngine.Callback cb = new PcmAudioEngine.Callback() {
            @Override
            public void onStarted() {
                if (!isDestroyed()) tvStatus.setText("🔊 يُتلى الآن: " + name);
            }

            @Override
            public void onCompleted() {
                if (!isDestroyed()) {
                    activeIdx = -1;
                    refreshStationStyles();
                    tvStatus.setText("✅ انتهى التشغيل: " + name);
                }
            }

            @Override
            public void onError(String reason) {
                if (!isDestroyed()) {
                    if (fallbackSrc != null && !fallbackSrc.isEmpty()) {
                        startSource(idx, name, fallbackSrc, "");
                        return;
                    }
                    activeIdx = -1;
                    refreshStationStyles();
                    tvStatus.setText("⚠️ تعذر الاتصال بالبث المباشر الآن — جرّب محطة أخرى أو المقاطع المحلية");
                }
            }
        };

        int vol = Prefs.getAdhanVolume(this);
        if ("raw:adhan0".equals(src)) {
            PcmAudioEngine.playRawMp3(this, R.raw.adhan, vol, cb);
        } else if ("raw:adhan1".equals(src)) {
            PcmAudioEngine.playRawMp3(this, R.raw.adhan_nayf, vol, cb);
        } else if ("raw:adhan2".equals(src)) {
            PcmAudioEngine.playRawMp3(this, R.raw.adhan_qatami, vol, cb);
        } else if ("raw:iqama".equals(src)) {
            PcmAudioEngine.playRawMp3(this, R.raw.iqama, vol, cb);
        } else if ("raw:fatiha".equals(src)) {
            PcmAudioEngine.playRawMp3(this, R.raw.fatiha, vol, cb);
        } else {
            boolean isLive = src.startsWith("live:");
            String url = isLive ? src.substring(5) : src;
            PcmAudioEngine.playUrlMp3(this, url, isLive, cb);
        }
    }
}
