// Round instrument in the spirit of early-70s five-dial clusters: chrome bezel, black face,
// pale phosphor-green legends. Every gauge is drawn from scratch (no third-party artwork).
import { f, polar, arc, band, uidOf, stops, chromeGradient, esc } from './svg.js';
import { glyph } from './glyphs.js';
import { C } from './theme.js';

const NUM_FONT = "'Barlow Semi Condensed'";

export const DEFAULT_SCALE = { a0: 135, sweep: 270 };

const angleOf = (v, min, max, a0, sweep) => a0 + ((v - min) / (max - min)) * sweep;

function tickPath(cx, cy, rOut, len, values, scale) {
  let d = '';
  for (const v of values) {
    const a = angleOf(v, scale.min, scale.max, scale.a0, scale.sweep);
    const [x1, y1] = polar(cx, cy, rOut, a);
    const [x2, y2] = polar(cx, cy, rOut - len, a);
    d += `M${f(x1)} ${f(y1)}L${f(x2)} ${f(y2)}`;
  }
  return d;
}

function range(min, max, step) {
  const out = [];
  for (let v = min; v <= max + 1e-9; v += step) out.push(Math.round(v * 1000) / 1000);
  return out;
}

// Chrome bezel + face + glass. Returns pieces so callers can draw the scale in between.
export function gaugeShell(cx, cy, r, { bezel = 0.11, face = 'black', P = uidOf('gs'), hood = true } = {}) {
  const rFace = r * (1 - bezel);
  const rSplit = r * (1 - bezel * 0.5);
  const isWhite = face === 'white';
  const defs = `
  ${chromeGradient(`${P}a`, { angle: 45 })}
  ${chromeGradient(`${P}b`, { angle: 45, reverse: true })}
  <radialGradient id="${P}f" cx=".5" cy=".42" r=".62">${isWhite
    ? stops([[0, '#FBFAF6'], [0.6, '#F0EDE4'], [1, '#D9D5CA']])
    : stops([[0, '#26282B'], [0.55, '#151618'], [1, '#070708']])}</radialGradient>
  <radialGradient id="${P}g" cx=".28" cy=".16" r=".8">${stops([[0, '#FFFFFF', isWhite ? 0.5 : 0.16], [0.42, '#FFFFFF', isWhite ? 0.12 : 0.045], [1, '#FFFFFF', 0]])}</radialGradient>
  <linearGradient id="${P}h" x1="0" y1="0" x2="0" y2="1">${stops([[0, '#000', isWhite ? 0.16 : 0.5], [0.34, '#000', 0]])}</linearGradient>`;
  const back = `
  <circle cx="${f(cx)}" cy="${f(cy)}" r="${f(r)}" fill="url(#${P}a)"/>
  <circle cx="${f(cx)}" cy="${f(cy)}" r="${f(rSplit)}" fill="url(#${P}b)"/>
  <circle cx="${f(cx)}" cy="${f(cy)}" r="${f(r - r * 0.004)}" fill="none" stroke="#1E2125" stroke-opacity=".55" stroke-width="${f(r * 0.008)}"/>
  <circle cx="${f(cx)}" cy="${f(cy)}" r="${f(rFace + r * 0.012)}" fill="#0A0A0B"/>
  <circle cx="${f(cx)}" cy="${f(cy)}" r="${f(rFace)}" fill="url(#${P}f)"/>`;
  // Glass: soft highlight plus a crisp crescent reflection on the upper left.
  const [hx, hy] = [cx - rFace * 0.1, cy - rFace * 0.14];
  const front = `
  ${hood ? `<circle cx="${f(cx)}" cy="${f(cy)}" r="${f(rFace)}" fill="url(#${P}h)"/>` : ''}
  <circle cx="${f(cx)}" cy="${f(cy)}" r="${f(rFace)}" fill="url(#${P}g)"/>
  <path d="M${f(cx - rFace * 0.86)} ${f(cy - rFace * 0.18)}A${f(rFace * 0.9)} ${f(rFace * 0.9)} 0 0 1 ${f(cx + rFace * 0.2)} ${f(cy - rFace * 0.86)}A${f(rFace * 1.02)} ${f(rFace * 1.02)} 0 0 0 ${f(cx - rFace * 0.86)} ${f(cy - rFace * 0.18)}Z" fill="#fff" opacity="${isWhite ? 0.35 : 0.07}"/>`;
  void hx; void hy;
  return { defs, back, front, rFace, P };
}

