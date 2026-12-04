// Dark lock screens: basket-weave leatherette dash with the five-dial cluster ("Instrumente")
// or a single large tachometer ("Drehzahl").
import { f, svgDoc, stops, uidOf, dropShadow } from '../lib/svg.js';
import { tachometer, speedometer, oilGauge, fuelGauge, stopwatch } from '../lib/gauge.js';
import { C } from '../lib/theme.js';

export function leatherette(W, H, { P = uidOf('lt'), u = Math.max(W, H) / 64, glow = [0.5, 0.6] } = {}) {
  const g = u * 0.07;
  const half = u / 2;
  const strandH = (x, y) => `<rect x="${f(x + g)}" y="${f(y + g)}" width="${f(u - 2 * g)}" height="${f(half - 2 * g)}" rx="${f(half * 0.4)}" fill="url(#${P}sh)"/>`;
  const strandV = (x, y) => `<rect x="${f(x + g)}" y="${f(y + g)}" width="${f(half - 2 * g)}" height="${f(u - 2 * g)}" rx="${f(half * 0.4)}" fill="url(#${P}sv)"/>`;
  const cellH = (x, y) => strandH(x, y) + strandH(x, y + half);
  const cellV = (x, y) => strandV(x, y) + strandV(x + half, y);
  const defs = `
  <linearGradient id="${P}sh" x1="0" y1="0" x2="0" y2="1">${stops([[0, '#262628'], [0.45, '#1A1A1C'], [1, '#0F0F10']])}</linearGradient>
  <linearGradient id="${P}sv" x1="0" y1="0" x2="1" y2="0">${stops([[0, '#232325'], [0.45, '#18181A'], [1, '#0E0E0F']])}</linearGradient>
  <pattern id="${P}weave" patternUnits="userSpaceOnUse" width="${f(2 * u)}" height="${f(2 * u)}">
    <rect width="${f(2 * u)}" height="${f(2 * u)}" fill="#08080A"/>
    ${cellH(0, 0)}${cellV(u, 0)}${cellV(0, u)}${cellH(u, u)}
  </pattern>
  <radialGradient id="${P}vig" cx="${glow[0]}" cy="${glow[1]}" r=".75">${stops([[0, '#000', 0], [0.55, '#000', 0.35], [1, '#000', 0.88]])}</radialGradient>
  <radialGradient id="${P}glow" cx="${glow[0]}" cy="${glow[1]}" r=".5">${stops([[0, '#FFF4DE', 0.07], [1, '#FFF4DE', 0]])}</radialGradient>`;
  const svg = `<rect width="${W}" height="${H}" fill="url(#${P}weave)"/>
  <rect width="${W}" height="${H}" fill="url(#${P}glow)"/>
  <rect width="${W}" height="${H}" fill="url(#${P}vig)"/>`;
  return { defs, svg };
}

export function instrumente(W, H, { accent } = {}) {
  const yc = H * (H > W ? 0.63 : 0.6);
  const lt = leatherette(W, H, { glow: [0.5, yc / H] });
  const rt = Math.min((W * 0.94) / 8.68, H * 0.2);
  const r2 = rt * 0.86, r3 = rt * 0.76, gap = rt * 0.05;
  const xc = W / 2;
  const x2 = rt + gap + r2, x3 = x2 + r2 + gap + r3;
  const P = uidOf('ck');
  const ds = dropShadow(`${P}ds`, { dy: rt * 0.07, blur: rt * 0.07, opacity: 0.75 });
  const parts = [
    [fuelGauge(xc - x3, yc + rt * 0.16, r3), 0],
    [stopwatch(xc + x3, yc + rt * 0.16, r3, { accent: C.redline }), 0],
    [oilGauge(xc - x2, yc + rt * 0.05, r2), 0],
    [speedometer(xc + x2, yc + rt * 0.05, r2), 0],
    [tachometer(xc, yc, rt, { model: '2.7', modelColor: accent?.onDark || C.redline, markerColor: accent?.onDark || C.redline }), 0],
  ];
  let defs = lt.defs + ds;
  let body = lt.svg;
  for (const [p] of parts) {
    defs += p.defs;
    body += `<g filter="url(#${P}ds)">${p.svg}</g>`;
  }
  return { svg: svgDoc(W, H, body, { defs }) };
}

export function drehzahl(W, H, { accent } = {}) {
  const tall = H > W;
  // Keep the top ~30% free for the lock-screen clock and date.
  const r = tall ? Math.min(W * 0.52, H * 0.34) : H * 0.36;
  const cx = W / 2;
  const cy = tall ? Math.max(H * 0.3 + r * 1.02, H * 0.56) : H * 0.62;
  const lt = leatherette(W, H, { glow: [0.5, cy / H] });
  const P = uidOf('dz');
  const ds = dropShadow(`${P}ds`, { dy: r * 0.05, blur: r * 0.06, opacity: 0.8 });
  const t = tachometer(cx, cy, r, { model: '2.7', modelColor: accent?.onDark || C.redline, markerColor: accent?.onDark || C.redline });
  return { svg: svgDoc(W, H, `${lt.svg}<g filter="url(#${P}ds)">${t.svg}</g>`, { defs: lt.defs + ds + t.defs }) };
}
