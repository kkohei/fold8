package app.ducktail73.widget;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentCallbacks;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.RectF;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.SizeF;
import android.util.SparseArray;
import android.util.SparseIntArray;
import android.view.View;
import android.widget.RemoteViews;

import java.util.ArrayList;

import app.ducktail73.AssetRes;
import app.ducktail73.Prefs;
import app.ducktail73.R;
import app.ducktail73.SettingsActivity;
import app.ducktail73.gfx.RadioLayout;
import app.ducktail73.gfx.RadioRenderer;
import app.ducktail73.gfx.RadioState;
import app.ducktail73.media.MediaListenerService;
import app.ducktail73.media.NowPlaying;

/**
 * Renders the car-stereo face for every placed widget and keeps the dial needle moving.
 * All work runs on one background thread: a full update (bitmap) only when what the face shows
 * changes; while music plays and the screen is on, a partial update moves the needle every two
 * seconds.
 */
public final class RadioUpdater {
    private static final String TAG = "Ducktail73";
    private static final long TICK_MS = 2000;
    /**
     * Largest face bitmap we send (about 6.4 MB). The system rejects widget updates whose bitmaps
     * exceed 1.5 screens of pixels, measured once at boot (the small cover screen if the phone
     * booted folded); bigger widgets get a scaled-down face that the ImageView stretches back.
     */
    private static final long MAX_FACE_PIXELS = 1_600_000L;

    private static Handler handler;
    private static Context app;
    private static RadioRenderer renderer;
    private static boolean screenOn = true;
    private static boolean ticking;
    private static final SparseArray<String> keys = new SparseArray<>();
    private static final SparseIntArray levels = new SparseIntArray();
    private static final SparseArray<float[]> bands = new SparseArray<>();

    private static final Runnable deferred = new Runnable() {
        @Override
        public void run() {
            updateAll(false);
        }
    };

    private static final Runnable tick = new Runnable() {
        @Override
        public void run() {
            tickNow();
        }
    };

    private RadioUpdater() {
    }

    private static synchronized Handler handler(Context c) {
        if (app == null) app = c.getApplicationContext();
        if (handler == null) {
            HandlerThread t = new HandlerThread("radio-widget");
            t.start();
            handler = new Handler(t.getLooper());
            // Fold/unfold and rotation change the widget's size: re-render whatever keeps us alive
            // (wallpaper, notification listener), with or without notification access.
            app.registerComponentCallbacks(new ComponentCallbacks() {
                @Override
                public void onConfigurationChanged(Configuration newConfig) {
                    requestUpdate(app, false);
                }

                @Override
                public void onLowMemory() {
                }
            });
        }
        return handler;
    }

    /** Re-render if anything changed; force re-sends the face even if it looks the same. */
    public static void requestUpdate(Context c, boolean force) {
        requestUpdate(c, force, null);
    }

