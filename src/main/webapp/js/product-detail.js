/* NEWSPORTS — Product Detail Interactions */
(function (window) {
  'use strict';

  var PRODUCTS = {
    'pace-runner-01': {
      id: 'pace-runner-01',
      sku: 'PACE-R01-GR',
      breadcrumbCategory: 'Chạy bộ',
      shortName: 'PACE Runner 01',
      eyebrow: 'CHẠY BỘ / NAM & NỮ',
      galleryEyebrow: 'RUNNING ESSENTIALS',
      badge: 'MỚI',
      caption: 'PACE RUNNER 01 / XANH RÊU',
      name: 'Giày chạy bộ PACE Runner 01',
      price: 1290000,
      unitLabel: 'đôi',
      shortDesc: 'Nhẹ nhàng trên từng bước chạy. Thiết kế thoáng khí,\nđệm êm và đế bám tốt cho những buổi tập hằng ngày.',
      color: 'Xanh rêu',
      inStock: true,
      sizes: ['39', '40', '41', '42', '43'],
      defaultSize: '41',
      thumbType: 'sneaker',
      warmBg: false,
      longDesc: 'PACE Runner 01 đồng hành cùng bạn từ đường chạy đến hoạt động thường ngày.\nPhom giày ôm vừa vặn, phối xanh rêu và vàng chanh mang tinh thần thể thao năng động.',
      bullets: '• Thân giày thoáng khí    • Đệm êm, linh hoạt    • Đế cao su bám tốt',
      specs: [
        ['Chất liệu', 'Vải lưới thoáng khí'],
        ['Đế giày', 'Đệm EVA, đế ngoài cao su'],
        ['Phù hợp', 'Chạy bộ, đi bộ, tập luyện nhẹ']
      ]
    },
    'pace-dryfit-gr': {
      id: 'pace-dryfit-gr',
      sku: 'DRY-GR-M',
      breadcrumbCategory: 'Tập luyện',
      shortName: 'PACE Dry-fit',
      eyebrow: 'TẬP LUYỆN / NAM & NỮ',
      galleryEyebrow: 'TRAINING ESSENTIALS',
      badge: 'BÁN CHẠY',
      caption: 'PACE DRY-FIT / XANH RÊU',
      name: 'Áo thể thao PACE Dry-fit',
      price: 349000,
      unitLabel: 'áo',
      shortDesc: 'Chất liệu Dry-fit thấm hút mồ hôi nhanh và co giãn 4 chiều,\ngiúp bạn thoải mái suốt buổi tập cường độ cao.',
      color: 'Xanh rêu',
      inStock: true,
      sizes: ['S', 'M', 'L', 'XL'],
      defaultSize: 'M',
      thumbType: 'shirt-green',
      imgSrc: '../images/shirt-green.svg',
      warmBg: false,
      longDesc: 'Áo thể thao PACE Dry-fit tối ưu độ thoáng khí với cấu trúc dệt siêu nhẹ.\nĐường may phẳng hạn chế ma sát khi vận động liên tục.',
      bullets: '• Thoát ẩm nhanh    • Co giãn 4 chiều    • Đường may phẳng êm ái',
      specs: [
        ['Chất liệu', 'Polyester Dry-fit 145gsm'],
        ['Phom dáng', 'Athletic Fit'],
        ['Phù hợp', 'Chạy bộ, gym, tập luyện hằng ngày']
      ]
    },
    'pace-dryfit-cr': {
      id: 'pace-dryfit-cr',
      sku: 'DRY-CR-M',
      breadcrumbCategory: 'Tập luyện',
      shortName: 'PACE Dry-fit Kem',
      eyebrow: 'TẬP LUYỆN / NAM & NỮ',
      galleryEyebrow: 'TRAINING ESSENTIALS',
      badge: '',
      caption: 'PACE DRY-FIT / KEM',
      name: 'Áo thể thao PACE Dry-fit',
      price: 349000,
      unitLabel: 'áo',
      shortDesc: 'Phiên bản màu kem trung tính dễ phối đồ tập lẫn mặc hằng ngày,\ncùng công nghệ vải Dry-fit nhẹ mát.',
      color: 'Kem',
      inStock: true,
      sizes: ['S', 'M', 'L', 'XL'],
      defaultSize: 'M',
      thumbType: 'shirt-cream',
      imgSrc: '../images/shirt-cream.svg',
      warmBg: false,
      longDesc: 'Áo thể thao PACE Dry-fit màu kem kết hợp chi tiết viền xanh rêu đặc trưng.\nThoáng khí, nhanh khô và bền màu sau nhiều lần giặt.',
      bullets: '• Thoát ẩm nhanh    • Màu kem tối giản    • Dễ phối đồ thể thao',
      specs: [
        ['Chất liệu', 'Polyester Dry-fit 145gsm'],
        ['Phom dáng', 'Athletic Fit'],
        ['Phù hợp', 'Chạy bộ, gym, dạo phố']
      ]
    },
    'pace-court-7': {
      id: 'pace-court-7',
      sku: 'COURT-7',
      breadcrumbCategory: 'Bóng rổ',
      shortName: 'PACE Court 7',
      eyebrow: 'BÓNG RỔ / TIÊU CHUẨN THI ĐẤU',
      galleryEyebrow: 'COURT SERIES',
      badge: '',
      caption: 'PACE COURT 7 / SIZE 7',
      name: 'Bóng rổ PACE Court 7',
      price: 459000,
      unitLabel: 'quả',
      shortDesc: 'Độ nảy ổn định và bề mặt da PU tổng hợp tăng độ bám tay,\nphù hợp cho cả sân trong nhà lẫn ngoài trời.',
      color: 'Cam đất',
      inStock: true,
      sizes: ['Size 6', 'Size 7'],
      defaultSize: 'Size 7',
      thumbType: 'basketball',
      imgSrc: '../images/basketball.svg',
      warmBg: true,
      longDesc: 'Bóng rổ PACE Court 7 đạt chuẩn kích thước thi đấu với rãnh sâu dễ kiểm soát bóng.\nLớp phủ chống mài mòn giúp giữ độ bám bền bỉ trên mặt sân xi măng.',
      bullets: '• Da PU bám tay    • Giữ hơi ổn định    • Chơi sân indoor & outdoor',
      specs: [
        ['Chất liệu', 'Da PU tổng hợp cao cấp'],
        ['Kích thước', 'Size 7 tiêu chuẩn'],
        ['Phù hợp', 'Tập luyện và thi đấu bóng rổ']
      ]
    },
    'pace-daily-bag': {
      id: 'pace-daily-bag',
      sku: 'BAG-BK',
      breadcrumbCategory: 'Phụ kiện',
      shortName: 'Túi thể thao PACE Daily',
      eyebrow: 'PHỤ KIỆN / TẬP LUYỆN',
      galleryEyebrow: 'DAILY CARRY',
      badge: '',
      caption: 'PACE DAILY / ĐEN',
      name: 'Túi thể thao PACE Daily',
      price: 499000,
      unitLabel: 'túi',
      shortDesc: 'Ngăn chứa rộng rãi kèm ngăn riêng đựng giày và đồ ướt,\ntiện lợi từ phòng tập đến những chuyến đi ngắn ngày.',
      color: 'Đen',
      inStock: false,
      sizes: ['28L'],
      defaultSize: '28L',
      thumbType: 'bag',
      imgSrc: '../images/duffel-bag.svg',
      warmBg: false,
      longDesc: 'Túi thể thao PACE Daily sử dụng vải trượt nước bền chắc với dây đeo vai êm.\nThiết kế tối giản phù hợp mang theo mỗi ngày.',
      bullets: '• Vải trượt nước    • Ngăn giày tách biệt    • Quai đeo êm ái',
      specs: [
        ['Chất liệu', 'Polyester 600D trượt nước'],
        ['Dung tích', '28 lít'],
        ['Phù hợp', 'Gym, du lịch cuối tuần']
      ]
    }
  };

  var DEFAULT_REVIEWS = [
    {
      author: 'Minh Anh',
      date: '12/11/2026',
      stars: 5,
      heading: 'Êm chân, nhẹ và dễ phối đồ',
      body: 'Mình dùng đi bộ và chạy nhẹ mỗi sáng. Giày ôm chân,\nđế êm và màu xanh ngoài đời rất đẹp.',
      meta: 'Size 41 · Xanh rêu'
    },
    {
      author: 'Hoàng Nam',
      date: '10/11/2026',
      stars: 4,
      heading: 'Đế bám tốt, form vừa chân',
      body: 'Size đúng như hướng dẫn, đi tập khá thoải mái.\nGiày hơi ôm lúc mới mang, sau vài buổi thì vừa hơn.',
      meta: 'Size 42 · Xanh rêu'
    }
  ];

  function renderStars(count) {
    var out = '';
    for (var i = 1; i <= 5; i++) {
      out += i <= count ? '★' : '☆';
    }
    return out;
  }

  document.addEventListener('DOMContentLoaded', function () {
    var params = new URLSearchParams(window.location.search);
    var productId = params.get('id') || 'pace-runner-01';
    var product = PRODUCTS[productId] || PRODUCTS['pace-runner-01'];

    var selectedSize = product.defaultSize;
    var qty = 1;

    // Populate text & visual
    document.title = product.name + ' — NEWSPORTS';
    document.getElementById('pd-bc-cat').textContent = product.breadcrumbCategory;
    document.getElementById('pd-bc-name').textContent = product.shortName;
    document.getElementById('pd-sku').textContent = 'Mã sản phẩm: ' + product.sku;

    var galleryCard = document.getElementById('pd-gallery-card');
    if (product.warmBg) galleryCard.classList.add('pd-gallery-card--warm');
    document.getElementById('pd-gallery-eyebrow').textContent = product.galleryEyebrow;
    var badgeEl = document.getElementById('pd-gallery-badge');
    if (product.badge) {
      badgeEl.textContent = product.badge;
      badgeEl.style.display = 'inline-flex';
    } else {
      badgeEl.style.display = 'none';
    }
    document.getElementById('pd-gallery-caption').textContent = product.caption;

    var visualSlot = document.getElementById('pd-visual-slot');
    if (product.thumbType === 'sneaker') {
      visualSlot.innerHTML = window.NewSports.renderSneakerMarkup('../images/');
    } else {
      visualSlot.innerHTML = '<img src="' + product.imgSrc + '" alt="' + product.name + '" class="pd-gallery__single-img" />';
    }

    document.getElementById('pd-eyebrow').textContent = product.eyebrow;
    document.getElementById('pd-title').textContent = product.name;
    document.getElementById('pd-price').textContent = window.NewSports.formatVND(product.price);
    document.getElementById('pd-short-desc').innerHTML = product.shortDesc.replace(/\n/g, '<br />');
    document.getElementById('pd-color').textContent = 'Màu sắc: ' + product.color;

    var stockEl = document.getElementById('pd-stock');
    var addBtn = document.getElementById('pd-add-btn');
    if (product.inStock) {
      stockEl.textContent = '✓ Còn hàng';
      stockEl.classList.remove('is-out');
      addBtn.disabled = false;
      addBtn.textContent = 'Thêm vào giỏ hàng  →';
    } else {
      stockEl.textContent = 'Tạm hết hàng';
      stockEl.classList.add('is-out');
      addBtn.disabled = true;
      addBtn.textContent = 'Tạm hết hàng';
    }

    // Sizes
    var sizeListEl = document.getElementById('pd-size-list');
    function renderSizes() {
      sizeListEl.innerHTML = '';
      product.sizes.forEach(function (size) {
        var btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'pd-size-btn' + (size === selectedSize ? ' is-selected' : '');
        btn.textContent = size;
        btn.addEventListener('click', function () {
          selectedSize = size;
          renderSizes();
        });
        sizeListEl.appendChild(btn);
      });
    }
    renderSizes();

    // Quantity
    var qtyValEl = document.getElementById('pd-qty-val');
    document.getElementById('pd-qty-minus').addEventListener('click', function () {
      if (qty > 1) {
        qty--;
        qtyValEl.textContent = qty;
      }
    });
    document.getElementById('pd-qty-plus').addEventListener('click', function () {
      if (qty < 99) {
        qty++;
        qtyValEl.textContent = qty;
      }
    });

    // Add to cart
    addBtn.addEventListener('click', function () {
      if (!product.inStock) return;
      var variantLabel = product.color ? (product.color + ' / ' + (selectedSize.indexOf('Size') === 0 ? selectedSize : ('Size ' + selectedSize))) : selectedSize;
      if (product.id === 'pace-court-7') variantLabel = selectedSize;
      window.NewSports.addToCart({
        id: product.id + '-' + selectedSize.toLowerCase().replace(/\s+/g, '-'),
        productId: product.id,
        name: product.name,
        variant: variantLabel,
        unitLabel: product.unitLabel,
        price: product.price,
        qty: qty,
        thumbType: product.thumbType
      });
    });

    // Description & Specs
    document.getElementById('pd-long-desc').innerHTML = product.longDesc.replace(/\n/g, '<br />');
    document.getElementById('pd-bullets').textContent = product.bullets;
    document.getElementById('pd-spec-label-1').textContent = product.specs[0][0];
    document.getElementById('pd-spec-val-1').textContent = product.specs[0][1];
    document.getElementById('pd-spec-label-2').textContent = product.specs[1][0];
    document.getElementById('pd-spec-val-2').textContent = product.specs[1][1];
    document.getElementById('pd-spec-label-3').textContent = product.specs[2][0];
    document.getElementById('pd-spec-val-3').textContent = product.specs[2][1];

    // Reviews
    var reviews = DEFAULT_REVIEWS.slice();
    function renderReviews() {
      var total = reviews.length;
      var sum = reviews.reduce(function (s, r) { return s + r.stars; }, 0);
      var avg = (sum / total).toFixed(1);

      document.getElementById('pd-reviews-count-head').textContent = total + ' đánh giá';
      document.getElementById('pd-top-rating-text').textContent = avg + '  /  ' + total + ' đánh giá';
      document.getElementById('pd-top-stars').textContent = renderStars(Math.round(sum / total));
      document.getElementById('pd-summary-score').textContent = avg;
      document.getElementById('pd-summary-stars').textContent = renderStars(Math.round(sum / total));
      document.getElementById('pd-summary-count').textContent = total + ' đánh giá';

      [5, 4, 3, 2, 1].forEach(function (star) {
        var count = reviews.filter(function (r) { return r.stars === star; }).length;
        var pct = total > 0 ? Math.round((count / total) * 100) : 0;
        document.getElementById('pd-bar-fill-' + star).style.width = pct + '%';
        document.getElementById('pd-bar-num-' + star).textContent = count;
      });

      var listEl = document.getElementById('pd-review-cards');
      listEl.innerHTML = '';
      reviews.forEach(function (r) {
        var card = document.createElement('article');
        card.className = 'pd-review-card';
        card.innerHTML =
          '<p class="pd-review-card__author"></p>' +
          '<p class="pd-review-card__date"></p>' +
          '<p class="pd-review-card__stars"></p>' +
          '<p class="pd-review-card__verified">✓ Đã mua hàng</p>' +
          '<h3 class="pd-review-card__heading"></h3>' +
          '<p class="pd-review-card__body"></p>' +
          '<p class="pd-review-card__meta"></p>';
        card.querySelector('.pd-review-card__author').textContent = r.author;
        card.querySelector('.pd-review-card__date').textContent = r.date;
        card.querySelector('.pd-review-card__stars').textContent = renderStars(r.stars);
        card.querySelector('.pd-review-card__heading').textContent = r.heading;
        card.querySelector('.pd-review-card__body').innerHTML = r.body.replace(/\n/g, '<br />');
        card.querySelector('.pd-review-card__meta').textContent = r.meta;
        listEl.appendChild(card);
      });
    }
    renderReviews();

    // Size guide modal
    var sizeModal = document.getElementById('pd-size-modal');
    document.getElementById('pd-size-guide-btn').addEventListener('click', function () {
      sizeModal.classList.add('is-open');
    });
    document.getElementById('pd-size-modal-close').addEventListener('click', function () {
      sizeModal.classList.remove('is-open');
    });

    // Write review modal
    var reviewModal = document.getElementById('pd-review-modal');
    document.getElementById('pd-write-review-btn').addEventListener('click', function () {
      reviewModal.classList.add('is-open');
    });
    document.getElementById('pd-review-modal-close').addEventListener('click', function () {
      reviewModal.classList.remove('is-open');
    });

    document.getElementById('pd-review-form').addEventListener('submit', function (e) {
      e.preventDefault();
      var author = document.getElementById('rv-author').value.trim() || 'Khách hàng';
      var stars = Number(document.getElementById('rv-stars').value) || 5;
      var heading = document.getElementById('rv-heading').value.trim();
      var body = document.getElementById('rv-body').value.trim();
      if (!heading || !body) {
        window.NewSports.showToast('Vui lòng nhập tiêu đề và nội dung đánh giá.');
        return;
      }
      reviews.unshift({
        author: author,
        date: '18/11/2026',
        stars: stars,
        heading: heading,
        body: body,
        meta: 'Size ' + selectedSize + ' · ' + product.color
      });
      renderReviews();
      reviewModal.classList.remove('is-open');
      e.target.reset();
      window.NewSports.showToast('Cảm ơn bạn đã gửi đánh giá!');
    });

    [sizeModal, reviewModal].forEach(function (backdrop) {
      backdrop.addEventListener('click', function (e) {
        if (e.target === backdrop) backdrop.classList.remove('is-open');
      });
    });
  });
})(window);
