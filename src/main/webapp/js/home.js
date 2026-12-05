// Ana sayfa: üç bölümün verisini ayrı ayrı yükler ve çizer. Bir bölümün hatası
// diğerlerini etkilemez. Veriden gelen metinler yalnızca textContent ile yazılır.
(function () {
  'use strict';

  const logic = window.HomeLogic;
  const SKELETON_COUNT = 4;

  function el(tag, className, text) {
    const node = document.createElement(tag);
    if (className) {
      node.className = className;
    }
    if (text !== undefined && text !== null) {
      node.textContent = text;
    }
    return node;
  }

  function poster(posterUrl, initials, title) {
    const box = el('div', 'poster');
    if (posterUrl) {
      const img = el('img');
      img.src = posterUrl;
      img.alt = title;
      img.loading = 'lazy';
      // Afiş yüklenemezse baş harfler gösterilir
      img.addEventListener('error', function () {
        box.textContent = initials;
      });
      box.appendChild(img);
    } else {
      box.textContent = initials;
      box.setAttribute('aria-hidden', 'true');
    }
    return box;
  }

  function popularCard(card) {
    const link = el('a', 'poster-card');
    link.href = card.href;
    link.appendChild(poster(card.posterUrl, card.initials, card.title));
    const body = el('div', 'poster-card-body');
    body.appendChild(el('span', 'poster-card-title', card.title));
    body.appendChild(el('span', 'meta', card.year));
    const score = el('span', 'poster-card-score');
    score.appendChild(el('span', 'rating-badge', card.rating));
    score.appendChild(el('span', 'meta', card.weekly));
    body.appendChild(score);
    if (card.genres.length) {
      const chips = el('span', 'chips');
      card.genres.forEach(function (genre) { chips.appendChild(el('span', 'chip', genre)); });
      body.appendChild(chips);
    }
    link.appendChild(body);
    return link;
  }

  function recentCard(card) {
    const item = el('li', 'card review-card');
    const head = el('div', 'review-card-head');
    head.appendChild(el('span', 'avatar', card.initial));
    head.appendChild(el('span', 'review-card-user', card.username));
    head.appendChild(el('span', 'rating-badge', card.rating));
    item.appendChild(head);
    // Film adı ve yılı aynı satırda
    const movieLine = el('p', 'review-card-movie-line');
    const movie = el(card.movieHref ? 'a' : 'span', 'review-card-movie', card.movieTitle);
    if (card.movieHref) {
      movie.href = card.movieHref;
    }
    movieLine.appendChild(movie);
    if (card.movieYear) {
      movieLine.appendChild(el('span', 'meta', ' · ' + card.movieYear));
    }
    item.appendChild(movieLine);
    if (card.comment) {
      item.appendChild(el('p', 'review-card-comment', card.comment));
    }
    item.appendChild(el('p', 'meta', card.time + (card.edited ? ' · düzenlendi' : '')));
    return item;
  }

  function topRow(row) {
    const item = el('li', 'top-row');
    item.appendChild(el('span', 'top-rank', row.rank));
    const info = el('div', 'top-info');
    const title = el('a', 'top-title', row.title);
    title.href = row.href;
    info.appendChild(title);
    info.appendChild(el('span', 'meta', [row.year, row.director].filter(Boolean).join(' · ')));
    item.appendChild(info);
    const score = el('div', 'top-score');
    score.appendChild(el('span', 'top-rating', row.rating));
    score.appendChild(el('span', 'meta', row.ratingCount));
    item.appendChild(score);
    return item;
  }

  function showSkeleton(list, className) {
    list.replaceChildren();
    for (let i = 0; i < SKELETON_COUNT; i++) {
      list.appendChild(el(list.tagName === 'DIV' ? 'div' : 'li', 'skeleton ' + className));
    }
  }

  /**
   * Bir bölümü yükler: iskelet gösterir, veriyi çeker, kartları çizer; boşsa boş metni,
   * hata olursa hata metnini ve "Tekrar dene" düğmesini gösterir.
   */
  async function loadSection(id, skeletonClass, fetchItems, render) {
    const list = document.getElementById(id + '-list');
    const empty = document.getElementById(id + '-empty');
    const error = document.getElementById(id + '-error');
    empty.hidden = true;
    error.hidden = true;
    list.hidden = false;
    list.setAttribute('aria-busy', 'true');
    showSkeleton(list, skeletonClass);
    try {
      const items = await fetchItems();
      list.replaceChildren(...items.map(render));
      list.hidden = items.length === 0;
      empty.hidden = items.length !== 0;
    } catch (failure) {
      list.replaceChildren();
      list.hidden = true;
      error.replaceChildren(el('span', null, 'Bu bölüm yüklenemedi. '));
      const retry = el('button', 'secondary', 'Tekrar dene');
      retry.type = 'button';
      retry.addEventListener('click', function () {
        loadSection(id, skeletonClass, fetchItems, render);
      });
      error.appendChild(retry);
      error.hidden = false;
    } finally {
      list.setAttribute('aria-busy', 'false');
    }
  }

  // Tür adları bir kez yüklenir; yüklenemezse kodlar olduğu gibi gösterilir
  const genres = window.Api.get('/genres').catch(function () { return []; });

  loadSection('popular', 'skeleton-poster', async function () {
    return logic.popularCards(await window.Api.get('/movies/popular?days=7&size=10'), await genres);
  }, popularCard);

  loadSection('recent', 'skeleton-review', async function () {
    return logic.recentCards(await window.Api.get('/reviews/recent?size=6'), new Date());
  }, recentCard);

  loadSection('top', 'skeleton-row', async function () {
    return logic.topRatedRows(await window.Api.get('/movies?sort=rating&size=10'));
  }, topRow);
})();
