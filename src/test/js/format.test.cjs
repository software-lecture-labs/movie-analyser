// Sayfaların ortak biçimlendirme yardımcılarının testleri.
// Çalıştırma: node --test src/test/js/format.test.cjs
const test = require('node:test');
const assert = require('node:assert/strict');
const format = require('../../main/webapp/js/format.js');

test('puan tek ondalık ve virgülle yazılır, puan yoksa tire', () => {
  assert.equal(format.rating(7.84), '7,8');
  assert.equal(format.rating(10), '10,0');
  assert.equal(format.rating(0, 0), '-');
  assert.equal(format.rating(null), '-');
});

test('sayılarda binlik ayırıcı nokta', () => {
  assert.equal(format.count(1204), '1.204');
  assert.equal(format.count(12), '12');
  assert.equal(format.count(1000000), '1.000.000');
});

test('değerlendirme sayısı metni', () => {
  assert.equal(format.ratingCount(0), 'Henüz puan yok');
  assert.equal(format.ratingCount(1), '1 değerlendirme');
  assert.equal(format.ratingCount(2311), '2.311 değerlendirme');
});

test('zaman "önce" biçiminde yazılır', () => {
  const now = new Date('2026-11-29T12:00:00Z');
  assert.equal(format.timeAgo('2026-11-29T11:59:40Z', now), 'az önce');
  assert.equal(format.timeAgo('2026-11-29T11:45:00Z', now), '15 dakika önce');
  assert.equal(format.timeAgo('2026-11-29T09:00:00Z', now), '3 saat önce');
  assert.equal(format.timeAgo('2026-11-27T12:00:00Z', now), '2 gün önce');
});

test('bir haftadan eski tarihler gün ay yıl olarak yazılır', () => {
  const now = new Date('2026-11-29T12:00:00Z');
  assert.equal(format.timeAgo('2026-11-01T12:00:00Z', now), '1 Kasım 2026');
});

test('afişi olmayan film için başlığın baş harfleri', () => {
  assert.equal(format.initials('Kış Uykusu'), 'KU');
  assert.equal(format.initials('Bir Zamanlar Anadolu\'da'), 'BZ');
  assert.equal(format.initials('Oppenheimer'), 'O');
  assert.equal(format.initials('  '), '?');
});

test('tür kodu Türkçe ada çevrilir, bilinmeyen kod olduğu gibi kalır', () => {
  const genres = [{ code: 'drama', label: 'Dram' }, { code: 'science_fiction', label: 'Bilim Kurgu' }];
  assert.equal(format.genreLabel('science_fiction', genres), 'Bilim Kurgu');
  assert.equal(format.genreLabel('war', genres), 'war');
});
