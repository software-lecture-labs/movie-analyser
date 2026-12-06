// Kayıt formunun DOM'dan bağımsız kuralları. Sunucudaki kayıt kurallarıyla aynıdır.
// Tarayıcıda window.RegisterLogic, Node testlerinde require ile kullanılır.
(function (root) {
  'use strict';

  const MIN_USERNAME = 3;
  const MAX_USERNAME = 30;
  const MIN_PASSWORD = 8;
  const MAX_PASSWORD = 100;
  const USERNAME_PATTERN = /^[A-Za-z0-9._-]+$/;
  const EMAIL_PATTERN = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;
  const FIELD_MESSAGE = /^(username|email|password): (.*)$/;

  function blank(value) {
    return (value || '').trim() === '';
  }

  /** Formdaki değerleri kontrol eder; alan adı -> mesaj eşlemesi döner (boşsa geçerli). */
  function validate(input) {
    const errors = {};
    const username = (input.username || '').trim();
    const email = (input.email || '').trim();
    const password = input.password || '';

    if (blank(input.username)) {
      errors.username = 'boş olamaz';
    } else if (username.length < MIN_USERNAME || username.length > MAX_USERNAME) {
      errors.username = 'en az 3, en fazla 30 karakter olabilir';
    } else if (!USERNAME_PATTERN.test(username)) {
      errors.username = 'yalnızca İngilizce harf, rakam, nokta, alt çizgi ve tire içerebilir';
    }

    if (blank(input.email)) {
      errors.email = 'boş olamaz';
    } else if (!EMAIL_PATTERN.test(email)) {
      errors.email = 'geçerli bir e-posta adresi olmalı';
    }

    if (blank(password)) {
      errors.password = 'boş olamaz';
    } else if (password.length < MIN_PASSWORD || password.length > MAX_PASSWORD) {
      errors.password = 'en az 8, en fazla 100 karakter olabilir';
    }

    return errors;
  }

  /** API'ye gidecek gövde. E-postanın küçük harfe çevrilmesi sunucuda yapılır. */
  function buildPayload(input) {
    return {
      username: (input.username || '').trim(),
      email: (input.email || '').trim(),
      password: input.password || ''
    };
  }

  /**
   * Sunucu mesajı tek bir alana aitse o alanı döner. Genel çakışmada null döner;
   * çağıran describeError ile formu üstten bildirir.
   */
  function fieldError(status, body) {
    const message = body && body.message;
    if (!message) {
      return null;
    }
    const matched = FIELD_MESSAGE.exec(message);
    if (matched) {
      return { field: matched[1], message: matched[2] };
    }
    if (status === 409 && message === 'Bu kullanıcı adı alınmış') {
      return { field: 'username', message: message };
    }
    if (status === 409 && message === 'Bu e-posta adresi alınmış') {
      return { field: 'email', message: message };
    }
    return null;
  }

  /** Sunucunun hata gövdesindeki mesajı; yoksa duruma göre anlaşılır bir metin. */
  function describeError(status, body) {
    if (body && body.message) {
      return body.message;
    }
    if (!status) {
      return 'Sunucuya ulaşılamadı, bağlantınızı kontrol edin';
    }
    return 'Beklenmeyen bir hata oluştu (' + status + ')';
  }

  const api = {
    validate: validate,
    buildPayload: buildPayload,
    fieldError: fieldError,
    describeError: describeError
  };

  if (typeof module !== 'undefined' && module.exports) {
    module.exports = api;
  } else {
    root.RegisterLogic = api;
  }
}(typeof window !== 'undefined' ? window : this));
