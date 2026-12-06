// Kayıt formunun ekrandan bağımsız kuralları.
// Çalıştırma: node --test src/test/js/register-logic.test.cjs
const test = require('node:test');
const assert = require('node:assert/strict');
const register = require('../../main/webapp/js/register-logic.js');

const valid = {
  username: 'ada',
  email: 'ada@ornek.test',
  password: 'ornek-parola'
};

test('geçerli kayıtta hata yok', () => {
  assert.deepEqual(register.validate(valid), {});
});

test('baştaki ve sondaki boşluklar kullanıcı adı ve e-postada sayılmaz', () => {
  assert.deepEqual(register.validate({
    username: '  ada  ',
    email: '  ada@ornek.test  ',
    password: 'ornek-parola'
  }), {});
});

test('boş alanlar ayrı ayrı bildirilir', () => {
  assert.deepEqual(register.validate({ username: ' ', email: '', password: '   ' }), {
    username: 'boş olamaz',
    email: 'boş olamaz',
    password: 'boş olamaz'
  });
});

test('kısa, uzun ve yasak karakterli kullanıcı adı reddedilir', () => {
  assert.equal(register.validate({ ...valid, username: 'ab' }).username,
    'en az 3, en fazla 30 karakter olabilir');
  assert.equal(register.validate({ ...valid, username: 'a'.repeat(31) }).username,
    'en az 3, en fazla 30 karakter olabilir');
  assert.equal(register.validate({ ...valid, username: 'ada lovelace' }).username,
    'yalnızca İngilizce harf, rakam, nokta, alt çizgi ve tire içerebilir');
});

test('geçersiz e-posta reddedilir', () => {
  assert.equal(register.validate({ ...valid, email: 'ada' }).email,
    'geçerli bir e-posta adresi olmalı');
});

test('parola 8 ile 100 karakter arasında olmalı', () => {
  assert.equal(register.validate({ ...valid, password: 'kisa' }).password,
    'en az 8, en fazla 100 karakter olabilir');
  assert.equal(register.validate({ ...valid, password: 'a'.repeat(101) }).password,
    'en az 8, en fazla 100 karakter olabilir');
});

test('istek gövdesi kırpılmış ad ve e-posta taşır, parolayı olduğu gibi bırakır', () => {
  assert.deepEqual(register.buildPayload({
    username: ' ada ',
    email: ' Ada@Ornek.test ',
    password: ' ornek-parola '
  }), {
    username: 'ada',
    email: 'Ada@Ornek.test',
    password: ' ornek-parola '
  });
});

test('doğrulama mesajı ilgili alana yazılır', () => {
  assert.deepEqual(register.fieldError(400, { message: 'username: boş olamaz' }), {
    field: 'username',
    message: 'boş olamaz'
  });
});

test('alınmış kullanıcı adı ve e-posta kendi alanına yazılır', () => {
  assert.equal(register.fieldError(409, { message: 'Bu kullanıcı adı alınmış' }).field, 'username');
  assert.equal(register.fieldError(409, { message: 'Bu e-posta adresi alınmış' }).field, 'email');
  assert.equal(register.fieldError(409, { message: 'Bu kullanıcı adı veya e-posta adresi alınmış' }), null);
});

test('sunucu mesajı yoksa duruma göre metin üretilir', () => {
  assert.equal(register.describeError(0, null), 'Sunucuya ulaşılamadı, bağlantınızı kontrol edin');
  assert.equal(register.describeError(500, { message: 'olmadı' }), 'olmadı');
  assert.equal(register.describeError(500, null), 'Beklenmeyen bir hata oluştu (500)');
});
