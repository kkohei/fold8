package app.ducktail73.media;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.service.notification.NotificationListenerService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import app.ducktail73.widget.RadioUpdater;

/**
 * Notification access is only used to see the active media sessions (title, artist, play state,
 * position) and to send play/pause/skip to them. Notifications themselves are ignored.
 */
public class MediaListenerService extends NotificationListenerService {
    private static final String VOLUME_CHANGED = "android.media.VOLUME_CHANGED_ACTION";
    private static final String EXTRA_STREAM = "android.media.EXTRA_VOLUME_STREAM_TYPE";

    private final Handler main = new Handler(Looper.getMainLooper());
    private final ArrayList<MediaController> watched = new ArrayList<>();
    private final HashMap<String, String> labels = new HashMap<>();
    private MediaSessionManager sessionManager;
    private boolean receiverOn;

    private final MediaController.Callback callback = new MediaController.Callback() {
        @Override
        public void onPlaybackStateChanged(PlaybackState state) {
            repick();
        }

        @Override
        public void onMetadataChanged(MediaMetadata metadata) {
            repick();
        }

        @Override
        public void onSessionDestroyed() {
            refresh();
        }
    };

    private final MediaSessionManager.OnActiveSessionsChangedListener sessions =
            new MediaSessionManager.OnActiveSessionsChangedListener() {
                @Override
                public void onActiveSessionsChanged(List<MediaController> controllers) {
                    watch(controllers);
                }
            };

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context c, Intent i) {
            String a = i.getAction();
            if (Intent.ACTION_SCREEN_ON.equals(a) || Intent.ACTION_USER_PRESENT.equals(a)) {
                RadioUpdater.setScreenOn(c, true);
            } else if (Intent.ACTION_SCREEN_OFF.equals(a)) {
                RadioUpdater.setScreenOn(c, false);
            } else if (VOLUME_CHANGED.equals(a)) {
                if (i.getIntExtra(EXTRA_STREAM, -1) == AudioManager.STREAM_MUSIC) RadioUpdater.requestUpdate(c, false);
            }
        }
    };

    private ComponentName me() {
        return new ComponentName(this, MediaListenerService.class);
    }

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        sessionManager = (MediaSessionManager) getSystemService(Context.MEDIA_SESSION_SERVICE);
        try {
            sessionManager.addOnActiveSessionsChangedListener(sessions, me(), main);
            watch(sessionManager.getActiveSessions(me()));
        } catch (SecurityException e) {
            watch(null);
        }
        if (!receiverOn) {
            IntentFilter f = new IntentFilter();
            f.addAction(Intent.ACTION_SCREEN_ON);
            f.addAction(Intent.ACTION_SCREEN_OFF);
            f.addAction(Intent.ACTION_USER_PRESENT);
            f.addAction(VOLUME_CHANGED);
            registerReceiver(receiver, f, Context.RECEIVER_NOT_EXPORTED);
            receiverOn = true;
        }
        NowPlaying.get().setConnected(true);
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        RadioUpdater.setScreenOn(this, pm == null || pm.isInteractive());
        RadioUpdater.requestUpdate(this, true);
    }

    @Override
    public void onListenerDisconnected() {
        super.onListenerDisconnected();
        teardown();
        NowPlaying.get().setConnected(false);
        RadioUpdater.requestUpdate(this, true);
        try {
            requestRebind(me());
        } catch (RuntimeException ignored) {
            // Access was revoked; nothing to rebind.
        }
    }

    @Override
    public void onDestroy() {
        teardown();
        NowPlaying.get().setConnected(false);
        super.onDestroy();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // Fold/unfold or rotation: widget sizes and density may have changed.
        RadioUpdater.requestUpdate(this, false);
    }

    private void teardown() {
        if (sessionManager != null) {
            try {
                sessionManager.removeOnActiveSessionsChangedListener(sessions);
            } catch (RuntimeException ignored) {
            }
        }
        for (MediaController c : watched) c.unregisterCallback(callback);
        watched.clear();
        if (receiverOn) {
            try {
                unregisterReceiver(receiver);
            } catch (RuntimeException ignored) {
            }
            receiverOn = false;
        }
    }

    private void refresh() {
        if (sessionManager == null) return;
        try {
            watch(sessionManager.getActiveSessions(me()));
        } catch (SecurityException e) {
            watch(null);
        }
    }

    private void watch(List<MediaController> list) {
        for (MediaController c : watched) c.unregisterCallback(callback);
        watched.clear();
        if (list != null) {
            for (MediaController c : list) {
                if (getPackageName().equals(c.getPackageName())) continue;
                c.registerCallback(callback, main);
                watched.add(c);
            }
        }
        repick();
    }

    /** Prefer a session that is playing; else keep the current one; else the most recent. */
    private void repick() {
        MediaController best = null;
        for (MediaController c : watched) {
            PlaybackState ps = c.getPlaybackState();
            if (ps != null && NowPlaying.isActive(ps.getState())) {
                best = c;
                break;
            }
        }
        MediaController cur = NowPlaying.get().controller();
        if (best == null && cur != null) {
            for (MediaController c : watched) {
                if (c.getSessionToken().equals(cur.getSessionToken())) {
                    best = c;
                    break;
                }
            }
        }
        if (best == null && !watched.isEmpty()) best = watched.get(0);
        NowPlaying.get().set(best, best == null ? "" : label(best.getPackageName()));
        RadioUpdater.requestUpdate(this, false);
    }

    private String label(String pkg) {
        String l = labels.get(pkg);
        if (l != null) return l;
        try {
            PackageManager pm = getPackageManager();
            ApplicationInfo ai = pm.getApplicationInfo(pkg, 0);
            l = String.valueOf(pm.getApplicationLabel(ai));
        } catch (PackageManager.NameNotFoundException e) {
            l = "";
        }
        labels.put(pkg, l);
        return l;
    }
}
