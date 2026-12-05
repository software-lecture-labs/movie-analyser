// Film listesi sayfasının durum, istek ve kart mantığının testleri.
// Çalıştırma: node --test src/test/js/movies-logic.test.cjs
const test = require('node:test');
const assert = require('node:assert/strict');
const movies = require('../../main/webapp/js/movies-logic.js');

const GENRES = [{ code: 'drama', label: 'Dram' }];

test('adres çubuğundaki durum okunur, eksik ya da bozuk değerler varsayılana döner', () => {
  assert.deepEqual(movies.parseState('?q=%20Kış%20&sort=rating&genre=drama&page=3'),
    { q: 'Kış', sort: 'rating', genre: 'drama', page: 3 });
  assert.deepEqual(movies.parseState(''), { q: '', sort: 'title', genre: '', page: 1 });
  assert.deepEqual(movies.parseState('?sort=uydurma&page=-2'), { q: '', sort: 'title', genre: '', page: 1 });
});

test('liste isteği sıralama ve türü taşır, arama isteği arama uç noktasına gider', () => {
  assert.equal(movies.requestPath({ q: '', sort: 'rating', genre: 'drama', page: 2 }),
    '/movies?page=2&size=24&sort=rating&genre=drama');
  assert.equal(movies.requestPath({ q: '', sort: 'title', genre: '', page: 1 }),
    '/movies?page=1&size=24&sort=title');
  assert.equal(movies.requestPath({ q: 'kış uykusu', sort: 'year', genre: 'drama', page: 1 }),
    '/movies/search?q=k%C4%B1%C5%9F%20uykusu&page=1&size=24');
});

test('durum adres çubuğuna yalnızca varsayılandan farklı değerlerle yazılır', () => {
  assert.equal(movies.toQuery({ q: '', sort: 'title', genre: '', page: 1 }), '');
  assert.equal(movies.toQuery({ q: 'parazit', sort: 'rating', genre: 'drama', page: 2 }),
    '?q=parazit&sort=rating&genre=drama&page=2');
});

test('film kartı: başlık, yıl, yönetmen, puan, sayı ve türler', () => {
  const [card] = movies.cards({ content: [{
    id: 'm1', title: 'Mustang', director: 'Deniz Gamze Ergüven', releaseYear: 2015,
    posterUrl: 'https://x/p.jpg', genres: ['drama'], averageRating: 7.84, ratingCount: 418
  }] }, GENRES);

  assert.deepEqual(card, {
    id: 'm1', href: 'movie.html?id=m1', title: 'Mustang', year: '2015', director: 'Deniz Gamze Ergüven',
    posterUrl: 'https://x/p.jpg', initials: 'M', rating: '7,8', ratingCount: '418 değerlendirme', genres: ['Dram']
  });
});

test('sayfalama bilgisi', () => {
  assert.deepEqual(movies.pagination({ page: 2, totalPages: 5, totalElements: 110 }),
    { label: 'Sayfa 2 / 5', total: '110 film', hasPrev: true, hasNext: true, prev: 1, next: 3 });
  assert.deepEqual(movies.pagination({ page: 1, totalPages: 1, totalElements: 3 }),
    { label: 'Sayfa 1 / 1', total: '3 film', hasPrev: false, hasNext: false, prev: 1, next: 1 });
  assert.equal(movies.pagination({ page: 1, totalPages: 0, totalElements: 0 }).label, 'Sayfa 1 / 1');
});

test('olmayan bir sayfada önceki sayfaya dönülebilir', () => {
  const paging = movies.pagination({ page: 9, totalPages: 2, totalElements: 26 });

  assert.equal(paging.hasPrev, true);
  assert.equal(paging.prev, 2);
  assert.equal(paging.hasNext, false);
});

test('boş liste metni duruma göre seçilir', () => {
  const none = { totalElements: 0 };
  assert.equal(movies.emptyMessage({ q: 'zzz', genre: '' }, none), '"zzz" aramasına uyan film bulunamadı.');
  assert.equal(movies.emptyMessage({ q: '', genre: 'drama' }, none), 'Bu türde henüz film yok.');
  assert.equal(movies.emptyMessage({ q: '', genre: '' }, none), 'Henüz film eklenmemiş.');
  // Filmler var ama istenen sayfa sonda: liste boş, kayıt yok denmez
  assert.equal(movies.emptyMessage({ q: '', genre: '' }, { totalElements: 26 }), 'Bu sayfada film yok.');
});

test('yalnızca en son isteğin yanıtı geçerli sayılır', () => {
  const guard = movies.latestRequestGuard();
  const first = guard.next();
  const second = guard.next();

  // Önce gönderilen istek sonra dönerse yeni listenin üstüne yazmamalı
  assert.equal(guard.isLatest(first), false);
  assert.equal(guard.isLatest(second), true);
  assert.equal(guard.isLatest(guard.next()), true);
});
