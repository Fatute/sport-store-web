/* NEWSPORTS — Home Page Interactions */
(function (window) {
  'use strict';

  var SPORT_LABELS = {
    running: 'chạy bộ',
    training: 'tập luyện',
    basketball: 'bóng rổ',
    football: 'bóng đá',
    badminton: 'cầu lông',
    cycling: 'đạp xe'
  };

  function updatePersonalizedSubtitle() {
    var subEl = document.getElementById('home-prefs-subtitle');
    if (!subEl) return;
    var prefs = window.NewSports.getPrefs();
    if (!prefs || !prefs.sports || prefs.sports.length === 0) {
      subEl.textContent = 'Gợi ý đa dạng sản phẩm nổi bật tại NEWSPORTS.';
      return;
    }
    var labels = prefs.sports.map(function (s) { return SPORT_LABELS[s] || s; });
    if (labels.length === 1) {
      subEl.textContent = 'Ưu tiên cho bạn yêu ' + labels[0] + '.';
    } else {
      subEl.textContent = 'Ưu tiên cho bạn yêu ' + labels.slice(0, -1).join(', ') + ' và ' + labels[labels.length - 1] + '.';
    }
  }

  var rows = [];
  function setupRows() {
    document.querySelectorAll('.home-section').forEach(function (section) {
      var grid = section.querySelector('.product-grid');
      var pager = section.querySelector('.pager');
      var prev = pager.firstElementChild;
      var next = pager.lastElementChild;
      var page = 0;

      // Mỗi dòng có thứ tự riêng nhưng dùng chung mẫu sản phẩm.
      productCards(section.id.slice(8)).forEach(function (card, index) {
        if (section.id === 'section-for-you' && index < 3) {
          card.querySelector('.product-card__media').insertAdjacentHTML('beforeend',
            '<span class="product-card__badge product-card__badge--for-you">DÀNH CHO BẠN</span>');
        }
        grid.appendChild(card);
      });

      function showPage(number) {
        var cards = Array.from(grid.children).filter(function (card) {
          return !card.classList.contains('filtered-out');
        });
        cards = cards.slice(0, 12);
        var size = Number(getComputedStyle(grid).getPropertyValue('--columns'));
        var pages = Math.ceil(cards.length / size);
        page = Math.max(0, Math.min(number, pages - 1));
        section.hidden = !cards.length;
        pager.hidden = pages <= 1;
        prev.disabled = page === 0;
        next.disabled = page >= pages - 1;
        pager.querySelector('span').textContent = (page + 1) + ' / ' + pages;

        Array.from(grid.children).forEach(function (card) { card.hidden = true; });
        var visible = cards.slice(page * size, (page + 1) * size);
        visible.forEach(function (card) { card.hidden = false; });
      }

      prev.onclick = function () { showPage(page - 1); };
      next.onclick = function () { showPage(page + 1); };
      rows.push(showPage);
      showPage(0);
    });
    var width = window.innerWidth;
    window.addEventListener('resize', function () {
      if (width === window.innerWidth) return;
      width = window.innerWidth;
      rows.forEach(function (showPage) { showPage(0); });
    });
  }

  function filterHomeProducts(query, categoryFilter) {
    var q = (query || '').trim().toLowerCase();
    var cat = (categoryFilter || '').trim().toLowerCase();
    var cards = document.querySelectorAll('.product-card');
    var banner = document.getElementById('home-filter-banner');
    var bannerText = document.getElementById('home-filter-text');
    var matches = new Set();

    cards.forEach(function (card) {
      var name = (card.getAttribute('data-name') || '').toLowerCase();
      var meta = (card.getAttribute('data-meta') || '').toLowerCase();
      var tags = (card.getAttribute('data-tags') || '').toLowerCase();

      var matchQ = !q || name.indexOf(q) !== -1 || meta.indexOf(q) !== -1;
      var matchCat = !cat || tags.indexOf(cat) !== -1;

      card.classList.toggle('filtered-out', !matchQ || !matchCat);
      if (matchQ && matchCat) matches.add(card.dataset.productId);
    });
    rows.forEach(function (showPage) { showPage(0); });

    if (banner && bannerText) {
      if (q || cat) {
        var label = q ? ('từ khóa "' + query + '"') : ('danh mục "' + cat + '"');
        bannerText.textContent = 'Đang lọc theo ' + label + ' · ' + matches.size + ' sản phẩm';
        banner.classList.add('is-visible');
      } else {
        banner.classList.remove('is-visible');
      }
    }
  }

  window.filterHomeProducts = function (q) {
    filterHomeProducts(q, '');
  };

  document.addEventListener('DOMContentLoaded', function () {
    setupRows();
    // Hydrate sneaker illustrations
    document.querySelectorAll('.home-hero-section [data-sneaker-slot]').forEach(function (slot) {
      slot.innerHTML = window.NewSports.renderSneakerMarkup('../images/');
    });

    updatePersonalizedSubtitle();

    // Apply URL query filters (?q=... or ?cat=...)
    var params = new URLSearchParams(window.location.search);
    var q = params.get('q') || '';
    var cat = params.get('cat') || '';
    var searchInput = document.getElementById('header-search-input');
    if (searchInput && q) searchInput.value = q;
    if (q || cat) {
      filterHomeProducts(q, cat);
    }

    // Live filter on search input
    if (searchInput) {
      searchInput.addEventListener('input', function () {
        filterHomeProducts(searchInput.value, '');
      });
    }

    // Reset filter button
    var resetBtn = document.getElementById('home-filter-reset');
    if (resetBtn) {
      resetBtn.addEventListener('click', function () {
        if (searchInput) searchInput.value = '';
        filterHomeProducts('', '');
        if (window.history && window.history.replaceState) {
          window.history.replaceState({}, '', 'home.html');
        }
      });
    }

    // Smooth scroll for "Khám phá ngay"
    document.querySelectorAll('[data-scroll-target]').forEach(function (el) {
      el.addEventListener('click', function (e) {
        e.preventDefault();
        var target = document.getElementById(el.getAttribute('data-scroll-target'));
        if (target) {
          target.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }
      });
    });
  });
})(window);
