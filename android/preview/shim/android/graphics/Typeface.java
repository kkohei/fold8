package android.graphics;

import java.awt.Font;
import java.io.File;

public class Typeface {
    public static final Typeface DEFAULT = new Typeface(new Font("SansSerif", Font.PLAIN, 1));

    public final Font font;

    private Typeface(Font font) {
        this.font = font;
    }

    public static Typeface createFromFile(String path) {
        try {
            return new Typeface(Font.createFont(Font.TRUETYPE_FONT, new File(path)));
        } catch (Exception e) {
            throw new RuntimeException("font " + path, e);
        }
    }
}
