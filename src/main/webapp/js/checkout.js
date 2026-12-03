/* NEWSPORTS — Checkout Page Interactions */
(function (window) {
  'use strict';

  var FREE_SHIP_THRESHOLD = 699000;
  var SHIPPING_FEE = 30000;
  var PROMO_CODES = {
    'PACE10': 0.10,
    'NEWSPORTS': 50000
  };

  var LOCATION_DATA = {
    'TP. Hồ Chí Minh': {
      'Quận 7': ['Phường Tân Hưng', 'Phường Tân Phong', 'Phường Phú Mỹ'],
      'Quận 1': ['Phường Bến Nghé', 'Phường Bến Thành', 'Phường Đa Kao'],
      'TP. Thủ Đức': ['Phường Linh Trung', 'Phường Thảo Điền', 'Phường Hiệp Phú']
    },
    'Hà Nội': {
      'Quận Cầu Giấy': ['Phường Dịch Vọng', 'Phường Nghĩa Tân', 'Phường Mai Dịch'],
      'Quận Hoàn Kiếm': ['Phường Hàng Bạc', 'Phường Tràng Tiền', 'Phường Cửa Đông']
    },
    'Đà Nẵng': {
      'Quận Hải Châu': ['Phường Thạch Thang', 'Phường Hải Châu 1', 'Phường Hòa Thuận Tây']
    }
  };

  function getThumbMarkup(thumbType) {
    if (thumbType === 'sneaker') {
      return '<div class="co-item__sneaker">' + window.NewSports.renderSneakerMarkup('../images/') + '</div>';
    }
    if (thumbType === 'shirt-green') {
      return '<img src="../images/shirt-green-thumb.svg" alt="" class="co-item__img" />';
    }
    if (thumbType === 'shirt-cream') {
      return '<img src="../images/shirt-cream-thumb.svg" alt="" class="co-item__img" />';
    }
    if (thumbType === 'basketball') {
      return '<img src="../images/basketball-thumb.svg" alt="" class="co-item__img" />';
    }
    return '<img src="../images/duffel-bag.svg" alt="" class="co-item__img" />';
  }

  document.addEventListener('DOMContentLoaded', function () {
    var cart = window.NewSports.getCart();
    var selectedItems = cart.filter(function (c) { return c.selected; });
    if (selectedItems.length === 0) {
      selectedItems = window.NewSports.DEFAULT_CART.filter(function (c) { return c.selected; });
    }

    var appliedPromo = window.sessionStorage.getItem('newsports_promo') || '';
    var discountValSetting = PROMO_CODES[appliedPromo] || 0;
    var selectedPayment = 'COD';

    var itemsEl = document.getElementById('co-summary-items');
    var countEl = document.getElementById('co-summary-count');
    var subtotalLabelEl = document.getElementById('co-subtotal-label');
    var subtotalValEl = document.getElementById('co-subtotal-val');
    var shippingValEl = document.getElementById('co-shipping-val');
    var shipMethodPriceEl = document.getElementById('co-ship-method-price');
    var discountValEl = document.getElementById('co-discount-val');
    var grandValEl = document.getElementById('co-grand-val');
    var promoInput = document.getElementById('co-promo-input');

    if (appliedPromo && promoInput) promoInput.value = appliedPromo;

    function computeTotals() {
      var totalUnits = selectedItems.reduce(function (s, i) { return s + i.qty; }, 0);
      var subtotal = selectedItems.reduce(function (s, i) { return s + i.price * i.qty; }, 0);
      var shipping = subtotal >= FREE_SHIP_THRESHOLD ? 0 : SHIPPING_FEE;
      var discount = 0;
      if (discountValSetting > 0 && discountValSetting < 1) {
        discount = Math.round(subtotal * discountValSetting);
      } else if (discountValSetting >= 1) {
        discount = Math.min(subtotal, discountValSetting);
      }
      var total = Math.max(0, subtotal + shipping - discount);
      return { totalUnits: totalUnits, subtotal: subtotal, shipping: shipping, discount: discount, total: total };
    }

    function renderSummary() {
      var totals = computeTotals();
      countEl.textContent = totals.totalUnits + ' sản phẩm';
      itemsEl.innerHTML = '';

      selectedItems.forEach(function (item) {
        var box = document.createElement('div');
        box.className = 'co-item';
        var thumbCls = 'co-item__thumb' + (item.thumbType === 'basketball' ? ' co-item__thumb--warm' : '');
        box.innerHTML =
          '<div class="' + thumbCls + '">' + getThumbMarkup(item.thumbType) + '</div>' +
          '<p class="co-item__name">' + item.name + '</p>' +
          '<p class="co-item__variant">' + item.variant + '</p>' +
          '<p class="co-item__qty">Số lượng: ' + item.qty + '</p>' +
          '<p class="co-item__price">' + window.NewSports.formatVND(item.price * item.qty) + '</p>';
        itemsEl.appendChild(box);
      });

      subtotalLabelEl.textContent = 'Tạm tính (' + totals.totalUnits + ' sản phẩm)';
      subtotalValEl.textContent = window.NewSports.formatVND(totals.subtotal);
      var shipText = totals.shipping === 0 ? 'Miễn phí' : window.NewSports.formatVND(totals.shipping);
      shippingValEl.textContent = shipText;
      if (shipMethodPriceEl) shipMethodPriceEl.textContent = shipText;
      discountValEl.textContent = totals.discount > 0 ? ('−' + window.NewSports.formatVND(totals.discount)) : '0đ';
      grandValEl.textContent = window.NewSports.formatVND(totals.total);
    }

    // Location cascading selects
    var citySelect = document.getElementById('co-city');
    var distSelect = document.getElementById('co-district');
    var wardSelect = document.getElementById('co-ward');

    Object.keys(LOCATION_DATA).forEach(function (city) {
      var opt = document.createElement('option');
      opt.value = city;
      opt.textContent = city;
      citySelect.appendChild(opt);
    });

    function updateSelectStyle(sel) {
      sel.classList.toggle('is-placeholder', !sel.value);
    }

    citySelect.addEventListener('change', function () {
      updateSelectStyle(citySelect);
      distSelect.innerHTML = '<option value="">Chọn quận / huyện</option>';
      wardSelect.innerHTML = '<option value="">Chọn phường / xã</option>';
      var districts = LOCATION_DATA[citySelect.value] || {};
      Object.keys(districts).forEach(function (d) {
        var opt = document.createElement('option');
        opt.value = d;
        opt.textContent = d;
        distSelect.appendChild(opt);
      });
      updateSelectStyle(distSelect);
      updateSelectStyle(wardSelect);
    });

    distSelect.addEventListener('change', function () {
      updateSelectStyle(distSelect);
      wardSelect.innerHTML = '<option value="">Chọn phường / xã</option>';
      var districts = LOCATION_DATA[citySelect.value] || {};
      var wards = districts[distSelect.value] || [];
      wards.forEach(function (w) {
        var opt = document.createElement('option');
        opt.value = w;
        opt.textContent = w;
        wardSelect.appendChild(opt);
      });
      updateSelectStyle(wardSelect);
    });

    wardSelect.addEventListener('change', function () {
      updateSelectStyle(wardSelect);
    });

    // Payment method selection
    var payButtons = document.querySelectorAll('[data-payment]');
    payButtons.forEach(function (btn) {
      btn.addEventListener('click', function () {
        selectedPayment = btn.getAttribute('data-payment');
        payButtons.forEach(function (other) {
          var active = other === btn;
          other.classList.toggle('is-selected', active);
          var ring = other.querySelector('.co-radio-ring');
          var dot = other.querySelector('.co-radio-dot');
          if (ring) ring.src = active ? '../images/radio-selected.svg' : '../images/radio-unselected-2.svg';
          if (dot) dot.style.display = active ? 'block' : 'none';
        });
      });
    });

    // Promo apply
    document.getElementById('co-promo-btn').addEventListener('click', function () {
      var code = promoInput.value.trim().toUpperCase();
      if (!code) {
        discountValSetting = 0;
        window.sessionStorage.removeItem('newsports_promo');
        renderSummary();
        return;
      }
      if (PROMO_CODES[code]) {
        discountValSetting = PROMO_CODES[code];
        window.sessionStorage.setItem('newsports_promo', code);
        renderSummary();
        window.NewSports.showToast('Áp dụng mã "' + code + '" thành công!');
      } else {
        window.NewSports.showToast('Mã ưu đãi không hợp lệ. Thử: PACE10 hoặc NEWSPORTS');
      }
    });

    // Submit order
    document.getElementById('co-submit-btn').addEventListener('click', function () {
      var fullName = document.getElementById('co-name').value.trim();
      var phone = document.getElementById('co-phone').value.trim();
      var city = citySelect.value;
      var district = distSelect.value;
      var ward = wardSelect.value;
      var address = document.getElementById('co-address').value.trim();

      if (!fullName || !phone || !city || !district || !ward || !address) {
        window.NewSports.showToast('Vui lòng điền đầy đủ các thông tin nhận hàng có dấu (*).');
        return;
      }

      var totals = computeTotals();
      var maskedPhone = phone.length >= 7
        ? (phone.slice(0, 3) + ' ••• ' + phone.slice(-4))
        : phone;

      window.NewSports.saveLastOrder({
        orderCode: '#NS261118001',
        date: '18/11/2026',
        recipientName: fullName,
        recipientPhone: maskedPhone,
        fullAddress: address + ', ' + ward + ', ' + district + ', ' + city,
        paymentMethod: selectedPayment,
        items: selectedItems,
        totals: totals
      });

      // Remove ordered items from cart
      var remainingCart = cart.filter(function (c) { return !c.selected; });
      window.NewSports.saveCart(remainingCart);
      window.sessionStorage.removeItem('newsports_promo');

      window.location.href = 'order-complete.html';
    });

    renderSummary();
  });
})(window);
