package sa.urtv.tv7;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.service.dreams.DreamService;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class UrTvDreamService extends DreamService {

    private ImageView dreamBg;
    private TextView tvClock;
    private TextView tvSub;
    private int idx = 0;
    private final int[] bgs = {R.drawable.bg_alula, R.drawable.bg_saudi1, R.drawable.bg_saudi2, R.drawable.bg_saudi3};

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (tvClock != null) {
                boolean use24 = Prefs.is24h(UrTvDreamService.this);
                SimpleDateFormat tf = new SimpleDateFormat(use24 ? "HH:mm" : "hh:mm a", new Locale("ar"));
                tvClock.setText(tf.format(new Date()));
            }
            if (tvSub != null) {
                PrayerCalculator.PrayerInfo info = PrayerCalculator.calculateToday(UrTvDreamService.this);
                AdhkarRelaxActivity.Dhikr d = AdhkarRelaxActivity.getDhikrAt(idx);
                tvSub.setText("🌿 " + d.text + "\n" + SaudiCities.current(UrTvDreamService.this).nameAr + "  •  " + info.nextLine);
            }
            if (dreamBg != null) {
                java.util.List<File> custom = PhoneRemoteServer.sortedWallpapers(UrTvDreamService.this);
                int src = Prefs.getWallSource(UrTvDreamService.this);
                if (!custom.isEmpty() && src != 1) {
                    int tot = (src == 2) ? custom.size() : bgs.length + custom.size();
                    idx = (idx + 1) % tot;
                    if (src == 2 || idx >= bgs.length) {
                        File f = custom.get(src == 2 ? idx : (idx - bgs.length));
                        Bitmap bmp = PhoneRemoteServer.decodeScaledBitmap(f.getAbsolutePath(), 1280);
                        if (bmp != null) dreamBg.setImageBitmap(bmp);
                        else dreamBg.setImageResource(bgs[0]);
                    } else {
                        dreamBg.setImageResource(bgs[idx]);
                    }
                } else {
                    idx = (idx + 1) % bgs.length;
                    dreamBg.setImageResource(bgs[idx]);
                }
            }
            handler.postDelayed(this, Math.max(10, Prefs.getWallIntervalSec(UrTvDreamService.this)) * 1000L);
        }
    };

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        setContentView(R.layout.dream_saver);
        dreamBg = findViewById(R.id.dreamBg);
        tvClock = findViewById(R.id.dreamClock);
        tvSub = findViewById(R.id.dreamSubtitle);
        handler.post(tick);
    }

    @Override
    public void onDetachedFromWindow() {
        handler.removeCallbacks(tick);
        super.onDetachedFromWindow();
    }
}
