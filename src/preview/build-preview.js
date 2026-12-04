// Preview images for the README / gallery: One UI style screen mock-ups on Fold8 frames,
// icon contact sheets and a wallpaper overview. Uses the files already rendered into dist/.
import fs from 'node:fs';
import path from 'node:path';
import { FONT_CSS, JP_FONT_LINKS } from '../lib/fonts.js';
import { glyph } from '../lib/glyphs.js';
import { DIST, PREVIEW } from '../lib/paths.js';
import { DEVICES, C, THEME } from '../lib/theme.js';
import { ICONS, CHARS } from '../icons/catalog.js';

const asset = (rel) => `/dist/${rel.split(path.sep).join('/')}`;
const page = (body, css = '') => `<!doctype html><html><head><meta charset="utf-8">${JP_FONT_LINKS}
<style>${FONT_CSS}
html,body{margin:0;padding:0}
*{box-sizing:border-box}
body{font-family:'Noto Sans JP',sans-serif;-webkit-font-smoothing:antialiased}
${css}</style></head><body>${body}</body></html>`;

function statusBar(W, scale, color) {
  const fs_ = 36 * scale;
  const g = (n) => glyph(n, { cx: 0, cy: 0, size: fs_ * 1.15, color, stroke: 2.2 });
  return `<div style="position:absolute;left:0;top:0;width:${W}px;height:${fs_ * 2.4}px;display:flex;align-items:center;justify-content:space-between;padding:0 ${fs_ * 1.6}px;color:${color};font:500 ${fs_}px 'Barlow Semi Condensed'">
    <span>12:45</span>
    <span style="display:flex;gap:${fs_ * 0.5}px;align-items:center">
      ${['signal', 'wifi', 'battery-full'].map((n) => `<svg width="${fs_ * 1.15}" height="${fs_ * 1.15}" viewBox="${-fs_ * 0.575} ${-fs_ * 0.575} ${fs_ * 1.15} ${fs_ * 1.15}">${g(n)}</svg>`).join('')}
      <span style="margin-left:${fs_ * 0.2}px">87%</span></span></div>`;
}

function iconCell(id, label, { size, style, labelColor, shadow }) {
  return `<div style="display:flex;flex-direction:column;align-items:center;gap:${size * 0.1}px;width:${size * 1.5}px">
    <img src="${asset(path.join('icons', style, `${id}.png`))}" style="width:${size}px;height:${size}px;display:block">
    ${label ? `<div style="font-size:${size * 0.235}px;font-weight:500;color:${labelColor};${shadow ? 'text-shadow:0 1px 3px rgba(0,0,0,.6);' : ''}white-space:nowrap;letter-spacing:.01em">${label}</div>` : ''}
  </div>`;
}

// One UI-like home screen at native resolution.
function homeScreen({ W, H, wallpaper, grid, dock, cols, iconSize, style, dark }) {
  const scale = W / 1248 > 1.5 ? 1.25 : 1;
  const labelColor = dark ? '#F4F2EC' : '#1C1C1E';
  const rows = [];
  for (let i = 0; i < grid.length; i += cols) rows.push(grid.slice(i, i + cols));
  const rowHtml = rows.map((row) => `<div style="display:flex;justify-content:space-around">${row.map(([id, label]) => iconCell(id, label, { size: iconSize, style, labelColor, shadow: dark })).join('')}</div>`).join('');
  return page(`<div style="position:relative;width:${W}px;height:${H}px;overflow:hidden;background:url(${asset(wallpaper)}) center/cover">
    ${statusBar(W, scale, dark ? '#F4F2EC' : '#1C1C1E')}
    <div style="position:absolute;left:${W * 0.03}px;right:${W * 0.03}px;top:${H * 0.085}px;display:flex;flex-direction:column;gap:${iconSize * 0.38}px">${rowHtml}</div>
    <div style="position:absolute;left:${W * 0.03}px;right:${W * 0.03}px;bottom:${H * 0.035}px;display:flex;justify-content:space-around">
      ${dock.map(([id]) => iconCell(id, '', { size: iconSize, style })).join('')}</div>
    <div style="position:absolute;left:50%;bottom:${H * 0.012}px;width:${W * 0.08}px;height:${H * 0.004 + 4}px;margin-left:${-W * 0.04}px;border-radius:9px;background:${dark ? '#F4F2EC' : '#1C1C1E'};opacity:.7"></div>
  </div>`);
}

