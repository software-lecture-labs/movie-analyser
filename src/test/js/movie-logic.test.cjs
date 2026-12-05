// Film detay sayfasının mantığının testleri.
// Çalıştırma: node --test src/test/js/movie-logic.test.cjs
const test = require('node:test');
const assert = require('node:assert/strict');
const movie = require('../../main/webapp/js/movie-logic.js');

const GENRES = [{ code: 'drama', label: 'Dram' }, { code: 'thriller', label: 'Gerilim' }];

test('film id adres çubuğundan okunur; yoksa boş', () => {
  assert.equal(movie.movieIdFrom('?id=6b0c22ea0935aabe63c8ea53'), '6b0c22ea0935aabe63c8ea53');
  assert.equal(movie.movieIdFrom(''), '');
  assert.equal(movie.movieIdFrom('?id=%20'), '');
});

test('film başlık bilgisi: yıl ve yönetmen, türler, puan ve 10 parçalı çubuğun doluluğu', () => {
  const header = movie.header({
    id: 'm1', title: 'Parazit', director: 'Bong Joon-ho', releaseYear: 2019, description: 'İki aile.',
    posterUrl: null, genres: ['drama', 'thriller'], averageRating: 8.7, ratingCount: 1876
  }, GENRES);

  assert.deepEqual(header, {
    title: 'Parazit', meta: '2019 · Bong Joon-ho', description: 'İki aile.', posterUrl: null, initials: 'P',
    genres: ['Dram', 'Gerilim'], rating: '8,7', ratingCount: '1.876 değerlendirme', fill: 87,
    rateHref: 'review.html?movieId=m1'
  });
});

test('puanı olmayan filmde çubuk boş', () => {
  const header = movie.header({ id: 'm2', title: 'A', director: 'B', releaseYear: 2000, genres: [],
    averageRating: 0, ratingCount: 0 }, GENRES);

  assert.equal(header.rating, '-');
  assert.equal(header.fill, 0);
  assert.equal(header.description, null);
});

test('puan dağılımı 10dan 1e, en kalabalık satır işaretli, genişlik en kalabalığa oranla', () => {
  const counts = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10].map((rating) => ({ rating, count: rating === 10 ? 4 : rating === 7 ? 2 : 0 }));

  const rows = movie.distribution({ movieId: 'm1', counts, total: 6 });

  assert.equal(rows.length, 10);
  assert.deepEqual(rows[0], { rating: '10', count: '4', width: 100, top: true });
  assert.deepEqual(rows[3], { rating: '7', count: '2', width: 50, top: false });
  assert.deepEqual(rows[9], { rating: '1', count: '0', width: 0, top: false });
});

test('hiç puan yoksa dağılımda en kalabalık satır yok', () => {
  const counts = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10].map((rating) => ({ rating, count: 0 }));

  assert.ok(movie.distribution({ counts, total: 0 }).every((row) => row.width === 0 && !row.top));
});

test('yorumlar: kullanıcı adları ayrıca okunur, bulunamayan kullanıcı yer tutucu', () => {
  const page = { content: [
    { id: 'r1', userId: 'u1', rating: 9, comment: 'Çok iyi.', createdAt: '2026-12-03T09:00:00Z', updatedAt: '2026-12-03T10:00:00Z' },
    { id: 'r2', userId: 'u2', rating: 4, comment: null, createdAt: '2026-12-01T12:00:00Z', updatedAt: '2026-12-01T12:00:00Z' },
    { id: 'r3', userId: 'u1', rating: 8, comment: 'x', createdAt: '2026-12-03T11:59:30Z', updatedAt: '2026-12-03T11:59:30Z' }
  ] };

  assert.deepEqual(movie.userIds(page), ['u1', 'u2']);

  const items = movie.reviewItems(page, { u1: 'ela' }, new Date('2026-12-03T12:00:00Z'));
  assert.deepEqual(items[0], { id: 'r1', username: 'ela', initial: 'E', rating: '9', comment: 'Çok iyi.', time: '3 saat önce', edited: true });
  assert.equal(items[1].username, 'Silinmiş kullanıcı');
  assert.equal(items[1].initial, '?');
  assert.equal(items[1].comment, null);
  assert.equal(items[2].time, 'az önce');
});
