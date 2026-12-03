// API yardımcısının testleri; gerçek ağ yerine sahte bir fetch kullanılır.
// Çalıştırma: node --test src/test/js/api.test.cjs
const test = require('node:test');
const assert = require('node:assert/strict');
const { createApi } = require('../../main/webapp/js/api.js');

function fakeFetch(status, text, calls) {
  return async (url, options) => {
    calls.push({ url, options });
    return { ok: status >= 200 && status < 300, status, text: async () => text };
  };
}

test('başarılı yanıtın JSON gövdesi döner, yol API köküne eklenir', async () => {
  const calls = [];
  const api = createApi(fakeFetch(200, '{"title":"Parazit"}', calls), 'api');

  assert.deepEqual(await api.get('/movies/1'), { title: 'Parazit' });
  assert.equal(calls[0].url, 'api/movies/1');
  assert.equal(calls[0].options.method, 'GET');
});

test('gövde gönderilirse JSON olarak ve başlıkla gider', async () => {
  const calls = [];
  const api = createApi(fakeFetch(201, '{"id":"x"}', calls), 'api');

  await api.send('POST', '/reviews', { rating: 8 });

  assert.equal(calls[0].options.body, '{"rating":8}');
  assert.equal(calls[0].options.headers['Content-Type'], 'application/json');
});

test('gövdesiz yanıt (204) null döner', async () => {
  const api = createApi(fakeFetch(204, '', []), 'api');

  assert.equal(await api.send('DELETE', '/reviews/1'), null);
});

test('hata yanıtında durum kodu ve sunucunun hata gövdesi fırlatılır', async () => {
  const api = createApi(fakeFetch(404, '{"message":"Film bulunamadı"}', []), 'api');

  await assert.rejects(api.get('/movies/x'), { status: 404, body: { message: 'Film bulunamadı' } });
});

test('sunucuya ulaşılamazsa durum kodu 0', async () => {
  const api = createApi(async () => { throw new TypeError('Failed to fetch'); }, 'api');

  await assert.rejects(api.get('/movies'), { status: 0, body: null });
});
