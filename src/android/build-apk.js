// Builds the companion Android app (live wallpaper + car-stereo widget) without Gradle:
// aapt2 (resources) -> javac (Java 8 bytecode) -> d8 or dx (dex) -> zipalign -> apksigner.
//
// Tools are taken from $ANDROID_HOME (newest build-tools / platform) when available, otherwise
// from Debian/Ubuntu packages (apt install aapt dalvik-exchange zipalign apksigner).
// The compile-time android.jar falls back to a public SDK stub jar downloaded into .cache/.
import fs from 'node:fs';
import path from 'node:path';
import { execFileSync } from 'node:child_process';
import { ROOT, DIST } from '../lib/paths.js';

const APP = path.join(ROOT, 'android', 'app', 'src', 'main');
const BUILD = path.join(ROOT, '.cache', 'android-build');
const CACHE = path.join(ROOT, '.cache', 'android');
const OUT = path.join(DIST, 'android', 'ducktail73-live.apk');
const KEYSTORE = path.join(ROOT, 'android', 'keystore', 'ducktail73-debug.jks');
const VERSION = JSON.parse(fs.readFileSync(path.join(ROOT, 'android', 'app', 'version.json'), 'utf8'));
const MIN_SDK = 31;
const TARGET_SDK = 35;
const STUB_JAR_URL = 'https://raw.githubusercontent.com/Sable/android-platforms/master/android-34/android.jar';

function newestDir(dir) {
  if (!fs.existsSync(dir)) return null;
  const names = fs.readdirSync(dir).filter((n) => /^\d/.test(n));
  names.sort((a, b) => b.localeCompare(a, undefined, { numeric: true }));
  return names.length ? path.join(dir, names[0]) : null;
}

function findTools() {
  const home = process.env.ANDROID_HOME || process.env.ANDROID_SDK_ROOT;
  const candidates = [];
  if (home) {
    const bt = newestDir(path.join(home, 'build-tools'));
    if (bt) candidates.push(bt);
  }
  candidates.push('/usr/lib/android-sdk/build-tools/debian');
  const pick = (name) => {
    for (const dir of candidates) {
      const p = path.join(dir, name);
      if (fs.existsSync(p)) return p;
    }
    return null;
  };
  const tools = {
    aapt2: pick('aapt2') || 'aapt2',
    d8: pick('d8'),
    dx: pick('dx'),
    zipalign: pick('zipalign') || 'zipalign',
    apksigner: pick('apksigner') || 'apksigner',
  };
  if (!tools.d8 && !tools.dx) throw new Error('Neither d8 nor dx found. Install Android build-tools or `apt install dalvik-exchange`.');
  return tools;
}

async function findAndroidJar() {
  const home = process.env.ANDROID_HOME || process.env.ANDROID_SDK_ROOT;
  if (home) {
    for (const api of [36, 35, 34]) {
      const p = path.join(home, 'platforms', `android-${api}`, 'android.jar');
      if (fs.existsSync(p)) return p;
    }
  }
  const cached = path.join(CACHE, 'android-34.jar');
  if (!fs.existsSync(cached)) {
    fs.mkdirSync(CACHE, { recursive: true });
    console.log(`downloading SDK stub jar -> ${path.relative(ROOT, cached)}`);
    const res = await fetch(STUB_JAR_URL);
    if (!res.ok) throw new Error(`download failed: ${res.status} ${STUB_JAR_URL}`);
    fs.writeFileSync(cached, Buffer.from(await res.arrayBuffer()));
  }
  return cached;
}

function run(cmd, args, opts = {}) {
  try {
    return execFileSync(cmd, args, { stdio: ['ignore', 'pipe', 'pipe'], maxBuffer: 64 << 20, ...opts }).toString();
  } catch (e) {
    const out = `${e.stdout || ''}${e.stderr || ''}`.split('\n').filter((l) => !/^Picked up /.test(l)).join('\n');
    throw new Error(`${path.basename(cmd)} failed:\n${out}`);
  }
}

