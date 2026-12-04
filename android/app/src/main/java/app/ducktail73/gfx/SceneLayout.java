package app.ducktail73.gfx;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** layout.properties of one scene/aspect, written by src/android/assets.js. */
final class SceneLayout {
    private final Properties p = new Properties();
    private final String variant;

    private SceneLayout(String variant) {
        this.variant = variant;
    }

    static SceneLayout read(Res res, String dir, String variant) throws IOException {
        SceneLayout l = new SceneLayout(variant == null ? "" : variant);
        InputStream in = res.open(dir + "layout.properties");
        try {
            l.p.load(in);
        } finally {
            in.close();
        }
        return l;
    }

    boolean has(String key) {
        return p.getProperty(key) != null;
    }

    /** String value with {v} replaced by the variant (body-accent, e.g. "weiss-rot"). */
    String s(String key) {
        String v = p.getProperty(key);
        if (v == null) throw new IllegalArgumentException("layout: missing " + key);
        return v.replace("{v}", variant);
    }

    float f(String key) {
        return Float.parseFloat(s(key));
    }

    int i(String key) {
        return Math.round(f(key));
    }
}
