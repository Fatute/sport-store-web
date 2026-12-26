<%@ include file="/pages/common/init.jspf" %>
  <!DOCTYPE html>
  <html lang="vi">

  <head>
    <meta charset="utf-8" />
    <meta content="width=device-width, initial-scale=1.0" name="viewport" />
    <title>Đánh giá sản phẩm — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet" />
    <link href="${ctx}/css/pages/reviews.css" rel="stylesheet" />
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css" />
  </head>

  <body>
    <div class="page-shell">
      <%@ include file="/pages/common/header.jspf" %>
        <main class="page-main reviews-main">
          <p class="reviews-breadcrumb">
            <a href="${ctx}/home">Trang chủ</a> / Đánh giá sản phẩm
          </p>

          <h1 class="reviews-title">Đánh giá sản phẩm: <c:out value="${productName}" /></h1>
          <p class="reviews-summary">
            Điểm trung bình: <strong>
              <fmt:formatNumber value="${empty reviewPage ? 0 : reviewPage.averageRating()}" maxFractionDigits="1" /> /
              5
            </strong>
            (${empty reviewPage ? 0 : reviewPage.count()} đánh giá)
          </p>

          <c:if test="${not empty sessionScope.userId}">
            <form action="${ctx}/reviews" method="post" class="review-form">
              <input type="hidden" name="action" value="add" />
              <input type="hidden" name="productId" value="<c:out value='${param.productId}'/>" />

              <div class="review-form__group">
                <label for="rating"><strong>Số sao (1–5):</strong></label>
                <select id="rating" name="rating" required class="review-form__select">
                  <option value="5">5 sao</option>
                  <option value="4">4 sao</option>
                  <option value="3">3 sao</option>
                  <option value="2">2 sao</option>
                  <option value="1">1 sao</option>
                </select>
              </div>

              <div class="review-form__group">
                <label for="comment"><strong>Nhận xét:</strong></label><br />
                <textarea id="comment" name="comment" rows="3" placeholder="Chia sẻ cảm nhận của bạn..."
                  class="review-form__textarea"></textarea>
              </div>

              <button class="btn-primary" type="submit">Gửi đánh giá</button>
            </form>
          </c:if>

          <c:if test="${empty reviewPage.items()}">
            <p class="jsp-row">Chưa có đánh giá nào cho sản phẩm này.</p>
          </c:if>

          <c:forEach var="rv" items="${reviewPage.items()}">
            <div class="jsp-row review-item">
              <div class="review-item__header">
                <strong>
                  <c:out value="${rv.authorName()}" />
                </strong>
                <span>
                  <c:out value="${rv.rating()}" /> / 5 ★
                </span>
              </div>
              <p class="review-item__comment">
                <c:out value="${rv.comment()}" />
              </p>

              <c:if test="${not empty sessionScope.userId and rv.userId() eq sessionScope.userId}">
                <form action="${ctx}/reviews" method="post" class="review-item__actions">
                  <input type="hidden" name="action" value="update" />
                  <input type="hidden" name="reviewId" value="<c:out value='${rv.reviewId()}'/>" />
                  <input type="hidden" name="productId" value="<c:out value='${rv.productId()}'/>" />
                  <select name="rating">
                    <option value="5" ${rv.rating() == 5 ? 'selected' : ''}>5 ★</option>
                    <option value="4" ${rv.rating() == 4 ? 'selected' : ''}>4 ★</option>
                    <option value="3" ${rv.rating() == 3 ? 'selected' : ''}>3 ★</option>
                    <option value="2" ${rv.rating() == 2 ? 'selected' : ''}>2 ★</option>
                    <option value="1" ${rv.rating() == 1 ? 'selected' : ''}>1 ★</option>
                  </select>
                  <input type="text" name="comment" value="<c:out value='${rv.comment()}'/>" required />
                  <button type="submit">Sửa</button>
                </form>

                <form action="${ctx}/reviews" method="post" class="review-item__actions">
                  <input type="hidden" name="action" value="delete" />
                  <input type="hidden" name="reviewId" value="<c:out value='${rv.reviewId()}'/>" />
                  <input type="hidden" name="productId" value="<c:out value='${rv.productId()}'/>" />
                  <button type="submit" class="review-item__delete-btn">Xóa</button>
                </form>
              </c:if>
            </div>
          </c:forEach>
        </main>
        <%@ include file="/pages/common/footer.jspf" %>
    </div>
  </body>

  </html>