export function needle(cx, cy, len, angle, { color, width, tail = 0.2, shadow = true, P = uidOf('nd') }) {
  const w = width;
  const pts = [
    [-len * tail, -w * 0.62], [len * 0.92, -w * 0.2], [len, 0], [len * 0.92, w * 0.2], [-len * tail, w * 0.62],
  ].map(([x, y]) => `${f(cx + x)},${f(cy + y)}`).join(' ');
  const sh = shadow
    ? `<g transform="translate(${f(w * 0.5)} ${f(w * 0.9)}) rotate(${f(angle)} ${f(cx)} ${f(cy)})"><polygon points="${pts}" fill="#000" opacity=".45" filter="url(#${P}s)"/></g>`
    : '';
  const defs = shadow ? `<filter id="${P}s" x="-50%" y="-50%" width="200%" height="200%"><feGaussianBlur stdDeviation="${f(w * 0.6)}"/></filter>` : '';
  return { defs, svg: `${sh}<g transform="rotate(${f(angle)} ${f(cx)} ${f(cy)})"><polygon points="${pts}" fill="${color}"/></g>` };
}

function hub(cx, cy, r, P) {
  return `<circle cx="${f(cx)}" cy="${f(cy)}" r="${f(r)}" fill="#0B0B0C"/>
  <circle cx="${f(cx)}" cy="${f(cy)}" r="${f(r * 0.86)}" fill="url(#${P}a)" opacity=".55"/>
  <circle cx="${f(cx)}" cy="${f(cy)}" r="${f(r * 0.62)}" fill="#111214"/>`;
}

function text(x, y, s, { size, color, weight = 500, family = NUM_FONT, anchor = 'middle', ls = 0, opacity = 1, stretch }) {
  return `<text x="${f(x)}" y="${f(y)}" text-anchor="${anchor}" dominant-baseline="central" font-family="${family}" font-size="${f(size)}" font-weight="${weight}"${stretch ? ` font-stretch="${stretch}"` : ''} letter-spacing="${f(ls)}" fill="${color}" opacity="${opacity}">${esc(s)}</text>`;
}

// ---------------------------------------------------------------------------------------------
// Full instruments
//
// Every instrument accepts `parts`: 'all' (default), 'back' (bezel, face and scale only) or
// 'front' (hub and glass only), and reports its needles in `needles` so the companion app can
// draw them as rotating sprites between the two layers.
// ---------------------------------------------------------------------------------------------
function assemble(parts, defs, back, needles, front, specs, geo) {
  const svg = parts === 'back' ? back : parts === 'front' ? front : back + needles + front;
  return { defs, svg: `<g>${svg}</g>`, needles: specs, ...geo };
}

export function tachometer(cx, cy, r, o = {}) {
  const { value = 0.9, accent = C.redline, ink = C.phosphor, face = 'black', label = true, model = '', glass = true, parts = 'all' } = o;
  const shell = gaugeShell(cx, cy, r, { face, hood: glass });
  const R = shell.rFace;
  const scale = { min: 0, max: 8, ...DEFAULT_SCALE };
  const rOut = R * 0.93;
  let s = shell.back;
  // Red zone and the max-power marker (6300/min).
  s += `<path d="${band(cx, cy, rOut - R * 0.075, rOut, angleOf(7.2, 0, 8, 135, 270), angleOf(8, 0, 8, 135, 270))}" fill="${C.redline}"/>`;
  s += `<path d="${tickPath(cx, cy, rOut, R * 0.05, range(0, 8, 0.25).filter((v) => v % 0.5), scale)}" stroke="${ink}" stroke-width="${f(R * 0.011)}" opacity=".8"/>`;
  s += `<path d="${tickPath(cx, cy, rOut, R * 0.085, range(0.5, 7.5, 1), scale)}" stroke="${ink}" stroke-width="${f(R * 0.016)}"/>`;
  s += `<path d="${tickPath(cx, cy, rOut, R * 0.14, range(0, 8, 1), scale)}" stroke="${ink}" stroke-width="${f(R * 0.026)}"/>`;
  const a63 = angleOf(6.3, 0, 8, 135, 270);
  const [m1x, m1y] = polar(cx, cy, rOut + R * 0.012, a63 - 1.6);
  const [m2x, m2y] = polar(cx, cy, rOut + R * 0.012, a63 + 1.6);
  const [m3x, m3y] = polar(cx, cy, rOut - R * 0.06, a63);
  s += `<polygon points="${f(m1x)},${f(m1y)} ${f(m2x)},${f(m2y)} ${f(m3x)},${f(m3y)}" fill="${o.markerColor || accent}"/>`;
  for (let v = 1; v <= 8; v++) {
    const [x, y] = polar(cx, cy, R * 0.66, angleOf(v, 0, 8, 135, 270));
    s += text(x, y, String(v), { size: R * 0.2, color: ink, weight: 500 });
  }
  if (label) {
    s += text(cx, cy + R * 0.42, 'U/min', { size: R * 0.075, color: ink, weight: 500, ls: R * 0.004, opacity: 0.85 });
    s += text(cx, cy + R * 0.52, '× 1000', { size: R * 0.075, color: ink, weight: 500, ls: R * 0.004, opacity: 0.85 });
  }
  if (model) s += text(cx, cy - R * 0.36, model, { size: R * 0.085, color: o.modelColor || accent, weight: 800, family: 'Archivo', stretch: '125%', ls: R * 0.01 });
  const spec = { role: 'tach', cx, cy, len: R * 0.86, width: R * 0.05, tail: 0.2, color: o.needleColor || '#F3F0E6', min: 0, max: 8, a0: 135, sweep: 270, value };
  const nd = needle(cx, cy, spec.len, angleOf(value, 0, 8, 135, 270), { color: spec.color, width: spec.width });
  const front = hub(cx, cy, R * 0.085, shell.P) + (glass ? shell.front : '');
  return assemble(parts, shell.defs + nd.defs, s, nd.svg, front, [spec], { cx, cy, r, rFace: R });
}

