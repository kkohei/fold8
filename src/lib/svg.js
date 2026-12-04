// Small SVG geometry helpers shared by every generator.
export const f = (n) => (Number.isInteger(n) ? String(n) : (Math.round(n * 100) / 100).toString());
export const rad = (d) => (d * Math.PI) / 180;

export function polar(cx, cy, r, deg) {
  return [cx + r * Math.cos(rad(deg)), cy + r * Math.sin(rad(deg))];
}

// Arc along a circle from angle a0 to a1 (degrees, SVG orientation: 0 = right, 90 = down).
export function arc(cx, cy, r, a0, a1) {
  const [x0, y0] = polar(cx, cy, r, a0);
  const [x1, y1] = polar(cx, cy, r, a1);
  const large = Math.abs(a1 - a0) > 180 ? 1 : 0;
  const sweep = a1 > a0 ? 1 : 0;
  return `M${f(x0)} ${f(y0)}A${f(r)} ${f(r)} 0 ${large} ${sweep} ${f(x1)} ${f(y1)}`;
}

// Annular sector (a thick arc band) between radii r0 < r1, angles a0 < a1.
export function band(cx, cy, r0, r1, a0, a1) {
  const [ax, ay] = polar(cx, cy, r1, a0);
  const [bx, by] = polar(cx, cy, r1, a1);
  const [qx, qy] = polar(cx, cy, r0, a1);
  const [dx, dy] = polar(cx, cy, r0, a0);
  const large = Math.abs(a1 - a0) > 180 ? 1 : 0;
  return `M${f(ax)} ${f(ay)}A${f(r1)} ${f(r1)} 0 ${large} 1 ${f(bx)} ${f(by)}L${f(qx)} ${f(qy)}A${f(r0)} ${f(r0)} 0 ${large} 0 ${f(dx)} ${f(dy)}Z`;
}

export function ring(cx, cy, r0, r1) {
  // Even-odd donut path.
  return `M${f(cx - r1)} ${f(cy)}a${f(r1)} ${f(r1)} 0 1 0 ${f(2 * r1)} 0a${f(r1)} ${f(r1)} 0 1 0 ${f(-2 * r1)} 0Z`
    + `M${f(cx - r0)} ${f(cy)}a${f(r0)} ${f(r0)} 0 1 0 ${f(2 * r0)} 0a${f(r0)} ${f(r0)} 0 1 0 ${f(-2 * r0)} 0Z`;
}

let uid = 0;
export const uidOf = (p = 'g') => `${p}${(++uid).toString(36)}`;

export function stops(list) {
  return list.map(([o, c, op]) => `<stop offset="${o}" stop-color="${c}"${op !== undefined ? ` stop-opacity="${op}"` : ''}/>`).join('');
}

// Polished-metal gradient. angle = direction of the light streaks.
const CHROME = [
  [0, '#FFFFFF'], [0.14, '#E6E9EC'], [0.3, '#A2A8AF'], [0.46, '#F6F7F8'],
  [0.58, '#C3C8CE'], [0.74, '#737A82'], [0.88, '#A9AEB5'], [1, '#DDE0E4'],
];
export function chromeGradient(id, { angle = 45, reverse = false, list = CHROME } = {}) {
  const s = reverse ? list.map(([o, c]) => [1 - o, c]).reverse() : list;
  return `<linearGradient id="${id}" x1="0" y1="0" x2="1" y2="1" gradientTransform="rotate(${angle - 45} .5 .5)">${stops(s)}</linearGradient>`;
}

// Inset shadow filter (darkens the inner edges of a shape).
export function insetShadow(id, { dx = 0, dy = 4, blur = 6, color = '#000', opacity = 0.55 } = {}) {
  return `<filter id="${id}" x="-20%" y="-20%" width="140%" height="140%">
  <feFlood flood-color="${color}" flood-opacity="${opacity}"/>
  <feComposite in2="SourceAlpha" operator="out"/>
  <feGaussianBlur stdDeviation="${blur}"/>
  <feOffset dx="${dx}" dy="${dy}" result="s"/>
  <feComposite in="s" in2="SourceAlpha" operator="in" result="inner"/>
  <feMerge><feMergeNode in="SourceGraphic"/><feMergeNode in="inner"/></feMerge></filter>`;
}

export function dropShadow(id, { dx = 0, dy = 10, blur = 18, color = '#000', opacity = 0.35 } = {}) {
  return `<filter id="${id}" x="-30%" y="-30%" width="160%" height="160%">
  <feDropShadow dx="${dx}" dy="${dy}" stdDeviation="${blur}" flood-color="${color}" flood-opacity="${opacity}"/></filter>`;
}

export function svgDoc(w, h, inner, { defs = '' } = {}) {
  return `<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" width="${w}" height="${h}" viewBox="0 0 ${w} ${h}">${defs ? `<defs>${defs}</defs>` : ''}${inner}</svg>`;
}

export function esc(s) {
  return String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
}
