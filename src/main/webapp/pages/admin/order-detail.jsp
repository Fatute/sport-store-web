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
    <nav class="management"><b>QUẢN TRỊ</b>
      <a href="${ctx}/admin/products">Sản phẩm</a>
      <a class="active" href="${ctx}/admin/orders">Đơn hàng</a>
      <a href="${ctx}/admin/inventory">Quản lý kho</a>
      <a href="${ctx}/admin/revenue">Thống kê doanh thu</a>
    </nav>
    <main>
      <div class="bar">
        <h1>Chi tiết đơn hàng</h1>
        <a class="btn" href="${ctx}/admin/orders">← Quản lý đơn hàng</a>
      </div>
      <c:if test="${empty order}">
        <p>Không tìm thấy đơn hàng.</p>
      </c:if>
      <c:if test="${not empty order}">
        <section class="stack" id="detail">
          <%@ include file="/pages/common/order-info.jspf" %>
          <c:if test="${not empty transferReference and order.status() eq 'PENDING'}">
            <section class="payment-pending">
              <strong>Đối chiếu chuyển khoản VietQR</strong>
              <p>Số tiền cần nhận <strong><fmt:formatNumber value="${order.total()}" maxFractionDigits="0"/> đ</strong></p>
              <p>Nội dung chuyển khoản</p>
              <strong class="admin-transfer-reference"><c:out value="${transferReference}"/></strong>
            </section>
          </c:if>
          <div class="actions" id="controls">
            <c:if test="${order.status() eq 'PENDING' or order.status() eq 'CONFIRMED' or order.status() eq 'SHIPPING'}">
              <form action="${ctx}/admin/orders" method="post">
                <input type="hidden" name="csrf" value="${sessionScope.orderCsrf}">
                <input type="hidden" name="orderId" value="<c:out value='${order.orderId()}'/>">
                <select name="status" aria-label="Trạng thái mới">
                  <c:if test="${order.status() eq 'PENDING'}">
                    <option value="CONFIRMED">Xác nhận</option>
                    <option value="CANCELLED">Hủy đơn</option>
                  </c:if>
                  <c:if test="${order.status() eq 'CONFIRMED'}">
                    <option value="SHIPPING">Đang giao</option>
                  </c:if>
                  <c:if test="${order.status() eq 'SHIPPING'}">
                    <option value="COMPLETED">Hoàn tất</option>
                  </c:if>
                </select>
                <c:if test="${order.status() eq 'PENDING' and order.payment().paymentMethod() eq 'VIETQR'}">
                  <label class="admin-transfer-confirm"><input type="checkbox" name="confirmTransfer" value="true">
                    Tôi đã đối chiếu giao dịch và nhận đủ tiền.
                  </label>
                </c:if>
                <c:if test="${order.status() eq 'SHIPPING' and order.payment().paymentMethod() eq 'COD'}">
                  <label><input type="checkbox" name="confirmCod" value="true" required> Đã thu COD</label>
                </c:if>
                <button class="primary">Cập nhật</button>
              </form>
            </c:if>
          </div>
        </section>
      </c:if>
    </main>
    <%@ include file="/pages/common/footer.jspf" %>
  </body>
</html>
