/* NEWSPORTS — Shared State, Formatting & Navigation Helpers */
(function (window) {
  'use strict';

  var STORAGE_KEYS = {
    CART: 'newsports_cart_v1',
    PREFS: 'newsports_prefs_v1',
    USER: 'newsports_user_v1',
    ORDER: 'newsports_last_order_v1',
    INVENTORY: 'newsports_inventory_v1',
    TRANSACTIONS: 'newsports_transactions_v1'
  };

  var DEFAULT_CART = [
    {
      id: 'pace-runner-01-gr-41',
      productId: 'pace-runner-01',
      name: 'Giày chạy bộ PACE Runner 01',
      variant: 'Xanh rêu / Size 41',
      unitLabel: 'đôi',
      price: 1290000,
      qty: 2,
      selected: true,
      thumbType: 'sneaker'
    },
    {
      id: 'pace-dryfit-gr-m',
      productId: 'pace-dryfit-gr',
      name: 'Áo thể thao PACE Dry-fit',
      variant: 'Xanh rêu / Size M',
      unitLabel: 'áo',
      price: 349000,
      qty: 1,
      selected: false,
      thumbType: 'shirt-green'
    },
    {
      id: 'pace-court-7',
      productId: 'pace-court-7',
      name: 'Bóng rổ PACE Court 7',
      variant: 'Size 7',
      unitLabel: 'quả',
      price: 459000,
      qty: 1,
      selected: false,
      thumbType: 'basketball'
    },
    {
      id: 'pace-dryfit-cr-m',
      productId: 'pace-dryfit-cr',
      name: 'Áo thể thao PACE Dry-fit',
      variant: 'Kem / Size M',
      unitLabel: 'áo',
      price: 349000,
      qty: 1,
      selected: false,
      thumbType: 'shirt-cream'
    }
  ];

  var DEFAULT_PREFS = {
    sports: ['running', 'training'],
    categories: ['shoes', 'apparel']
  };

  function formatVND(amount) {
    var num = Math.round(Number(amount) || 0);
    return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, '.') + 'đ';
  }

  function loadJSON(key, fallback) {
    try {
      var raw = window.localStorage.getItem(key);
      if (!raw) return JSON.parse(JSON.stringify(fallback));
      return JSON.parse(raw);
    } catch (e) {
      return JSON.parse(JSON.stringify(fallback));
    }
  }

  function saveJSON(key, value) {
    try {
      window.localStorage.setItem(key, JSON.stringify(value));
    } catch (e) {
      // Ignore storage quota errors in static preview
    }
  }

  function getCart() {
    return loadJSON(STORAGE_KEYS.CART, DEFAULT_CART);
  }

  function saveCart(cart) {
    saveJSON(STORAGE_KEYS.CART, cart);
    updateHeaderCartBadge();
  }

  function addToCart(item) {
    var cart = getCart();
    var existing = cart.find(function (c) { return c.id === item.id; });
    if (existing) {
      existing.qty += item.qty || 1;
      existing.selected = true;
    } else {
      cart.unshift({
        id: item.id,
        productId: item.productId || item.id,
        name: item.name,
        variant: item.variant,
        unitLabel: item.unitLabel || 'sản phẩm',
        price: item.price,
        qty: item.qty || 1,
        selected: true,
        thumbType: item.thumbType || 'sneaker'
      });
    }
    saveCart(cart);
    showToast('Đã thêm "' + item.name + '" vào giỏ hàng');
  }

  function getPrefs() {
    return loadJSON(STORAGE_KEYS.PREFS, DEFAULT_PREFS);
  }

  function savePrefs(prefs) {
    saveJSON(STORAGE_KEYS.PREFS, prefs);
  }

  function getUser() {
    return loadJSON(STORAGE_KEYS.USER, null);
  }

  function saveUser(user) {
    saveJSON(STORAGE_KEYS.USER, user);
  }

  function getLastOrder() {
    return loadJSON(STORAGE_KEYS.ORDER, null);
  }

  function saveLastOrder(order) {
    saveJSON(STORAGE_KEYS.ORDER, order);
  }

  function getAssetPrefix() {
    var path = window.location.pathname.replace(/\\/g, '/');
    if (path.indexOf('/pages/admin/') !== -1) return '../../';
    if (path.indexOf('/pages/') !== -1) return '../';
    return '';
  }

  function renderSneakerMarkup(imgBasePath) {
    var base = imgBasePath || (getAssetPrefix() + 'images/');
    return (
      '<div class="sneaker-art">' +
        '<div class="sneaker-art__layer sneaker-art__heel-tab"><img src="' + base + 'sneaker-heel-tab.svg" alt="" /></div>' +
        '<div class="sneaker-art__layer sneaker-art__upper"><img src="' + base + 'sneaker-upper.svg" alt="" /></div>' +
        '<div class="sneaker-art__layer sneaker-art__heel-panel"><img src="' + base + 'sneaker-heel-panel.svg" alt="" /></div>' +
        '<div class="sneaker-art__layer sneaker-art__tongue"><img src="' + base + 'sneaker-tongue.svg" alt="" /></div>' +
        '<div class="sneaker-art__layer sneaker-art__midfoot-panel"><img src="' + base + 'sneaker-midfoot-panel.svg" alt="" /></div>' +
        '<div class="sneaker-art__layer sneaker-art__laces"><div class="sneaker-art__laces-inner"><img src="' + base + 'sneaker-laces.svg" alt="" /></div></div>' +
        '<div class="sneaker-art__layer sneaker-art__toe-panel"><img src="' + base + 'sneaker-toe-panel.svg" alt="" /></div>' +
        '<div class="sneaker-art__layer sneaker-art__outsole"><img src="' + base + 'sneaker-outsole.svg" alt="" /></div>' +
        '<div class="sneaker-art__layer sneaker-art__midsole"><div class="sneaker-art__midsole-inner"><img src="' + base + 'sneaker-midsole.svg" alt="" /></div></div>' +
      '</div>'
    );
  }

  function showToast(message) {
    var toast = document.getElementById('ns-toast');
    if (!toast) {
      toast = document.createElement('div');
      toast.id = 'ns-toast';
      toast.className = 'ns-toast';
      toast.setAttribute('role', 'status');
      document.body.appendChild(toast);
    }
    toast.textContent = message;
    toast.classList.add('is-visible');
    clearTimeout(toast._timer);
    toast._timer = setTimeout(function () {
      toast.classList.remove('is-visible');
    }, 2400);
  }

  function updateHeaderCartBadge() {
    var badge = document.getElementById('header-cart-badge');
    if (!badge) return;
    var cart = getCart();
    var totalQty = cart.reduce(function (sum, item) { return sum + (item.qty || 0); }, 0);
    badge.textContent = totalQty;
    if (totalQty > 0) {
      badge.classList.add('is-visible');
    } else {
      badge.classList.remove('is-visible');
    }
  }

  function initHeader() {
    updateHeaderCartBadge();

    var user = getUser();
    var loginEl = document.querySelector('.header-login');
    if (loginEl && user && user.name) {
      loginEl.textContent = user.name;
      loginEl.href = getAssetPrefix() + 'pages/profile.html';
      if (user.isAdmin) {
        var prefix = getAssetPrefix();
        loginEl.setAttribute('href', prefix + 'pages/admin/inventory.html');
      }
    }

    var searchForm = document.getElementById('header-search-form');
    var searchInput = document.getElementById('header-search-input');
    if (searchForm && searchInput) {
      searchForm.addEventListener('submit', function (e) {
        e.preventDefault();
        var q = searchInput.value.trim();
        var prefix = getAssetPrefix();
        if (window.location.pathname.indexOf('home.html') !== -1 && typeof window.filterHomeProducts === 'function') {
          window.filterHomeProducts(q);
        } else {
          window.location.href = prefix + 'pages/products.html' + (q ? ('?q=' + encodeURIComponent(q)) : '');
        }
      });
    }
  }

  document.addEventListener('DOMContentLoaded', initHeader);

  window.NewSports = {
    STORAGE_KEYS: STORAGE_KEYS,
    DEFAULT_CART: DEFAULT_CART,
    DEFAULT_PREFS: DEFAULT_PREFS,
    formatVND: formatVND,
    loadJSON: loadJSON,
    saveJSON: saveJSON,
    getCart: getCart,
    saveCart: saveCart,
    addToCart: addToCart,
    getPrefs: getPrefs,
    savePrefs: savePrefs,
    getUser: getUser,
    saveUser: saveUser,
    getLastOrder: getLastOrder,
    saveLastOrder: saveLastOrder,
    getAssetPrefix: getAssetPrefix,
    renderSneakerMarkup: renderSneakerMarkup,
    showToast: showToast,
    updateHeaderCartBadge: updateHeaderCartBadge
  };
})(window);
