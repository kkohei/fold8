package app.ducktail73;

import android.content.Context;
import android.content.SharedPreferences;

/** Settings shared by the wallpaper, the widget and the settings screen. */
public final class Prefs {
    public static final String FILE = "ducktail73";
    public static final String SCENE = "scene";           // drehzahl | instrumente | fuchs | stripe
    public static final String BODY = "body";             // weiss | schwarz
    public static final String ACCENT = "accent";         // rot | blau | gruen
    public static final String MUSIC_MOTION = "music_motion";
    public static final String IGNITION = "ignition";
    public static final String SMOOTH = "smooth";         // true = 60 fps, false = 30 fps
    public static final String PHOSPHOR = "phosphor";     // widget dial lamp: green instead of amber

    private Prefs() {
    }

    public static SharedPreferences get(Context c) {
        return c.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static String scene(SharedPreferences p) {
        return p.getString(SCENE, "drehzahl");
    }

    public static String variant(SharedPreferences p) {
        return p.getString(BODY, "weiss") + "-" + p.getString(ACCENT, "rot");
    }

    public static boolean musicMotion(SharedPreferences p) {
        return p.getBoolean(MUSIC_MOTION, true);
    }

    public static boolean ignition(SharedPreferences p) {
        return p.getBoolean(IGNITION, true);
    }

    public static boolean smooth(SharedPreferences p) {
        return p.getBoolean(SMOOTH, true);
    }

    public static boolean phosphor(SharedPreferences p) {
        return p.getBoolean(PHOSPHOR, false);
    }
}
