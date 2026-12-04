import fs from 'node:fs';
import path from 'node:path';
import { ROOT } from './paths.js';

export const THEME = JSON.parse(fs.readFileSync(path.join(ROOT, 'config', 'theme.json'), 'utf8'));
export const C = THEME.colors;
export const ACCENTS = THEME.accents;
export const DEVICES = THEME.devices;
