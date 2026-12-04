// @font-face declarations for the renderer (served from node_modules via http://theme.local/).
const FS = '/node_modules/@fontsource';
const FSV = '/node_modules/@fontsource-variable';

export const FONT_CSS = `
@font-face { font-family: 'Archivo'; font-style: normal; font-weight: 100 900; font-stretch: 62% 125%;
  src: url(${FSV}/archivo/files/archivo-latin-standard-normal.woff2) format('woff2'); }
@font-face { font-family: 'Archivo'; font-style: italic; font-weight: 100 900; font-stretch: 62% 125%;
  src: url(${FSV}/archivo/files/archivo-latin-standard-italic.woff2) format('woff2'); }
${[400, 500, 600, 700, 800].map((w) => `@font-face { font-family: 'Barlow Semi Condensed'; font-weight: ${w};
  src: url(${FS}/barlow-semi-condensed/files/barlow-semi-condensed-latin-${w}-normal.woff2) format('woff2'); }`).join('\n')}
@font-face { font-family: 'Michroma'; src: url(${FS}/michroma/files/michroma-latin-400-normal.woff2) format('woff2'); }
`;

// Japanese UI font for preview mockups only (fontsource ships per-subset CSS files).
export const JP_FONT_LINKS = [400, 500, 700]
  .map((w) => `<link rel="stylesheet" href="${FS}/noto-sans-jp/${w}.css">`).join('\n');

export function htmlPage(body, { extraHead = '', background = 'transparent' } = {}) {
  return `<!doctype html><html><head><meta charset="utf-8"><style>${FONT_CSS}
html,body{margin:0;padding:0;background:${background};}
svg{display:block}
</style>${extraHead}</head><body>${body}</body></html>`;
}
