package app.ducktail73.gfx;

/** Everything the car-stereo face shows. Built by the widget updater from NowPlaying. */
public final class RadioState {
    /** No access to media sessions (notification access not granted). */
    public static final int OFF = 0;
    /** Access granted, nothing playing. */
    public static final int STANDBY = 1;
    public static final int PAUSED = 2;
    public static final int PLAYING = 3;

    public int mode = STANDBY;
    public String title = "";
    public String artist = "";
    /** Label of the app that owns the session, e.g. "Spotify". */
    public String source = "";
    /** Playback position 0..1, or a negative value when the track has no known length. */
    public float progress = -1f;
    /** Music stream volume 0..1 (left knob). */
    public float volume = 0.5f;
    /** Stable per track: angle of the tuning knob and stand-in needle position for live streams. */
    public int seed;
    /** Dial lamp colour: false = warm amber, true = phosphor green. */
    public boolean phosphor;

    /** Dial backlight 0..1. */
    public float light() {
        switch (mode) {
            case PLAYING: return 1f;
            case PAUSED: return 0.62f;
            case STANDBY: return 0.34f;
            default: return 0f;
        }
    }

    /** Where the dial needle rests: playback position, or a "station" picked from the seed. */
    public float needle() {
        if (progress >= 0f) return Math.min(1f, progress);
        return 0.12f + ((seed >>> 4) % 1000) / 1000f * 0.76f;
    }

    /** Identity of the bitmap (everything except the needle position, which is an overlay). */
    public String key() {
        return mode + "|" + title + "|" + artist + "|" + source + "|" + Math.round(volume * 32f) + "|" + seed + "|" + phosphor;
    }

    public static int seedOf(String s) {
        int h = 0x2F5C93;
        for (int i = 0; i < s.length(); i++) h = h * 31 + s.charAt(i);
        h ^= h >>> 13;
        h *= 0x5BD1E995;
        h ^= h >>> 15;
        return h & 0x7FFFFFFF;
    }
}
