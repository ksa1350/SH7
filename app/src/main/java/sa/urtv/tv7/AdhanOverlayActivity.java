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
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AdhanOverlayActivity extends AppCompatActivity {

    public static final String EXTRA_PRAYER = "prayer_name";
    public static final String EXTRA_RAMADAN_IFTAR = "ramadan_iftar";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView tvClock;
    private final Runnable checkPlaying = new Runnable() {
        @Override
        public void run() {
            if (tvClock != null) {
                boolean u24 = Prefs.is24h(AdhanOverlayActivity.this);
                tvClock.setText(new SimpleDateFormat(u24 ? "HH:mm" : "hh:mm a", new Locale("ar")).format(new Date()));
            }
            if (!AdhanPlayer.isPlaying()) {
                finish();
                return;
            }
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setVolumeControlStream(android.media.AudioManager.STREAM_MUSIC);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);

        String prayerName = getIntent().getStringExtra(EXTRA_PRAYER);
        if (prayerName == null || prayerName.trim().isEmpty()) prayerName = "الصلاة";
        boolean isIftar = getIntent().getBooleanExtra(EXTRA_RAMADAN_IFTAR, false);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF04060B);

        // 1. Blurred atmospheric wallpaper background (fast hardware-safe downscale blur!)
        ImageView ivBg = new ImageView(this);
        ivBg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Bitmap blurred = makeBlurredWallpaper();
        if (blurred != null) ivBg.setImageBitmap(blurred);
        else ivBg.setImageResource(R.drawable.bg_alula);
        root.addView(ivBg, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        // 2. Frosted dark-gold radial/vertical veil
        View veil = new View(this);
        GradientDrawable veilBg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xC805070D, 0xB8080C16, 0xE604060A});
        veil.setBackground(veilBg);
        root.addView(veil, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        // 3. Center glassmorphic mosque card
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setGravity(Gravity.CENTER);
        outer.setPadding(dp(48), dp(32), dp(48), dp(32));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(56), dp(36), dp(56), dp(36));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(0xCC070A12);
        cardBg.setStroke(dp(2), 0x88FBBF24);
        cardBg.setCornerRadius(dp(30));
        card.setBackground(cardBg);

        // Mosque emblem badge
        TextView tvMosque = new TextView(this);
        tvMosque.setText("🕌");
        tvMosque.setTextSize(74f);
        tvMosque.setGravity(Gravity.CENTER);
        GradientDrawable iconHalo = new GradientDrawable();
        iconHalo.setShape(GradientDrawable.OVAL);
        iconHalo.setColor(0x28FBBF24);
        iconHalo.setStroke(dp(2), 0x66FBBF24);
        tvMosque.setBackground(iconHalo);
        tvMosque.setPadding(dp(26), dp(14), dp(26), dp(14));
        card.addView(tvMosque);

        // Main Adhan Title
        TextView tvTitle = new TextView(this);
        tvTitle.setText(isIftar
                ? "🌙  حان الآن أذان المغرب والإفطار"
                : ("حان الآن موعد أذان " + prayerName));
        tvTitle.setTextColor(0xFFFBBF24);
        tvTitle.setTextSize(34f);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvTitle.setGravity(Gravity.CENTER);
        tvTitle.setShadowLayer(8f, 0f, 2f, 0xAA000000);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(20);
        card.addView(tvTitle, tlp);

        // City + Hijri Date + Clock
        String city = SaudiCities.current(this).nameAr;
        String hijri = HijriDate.todayArabic();
        TextView tvSub = new TextView(this);
        tvSub.setText("بتوقيت " + city + (hijri.isEmpty() ? "" : "   •   " + hijri));
        tvSub.setTextColor(0xFFCBD5E1);
        tvSub.setTextSize(18f);
        tvSub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(8);
        card.addView(tvSub, slp);

        tvClock = new TextView(this);
        boolean u24 = Prefs.is24h(this);
        tvClock.setText(new SimpleDateFormat(u24 ? "HH:mm" : "hh:mm a", new Locale("ar")).format(new Date()));
        tvClock.setTextColor(0xFFF8FAFC);
        tvClock.setTextSize(46f);
        tvClock.setTypeface(Typeface.DEFAULT_BOLD);
        tvClock.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(10);
        card.addView(tvClock, clp);

        // Prominent Stop Adhan Button
        Button btnStop = new Button(this);
        btnStop.setText("⏹   إيقاف الأذان والعودة");
        btnStop.setTextColor(Color.WHITE);
        btnStop.setTextSize(18f);
        btnStop.setTypeface(Typeface.DEFAULT_BOLD);
        btnStop.setFocusable(true);
        btnStop.setPadding(dp(36), dp(14), dp(36), dp(14));

        StateListDrawable sld = new StateListDrawable();
        GradientDrawable foc = new GradientDrawable();
        foc.setColor(0xFFDC2626);
        foc.setStroke(dp(3), 0xFFFBBF24);
        foc.setCornerRadius(dp(20));
        GradientDrawable nor = new GradientDrawable();
        nor.setColor(0xCC991B1B);
        nor.setStroke(dp(1), 0x66FCA5A5);
        nor.setCornerRadius(dp(20));
        sld.addState(new int[]{android.R.attr.state_focused}, foc);
        sld.addState(new int[]{}, nor);
        btnStop.setBackground(sld);
        btnStop.setOnClickListener(v -> stopAndExit());

        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(24);
        card.addView(btnStop, blp);

        outer.addView(card, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        root.addView(outer, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        setContentView(root);
        btnStop.requestFocus();
    }

    private Bitmap makeBlurredWallpaper() {
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = 16; // Tiny downscale creates a natural silky smooth blur when scaled up!
            Bitmap small = BitmapFactory.decodeResource(getResources(), R.drawable.bg_alula, opts);
            if (small == null) return null;
            Bitmap blurred = Bitmap.createScaledBitmap(small, 64, 36, true);
            if (blurred != small) small.recycle();
            return blurred;
        } catch (Throwable t) {
            return null;
        }
    }

    private void stopAndExit() {
        AdhanPlayer.stop();
        finish();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_ESCAPE) {
            stopAndExit();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.removeCallbacks(checkPlaying);
        handler.postDelayed(checkPlaying, 2000);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(checkPlaying);
        super.onPause();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
