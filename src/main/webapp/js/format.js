// Sayfaların ortak biçimlendirme yardımcıları (Türkçe sayı, tarih, baş harf).
// DOM kullanmaz; tarayıcıda window.Format, Node testlerinde module.exports olarak kullanılır.
(function (root) {
  'use strict';

  const MONTHS = ['Ocak', 'Şubat', 'Mart', 'Nisan', 'Mayıs', 'Haziran',
    'Temmuz', 'Ağustos', 'Eylül', 'Ekim', 'Kasım', 'Aralık'];
  const MINUTE = 60 * 1000;
  const HOUR = 60 * MINUTE;
  const DAY = 24 * HOUR;
  const WEEK = 7 * DAY;

  /** Ortalama puan: tek ondalık, virgülle (7,8). Puan yoksa "-". */
  function rating(average, count) {
    if (average === null || average === undefined || count === 0) {
      return '-';
    }
    return Number(average).toFixed(1).replace('.', ',');
  }

  /** Tam sayı, binlik ayırıcı nokta ile (1.204). */
  function count(value) {
    return String(Math.trunc(value)).replace(/\B(?=(\d{3})+(?!\d))/g, '.');
  }

  /** "124 değerlendirme"; hiç yoksa "Henüz puan yok". */
  function ratingCount(value) {
    return value ? count(value) + ' değerlendirme' : 'Henüz puan yok';
  }

  /** "3 saat önce"; bir haftadan eskiyse "1 Kasım 2026". */
  function timeAgo(isoDate, now) {
    const date = new Date(isoDate);
    const elapsed = (now || new Date()).getTime() - date.getTime();
    if (elapsed < MINUTE) {
      return 'az önce';
    }
    if (elapsed < HOUR) {
      return Math.floor(elapsed / MINUTE) + ' dakika önce';
    }
    if (elapsed < DAY) {
      return Math.floor(elapsed / HOUR) + ' saat önce';
    }
    if (elapsed < WEEK) {
      return Math.floor(elapsed / DAY) + ' gün önce';
    }
    return date.getUTCDate() + ' ' + MONTHS[date.getUTCMonth()] + ' ' + date.getUTCFullYear();
  }

  /** Afişi olmayan film için başlığın ilk iki kelimesinin baş harfleri (KU). */
  function initials(title) {
    const words = String(title || '').trim().split(/\s+/).filter(Boolean);
    if (words.length === 0) {
      return '?';
    }
    return words.slice(0, 2).map(function (word) {
      return word.charAt(0).toLocaleUpperCase('tr');
    }).join('');
  }

  /** Tür kodunu GET /api/genres listesindeki Türkçe ada çevirir; bulunamazsa kodun kendisi. */
  function genreLabel(code, genres) {
    const found = (genres || []).find(function (genre) { return genre.code === code; });
    return found ? found.label : code;
  }

  const api = {
    rating: rating,
    count: count,
    ratingCount: ratingCount,
    timeAgo: timeAgo,
    initials: initials,
    genreLabel: genreLabel
  };

  if (typeof module !== 'undefined' && module.exports) {
    module.exports = api;
  } else {
    root.Format = api;
  }
})(typeof window !== 'undefined' ? window : this);