export function speedometer(cx, cy, r, o = {}) {
  const { value = 0, ink = C.phosphor, face = 'black', parts = 'all' } = o;
  const shell = gaugeShell(cx, cy, r, { face });
  const R = shell.rFace;
  const scale = { min: 0, max: 260, ...DEFAULT_SCALE };
  const rOut = R * 0.93;
  let s = shell.back;
  s += `<path d="${tickPath(cx, cy, rOut, R * 0.06, range(10, 250, 20), scale)}" stroke="${ink}" stroke-width="${f(R * 0.013)}" opacity=".85"/>`;
  s += `<path d="${tickPath(cx, cy, rOut, R * 0.12, range(0, 260, 20), scale)}" stroke="${ink}" stroke-width="${f(R * 0.024)}"/>`;
  for (let v = 0; v <= 240; v += 40) {
    const [x, y] = polar(cx, cy, R * 0.66, angleOf(v, 0, 260, 135, 270));
    s += text(x, y, String(v), { size: R * 0.15, color: ink, weight: 500 });
  }
  s += text(cx, cy - R * 0.3, 'km/h', { size: R * 0.085, color: ink, weight: 500, opacity: 0.85 });
  // Odometer window.
  const ow = R * 0.62, oh = R * 0.13, ox = cx - ow / 2, oy = cy + R * 0.34;
  s += `<rect x="${f(ox - R * 0.012)}" y="${f(oy - R * 0.012)}" width="${f(ow + R * 0.024)}" height="${f(oh + R * 0.024)}" rx="${f(R * 0.015)}" fill="#2C2E31"/>`;
  s += `<rect x="${f(ox)}" y="${f(oy)}" width="${f(ow)}" height="${f(oh)}" fill="#050505"/>`;
  const digits = '019730';
  for (let i = 0; i < digits.length; i++) {
    const dx = ox + (ow / digits.length) * (i + 0.5);
    const last = i === digits.length - 1;
    if (last) s += `<rect x="${f(ox + (ow / digits.length) * i)}" y="${f(oy)}" width="${f(ow / digits.length)}" height="${f(oh)}" fill="#E9E6DC"/>`;
    s += text(dx, oy + oh / 2, digits[i], { size: oh * 0.8, color: last ? '#111' : '#EDEBE4', weight: 500 });
    if (i) s += `<line x1="${f(ox + (ow / digits.length) * i)}" y1="${f(oy)}" x2="${f(ox + (ow / digits.length) * i)}" y2="${f(oy + oh)}" stroke="#1F2022" stroke-width="${f(R * 0.006)}"/>`;
  }
  const spec = { role: 'speed', cx, cy, len: R * 0.86, width: R * 0.05, tail: 0.2, color: '#F3F0E6', min: 0, max: 260, a0: 135, sweep: 270, value };
  const nd = needle(cx, cy, spec.len, angleOf(value, 0, 260, 135, 270), { color: spec.color, width: spec.width });
  const front = hub(cx, cy, R * 0.085, shell.P) + shell.front;
  return assemble(parts, shell.defs + nd.defs, s, nd.svg, front, [spec], { cx, cy, r, rFace: R });
}

