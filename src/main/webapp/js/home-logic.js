// Ana sayfa: API yanıtlarını ekranda gösterilecek düz metinlere çevirir. DOM kullanmaz;
// tarayıcıda window.HomeLogic, Node testlerinde module.exports olarak kullanılır.
(function (root) {
  'use strict';

  const format = typeof module !== 'undefined' && module.exports ? require('./format.js') : root.Format;

  function movieHref(id) {
    return 'movie.html?id=' + encodeURIComponent(id);
  }

  function yearText(year) {
    return year ? String(year) : '';
  }

  /** "Bu hafta çok puanlananlar" kartları (GET /api/movies/popular). */
  function popularCards(list, genres) {
    return (list || []).map(function (item) {
      const movie = item.movie;
      return {
        id: movie.id,
        href: movieHref(movie.id),
        title: movie.title,
        year: yearText(movie.releaseYear),
        posterUrl: movie.posterUrl || null,
        initials: format.initials(movie.title),
        rating: format.rating(movie.averageRating, movie.ratingCount),
        weekly: 'Bu hafta ' + format.count(item.reviewCount) + ' yorum',
        genres: (movie.genres || []).map(function (code) { return format.genreLabel(code, genres); })
      };
    });
  }

  /** "Son yorumlar" kartları (GET /api/reviews/recent). Silinmiş kullanıcı/film için yer tutucu metin. */
  function recentCards(page, now) {
    return ((page && page.content) || []).map(function (review) {
      const username = review.user && review.user.username;
      const movie = review.movie || {};
      return {
        id: review.id,
        username: username || 'Silinmiş kullanıcı',
        initial: username ? format.initials(username) : '?',
        movieTitle: movie.title || 'Silinmiş film',
        movieYear: yearText(movie.releaseYear),
        // Film silinmişse (başlığı gelmiyorsa) bağlantı verilmez, film adı düz metin gösterilir
        movieHref: movie.title ? movieHref(movie.id) : null,
        rating: String(review.rating),
        comment: review.comment || null,
        time: format.timeAgo(review.createdAt, now),
        edited: review.updatedAt !== review.createdAt
      };
    });
  }

  /** "En yüksek puanlılar" satırları (GET /api/movies?sort=rating). Hiç puanı olmayan film listelenmez. */
  function topRatedRows(page) {
    return ((page && page.content) || [])
      .filter(function (movie) { return movie.ratingCount > 0; })
      .map(function (movie, index) {
        return {
          id: movie.id,
          href: movieHref(movie.id),
          rank: String(index + 1).padStart(2, '0'),
          title: movie.title,
          year: yearText(movie.releaseYear),
          director: movie.director,
          rating: format.rating(movie.averageRating, movie.ratingCount),
          ratingCount: format.ratingCount(movie.ratingCount)
        };
      });
  }

  const api = { popularCards: popularCards, recentCards: recentCards, topRatedRows: topRatedRows };

  if (typeof module !== 'undefined' && module.exports) {
    module.exports = api;
  } else {
    root.HomeLogic = api;
  }
})(typeof window !== 'undefined' ? window : this);
