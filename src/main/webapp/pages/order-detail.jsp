<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width,initial-scale=1" name="viewport"/>
    <title>Chi tiết đơn hàng — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/store.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
    <link rel="stylesheet" href="${ctx}/css/pages/vietqr.css">
  </head>
  <body>
    <%@ include file="/pages/common/header.jspf" %>
    <p class="crumb">
    <a href="${ctx}/home">Trang chủ</a>
    /　Chi tiết đơn hàng</p>
    <main>
      <div class="bar">
        <h1>Chi tiết đơn hàng</h1>
        <a class="btn" href="${ctx}/orders">← Đơn hàng của tôi</a>
      </div>
      <c:if test="${empty order}">
        <p>Không tìm thấy đơn hàng.</p>
      </c:if>
      <c:if test="${not empty order}">
        <section class="stack" id="detail">
          <%@ include file="/pages/common/order-info.jspf" %>
          <!-- Xác định phương thức và trạng thái thanh toán -->

          <c:set var="isVietQr"
                 value="${order.payment().paymentMethod() eq 'VIETQR'}"/>

          <c:set var="isUnpaid"
                 value="${order.payment().paymentStatus() eq 'UNPAID'}"/>

          <c:set var="isPending"
                 value="${order.status() eq 'PENDING'}"/>


          <!-- Thông báo trạng thái VietQR -->

          <c:if test="${isVietQr}">

            <c:choose>

              <c:when test="${order.status() eq 'CANCELLED'}">

                <div class="payment-cancelled">
                  <strong>Đơn hàng đã bị hủy</strong>

                  <p>Vui lòng không chuyển khoản cho đơn hàng này.</p>

                  <p>
                    Nếu đã chuyển khoản, vui lòng liên hệ cửa hàng
                    để được hỗ trợ.
                  </p>
                </div>

              </c:when>

              <c:when test="${isPending and isUnpaid}">

                <div class="payment-pending">

                  <strong>Đang chờ xác nhận thanh toán</strong>

                  <p>
                    Nếu chưa thanh toán, bạn có thể xem lại mã QR
                    bên dưới.
                  </p>

                  <p>
                    Nếu đã chuyển khoản, vui lòng chờ cửa hàng
                    kiểm tra giao dịch.
                  </p>

                  <p>
                    Không chuyển tiền lần thứ hai và không hủy
                    đơn hàng nếu bạn đã thanh toán.
                  </p>

                </div>

              </c:when>

              <c:when test="${order.payment().paymentStatus() eq 'PAID'}">

                <div class="payment-success">

                  <strong>Thanh toán thành công</strong>

                  <p>
                    Cửa hàng đã xác nhận nhận đủ tiền
                    cho đơn hàng của bạn.
                  </p>

                </div>

              </c:when>

            </c:choose>

          </c:if>


          <!-- Các thao tác với đơn hàng -->

          <div class="actions" id="controls">

            <c:if test="${isPending and isUnpaid}">

              <form action="${ctx}/orders/cancel"
                    method="post"
                    class="cancel-order-form">

                <input type="hidden"
                       name="csrf"
                       value="${sessionScope.orderCsrf}">

                <input type="hidden"
                       name="orderId"
                       value="<c:out value='${order.orderId()}'/>">

                <c:if test="${isVietQr}">

                  <label class="cancel-confirm">

                    <input type="checkbox"
                           name="confirmUnpaid"
                           value="true"
                           required>

                    Tôi xác nhận chưa chuyển khoản
                    cho đơn hàng này.

                  </label>

                </c:if>

                <div class="order-action-buttons">
                  <c:if test="${isVietQr}">
                    <c:url var="qrUrl" value="/payment-qr">
                      <c:param name="orderId" value="${order.orderId()}"/>
                    </c:url>
                    <a class="btn" href="${qrUrl}">Xem mã VietQR</a>
                  </c:if>
                  <button type="submit" class="cancel-btn">Hủy đơn hàng</button>
                </div>

              </form>

            </c:if>

          </div>
        </section>
      </c:if>
    </main>
    <%@ include file="/pages/common/footer.jspf" %>
  </body>
</html>