function lockScreen({ W, H, wallpaper, color, clockSize, top = 0.1, align = 'center' }) {
  const scale = W / 1248 > 1.5 ? 1.25 : 1;
  const left = align === 'left' ? `left:${W * 0.07}px;text-align:left` : 'left:0;right:0;text-align:center';
  return page(`<div style="position:relative;width:${W}px;height:${H}px;overflow:hidden;background:url(${asset(wallpaper)}) center/cover">
    ${statusBar(W, scale, color)}
    <div style="position:absolute;${left};top:${H * top}px;color:${color}">
      <div style="font:400 ${clockSize}px/0.95 'Barlow Semi Condensed';letter-spacing:-0.01em">12:45</div>
      <div style="font:500 ${clockSize * 0.16}px 'Noto Sans JP';margin-top:${clockSize * 0.08}px;opacity:.9">12月4日 金曜日</div>
    </div>
    <div style="position:absolute;left:${W * 0.07}px;bottom:${H * 0.04}px;width:${clockSize * 0.42}px;height:${clockSize * 0.42}px;border-radius:50%;background:rgba(255,255,255,.12);display:flex;align-items:center;justify-content:center">
      <svg width="${clockSize * 0.2}" height="${clockSize * 0.2}" viewBox="0 0 24 24">${glyph('phone', { cx: 12, cy: 12, size: 24, color, stroke: 1.8 })}</svg></div>
    <div style="position:absolute;right:${W * 0.07}px;bottom:${H * 0.04}px;width:${clockSize * 0.42}px;height:${clockSize * 0.42}px;border-radius:50%;background:rgba(255,255,255,.12);display:flex;align-items:center;justify-content:center">
      <svg width="${clockSize * 0.2}" height="${clockSize * 0.2}" viewBox="0 0 24 24">${glyph('camera', { cx: 12, cy: 12, size: 24, color, stroke: 1.8 })}</svg></div>
  </div>`);
}

const MAIN_GRID = [
  ['calendar', 'カレンダー'], ['weather', '天気'], ['maps', 'マップ'], ['video', 'YouTube'], ['music', 'Spotify'], ['photos', 'フォト'], ['settings', '設定'],
  ['mail', 'Gmail'], ['drive', 'ドライブ'], ['notes', 'Notes'], ['chat', 'LINE'], ['bird', 'X'], ['aperture', 'Instagram'], ['pay', 'PayPay'],
  ['books', 'Kindle'], ['news', 'ニュース'], ['train', '乗換案内'], ['shopping', 'Amazon'], ['movie', 'Netflix'], ['health', 'Health'], ['timer', 'ラップタイム'],
];
const MAIN_DOCK = [['phone'], ['messages'], ['internet'], ['camera'], ['gallery'], ['play'], ['bot']];
const COVER_GRID = [
  ['weather', '天気'], ['calendar', 'カレンダー'], ['maps', 'マップ'], ['music', 'Spotify'],
  ['chat', 'LINE'], ['bird', 'X'], ['aperture', 'Instagram'], ['pay', 'PayPay'],
  ['mail', 'Gmail'], ['train', '乗換案内'], ['car', 'Android Auto'], ['settings', '設定'],
];
const COVER_DOCK = [['phone'], ['messages'], ['camera'], ['internet']];

