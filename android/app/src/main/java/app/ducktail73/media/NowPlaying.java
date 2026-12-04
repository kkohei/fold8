package app.ducktail73.media;

import android.app.PendingIntent;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.os.SystemClock;

import java.util.ArrayList;

/**
 * What is playing right now, as seen through the active media sessions. Filled in by
 * {@link MediaListenerService} on the main thread; read by the widget and the wallpaper.
 */
public final class NowPlaying {
    public interface Listener {
        /** Called on the main thread after any change (track, play state, position jump). */
        void onNowPlayingChanged(boolean trackChanged);
    }

    private static final NowPlaying INSTANCE = new NowPlaying();

    public static NowPlaying get() {
        return INSTANCE;
    }

    private final ArrayList<Listener> listeners = new ArrayList<>();

    private MediaController controller;
    private boolean connected;
    private String pkg = "";
    private String label = "";
    private String title = "";
    private String artist = "";
    private long duration = -1;
    private long position = -1;
    private long updateTime;
    private float speed = 1f;
    private int state = PlaybackState.STATE_NONE;
    private PendingIntent sessionActivity;

    private NowPlaying() {
    }

    // ---------------------------------------------------------------------------------------------
    // Reading
    // ---------------------------------------------------------------------------------------------

    public synchronized MediaController controller() {
        return controller;
    }

    /** The notification listener is bound, so media sessions are visible. */
    public synchronized boolean isConnected() {
        return connected;
    }

    public synchronized boolean hasSession() {
        return controller != null;
    }

    public synchronized boolean isPlaying() {
        return controller != null && isActive(state);
    }

    public synchronized String packageName() {
        return pkg;
    }

    public synchronized String label() {
        return label;
    }

    public synchronized String title() {
        return title;
    }

    public synchronized String artist() {
        return artist;
    }

    public synchronized PendingIntent sessionActivity() {
        return sessionActivity;
    }

    /** Identity of the current track. */
    public synchronized String trackKey() {
        return pkg + "|" + title + "|" + artist + "|" + duration;
    }

    /** Playback position in ms, extrapolated while playing; -1 when unknown. */
    public synchronized long positionMs() {
        if (position < 0) return -1;
        long p = position;
        if (state == PlaybackState.STATE_PLAYING) {
            p += (long) ((SystemClock.elapsedRealtime() - updateTime) * speed);
        }
        if (p < 0) p = 0;
        if (duration > 0 && p > duration) p = duration;
        return p;
    }

    /** 0..1, or -1 when the track has no known length (live streams). */
    public synchronized float progress() {
        if (duration <= 0) return -1f;
        long p = positionMs();
        return p < 0 ? -1f : Math.min(1f, p / (float) duration);
    }

    static boolean isActive(int s) {
        switch (s) {
            case PlaybackState.STATE_PLAYING:
            case PlaybackState.STATE_BUFFERING:
            case PlaybackState.STATE_CONNECTING:
            case PlaybackState.STATE_FAST_FORWARDING:
            case PlaybackState.STATE_REWINDING:
            case PlaybackState.STATE_SKIPPING_TO_NEXT:
            case PlaybackState.STATE_SKIPPING_TO_PREVIOUS:
            case PlaybackState.STATE_SKIPPING_TO_QUEUE_ITEM:
                return true;
            default:
                return false;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Listeners (main thread)
    // ---------------------------------------------------------------------------------------------

    public void addListener(Listener l) {
        synchronized (listeners) {
            if (!listeners.contains(l)) listeners.add(l);
        }
    }

    public void removeListener(Listener l) {
        synchronized (listeners) {
            listeners.remove(l);
        }
    }

    private void dispatch(boolean trackChanged) {
        Listener[] ls;
        synchronized (listeners) {
            ls = listeners.toArray(new Listener[0]);
        }
        for (Listener l : ls) l.onNowPlayingChanged(trackChanged);
    }

    // ---------------------------------------------------------------------------------------------
    // Writing (MediaListenerService, main thread)
    // ---------------------------------------------------------------------------------------------

    void setConnected(boolean on) {
        synchronized (this) {
            if (connected == on) return;
            connected = on;
            if (!on) clear();
        }
        dispatch(true);
    }

    /** Takes the state of the chosen session (or none). Returns true when anything changed. */
    boolean set(MediaController c, String appLabel) {
        boolean changed, trackChanged;
        synchronized (this) {
            if (c == null) {
                changed = controller != null;
                trackChanged = changed;
                clear();
            } else {
                MediaMetadata md = c.getMetadata();
                PlaybackState ps = c.getPlaybackState();
                String t = md == null ? "" : first(md.getString(MediaMetadata.METADATA_KEY_TITLE),
                        md.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE));
                String a = md == null ? "" : first(md.getString(MediaMetadata.METADATA_KEY_ARTIST),
                        md.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST),
                        md.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE),
                        md.getString(MediaMetadata.METADATA_KEY_ALBUM));
                long d = md == null ? -1 : md.getLong(MediaMetadata.METADATA_KEY_DURATION);
                if (d <= 0) d = -1;
                int st = ps == null ? PlaybackState.STATE_NONE : ps.getState();
                long pos = ps == null ? -1 : ps.getPosition();
                if (pos == PlaybackState.PLAYBACK_POSITION_UNKNOWN) pos = -1;
                long upd = ps == null ? SystemClock.elapsedRealtime() : ps.getLastPositionUpdateTime();
                float sp = ps == null ? 1f : ps.getPlaybackSpeed();
                if (sp == 0f && st == PlaybackState.STATE_PLAYING) sp = 1f;
                String p = c.getPackageName();
                String l = appLabel == null ? "" : appLabel;
                trackChanged = !p.equals(pkg) || !t.equals(title) || !a.equals(artist) || d != duration;
                boolean posJump = Math.abs(extrapolate(pos, upd, sp, st) - positionMs()) > 1500;
                changed = trackChanged || st != state || !l.equals(label) || posJump || controller == null
                        || !c.getSessionToken().equals(controller.getSessionToken());
                controller = c;
                pkg = p;
                label = l;
                title = t;
                artist = a;
                duration = d;
                position = pos;
                updateTime = upd;
                speed = sp;
                state = st;
                sessionActivity = c.getSessionActivity();
            }
        }
        if (changed) dispatch(trackChanged);
        return changed;
    }

    private long extrapolate(long pos, long upd, float sp, int st) {
        if (pos < 0) return -1;
        if (st != PlaybackState.STATE_PLAYING) return pos;
        return pos + (long) ((SystemClock.elapsedRealtime() - upd) * sp);
    }

    private void clear() {
        controller = null;
        pkg = "";
        label = "";
        title = "";
        artist = "";
        duration = -1;
        position = -1;
        state = PlaybackState.STATE_NONE;
        sessionActivity = null;
    }

    private static String first(String... values) {
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) return v.trim();
        }
        return "";
    }
}
