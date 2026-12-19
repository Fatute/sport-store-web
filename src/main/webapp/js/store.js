// Các trang dùng chung thanh điều hướng và dữ liệu minh họa.
const shop = window.NewSports;
const query = new URLSearchParams(location.search);
const admin = location.pathname.includes('/pages/admin/');
const root = admin ? '../' : '';
const user = shop.getUser();
const find = selector => document.querySelector(selector);

// Chỉ sử dụng văn bản đã mã hóa khi ghép dữ liệu vào HTML.
function escapeText(value) {
  const el = document.createElement('span');
  el.textContent = value;
  return el.innerHTML.replaceAll('"', '&quot;').replaceAll("'", '&#39;');
}

find('#store-header').innerHTML = `
  <div class="promo-bar"><p class="promo-bar__text">MIỄN PHÍ VẬN CHUYỂN CHO ĐƠN TỪ 699.000Đ</p></div>
  <nav class="store-nav">
    <a href="${root}home.html"><strong>NEWSPORTS</strong></a>
    <a href="${root}home.html">Trang chủ</a>
    <a href="${root}products.html?cat=nam">Nam</a>
    <a href="${root}products.html?cat=nu">Nữ</a>
    <a href="${root}products.html?cat=phu-kien">Phụ kiện</a>
    <a href="${root}products.html?cat=uu-dai">Ưu đãi</a>
    <form action="${root}products.html"><input type="search" name="q" placeholder="Tìm sản phẩm..." aria-label="Tìm sản phẩm"></form>
    <a class="header-login" href="${root}login.html">Đăng nhập</a>
    <a href="${root}cart.html">Giỏ hàng (<span id="header-cart-badge">0</span>)</a>
  </nav>`;
find('.store-nav input').value = query.get('q') || '';

const menu = find('.menu');
if (menu) {
  menu.innerHTML = `<h2>${escapeText(user?.name || 'Nguyễn Minh Anh')}</h2>
    <a href="profile.html">Thông tin cá nhân</a>
    <a href="addresses.html">Địa chỉ giao hàng</a>
    <a href="orders.html">Đơn hàng của tôi</a>
    <a href="preferences.html">Sở thích</a>
    <button id="logout">Đăng xuất</button>`;
  for (const link of menu.querySelectorAll('a')) {
    if (link.pathname === location.pathname) link.classList.add('active');
  }
  find('#logout').onclick = () => {
    shop.saveUser(null);
    location.href = 'login.html';
  };
}
