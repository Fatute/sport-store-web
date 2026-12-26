<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width, initial-scale=1.0" name="viewport"/>
    <title>Thanh toán — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/checkout.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
    <link rel="stylesheet" href="${ctx}/css/pages/vietqr.css">
  </head>
  <body>
    <div class="page-shell">
      <%@ include file="/pages/common/header.jspf" %>
      <main class="page-main">
        <section aria-labelledby="co-title" class="co-header-section">
          <p class="co-breadcrumb">
          <a href="${ctx}/home">Trang chủ</a>
          /   <a href="${ctx}/cart">Giỏ hàng</a>
          /   Thanh toán</p>
          <h1 class="co-title" id="co-title">Hoàn tất đơn hàng của bạn</h1>
          <p class="co-subtitle">Chỉ một bước nữa để sẵn sàng cho buổi tập tiếp theo.</p>
          <div aria-label="Tiến trình thanh toán" class="co-stepper">
            <span class="co-stepper__done">01  GIỎ HÀNG  ✓</span>
            <span>—</span>
            <span class="co-stepper__active">02  THANH TOÁN</span>
            <span>—   03  HOÀN TẤT</span>
          </div>
        </section>
        <form action="${ctx}/checkout" aria-label="Thông tin giao hàng và tóm tắt đơn hàng" class="co-main-section" method="post">
          <input type="hidden" name="csrf" value="${sessionScope.checkoutCsrf}">
          <div class="co-left-col">
            <!-- 01. Shipping Info -->
            <div class="co-card co-card--shipping-info">
              <h2>01. Thông tin nhận hàng</h2>
              <c:if test="${empty addresses}"><p>Thêm địa chỉ nhận hàng để tiếp tục.</p></c:if>
              <c:forEach var="a" items="${addresses}">
                <label><input type="radio" name="addressId" required value="<c:out value='${a.addressId()}'/>"
                ${(empty input.addressId() ? a.isDefault() : input.addressId() eq a.addressId()) ? 'checked' : ''}>
                <c:out value="${a.recipientName()}"/> · <c:out value="${a.phone()}"/>
                <c:out value="${a.streetAddress()}"/>, <c:out value="${a.city()}"/>
                </label>
              </c:forEach>
              <button type="submit" name="action" value="addAddress"
                      class="jsp-btn" formnovalidate>Thêm địa chỉ</button>
              <label>Ghi chú <textarea name="note" maxlength="255"><c:out value="${input.note()}"/></textarea></label>
            </div>
            <!-- 02. Shipping Method -->
            <div class="co-card co-card--shipping-method">
              <h2 class="co-card__title">02. Phương thức vận chuyển</h2>
              <div class="co-radio-card co-radio-card--ship is-selected">
                <span class="co-radio-icon-wrap">
                <img alt="" class="co-radio-ring" src="${ctx}/images/radio-selected.svg"/>
                <img alt="" class="co-radio-dot" src="${ctx}/images/radio-unselected-1.svg"/>
                </span>
                <span class="co-radio-card__title">Giao hàng tiêu chuẩn</span>
                <span class="co-radio-card__desc">Nhận hàng trong 2–4 ngày làm việc</span>
                <span class="co-radio-card__price" id="co-ship-method-price"></span>
              </div>
            </div>
            <!-- 03. Payment Method -->
            <div class="co-card co-card--payment">
              <h2 class="co-card__title">03. Phương thức thanh toán</h2>
              <c:set var="qrSelected" value="${qrEnabled and input.paymentMethod() eq 'VIETQR'}"/>
              <label class="co-radio-card co-radio-card--pay1" data-payment="COD">
              <input type="radio" name="paymentMethod" value="COD" ${qrSelected ? '' : 'checked'}>
              <span class="co-radio-card__title">Thanh toán khi nhận hàng (COD)</span>
              <span class="co-radio-card__desc">Thanh toán bằng tiền mặt khi đơn hàng được giao đến bạn.</span>
              </label>
              <label class="co-radio-card co-radio-card--pay2">
                <input type="radio" name="paymentMethod" value="VIETQR"
                       ${qrSelected ? 'checked' : ''} ${qrEnabled ? '' : 'disabled'}>
                <span class="co-radio-card__title">Chuyển khoản qua VietQR</span>
                <span class="co-radio-card__desc">
                    <c:choose>
                        <c:when test="${qrEnabled}">
                          Quét mã QR bằng ứng dụng ngân hàng sau khi đặt hàng.
                          Đơn hàng sẽ được xác nhận sau khi cửa hàng
                          kiểm tra giao dịch.
                        </c:when>

                        <c:otherwise>
                          Thanh toán VietQR tạm thời chưa khả dụng.
                          Vui lòng chọn thanh toán khi nhận hàng.
                        </c:otherwise>
                    </c:choose>
                </span>
              </label>
            </div>
            <a class="co-back-link" href="${ctx}/cart">←  Quay lại giỏ hàng</a>
          </div>
          <!-- Right Order Summary -->
          <aside aria-label="Đơn hàng của bạn" class="co-summary-card">
            <div class="co-summary__head">
              <h2 class="co-summary__title">Đơn hàng của bạn</h2>
              <span class="co-summary__count" id="co-summary-count"></span>
            </div>
            <div class="co-summary__items" id="co-summary-items">
              <c:forEach var="item" items="${cart.items()}">
                <label class="jsp-row">
                <input type="checkbox" name="selectedVariantIds" value="<c:out value='${item.variantId()}'/>"
                       ${input.selectedVariantIds().contains(item.variantId()) ? 'checked' : ''}>
                <c:out value="${item.name()}"/> · <c:out value="${item.size()}"/>
                <c:out value="${item.color()}"/> × ${item.quantity()}
                <b><fmt:formatNumber value="${item.lineTotal()}"/> đ</b>
                </label>
              </c:forEach>
              <c:if test="${empty cart.items()}">
                Giỏ hàng trống.
              </c:if>
            </div>
            <div class="co-promo-block">
              <p class="co-promo-label">Mã ưu đãi</p>
              <div class="co-promo-row">
                <input aria-label="Nhập mã ưu đãi" class="co-promo-input" id="co-promo-input" name="couponCode" placeholder="Nhập mã ưu đãi" type="text" value="<c:out value='${input.couponCode()}'/>"/>
                <button class="co-promo-btn" id="co-promo-btn" name="action" type="submit" value="preview"
                        ${empty cart.items() or empty addresses ? 'disabled' : ''}>Tính lại</button>
              </div>
            </div>
            <div class="co-totals">
              <div class="co-totals__row">
                <span class="co-totals__label" id="co-subtotal-label">Tạm tính</span>
                <span class="co-totals__val" id="co-subtotal-val">
                <c:if test="${empty preview}">
                  —
                </c:if>
                <c:if test="${not empty preview}">
                  <fmt:formatNumber value="${preview.subtotal()}" maxFractionDigits="0"/> đ
                </c:if></span>
              </div>
              <div class="co-totals__row">
                <span class="co-totals__label">Phí vận chuyển</span>
                <span class="co-totals__val" id="co-shipping-val">
                <c:if test="${empty preview}">
                  —
                </c:if>
                <c:if test="${not empty preview}">
                  <fmt:formatNumber value="${preview.shipping()}" maxFractionDigits="0"/> đ
                </c:if></span>
              </div>
              <div class="co-totals__row">
                <span class="co-totals__label">Giảm giá</span>
                <span class="co-totals__val" id="co-discount-val">
                <c:if test="${empty preview}">
                  —
                </c:if>
                <c:if test="${not empty preview}">
                  <fmt:formatNumber value="${preview.discount()}" maxFractionDigits="0"/> đ
                </c:if></span>
              </div>
            </div>
            <div class="co-grand-row">
              <span class="co-grand-label">Tổng thanh toán</span>
              <span class="co-grand-val" id="co-grand-val">
              <c:if test="${empty preview}">
                —
              </c:if>
              <c:if test="${not empty preview}">
                <fmt:formatNumber value="${preview.total()}" maxFractionDigits="0"/> đ
              </c:if></span>
            </div>
            <p class="co-vat-note">Đã bao gồm VAT</p>
            <c:choose>
              <c:when test="${not empty preview}">
                <button class="btn-primary co-submit-btn" id="co-submit-btn" name="action" type="submit" value="placeOrder">Đặt hàng →</button>
              </c:when>
              <c:otherwise>
                <p>Chọn sản phẩm và địa chỉ rồi bấm <b>Tính lại</b> để xem tổng tiền trước khi đặt.</p>
              </c:otherwise>
            </c:choose>
            <p class="co-terms-note">Bằng việc đặt hàng, bạn đồng ý với Điều khoản mua hàng và Chính sách bảo mật của NEWSPORTS.</p>
            <div class="co-security-box">Thông tin của bạn luôn được bảo mật</div>
          </aside>
        </form>
      </main>
      <%@ include file="/pages/common/footer.jspf" %>
    </div>
  </body>
</html>
