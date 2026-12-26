// Copies the text-reading library (Tesseract) into public/ocr, so that screenshots are read
// on the visitor's own device and never leave it. Runs by itself before "dev" and "build".
import { cpSync, mkdirSync } from 'node:fs';

const from = 'node_modules/';
const to = 'public/ocr/';
mkdirSync(to, { recursive: true });
cpSync(`${from}tesseract.js/dist/worker.min.js`, `${to}worker.min.js`);
cpSync(`${from}@tesseract.js-data/eng/4.0.0_best_int/eng.traineddata.gz`, `${to}eng.traineddata.gz`);
for (const kind of ['', '-simd', '-relaxedsimd']) {
  cpSync(`${from}tesseract.js-core/tesseract-core${kind}-lstm.wasm.js`, `${to}tesseract-core${kind}-lstm.wasm.js`);
}
