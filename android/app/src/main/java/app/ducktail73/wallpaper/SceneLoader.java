package app.ducktail73.wallpaper;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.ducktail73.AssetRes;
import app.ducktail73.gfx.Scene;

/** Loads scenes off the main thread; engines showing the same scene share its bitmaps. */
public final class SceneLoader {
    public interface Callback {
        /** Main thread. scene is null if loading failed. */
        void onSceneLoaded(String key, Scene scene);
    }

    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();
    private static final HashMap<String, WeakReference<Scene>> CACHE = new HashMap<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private SceneLoader() {
    }

    public static String key(String kind, String aspect, String variant) {
        boolean painted = "fuchs".equals(kind) || "stripe".equals(kind);
        return kind + "/" + aspect + (painted ? "/" + variant : "");
    }

    public static void load(Context context, final String kind, final String aspect, final String variant, final Callback cb) {
        final Context app = context.getApplicationContext();
        final String key = key(kind, aspect, variant);
        synchronized (CACHE) {
            WeakReference<Scene> ref = CACHE.get(key);
            final Scene cached = ref == null ? null : ref.get();
            if (cached != null) {
                MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        cb.onSceneLoaded(key, cached);
                    }
                });
                return;
            }
        }
        EXEC.execute(new Runnable() {
            @Override
            public void run() {
                Scene s = null;
                try {
                    s = Scene.load(AssetRes.get(app), kind, aspect, variant);
                } catch (IOException | RuntimeException | OutOfMemoryError e) {
                    Log.w("Ducktail73", "scene " + key + " failed", e);
                }
                if (s != null) {
                    synchronized (CACHE) {
                        CACHE.put(key, new WeakReference<>(s));
                    }
                }
                final Scene loaded = s;
                MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        cb.onSceneLoaded(key, loaded);
                    }
                });
            }
        });
    }
}
