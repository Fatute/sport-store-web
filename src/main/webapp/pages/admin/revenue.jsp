<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width, initial-scale=1.0" name="viewport"/>
    <title>Thống kê doanh thu — Quản trị NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/admin-common.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/admin-revenue.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
  </head>
  <body>
    <div class="page-shell">
      <%@ include file="/pages/common/header.jspf" %>
      <main class="page-main">
        <!-- Admin Sub-nav -->
        <div class="admin-subnav">
          <p class="admin-subnav__eyebrow">QUẢN TRỊ</p>
          <a class="admin-subnav__tab admin-subnav__tab--inventory" href="${ctx}/admin/inventory">Quản lý kho</a>
          <a class="admin-subnav__tab admin-subnav__tab--revenue is-active" href="${ctx}/admin/revenue">Thống kê doanh thu</a>
          <a class="admin-subnav__tab admin-products" href="${ctx}/admin/products">Sản phẩm</a>
          <a class="admin-subnav__tab admin-orders" href="${ctx}/admin/orders">Đơn hàng</a>
          <p class="admin-subnav__account">Quản trị</p>
          <div class="admin-subnav__divider">
          </div>
        </div>
        <!-- Page Header -->
        <section aria-labelledby="rev-title" class="admin-head">
          <h1 class="admin-head__title" id="rev-title">Thống kê doanh thu</h1>
          <p class="admin-head__subtitle">Lọc theo ngày thu tiền. Số tiền đã trừ giảm giá và bao gồm phí giao hàng.</p>
          <form action="${ctx}/admin/revenue" class="admin-head__controls" method="get">
            <label>Từ <input type="date" name="from" value="${from}">
            </label>
            <label>Đến <input type="date" name="to" value="${to}">
            </label>
            <button class="jsp-btn">Xem</button>
          </form>
        </section>
        <!-- KPI Cards -->
        <section aria-label="Chỉ số doanh thu" class="admin-kpi-section">
          <div class="admin-kpi-grid">
            <div class="admin-kpi-card admin-kpi-card--primary">
              <p class="admin-kpi-card__label">Tổng tiền đã nhận</p>
              <p class="admin-kpi-card__value admin-kpi-card__value--revenue">
                <fmt:formatNumber value="${revenue.receivedAmount()}" maxFractionDigits="0"/> đ
              </p>
              <p class="admin-kpi-card__note">Bao gồm cả đơn đã thanh toán đang giao</p>
            </div>
            <div class="admin-kpi-card">
              <p class="admin-kpi-card__label">Doanh thu đơn hoàn tất</p>
              <p class="admin-kpi-card__value admin-kpi-card__value--revenue">
                <fmt:formatNumber value="${revenue.revenue()}" maxFractionDigits="0"/> đ
              </p>
              <p class="admin-kpi-card__note">Đã tính trong tổng tiền nhận, theo ngày thu ban đầu</p>
            </div>
            <div class="admin-kpi-card">
              <p class="admin-kpi-card__label">Số đơn đã thanh toán</p>
              <p class="admin-kpi-card__value"><c:out value="${revenue.paidOrders()}" default="—"/>
              </p>
            </div>
          </div>
        </section>
        <!-- Charts Row -->
        <section aria-label="Thực thu và doanh số" class="rev-charts-section">
          <div class="rev-chart-card">
            <h2>Thống kê theo ngày thu tiền</h2>
            <table class="jsp-data">
              <thead>
                <tr><th>Ngày thu</th><th>Đơn đã thanh toán</th><th>Tiền đã nhận</th><th>Doanh thu đơn hoàn tất</th></tr>
              </thead>
              <tbody>
                <c:forEach var="day" items="${revenue.days()}">
                  <tr>
                    <td><c:out value="${day.date()}"/>
                    </td>
                    <td><c:out value="${day.paidOrders()}"/>
                    </td>
                    <td><fmt:formatNumber value="${day.receivedAmount()}" maxFractionDigits="0"/> đ</td>
                    <td><fmt:formatNumber value="${day.revenue()}" maxFractionDigits="0"/> đ</td>
                  </tr>
                </c:forEach>
                <c:if test="${empty revenue.days()}">
                  <tr>
                    <td colspan="4">Chưa có dữ liệu.</td>
                  </tr>
                </c:if>
              </tbody>
            </table>
          </div>
          <div class="rev-cat-card">
            <h2>Doanh số toàn kỳ</h2>
            <p class="rev-note">Tiền hàng trước giảm giá, chưa gồm phí giao hàng.</p>
            <table class="jsp-data">
              <thead>
                <tr><th>Danh mục</th><th>Tiền hàng</th></tr>
              </thead>
              <tbody>
                <c:forEach var="cat" items="${byCategory}">
                  <tr>
                    <td><c:out value="${cat.groupName()}"/>
                    </td>
                    <td><fmt:formatNumber value="${cat.grossSales()}" maxFractionDigits="0"/> đ</td>
                  </tr>
                </c:forEach>
                <c:if test="${empty byCategory}">
                  <tr>
                    <td colspan="2">Chưa có dữ liệu.</td>
                  </tr>
                </c:if>
              </tbody>
            </table>
            <table class="jsp-data">
              <thead>
                <tr><th>Thương hiệu</th><th>Tiền hàng</th></tr>
              </thead>
              <tbody>
                <c:forEach var="brand" items="${byBrand}">
                  <tr>
                    <td><c:out value="${brand.groupName()}"/></td>
                    <td><fmt:formatNumber value="${brand.grossSales()}" maxFractionDigits="0"/> đ</td>
                  </tr>
                </c:forEach>
                <c:if test="${empty byBrand}">
                  <tr>
                    <td colspan="2">Chưa có dữ liệu.</td>
                  </tr>
                </c:if>
              </tbody>
            </table>
          </div>
        </section>
        <!-- Top Selling Products Table -->
        <section aria-label="Sản phẩm bán chạy" class="rev-table-section">
          <div class="rev-table-card">
            <div class="rev-table-head-bar">
              <h2 class="rev-card-title">Sản phẩm bán chạy toàn kỳ</h2>
              <p class="rev-table-sub">Tiền hàng trước giảm giá, chưa gồm phí giao hàng.</p>
            </div>
            <table class="rev-table">
              <thead>
                <tr>
                  <th>Sản phẩm</th>
                  <th>Đã bán</th>
                  <th>Tiền hàng</th>
                </tr>
              </thead>
              <tbody id="rev-tbody">
                <c:forEach var="p" items="${topProducts}">
                  <tr>
                    <td><c:out value="${p.groupName()}"/>
                    </td>
                    <td><c:out value="${p.unitsSold()}"/>
                    </td>
                    <td><fmt:formatNumber value="${p.grossSales()}" maxFractionDigits="0"/> đ</td>
                  </tr>
                </c:forEach>
                <c:if test="${empty topProducts}">
                  <tr>
                    <td colspan="3">Chưa có dữ liệu.</td>
                  </tr>
                </c:if>
              </tbody>
            </table>
          </div>
        </section>
        <!-- Business Insights Callout -->
      </main>
      <%@ include file="/pages/common/footer.jspf" %>
    </div>
  </body>
</html>
