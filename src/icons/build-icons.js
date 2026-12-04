// Renders the gauge icon set: every glyph and every A-Z / 0-9 character, in two dial styles.
import path from 'node:path';
import { svgDoc } from '../lib/svg.js';
import { htmlPage } from '../lib/fonts.js';
import { gaugeIcon } from '../lib/gauge.js';
import { DIST } from '../lib/paths.js';
import { ICONS, CHARS } from './catalog.js';

export const ICON_SIZE = 512;
export const ICON_STYLES = {
  cockpit: { face: 'black', label: 'Cockpit (黒文字盤)' },
  weiss: { face: 'white', label: 'Weiss (白文字盤)' },
};

export function iconSvg(size, opts) {
  const ic = gaugeIcon(size, opts);
  return svgDoc(size, size, ic.svg, { defs: ic.defs });
}

export async function buildIcons(r, { log = console.log } = {}) {
  let n = 0;
  for (const [style, { face }] of Object.entries(ICON_STYLES)) {
    const dir = path.join(DIST, 'icons', style);
    for (const [id, glyphName] of ICONS) {
      await r.render(htmlPage(iconSvg(ICON_SIZE, { glyphName, face })), {
        width: ICON_SIZE, height: ICON_SIZE, out: path.join(dir, `${id}.png`), transparent: true, quantize: true,
      });
      n++;
    }
    for (const ch of CHARS) {
      await r.render(htmlPage(iconSvg(ICON_SIZE, { char: ch, face })), {
        width: ICON_SIZE, height: ICON_SIZE, out: path.join(dir, 'letters', `${ch}.png`), transparent: true, quantize: true,
      });
      n++;
    }
    await r.render(htmlPage(iconSvg(ICON_SIZE, { face })), {
      width: ICON_SIZE, height: ICON_SIZE, out: path.join(dir, 'letters', '_blank.png'), transparent: true, quantize: true,
    });
    n++;
    log(`icons/${style}: done`);
  }
  return n;
}
