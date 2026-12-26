<%@ include file="/pages/common/init.jspf" %>
  <!DOCTYPE html>
  <html lang="vi">

  <head>
    <meta charset="utf-8" />
    <meta content="width=device-width, initial-scale=1.0" name="viewport" />
    <title>Giỏ hàng của bạn — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet" />
    <link href="${ctx}/css/pages/cart.css" rel="stylesheet" />
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
  </head>

  <body>
    <div class="page-shell">
      <%@ include file="/pages/common/header.jspf" %>
        <main class="page-main">
          <section aria-labelledby="cart-title" class="cart-header-section">
            <p class="cart-breadcrumb">
              <a href="${ctx}/home">Trang chủ</a>
              /   Giỏ hàng</p>
            <h1 class="cart-title" id="cart-title">Giỏ hàng của bạn</h1>
            <p class="cart-subtitle" id="cart-subtitle">${empty cart ? 0 : cart.totalUnits()} sản phẩm</p>
            <div aria-label="Tiến trình thanh toán" class="cart-stepper">
              <span class="cart-stepper__active">01  GIỎ HÀNG</span>
              <span>—</span>
              <span>02  THANH TOÁN</span>
              <span>—</span>
              <span>03  HOÀN TẤT</span>
            </div>
          </section>

          <form id="select-items" method="get" action="${ctx}/checkout">
            <input type="hidden" name="from" value="cart">
          </form>

          <section aria-label="Danh sách sản phẩm và tóm tắt đơn hàng" class="cart-main-section">
            <div class="cart-left-col">
              <div class="cart-table-card">
                <div class="cart-rows" id="cart-rows">
                  <c:if test="${empty cart.items()}">
                    <p class="jsp-row">Giỏ hàng đang trống.</p>
                  </c:if>
                  <c:forEach var="item" items="${cart.items()}">
                    <div class="jsp-row">
                      <label><input type="checkbox" name="selectedVariantIds" form="select-items"
                          value="<c:out value='${item.variantId()}'/>" ${empty error ? 'checked' : '' }>
                        <c:out value="${item.name()}" /> ·
                        <c:out value="${item.size()}" /> ·
                        <c:out value="${item.color()}" />
                      </label>

                      <form action="${ctx}/cart" method="post">
                        <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                        <input type="hidden" name="variantId" value="<c:out value='${item.variantId()}'/>">
                        <input type="number" aria-label="Số lượng" name="quantity" min="1" value="${item.quantity()}"
                          required>
                        <button name="action" value="update">Cập nhật</button>
                        <button name="action" value="remove" formnovalidate>Xóa</button>
                      </form>

                      <b>
                        <fmt:formatNumber value="${item.lineTotal()}" /> đ
                      </b>
                    </div>
                  </c:forEach>
                </div>
                <div class="cart-table-foot">
                  <span class="cart-table-foot__left" id="cart-foot-left">Chọn sản phẩm cần thanh toán</span>
                </div>
              </div>

              <label class="cart-note-label" for="cart-note-input">Ghi chú cho đơn hàng</label>
              <input class="cart-note-input" form="select-items" id="cart-note-input" name="note"
                placeholder="Ví dụ: Giao hàng trong giờ hành chính..." type="text" />

              <section class="cart-bottom-bar">
                <a class="cart-continue-link" href="${ctx}/home">← Tiếp tục mua sắm</a>
                <p class="cart-guarantee">Đổi trả trong 30 ngày · Chất lượng đảm bảo</p>
              </section>
            </div>

            <aside aria-label="Tóm tắt đơn hàng" class="cart-summary-card">
              <h2 class="cart-summary__title">Tóm tắt đơn hàng</h2>

              <div class="cart-summary__divider cart-summary__divider--1"></div>

              <div class="cart-summary__row cart-summary__row--subtotal">
                <span class="cart-summary__label" id="cart-subtotal-label">Tổng tiền giỏ hàng</span>
                <span class="cart-summary__val" id="cart-subtotal-val">
                  <fmt:formatNumber value="${empty cart ? 0 : cart.subtotal()}" maxFractionDigits="0" /> đ
                </span>
              </div>

              <div class="cart-summary__row cart-summary__row--discount">
                <span class="cart-summary__label">Mã ưu đãi</span>
                <span class="cart-summary__val">Áp dụng khi thanh toán</span>
              </div>

              <div class="cart-summary__row cart-summary__row--shipping">
                <span class="cart-summary__label">Phí vận chuyển</span>
                <span class="cart-summary__val">Xem ở trang thanh toán</span>
              </div>


              <div class="cart-summary__divider cart-summary__divider--2"></div>

              <p class="cart-summary__total-label">Tổng cộng</p>
              <p class="cart-summary__total-val" id="cart-total-val">Xem khi thanh toán</p>
              <p class="cart-summary__vat">Đã bao gồm VAT</p>
              <button class="btn-primary cart-checkout-btn" form="select-items" id="cart-checkout-btn" ${empty
                cart.items() ? "disabled" : "" } type="submit">Tiến hành thanh toán →</button>
            </aside>
          </section>
        </main>
        <%@ include file="/pages/common/footer.jspf" %>
    </div>
  </body>

  </html>
