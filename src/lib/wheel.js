// Five-spoke forged-alloy wheel in the 1970s idiom: polished spokes and lip, colour-matched
// recesses, black tyre with low-contrast sidewall lettering. Drawn from scratch.
import { f, polar, uidOf, stops, chromeGradient, insetShadow } from './svg.js';

// Outline of one recess ("petal"): a rounded triangle — small rounded apex toward the hub,
// two rounded outer corners, and an outer edge concentric with the rim.
function tangentPoints(c1, r1, c2, r2, side) {
  const dx = c2[0] - c1[0], dy = c2[1] - c1[1];
  const d = Math.hypot(dx, dy);
  const ux = dx / d, uy = dy / d;
  const g = Math.acos((r1 - r2) / d) * side;
  const nx = ux * Math.cos(g) - uy * Math.sin(g);
  const ny = ux * Math.sin(g) + uy * Math.cos(g);
  return [[c1[0] + r1 * nx, c1[1] + r1 * ny], [c2[0] + r2 * nx, c2[1] + r2 * ny]];
}

function petalPath(cx, cy, R, dirDeg) {
  const ra = 0.03 * R, rA = 0.205 * R; // apex circle radius / centre distance
  const rc = 0.062 * R, rO = 0.495 * R; // outer corner radius / outer edge radius
  const phi = 17.5; // angular position of the corner circle centres
  const P = (r, a) => [r * Math.cos((a * Math.PI) / 180), r * Math.sin((a * Math.PI) / 180)];
  const apex = [rA, 0];
  const cA = P(rO - rc, phi); // y > 0 side
  const cB = P(rO - rc, -phi);
  const [a1, a2] = tangentPoints(apex, ra, cA, rc, 1); // side A
  const [b2, b1] = tangentPoints(cB, rc, apex, ra, 1); // side B (reversed order)
  const qA = P(rO, phi), qB = P(rO, -phi);
  const rot = ([x, y]) => {
    const t = (dirDeg * Math.PI) / 180;
    return `${f(cx + x * Math.cos(t) - y * Math.sin(t))} ${f(cy + x * Math.sin(t) + y * Math.cos(t))}`;
  };
  return `M${rot(a1)}L${rot(a2)}A${f(rc)} ${f(rc)} 0 0 0 ${rot(qA)}A${f(rO)} ${f(rO)} 0 0 0 ${rot(qB)}`
    + `A${f(rc)} ${f(rc)} 0 0 0 ${rot(b2)}L${rot(b1)}A${f(ra)} ${f(ra)} 0 0 0 ${rot(a1)}Z`;
}

function hexagon(cx, cy, r, rotDeg = 0) {
  const pts = [];
  for (let i = 0; i < 6; i++) pts.push(polar(cx, cy, r, rotDeg + i * 60));
  return pts.map(([x, y]) => `${f(x)},${f(y)}`).join(' ');
}

