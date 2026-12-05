// Film detay: film bilgisini, puan dağılımını ve yorumları ekranda gösterilecek metinlere çevirir.
// DOM kullanmaz; tarayıcıda window.MovieLogic, Node testlerinde module.exports olarak kullanılır.
(function (root) {
  'use strict';

  const format = typeof module !== 'undefined' && module.exports ? require('./format.js') : root.Format;
  const MAX_RATING = 10;

  /** "?id=..." içindeki film id'si; yoksa boş metin. */
  function movieIdFrom(search) {
    return (new URLSearchParams(search || '').get('id') || '').trim();
  }

  function header(movie, genres) {
    return {
      title: movie.title,
      meta: [movie.releaseYear, movie.director].filter(Boolean).join(' · '),
      description: movie.description || null,
      posterUrl: movie.posterUrl || null,
      initials: format.initials(movie.title),
      genres: (movie.genres || []).map(function (code) { return format.genreLabel(code, genres); }),
      rating: format.rating(movie.averageRating, movie.ratingCount),
      ratingCount: format.ratingCount(movie.ratingCount),
      // 10 parçalı çubuğun yüzde olarak doluluğu (7,8 → 78)
      fill: movie.ratingCount ? Math.round((movie.averageRating / MAX_RATING) * 100) : 0,
      rateHref: 'review.html?movieId=' + encodeURIComponent(movie.id)
    };
  }

  /** Puan dağılımı satırları, 10'dan 1'e; çubuk genişliği en kalabalık puana oranla. */
  function distribution(response) {
    const counts = (response && response.counts) || [];
    const max = counts.reduce(function (top, item) { return Math.max(top, item.count); }, 0);
    return counts.slice().sort(function (a, b) { return b.rating - a.rating; }).map(function (item) {
      return {
        rating: String(item.rating),
        count: format.count(item.count),
        width: max ? Math.round((item.count / max) * 100) : 0,
        top: max > 0 && item.count === max
      };
    });
  }

  /** Sayfadaki yorumların tekrarsız kullanıcı id'leri (adları ayrıca okunur). */
  function userIds(page) {
    const ids = ((page && page.content) || []).map(function (review) { return review.userId; });
    return ids.filter(function (id, index) { return id && ids.indexOf(id) === index; });
  }

  /** Yorum satırları; {@code usernames} id → kullanıcı adı, bulunamayan kullanıcı yer tutucu alır. */
  function reviewItems(page, usernames, now) {
    return ((page && page.content) || []).map(function (review) {
      const username = usernames[review.userId];
      return {
        id: review.id,
        username: username || 'Silinmiş kullanıcı',
        initial: username ? format.initials(username) : '?',
        rating: String(review.rating),
        comment: review.comment || null,
        time: format.timeAgo(review.createdAt, now),
        edited: review.updatedAt !== review.createdAt
      };
    });
  }

  const api = {
    movieIdFrom: movieIdFrom, header: header, distribution: distribution, userIds: userIds, reviewItems: reviewItems
  };

  if (typeof module !== 'undefined' && module.exports) {
    module.exports = api;
  } else {
    root.MovieLogic = api;
  }
})(typeof window !== 'undefined' ? window : this);
