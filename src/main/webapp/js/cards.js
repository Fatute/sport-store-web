// Trang chủ và danh sách sử dụng chung thẻ sản phẩm mẫu.
function productCards(group) {
  const groups = {
    "bestseller": "pace-dryfit-gr pace-runner-01 pace-court-7 pace-dryfit-cr pace-daily-bag",
    "for-you": "pace-runner-01 pace-dryfit-gr pace-dryfit-cr pace-court-7 pace-daily-bag",
    "other": "pace-court-7 pace-daily-bag pace-dryfit-cr pace-runner-01 pace-dryfit-gr"
  };
  const template = document.createElement('template');
  template.innerHTML = `
    <article class="product-card" data-product-id="pace-dryfit-gr" data-cart-id="pace-dryfit-gr-m" data-name="Áo thể thao PACE Dry-fit" data-meta="Tập luyện · Xanh rêu" data-variant="Xanh rêu / Size M" data-unit="áo" data-price="349000" data-thumb="shirt-green" data-tags="nam nu tap-luyen uu-dai">
      <a href="product-detail.html?id=pace-dryfit-gr" class="product-card__media">
        <img src="../images/shirt-green.svg" alt="Áo thể thao PACE Dry-fit Xanh rêu" class="product-card__img-shirt" />
        <span class="product-card__badge product-card__badge--best">BÁN CHẠY</span>
      </a>
      <a href="product-detail.html?id=pace-dryfit-gr"><h3 class="product-card__title">Áo thể thao PACE Dry-fit</h3></a>
      <p class="product-card__meta">Tập luyện · Xanh rêu</p>
      <p class="product-card__price">349.000đ</p>
      <button type="button" class="product-card__add" aria-label="Thêm Áo thể thao PACE Dry-fit vào giỏ">+</button>
    </article>
    <article class="product-card" data-product-id="pace-runner-01" data-cart-id="pace-runner-01-gr-41" data-name="Giày chạy bộ PACE Runner 01" data-meta="Chạy bộ · Xanh rêu" data-variant="Xanh rêu / Size 41" data-unit="đôi" data-price="1290000" data-thumb="sneaker" data-tags="nam nu chay-bo uu-dai">
      <a href="product-detail.html?id=pace-runner-01" class="product-card__media">
        <div class="product-card__img-sneaker" data-sneaker-slot></div>
      </a>
      <a href="product-detail.html?id=pace-runner-01"><h3 class="product-card__title">Giày chạy bộ PACE Runner 01</h3></a>
      <p class="product-card__meta">Chạy bộ · Xanh rêu</p>
      <p class="product-card__price">1.290.000đ</p>
      <button type="button" class="product-card__add" aria-label="Thêm Giày chạy bộ PACE Runner 01 vào giỏ">+</button>
    </article>
    <article class="product-card" data-product-id="pace-court-7" data-cart-id="pace-court-7" data-name="Bóng rổ PACE Court 7" data-meta="Bóng rổ · Size 7" data-variant="Size 7" data-unit="quả" data-price="459000" data-thumb="basketball" data-tags="nam nu phu-kien bong-ro">
      <a href="product-detail.html?id=pace-court-7" class="product-card__media product-card__media--warm">
        <img src="../images/basketball.svg" alt="Bóng rổ PACE Court 7" class="product-card__img-ball" />
      </a>
      <a href="product-detail.html?id=pace-court-7"><h3 class="product-card__title">Bóng rổ PACE Court 7</h3></a>
      <p class="product-card__meta">Bóng rổ · Size 7</p>
      <p class="product-card__price">459.000đ</p>
      <button type="button" class="product-card__add" aria-label="Thêm Bóng rổ PACE Court 7 vào giỏ">+</button>
    </article>
    <article class="product-card" data-product-id="pace-dryfit-cr" data-cart-id="pace-dryfit-cr-m" data-name="Áo thể thao PACE Dry-fit" data-meta="Tập luyện · Kem" data-variant="Kem / Size M" data-unit="áo" data-price="349000" data-thumb="shirt-cream" data-tags="nam nu tap-luyen">
      <a href="product-detail.html?id=pace-dryfit-cr" class="product-card__media">
        <img src="../images/shirt-cream.svg" alt="Áo thể thao PACE Dry-fit Kem" class="product-card__img-shirt" />
      </a>
      <a href="product-detail.html?id=pace-dryfit-cr"><h3 class="product-card__title">Áo thể thao PACE Dry-fit</h3></a>
      <p class="product-card__meta">Tập luyện · Kem</p>
      <p class="product-card__price">349.000đ</p>
      <button type="button" class="product-card__add" aria-label="Thêm Áo thể thao PACE Dry-fit Kem vào giỏ">+</button>
    </article>
    <article class="product-card" data-product-id="pace-daily-bag" data-cart-id="pace-daily-bag" data-name="Túi thể thao PACE Daily" data-meta="Phụ kiện · Đen" data-variant="Đen" data-unit="túi" data-price="499000" data-thumb="bag" data-tags="nam nu phu-kien">
      <a href="product-detail.html?id=pace-daily-bag" class="product-card__media">
        <img src="../images/duffel-bag.svg" alt="Túi thể thao PACE Daily" class="product-card__img-bag" />
      </a>
      <a href="product-detail.html?id=pace-daily-bag"><h3 class="product-card__title">Túi thể thao PACE Daily</h3></a>
      <p class="product-card__meta">Phụ kiện · Đen</p>
      <p class="product-card__price">499.000đ</p>
      <span class="product-card__out-of-stock">Tạm hết hàng</span>
    </article>
  `;
  const ids = (Object.hasOwn(groups, group) ? groups[group] : groups.bestseller).split(' ');
  return ids.map(id => {
    const card = template.content.querySelector('[data-product-id="' + id + '"]');
    const slot = card.querySelector('[data-sneaker-slot]');
    if (slot) slot.innerHTML = window.NewSports.renderSneakerMarkup('../images/');
    const badge = card.querySelector('.product-card__badge');
    if (badge && group !== 'bestseller') badge.remove();
    // Add to cart buttons on product cards
    card.querySelectorAll('.product-card__add').forEach(function (btn) {
      btn.addEventListener('click', function (e) {
        e.preventDefault();
        e.stopPropagation();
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
    return card;
  });
}
