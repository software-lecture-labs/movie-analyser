// Film listesi: adres çubuğundaki durumu (arama, sıralama, tür, sayfa) okur/yazar, API isteğini
// kurar ve yanıtı karta çevirir. DOM kullanmaz; tarayıcıda window.MoviesLogic, Node'da module.exports.
(function (root) {
  'use strict';

  const format = typeof module !== 'undefined' && module.exports ? require('./format.js') : root.Format;
  const PAGE_SIZE = 24;
  const SORTS = ['title', 'rating', 'year'];
  const DEFAULTS = { q: '', sort: 'title', genre: '', page: 1 };

  /** "?q=&sort=&genre=&page=" metnini duruma çevirir; geçersiz değerler varsayılana döner. */
  function parseState(search) {
    const params = new URLSearchParams(search || '');
    const page = Number.parseInt(params.get('page'), 10);
    const sort = params.get('sort');
    return {
      q: (params.get('q') || '').trim(),
      sort: SORTS.includes(sort) ? sort : DEFAULTS.sort,
      genre: (params.get('genre') || '').trim(),
      page: Number.isInteger(page) && page > 0 ? page : DEFAULTS.page
    };
  }

  /** Durumu adres çubuğu metnine çevirir; varsayılan değerler yazılmaz. */
  function toQuery(state) {
    const params = new URLSearchParams();
    if (state.q) {
      params.set('q', state.q);
    }
    if (state.sort !== DEFAULTS.sort) {
      params.set('sort', state.sort);
    }
    if (state.genre) {
      params.set('genre', state.genre);
    }
    if (state.page !== DEFAULTS.page) {
      params.set('page', String(state.page));
    }
    const text = params.toString();
    return text ? '?' + text : '';
  }

  /** API yolu. Arama uç noktası sıralama ve tür almaz; arama varken bunlar kullanılmaz. */
  function requestPath(state) {
    const paging = 'page=' + state.page + '&size=' + PAGE_SIZE;
    if (state.q) {
      return '/movies/search?q=' + encodeURIComponent(state.q) + '&' + paging;
    }
    return '/movies?' + paging + '&sort=' + state.sort + (state.genre ? '&genre=' + encodeURIComponent(state.genre) : '');
  }

  function cards(page, genres) {
    return ((page && page.content) || []).map(function (movie) {
      return {
        id: movie.id,
        href: 'movie.html?id=' + encodeURIComponent(movie.id),
        title: movie.title,
        year: movie.releaseYear ? String(movie.releaseYear) : '',
        director: movie.director,
        posterUrl: movie.posterUrl || null,
        initials: format.initials(movie.title),
        rating: format.rating(movie.averageRating, movie.ratingCount),
        ratingCount: format.ratingCount(movie.ratingCount),
        genres: (movie.genres || []).map(function (code) { return format.genreLabel(code, genres); })
      };
    });
  }

  function pagination(page) {
    const total = Math.max(page.totalPages, 1);
    return {
      label: 'Sayfa ' + page.page + ' / ' + total,
      total: format.count(page.totalElements) + ' film',
      hasPrev: page.page > 1,
      hasNext: page.page < total,
      // Son sayfadan ileri bir sayfadaysa (ör. eski bir bağlantı) önceki, son sayfadır
      prev: Math.min(Math.max(page.page - 1, 1), total),
      next: Math.min(page.page + 1, total)
    };
  }

  /** Liste boşken gösterilecek metin; filmler varsa ama sayfa boşsa "kayıt yok" denmez. */
  function emptyMessage(state, page) {
    if (state.q) {
      return '"' + state.q + '" aramasına uyan film bulunamadı.';
    }
    if (page && page.totalElements > 0) {
      return 'Bu sayfada film yok.';
    }
    return state.genre ? 'Bu türde henüz film yok.' : 'Henüz film eklenmemiş.';
  }

  /**
   * Arka arkaya gönderilen isteklerden yalnızca sonuncusunun yanıtını geçerli sayar. Kullanıcı
   * sıralamayı ya da türü hızlı değiştirirse yanıtlar farklı sırada dönebilir; eski bir yanıt
   * yeni listenin üstüne yazılmasın diye her istek bir numara alır.
   */
  function latestRequestGuard() {
    let latest = 0;
    return {
      next: function () {
        latest += 1;
        return latest;
      },
      isLatest: function (token) {
        return token === latest;
      }
    };
  }

  const api = {
    PAGE_SIZE: PAGE_SIZE, parseState: parseState, toQuery: toQuery, requestPath: requestPath,
    cards: cards, pagination: pagination, emptyMessage: emptyMessage,
    latestRequestGuard: latestRequestGuard
  };

  if (typeof module !== 'undefined' && module.exports) {
    module.exports = api;
  } else {
    root.MoviesLogic = api;
  }
})(typeof window !== 'undefined' ? window : this);
