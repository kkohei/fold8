package app.ducktail73.wallpaper;

import android.app.WallpaperColors;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.service.wallpaper.WallpaperService;
import android.view.Choreographer;
import android.view.SurfaceHolder;

import app.ducktail73.Prefs;
import app.ducktail73.gfx.Motion;
import app.ducktail73.gfx.Scene;
import app.ducktail73.media.NowPlaying;

/**
 * DUCKTAIL '73 live wallpaper. Draws only while something moves: the gauge sweep when the screen
 * comes on, and the drive while music plays. Otherwise it renders one frame and sleeps.
 */
public class DucktailWallpaperService extends WallpaperService {
    @Override
    public Engine onCreateEngine() {
        return new DucktailEngine();
    }

    final class DucktailEngine extends Engine implements Choreographer.FrameCallback,
            NowPlaying.Listener, SharedPreferences.OnSharedPreferenceChangeListener, SceneLoader.Callback {
        private final Handler main = new Handler(Looper.getMainLooper());
        private final Motion motion = new Motion(System.nanoTime());
        private final Matrix crop = new Matrix();
        private SharedPreferences prefs;
        private Scene scene;
        private String sceneKey = "";
        private String loadingKey;
        private WallpaperColors colors;
        private int surfaceW, surfaceH;
        private boolean surfaceValid, destroyed, frameScheduled, receiverOn;
        private boolean screenWasOff = true;
        private boolean musicMotion, ignitionOn, smooth, powerSave;
        private boolean fallbackPlaying;
        private long lastFrame, lastDraw;
        private boolean demo;
        private float demoT;

        private final BroadcastReceiver screen = new BroadcastReceiver() {
            @Override
            public void onReceive(Context c, Intent i) {
                if (Intent.ACTION_SCREEN_OFF.equals(i.getAction())) {
                    screenWasOff = true;
                    motion.engineOff();
                } else if (PowerManager.ACTION_POWER_SAVE_MODE_CHANGED.equals(i.getAction())) {
                    readPowerSave();
                }
            }
        };

        /** Without notification access, AudioManager still says whether any music is playing. */
        private final Runnable musicPoll = new Runnable() {
            @Override
            public void run() {
                if (!shown() || NowPlaying.get().isConnected()) return;
                AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
                fallbackPlaying = am != null && am.isMusicActive();
                syncMusic();
                kick();
                main.postDelayed(this, 2000);
            }
        };

        @Override
        public void onCreate(SurfaceHolder holder) {
            super.onCreate(holder);
            setTouchEventsEnabled(false);
            setOffsetNotificationsEnabled(false);
            demo = isPreview();
            prefs = Prefs.get(DucktailWallpaperService.this);
            readPrefs();
            readPowerSave();
            prefs.registerOnSharedPreferenceChangeListener(this);
            NowPlaying.get().addListener(this);
            IntentFilter f = new IntentFilter(Intent.ACTION_SCREEN_OFF);
            f.addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED);
            registerReceiver(screen, f, Context.RECEIVER_NOT_EXPORTED);
            receiverOn = true;
        }

        @Override
        public void onDestroy() {
            destroyed = true;
            stopFrames();
            main.removeCallbacksAndMessages(null);
            NowPlaying.get().removeListener(this);
            if (prefs != null) prefs.unregisterOnSharedPreferenceChangeListener(this);
            if (receiverOn) {
                try {
                    unregisterReceiver(screen);
                } catch (RuntimeException ignored) {
                }
                receiverOn = false;
            }
            super.onDestroy();
        }

