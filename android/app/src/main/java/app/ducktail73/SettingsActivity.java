package app.ducktail73;

import android.app.Activity;
import android.app.WallpaperInfo;
import android.app.WallpaperManager;
import android.appwidget.AppWidgetManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.ducktail73.media.MediaListenerService;
import app.ducktail73.media.NowPlaying;
import app.ducktail73.wallpaper.DucktailWallpaperService;
import app.ducktail73.wallpaper.ScenePreviewView;
import app.ducktail73.widget.RadioUpdater;
import app.ducktail73.widget.RadioWidgetProvider;

/** Setup and options, built in code (no AndroidX). */
public class SettingsActivity extends Activity implements NowPlaying.Listener {
    private static final int BG = 0xFF121314;
    private static final int CARD = 0xFF1D1E20;
    private static final int LINE = 0xFF2C2D30;
    private static final int INK = 0xFFECE8DC;
    private static final int DIM = 0xFF9C978C;
    private static final int PHOSPHOR = 0xFFDCE8CD;
    private static final int RED = 0xFFE0362C;
    private static final int OK = 0xFF9ED2A6;

    private SharedPreferences prefs;
    private Typeface wideFace;
    private LinearLayout column;
    private ImageView widgetPreview;
    private ScenePreviewView scenePreview;
    private TextView accessState, wallpaperState, widgetState;
    private TextView accessButton, wallpaperButton, widgetButton;
    private final ArrayList<Runnable> refreshers = new ArrayList<>();
    private static final ExecutorService PREVIEW = Executors.newSingleThreadExecutor();
    private int previewGen;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        prefs = Prefs.get(this);
        wideFace = AssetRes.get(this).font("michroma.ttf");

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        scroll.setClipToPadding(false);
        column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        column.setPadding(pad, dp(12), pad, dp(28));
        scroll.addView(column, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(scroll);
        scroll.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                Insets b = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                v.setPadding(b.left, b.top, b.right, b.bottom);
                return WindowInsets.CONSUMED;
            }
        });

        buildHeader();
        buildSetup();
        buildWallpaper();
        buildWidget();
        buildAbout();
    }

    @Override
    protected void onResume() {
        super.onResume();
        NowPlaying.get().addListener(this);
        refreshStatus();
        renderWidgetPreview();
    }

    @Override
    protected void onPause() {
        NowPlaying.get().removeListener(this);
        super.onPause();
    }

    @Override
    public void onNowPlayingChanged(boolean trackChanged) {
        renderWidgetPreview();
    }

    // ---------------------------------------------------------------------------------------------
    // Sections
    // ---------------------------------------------------------------------------------------------

    private void buildHeader() {
        TextView title = text("DUCKTAIL '73", 24, INK);
        title.setTypeface(wideFace);
        title.setLetterSpacing(0.06f);
        column.addView(title);
        TextView sub = text(getString(R.string.settings_subtitle), 13, DIM);
        sub.setPadding(0, dp(4), 0, dp(14));
        column.addView(sub);
        widgetPreview = new ImageView(this);
        widgetPreview.setAdjustViewBounds(true);
        widgetPreview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        widgetPreview.setContentDescription(getString(R.string.widget_name));
        column.addView(widgetPreview, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        widgetPreview.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                if (r - l != or - ol) renderWidgetPreview();
            }
        });
    }

    private void buildSetup() {
        LinearLayout card = card(getString(R.string.section_setup));
        accessState = new TextView(this);
        accessButton = button(getString(R.string.access_btn), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openNotificationAccess();
            }
        });
        card.addView(statusRow(getString(R.string.access_label), accessState, accessButton));
        TextView note = text(getString(R.string.access_note), 12, DIM);
        note.setPadding(0, dp(6), 0, dp(6));
        card.addView(note);
        TextView info = button(getString(R.string.app_info_btn), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                start(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", getPackageName(), null)));
            }
        });
        outline(info);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ilp.bottomMargin = dp(10);
        card.addView(info, ilp);
        card.addView(divider());
        wallpaperState = new TextView(this);
        wallpaperButton = button(getString(R.string.wallpaper_btn), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setLiveWallpaper();
            }
        });
        card.addView(statusRow(getString(R.string.wallpaper_label), wallpaperState, wallpaperButton));
        card.addView(divider());
        widgetState = new TextView(this);
        widgetButton = button(getString(R.string.widget_btn), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pinWidget();
            }
        });
        card.addView(statusRow(getString(R.string.widget_label), widgetState, widgetButton));
    }

    private void buildWallpaper() {
        LinearLayout card = card(getString(R.string.section_wallpaper));
        scenePreview = new ScenePreviewView(this);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.gravity = Gravity.CENTER_HORIZONTAL;
        plp.bottomMargin = dp(6);
        card.addView(scenePreview, plp);
        TextView hint = text(getString(R.string.preview_hint), 11, DIM);
        hint.setGravity(Gravity.CENTER_HORIZONTAL);
        card.addView(hint, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        updateScenePreview();

        card.addView(label(getString(R.string.scene_label)));
        String[] scenes = {"drehzahl", "instrumente", "fuchs", "stripe"};
        int[] names = {R.string.scene_drehzahl, R.string.scene_instrumente, R.string.scene_fuchs, R.string.scene_stripe};
        int[] descs = {R.string.scene_drehzahl_desc, R.string.scene_instrumente_desc, R.string.scene_fuchs_desc, R.string.scene_stripe_desc};
        for (int i = 0; i < scenes.length; i++) card.addView(sceneRow(scenes[i], getString(names[i]), getString(descs[i])));

        card.addView(label(getString(R.string.body_label)));
        card.addView(chips(Prefs.BODY, "weiss",
                new String[]{"weiss", "schwarz"},
                new String[]{getString(R.string.body_weiss), getString(R.string.body_schwarz)},
                new int[]{0xFFF1EFE8, 0xFF2A2B2E}, new int[]{0xFF151617, INK}));
        card.addView(label(getString(R.string.accent_label)));
        card.addView(chips(Prefs.ACCENT, "rot",
                new String[]{"rot", "blau", "gruen"},
                new String[]{getString(R.string.accent_rot), getString(R.string.accent_blau), getString(R.string.accent_gruen)},
                new int[]{0xFFC8202B, 0xFF1F4E9E, 0xFF1E7A45}, new int[]{0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF}));
        TextView bh = text(getString(R.string.body_hint), 12, DIM);
        bh.setPadding(0, dp(6), 0, dp(4));
        card.addView(bh);
        card.addView(divider());
        card.addView(switchRow(Prefs.MUSIC_MOTION, true, getString(R.string.opt_music)));
        card.addView(switchRow(Prefs.IGNITION, true, getString(R.string.opt_ignition)));
        card.addView(switchRow(Prefs.SMOOTH, true, getString(R.string.opt_smooth)));
    }

    private void buildWidget() {
        LinearLayout card = card(getString(R.string.section_widget));
        card.addView(label(getString(R.string.dial_label)));
        card.addView(chips(Prefs.PHOSPHOR, "false",
                new String[]{"false", "true"},
                new String[]{getString(R.string.dial_amber), getString(R.string.dial_green)},
                new int[]{0xFFF4BD68, 0xFFDCE8CD}, new int[]{0xFF1A1206, 0xFF101A12}));
        TextView help = text(getString(R.string.widget_help), 12, DIM);
        help.setPadding(0, dp(10), 0, 0);
        help.setLineSpacing(0, 1.25f);
        card.addView(help);
    }

    private void buildAbout() {
        LinearLayout card = card(getString(R.string.section_about));
        TextView privacy = text(getString(R.string.about_privacy), 12, DIM);
        privacy.setLineSpacing(0, 1.2f);
        card.addView(privacy);
        TextView tm = text(getString(R.string.about_trademark), 12, DIM);
        tm.setPadding(0, dp(8), 0, 0);
        tm.setLineSpacing(0, 1.2f);
        card.addView(tm);
        String version = "";
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException ignored) {
        }
        TextView v = text(getString(R.string.version, version), 11, DIM);
        v.setPadding(0, dp(10), 0, 0);
        card.addView(v);
    }

    // ---------------------------------------------------------------------------------------------
    // Actions
    // ---------------------------------------------------------------------------------------------

    private void refreshStatus() {
        boolean access = RadioUpdater.hasAccess(this);
        accessState.setText(access ? R.string.access_on : R.string.access_off);
        accessState.setTextColor(access ? OK : RED);
        accessButton.setVisibility(access ? View.GONE : View.VISIBLE);

        WallpaperManager wm = WallpaperManager.getInstance(this);
        ComponentName mine = new ComponentName(this, DucktailWallpaperService.class);
        WallpaperInfo wi = wm.getWallpaperInfo();
        boolean wp = wi != null && wi.getComponent().equals(mine);
        if (!wp && Build.VERSION.SDK_INT >= 34) { // set on the lock screen only
            WallpaperInfo lock = wm.getWallpaperInfo(WallpaperManager.FLAG_LOCK);
            wp = lock != null && lock.getComponent().equals(mine);
        }
        wallpaperState.setText(wp ? R.string.wallpaper_on : R.string.wallpaper_off);
        wallpaperState.setTextColor(wp ? OK : DIM);
        wallpaperButton.setText(wp ? R.string.wallpaper_btn_again : R.string.wallpaper_btn);

        int n = RadioUpdater.widgetIds(this).length;
        widgetState.setText(n > 0 ? getString(R.string.widget_count, n) : getString(R.string.widget_none));
        widgetState.setTextColor(n > 0 ? OK : DIM);
        for (Runnable r : refreshers) r.run();
    }

    private void openNotificationAccess() {
        Intent i = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS);
        i.putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                new ComponentName(this, MediaListenerService.class).flattenToString());
        if (!start(i)) start(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
    }

    private void setLiveWallpaper() {
        Intent i = new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
        i.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, new ComponentName(this, DucktailWallpaperService.class));
        if (!start(i)) start(new Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER));
    }

    private void pinWidget() {
        AppWidgetManager awm = getSystemService(AppWidgetManager.class);
        if (awm != null && awm.isRequestPinAppWidgetSupported()
                && awm.requestPinAppWidget(new ComponentName(this, RadioWidgetProvider.class), null, null)) {
            return;
        }
        Toast.makeText(this, R.string.widget_manual, Toast.LENGTH_LONG).show();
    }

    private boolean start(Intent i) {
        try {
            startActivity(i);
            return true;
        } catch (ActivityNotFoundException | SecurityException e) {
            return false;
        }
    }

    /** Draws the widget preview off the main thread; only the newest request is shown. */
    private void renderWidgetPreview() {
        if (widgetPreview == null) return;
        int pw = widgetPreview.getWidth();
        if (pw <= 0) pw = getResources().getDisplayMetrics().widthPixels - dp(40);
        final int w = Math.max(1, Math.min(pw, 1500));
        final int gen = ++previewGen;
        final Context app = getApplicationContext();
        PREVIEW.execute(new Runnable() {
            @Override
            public void run() {
                final Bitmap b;
                try {
                    b = RadioUpdater.preview(app, w, Math.round(w * 0.5f));
                } catch (RuntimeException e) {
                    return;
                }
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (gen == previewGen && !isDestroyed()) widgetPreview.setImageBitmap(b);
                    }
                });
            }
        });
    }

    private void updateScenePreview() {
        if (scenePreview != null) scenePreview.setScene(Prefs.scene(prefs), Prefs.variant(prefs));
    }

    // ---------------------------------------------------------------------------------------------
    // Views
    // ---------------------------------------------------------------------------------------------

    private LinearLayout card(String title) {
        TextView h = text(title, 12, PHOSPHOR);
        h.setLetterSpacing(0.12f);
        h.setPadding(dp(4), dp(22), 0, dp(8));
        column.addView(h);
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(16), dp(12), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(CARD);
        bg.setCornerRadius(dp(16));
        c.setBackground(bg);
        column.addView(c, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return c;
    }

    private TextView text(String s, int sp, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        return t;
    }

    private TextView label(String s) {
        TextView t = text(s, 13, INK);
        t.setPadding(0, dp(14), 0, dp(6));
        return t;
    }

    private View divider() {
        View v = new View(this);
        v.setBackgroundColor(LINE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1) / 2));
        lp.topMargin = dp(8);
        lp.bottomMargin = dp(8);
        v.setLayoutParams(lp);
        return v;
    }

    private TextView button(String s, View.OnClickListener l) {
        TextView b = text(s, 14, 0xFFFFFFFF);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(16), dp(9), dp(16), dp(9));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(RED);
        bg.setCornerRadius(dp(20));
        b.setBackground(bg);
        b.setOnClickListener(l);
        b.setClickable(true);
        return b;
    }

    private void outline(TextView b) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x00000000);
        bg.setStroke(Math.max(1, dp(1)), DIM);
        bg.setCornerRadius(dp(20));
        b.setBackground(bg);
        b.setTextColor(INK);
    }

    private View statusRow(String name, TextView state, TextView action) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text(name, 15, INK));
        state.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        state.setPadding(0, dp(2), dp(8), 0);
        texts.addView(state);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(action);
        return row;
    }

    private View sceneRow(final String scene, String name, String desc) {
        final LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(12), dp(9), dp(12), dp(10));
        final TextView n = text(name, 15, INK);
        TextView d = text(desc, 12, DIM);
        d.setPadding(0, dp(2), 0, 0);
        row.addView(n);
        row.addView(d);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(6);
        row.setLayoutParams(lp);
        row.setClickable(true);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().putString(Prefs.SCENE, scene).apply();
                updateScenePreview();
                refreshStatus();
            }
        });
        Runnable refresh = new Runnable() {
            @Override
            public void run() {
                boolean on = scene.equals(Prefs.scene(prefs));
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(dp(12));
                bg.setColor(on ? 0xFF26282B : 0x00000000);
                bg.setStroke(Math.max(1, dp(on ? 2 : 1)), on ? PHOSPHOR : LINE);
                row.setBackground(bg);
                n.setTextColor(on ? PHOSPHOR : INK);
            }
        };
        refreshers.add(refresh);
        refresh.run();
        return row;
    }

    private View chips(final String key, final String def, final String[] values, String[] names, final int[] fill, final int[] ink) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < values.length; i++) {
            final int idx = i;
            final TextView chip = text(names[i], 14, INK);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(16), dp(8), dp(16), dp(8));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(8);
            row.addView(chip, lp);
            chip.setClickable(true);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    SharedPreferences.Editor e = prefs.edit();
                    if (Prefs.PHOSPHOR.equals(key)) e.putBoolean(key, Boolean.parseBoolean(values[idx]));
                    else e.putString(key, values[idx]);
                    e.apply();
                    if (Prefs.PHOSPHOR.equals(key)) {
                        RadioUpdater.requestUpdate(SettingsActivity.this, true);
                        renderWidgetPreview();
                    } else {
                        updateScenePreview();
                    }
                    refreshStatus();
                }
            });
            Runnable refresh = new Runnable() {
                @Override
                public void run() {
                    String cur = Prefs.PHOSPHOR.equals(key) ? String.valueOf(Prefs.phosphor(prefs)) : prefs.getString(key, def);
                    boolean on = values[idx].equals(cur);
                    GradientDrawable bg = new GradientDrawable();
                    bg.setCornerRadius(dp(18));
                    bg.setColor(on ? fill[idx] : 0x00000000);
                    bg.setStroke(Math.max(1, dp(on ? 2 : 1)), on ? PHOSPHOR : 0xFF4A4B4F);
                    chip.setBackground(bg);
                    chip.setTextColor(on ? ink[idx] : INK);
                }
            };
            refreshers.add(refresh);
            refresh.run();
        }
        return row;
    }

    private View switchRow(final String key, boolean def, String name) {
        Switch s = new Switch(this);
        s.setText(name);
        s.setTextColor(INK);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        s.setPadding(0, dp(8), 0, dp(8));
        s.setChecked(prefs.getBoolean(key, def));
        int[][] states = {{android.R.attr.state_checked}, {}};
        s.setThumbTintList(new ColorStateList(states, new int[]{PHOSPHOR, 0xFF8A8A8E}));
        s.setTrackTintList(new ColorStateList(states, new int[]{0xFF5E7A62, 0xFF3A3B3E}));
        s.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton b, boolean checked) {
                prefs.edit().putBoolean(key, checked).apply();
            }
        });
        return s;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
