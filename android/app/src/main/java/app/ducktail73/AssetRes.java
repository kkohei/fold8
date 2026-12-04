package app.ducktail73;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;

import app.ducktail73.gfx.Res;

/** Assets for the drawing code. Small widget sprites are cached; scene bitmaps are not. */
public final class AssetRes implements Res {
    private static AssetRes instance;

    private final AssetManager assets;
    private final HashMap<String, Bitmap> sprites = new HashMap<>();
    private final HashMap<String, Typeface> fonts = new HashMap<>();

    private AssetRes(Context c) {
        assets = c.getAssets();
    }

    public static synchronized AssetRes get(Context c) {
        if (instance == null) instance = new AssetRes(c.getApplicationContext());
        return instance;
    }

    @Override
    public InputStream open(String path) throws IOException {
        return assets.open(path);
    }

    @Override
    public Bitmap bitmap(String path) {
        boolean cache = path.startsWith("radio/");
        if (cache) {
            synchronized (sprites) {
                Bitmap b = sprites.get(path);
                if (b != null) return b;
            }
        }
        Bitmap b = decode(path);
        if (cache && b != null) {
            synchronized (sprites) {
                sprites.put(path, b);
            }
        }
        return b;
    }

    private Bitmap decode(String path) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inPreferredConfig = Bitmap.Config.ARGB_8888;
        o.inScaled = false;
        InputStream in = null;
        try {
            in = assets.open(path);
            return BitmapFactory.decodeStream(in, null, o);
        } catch (IOException e) {
            return null;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    @Override
    public Typeface font(String file) {
        synchronized (fonts) {
            Typeface t = fonts.get(file);
            if (t == null) {
                try {
                    t = Typeface.createFromAsset(assets, "fonts/" + file);
                } catch (RuntimeException e) {
                    t = Typeface.DEFAULT;
                }
                fonts.put(file, t);
            }
            return t;
        }
    }
}