    public static void requestUpdate(Context c, final boolean force, final Runnable done) {
        Handler h = handler(c);
        if (force || done != null) {
            h.removeCallbacks(deferred);
            h.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        updateAll(force);
                    } finally {
                        if (done != null) done.run();
                    }
                }
            });
        } else {
            // Coalesce bursts (volume key held down, metadata arriving in pieces).
            h.removeCallbacks(deferred);
            h.postDelayed(deferred, 80);
        }
    }

    public static void setScreenOn(Context c, final boolean on) {
        handler(c).post(new Runnable() {
            @Override
            public void run() {
                screenOn = on;
                updateAll(false);
            }
        });
    }

    public static void forget(Context c, final int[] ids) {
        handler(c).post(new Runnable() {
            @Override
            public void run() {
                for (int id : ids) {
                    keys.remove(id);
                    levels.delete(id);
                    bands.remove(id);
                }
            }
        });
    }

    /** Draws the face for the settings screen preview (any thread). */
    public static Bitmap preview(Context c, int w, int h) {
        Context a = c.getApplicationContext();
        RadioState s = state(a);
        return new RadioRenderer(AssetRes.get(a)).render(w, h, a.getResources().getDisplayMetrics().density, s);
    }

    public static boolean hasAccess(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        return nm != null && nm.isNotificationListenerAccessGranted(new ComponentName(c, MediaListenerService.class));
    }

    public static int[] widgetIds(Context c) {
        AppWidgetManager awm = AppWidgetManager.getInstance(c);
        return awm == null ? new int[0] : awm.getAppWidgetIds(new ComponentName(c, RadioWidgetProvider.class));
    }

    // ---------------------------------------------------------------------------------------------
    // Worker thread
    // ---------------------------------------------------------------------------------------------

    private static void updateAll(boolean force) {
        try {
            AppWidgetManager awm = AppWidgetManager.getInstance(app);
            int[] ids = widgetIds(app);
            if (ids.length > 0) {
                RadioState s = state(app);
                for (int id : ids) {
                    try {
                        updateOne(awm, id, s, force);
                    } catch (RuntimeException e) {
                        // The system dropped this widget's views: never send it a needle-only
                        // partial update, which would become the whole (blank) widget.
                        failed(id, e);
                    }
                }
            }
            syncTicker(ids.length > 0);
        } catch (RuntimeException e) {
            Log.w(TAG, "widget update failed", e);
        }
    }

    static RadioState state(Context c) {
        RadioState s = new RadioState();
        s.phosphor = Prefs.phosphor(Prefs.get(c));
        AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        if (am != null) {
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            s.volume = max > 0 ? am.getStreamVolume(AudioManager.STREAM_MUSIC) / (float) max : 0.5f;
        }
        if (!hasAccess(c)) {
            s.mode = RadioState.OFF;
            s.title = c.getString(R.string.radio_no_access_title);
            s.artist = c.getString(R.string.radio_no_access_hint);
            return s;
        }
        NowPlaying np = NowPlaying.get();
        boolean standby;
        synchronized (np) { // one consistent snapshot, even if the track changes meanwhile
            standby = !np.hasSession() || (np.title().isEmpty() && !np.isPlaying());
            if (!standby) {
                s.mode = np.isPlaying() ? RadioState.PLAYING : RadioState.PAUSED;
                s.title = np.title().isEmpty() ? np.label() : np.title();
                s.artist = np.artist();
                s.source = np.label();
                s.progress = np.progress();
                s.seed = RadioState.seedOf(np.trackKey());
            }
        }
        if (standby) {
            s.mode = RadioState.STANDBY;
            s.title = c.getString(R.string.radio_standby_title);
            s.artist = c.getString(R.string.radio_standby_hint);
        }
        return s;
    }

    private static void updateOne(AppWidgetManager awm, int id, RadioState s, boolean force) {
        DisplayMetrics dm = app.getResources().getDisplayMetrics();
        float[] dp = sizeDp(awm.getAppWidgetOptions(id));
        int boxW = clamp(Math.round(dp[0] * dm.density), 96, 3000);
        int boxH = clamp(Math.round(dp[1] * dm.density), 40, 3000);
        boolean wide = RadioRenderer.isWide(boxW, boxH);
        int variant = RadioRenderer.tallVariant(boxW, boxH);
        int w = boxW, h = Math.max(1, Math.round(boxH * RadioLayout.TALL_FRACTION[variant]));
        RectF band = RadioRenderer.band(w, h);
        bands.put(id, new float[]{band.width(), dm.density});
        int level = s.mode >= RadioState.PAUSED
                ? Math.round(1000f * RadioRenderer.needleLevel(s.needle(), band.width(), dm.density)) : 0;
        String key = boxW + "x" + boxH + "@" + dm.density + "|" + s.key();
        if (!force && key.equals(keys.get(id))) {
            if (levels.get(id, -1) != level) partial(awm, id, level);
            return;
        }
        if (renderer == null) renderer = new RadioRenderer(AssetRes.get(app));
        float k = (long) w * h > MAX_FACE_PIXELS ? (float) Math.sqrt(MAX_FACE_PIXELS / ((double) w * h)) : 1f;
        Bitmap drawn = renderer.render(Math.max(1, Math.round(w * k)), Math.max(1, Math.round(h * k)), dm.density * k, s);
        // Shared memory: the system re-sends the cached views (face included) with every partial
        // update of the needle; this way it passes a file descriptor instead of copying pixels.
        Bitmap face = drawn.asShared();
        if (face != drawn) drawn.recycle();
        RemoteViews rv = new RemoteViews(app.getPackageName(), wide ? R.layout.widget_radio_wide : RadioLayouts.CLASSIC[variant]);
        rv.setImageViewBitmap(R.id.face, face);
        rv.setViewVisibility(R.id.needle, s.mode >= RadioState.PAUSED ? View.VISIBLE : View.INVISIBLE);
        rv.setProgressBar(R.id.needle, 1000, level, false);
        clicks(rv, wide, s);
        awm.updateAppWidget(id, rv);
        keys.put(id, key);
        levels.put(id, level);
    }

    private static void failed(int id, RuntimeException e) {
        keys.remove(id);
        levels.delete(id);
        bands.remove(id);
        Log.w(TAG, "widget " + id + " update failed", e);
    }

    private static void partial(AppWidgetManager awm, int id, int level) {
        RemoteViews rv = new RemoteViews(app.getPackageName(), R.layout.widget_radio);
        rv.setProgressBar(R.id.needle, 1000, level, false);
        awm.partiallyUpdateAppWidget(id, rv);
        levels.put(id, level);
    }

    private static void syncTicker(boolean hasWidgets) {
        NowPlaying np = NowPlaying.get();
        boolean want = hasWidgets && screenOn && np.isPlaying() && np.progress() >= 0f;
        if (want && !ticking) {
            ticking = true;
            handler.postDelayed(tick, TICK_MS);
        } else if (!want && ticking) {
            ticking = false;
            handler.removeCallbacks(tick);
        }
    }

    private static void tickNow() {
        if (!ticking) return;
        try {
            NowPlaying np = NowPlaying.get();
            float pos = np.progress();
            if (np.isPlaying() && pos >= 0f) {
                AppWidgetManager awm = AppWidgetManager.getInstance(app);
                for (int id : widgetIds(app)) {
                    float[] b = bands.get(id);
                    if (b == null || keys.get(id) == null) continue;
                    int level = Math.round(1000f * RadioRenderer.needleLevel(pos, b[0], b[1]));
                    if (level == levels.get(id, -1)) continue;
                    try {
                        partial(awm, id, level);
                    } catch (RuntimeException e) {
                        failed(id, e);
                    }
                }
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "needle tick failed", e);
        }
        handler.postDelayed(tick, TICK_MS);
    }

    // ---------------------------------------------------------------------------------------------
    // Layout helpers
    // ---------------------------------------------------------------------------------------------

    /**
     * Widget size in dp for the current screen and orientation. Launchers may list sizes for every
     * screen (on a Fold: cover and main, each upright and sideways); sizes that cannot fit on the
     * screen in use are skipped.
     */
    private static float[] sizeDp(Bundle o) {
        Configuration cfg = app.getResources().getConfiguration();
        boolean land = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE;
        ArrayList<SizeF> sizes = o == null ? null : o.<SizeF>getParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES);
        if (sizes != null && !sizes.isEmpty() && cfg.screenWidthDp > 0 && cfg.screenHeightDp > 0) {
            ArrayList<SizeF> fit = new ArrayList<>();
            for (SizeF z : sizes) {
                if (z.getWidth() <= cfg.screenWidthDp + 8 && z.getHeight() <= cfg.screenHeightDp + 8) fit.add(z);
            }
            if (!fit.isEmpty()) sizes = fit;
        }
        if (sizes != null && !sizes.isEmpty()) {
            SizeF best = sizes.get(0);
            for (SizeF s : sizes) {
                float r = s.getHeight() / Math.max(1f, s.getWidth());
                float rb = best.getHeight() / Math.max(1f, best.getWidth());
                if (land ? r < rb : r > rb) best = s;
            }
            if (best.getWidth() > 0 && best.getHeight() > 0) return new float[]{best.getWidth(), best.getHeight()};
        }
        if (o != null) {
            int minW = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH);
            int maxW = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH);
            int minH = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT);
            int maxH = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT);
            float w = land ? maxW : minW, h = land ? minH : maxH;
            if (w > 0 && h > 0) return new float[]{w, h};
        }
        return new float[]{320f, 160f};
    }

    private static void clicks(RemoteViews rv, boolean wide, RadioState s) {
        PendingIntent play = action(RadioActionReceiver.PLAY, 1);
        PendingIntent next = action(RadioActionReceiver.NEXT, 2);
        PendingIntent open = openIntent(s);
        rv.setOnClickPendingIntent(R.id.hit_knob_l, play);
        rv.setOnClickPendingIntent(R.id.hit_knob_r, next);
        rv.setOnClickPendingIntent(R.id.hit_dial, open);
        if (wide) return;
        rv.setOnClickPendingIntent(R.id.hit_key0, action(RadioActionReceiver.PREV, 3));
        rv.setOnClickPendingIntent(R.id.hit_key1, play);
        rv.setOnClickPendingIntent(R.id.hit_key2, next);
        rv.setOnClickPendingIntent(R.id.hit_key3, action(RadioActionReceiver.VOL_DOWN, 4));
        rv.setOnClickPendingIntent(R.id.hit_key4, action(RadioActionReceiver.VOL_UP, 5));
        rv.setOnClickPendingIntent(R.id.hit_plate_l, settingsIntent());
        rv.setOnClickPendingIntent(R.id.hit_plate_r, open);
    }

    private static PendingIntent action(String action, int code) {
        Intent i = new Intent(app, RadioActionReceiver.class).setAction(action);
        return PendingIntent.getBroadcast(app, code, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    private static PendingIntent settingsIntent() {
        Intent i = new Intent(app, SettingsActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(app, 10, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    /** The music app itself (its own "now playing" screen when it offers one). */
    private static PendingIntent openIntent(RadioState s) {
        if (s.mode == RadioState.OFF) return settingsIntent();
        NowPlaying np = NowPlaying.get();
        PendingIntent pi = np.sessionActivity();
        if (pi != null) return pi;
        String pkg = np.packageName();
        Intent launch = pkg.isEmpty() ? null : app.getPackageManager().getLaunchIntentForPackage(pkg);
        if (launch != null) {
            return PendingIntent.getActivity(app, 11, launch, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        }
        return settingsIntent();
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }
}
