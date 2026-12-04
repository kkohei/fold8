// One source of truth for the car-stereo widget geometry. Generates:
//   res/layout/widget_radio.xml, widget_radio_wide.xml   (needle + touch overlays, weighted)
//   res/layout/widget_radio_t1..t5.xml                   (the classic face letterboxed in tall widgets)
//   java/.../gfx/RadioLayout.java                        (same fractions for the bitmap renderer)
//   java/.../widget/RadioLayouts.java                    (the layout resource for each tall variant)
//   res/drawable-xxhdpi/dial_needle.9.png, res/drawable/dial_needle_progress.xml, hit.xml
// Every rectangle is [left, top, right, bottom] as fractions of the widget box.
import fs from 'node:fs';
import path from 'node:path';
import sharp from 'sharp';
import { ROOT } from '../lib/paths.js';

const MAIN = path.join(ROOT, 'android', 'app', 'src', 'main');

const keys = (x0, x1, ids, descs) => ids.map((id, i) => ({ id, desc: descs[i], x0: x0 + ((x1 - x0) / ids.length) * i, x1: x0 + ((x1 - x0) / ids.length) * (i + 1) }));
// Left knob = power (play/pause), right knob = tuning (next track), dial = open the music app.
const KNOB_L = (x0, x1) => ({ id: 'hit_knob_l', x0, x1, desc: 'cd_play' });
const KNOB_R = (x0, x1) => ({ id: 'hit_knob_r', x0, x1, desc: 'cd_next' });
const DIAL = (x0, x1) => ({ id: 'hit_dial', x0, x1, desc: 'cd_open' });

export const LAYOUTS = {
  classic: {
    plate: [0.006, 0.02, 0.994, 0.95],
    dial: [0.205, 0.1, 0.795, 0.585],
    needle: [0.245, 0.335, 0.755, 0.565],
    knobL: [0.02, 0.08, 0.19, 0.62],
    knobR: [0.81, 0.08, 0.98, 0.62],
    plateL: [0.02, 0.655, 0.19, 0.905],
    plateR: [0.81, 0.655, 0.98, 0.905],
    keys: [0.205, 0.655, 0.795, 0.905],
    touch: [
      { y0: 0.08, y1: 0.62, cells: [KNOB_L(0.02, 0.19), DIAL(0.205, 0.795), KNOB_R(0.81, 0.98)] },
      { y0: 0.655, y1: 0.905, cells: [{ id: 'hit_plate_l', x0: 0.02, x1: 0.19, desc: 'cd_settings' }, ...keys(0.205, 0.795, ['hit_key0', 'hit_key1', 'hit_key2', 'hit_key3', 'hit_key4'], ['cd_prev', 'cd_play', 'cd_next', 'cd_vol_down', 'cd_vol_up']), { id: 'hit_plate_r', x0: 0.81, x1: 0.98, desc: 'cd_open' }] },
    ],
  },
  wide: {
    plate: [0.004, 0.03, 0.996, 0.93],
    dial: [0.135, 0.13, 0.865, 0.83],
    needle: [0.17, 0.5, 0.83, 0.8],
    knobL: [0.012, 0.1, 0.125, 0.9],
    knobR: [0.875, 0.1, 0.988, 0.9],
    touch: [
      { y0: 0.1, y1: 0.9, cells: [KNOB_L(0.012, 0.125), DIAL(0.135, 0.865), KNOB_R(0.875, 0.988)] },
    ],
  },
};

// Widgets narrower than the first aspect keep the classic face at about that shape and centre it
// between two weighted spacers. The spacers scale with whatever size the launcher really gives the
// widget, so the face never collapses. Variant i targets widgets of aspect TALL_ASPECTS[i].
const FACE_ASPECT = 1.3;
const TALL_ASPECTS = [1.3, 1.05, 0.85, 0.68, 0.54, 0.43];
export const TALL_FRACTIONS = TALL_ASPECTS.map((a) => Math.round((a / FACE_ASPECT) * 1000) / 1000);

const W = (v) => Math.round(v * 1000);
const NS = 'xmlns:android="http://schemas.android.com/apk/res/android"';

function spacer(dir, w) {
  return dir === 'h'
    ? `<FrameLayout android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="${w}"/>`
    : `<FrameLayout android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="${w}"/>`;
}

