// Sprites for the car-stereo widget: dual-concentric knob (fluted skirt + knurled chrome cap),
// chrome piano keys with engraved symbols, and the brushed faceplate tile. Original drawings in
// the idiom of early-70s German in-dash radios (no maker names or logos).
import { f, polar, stops, chromeGradient, svgDoc } from '../lib/svg.js';

export function knobSvg(S) {
  const c = S / 2;
  const R = S * 0.42;
  const defs = `
  <filter id="ks" x="-30%" y="-30%" width="160%" height="160%"><feGaussianBlur stdDeviation="${f(S * 0.022)}"/></filter>
  <radialGradient id="skirt" cx=".42" cy=".36" r=".7">${stops([[0, '#34353A'], [0.6, '#1A1B1D'], [1, '#08080A']])}</radialGradient>
  <linearGradient id="skirtRim" x1="0" y1="0" x2="1" y2="1">${stops([[0, '#FFFFFF', 0.35], [0.5, '#FFFFFF', 0.04], [1, '#000000', 0.5]])}</linearGradient>
  ${chromeGradient('chrome', { angle: 45 })}
  <radialGradient id="top" cx=".36" cy=".3" r=".85">${stops([[0, '#FBFBFC'], [0.45, '#D9DCE0'], [0.85, '#A5ABB2'], [1, '#8E949C']])}</radialGradient>
  <linearGradient id="spun" x1="0" y1="0" x2="1" y2="1">${stops([[0, '#FFFFFF', 0], [0.3, '#FFFFFF', 0.35], [0.5, '#FFFFFF', 0], [0.7, '#000000', 0.12], [1, '#000000', 0]])}</linearGradient>
  <radialGradient id="cap" cx=".4" cy=".32" r=".8">${stops([[0, '#3A3C40'], [0.55, '#17181A'], [1, '#060607']])}</radialGradient>`;
  let s = `<circle cx="${f(c + S * 0.018)}" cy="${f(c + S * 0.034)}" r="${f(R)}" fill="#000" opacity=".6" filter="url(#ks)"/>`;
  s += `<circle cx="${f(c)}" cy="${f(c)}" r="${f(R)}" fill="url(#skirt)"/>`;
  // Flutes on the skirt.
  const nF = 64;
  for (let i = 0; i < nF; i++) {
    const a = (i / nF) * 360;
    const [x1, y1] = polar(c, c, R * 0.8, a);
    const [x2, y2] = polar(c, c, R * 0.975, a);
    const lit = Math.cos(((a + 135) * Math.PI) / 180) * 0.5 + 0.5; // brighter toward upper left
    s += `<line x1="${f(x1)}" y1="${f(y1)}" x2="${f(x2)}" y2="${f(y2)}" stroke="#FFFFFF" stroke-opacity="${f(0.05 + lit * 0.16)}" stroke-width="${f(S * 0.006)}"/>`;
    const [x3, y3] = polar(c, c, R * 0.8, a + 360 / nF / 2);
    const [x4, y4] = polar(c, c, R * 0.975, a + 360 / nF / 2);
    s += `<line x1="${f(x3)}" y1="${f(y3)}" x2="${f(x4)}" y2="${f(y4)}" stroke="#000" stroke-opacity=".55" stroke-width="${f(S * 0.006)}"/>`;
  }
  s += `<circle cx="${f(c)}" cy="${f(c)}" r="${f(R * 0.985)}" fill="none" stroke="url(#skirtRim)" stroke-width="${f(S * 0.012)}"/>`;
  s += `<circle cx="${f(c)}" cy="${f(c)}" r="${f(R * 0.79)}" fill="#050506"/>`;
  // Chrome cap with knurled edge.
  s += `<circle cx="${f(c)}" cy="${f(c)}" r="${f(R * 0.76)}" fill="url(#chrome)"/>`;
  const nK = 120;
  for (let i = 0; i < nK; i++) {
    const a = (i / nK) * 360;
    const [x1, y1] = polar(c, c, R * 0.655, a);
    const [x2, y2] = polar(c, c, R * 0.755, a);
    s += `<line x1="${f(x1)}" y1="${f(y1)}" x2="${f(x2)}" y2="${f(y2)}" stroke="${i % 2 ? '#000' : '#FFF'}" stroke-opacity="${i % 2 ? 0.28 : 0.5}" stroke-width="${f(S * 0.0045)}"/>`;
  }
  s += `<circle cx="${f(c)}" cy="${f(c)}" r="${f(R * 0.645)}" fill="#6D737B"/>`;
  s += `<circle cx="${f(c)}" cy="${f(c)}" r="${f(R * 0.63)}" fill="url(#top)"/>`;
  for (let i = 1; i <= 7; i++) {
    s += `<circle cx="${f(c)}" cy="${f(c)}" r="${f(R * (0.3 + i * 0.045))}" fill="none" stroke="#000" stroke-opacity=".05" stroke-width="${f(S * 0.002)}"/>`;
  }
  s += `<circle cx="${f(c)}" cy="${f(c)}" r="${f(R * 0.63)}" fill="url(#spun)"/>`;
  // Centre cap.
  s += `<circle cx="${f(c)}" cy="${f(c)}" r="${f(R * 0.3)}" fill="#8D939A"/>`;
  s += `<circle cx="${f(c)}" cy="${f(c)}" r="${f(R * 0.285)}" fill="url(#cap)"/>`;
  return svgDoc(S, S, s, { defs });
}

