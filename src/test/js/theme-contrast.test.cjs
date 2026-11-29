// theme.css'teki renklerin okunabilirlik (WCAG AA) kontrolü.
// Çalıştırma: node --test src/test/js/theme-contrast.test.cjs
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');

const css = fs.readFileSync(path.join(__dirname, '../../main/webapp/css/theme.css'), 'utf8');

// Bir tema bloğundaki "--ad: #rrggbb;" tanımlarını okur
function tokens(selector) {
  const start = css.indexOf(selector + ' {');
  assert.notEqual(start, -1, selector + ' bloğu bulunamadı');
  const block = css.slice(start, css.indexOf('}', start));
  const result = {};
  for (const match of block.matchAll(/--([a-z-]+):\s*(#[0-9a-fA-F]{6})\s*;/g)) {
    result[match[1]] = match[2];
  }
  return result;
}

function luminance(hex) {
  const channels = [1, 3, 5].map((i) => parseInt(hex.slice(i, i + 2), 16) / 255)
    .map((c) => (c <= 0.03928 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4));
  return 0.2126 * channels[0] + 0.7152 * channels[1] + 0.0722 * channels[2];
}

function contrast(a, b) {
  const [light, dark] = [luminance(a), luminance(b)].sort((x, y) => y - x);
  return (light + 0.05) / (dark + 0.05);
}

const themes = { açık: tokens(':root'), koyu: tokens(':root[data-theme="dark"]') };

for (const [name, t] of Object.entries(themes)) {
  test(`${name} temada küçük vurgu metni zeminde en az 4.5:1`, () => {
    assert.ok(t['accent-text'], '--accent-text tanımlı olmalı');
    assert.ok(contrast(t['accent-text'], t.bg) >= 4.5, `oran: ${contrast(t['accent-text'], t.bg).toFixed(2)}`);
  });

  test(`${name} temada ana ve soluk metin zeminde en az 4.5:1`, () => {
    assert.ok(contrast(t.text, t.bg) >= 4.5);
    assert.ok(contrast(t.muted, t.bg) >= 4.5);
  });

  test(`${name} temada vurgu düğmesinin yazısı en az 4.5:1`, () => {
    assert.ok(contrast(t['accent-contrast'], t.accent) >= 4.5);
  });
}
