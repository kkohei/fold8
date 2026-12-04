// Painted body panel: base colour, horizon reflection and a soft skylight streak,
// so a flat field reads as a glossy 1970s body side.
import { f, stops, uidOf } from '../lib/svg.js';
import { C } from '../lib/theme.js';

export function paintDefs(W, H, body, P = uidOf('pt')) {
  const dark = body === 'schwarz';
  const base = dark
    ? stops([[0, '#1E1F21'], [0.55, '#151618'], [1, '#0B0B0C']])
    : stops([[0, C.weissHi], [0.55, C.weiss], [1, C.weissLo]]);
  const horizon = dark
    ? stops([[0, '#FFFFFF', 0], [0.4, '#FFFFFF', 0.035], [0.5, '#FFFFFF', 0.075], [0.53, '#000000', 0.2], [1, '#000000', 0.05]])
    : stops([[0, '#FFFFFF', 0], [0.4, '#FFFFFF', 0.25], [0.5, '#FFFFFF', 0.55], [0.53, '#6B675E', 0.08], [1, '#6B675E', 0.02]]);
  const defs = `
  <linearGradient id="${P}b" x1="0" y1="0" x2="0" y2="1">${base}</linearGradient>
  <linearGradient id="${P}h" x1="0" y1="0" x2="0" y2="1">${horizon}</linearGradient>
  <filter id="${P}blur" x="-50%" y="-50%" width="200%" height="200%"><feGaussianBlur stdDeviation="${f(Math.max(W, H) * 0.035)}"/></filter>
  <filter id="${P}blur2" x="-50%" y="-50%" width="200%" height="200%"><feGaussianBlur stdDeviation="${f(Math.max(W, H) * 0.008)}"/></filter>`;
  return { defs, P, dark };
}

export function paintBase(W, H, P) {
  return `<rect width="${W}" height="${H}" fill="url(#${P}b)"/>`;
}

// Reflections live on the clear coat, so they are drawn over decals as well.
export function paintGloss(W, H, P, dark) {
  const L = Math.max(W, H);
  const cx = W * 0.62, cy = H * 0.34;
  return `
  <rect width="${W}" height="${H}" fill="url(#${P}h)"/>
  <g transform="rotate(-24 ${f(cx)} ${f(cy)})">
    <rect x="${f(cx - L)}" y="${f(cy - L * 0.06)}" width="${f(L * 2)}" height="${f(L * 0.12)}" fill="#FFFFFF" opacity="${dark ? 0.05 : 0.32}" filter="url(#${P}blur)"/>
    <rect x="${f(cx - L)}" y="${f(cy + L * 0.1)}" width="${f(L * 2)}" height="${f(L * 0.012)}" fill="#FFFFFF" opacity="${dark ? 0.04 : 0.35}" filter="url(#${P}blur2)"/>
  </g>`;
}
