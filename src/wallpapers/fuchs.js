// "Fuchs" — close-up of the rear quarter: body panel, wheel arch, five-spoke wheel,
// and the livery stripe stopping just short of the arch.
import { f, svgDoc, stops } from '../lib/svg.js';
import { wheel } from '../lib/wheel.js';
import { paintDefs, paintBase, paintGloss } from './paint.js';

export function fuchsLayout(W, H, screen) {
  const isMain = screen === 'main';
  const tall = H > W;
  let cx, cy, R;
  if (isMain) {
    R = tall ? W * 0.36 : H * 0.44;
    cx = W * (tall ? 0.6 : 0.63);
    cy = H * (tall ? 0.9 : 0.97);
  } else {
    // Hub sits above the dock row so dock icons overlap tyre/rim rather than the centre cap.
    R = W * 0.45;
    cx = W * 0.78;
    cy = H * 0.8;
  }
  return { cx, cy, R, rArch: R * 1.075, archCy: cy - R * 0.03 };
}

// layers: 'all' (default) | 'bg' (everything except the turning wheel parts, the centre cap and
// the arch shade) | 'spin' | 'top' (centre cap + arch shade). Used by the companion live wallpaper.
export function fuchsWall(W, H, { screen, body = 'weiss', accent, layers = 'all' }) {
  const { defs: pdefs, P, dark } = paintDefs(W, H, body);
  const color = dark ? accent.onDark : accent.hex;
  const { cx, cy, R, rArch, archCy } = fuchsLayout(W, H, screen);
  const stripeH = R * 0.085;
  const stripeY = cy - R * 0.5;
  const gap = R * 0.035;
  const wheelParts = { all: 'all', bg: 'base', spin: 'spin', top: 'top' }[layers];
  const wh = wheel(cx, cy, R, { accent: color, rotation: -90 + 12, parts: wheelParts });
  const defs = `${pdefs}${wh.defs}
  <mask id="${P}body" maskUnits="userSpaceOnUse" x="0" y="0" width="${W}" height="${H}">
    <rect width="${W}" height="${H}" fill="#fff"/><circle cx="${f(cx)}" cy="${f(archCy)}" r="${f(rArch)}" fill="#000"/></mask>
  <mask id="${P}stripe" maskUnits="userSpaceOnUse" x="0" y="0" width="${W}" height="${H}">
    <rect width="${W}" height="${H}" fill="#fff"/><circle cx="${f(cx)}" cy="${f(archCy)}" r="${f(rArch + gap)}" fill="#000"/></mask>
  <radialGradient id="${P}well" gradientUnits="userSpaceOnUse" cx="${f(cx)}" cy="${f(archCy)}" r="${f(rArch)}">${stops([[0, '#0B0B0B'], [0.9, '#070707'], [1, '#020202']])}</radialGradient>
  <radialGradient id="${P}flare" gradientUnits="userSpaceOnUse" cx="${f(cx)}" cy="${f(archCy)}" r="${f(rArch * 1.5)}">${stops(dark
    ? [[0.66, '#FFFFFF', 0], [0.7, '#FFFFFF', 0.07], [0.8, '#FFFFFF', 0.02], [0.86, '#000000', 0.18], [1, '#000000', 0]]
    : [[0.66, '#FFFFFF', 0], [0.7, '#FFFFFF', 0.7], [0.8, '#FFFFFF', 0.15], [0.86, '#5E5A52', 0.07], [1, '#5E5A52', 0]])}</radialGradient>
  <linearGradient id="${P}shade" gradientUnits="userSpaceOnUse" x1="0" y1="${f(cy - R)}" x2="0" y2="${f(cy)}">${stops([[0, '#000', 0.55], [0.45, '#000', 0.12], [1, '#000', 0]])}</linearGradient>`;
  const shade = `<circle cx="${f(cx)}" cy="${f(cy)}" r="${f(R)}" fill="url(#${P}shade)"/>`;
  if (layers === 'spin') return { svg: svgDoc(W, H, wh.svg, { defs }) };
  if (layers === 'top') return { svg: svgDoc(W, H, wh.svg + shade, { defs }) };
  const inner = `
  <circle cx="${f(cx)}" cy="${f(archCy)}" r="${f(rArch)}" fill="url(#${P}well)"/>
  ${wh.svg}
  ${layers === 'all' ? shade : ''}
  <g mask="url(#${P}body)">
    ${paintBase(W, H, P)}
    <rect x="-10" y="${f(stripeY)}" width="${f(cx + 10)}" height="${f(stripeH)}" fill="${color}" mask="url(#${P}stripe)"/>
    <rect width="${W}" height="${H}" fill="url(#${P}flare)"/>
    ${paintGloss(W, H, P, dark)}
    <circle cx="${f(cx)}" cy="${f(archCy)}" r="${f(rArch + R * 0.004)}" fill="none" stroke="#000" stroke-opacity="${dark ? 0.6 : 0.22}" stroke-width="${f(R * 0.008)}"/>
    <circle cx="${f(cx)}" cy="${f(archCy)}" r="${f(rArch + R * 0.013)}" fill="none" stroke="#FFFFFF" stroke-opacity="${dark ? 0.14 : 0.85}" stroke-width="${f(R * 0.007)}"/>
  </g>`;
  return { svg: svgDoc(W, H, inner, { defs }) };
}