function rowsXml(rows, cellXml) {
  let out = '';
  let y = 0;
  for (const row of rows) {
    if (W(row.y0) > W(y)) out += spacer('v', W(row.y0) - W(y));
    let inner = '';
    let x = 0;
    for (const c of row.cells) {
      if (W(c.x0) > W(x)) inner += spacer('h', W(c.x0) - W(x));
      inner += cellXml(c, W(c.x1) - W(c.x0));
      x = c.x1;
    }
    if (1000 > W(x)) inner += spacer('h', 1000 - W(x));
    out += `<LinearLayout android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="${W(row.y1) - W(row.y0)}" android:orientation="horizontal" android:clipChildren="false">${inner}</LinearLayout>`;
    y = row.y1;
  }
  if (1000 > W(y)) out += spacer('v', 1000 - W(y));
  return `<LinearLayout android:layout_width="match_parent" android:layout_height="match_parent" android:orientation="vertical" android:clipChildren="false">${out}</LinearLayout>`;
}

function layoutXml(L, fraction = 1) {
  const [nx0, ny0, nx1, ny1] = L.needle;
  const needle = rowsXml([{ y0: ny0, y1: ny1, cells: [{ id: 'needle', x0: nx0, x1: nx1 }] }], (c, w) => `
      <FrameLayout android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="${w}" android:clipChildren="false">
        <ProgressBar android:id="@+id/needle" style="@android:style/Widget.ProgressBar.Horizontal"
          android:layout_width="match_parent" android:layout_height="match_parent"
          android:minHeight="0dp" android:maxHeight="4000dp" android:max="1000" android:progress="0"
          android:indeterminate="false" android:mirrorForRtl="false" android:visibility="invisible"
          android:importantForAccessibility="no" android:progressDrawable="@drawable/dial_needle_progress"/>
      </FrameLayout>`);
  const touch = rowsXml(L.touch, (c, w) => `
      <FrameLayout android:id="@+id/${c.id}" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="${w}" android:background="@drawable/hit" android:contentDescription="@string/${c.desc}"/>`);
  const face = `<ImageView android:id="@+id/face" android:layout_width="match_parent" android:layout_height="match_parent" android:scaleType="fitXY" android:importantForAccessibility="no"/>
  ${needle}
  ${touch}`;
  const body = fraction >= 1 ? face : `<LinearLayout android:layout_width="match_parent" android:layout_height="match_parent" android:orientation="vertical" android:clipChildren="false">
    ${spacer('v', W((1 - fraction) / 2))}
    <FrameLayout android:id="@+id/box" android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="${W(fraction)}" android:clipChildren="false">
  ${face}
    </FrameLayout>
    ${spacer('v', W((1 - fraction) / 2))}
  </LinearLayout>`;
  return `<?xml version="1.0" encoding="utf-8"?>
<!-- generated by src/android/widget-layouts.js -->
<FrameLayout ${NS} android:id="@+id/root" android:layout_width="match_parent" android:layout_height="match_parent" android:clipChildren="false">
  ${body}
</FrameLayout>
`;
}

function javaRect(name, r) {
  return `    public static final float[] ${name} = {${r.map((v) => `${v}f`).join(', ')}};`;
}

function layoutJava() {
  const lines = [];
  for (const [kind, L] of Object.entries(LAYOUTS)) {
    const pre = kind === 'classic' ? 'C_' : 'W_';
    for (const k of ['plate', 'dial', 'needle', 'knobL', 'knobR', 'plateL', 'plateR', 'keys']) {
      if (L[k]) lines.push(javaRect(pre + k.replace(/[A-Z]/g, (m) => `_${m}`).toUpperCase(), L[k]));
    }
  }
  return `package app.ducktail73.gfx;

// generated by src/android/widget-layouts.js — fractions of the widget box [l, t, r, b];
// the widget XML layouts use the same numbers for the needle and touch overlays.
public final class RadioLayout {
    private RadioLayout() {}

    /** Widgets wider than this aspect ratio use the single-row layout. */
    public static final float WIDE_ASPECT = 3.0f;

    /** The classic face is drawn at about this aspect ratio in tall widgets (letterboxed). */
    public static final float FACE_ASPECT = ${FACE_ASPECT}f;

    /** Share of the widget height the face takes in each layout variant (index 0: not letterboxed). */
    public static final float[] TALL_FRACTION = {${TALL_FRACTIONS.map((v) => `${v}f`).join(', ')}};

${lines.join('\n')}
}
`;
}