function frame({ src, w, h, bezel, radius, hinge = false, punch = null, tilt = 0 }) {
  return `<div style="position:relative;width:${w + bezel * 2}px;height:${h + bezel * 2}px;border-radius:${radius}px;padding:${bezel}px;
    background:linear-gradient(145deg,#4A4D52,#1B1C1F 18%,#0E0E10 60%,#2A2C30);
    box-shadow:0 ${h * 0.04}px ${h * 0.07}px rgba(40,30,20,.32),0 ${h * 0.01}px ${h * 0.015}px rgba(40,30,20,.25),inset 0 0 0 2px rgba(255,255,255,.08);transform:rotate(${tilt}deg)">
    <div style="position:relative;width:${w}px;height:${h}px;border-radius:${radius - bezel * 0.8}px;overflow:hidden;background:#000">
      <img src="${src}" style="width:${w}px;height:${h}px;display:block">
      ${hinge ? `<div style="position:absolute;top:0;bottom:0;left:50%;width:${w * 0.03}px;margin-left:${-w * 0.015}px;background:linear-gradient(90deg,rgba(0,0,0,0),rgba(0,0,0,.07) 45%,rgba(255,255,255,.08) 52%,rgba(0,0,0,0))"></div>` : ''}
      ${punch ? `<div style="position:absolute;left:50%;top:${punch.top}px;width:${punch.d}px;height:${punch.d}px;margin-left:${-punch.d / 2}px;border-radius:50%;background:#050505;box-shadow:0 0 0 2px #1a1a1a"></div>` : ''}
    </div></div>`;
}

const tmpUrl = (name) => `/preview/_screens/${name}`;

