// Film detay: film bilgisi, ortalama, puan dağılımı ve sayfalı yorumlar.
// Film yoksa ya da id bozuksa (API 404) "Film bulunamadı" bölümü gösterilir.
(function () {
  'use strict';

  const logic = window.MovieLogic;
  const REVIEW_PAGE_SIZE = 10;
  const movieId = logic.movieIdFrom(window.location.search);
  let reviewPage = 1;

  function $(id) {
    return document.getElementById(id);
  }

  function node(tag, className, text) {
    const item = document.createElement(tag);
    if (className) {
      item.className = className;
    }
    if (text !== undefined && text !== null) {
      item.textContent = text;
    }
    return item;
  }

  function showNotFound() {
    $('movie-view').hidden = true;
    $('not-found').hidden = false;
    document.title = 'Film bulunamadı - Movie Analyser';
  }

  function retryButton(onClick) {
    const button = node('button', 'secondary', 'Tekrar dene');
    button.type = 'button';
    button.addEventListener('click', onClick);
    return button;
  }

  function renderHeader(h) {
    document.title = h.title + ' - Movie Analyser';
    const posterBox = node('div', 'poster');
    if (h.posterUrl) {
      const img = node('img');
      img.src = h.posterUrl;
      img.alt = h.title;
      // Afiş yüklenemezse baş harfler gösterilir
      img.addEventListener('error', function () {
        posterBox.textContent = h.initials;
      });
      posterBox.appendChild(img);
    } else {
      posterBox.textContent = h.initials;
      posterBox.setAttribute('aria-hidden', 'true');
    }
    $('movie-poster').replaceChildren(posterBox);
    $('movie-title').textContent = h.title;
    $('movie-meta').textContent = h.meta;
    $('movie-genres').replaceChildren(...h.genres.map(function (genre) { return node('span', 'chip', genre); }));
    $('movie-description').textContent = h.description || '';
    $('movie-description').hidden = !h.description;
    $('rate-link').href = h.rateHref;
    $('score-value').textContent = h.rating;
    $('score-fill').style.width = h.fill + '%';
    $('score-count').textContent = h.ratingCount;
  }

  async function loadDistribution() {
    const list = $('dist-list');
    $('dist-error').hidden = true;
    try {
      const rows = logic.distribution(await window.Api.get('/movies/' + encodeURIComponent(movieId)
        + '/rating-distribution'));
      list.replaceChildren(...rows.map(function (row) {
        const item = node('li', 'dist-row' + (row.top ? ' dist-top' : ''));
        item.appendChild(node('span', 'dist-rating', row.rating));
        const bar = node('span', 'dist-bar');
        const fill = node('span');
        fill.style.width = row.width + '%';
        bar.appendChild(fill);
        item.appendChild(bar);
        item.appendChild(node('span', 'dist-count', row.count));
        item.setAttribute('aria-label', row.rating + ' puan: ' + row.count + ' yorum');
        return item;
      }));
    } catch (failure) {
      list.replaceChildren();
      $('dist-error').hidden = false;
    } finally {
      list.setAttribute('aria-busy', 'false');
    }
  }

  /** Kullanıcı adlarını okur; okunamayan kullanıcı yer tutucu adla gösterilir. */
  async function usernames(ids) {
    const pairs = await Promise.all(ids.map(function (id) {
      return window.Api.get('/users/' + encodeURIComponent(id))
        .then(function (user) { return [id, user.username]; })
        .catch(function () { return [id, null]; });
    }));
    return Object.fromEntries(pairs.filter(function (pair) { return pair[1]; }));
  }

  async function loadReviews() {
    const list = $('review-list');
    $('review-error').hidden = true;
    $('review-empty').hidden = true;
    list.setAttribute('aria-busy', 'true');
    try {
      const page = await window.Api.get('/movies/' + encodeURIComponent(movieId) + '/reviews?page='
        + reviewPage + '&size=' + REVIEW_PAGE_SIZE);
      const items = logic.reviewItems(page, await usernames(logic.userIds(page)), new Date());
      list.replaceChildren(...items.map(function (review) {
        const item = node('li', 'card review-item');
        const head = node('div', 'review-item-head');
        head.appendChild(node('span', 'avatar', review.initial));
        head.appendChild(node('span', 'review-item-user', review.username));
        head.appendChild(node('span', 'rating-badge', review.rating));
        item.appendChild(head);
        if (review.comment) {
          item.appendChild(node('p', 'review-item-comment', review.comment));
        }
        item.appendChild(node('p', 'meta', review.time + (review.edited ? ' · düzenlendi' : '')));
        return item;
      }));
      $('review-empty').hidden = items.length !== 0;
      const totalPages = Math.max(page.totalPages, 1);
      $('review-page').textContent = 'Sayfa ' + page.page + ' / ' + totalPages;
      $('review-prev').disabled = page.page <= 1;
      $('review-next').disabled = page.page >= totalPages;
      $('review-pager').hidden = totalPages <= 1;
    } catch (failure) {
      list.replaceChildren();
      $('review-error').replaceChildren(node('span', null, 'Yorumlar yüklenemedi. '), retryButton(loadReviews));
      $('review-error').hidden = false;
    } finally {
      list.setAttribute('aria-busy', 'false');
    }
  }

  async function loadMovie() {
    $('movie-error').hidden = true;
    try {
      const [movie, genres] = await Promise.all([
        window.Api.get('/movies/' + encodeURIComponent(movieId)),
        window.Api.get('/genres').catch(function () { return []; })
      ]);
      renderHeader(logic.header(movie, genres));
      $('movie-view').setAttribute('aria-busy', 'false');
      loadDistribution();
      loadReviews();
    } catch (failure) {
      if (failure.status === 404) {
        showNotFound();
        return;
      }
      $('movie-error').replaceChildren(node('span', null, 'Film yüklenemedi. '), retryButton(loadMovie));
      $('movie-error').hidden = false;
    }
  }

  $('review-prev').addEventListener('click', function () {
    reviewPage -= 1;
    loadReviews();
  });
  $('review-next').addEventListener('click', function () {
    reviewPage += 1;
    loadReviews();
  });

  if (movieId) {
    loadMovie();
  } else {
    showNotFound();
  }
})();