// Needle: 2dp red line with soft edges at the right end of a stretchable 9-patch; scaled by level.
// Its centre sits 2dp left of the drawn right edge, so the renderer maps progress p to
// x = left + 2dp + p * (width - 4dp) and the updater sends level = 4dp/width + p * (1 - 4dp/width).
async function needlePatch() {
  const cw = 12, capH = 6; // content: 1 stretch column + 12 fixed; 6 cap + 1 stretch + 6 cap rows
  const w = 1 + cw + 2, h = capH * 2 + 1 + 2;
  const px = Buffer.alloc(w * h * 4);
  const set = (x, y, r, g, b, a) => {
    const i = (y * w + x) * 4;
    px[i] = r; px[i + 1] = g; px[i + 2] = b; px[i + 3] = a;
  };
  // Content alpha profile across the fixed part (12 px @ xxhdpi = 4dp).
  const prof = [0, 0, 20, 70, 230, 255, 255, 230, 70, 20, 0, 0];
  for (let yy = 0; yy < capH * 2 + 1; yy++) {
    // Round the ends: fade over the cap rows.
    const d = yy < capH ? (yy + 0.5) / capH : yy > capH ? (capH * 2 + 1 - yy - 0.5) / capH : 1;
    const capA = Math.min(1, d * 1.6);
    for (let xx = 0; xx < cw; xx++) {
      const a = Math.round(prof[xx] * capA);
      if (a) set(2 + xx, 1 + yy, 0xE6, 0x3B, 0x2E, a);
    }
  }
  const black = (x, y) => set(x, y, 0, 0, 0, 255);
  black(1, 0); // stretch column (top border)
  black(0, 1 + capH); // stretch row (left border)
  for (let x = 1; x < w - 1; x++) black(x, h - 1); // padding: full content (bottom border)
  for (let y = 1; y < h - 1; y++) black(w - 1, y); // padding: full content (right border)
  const dir = path.join(MAIN, 'res', 'drawable-xxhdpi');
  fs.mkdirSync(dir, { recursive: true });
  await sharp(px, { raw: { width: w, height: h, channels: 4 } }).png().toFile(path.join(dir, 'dial_needle.9.png'));
}

export async function writeWidgetLayouts() {
  const resLayout = path.join(MAIN, 'res', 'layout');
  fs.mkdirSync(resLayout, { recursive: true });
  fs.writeFileSync(path.join(resLayout, 'widget_radio.xml'), layoutXml(LAYOUTS.classic));
  fs.writeFileSync(path.join(resLayout, 'widget_radio_wide.xml'), layoutXml(LAYOUTS.wide));
  for (let i = 1; i < TALL_FRACTIONS.length; i++) {
    fs.writeFileSync(path.join(resLayout, `widget_radio_t${i}.xml`), layoutXml(LAYOUTS.classic, TALL_FRACTIONS[i]));
  }
  const wdir = path.join(MAIN, 'java', 'app', 'ducktail73', 'widget');
  fs.writeFileSync(path.join(wdir, 'RadioLayouts.java'), `package app.ducktail73.widget;

import app.ducktail73.R;

// generated by src/android/widget-layouts.js
final class RadioLayouts {
    private RadioLayouts() {}

    /** Classic layout for each entry of RadioLayout.TALL_FRACTION. */
    static final int[] CLASSIC = {${TALL_FRACTIONS.map((_, i) => (i ? `R.layout.widget_radio_t${i}` : 'R.layout.widget_radio')).join(', ')}};
}
`);
  const jdir = path.join(MAIN, 'java', 'app', 'ducktail73', 'gfx');
  fs.mkdirSync(jdir, { recursive: true });
  fs.writeFileSync(path.join(jdir, 'RadioLayout.java'), layoutJava());
  const dr = path.join(MAIN, 'res', 'drawable');
  fs.mkdirSync(dr, { recursive: true });
  fs.writeFileSync(path.join(dr, 'dial_needle_progress.xml'), `<?xml version="1.0" encoding="utf-8"?>
<!-- generated: the needle is the right edge of a 9-patch scaled horizontally by the progress level -->
<layer-list ${NS}>
  <item android:id="@android:id/progress">
    <scale android:scaleWidth="100%" android:scaleGravity="left|fill_vertical" android:drawable="@drawable/dial_needle"/>
  </item>
</layer-list>
`);
  fs.writeFileSync(path.join(dr, 'hit.xml'), `<?xml version="1.0" encoding="utf-8"?>
<selector ${NS}>
  <item android:state_pressed="true"><shape android:shape="rectangle"><solid android:color="#26FFFFFF"/><corners android:radius="10dp"/></shape></item>
  <item><color android:color="#00000000"/></item>
</selector>
`);
  await needlePatch();
}

if (import.meta.url === `file://${process.argv[1]}`) {
  await writeWidgetLayouts();
  console.log('widget layouts: done');
}
