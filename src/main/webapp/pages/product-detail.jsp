<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width, initial-scale=1.0" name="viewport"/>
    <title>Giày chạy bộ PACE Runner 01 — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/product-detail.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
  </head>
  <body>
    <div class="page-shell">
      <%@ include file="/pages/common/header.jspf" %>
      <c:if test="${empty product}">
        <main class="page-main">
          <c:choose>
            <c:when test="${previewPage}">
              <%@ include file="/pages/common/product-sample.jspf" %>
            </c:when>
            <c:otherwise>
              <p class="notice">Không tìm thấy sản phẩm.</p>
            </c:otherwise>
          </c:choose>
        </main>
      </c:if>
      <c:if test="${not empty product}">
        <main class="page-main">
          <div class="pd-breadcrumb-bar">
            <p class="pd-breadcrumb">
            <a href="${ctx}/home">Trang chủ</a>
            /   <span id="pd-bc-cat"><c:out value="${product.category().categoryName()}"/></span>   /   <span id="pd-bc-name"><c:out value="${product.productName()}"/></span>
            </p>
            <p class="pd-sku" id="pd-sku"><c:out value="${product.productId()}"/>
            </p>
          </div>
          <section aria-label="Thông tin sản phẩm" class="pd-main-section">
            <div class="pd-gallery-card" id="pd-gallery-card">
              <p class="pd-gallery__eyebrow" id="pd-gallery-eyebrow"><c:out value="${product.brand().brandName()}"/>
              </p>
              <div class="pd-gallery__visual" id="pd-visual-slot">
                <c:if test="${not empty product.images()}">
                  <img class="catalog-image" alt="" src="<c:out value='${product.images()[0].imageUrl()}'/>">
                </c:if>
              </div>
              <p class="pd-gallery__caption" id="pd-gallery-caption"><c:out value="${product.productName()}"/>
              </p>
            </div>
            <form action="${ctx}/cart" class="pd-options" method="post">
              <p class="pd-options__eyebrow" id="pd-eyebrow"><c:out value="${product.gender()}"/>
              </p>
              <h1 class="pd-options__title" id="pd-title"><c:out value="${product.productName()}"/>
              </h1>
              <p class="pd-options__rating-text" id="pd-top-rating-text">${empty reviews ? 0 : reviews.count()} đánh giá</p>
              <p class="pd-options__price" id="pd-price"><fmt:formatNumber value="${product.basePrice()}" maxFractionDigits="0"/> đ</p>
              <p class="pd-options__desc" id="pd-short-desc">Chọn màu và kích cỡ bên dưới.</p>
              <p class="pd-options__size-label">Kích cỡ</p>
              <a class="pd-options__size-guide" href="#pd-size-modal" id="pd-size-guide-btn">Hướng dẫn chọn size</a>
              <div class="pd-size-list" id="pd-size-list">
                <select name="variantId" aria-label="Biến thể" required>
                  <option value="">Chọn biến thể</option>
                  <c:forEach var="v" items="${product.variants()}">
                    <c:if test="${v.active() and v.stock() gt 0}">
                      <option value="<c:out value='${v.variantId()}'/>"><c:out value="${v.size()}"/> · <c:out value="${v.color()}"/> · <fmt:formatNumber value="${v.price()}" maxFractionDigits="0"/> đ</option>
                    </c:if>
                  </c:forEach>
                </select>
              </div>
              <div aria-label="Chọn số lượng" class="pd-qty">
                <input type="number" name="quantity" value="1" min="1" aria-label="Số lượng" required>
              </div>
              <button class="btn-primary pd-add-btn" id="pd-add-btn" name="action" type="submit" value="add">Thêm vào giỏ hàng  →</button>
              <p class="pd-shipping-note">Miễn phí vận chuyển từ 500.000đ   ·   Đổi trả 30 ngày</p>
            </form>
          </section>
          <section aria-labelledby="pd-desc-heading" class="pd-desc-section">
            <div class="pd-divider">
            </div>
            <h2 class="pd-desc__title" id="pd-desc-heading">Mô tả sản phẩm</h2>
            <p class="pd-desc__body" id="pd-long-desc"><c:out value="${product.productName()}"/> · <c:out value="${product.brand().brandName()}"/> · <c:out value="${product.category().categoryName()}"/>
            </p>
          </section>
          <section aria-labelledby="pd-reviews-heading" class="pd-reviews-section">
            <div class="pd-divider">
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
                <p class="pd-rating-summary__count" id="pd-summary-count">${empty reviews ? 0 : reviews.count()} đánh giá</p>
              </div>
              <div class="pd-review-cards" id="pd-review-cards">
                <c:forEach var="r" items="${reviews.items()}">
                  <article><strong><c:out value="${r.authorName()}"/> · ${r.rating()}/5</strong>
                    <p><c:out value="${r.comment()}"/>
                    </p>
                  </article>
                </c:forEach>
                <c:if test="${empty reviews.items()}">
                  Chưa có đánh giá.
                </c:if>

              </div>
            </div>
          </section>
        </main>
      </c:if>
      <%@ include file="/pages/common/footer.jspf" %>
    </div>
    <!-- Size Guide Modal -->
    <div aria-labelledby="size-modal-title" aria-modal="true" class="pd-modal-backdrop" id="pd-size-modal" role="dialog">
      <div class="pd-modal">
        <div class="pd-modal__head">
          <h3 class="pd-modal__title" id="size-modal-title">Hướng dẫn chọn size giày</h3>
          <a aria-label="Đóng" class="pd-modal__close" href="#pd-title" id="pd-size-modal-close">×</a>
        </div>
        <table class="pd-modal__table">
          <thead>
            <tr>
              <th>Size VN / EU</th>
              <th>Chiều dài bàn chân (cm)</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td>39</td>
              <td>24.5 cm</td>
            </tr>
            <tr>
              <td>40</td>
              <td>25.0 cm</td>
            </tr>
            <tr>
              <td>41</td>
              <td>25.8 cm</td>
            </tr>
            <tr>
              <td>42</td>
              <td>26.5 cm</td>
            </tr>
            <tr>
              <td>43</td>
              <td>27.2 cm</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
    <!-- Write Review Modal -->
    <div aria-labelledby="review-modal-title" aria-modal="true" class="pd-modal-backdrop" id="pd-review-modal" role="dialog">
      <div class="pd-modal">
        <div class="pd-modal__head">
          <h3 class="pd-modal__title" id="review-modal-title">Viết đánh giá sản phẩm</h3>
          <a aria-label="Đóng" class="pd-modal__close" href="#pd-title" id="pd-review-modal-close">×</a>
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
    </div>
  </body>
</html>
