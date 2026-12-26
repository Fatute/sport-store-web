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
          <div class="actions" id="controls">
            <c:if test="${order.status() eq 'PENDING' and order.payment().paymentStatus() ne 'PAID'}">
              <c:if test="${order.payment().paymentMethod() eq 'VIETQR' and order.payment().paymentStatus() eq 'UNPAID'}">
                <c:url var="qrUrl" value="/payment-qr"><c:param name="orderId" value="${order.orderId()}"/></c:url>
                <a class="btn" href="${qrUrl}">Xem mã VietQR</a>
              </c:if>
              <form action="${ctx}/orders/cancel" method="post">
                <input type="hidden" name="csrf" value="${sessionScope.orderCsrf}">
                <input type="hidden" name="orderId" value="<c:out value='${order.orderId()}'/>">
                <button>Hủy đơn hàng</button>
              </form>
            </c:if>
          </div>
        </section>
      </c:if>
    </main>
    <%@ include file="/pages/common/footer.jspf" %>
  </body>
</html>
