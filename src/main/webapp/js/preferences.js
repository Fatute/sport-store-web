/* NEWSPORTS — Preferences Onboarding Interactions */
(function (window) {
  'use strict';

  var SPORT_MAP = {
    running: 'Chạy bộ',
    training: 'Tập luyện',
    basketball: 'Bóng rổ',
    football: 'Bóng đá',
    badminton: 'Cầu lông',
    cycling: 'Đạp xe'
  };

  var PREVIEW_PRODUCTS = [
    {
      id: 'pace-runner-01',
      name: 'PACE Runner 01',
      meta: 'Giày chạy bộ · Xanh rêu',
      price: 1290000,
      sports: ['running', 'badminton', 'cycling'],
      cats: ['shoes'],
      thumbType: 'sneaker'
    },
    {
      id: 'pace-dryfit-gr',
      name: 'PACE Dry-fit',
      meta: 'Áo thể thao · Xanh rêu',
      price: 349000,
      sports: ['training', 'running', 'football', 'badminton', 'cycling'],
      cats: ['apparel'],
      thumbType: 'shirt-green',
      imgSrc: '../images/shirt-green-2.svg'
    },
    {
      id: 'pace-court-7',
      name: 'PACE Court 7',
      meta: 'Bóng rổ · Size 7',
      price: 459000,
      sports: ['basketball'],
      cats: ['equipment'],
      thumbType: 'basketball',
      imgSrc: '../images/basketball.svg',
      warmBg: true
    },
    {
      id: 'pace-daily-bag',
      name: 'PACE Daily Bag',
      meta: 'Túi thể thao · Đen',
      price: 499000,
      sports: ['training', 'football', 'basketball', 'cycling'],
      cats: ['accessories'],
      thumbType: 'bag',
      imgSrc: '../images/duffel-bag.svg'
    }
  ];

  document.addEventListener('DOMContentLoaded', function () {
    var prefs = window.NewSports.getPrefs();
    var selectedSports = (prefs && prefs.sports) ? prefs.sports.slice() : ['running', 'training'];
    var selectedCats = (prefs && prefs.categories) ? prefs.categories.slice() : ['shoes', 'apparel'];

    var sportCards = document.querySelectorAll('.pref-sport-card');
    var catChips = document.querySelectorAll('.pref-cat-chip');
    var previewSub = document.getElementById('pref-preview-sub');
    var previewList = document.getElementById('pref-preview-list');
    var summaryTitle = document.getElementById('pref-summary-title');

    function syncUI() {
      sportCards.forEach(function (card) {
        var val = card.getAttribute('data-sport');
        var active = selectedSports.indexOf(val) !== -1;
        card.classList.toggle('is-selected', active);
        card.setAttribute('aria-pressed', active ? 'true' : 'false');
        card.querySelector('.pref-check-box').textContent = active ? '✓' : '';
      });

      catChips.forEach(function (chip) {
        var val = chip.getAttribute('data-cat');
        var active = selectedCats.indexOf(val) !== -1;
        chip.classList.toggle('is-selected', active);
        chip.setAttribute('aria-pressed', active ? 'true' : 'false');
        chip.querySelector('.pref-check-box').textContent = active ? '✓' : '';
      });

      summaryTitle.textContent = 'Đã chọn ' + selectedSports.length + ' bộ môn và ' + selectedCats.length + ' nhóm sản phẩm';

      if (selectedSports.length === 0) {
        previewSub.textContent = 'Gợi ý sản phẩm nổi bật tại NEWSPORTS';
      } else {
        var names = selectedSports.map(function (s) { return SPORT_MAP[s] || s; });
        previewSub.textContent = names.length === 1
          ? ('Dựa trên ' + names[0])
          : ('Dựa trên ' + names.slice(0, -1).join(', ') + ' và ' + names[names.length - 1]);
      }

      // Rank top 2 matching preview products
      var scored = PREVIEW_PRODUCTS.map(function (p) {
        var score = 0;
        p.sports.forEach(function (s) { if (selectedSports.indexOf(s) !== -1) score += 2; });
        p.cats.forEach(function (c) { if (selectedCats.indexOf(c) !== -1) score += 1; });
        return { product: p, score: score };
      });
      scored.sort(function (a, b) { return b.score - a.score; });

      var topTwo = scored.slice(0, 2).map(function (entry) { return entry.product; });
      previewList.innerHTML = '';
      topTwo.forEach(function (item) {
        var row = document.createElement('a');
        row.href = 'product-detail.html?id=' + item.id;
        row.className = 'pref-preview-item';

        var thumb = document.createElement('div');
        thumb.className = 'pref-preview-item__thumb' + (item.warmBg ? ' pref-preview-item__thumb--warm' : '');
        if (item.thumbType === 'sneaker') {
          thumb.innerHTML = '<div class="pref-preview-item__sneaker">' + window.NewSports.renderSneakerMarkup('../images/') + '</div>';
        } else {
          thumb.innerHTML = '<img src="' + item.imgSrc + '" alt="' + item.name + '" class="pref-preview-item__img" />';
        }

        var info = document.createElement('div');
        info.className = 'pref-preview-item__info';
        info.innerHTML =
          '<p class="pref-preview-item__name">' + item.name + '</p>' +
          '<p class="pref-preview-item__meta">' + item.meta + '</p>' +
          '<p class="pref-preview-item__price">' + window.NewSports.formatVND(item.price) + '</p>';

        row.appendChild(thumb);
        row.appendChild(info);
        previewList.appendChild(row);
      });
    }

    sportCards.forEach(function (card) {
      card.addEventListener('click', function () {
        var val = card.getAttribute('data-sport');
        var idx = selectedSports.indexOf(val);
        if (idx === -1) selectedSports.push(val);
        else selectedSports.splice(idx, 1);
        syncUI();
      });
    });

    catChips.forEach(function (chip) {
      chip.addEventListener('click', function () {
        var val = chip.getAttribute('data-cat');
        var idx = selectedCats.indexOf(val);
        if (idx === -1) selectedCats.push(val);
        else selectedCats.splice(idx, 1);
        syncUI();
      });
    });

    document.getElementById('pref-save-btn').addEventListener('click', function () {
      window.NewSports.savePrefs({
        sports: selectedSports,
        categories: selectedCats
      });
      window.NewSports.showToast('Đã lưu sở thích của bạn!');
      setTimeout(function () {
        window.location.href = 'home.html';
      }, 400);
    });

    syncUI();
  });
})(window);
