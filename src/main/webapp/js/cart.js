/* NEWSPORTS — Shopping Cart Interactions */
(function (window) {
  'use strict';

  var FREE_SHIP_THRESHOLD = 699000;
  var SHIPPING_FEE = 30000;
  var PROMO_CODES = {
    'PACE10': 0.10,
    'NEWSPORTS': 50000
  };

  function getThumbMarkup(thumbType) {
    if (thumbType === 'sneaker') {
      return '<div class="cart-row__sneaker">' + window.NewSports.renderSneakerMarkup('../images/') + '</div>';
    }
    if (thumbType === 'shirt-green') {
      return '<img src="../images/shirt-green-thumb.svg" alt="" class="cart-row__img-shirt" />';
    }
    if (thumbType === 'shirt-cream') {
      return '<img src="../images/shirt-cream-thumb.svg" alt="" class="cart-row__img-shirt" />';
    }
    if (thumbType === 'basketball') {
      return '<img src="../images/basketball-thumb.svg" alt="" class="cart-row__img-ball" />';
    }
    return '<img src="../images/duffel-bag.svg" alt="" class="cart-row__img-bag" />';
  }

  document.addEventListener('DOMContentLoaded', function () {
    var cart = window.NewSports.getCart();
    var discountRateOrFlat = 0;
    var appliedPromo = window.sessionStorage.getItem('newsports_promo') || '';

    var rowsEl = document.getElementById('cart-rows');
    var checkAllBtn = document.getElementById('cart-check-all');
    var subtitleEl = document.getElementById('cart-subtitle');
    var footLeftEl = document.getElementById('cart-foot-left');
    var freeShipTextEl = document.getElementById('cart-free-ship-text');
    var subtotalLabelEl = document.getElementById('cart-subtotal-label');
    var subtotalValEl = document.getElementById('cart-subtotal-val');
    var shippingValEl = document.getElementById('cart-shipping-val');
    var discountValEl = document.getElementById('cart-discount-val');
    var totalValEl = document.getElementById('cart-total-val');
    var promoInput = document.getElementById('cart-promo-input');
    var noteInput = document.getElementById('cart-note-input');
    var checkoutBtn = document.getElementById('cart-checkout-btn');

    var savedNote = window.sessionStorage.getItem('newsports_order_note');
    if (savedNote && noteInput) noteInput.value = savedNote;
    if (appliedPromo && promoInput) {
      promoInput.value = appliedPromo;
      discountRateOrFlat = PROMO_CODES[appliedPromo] || 0;
    }

    function computeDiscount(subtotal) {
      if (!discountRateOrFlat || subtotal <= 0) return 0;
      if (discountRateOrFlat < 1) return Math.round(subtotal * discountRateOrFlat);
      return Math.min(subtotal, discountRateOrFlat);
    }

    function render() {
      rowsEl.innerHTML = '';

      if (cart.length === 0) {
        rowsEl.innerHTML = '<div class="cart-empty">Giỏ hàng của bạn đang trống.<br /><a href="home.html">Khám phá sản phẩm ngay</a></div>';
      } else {
        cart.forEach(function (item, idx) {
          var row = document.createElement('div');
          row.className = 'cart-row' + (item.selected ? ' is-selected' : '');

          var lineTotal = item.price * item.qty;
          var thumbClass = 'cart-row__thumb' + (item.thumbType === 'basketball' ? ' cart-row__thumb--warm' : '');

          row.innerHTML =
            '<button type="button" class="cart-row__check' + (item.selected ? ' is-checked' : '') + '" aria-label="Chọn sản phẩm">' + (item.selected ? '✓' : '') + '</button>' +
            '<a href="product-detail.html?id=' + encodeURIComponent(item.productId) + '" class="' + thumbClass + '">' + getThumbMarkup(item.thumbType) + '</a>' +
            '<a href="product-detail.html?id=' + encodeURIComponent(item.productId) + '" class="cart-row__title">' + item.name + '</a>' +
            '<p class="cart-row__variant">' + item.variant + '</p>' +
            '<p class="cart-row__unit-price">' + window.NewSports.formatVND(item.price) + ' / ' + item.unitLabel + '</p>' +
            '<div class="cart-row__stepper">' +
              '<button type="button" class="cart-row__step-btn" data-op="minus" aria-label="Giảm">−</button>' +
              '<span class="cart-row__step-val">' + item.qty + '</span>' +
              '<button type="button" class="cart-row__step-btn" data-op="plus" aria-label="Tăng">+</button>' +
            '</div>' +
            '<p class="cart-row__line-total">' + window.NewSports.formatVND(lineTotal) + '</p>' +
            '<button type="button" class="cart-row__remove">Xóa</button>';

          row.querySelector('.cart-row__check').addEventListener('click', function () {
            cart[idx].selected = !cart[idx].selected;
            window.NewSports.saveCart(cart);
            render();
          });

          row.querySelector('[data-op="minus"]').addEventListener('click', function () {
            if (cart[idx].qty > 1) {
              cart[idx].qty--;
              window.NewSports.saveCart(cart);
              render();
            }
          });

          row.querySelector('[data-op="plus"]').addEventListener('click', function () {
            if (cart[idx].qty < 99) {
              cart[idx].qty++;
              window.NewSports.saveCart(cart);
              render();
            }
          });

          row.querySelector('.cart-row__remove').addEventListener('click', function () {
            cart.splice(idx, 1);
            window.NewSports.saveCart(cart);
            render();
            window.NewSports.showToast('Đã xóa sản phẩm khỏi giỏ hàng');
          });

          rowsEl.appendChild(row);
        });
      }

      var selectedRows = cart.filter(function (c) { return c.selected; });
      var selectedUnits = selectedRows.reduce(function (s, c) { return s + c.qty; }, 0);
      var subtotal = selectedRows.reduce(function (s, c) { return s + c.price * c.qty; }, 0);
      var shipping = (subtotal > 0 && subtotal < FREE_SHIP_THRESHOLD) ? SHIPPING_FEE : 0;
      var discount = computeDiscount(subtotal);
      var total = Math.max(0, subtotal + shipping - discount);

      // Select all button state
      checkAllBtn.classList.remove('is-checked', 'is-partial');
      if (cart.length > 0 && selectedRows.length === cart.length) {
        checkAllBtn.classList.add('is-checked');
        checkAllBtn.textContent = '✓';
      } else if (selectedRows.length > 0) {
        checkAllBtn.classList.add('is-partial');
        checkAllBtn.textContent = '−';
      } else {
        checkAllBtn.textContent = '';
      }

      subtitleEl.textContent = cart.length + ' loại sản phẩm · ' + selectedUnits + ' sản phẩm đã chọn';
      footLeftEl.textContent = 'Đã chọn ' + selectedRows.length + '/' + cart.length + ' dòng · ' + selectedUnits + ' sản phẩm';

      if (subtotal === 0) {
        freeShipTextEl.textContent = 'Chọn sản phẩm để kiểm tra ưu đãi miễn phí vận chuyển (từ 699.000đ).';
      } else if (subtotal >= FREE_SHIP_THRESHOLD) {
        freeShipTextEl.textContent = 'Đơn hàng của bạn được miễn phí vận chuyển.';
      } else {
        freeShipTextEl.textContent = 'Mua thêm ' + window.NewSports.formatVND(FREE_SHIP_THRESHOLD - subtotal) + ' để được miễn phí vận chuyển.';
      }

      subtotalLabelEl.textContent = 'Tạm tính (' + selectedUnits + ' sản phẩm)';
      subtotalValEl.textContent = window.NewSports.formatVND(subtotal);
      shippingValEl.textContent = subtotal === 0 ? '0đ' : (shipping === 0 ? 'Miễn phí' : window.NewSports.formatVND(shipping));
      discountValEl.textContent = discount > 0 ? ('−' + window.NewSports.formatVND(discount)) : '0đ';
      totalValEl.textContent = window.NewSports.formatVND(total);

      checkoutBtn.disabled = selectedRows.length === 0;
    }

    function toggleAll() {
      if (cart.length === 0) return;
      var allSelected = cart.every(function (c) { return c.selected; });
      cart.forEach(function (c) { c.selected = !allSelected; });
      window.NewSports.saveCart(cart);
      render();
    }

    checkAllBtn.addEventListener('click', toggleAll);
    document.getElementById('cart-check-all-label').addEventListener('click', toggleAll);

    document.getElementById('cart-promo-btn').addEventListener('click', function () {
      var code = promoInput.value.trim().toUpperCase();
      if (!code) {
        discountRateOrFlat = 0;
        window.sessionStorage.removeItem('newsports_promo');
        render();
        window.NewSports.showToast('Đã bỏ mã ưu đãi.');
        return;
      }
      if (PROMO_CODES[code]) {
        discountRateOrFlat = PROMO_CODES[code];
        window.sessionStorage.setItem('newsports_promo', code);
        render();
        window.NewSports.showToast('Áp dụng mã "' + code + '" thành công!');
      } else {
        window.NewSports.showToast('Mã ưu đãi không hợp lệ. Thử: PACE10 hoặc NEWSPORTS');
      }
    });

    if (noteInput) {
      noteInput.addEventListener('input', function () {
        window.sessionStorage.setItem('newsports_order_note', noteInput.value);
      });
    }

    checkoutBtn.addEventListener('click', function () {
      var selectedRows = cart.filter(function (c) { return c.selected; });
      if (selectedRows.length === 0) {
        window.NewSports.showToast('Vui lòng chọn ít nhất 1 sản phẩm để thanh toán.');
        return;
      }
      if (noteInput) window.sessionStorage.setItem('newsports_order_note', noteInput.value);
      window.location.href = 'checkout.html';
    });

    render();
  });
})(window);