// parts: 'all' (default) | 'base' (tyre, lip and face: rotationally symmetric, lit from a fixed
// direction) | 'spin' (lettering, recesses, spokes, lug nuts: everything that turns) | 'top'
// (centre cap). The companion app spins the 'spin' layer between the other two.
export function wheel(cx, cy, R, { accent = '#C8202B', rotation = -90, tyreText = '215/60 VR 15', P = uidOf('wh'), parts = 'all' } = {}) {
  const rLip = 0.6 * R, rFace = 0.535 * R;
  const defs = `
  <radialGradient id="${P}t" gradientUnits="userSpaceOnUse" cx="${f(cx)}" cy="${f(cy)}" r="${f(R)}">${stops([
    [0, '#1D1D1D'], [0.6, '#212121'], [0.665, '#303030'], [0.79, '#272727'], [0.93, '#1B1B1B'], [1, '#121212']])}</radialGradient>
  <linearGradient id="${P}tl" x1="0" y1="0" x2="1" y2="1">${stops([[0, '#FFFFFF', 0.08], [0.5, '#FFFFFF', 0], [1, '#000000', 0.25]])}</linearGradient>
  ${chromeGradient(`${P}lip`, { angle: 40 })}
  ${chromeGradient(`${P}lip2`, { angle: 40, reverse: true })}
  <linearGradient id="${P}face" x1="0" y1="0" x2="1" y2="1">${stops([
    [0, '#F2F3F5'], [0.25, '#CDD1D6'], [0.5, '#E4E6E9'], [0.72, '#A4AAB1'], [1, '#C9CDD2']])}</linearGradient>
  <radialGradient id="${P}rec" cx=".5" cy=".45" r=".6">${stops([[0, accent], [1, accent]])}</radialGradient>
  <linearGradient id="${P}recShade" x1="0" y1="0" x2="1" y2="1">${stops([[0, '#FFFFFF', 0.18], [0.45, '#FFFFFF', 0], [1, '#000000', 0.28]])}</linearGradient>
  ${insetShadow(`${P}in`, { dx: R * 0.006, dy: R * 0.012, blur: R * 0.012, opacity: 0.7 })}
  <radialGradient id="${P}cap" cx=".38" cy=".32" r=".75">${stops([[0, '#FFFFFF'], [0.35, '#D8DCE0'], [0.8, '#8A9097'], [1, '#5E646B']])}</radialGradient>
  <path id="${P}arcA" d="M${f(cx - 0.8 * R)} ${f(cy)}A${f(0.8 * R)} ${f(0.8 * R)} 0 0 1 ${f(cx + 0.8 * R)} ${f(cy)}"/>
  <path id="${P}arcB" d="M${f(cx + 0.83 * R)} ${f(cy)}A${f(0.83 * R)} ${f(0.83 * R)} 0 0 1 ${f(cx - 0.83 * R)} ${f(cy)}"/>`;

  let s = '';
  let spin = '';
  // Tyre.
  s += `<circle cx="${f(cx)}" cy="${f(cy)}" r="${f(R)}" fill="url(#${P}t)"/>`;
  s += `<circle cx="${f(cx)}" cy="${f(cy)}" r="${f(R)}" fill="url(#${P}tl)"/>`;
  // Rim lip: outer bevel, inner bevel, dark seam.
  s += `<circle cx="${f(cx)}" cy="${f(cy)}" r="${f(rLip)}" fill="#0C0C0C"/>`;
  s += `<circle cx="${f(cx)}" cy="${f(cy)}" r="${f(rLip - R * 0.006)}" fill="url(#${P}lip)"/>`;
  s += `<circle cx="${f(cx)}" cy="${f(cy)}" r="${f(rFace + R * 0.022)}" fill="url(#${P}lip2)"/>`;
  s += `<circle cx="${f(cx)}" cy="${f(cy)}" r="${f(rFace + R * 0.004)}" fill="#3B3F44"/>`;
  // Face.
  s += `<circle cx="${f(cx)}" cy="${f(cy)}" r="${f(rFace)}" fill="url(#${P}face)"/>`;
  const base = s;
  s = '';
  if (tyreText) {
    const ts = `font-family="Michroma" font-size="${f(R * 0.06)}" letter-spacing="${f(R * 0.012)}" fill="#454545"`;
    s += `<text ${ts}><textPath href="#${P}arcA" startOffset="50%" text-anchor="middle">${tyreText}</textPath></text>`;
    s += `<text ${ts} opacity=".8"><textPath href="#${P}arcB" startOffset="50%" text-anchor="middle">RADIAL · TUBELESS</textPath></text>`;
  }
  // Recesses.
  let petals = '';
  for (let i = 0; i < 5; i++) petals += petalPath(cx, cy, R, rotation + 36 + i * 72);
  s += `<path d="${petals}" fill="${accent}" filter="url(#${P}in)"/>`;
  s += `<path d="${petals}" fill="url(#${P}recShade)"/>`;
  // Spoke ridges: faint highlight down the middle of each spoke.
  for (let i = 0; i < 5; i++) {
    const a = rotation + i * 72;
    const [x1, y1] = polar(cx, cy, 0.2 * R, a);
    const [x2, y2] = polar(cx, cy, 0.5 * R, a);
    s += `<line x1="${f(x1)}" y1="${f(y1)}" x2="${f(x2)}" y2="${f(y2)}" stroke="#FFFFFF" stroke-opacity=".45" stroke-width="${f(R * 0.01)}" stroke-linecap="round"/>`;
  }
  // Hub ring, lug nuts and centre cap.
  s += `<circle cx="${f(cx)}" cy="${f(cy)}" r="${f(0.205 * R)}" fill="none" stroke="#000" stroke-opacity=".18" stroke-width="${f(R * 0.006)}"/>`;
  for (let i = 0; i < 5; i++) {
    const [nx, ny] = polar(cx, cy, 0.168 * R, rotation + i * 72);
    s += `<polygon points="${hexagon(nx + R * 0.004, ny + R * 0.006, 0.032 * R, rotation + i * 72)}" fill="#000" opacity=".35"/>`;
    s += `<polygon points="${hexagon(nx, ny, 0.032 * R, rotation + i * 72)}" fill="url(#${P}cap)" stroke="#3E4349" stroke-width="${f(R * 0.003)}"/>`;
    s += `<circle cx="${f(nx)}" cy="${f(ny)}" r="${f(0.012 * R)}" fill="#2A2D31"/>`;
  }
  spin = s;
  s = '';
  s += `<circle cx="${f(cx + R * 0.005)}" cy="${f(cy + R * 0.009)}" r="${f(0.118 * R)}" fill="#000" opacity=".35"/>`;
  s += `<circle cx="${f(cx)}" cy="${f(cy)}" r="${f(0.118 * R)}" fill="#1B1C1E"/>`;
  s += `<circle cx="${f(cx)}" cy="${f(cy)}" r="${f(0.106 * R)}" fill="url(#${P}cap)"/>`;
  s += `<circle cx="${f(cx)}" cy="${f(cy)}" r="${f(0.07 * R)}" fill="none" stroke="${accent}" stroke-width="${f(R * 0.008)}" opacity=".9"/>`;
  const top = s;
  const out = { base, spin, top, all: base + spin + top }[parts];
  return { defs, svg: `<g>${out}</g>` };
}