// Symbols are drawn as filled paths inside a box of height s centred on (cx, cy).
function symbolPath(sym, cx, cy, s) {
  const tri = (x, dir) => (dir > 0
    ? `M${f(x)} ${f(cy - s / 2)}L${f(x + s * 0.62)} ${f(cy)}L${f(x)} ${f(cy + s / 2)}Z`
    : `M${f(x)} ${f(cy - s / 2)}L${f(x - s * 0.62)} ${f(cy)}L${f(x)} ${f(cy + s / 2)}Z`);
  const bar = (x, w) => `M${f(x)} ${f(cy - s / 2)}h${f(w)}v${f(s)}h${f(-w)}Z`;
  const bw = s * 0.16;
  switch (sym) {
    case 'prev': {
      const w = bw + s * 0.62 * 2;
      const x0 = cx - w / 2;
      return bar(x0, bw) + tri(x0 + bw + s * 0.62, -1) + tri(x0 + bw + s * 1.24, -1);
    }
    case 'next': {
      const w = bw + s * 0.62 * 2;
      const x0 = cx - w / 2;
      return tri(x0, 1) + tri(x0 + s * 0.62, 1) + bar(x0 + s * 1.24, bw);
    }
    case 'play': {
      const w = s * 0.62 + s * 0.22 + bw * 2 + s * 0.12;
      const x0 = cx - w / 2;
      const xb = x0 + s * 0.62 + s * 0.22;
      return tri(x0, 1) + bar(xb, bw) + bar(xb + bw + s * 0.12, bw);
    }
    case 'minus':
      return `M${f(cx - s * 0.5)} ${f(cy - bw / 2)}h${f(s)}v${f(bw)}h${f(-s)}Z`;
    case 'plus':
      return `M${f(cx - s * 0.5)} ${f(cy - bw / 2)}h${f(s)}v${f(bw)}h${f(-s)}Z`
        + `M${f(cx - bw / 2)} ${f(cy - s * 0.5)}h${f(bw)}v${f(s)}h${f(-bw)}Z`;
    default:
      return '';
  }
}

export const KEY_SYMBOLS = ['prev', 'play', 'next', 'minus', 'plus'];

