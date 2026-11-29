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

  function filterHomeProducts(query, categoryFilter) {
    var q = (query || '').trim().toLowerCase();
    var cat = (categoryFilter || '').trim().toLowerCase();
    var cards = document.querySelectorAll('.product-card');
    var banner = document.getElementById('home-filter-banner');
    var bannerText = document.getElementById('home-filter-text');
    var matchCount = 0;

    cards.forEach(function (card) {
      var name = (card.getAttribute('data-name') || '').toLowerCase();
      var meta = (card.getAttribute('data-meta') || '').toLowerCase();
      var tags = (card.getAttribute('data-tags') || '').toLowerCase();

      var matchQ = !q || name.indexOf(q) !== -1 || meta.indexOf(q) !== -1;
      var matchCat = !cat || tags.indexOf(cat) !== -1;

      if (matchQ && matchCat) {
        card.style.display = '';
        matchCount++;
      } else {
        card.style.display = 'none';
      }
    });

    if (banner && bannerText) {
      if (q || cat) {
        var label = q ? ('từ khóa "' + query + '"') : ('danh mục "' + cat + '"');
        bannerText.textContent = 'Đang lọc theo ' + label + ' · ' + matchCount + ' kết quả hiển thị';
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
    // Hydrate sneaker illustrations
    document.querySelectorAll('[data-sneaker-slot]').forEach(function (slot) {
      slot.innerHTML = window.NewSports.renderSneakerMarkup('../images/');
    });

    updatePersonalizedSubtitle();

    // Add to cart buttons on product cards
    document.querySelectorAll('.product-card__add').forEach(function (btn) {
      btn.addEventListener('click', function (e) {
        e.preventDefault();
        e.stopPropagation();
        var card = btn.closest('.product-card');
        if (!card) return;
        window.NewSports.addToCart({
          id: card.getAttribute('data-cart-id'),
          productId: card.getAttribute('data-product-id'),
          name: card.getAttribute('data-name'),
          variant: card.getAttribute('data-variant'),
          unitLabel: card.getAttribute('data-unit') || 'sản phẩm',
          price: Number(card.getAttribute('data-price')),
          qty: 1,
          thumbType: card.getAttribute('data-thumb')
        });
      });
    });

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

    // Smooth scroll for "Khám phá ngay" & "Xem tất cả"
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