        @Override
        public void onSurfaceCreated(SurfaceHolder holder) {
            super.onSurfaceCreated(holder);
            surfaceValid = true;
        }

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            surfaceValid = true;
            surfaceW = width;
            surfaceH = height;
            ensureScene();
            updateCrop();
            drawNow();
            kick(); // a surface recreated while visible gets no new onVisibilityChanged(true)
        }

        @Override
        public void onSurfaceRedrawNeeded(SurfaceHolder holder) {
            super.onSurfaceRedrawNeeded(holder);
            drawNow();
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            surfaceValid = false;
            stopFrames();
            super.onSurfaceDestroyed(holder);
        }

        /** Visible (as the framework reports it), with a live surface, and not destroyed. */
        private boolean shown() {
            return !destroyed && surfaceValid && isVisible();
        }

        @Override
        public void onVisibilityChanged(boolean v) {
            if (destroyed) return;
            if (v) {
                if (screenWasOff || !motion.isEngineOn()) {
                    if (ignitionOn || demo) motion.ignition();
                    else motion.engineOnQuiet();
                    demoT = 0f;
                }
                screenWasOff = false;
                readPowerSave();
                syncMusic();
                kick();
                main.removeCallbacks(musicPoll);
                if (!NowPlaying.get().isConnected() && !demo) main.post(musicPoll);
            } else {
                stopFrames();
                main.removeCallbacks(musicPoll);
            }
        }

        @Override
        public WallpaperColors onComputeColors() {
            return colors;
        }

        // -----------------------------------------------------------------------------------------

        @Override
        public void onNowPlayingChanged(boolean trackChanged) {
            syncMusic();
            kick();
        }

        @Override
        public void onSharedPreferenceChanged(SharedPreferences p, String key) {
            readPrefs();
            ensureScene();
            syncMusic();
            kick();
        }

        private void readPrefs() {
            musicMotion = Prefs.musicMotion(prefs);
            ignitionOn = Prefs.ignition(prefs);
            smooth = Prefs.smooth(prefs);
        }

        private void readPowerSave() {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            powerSave = pm != null && pm.isPowerSaveMode();
        }

        private void syncMusic() {
            if (demo) return;
            NowPlaying np = NowPlaying.get();
            boolean playing = np.isConnected() ? np.isPlaying() : fallbackPlaying;
            motion.setDriving(musicMotion && playing && motion.isEngineOn());
        }

        private void ensureScene() {
            if (surfaceW <= 0 || surfaceH <= 0) return;
            String aspect = Scene.aspectFor(surfaceW, surfaceH);
            String kind = Scene.kindFor(Prefs.scene(prefs), aspect);
            String variant = Prefs.variant(prefs);
            String key = SceneLoader.key(kind, aspect, variant);
            if (key.equals(sceneKey)) {
                loadingKey = null; // back to the scene on screen: drop any load still in flight
                return;
            }
            if (key.equals(loadingKey)) return;
            loadingKey = key;
            SceneLoader.load(DucktailWallpaperService.this, kind, aspect, variant, this);
        }

        @Override
        public void onSceneLoaded(String key, Scene s) {
            if (destroyed || !key.equals(loadingKey)) return;
            loadingKey = null;
            if (s == null) return;
            scene = s;
            sceneKey = key;
            updateCrop();
            Bitmap bg = s.background();
            if (bg != null) {
                try {
                    Bitmap small = Bitmap.createScaledBitmap(bg, Math.max(1, bg.getWidth() / 16), Math.max(1, bg.getHeight() / 16), true);
                    colors = WallpaperColors.fromBitmap(small);
                    notifyColorsChanged();
                } catch (RuntimeException ignored) {
                }
            }
            drawNow();
            kick();
        }

        private void updateCrop() {
            Scene s = scene;
            if (s == null || surfaceW <= 0) return;
            float k = Math.max(surfaceW / (float) s.width, surfaceH / (float) s.height);
            crop.setScale(k, k);
            crop.postTranslate((surfaceW - s.width * k) / 2f, (surfaceH - s.height * k) / 2f);
        }

        // -----------------------------------------------------------------------------------------
        // Frames
        // -----------------------------------------------------------------------------------------

        private void kick() {
            if (!shown() || frameScheduled || surfaceW <= 0) return;
            frameScheduled = true;
            lastFrame = 0;
            Choreographer.getInstance().postFrameCallback(this);
        }

        private void stopFrames() {
            if (frameScheduled) Choreographer.getInstance().removeFrameCallback(this);
            frameScheduled = false;
            lastFrame = 0;
        }

        @Override
        public void doFrame(long nanos) {
            frameScheduled = false;
            if (!shown()) return;
            float dt = lastFrame == 0 ? 1f / 60f : (nanos - lastFrame) / 1e9f;
            lastFrame = nanos;
            if (demo) {
                demoStep(dt);
            } else {
                motion.setTrackPosition(NowPlaying.get().positionMs());
            }
            motion.step(dt);
            boolean animating = demo || motion.isAnimating();
            long gap = smooth && !powerSave ? 14_000_000L : 30_000_000L;
            if (!animating || nanos - lastDraw >= gap) {
                drawNow();
                lastDraw = nanos;
            }
            if (animating) {
                frameScheduled = true;
                Choreographer.getInstance().postFrameCallback(this);
            } else {
                lastFrame = 0;
            }
        }

        /** In the system's wallpaper preview: sweep, a short drive, roll to a stop, repeat. */
        private void demoStep(float dt) {
            demoT += dt;
            motion.setDriving(demoT > 1.8f && demoT < 15f);
            motion.setTrackPosition((long) (demoT * 1000));
            if (demoT > 21f) {
                demoT = 0f;
                motion.ignition();
            }
        }

        private void drawNow() {
            if (destroyed || !surfaceValid) return;
            SurfaceHolder h = getSurfaceHolder();
            if (h == null || surfaceW <= 0) return;
            Canvas c;
            try {
                c = h.lockHardwareCanvas();
            } catch (RuntimeException e) {
                c = null;
            }
            if (c == null) return;
            try {
                c.drawColor(0xFF0B0B0C);
                Scene s = scene;
                if (s != null) {
                    c.save();
                    c.concat(crop);
                    s.draw(c, motion);
                    c.restore();
                }
            } finally {
                try {
                    h.unlockCanvasAndPost(c);
                } catch (RuntimeException ignored) {
                }
            }
        }
    }
}