export function keySvg(w, h, sym, down) {
  const pad = h * 0.08;
  const kw = w - pad * 2, kh = h - pad * 2.2;
  const x = pad, y = pad * 0.7 + (down ? h * 0.045 : 0);
  const r = kh * 0.12;
  const defs = `
  <filter id="sh" x="-20%" y="-20%" width="140%" height="160%"><feGaussianBlur stdDeviation="${f(h * (down ? 0.02 : 0.035))}"/></filter>
  <linearGradient id="body" x1="0" y1="0" x2="0" y2="1">${stops(down
    ? [[0, '#C9CDD2'], [0.18, '#A9AFB6'], [0.55, '#8D939B'], [1, '#5E646C']]
    : [[0, '#FFFFFF'], [0.14, '#E2E5E9'], [0.5, '#B9BFC6'], [0.82, '#9097A0'], [1, '#6E747C']])}</linearGradient>
  <linearGradient id="face" x1="0" y1="0" x2="0" y2="1">${stops([[0, down ? '#0E0F10' : '#1E1F22'], [0.5, '#121315'], [1, '#08090A']])}</linearGradient>
  <linearGradient id="gloss" x1="0" y1="0" x2="0" y2="1">${stops([[0, '#FFFFFF', down ? 0.04 : 0.12], [0.45, '#FFFFFF', 0]])}</linearGradient>`;
  let s = `<rect x="${f(x + h * 0.01)}" y="${f(y + h * (down ? 0.03 : 0.07))}" width="${f(kw)}" height="${f(kh)}" rx="${f(r)}" fill="#000" opacity="${down ? 0.55 : 0.7}" filter="url(#sh)"/>`;
  s += `<rect x="${f(x)}" y="${f(y)}" width="${f(kw)}" height="${f(kh)}" rx="${f(r)}" fill="url(#body)"/>`;
  s += `<rect x="${f(x)}" y="${f(y)}" width="${f(kw)}" height="${f(kh)}" rx="${f(r)}" fill="none" stroke="#2A2D31" stroke-opacity=".8" stroke-width="${f(h * 0.012)}"/>`;
  const ins = kh * 0.13;
  const fx = x + ins, fy = y + ins * 0.9, fw = kw - ins * 2, fh = kh - ins * 1.9;
  s += `<rect x="${f(fx)}" y="${f(fy)}" width="${f(fw)}" height="${f(fh)}" rx="${f(r * 0.6)}" fill="url(#face)"/>`;
  s += `<rect x="${f(fx)}" y="${f(fy)}" width="${f(fw)}" height="${f(fh)}" rx="${f(r * 0.6)}" fill="url(#gloss)"/>`;
  s += `<path d="${symbolPath(sym, fx + fw / 2, fy + fh / 2, fh * 0.36)}" fill="${down ? '#D4D0C4' : '#ECE8DC'}"/>`;
  return svgDoc(w, h, s, { defs });
}

// Deterministic brushed-black faceplate tile (raw RGBA for sharp).
export function faceTile(w = 256, h = 96, seed = 7) {
  let t = seed >>> 0;
  const rnd = () => {
    t = (t + 0x6D2B79F5) >>> 0;
    let x = Math.imul(t ^ (t >>> 15), 1 | t);
    x = (x + Math.imul(x ^ (x >>> 7), 61 | x)) ^ x;
    return ((x ^ (x >>> 14)) >>> 0) / 4294967296;
  };
  const buf = Buffer.alloc(w * h * 4);
  for (let y = 0; y < h; y++) {
    const rowBase = 21 + (rnd() - 0.5) * 7;
    const ph1 = rnd() * Math.PI * 2, ph2 = rnd() * Math.PI * 2;
    const a1 = rnd() * 2.2, a2 = rnd() * 1.4;
    for (let x = 0; x < w; x++) {
      const u = (x / w) * Math.PI * 2;
      const v = rowBase + a1 * Math.sin(u * 3 + ph1) + a2 * Math.sin(u * 7 + ph2) + (rnd() - 0.5) * 3;
      const i = (y * w + x) * 4;
      const g = Math.max(0, Math.min(255, Math.round(v)));
      buf[i] = g;
      buf[i + 1] = g + 1;
      buf[i + 2] = g + 2;
      buf[i + 3] = 255;
    }
  }
  return { buf, w, h };
}
