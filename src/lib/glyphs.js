// Monoline app glyphs from lucide-static (ISC license, see THIRD_PARTY_NOTICES.md).
import fs from 'node:fs';
import path from 'node:path';
import { ROOT } from './paths.js';

const DIR = path.join(ROOT, 'node_modules', 'lucide-static', 'icons');
const cache = new Map();

export function glyphInner(name) {
  if (cache.has(name)) return cache.get(name);
  const file = path.join(DIR, `${name}.svg`);
  if (!fs.existsSync(file)) throw new Error(`Unknown glyph: ${name}`);
  const src = fs.readFileSync(file, 'utf8').replace(/<!--[\s\S]*?-->/g, '');
  const inner = src.replace(/^[\s\S]*?<svg[^>]*>/, '').replace(/<\/svg>\s*$/, '').trim();
  cache.set(name, inner);
  return inner;
}

// Places a 24x24 glyph centred at (cx, cy) with the given rendered size.
export function glyph(name, { cx, cy, size, color, stroke = 2 }) {
  const s = size / 24;
  return `<g transform="translate(${cx - size / 2} ${cy - size / 2}) scale(${s})" fill="none" stroke="${color}" stroke-width="${stroke}" stroke-linecap="round" stroke-linejoin="round">${glyphInner(name)}</g>`;
}
