package app.ducktail73.preview;

import android.graphics.Bitmap;
import android.graphics.Typeface;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;

import javax.imageio.ImageIO;

import app.ducktail73.gfx.Res;

/** Res backed by android/app/src/main/assets on disk. */
final class FileRes implements Res {
    private final File root;
    private final HashMap<String, Bitmap> bitmaps = new HashMap<>();
    private final HashMap<String, Typeface> fonts = new HashMap<>();

    FileRes(File root) {
        this.root = root;
    }

    @Override
    public InputStream open(String path) throws IOException {
        return new FileInputStream(new File(root, path));
    }

    @Override
    public synchronized Bitmap bitmap(String path) {
        Bitmap b = bitmaps.get(path);
        if (b != null) return b;
        File f = new File(root, path);
        if (!f.exists()) return null;
        try {
            b = Bitmap.wrap(ImageIO.read(f));
        } catch (IOException e) {
            throw new RuntimeException(path, e);
        }
        bitmaps.put(path, b);
        return b;
    }

    @Override
    public synchronized Typeface font(String file) {
        Typeface t = fonts.get(file);
        if (t == null) {
            t = Typeface.createFromFile(new File(root, "fonts/" + file).getPath());
            fonts.put(file, t);
        }
        return t;
    }
}