// Dual instrument: upper arc + lower arc, two needles from a common hub.
function dualGauge(cx, cy, r, o) {
  const { ink = C.phosphor, face = 'black', upper, lower, parts = 'all' } = o;
  const shell = gaugeShell(cx, cy, r, { face });
  const R = shell.rFace;
  const rOut = R * 0.93;
  let s = shell.back;
  let defs = shell.defs;
  for (const g of [upper, lower]) {
    const scale = { min: g.min, max: g.max, a0: g.a0, sweep: g.sweep };
    if (g.red) {
      const a1 = angleOf(g.red[0], g.min, g.max, g.a0, g.sweep);
      const a2 = angleOf(g.red[1], g.min, g.max, g.a0, g.sweep);
      s += `<path d="${band(cx, cy, rOut - R * 0.08, rOut, Math.min(a1, a2), Math.max(a1, a2))}" fill="${C.redline}"/>`;
    }
    if (g.minor) s += `<path d="${tickPath(cx, cy, rOut, R * 0.07, range(g.min, g.max, g.minor), scale)}" stroke="${ink}" stroke-width="${f(R * 0.014)}" opacity=".85"/>`;
    s += `<path d="${tickPath(cx, cy, rOut, R * 0.13, range(g.min, g.max, g.major), scale)}" stroke="${ink}" stroke-width="${f(R * 0.026)}"/>`;
    for (const [v, lab] of g.labels) {
      const [x, y] = polar(cx, cy, R * 0.66, angleOf(v, g.min, g.max, g.a0, g.sweep));
      s += text(x, y, lab, { size: R * 0.15, color: ink, weight: 500 });
    }
    if (g.glyph) s += glyph(g.glyph, { cx, cy: cy + g.glyphDy * R, size: R * 0.24, color: ink, stroke: 1.8 });
    if (g.unit) s += text(cx, cy + g.unitDy * R, g.unit, { size: R * 0.09, color: ink, weight: 500, opacity: 0.85 });
  }
  let needles = '';
  const specs = [];
  for (const g of [upper, lower]) {
    const spec = { role: g.role, cx, cy, len: R * 0.8, width: R * 0.05, tail: 0.12, color: '#F3F0E6', min: g.min, max: g.max, a0: g.a0, sweep: g.sweep, value: g.value };
    const nd = needle(cx, cy, spec.len, angleOf(g.value, g.min, g.max, g.a0, g.sweep), { color: spec.color, width: spec.width, tail: spec.tail });
    needles += nd.svg;
    defs += nd.defs;
    specs.push(spec);
  }
  const front = hub(cx, cy, R * 0.085, shell.P) + shell.front;
  return assemble(parts, defs, s, needles, front, specs, { cx, cy, r, rFace: R });
}

export function oilGauge(cx, cy, r, o = {}) {
  return dualGauge(cx, cy, r, {
    ...o,
    upper: { role: 'oiltemp', min: 25, max: 150, a0: 205, sweep: 130, major: 25, minor: 12.5, red: [125, 150], value: 108,
      labels: [[50, '50'], [100, '100'], [150, '150']], unit: '°C', unitDy: -0.3 },
    lower: { role: 'oilpress', min: 0, max: 10, a0: 155, sweep: -130, major: 2, minor: 1, value: 7.2,
      labels: [[0, '0'], [5, '5'], [10, '10']], unit: 'bar', unitDy: 0.3 },
  });
}

export function fuelGauge(cx, cy, r, o = {}) {
  return dualGauge(cx, cy, r, {
    ...o,
    upper: { role: 'fuel', min: 0, max: 1, a0: 205, sweep: 130, major: 0.25, minor: 0.125, red: [0, 0.125], value: 0.78,
      labels: [[0, '0'], [0.5, '½'], [1, '1']], glyph: 'fuel', glyphDy: -0.3 },
    lower: { role: 'oillevel', min: 0, max: 1, a0: 155, sweep: -130, major: 0.5, minor: 0.25, value: 0.82,
      labels: [[0, 'min'], [1, 'max']], glyph: 'droplet', glyphDy: 0.3 },
  });
}

