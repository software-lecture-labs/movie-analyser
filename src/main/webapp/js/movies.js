// Film listesi: arama, sıralama, tür filtresi ve sayfalama. Durum adres çubuğunda tutulur;
// böylece sayfa yenilenince ya da bağlantı paylaşılınca aynı liste görünür.
(function () {
  'use strict';

  const logic = window.MoviesLogic;
  const SKELETON_COUNT = 8;

  const el = {
    form: document.getElementById('search-form'),
    input: document.getElementById('search-input'),
    clear: document.getElementById('search-clear'),
    filters: document.getElementById('filters'),
    sortButtons: Array.from(document.querySelectorAll('[data-sort]')),
    genre: document.getElementById('genre-select'),
    note: document.getElementById('search-note'),
    count: document.getElementById('result-count'),
    list: document.getElementById('movie-list'),
    empty: document.getElementById('movie-empty'),
    error: document.getElementById('movie-error'),
    pager: document.getElementById('pager'),
    prev: document.getElementById('prev-page'),
    next: document.getElementById('next-page'),
    pageLabel: document.getElementById('page-label')
  };

  let state = logic.parseState(window.location.search);
  let genres = [];
  // Hızlı arka arkaya değişikliklerde yalnızca son isteğin yanıtı çizilir
  const requests = logic.latestRequestGuard();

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

  function poster(card) {
    const box = node('div', 'poster');
    if (card.posterUrl) {
      const img = node('img');
      img.src = card.posterUrl;
      img.alt = card.title;
      img.loading = 'lazy';
      // Afiş yüklenemezse baş harfler gösterilir
      img.addEventListener('error', function () {
        box.textContent = card.initials;
      });
      box.appendChild(img);
    } else {
      box.textContent = card.initials;
      box.setAttribute('aria-hidden', 'true');
    }
    return box;
  }

  function movieCard(card) {
    const link = node('a', 'poster-card');
    link.href = card.href;
    link.appendChild(poster(card));
    const body = node('div', 'poster-card-body');
    body.appendChild(node('span', 'poster-card-title', card.title));
    body.appendChild(node('span', 'meta', [card.year, card.director].filter(Boolean).join(' · ')));
    const score = node('span', 'poster-card-score');
    score.appendChild(node('span', 'rating-badge', card.rating));
    score.appendChild(node('span', 'meta', card.ratingCount));
    body.appendChild(score);
    if (card.genres.length) {
      const chips = node('span', 'chips');
      card.genres.forEach(function (genre) { chips.appendChild(node('span', 'chip', genre)); });
      body.appendChild(chips);
    }
    link.appendChild(body);
    return link;
  }

  /** Kontrolleri duruma göre ayarlar; aramada sıralama ve tür kapalıdır (arama uç noktası almıyor). */
  function syncControls() {
    el.input.value = state.q;
    el.clear.hidden = !state.q;
    el.note.hidden = !state.q;
    el.sortButtons.forEach(function (button) {
      button.setAttribute('aria-pressed', String(button.dataset.sort === state.sort));
      button.disabled = Boolean(state.q);
    });
    el.genre.value = state.genre;
    el.genre.disabled = Boolean(state.q);
  }

  async function load() {
    const ticket = requests.next();
    syncControls();
    el.empty.hidden = true;
    el.error.hidden = true;
    el.pager.hidden = true;
    el.list.hidden = false;
    el.list.setAttribute('aria-busy', 'true');
    el.list.replaceChildren();
    for (let i = 0; i < SKELETON_COUNT; i++) {
      el.list.appendChild(node('div', 'skeleton skeleton-card'));
    }
    try {
      const page = await window.Api.get(logic.requestPath(state));
      if (!requests.isLatest(ticket)) {
        return;
      }
      const cards = logic.cards(page, genres);
      const paging = logic.pagination(page);
      el.list.replaceChildren(...cards.map(movieCard));
      el.list.hidden = cards.length === 0;
      el.empty.textContent = logic.emptyMessage(state, page);
      el.empty.hidden = cards.length !== 0;
      el.count.textContent = page.totalElements ? paging.total : '';
      el.pageLabel.textContent = paging.label;
      el.prev.disabled = !paging.hasPrev;
      el.next.disabled = !paging.hasNext;
      el.prev.dataset.page = paging.prev;
      el.next.dataset.page = paging.next;
      // Boş ama sonda kalmış bir sayfada da geri dönülebilsin diye sayfalama açık kalır
      el.pager.hidden = !paging.hasPrev && !paging.hasNext;
    } catch (failure) {
      if (!requests.isLatest(ticket)) {
        return;
      }
      el.list.replaceChildren();
      el.list.hidden = true;
      el.count.textContent = '';
      const message = failure && failure.body && failure.body.message;
      el.error.replaceChildren(node('span', null, (message || 'Filmler yüklenemedi.') + ' '));
      const retry = node('button', 'secondary', 'Tekrar dene');
      retry.type = 'button';
      retry.addEventListener('click', load);
      el.error.appendChild(retry);
      el.error.hidden = false;
    } finally {
      if (requests.isLatest(ticket)) {
        el.list.setAttribute('aria-busy', 'false');
      }
    }
  }

  /** Durumu değiştirir, tarayıcı geçmişine ekler (geri tuşu önceki listeye döner) ve yeniden yükler. */
  function update(changes) {
    state = Object.assign({}, state, changes);
    window.history.pushState(null, '', window.location.pathname + logic.toQuery(state));
    load();
  }

  // Geri / ileri tuşu: adres çubuğundaki duruma dönülür
  window.addEventListener('popstate', function () {
    state = logic.parseState(window.location.search);
    load();
  });

  el.form.addEventListener('submit', function (event) {
    event.preventDefault();
    update({ q: el.input.value.trim(), page: 1 });
  });
  el.clear.addEventListener('click', function () {
    update({ q: '', page: 1 });
    el.input.focus();
  });
  el.sortButtons.forEach(function (button) {
    button.addEventListener('click', function () {
      update({ sort: button.dataset.sort, page: 1 });
    });
  });
  el.genre.addEventListener('change', function () {
    update({ genre: el.genre.value, page: 1 });
  });
  [el.prev, el.next].forEach(function (button) {
    button.addEventListener('click', function () {
      update({ page: Number(button.dataset.page) });
      window.scrollTo({ top: 0 });
    });
  });

  // Tür seçenekleri bir kez yüklenir; yüklenemezse filtre yalnızca "Tüm türler" ile kalır
  window.Api.get('/genres').then(function (list) {
    genres = list;
    list.forEach(function (genre) {
      const option = node('option', null, genre.label);
      option.value = genre.code;
      el.genre.appendChild(option);
    });
    el.genre.value = state.genre;
  }).catch(function () {
    genres = [];
  }).finally(load);
})();
