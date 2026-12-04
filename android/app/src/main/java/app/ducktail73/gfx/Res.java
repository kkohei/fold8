package app.ducktail73.gfx;

import android.graphics.Bitmap;
import android.graphics.Typeface;

import java.io.IOException;
import java.io.InputStream;

/**
 * Asset access for the drawing code. The app implements it on top of AssetManager; the JVM
 * preview tool implements it on top of the files in android/app/src/main/assets.
 */
public interface Res {
    InputStream open(String path) throws IOException;

    /** Decoded bitmap, or null when the asset does not exist. Small sprites may be cached. */
    Bitmap bitmap(String path);

    /** Typeface from assets/fonts/. */
    Typeface font(String file);
}
