<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width, initial-scale=1.0" name="viewport"/>
    <title>Hoàn tất đơn hàng — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/order-complete.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
  </head>
  <body>
    <div class="page-shell">
      <%@ include file="/pages/common/header.jspf" %>
      <c:if test="${not empty order}">
        <main class="page-main">
          <section aria-labelledby="oc-title" class="oc-confirm-section">
            <p class="oc-breadcrumb">
            <a href="${ctx}/home">Trang chủ</a>
            /   <a href="${ctx}/checkout">Thanh toán</a>
            /   Hoàn tất</p>
            <div aria-label="Tiến trình thanh toán" class="oc-stepper">
              <span class="oc-stepper__done">01  GIỎ HÀNG  ✓</span>
              <span>—</span>
              <span class="oc-stepper__done">02  THANH TOÁN  ✓</span>
              <span class="oc-stepper__active">—   03  HOÀN TẤT</span>
            </div>
            <div aria-hidden="true" class="oc-check-badge">✓</div>
            <h1 class="oc-title" id="oc-title">Đặt hàng thành công!</h1>
            <p class="oc-subtitle">Cảm ơn bạn đã chọn NEWSPORTS. Đơn hàng của bạn đã được tiếp nhận.</p>
            <div class="oc-cta-row">
              <c:url var="detailUrl" value="/order-detail">
              <c:param name="orderId" value="${order.orderId()}"/>
              </c:url>
              <a class="btn-primary oc-btn-track" href="${detailUrl}">Theo dõi đơn hàng</a>
              <a class="btn-secondary oc-btn-shop" href="${ctx}/home">Tiếp tục mua sắm</a>
            </div>
          </section>
          <section aria-label="Chi tiết đơn hàng" class="oc-details-section">
            <div class="oc-left-col">
              <div class="oc-card oc-card--items">
                <div class="oc-items-head">
                  <h2 class="oc-card__title" id="oc-order-code">Đơn hàng <c:out value="${order.orderId()}"/>
                  </h2>
                  <span class="oc-order-date" id="oc-order-date"><c:out value="${order.createAt().toLocalDate()}"/></span>
                </div>
                <div class="oc-items-list" id="oc-items-list">
                  <%@ include file="/pages/common/order-items.jspf" %>
                </div>
              </div>
              <div class="oc-card oc-card--shipping">
                <h2 class="oc-card__title oc-ship__title">Thông tin giao hàng</h2>
                <div class="oc-ship__divider">
                </div>
                <p class="oc-ship__eyebrow-left">NGƯỜI NHẬN</p>
                <p class="oc-ship__recipient" id="oc-recipient"><c:out value="${order.recipientName()}"/> · <c:out value="${order.recipientPhone()}"/>
                </p>
                <p class="oc-ship__address" id="oc-address"><c:out value="${order.fullAddress()}"/>
                </p>
                <p class="oc-ship__eyebrow-right">HÌNH THỨC GIAO HÀNG</p>
                <p class="oc-ship__method">Giao hàng tiêu chuẩn</p>
                <p class="oc-ship__eta">Dự kiến nhận trong 2–4 ngày làm việc</p>
              </div>
            </div>
            <aside aria-label="Thông tin thanh toán" class="oc-payment-card">
              <h2 class="oc-payment__title">Thông tin thanh toán</h2>
              <div class="oc-payment__divider oc-payment__divider--1">
              </div>
              <div class="oc-payment__divider oc-payment__divider--2">
              </div>
              <p class="oc-payment__total-label">Tổng cộng</p>
              <p class="oc-payment__total-val" id="oc-total-val"><fmt:formatNumber value="${order.total()}" maxFractionDigits="0"/> đ</p>
              <p class="oc-payment__vat">Đã bao gồm VAT</p>
              <div class="oc-payment__cod-box">
                <p class="oc-payment__cod-title" id="oc-pay-box-title">${order.payment().paymentMethod() eq 'VIETQR' ? 'Chuyển khoản VietQR' : 'Thanh toán khi nhận hàng (COD)'}</p>
                <p class="oc-payment__cod-desc" id="oc-pay-box-desc"><c:out value="${order.payment().paymentStatus()}"/>
                </p>
              </div>
            </aside>
          </section>
          <section aria-labelledby="oc-steps-heading" class="oc-steps-section">
            <h2 class="oc-steps__heading" id="oc-steps-heading">Điều gì sẽ diễn ra tiếp theo?</h2>
            <div class="oc-step-badge oc-step-badge--done">✓</div>
            <p class="oc-step-title oc-step-1">Đã tiếp nhận đơn hàng</p>
            <p class="oc-step-desc oc-step-1">NEWSPORTS sẽ kiểm tra và xác nhận đơn hàng.</p>
            <div class="oc-step-badge oc-step-badge--2">02</div>
            <p class="oc-step-title oc-step-2">Chuẩn bị &amp; bàn giao</p>
            <p class="oc-step-desc oc-step-2">Sản phẩm được đóng gói và gửi đến đơn vị vận chuyển.</p>
            <div class="oc-step-badge oc-step-badge--3">03</div>
            <p class="oc-step-title oc-step-3">Nhận hàng &amp; thanh toán</p>
            <p class="oc-step-desc oc-step-3">Nhận đơn trong 2–4 ngày và thanh toán khi giao hàng.</p>
          </section>
        </main>
      </c:if>
      <c:if test="${empty order}">
        <main class="notice">Vui lòng chọn đơn trong <a href="${ctx}/orders">lịch sử đơn hàng</a>
          .</main>
      </c:if>
      <%@ include file="/pages/common/footer.jspf" %>
    </div>
  </body>
</html>
