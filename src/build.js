// Build entry point:  node src/build.js [all|wallpapers|icons|aod|preview]
import fs from 'node:fs';
import path from 'node:path';
import { createRenderer } from './lib/render.js';
import { htmlPage } from './lib/fonts.js';
import { DIST, ROOT } from './lib/paths.js';
import { ACCENTS, DEVICES } from './lib/theme.js';
import { sideStripe } from './wallpapers/sidestripe.js';
import { fuchsWall } from './wallpapers/fuchs.js';
import { instrumente, drehzahl } from './wallpapers/cockpit.js';
import { buildAod } from './wallpapers/aod.js';
import { buildIcons } from './icons/build-icons.js';

const BODIES = ['weiss', 'schwarz'];

// Every wallpaper for one screen: [file name, generator(W, H)]
function designsFor(screen) {
  const list = [];
  for (const body of BODIES) {
    for (const [key, accent] of Object.entries(ACCENTS)) {
      list.push({ name: `home_seitenstreifen_${body}-${key}`, design: 'seitenstreifen', body, accent: key,
        gen: (W, H) => sideStripe(W, H, { screen, body, accent }) });
    }
  }
  for (const body of BODIES) {
    for (const [key, accent] of Object.entries(ACCENTS)) {
      list.push({ name: `home_fuchs_${body}-${key}`, design: 'fuchs', body, accent: key,
        gen: (W, H) => fuchsWall(W, H, { screen, body, accent }) });
    }
  }
  if (screen === 'main') {
    list.push({ name: 'lock_instrumente', design: 'instrumente', gen: (W, H) => instrumente(W, H, { accent: ACCENTS.rot }) });
  }
  list.push({ name: 'lock_drehzahl', design: 'drehzahl', gen: (W, H) => drehzahl(W, H, { accent: ACCENTS.rot }) });
  return list;
}

async function buildWallpapers(r, manifest) {
  for (const [deviceId, device] of Object.entries(DEVICES)) {
    for (const screen of ['main', 'cover']) {
      const [W, H] = device[screen];
      for (const d of designsFor(screen)) {
        const { svg, script = '' } = d.gen(W, H);
        const rel = path.join(deviceId, screen, `${d.name}.jpg`);
        await r.render(htmlPage(svg + script), { width: W, height: H, out: path.join(DIST, rel) });
        manifest.wallpapers.push({ file: rel, device: deviceId, screen, width: W, height: H,
          design: d.design, body: d.body || 'dash', accent: d.accent || null });
      }
      console.log(`wallpapers/${deviceId}/${screen}: done`);
    }
  }
}

function listFiles(dir) {
  return fs.readdirSync(dir, { withFileTypes: true })
    .flatMap((e) => (e.isDirectory() ? listFiles(path.join(dir, e.name)) : [path.join(dir, e.name)]))
    .sort();
}

const step = process.argv[2] || 'all';
const r = await createRenderer();
const manifestPath = path.join(DIST, 'manifest.json');
const manifest = fs.existsSync(manifestPath)
  ? JSON.parse(fs.readFileSync(manifestPath, 'utf8'))
  : { wallpapers: [], icons: [], aod: [] };
const t0 = Date.now();
try {
  if (step === 'all' || step === 'wallpapers') {
    manifest.wallpapers = [];
    await buildWallpapers(r, manifest);
  }
  if (step === 'all' || step === 'icons') {
    const n = await buildIcons(r);
    manifest.icons = listFiles(path.join(DIST, 'icons')).map((f) => path.relative(DIST, f));
    console.log(`icons: ${n} files`);
  }
  if (step === 'all' || step === 'aod') {
    const files = await buildAod(r, path.join(DIST, 'aod'), { accent: ACCENTS.rot });
    manifest.aod = files.map((f) => path.relative(DIST, f));
    console.log('aod: done');
  }
  if (step === 'all' || step === 'preview') {
    const { buildPreview } = await import('./preview/build-preview.js');
    await buildPreview(r);
    console.log('preview: done');
  }
} finally {
  await r.close();
}
fs.mkdirSync(DIST, { recursive: true });
fs.writeFileSync(manifestPath, `${JSON.stringify(manifest, null, 2)}\n`);
console.log(`finished in ${((Date.now() - t0) / 1000).toFixed(1)} s (${path.relative(ROOT, DIST)}/)`);
void htmlPage;
