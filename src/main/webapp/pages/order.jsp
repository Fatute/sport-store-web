<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width,initial-scale=1" name="viewport"/>
    <title>Đơn hàng của tôi — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/store.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
  </head>
  <body>
    <%@ include file="/pages/common/header.jspf" %>
    <p class="crumb">
    <a href="${ctx}/home">Trang chủ</a>
    /　Đơn hàng của tôi</p>
    <main>
      <div class="bar">
        <h1>Đơn hàng của tôi</h1>
      </div>
      <div class="account"><aside class="panel stack menu">
          <%@ include file="/pages/common/menu.jspf" %></aside>
        <section class="panel stack">
          <form action="${ctx}/orders" class="bar" method="get">
            <%@ include file="/pages/common/order-filters.jspf" %>
          </form>
          <div class="scroll">
            <table>
              <thead>
                <tr>
                  <th>Mã đơn</th>
                  <th>Ngày đặt</th>
                  <th>Tổng tiền</th>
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
                    <td><c:out value="${o.status()}"/>
                    </td>
                    <td>
                    <c:url var="detailUrl" value="/order-detail">
                    <c:param name="orderId" value="${o.orderId()}"/>
                    </c:url>
                    <a class="btn" href="${detailUrl}">Chi tiết</a>
                    </td>
                  </tr>
                </c:forEach>
                <c:if test="${empty orders}">
                  <tr>
                    <td colspan="5">Không có đơn hàng phù hợp.</td>
                  </tr>
                </c:if>
              </tbody>
            </table>
          </div>
          <p class="muted" id="count">${empty orders ? 0 : orders.size()} đơn hàng</p>
        </section>
      </div>
    </main>
    <%@ include file="/pages/common/footer.jspf" %>
  </body>
</html>
