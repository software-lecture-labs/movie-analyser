// Sayfaların ortak API yardımcısı. Sayfalar /<uygulama>/*.html altında, API aynı uygulamanın
// /api yolunda. Tarayıcıda window.Api, Node testlerinde createApi ile sahte fetch kullanılır.
(function (root) {
  'use strict';

  /** fetchFn ve API köküyle bir yardımcı üretir; başarısız yanıtta {status, body} fırlatır. */
  function createApi(fetchFn, base) {
    async function send(method, path, body) {
      let response;
      try {
        response = await fetchFn(base + path, {
          method: method,
          headers: body === undefined ? {} : { 'Content-Type': 'application/json' },
          body: body === undefined ? undefined : JSON.stringify(body)
        });
      } catch (networkError) {
        throw { status: 0, body: null };
      }
      const text = await response.text();
      const data = text ? JSON.parse(text) : null;
      if (!response.ok) {
        throw { status: response.status, body: data };
      }
      return data;
    }

    return {
      send: send,
      get: function (path) { return send('GET', path); }
    };
  }

  if (typeof module !== 'undefined' && module.exports) {
    module.exports = { createApi: createApi };
  } else {
    root.Api = createApi(root.fetch.bind(root), 'api');
  }
})(typeof window !== 'undefined' ? window : this);
