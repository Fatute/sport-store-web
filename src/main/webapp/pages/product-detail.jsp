<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width, initial-scale=1.0" name="viewport"/>
    <title><c:out value="${empty product ? 'Chi tiết sản phẩm' : product.productName()}"/> — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/product-detail.css?v=2" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
  </head>
  <body>
    <div class="page-shell">
      <%@ include file="/pages/common/header.jspf" %>
      <c:if test="${empty product}">
        <main class="page-main pd-page">
          <p class="notice">Không tìm thấy sản phẩm.</p>
        </main>
      </c:if>
      <c:if test="${not empty product}">
        <main class="page-main pd-page">
          <!-- 1. Thanh điều hướng -->
          <div class="pd-breadcrumb-bar">
            <p class="pd-breadcrumb">
              <a href="${ctx}/home">Trang chủ</a>
              <span>/</span>
              <c:if test="${not empty product.category()}">
                <c:url var="categoryUrl" value="/products">
                  <c:param name="cat" value="${product.category().categoryId()}"/>
                </c:url>
                <a href="${categoryUrl}" id="pd-bc-cat"><c:out value="${product.category().categoryName()}"/></a>
                <span>/</span>
              </c:if>
              <span id="pd-bc-name"><c:out value="${product.productName()}"/></span>
            </p>
            <p class="pd-sku" id="pd-sku">Mã: <c:out value="${product.productId()}"/></p>
          </div>

          <!-- 2. Khối chính 2 cột: Ảnh sản phẩm & Chọn mua -->
          <section aria-label="Thông tin sản phẩm" class="pd-hero">
            <div class="pd-gallery" id="pd-gallery-card">
              <c:if test="${not empty product.brand()}">
                <span class="pd-gallery__badge" id="pd-gallery-eyebrow"><c:out value="${product.brand().brandName()}"/></span>
              </c:if>
              <div class="pd-gallery__frame" id="pd-visual-slot">
                <c:choose>
                  <c:when test="${not empty mainImageUrl}">
                    <img class="pd-gallery__img" alt="<c:out value='${product.productName()}'/>" src="<c:out value='${mainImageUrl}'/>">
                  </c:when>
                  <c:otherwise>
                    <p class="pd-gallery__empty">Chưa có ảnh sản phẩm</p>
                  </c:otherwise>
                </c:choose>
              </div>
            </div>

            <div class="pd-buy-box">
              <div class="pd-meta-row">
                <a class="pd-rating-link" href="#pd-reviews-heading" id="pd-top-rating-text">
                  ★ <fmt:formatNumber value="${empty reviews ? 0 : reviews.averageRating()}" maxFractionDigits="1"/>
                  (${empty reviews ? 0 : reviews.count()} đánh giá)
                </a>
                <c:if test="${not empty product.gender()}">
                  <span class="pd-pill" id="pd-eyebrow"><c:out value="${product.gender()}"/></span>
                </c:if>
              </div>

              <h1 class="pd-title" id="pd-title"><c:out value="${product.productName()}"/></h1>

              <div class="pd-price-row">
                <p class="pd-price" id="pd-price">
                  <c:choose>
                    <c:when test="${hasPriceRange}">
                      <fmt:formatNumber value="${minPrice}" maxFractionDigits="0"/> đ – <fmt:formatNumber value="${maxPrice}" maxFractionDigits="0"/> đ
                    </c:when>
                    <c:otherwise>
                      <fmt:formatNumber value="${empty minPrice ? product.basePrice() : minPrice}" maxFractionDigits="0"/> đ
                    </c:otherwise>
                  </c:choose>
                </p>
                <span class="pd-stock-badge ${hasAvailableVariant ? 'is-in' : 'is-out'}" id="pd-stock-status">
                  ${hasAvailableVariant ? 'Còn hàng' : 'Hết hàng'}
                </span>
              </div>

              <p class="pd-short-desc" id="pd-short-desc">
                ${hasAvailableVariant ? 'Chọn biến thể (kích cỡ, màu sắc) và số lượng trước khi thêm vào giỏ.' : 'Sản phẩm hiện đã hết hàng ở tất cả các phiên bản.'}
              </p>

              <form action="${ctx}/cart" class="pd-buy-form" method="post">
                <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>"/>
                <label class="pd-field">
                  <span class="pd-field__label">Biến thể (Size · Màu · Giá)</span>
                  <select class="pd-select" name="variantId" aria-label="Biến thể" required ${hasAvailableVariant ? '' : 'disabled'}>
                    <c:choose>
                      <c:when test="${hasAvailableVariant}">
                        <option value="">Chọn màu và kích cỡ</option>
                        <c:forEach var="v" items="${availableVariants}">
                          <option value="<c:out value='${v.variantId()}'/>">Size <c:out value="${v.size()}"/> · <c:out value="${v.color()}"/> · <fmt:formatNumber value="${v.price()}" maxFractionDigits="0"/> đ (Còn ${v.stock()})</option>
                        </c:forEach>
                      </c:when>
                      <c:otherwise>
                        <option value="">Hết hàng</option>
                      </c:otherwise>
                    </c:choose>
                  </select>
                </label>

                <div class="pd-buy-actions">
                  <label class="pd-qty-box" aria-label="Chọn số lượng">
                    <span class="pd-qty-box__label">SL</span>
                    <input type="number" name="quantity" value="1" min="1" aria-label="Số lượng" required ${hasAvailableVariant ? '' : 'disabled'}>
                  </label>
                  <button class="btn-primary pd-add-btn" id="pd-add-btn" name="action" type="submit" value="add" ${hasAvailableVariant ? '' : 'disabled'}>
                    ${hasAvailableVariant ? 'Thêm vào giỏ hàng  →' : 'Hết hàng'}
                  </button>
                </div>
              </form>

              <p class="pd-shipping-note">Miễn phí vận chuyển cho đơn từ 500.000đ · Hỗ trợ đổi trả trong 30 ngày</p>

              <!-- Các mục thông tin đóng/mở thuần HTML5 -->
              <div class="pd-accordions">
                <details class="pd-accordion" open>
                  <summary>Thông tin sản phẩm</summary>
                  <div class="pd-accordion__body">
                    <dl class="pd-specs">
                      <div>
                        <dt>Thương hiệu</dt>
                        <dd><c:out value="${empty product.brand() ? '—' : product.brand().brandName()}"/></dd>
                      </div>
                      <div>
                        <dt>Danh mục</dt>
                        <dd><c:out value="${empty product.category() ? '—' : product.category().categoryName()}"/></dd>
                      </div>
                      <div>
                        <dt>Giới tính</dt>
                        <dd><c:out value="${empty product.gender() ? '—' : product.gender()}"/></dd>
                      </div>
                      <div>
                        <dt>Phiên bản có sẵn</dt>
                        <dd>${availableVariants.size()} lựa chọn còn hàng</dd>
                      </div>
                    </dl>
                  </div>
                </details>

                <details class="pd-accordion">
                  <summary>Hướng dẫn chọn size</summary>
                  <div class="pd-accordion__body">
                    <table class="pd-size-table">
                      <thead>
                        <tr>
                          <th>Size VN / EU</th>
                          <th>Chiều dài bàn chân (cm)</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr><td>39</td><td>24.5 cm</td></tr>
                        <tr><td>40</td><td>25.0 cm</td></tr>
                        <tr><td>41</td><td>25.8 cm</td></tr>
                        <tr><td>42</td><td>26.5 cm</td></tr>
                        <tr><td>43</td><td>27.2 cm</td></tr>
                      </tbody>
                    </table>
                  </div>
                </details>

                <details class="pd-accordion">
                  <summary>Giao hàng &amp; đổi trả</summary>
                  <div class="pd-accordion__body">
                    <p>Miễn phí giao hàng toàn quốc với đơn từ 500.000đ. Hỗ trợ thanh toán COD khi nhận hàng hoặc chuyển khoản VietQR. Đổi size hoặc đổi sản phẩm trong vòng 30 ngày nếu còn nguyên tem mác.</p>
                  </div>
                </details>
              </div>
            </div>
          </section>

          <!-- 3. Khối đánh giá khách hàng -->
          <section aria-labelledby="pd-reviews-heading" class="pd-section pd-reviews-section">
            <div class="pd-section__head">
              <div>
                <h2 class="pd-section__title" id="pd-reviews-heading">Đánh giá khách hàng</h2>
                <p class="pd-section__sub" id="pd-reviews-count-head">${empty reviews ? 0 : reviews.count()} lượt đánh giá đã ghi nhận</p>
              </div>
              <c:choose>
                <c:when test="${not empty sessionScope.customerId}">
                  <a class="btn-secondary pd-write-btn" href="#pd-review-modal" id="pd-write-review-btn">Viết đánh giá</a>
                </c:when>
                <c:otherwise>
                  <a class="btn-secondary pd-write-btn" href="${ctx}/login">Đăng nhập để đánh giá</a>
                </c:otherwise>
              </c:choose>
            </div>
            <h2 class="pd-reviews__title" id="pd-reviews-heading">Phản hồi khách hàng</h2>
            <p class="pd-reviews__count" id="pd-reviews-count-head">${empty reviews ? 0 : reviews.count()} đánh giá</p>
            <div class="pd-reviews__write-btn" style="display: flex; gap: 12px; align-items: center; width: auto;">
              <a class="btn-secondary" href="#pd-review-modal" id="pd-write-review-btn">Viết đánh giá</a>
              <a href="${ctx}/reviews?productId=<c:out value='${product.productId()}'/>" class="btn-secondary">
                Xem trang đánh giá
              </a>
            </div>
            <div class="pd-reviews-layout">
              <div class="pd-rating-summary">
                <p class="pd-rating-summary__score" id="pd-summary-score"><fmt:formatNumber value="${reviews.averageRating()}" maxFractionDigits="1"/>
                </p>
                <p class="pd-score-box__stars">★★★★★</p>
                <p class="pd-score-box__count" id="pd-summary-count">${empty reviews ? 0 : reviews.count()} đánh giá</p>
              </div>
              <div class="pd-bars">
                <c:forEach var="star" items="${[5, 4, 3, 2, 1]}">
                  <div class="pd-bar-row">
                    <span class="pd-bar-row__label">${star} ★</span>
                    <div class="pd-bar-row__track">
                      <div class="pd-bar-row__fill" style="width: ${ratingPercents[star]}%;"></div>
                    </div>
                    <span class="pd-bar-row__count">${ratingCounts[star]}</span>
                  </div>
                </c:forEach>
                <c:if test="${empty reviews.items()}">
                  Chưa có đánh giá.
                </c:if>

              </div>
            </div>

            <div class="pd-review-list" id="pd-review-cards">
              <c:forEach var="r" items="${reviews.items()}">
                <article class="pd-review-card">
                  <div class="pd-review-card__top">
                    <strong class="pd-review-card__author"><c:out value="${r.authorName()}"/></strong>
                    <span class="pd-review-card__rating">★ ${r.rating()}/5</span>
                  </div>
                  <p class="pd-review-card__body"><c:out value="${r.comment()}"/></p>
                  <c:if test="${not empty ownedReviewIds and ownedReviewIds.contains(r.reviewId())}">
                    <div class="pd-review-actions">
                      <details>
                        <summary class="jsp-btn">Sửa</summary>
                        <form action="${ctx}/reviews" class="pd-review-form" method="post">
                          <input type="hidden" name="action" value="update">
                          <input type="hidden" name="reviewId" value="<c:out value='${r.reviewId()}'/>">
                          <input type="hidden" name="productId" value="<c:out value='${product.productId()}'/>">
                          <select name="rating" aria-label="Số sao">
                            <option value="5" ${r.rating() eq 5 ? 'selected' : ''}>5 sao</option>
                            <option value="4" ${r.rating() eq 4 ? 'selected' : ''}>4 sao</option>
                            <option value="3" ${r.rating() eq 3 ? 'selected' : ''}>3 sao</option>
                            <option value="2" ${r.rating() eq 2 ? 'selected' : ''}>2 sao</option>
                            <option value="1" ${r.rating() eq 1 ? 'selected' : ''}>1 sao</option>
                          </select>
                          <textarea name="comment" required rows="2"><c:out value="${r.comment()}"/></textarea>
                          <button class="btn-primary pd-review-save" type="submit">Lưu đánh giá</button>
                        </form>
                      </details>
                      <form action="${ctx}/reviews" method="post">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="reviewId" value="<c:out value='${r.reviewId()}'/>">
                        <input type="hidden" name="productId" value="<c:out value='${product.productId()}'/>">
                        <button class="jsp-btn" type="submit">Xóa</button>
                      </form>
                    </div>
                  </c:if>
                </article>
              </c:forEach>
              <c:if test="${empty reviews.items()}">
                <p class="pd-review-empty">Chưa có đánh giá nào cho sản phẩm này.</p>
              </c:if>
            </div>
          </section>

          <!-- 4. Sản phẩm cùng danh mục -->
          <c:if test="${not empty relatedProducts}">
            <section aria-labelledby="pd-related-heading" class="pd-section pd-related-section">
              <div class="pd-section__head">
                <div>
                  <h2 class="pd-section__title" id="pd-related-heading">Sản phẩm cùng danh mục</h2>
                  <p class="pd-section__sub">Khám phá thêm những lựa chọn tương tự tại NEWSPORTS.</p>
                </div>
                <c:if test="${not empty product.category()}">
                  <c:url var="relatedMoreUrl" value="/products">
                    <c:param name="cat" value="${product.category().categoryId()}"/>
                  </c:url>
                  <a class="pd-more-link" href="${relatedMoreUrl}">Xem tất cả ↗</a>
                </c:if>
              </div>
              <div class="pd-related-grid">
                <c:set var="cards" value="${relatedProducts}"/>
                <%@ include file="/pages/common/cards.jspf" %>
              </div>
            </section>
          </c:if>
        </main>
      </c:if>
      <%@ include file="/pages/common/footer.jspf" %>
    </div>

    <!-- Modal viết đánh giá (thuần CSS :target, không dùng JS) -->
    <c:if test="${not empty product and not empty sessionScope.customerId}">
      <div aria-labelledby="review-modal-title" aria-modal="true" class="pd-modal-backdrop" id="pd-review-modal" role="dialog">
        <div class="pd-modal">
          <div class="pd-modal__head">
            <h3 class="pd-modal__title" id="review-modal-title">Viết đánh giá sản phẩm</h3>
            <a aria-label="Đóng" class="pd-modal__close" href="#pd-reviews-heading" id="pd-review-modal-close">×</a>
          </div>
          <form action="${ctx}/reviews" class="pd-review-form" id="pd-review-form" method="post">
            <input type="hidden" name="action" value="add">
            <input type="hidden" name="productId" value="<c:out value='${product.productId()}'/>">
            <select id="rv-stars" name="rating">
              <option value="5">5 sao — Rất hài lòng</option>
              <option value="4">4 sao — Hài lòng</option>
              <option value="3">3 sao — Bình thường</option>
              <option value="2">2 sao — Chưa tốt</option>
              <option value="1">1 sao — Không hài lòng</option>
            </select>
            <textarea id="rv-body" name="comment" placeholder="Chia sẻ cảm nhận khi sử dụng..." required rows="3"></textarea>
            <button class="btn-primary pd-review-save" type="submit">Gửi đánh giá</button>
          </form>
        </div>
        <form action="${ctx}/reviews" class="pd-review-form" id="pd-review-form" method="post">
          <select id="rv-stars" name="rating">
            <option value="5">5 sao — Rất hài lòng</option>
            <option value="4">4 sao — Hài lòng</option>
            <option value="3">3 sao — Bình thường</option>
            <option value="2">2 sao — Chưa tốt</option>
            <option value="1">1 sao — Không hài lòng</option>
          </select>
          <textarea id="rv-body" name="comment" placeholder="Chia sẻ cảm nhận khi sử dụng..." required rows="3"></textarea>
          <button class="btn-primary" style="height: 44px;" type="submit">Gửi đánh giá</button>
          <input type="hidden" name="productId" value="<c:out value='${product.productId()}'/>">
          <input type="hidden" name="action" value="add" />
        </form>
      </div>
    </c:if>
  </body>
</html>
