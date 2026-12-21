<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width,initial-scale=1" name="viewport"/>
    <title>Quản lý đơn hàng — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/store.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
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
        <h1>Quản lý đơn hàng</h1>
      </div>
      <section class="panel stack">
        <form action="${ctx}/admin/orders" class="bar" method="get">
          <input aria-label="Tìm đơn hàng" id="keyword" name="keyword" placeholder="Tìm mã đơn…" type="search" value="<c:out value='${param.keyword}'/>"/>
          <select aria-label="Trạng thái" id="status" name="status">
            <option value="">Tất cả trạng thái</option>
            <option value="PENDING">Chờ xác nhận</option>
            <option value="CONFIRMED">Đã xác nhận</option>
            <option value="SHIPPING">Đang giao</option>
            <option value="COMPLETED">Hoàn tất</option>
            <option value="CANCELLED">Đã hủy</option>
          </select>
          <input type="month" name="month" aria-label="Tháng đặt hàng">
          <button class="primary">Lọc</button>
        </form>
        <div class="scroll">
          <table>
            <thead>
              <tr>
                <th>Mã đơn</th>
                <th>Ngày đặt</th>
                <th>Tổng tiền</th>
                <th>Thanh toán</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="o" items="${orders}">
                <tr>
                  <td><c:out value="${o.orderId()}"/>
                  </td>
                  <td><c:out value="${o.createAt().toLocalDate()}"/>
                  </td>
                  <td><fmt:formatNumber value="${o.total()}" maxFractionDigits="0"/> đ</td>
                  <td><c:out value="${o.paymentStatus()}"/>
                  </td>
                  <td><c:out value="${o.status()}"/>
                  </td>
                  <td>
                  <c:url var="detailUrl" value="/admin/order-detail">
                  <c:param name="orderId" value="${o.orderId()}"/>
                  </c:url>
                  <a class="btn" href="${detailUrl}">Chi tiết</a>
                  </td>
                </tr>
              </c:forEach>
              <c:if test="${empty orders}">
                <tr>
                  <td colspan="6">Chưa có dữ liệu.</td>
                </tr>
              </c:if>
            </tbody>
          </table>
        </div>
        <p class="muted" id="count">${empty orders ? 0 : orders.size()} đơn hàng</p>
      </section>
    </main>
    <%@ include file="/pages/common/footer.jspf" %>
  </body>
</html>