export async function buildPreview(r) {
  const screensDir = path.join(PREVIEW, '_screens');
  fs.mkdirSync(screensDir, { recursive: true });
  const dev = DEVICES.fold8;
  const [MW, MH] = dev.main;
  const [CW, CH] = dev.cover;
  const wp = (screen, name) => path.join('fold8', screen, `${name}.jpg`);

  // 1) Native-resolution screen mock-ups.
  const screens = {
    'main_home_light.png': homeScreen({ W: MW, H: MH, wallpaper: wp('main', 'home_seitenstreifen_weiss-rot'), grid: MAIN_GRID, dock: MAIN_DOCK, cols: 7, iconSize: 168, style: 'cockpit', dark: false }),
    'main_home_dark.png': homeScreen({ W: MW, H: MH, wallpaper: wp('main', 'home_seitenstreifen_schwarz-blau'), grid: MAIN_GRID, dock: MAIN_DOCK, cols: 7, iconSize: 168, style: 'weiss', dark: true }),
    'main_home_fuchs.png': homeScreen({ W: MW, H: MH, wallpaper: wp('main', 'home_fuchs_weiss-gruen'), grid: MAIN_GRID.slice(0, 14), dock: MAIN_DOCK, cols: 7, iconSize: 168, style: 'cockpit', dark: false }),
    'main_lock.png': lockScreen({ W: MW, H: MH, wallpaper: wp('main', 'lock_instrumente'), color: C.phosphor, clockSize: 330, top: 0.1, align: 'left' }),
    'cover_home.png': homeScreen({ W: CW, H: CH, wallpaper: wp('cover', 'home_fuchs_weiss-rot'), grid: COVER_GRID.slice(0, 8), dock: COVER_DOCK, cols: 4, iconSize: 176, style: 'cockpit', dark: false }),
    'cover_home_dark.png': homeScreen({ W: CW, H: CH, wallpaper: wp('cover', 'home_seitenstreifen_schwarz-rot'), grid: COVER_GRID, dock: COVER_DOCK, cols: 4, iconSize: 176, style: 'cockpit', dark: true }),
    'cover_lock.png': lockScreen({ W: CW, H: CH, wallpaper: wp('cover', 'lock_drehzahl'), color: C.phosphor, clockSize: 250, top: 0.075 }),
  };
  for (const [name, html] of Object.entries(screens)) {
    const isMain = name.startsWith('main');
    await r.render(html, { width: isMain ? MW : CW, height: isMain ? MH : CH, out: path.join(screensDir, name) });
  }

  // 2) Device compositions at a common physical scale (inner 403 ppi, cover 428 ppi).
  const pxPerMm = 12;
  const mainW = Math.round(((MW / 403) * 25.4) * pxPerMm), mainH = Math.round(((MH / 403) * 25.4) * pxPerMm);
  const covW = Math.round(((CW / 428) * 25.4) * pxPerMm), covH = Math.round(((CH / 428) * 25.4) * pxPerMm);
  const bezel = 34, rad = 70;
  const title = (sub) => `<div style="position:absolute;left:150px;top:96px">
      <div style="position:relative;font:800 118px/1 'Archivo';font-stretch:125%;letter-spacing:2px;color:${THEME.accents.rot.hex}">DUCKTAIL '73
        <div style="position:absolute;left:-150px;right:-2000px;bottom:-4px;height:20px;background:${THEME.accents.rot.hex}"></div></div>
      <div style="font:500 40px 'Noto Sans JP';color:#5E5A52;margin-top:46px;letter-spacing:.04em">${sub}</div></div>`;
  const studio = `background:radial-gradient(ellipse at 50% 40%, #FBFAF6 0%, #EFECE4 55%, #DEDAD0 100%);`;

  const compositions = {
    'overview.png': { W: 3400, H: 2200, html: `<div style="position:relative;width:3400px;height:2200px;${studio}overflow:hidden">
      ${title('Galaxy Z Fold8 オリジナルテーマ ― 1973 RS 2.7 の世界観')}
      <div style="position:absolute;left:150px;top:520px">${frame({ src: tmpUrl('main_home_light.png'), w: mainW, h: mainH, bezel, radius: rad, hinge: true })}</div>
      <div style="position:absolute;left:${150 + mainW + 2 * bezel + 170}px;top:470px">${frame({ src: tmpUrl('cover_lock.png'), w: covW, h: covH, bezel, radius: rad, punch: { top: 26, d: 30 } })}</div>
      <div style="position:absolute;right:150px;bottom:70px;font:400 30px 'Michroma';color:#9C978C;letter-spacing:3px">${THEME.decal.tech}</div>
    </div>` },
    'fold8_main.png': { W: 3600, H: 1640, html: `<div style="position:relative;width:3600px;height:1640px;${studio}overflow:hidden">
      <div style="position:absolute;left:120px;top:110px">${frame({ src: tmpUrl('main_lock.png'), w: mainW * 0.82, h: mainH * 0.82, bezel, radius: rad, hinge: true })}</div>
      <div style="position:absolute;right:120px;top:110px">${frame({ src: tmpUrl('main_home_dark.png'), w: mainW * 0.82, h: mainH * 0.82, bezel, radius: rad, hinge: true })}</div>
      <div style="position:absolute;left:120px;bottom:70px;font:500 38px 'Noto Sans JP';color:#5E5A52">メイン画面 ― ロック「Instrumente」/ ホーム「Seitenstreifen Schwarz-Blau」+ Weiss アイコン</div>
    </div>` },
    'fold8_cover.png': { W: 3400, H: 2050, html: `<div style="position:relative;width:3400px;height:2050px;${studio}overflow:hidden">
      ${['cover_lock.png', 'cover_home.png', 'cover_home_dark.png'].map((s, i) => `<div style="position:absolute;left:${300 + i * 1000}px;top:120px">${frame({ src: tmpUrl(s), w: covW, h: covH, bezel, radius: rad, punch: { top: 26, d: 30 } })}</div>`).join('')}
      <div style="position:absolute;left:300px;bottom:70px;font:500 38px 'Noto Sans JP';color:#5E5A52">カバー画面 ― ロック「Drehzahl」/ ホーム「Fuchs Weiss-Rot」/ ホーム「Seitenstreifen Schwarz-Rot」</div>
    </div>` },
  };
  for (const [name, { W, H, html }] of Object.entries(compositions)) {
    await r.render(page(html), { width: W, height: H, out: path.join(PREVIEW, name.replace('.png', '.jpg')), quality: 90 });
  }

  // 3) Icon contact sheets.
  for (const [style, bg, fg] of [['cockpit', '#F1EFE8', '#3B3933'], ['weiss', '#151618', '#D9D5CA']]) {
    const cols = 10, cell = 230;
    const all = [...ICONS.map(([id, , label]) => [id, label]), ...CHARS.map((c) => [`letters/${c}`, c])];
    const rowsN = Math.ceil(all.length / cols);
    const W = cols * cell + 160, H = rowsN * (cell + 10) + 260;
    const html = page(`<div style="width:${W}px;height:${H}px;background:${bg};padding:80px">
      <div style="font:800 64px 'Archivo';font-stretch:125%;color:${fg};margin-bottom:50px">${style === 'cockpit' ? 'COCKPIT' : 'WEISS'} <span style="font:500 34px 'Noto Sans JP';letter-spacing:.05em">アイコン ${all.length} 種（512×512 PNG）</span></div>
      <div style="display:grid;grid-template-columns:repeat(${cols},${cell}px);row-gap:10px">
      ${all.map(([id, label]) => `<div style="display:flex;flex-direction:column;align-items:center;height:${cell}px">
        <img src="/dist/icons/${style}/${id}.png" style="width:150px;height:150px">
        <div style="font:500 20px 'Noto Sans JP';color:${fg};margin-top:12px;text-align:center;line-height:1.25;max-width:${cell - 20}px;opacity:.85">${id.startsWith('letters/') ? '' : `<b style="font-family:'Barlow Semi Condensed';font-weight:600;font-size:22px">${id}</b><br>`}${label}</div></div>`).join('')}
      </div></div>`);
    await r.render(html, { width: W, height: H, out: path.join(PREVIEW, `icons_${style}.jpg`), quality: 88 });
  }

  // 4) Wallpaper overview per device.
  for (const [deviceId, device] of Object.entries(DEVICES)) {
    for (const screen of ['main', 'cover']) {
      const dir = path.join(DIST, deviceId, screen);
      const files = fs.readdirSync(dir).filter((n) => n.endsWith('.jpg')).sort();
      const [w, h] = device[screen];
      const th = 520, tw = Math.round((w / h) * th);
      const cols = screen === 'main' ? 5 : 7;
      const W = cols * (tw + 40) + 120;
      const H = Math.ceil(files.length / cols) * (th + 110) + 220;
      const html = page(`<div style="width:${W}px;height:${H}px;background:#ECE9E1;padding:60px">
        <div style="font:800 54px 'Archivo';font-stretch:125%;color:#1C1C1E;margin-bottom:40px">${device.label} <span style="font:500 32px 'Noto Sans JP'">${screen === 'main' ? 'メイン画面' : 'カバー画面'} ${w}×${h}</span></div>
        <div style="display:grid;grid-template-columns:repeat(${cols},${tw}px);gap:40px">
        ${files.map((n) => `<div><img src="/dist/${deviceId}/${screen}/${n}" style="width:${tw}px;height:${th}px;display:block;border-radius:18px;box-shadow:0 8px 24px rgba(0,0,0,.18)">
          <div style="font:500 22px 'Barlow Semi Condensed';color:#3B3933;margin-top:12px">${n.replace('.jpg', '')}</div></div>`).join('')}
        </div></div>`);
      await r.render(html, { width: W, height: H, out: path.join(PREVIEW, `wallpapers_${deviceId}_${screen}.jpg`), quality: 86 });
    }
  }
}
