// Headless renderer: turns an SVG/HTML string into a PNG/JPEG at an exact pixel size.
// Local files (fonts etc.) are served from the repo root under http://theme.local/ so
// @font-face URLs work without file:// CORS issues.
import fs from 'node:fs';
import path from 'node:path';
import { createRequire } from 'node:module';
import { ROOT } from './paths.js';
import sharp from 'sharp';

// Playwright is resolved through CommonJS so a globally installed copy (NODE_PATH) also works.
function loadChromium() {
  const require = createRequire(import.meta.url);
  for (const id of ['playwright', 'playwright-core', '/opt/node-tools/node_modules/playwright']) {
    try { return require(id).chromium; } catch { /* try next */ }
  }
  throw new Error('Playwright not found. Run: npm i -D playwright && npx playwright install chromium');
}
const chromium = loadChromium();

const MIME = {
  '.woff2': 'font/woff2', '.woff': 'font/woff', '.css': 'text/css', '.svg': 'image/svg+xml',
  '.png': 'image/png', '.jpg': 'image/jpeg', '.webp': 'image/webp', '.js': 'text/javascript',
};

export async function createRenderer() {
  const browser = await chromium.launch();
  const context = await browser.newContext({ deviceScaleFactor: 1 });
  let currentHtml = '';
  await context.route('http://theme.local/**', async (route) => {
    const url = new URL(route.request().url());
    if (url.pathname === '/__page.html') {
      return route.fulfill({ body: currentHtml, contentType: 'text/html; charset=utf-8' });
    }
    const file = path.join(ROOT, decodeURIComponent(url.pathname));
    if (!file.startsWith(ROOT) || !fs.existsSync(file)) return route.fulfill({ status: 404, body: 'not found' });
    return route.fulfill({ body: fs.readFileSync(file), contentType: MIME[path.extname(file)] || 'application/octet-stream' });
  });
  const page = await context.newPage();

  // Renders, then encodes with sharp: .jpg -> mozjpeg 4:4:4, .png -> lossless or palette
  // (libimagequant) when quantize is set. Chromium's own PNG encoder is fast but large.
  async function render(html, { width, height, out, transparent = false, quality, quantize = false }) {
    const png = await screenshotBuffer(html, { width, height, transparent });
    fs.mkdirSync(path.dirname(out), { recursive: true });
    let img = sharp(png);
    if (out.endsWith('.jpg')) {
      img = img.flatten({ background: '#000000' })
        .jpeg({ quality: quality ?? 92, chromaSubsampling: '4:4:4', mozjpeg: true });
    } else if (quantize) {
      img = img.png({ palette: true, quality: quality ?? 92, effort: 10, dither: 1.0, compressionLevel: 9 });
    } else {
      img = img.png({ compressionLevel: 9, adaptiveFiltering: true });
    }
    await img.toFile(out);
    return out;
  }

  async function screenshotBuffer(html, { width, height, transparent = false }) {
    currentHtml = html;
    await page.setViewportSize({ width, height });
    await page.goto('http://theme.local/__page.html', { waitUntil: 'load' });
    await page.evaluate(() => document.fonts.ready);
    await page.evaluate(() => (window.__layout ? window.__layout() : null));
    return page.screenshot({ type: 'png', omitBackground: transparent, clip: { x: 0, y: 0, width, height } });
  }

  return { render, screenshotBuffer, page, close: () => browser.close() };
}