// Rally-style stopwatch at rest (00:00) — avoids showing a "wrong" wall-clock time.
export function stopwatch(cx, cy, r, o = {}) {
  const { ink = C.phosphor, face = 'black', accent = C.redline, parts = 'all' } = o;
  const shell = gaugeShell(cx, cy, r, { face });
  const R = shell.rFace;
  const scale = { min: 0, max: 60, a0: -90, sweep: 360 };
  const rOut = R * 0.93;
  let s = shell.back;
  s += `<path d="${tickPath(cx, cy, rOut, R * 0.05, range(0, 59.8, 1).filter((v) => v % 5), scale)}" stroke="${ink}" stroke-width="${f(R * 0.012)}" opacity=".8"/>`;
  s += `<path d="${tickPath(cx, cy, rOut, R * 0.12, range(0, 55, 5), scale)}" stroke="${ink}" stroke-width="${f(R * 0.024)}"/>`;
  for (let v = 5; v <= 55; v += 5) {
    const [x, y] = polar(cx, cy, R * 0.7, angleOf(v, 0, 60, -90, 360));
    s += text(x, y, String(v), { size: R * 0.13, color: ink, weight: 500 });
  }
  s += `<polygon points="${f(cx - R * 0.05)},${f(cy - R * 0.76)} ${f(cx + R * 0.05)},${f(cy - R * 0.76)} ${f(cx)},${f(cy - R * 0.66)}" fill="${ink}"/>`;
  // 30-minute register.
  const sx = cx, sy = cy + R * 0.34, sr = R * 0.2;
  s += `<circle cx="${f(sx)}" cy="${f(sy)}" r="${f(sr)}" fill="#0C0D0E" stroke="${ink}" stroke-opacity=".5" stroke-width="${f(R * 0.008)}"/>`;
  s += `<path d="${tickPath(sx, sy, sr * 0.92, sr * 0.2, range(0, 27, 3), { min: 0, max: 30, a0: -90, sweep: 360 })}" stroke="${ink}" stroke-width="${f(R * 0.01)}" opacity=".85"/>`;
  s += text(cx - R * 0.36, cy, '1/5 s', { size: R * 0.07, color: ink, weight: 500, opacity: 0.7 });
  const minSpec = { role: 'stopwatch_min', type: 'line', cx: sx, cy: sy, len: sr * 0.78, width: R * 0.018, tail: 0, color: '#F3F0E6', min: 0, max: 30, a0: -90, sweep: 360, value: 0 };
  const secSpec = { role: 'stopwatch', cx, cy, len: R * 0.9, width: R * 0.035, tail: 0.22, color: accent, min: 0, max: 60, a0: -90, sweep: 360, value: 0 };
  const minHand = `<line x1="${f(sx)}" y1="${f(sy)}" x2="${f(sx)}" y2="${f(sy - minSpec.len)}" stroke="${minSpec.color}" stroke-width="${f(minSpec.width)}" stroke-linecap="round"/>`;
  const nd = needle(cx, cy, secSpec.len, -90, { color: accent, width: secSpec.width, tail: secSpec.tail });
  const front = hub(cx, cy, R * 0.07, shell.P) + shell.front;
  return assemble(parts, shell.defs + nd.defs, s, minHand + nd.svg, front, [minSpec, secSpec], { cx, cy, r, rFace: R });
}

// ---------------------------------------------------------------------------------------------
// Icon-sized gauge: bezel, face, tick ring, red zone, and a glyph or character in the middle.
// ---------------------------------------------------------------------------------------------
export function gaugeIcon(size, { glyphName, char, face = 'black', accent = C.redline, ink, glyphScale = 1 } = {}) {
  const c = size / 2;
  const r = size / 2 - size * 0.004;
  const isWhite = face === 'white';
  const legend = ink || (isWhite ? C.ink : C.phosphor);
  const shell = gaugeShell(c, c, r, { face, bezel: 0.1, hood: false });
  const R = shell.rFace;
  const scale = { min: 0, max: 8, ...DEFAULT_SCALE };
  const rOut = R * 0.9;
  let s = shell.back;
  s += `<path d="${band(c, c, rOut - R * 0.075, rOut, angleOf(7, 0, 8, 135, 270), angleOf(8, 0, 8, 135, 270))}" fill="${accent}"/>`;
  s += `<path d="${tickPath(c, c, rOut, R * 0.075, range(0, 8, 1), scale)}" stroke="${legend}" stroke-width="${f(R * 0.03)}" opacity="${isWhite ? 0.9 : 0.75}"/>`;
  s += `<path d="${tickPath(c, c, rOut, R * 0.045, range(0.5, 7.5, 1), scale)}" stroke="${legend}" stroke-width="${f(R * 0.022)}" opacity="${isWhite ? 0.7 : 0.55}"/>`;
  if (glyphName) {
    s += glyph(glyphName, { cx: c, cy: c, size: R * 0.98 * glyphScale, color: legend, stroke: 1.7 });
  } else if (char) {
    const long = char.length > 1;
    s += text(c, c + R * 0.02, char, { size: R * (long ? 0.72 : 0.9), color: legend, weight: 600, family: NUM_FONT });
  }
  s += shell.front;
  return { defs: shell.defs, svg: `<g>${s}</g>` };
}

export { angleOf, range, arc };
