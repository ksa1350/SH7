package sa.urtv.tv7;

import android.content.Context;

public class AdhanPlayer {

    public static synchronized void playAdhan(Context ctx) {
        int voice = Prefs.getAdhanVoice(ctx) % 3;
        int resId = R.raw.adhan;
        if (voice == 1) resId = R.raw.adhan_nayf;
        else if (voice == 2) resId = R.raw.adhan_qatami;
        int vol = Prefs.getAdhanVolume(ctx);
        PcmAudioEngine.playRawMp3(ctx, resId, vol, null);
    }

    public static synchronized void playIqama(Context ctx) {
        int vol = Prefs.getAdhanVolume(ctx);
        PcmAudioEngine.playRawMp3(ctx, R.raw.iqama, vol, null);
    }

    public static synchronized void stop() {
        PcmAudioEngine.stop();
    }

    public static boolean isPlaying() {
        return PcmAudioEngine.isPlaying();
    }
}
