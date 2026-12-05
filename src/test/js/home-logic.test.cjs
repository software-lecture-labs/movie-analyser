// Ana sayfanın veriyi ekrana hazırlayan mantığının testleri.
// Çalıştırma: node --test src/test/js/home-logic.test.cjs
const test = require('node:test');
const assert = require('node:assert/strict');
const home = require('../../main/webapp/js/home-logic.js');

const GENRES = [{ code: 'drama', label: 'Dram' }, { code: 'thriller', label: 'Gerilim' }];

function movie(overrides) {
  return Object.assign({
    id: 'm1', title: 'Parazit', director: 'Bong Joon-ho', releaseYear: 2019,
    posterUrl: null, genres: ['drama', 'thriller'], averageRating: 8.7, ratingCount: 1876
  }, overrides);
}

test('popüler film kartı: başlık, yıl, puan, haftalık yorum sayısı ve Türkçe türler', () => {
  const [card] = home.popularCards([{ movie: movie(), reviewCount: 5 }], GENRES);

  assert.deepEqual(card, {
    id: 'm1', href: 'movie.html?id=m1', title: 'Parazit', year: '2019', posterUrl: null, initials: 'P',
    rating: '8,7', weekly: 'Bu hafta 5 yorum', genres: ['Dram', 'Gerilim']
  });
});

test('puanı olmayan popüler film "-" gösterir', () => {
  const [card] = home.popularCards([{ movie: movie({ averageRating: 0, ratingCount: 0 }), reviewCount: 1 }], GENRES);

  assert.equal(card.rating, '-');
});

test('son yorum kartı: kullanıcı, baş harf, film, puan, yorum ve zaman', () => {
  const now = new Date('2026-12-03T12:00:00Z');
  const page = { content: [{
    id: 'r1', rating: 9, comment: 'Final çok sert.',
    createdAt: '2026-12-03T09:00:00Z', updatedAt: '2026-12-03T09:00:00Z',
    movie: { id: 'm1', title: 'Parazit', releaseYear: 2019, posterUrl: null, genres: ['drama'] },
    user: { id: 'u1', username: 'ela' }
  }] };

  assert.deepEqual(home.recentCards(page, now), [{
    id: 'r1', username: 'ela', initial: 'E', movieTitle: 'Parazit', movieYear: '2019',
    movieHref: 'movie.html?id=m1', rating: '9', comment: 'Final çok sert.', time: '3 saat önce', edited: false
  }]);
});

test('silinmiş kullanıcı ve film, yorumsuz ve düzenlenmiş yorum', () => {
  const now = new Date('2026-12-03T12:00:00Z');
  const page = { content: [{
    id: 'r2', rating: 6, comment: null,
    createdAt: '2026-12-01T12:00:00Z', updatedAt: '2026-12-02T12:00:00Z',
    movie: { id: 'm9', title: null, releaseYear: null, posterUrl: null, genres: [] },
    user: { id: 'u9', username: null }
  }] };

  const [card] = home.recentCards(page, now);

  assert.equal(card.username, 'Silinmiş kullanıcı');
  assert.equal(card.initial, '?');
  assert.equal(card.movieTitle, 'Silinmiş film');
  // Silinmiş filme bağlantı verilmez; yoksa "Film bulunamadı" sayfasına gidilirdi
  assert.equal(card.movieHref, null);
  assert.equal(card.movieYear, '');
  assert.equal(card.comment, null);
  assert.equal(card.edited, true);
  assert.equal(card.time, '2 gün önce');
});

test('en yüksek puanlılar: puanı olmayanlar çıkar, sıra iki haneli', () => {
  const page = { content: [
    movie({ id: 'a', title: 'A', averageRating: 9.0, ratingCount: 3 }),
    movie({ id: 'b', title: 'B', averageRating: 8.25, ratingCount: 4 }),
    movie({ id: 'c', title: 'C', averageRating: 0, ratingCount: 0 })
  ] };

  const rows = home.topRatedRows(page);

  assert.deepEqual(rows.map((row) => [row.rank, row.title, row.rating, row.ratingCount]),
    [['01', 'A', '9,0', '3 değerlendirme'], ['02', 'B', '8,3', '4 değerlendirme']]);
  assert.equal(rows[0].href, 'movie.html?id=a');
  assert.equal(rows[0].year, '2019');
  assert.equal(rows[0].director, 'Bong Joon-ho');
});

test('boş ya da eksik yanıt boş liste verir', () => {
  assert.deepEqual(home.popularCards([], GENRES), []);
  assert.deepEqual(home.popularCards(null, GENRES), []);
  assert.deepEqual(home.recentCards({ content: [] }, new Date()), []);
  assert.deepEqual(home.topRatedRows(null), []);
});
