package app.ducktail73.widget;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.media.session.MediaController;
import android.os.SystemClock;
import android.view.KeyEvent;

import app.ducktail73.media.NowPlaying;

/** Piano keys and knobs. Not exported: only the widget's own PendingIntents reach it. */
public class RadioActionReceiver extends BroadcastReceiver {
    public static final String PREV = "app.ducktail73.action.PREV";
    public static final String PLAY = "app.ducktail73.action.PLAY_PAUSE";
    public static final String NEXT = "app.ducktail73.action.NEXT";
    public static final String VOL_DOWN = "app.ducktail73.action.VOL_DOWN";
    public static final String VOL_UP = "app.ducktail73.action.VOL_UP";

    @Override
    public void onReceive(Context context, Intent intent) {
        String a = intent.getAction();
        if (a == null) return;
        AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (VOL_UP.equals(a) || VOL_DOWN.equals(a)) {
            if (am != null) {
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC,
                        VOL_UP.equals(a) ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI);
            }
            RadioUpdater.requestUpdate(context, false);
            return;
        }
        NowPlaying np = NowPlaying.get();
        MediaController mc = np.controller();
        if (mc != null) {
            MediaController.TransportControls tc = mc.getTransportControls();
            if (PREV.equals(a)) tc.skipToPrevious();
            else if (NEXT.equals(a)) tc.skipToNext();
            else if (np.isPlaying()) tc.pause();
            else tc.play();
        } else if (am != null) {
            // No session visible (no notification access yet): the system routes media keys to
            // the most recent player.
            int code = PREV.equals(a) ? KeyEvent.KEYCODE_MEDIA_PREVIOUS
                    : NEXT.equals(a) ? KeyEvent.KEYCODE_MEDIA_NEXT : KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE;
            long now = SystemClock.uptimeMillis();
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, code, 0));
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, code, 0));
        }
        RadioUpdater.requestUpdate(context, false);
    }
}