function listFiles(dir, ext) {
  if (!fs.existsSync(dir)) return [];
  return fs.readdirSync(dir, { withFileTypes: true }).flatMap((e) => {
    const p = path.join(dir, e.name);
    if (e.isDirectory()) return listFiles(p, ext);
    return !ext || p.endsWith(ext) ? [p] : [];
  });
}

export async function buildApk({ quiet = false } = {}) {
  const log = quiet ? () => {} : (m) => console.log(m);
  const t0 = Date.now();
  const tools = findTools();
  const androidJar = await findAndroidJar();
  fs.rmSync(BUILD, { recursive: true, force: true });
  for (const d of ['res', 'gen', 'classes', 'dex']) fs.mkdirSync(path.join(BUILD, d), { recursive: true });

  // 1. Resources.
  const resZip = path.join(BUILD, 'res', 'compiled.zip');
  run(tools.aapt2, ['compile', '--dir', path.join(APP, 'res'), '-o', resZip]);
  const baseApk = path.join(BUILD, 'base.apk');
  const linkArgs = ['link', '-I', androidJar, '--manifest', path.join(APP, 'AndroidManifest.xml'),
    '-o', baseApk, '--java', path.join(BUILD, 'gen'),
    '--min-sdk-version', String(MIN_SDK), '--target-sdk-version', String(TARGET_SDK),
    '--version-code', String(VERSION.code), '--version-name', VERSION.name];
  if (fs.existsSync(path.join(APP, 'assets'))) linkArgs.push('-A', path.join(APP, 'assets'));
  linkArgs.push(resZip);
  run(tools.aapt2, linkArgs);
  log('resources linked');

  // 2. Java -> class files (Java 8 bytecode, no lambdas: dx cannot desugar them).
  const sources = [...listFiles(path.join(APP, 'java'), '.java'), ...listFiles(path.join(BUILD, 'gen'), '.java')];
  run('javac', ['-source', '8', '-target', '8', '-Xlint:-options', '-proc:none', '-encoding', 'UTF-8',
    '-bootclasspath', androidJar, '-d', path.join(BUILD, 'classes'), ...sources]);
  log(`compiled ${sources.length} Java files`);

  // 3. Dex.
  const dexOut = path.join(BUILD, 'dex');
  if (tools.d8) {
    const classes = listFiles(path.join(BUILD, 'classes'), '.class');
    run(tools.d8, ['--release', '--min-api', String(MIN_SDK), '--lib', androidJar, '--output', dexOut, ...classes]);
  } else {
    run(tools.dx, ['--dex', '--min-sdk-version=26', `--output=${path.join(dexOut, 'classes.dex')}`, path.join(BUILD, 'classes')]);
  }
  log('dexed');

  // 4. Package, align, sign.
  run('zip', ['-q', '-j', baseApk, path.join(dexOut, 'classes.dex')]);
  const aligned = path.join(BUILD, 'aligned.apk');
  run(tools.zipalign, ['-f', '-p', '4', baseApk, aligned]);
  fs.mkdirSync(path.dirname(OUT), { recursive: true });
  run(tools.apksigner, ['sign', '--ks', KEYSTORE, '--ks-pass', 'pass:android', '--key-pass', 'pass:android',
    '--ks-key-alias', 'ducktail73', '--min-sdk-version', String(MIN_SDK), '--v4-signing-enabled', 'false', '--out', OUT, aligned]);
  run(tools.apksigner, ['verify', '--min-sdk-version', String(MIN_SDK), OUT]);
  const size = (fs.statSync(OUT).size / 1048576).toFixed(1);
  log(`apk: ${path.relative(ROOT, OUT)} (${size} MB, v${VERSION.name}) in ${((Date.now() - t0) / 1000).toFixed(1)} s`);
  return OUT;
}

if (import.meta.url === `file://${process.argv[1]}`) {
  buildApk().catch((e) => {
    console.error(e.message);
    process.exit(1);
  });
}
