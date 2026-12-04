// Renders the companion app's widget and live-wallpaper previews on the JVM, with the app's own
// drawing code (android/app/.../gfx) running on a small Java2D version of android.graphics
// (android/preview/shim, preview only, never packaged). No device or emulator needed.
//
//   node src/android/preview.js            widget PNGs + wallpaper GIFs into dist/android/preview/
//   node src/android/preview.js widgets    widget PNGs only (also refreshes the widget picker image)
//
// Needs a JDK (javac/java 11+) and, for the GIFs, ffmpeg. Japanese text falls back to IPAGothic
// (apt install fonts-ipafont-gothic) because the app itself uses the system CJK font.
import fs from 'node:fs';
import path from 'node:path';
import { execFileSync, spawn } from 'node:child_process';
import { ROOT, DIST } from '../lib/paths.js';

const APP = path.join(ROOT, 'android', 'app', 'src', 'main');
const ASSETS = path.join(APP, 'assets');
const CLASSES = path.join(ROOT, '.cache', 'android-preview', 'classes');
const FRAMES = path.join(ROOT, '.cache', 'android-preview', 'frames');
const OUT = path.join(DIST, 'android', 'preview');
const PICKER = path.join(APP, 'res', 'drawable-nodpi', 'widget_preview.png');

// name, scene, aspect, variant, seconds, fps, output width
const ANIMATIONS = [
  ['wallpaper-instrumente', 'instrumente', 'W', 'weiss-rot', 9, 15, 480],
  ['wallpaper-fuchs', 'fuchs', 'W', 'weiss-rot', 9, 15, 480],
  ['wallpaper-drehzahl-cover', 'drehzahl', 'T', 'weiss-rot', 9, 15, 240],
];

function javaFiles(dir) {
  const out = [];
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, e.name);
    if (e.isDirectory()) out.push(...javaFiles(p));
    else if (e.name.endsWith('.java')) out.push(p);
  }
  return out;
}

function compile() {
  fs.rmSync(CLASSES, { recursive: true, force: true });
  fs.mkdirSync(CLASSES, { recursive: true });
  const sources = [
    ...javaFiles(path.join(ROOT, 'android', 'preview', 'shim')),
    ...javaFiles(path.join(ROOT, 'android', 'preview', 'src')),
    ...javaFiles(path.join(APP, 'java', 'app', 'ducktail73', 'gfx')),
  ];
  execFileSync('javac', ['-encoding', 'UTF-8', '-proc:none', '-nowarn', '-d', CLASSES, ...sources], { stdio: 'inherit' });
}

function java(args) {
  return new Promise((resolve, reject) => {
    const p = spawn('java', ['-Djava.awt.headless=true', '-cp', CLASSES, 'app.ducktail73.preview.Preview', ...args], { stdio: ['ignore', 'inherit', 'inherit'] });
    p.on('exit', (code) => (code === 0 ? resolve() : reject(new Error(`java ${args[0]} exited with ${code}`))));
  });
}

async function widgets() {
  fs.mkdirSync(OUT, { recursive: true });
  await java(['widgets', ASSETS, OUT]);
  fs.renameSync(path.join(OUT, 'widget_preview.png'), PICKER);
  console.log(`widget picker image -> ${path.relative(ROOT, PICKER)}`);
}

async function animations() {
  fs.rmSync(FRAMES, { recursive: true, force: true });
  await Promise.all(ANIMATIONS.map(([name, kind, aspect, variant, seconds, fps, width]) =>
    java(['scene', ASSETS, path.join(FRAMES, name), kind, aspect, variant, String(seconds), String(fps), String(width)])));
  for (const [name, , , , , fps] of ANIMATIONS) {
    const gif = path.join(OUT, `${name}.gif`);
    execFileSync('ffmpeg', ['-loglevel', 'error', '-y', '-framerate', String(fps), '-i', path.join(FRAMES, name, 'f%04d.png'),
      '-filter_complex', '[0:v]split[a][b];[a]palettegen=max_colors=128:stats_mode=diff[p];[b][p]paletteuse=dither=bayer:bayer_scale=4:diff_mode=rectangle',
      '-loop', '0', gif]);
    console.log(`${path.relative(ROOT, gif)} (${(fs.statSync(gif).size / 1048576).toFixed(1)} MB)`);
  }
}

compile();
await widgets();
if (process.argv[2] !== 'widgets') await animations();
