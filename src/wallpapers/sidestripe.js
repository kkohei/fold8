// "Seitenstreifen" — the side-script livery: extended lettering standing on a full-width stripe.
import { f, svgDoc, esc } from '../lib/svg.js';
import { C, THEME } from '../lib/theme.js';
import { paintDefs, paintBase, paintGloss } from './paint.js';

export function sideStripe(W, H, { screen, body = 'weiss', accent, text = THEME.decal.text, tech = THEME.decal.tech }) {
  const { defs, P, dark } = paintDefs(W, H, body);
  const color = dark ? accent.onDark : accent.hex;
  const isMain = screen === 'main';
  const tall = H > W;
  // Lettering width: main screen stays inside the centre ~57% so it survives rotation crops.
  const target = isMain ? W * (tall ? 0.6 : 0.55) : W * 0.8;
  const baseline = H * (isMain ? 0.7 : 0.665);
  const fs0 = 300;
  const techColor = dark ? '#77736B' : C.techGray;
  const inner = `
  ${paintBase(W, H, P)}
  <rect id="stripe" x="-10" y="${f(baseline - fs0 * 0.03)}" width="${W + 20}" height="${f(fs0 * 0.17)}" fill="${color}"/>
  <text id="decal" data-target="${f(target)}" x="${f(W / 2)}" y="${f(baseline)}" text-anchor="middle"
    font-family="Archivo" font-stretch="125%" font-weight="800" font-size="${fs0}" letter-spacing="${f(fs0 * 0.02)}" fill="${color}">${esc(text)}</text>
  <text id="tech" x="${f(W * 0.8)}" y="${f(baseline + fs0 * 0.35)}" text-anchor="end" font-family="Michroma"
    font-size="${f(fs0 * 0.07)}" letter-spacing="${f(fs0 * 0.01)}" fill="${techColor}">${esc(tech)}</text>
  ${paintGloss(W, H, P, dark)}`;
  const script = `<script>
  window.__layout = () => {
    const t = document.getElementById('decal');
    const target = +t.dataset.target;
    const fs0 = parseFloat(t.getAttribute('font-size'));
    const fs = fs0 * target / t.getBBox().width;
    t.setAttribute('font-size', fs);
    t.setAttribute('letter-spacing', fs * 0.02);
    const bb = t.getBBox();
    const base = +t.getAttribute('y');
    const st = document.getElementById('stripe');
    st.setAttribute('y', base - fs * 0.03);
    st.setAttribute('height', fs * 0.17);
    const tech = document.getElementById('tech');
    tech.setAttribute('font-size', fs * ${isMain ? 0.07 : 0.062});
    tech.setAttribute('letter-spacing', fs * 0.008);
    tech.setAttribute('x', bb.x + bb.width - fs * 0.02);
    tech.setAttribute('y', base + fs * 0.14 + fs * 0.17);
  };</script>`;
  return { svg: svgDoc(W, H, inner, { defs }), script };
}
