// Always On Display artwork: tachometer on pure black (OLED friendly), static and a short
// throttle-blip animation assembled into a GIF with ImageMagick.
import fs from 'node:fs';
import path from 'node:path';
import os from 'node:os';
import { execFileSync } from 'node:child_process';
import { svgDoc } from '../lib/svg.js';
import { htmlPage } from '../lib/fonts.js';
import { tachometer } from '../lib/gauge.js';
import { C } from '../lib/theme.js';

export function aodSvg(size, value, accent) {
  const t = tachometer(size / 2, size / 2, size * 0.47, {
    value, glass: false, model: '2.7', modelColor: accent?.onDark || C.redline, markerColor: accent?.onDark || C.redline,
  });
  return svgDoc(size, size, `<rect width="${size}" height="${size}" fill="#000"/>${t.svg}`, { defs: t.defs });
}

// Needle position over time: idle -> fast blip -> slow fall -> idle.
function blipCurve(frames) {
  const idle = 0.9, peak = 6.9;
  const out = [];
  for (let i = 0; i < frames; i++) {
    const t = i / frames;
    let v;
    if (t < 0.12) v = idle;
    else if (t < 0.3) { const k = (t - 0.12) / 0.18; v = idle + (peak - idle) * (1 - (1 - k) ** 3); }
    else if (t < 0.36) v = peak - 0.15 * Math.sin(((t - 0.3) / 0.06) * Math.PI);
    else if (t < 0.8) { const k = (t - 0.36) / 0.44; v = peak - (peak - idle) * (1 - (1 - k) ** 2.2); }
    else v = idle + 0.06 * Math.sin(((t - 0.8) / 0.2) * Math.PI * 2) * (1 - (t - 0.8) / 0.2);
    out.push(v);
  }
  return out;
}

export async function buildAod(r, outDir, { size = 1080, gifSize = 540, frames = 48, accent } = {}) {
  fs.mkdirSync(outDir, { recursive: true });
  await r.render(htmlPage(aodSvg(size, 0.9, accent)), { width: size, height: size, out: path.join(outDir, 'aod_drehzahl.png'), quantize: true, quality: 95 });
  const tmp = fs.mkdtempSync(path.join(os.tmpdir(), 'aod-'));
  const curve = blipCurve(frames);
  for (let i = 0; i < frames; i++) {
    await r.render(htmlPage(aodSvg(gifSize, curve[i], accent)), {
      width: gifSize, height: gifSize, out: path.join(tmp, `f${String(i).padStart(3, '0')}.png`),
    });
  }
  const gif = path.join(outDir, 'aod_drehzahl_blip.gif');
  const framesList = fs.readdirSync(tmp).filter((n) => n.endsWith('.png')).sort().map((n) => path.join(tmp, n));
  // 4/100 s per frame (25 fps); loop forever (One UI decides how long AOD animations play).
  execFileSync('convert', ['-delay', '4', '-loop', '0', ...framesList, '-layers', 'Optimize', '-colors', '128', gif]);
  fs.rmSync(tmp, { recursive: true, force: true });
  return [path.join(outDir, 'aod_drehzahl.png'), gif];
}
