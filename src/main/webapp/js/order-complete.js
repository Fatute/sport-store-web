/* NEWSPORTS — Order Complete Page Rendering */
(function (window) {
  'use strict';

  var PAYMENT_LABELS = {
    COD: 'Thanh toán khi nhận hàng (COD)',
    VietQR: 'Chuyển khoản ngân hàng / VietQR',
    Card: 'Thẻ ATM nội địa / Thẻ tín dụng'
  };

  function getThumbMarkup(thumbType) {
    if (thumbType === 'sneaker') {
      return '<div class="oc-item__sneaker">' + window.NewSports.renderSneakerMarkup('../images/') + '</div>';
    }
    if (thumbType === 'shirt-green') {
      return '<img src="../images/shirt-green-thumb.svg" alt="" class="oc-item__img" />';
    }
    if (thumbType === 'shirt-cream') {
      return '<img src="../images/shirt-cream-thumb.svg" alt="" class="oc-item__img" />';
    }
    if (thumbType === 'basketball') {
      return '<img src="../images/basketball-thumb.svg" alt="" class="oc-item__img" />';
    }
    return '<img src="../images/duffel-bag.svg" alt="" class="oc-item__img" />';
  }

  document.addEventListener('DOMContentLoaded', function () {
    var defaultItem = window.NewSports.DEFAULT_CART[0];
    var fallbackOrder = {
      orderCode: '#NS261118001',
      date: '18/11/2026',
      recipientName: 'Nguyễn Minh Anh',
      recipientPhone: '090 ••• 3456',
      fullAddress: '28 Nguyễn Hữu Thọ, phường Tân Hưng,\nTP. Hồ Chí Minh',
      paymentMethod: 'COD',
      items: [defaultItem],
      totals: {
        totalUnits: defaultItem.qty,
        subtotal: defaultItem.price * defaultItem.qty,
        shipping: 0,
        discount: 0,
        total: defaultItem.price * defaultItem.qty
      }
    };

    var order = window.NewSports.getLastOrder() || fallbackOrder;

    document.getElementById('oc-order-code').textContent = 'Đơn hàng ' + order.orderCode;
    document.getElementById('oc-order-date').textContent = order.date;
    document.getElementById('oc-recipient').textContent = order.recipientName + '  ·  ' + order.recipientPhone;
    document.getElementById('oc-address').innerHTML = order.fullAddress.replace(/\n/g, '<br />');

    var listEl = document.getElementById('oc-items-list');
    listEl.innerHTML = '';
    order.items.forEach(function (item) {
      var row = document.createElement('div');
      row.className = 'oc-item-row';
      var thumbCls = 'oc-item__thumb' + (item.thumbType === 'basketball' ? ' oc-item__thumb--warm' : '');
      row.innerHTML =
        '<div class="oc-item-left">' +
          '<div class="' + thumbCls + '">' + getThumbMarkup(item.thumbType) + '</div>' +
          '<div>' +
            '<p class="oc-item__name">' + item.name + '</p>' +
            '<p class="oc-item__variant">' + item.variant + '</p>' +
            '<p class="oc-item__qty-price">Số lượng: ' + item.qty + '   ·   ' + window.NewSports.formatVND(item.price) + ' / ' + (item.unitLabel || 'sản phẩm') + '</p>' +
          '</div>' +
        '</div>' +
        '<p class="oc-item__total">' + window.NewSports.formatVND(item.price * item.qty) + '</p>';
      listEl.appendChild(row);
    });

    var totals = order.totals;
    var shipText = totals.shipping === 0 ? 'Miễn phí' : window.NewSports.formatVND(totals.shipping);
    document.getElementById('oc-ship-free').textContent = totals.shipping === 0 ? 'Miễn phí vận chuyển' : ('Phí vận chuyển: ' + shipText);

    document.getElementById('oc-subtotal-label').textContent = 'Tạm tính (' + totals.totalUnits + ' sản phẩm)';
    document.getElementById('oc-subtotal-val').textContent = window.NewSports.formatVND(totals.subtotal);
    document.getElementById('oc-shipping-val').textContent = shipText;
    document.getElementById('oc-discount-val').textContent = totals.discount > 0 ? ('−' + window.NewSports.formatVND(totals.discount)) : '0đ';
    document.getElementById('oc-total-val').textContent = window.NewSports.formatVND(totals.total);

    var payTitle = PAYMENT_LABELS[order.paymentMethod] || PAYMENT_LABELS.COD;
    document.getElementById('oc-pay-box-title').textContent = payTitle;
    if (order.paymentMethod === 'COD') {
      document.getElementById('oc-pay-box-desc').innerHTML =
        'Chưa thanh toán. Vui lòng chuẩn bị ' + window.NewSports.formatVND(totals.total) +
        '<br />để thanh toán cho nhân viên giao hàng.';
    } else {
      document.getElementById('oc-pay-box-desc').textContent =
        'Đơn hàng đang được xác nhận thanh toán trực tuyến với số tiền ' + window.NewSports.formatVND(totals.total) + '.';
    }

    document.getElementById('oc-track-btn').addEventListener('click', function () {
      window.NewSports.showToast('Đơn hàng ' + order.orderCode + ' đang ở trạng thái: Đã tiếp nhận.');
    });
  });
})(window);
