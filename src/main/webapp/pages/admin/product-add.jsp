<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width,initial-scale=1" name="viewport"/>
    <title>Thêm sản phẩm — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/store.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
  </head>
  <body>
    <%@ include file="/pages/common/header.jspf" %>
    <nav class="management"><b>QUẢN TRỊ</b>
      <a class="active" href="${ctx}/admin/products">Sản phẩm</a>
      <a href="${ctx}/admin/orders">Đơn hàng</a>
      <a href="${ctx}/admin/inventory">Quản lý kho</a>
      <a href="${ctx}/admin/revenue">Thống kê doanh thu</a>
    </nav>
    <main>
      <div class="bar">
        <h1>Thêm sản phẩm</h1>
        <a class="btn" href="${ctx}/admin/products">← Danh sách sản phẩm</a>
      </div>
      <div class="split">
        <section class="panel stack">
          <h2>Danh sách sản phẩm</h2>
          <form action="${ctx}/admin/products" method="get"><input aria-label="Tìm sản phẩm" id="search" name="keyword" placeholder="Tìm theo tên hoặc mã sản phẩm" type="search"/>
          </form>
          <div class="scroll">
            <table>
              <thead>
                <tr>
                  <th>Sản phẩm</th>
                  <th>Giá bán</th>
                  <th>Tồn</th>
                  <th>Trạng thái</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="p" items="${products}">
                  <tr>
                    <td><c:out value="${p.productName()}"/>
                    </td>
                    <td><fmt:formatNumber value="${p.basePrice()}" maxFractionDigits="0"/> đ</td>
                    <td><c:out value="${p.variants().stream().map(v -> v.stock()).sum()}"/>
                    </td>
                    <td>${p.active() ? 'Hiện' : 'Ẩn'}</td>
                    <td>
                    <c:url var="detailUrl" value="/admin/product-edit">
                    <c:param name="productId" value="${p.productId()}"/>
                    </c:url>
                    <a class="btn" href="${detailUrl}">Sửa</a>
                    </td>
                  </tr>
                </c:forEach>
                <c:if test="${empty products}">
                  <tr>
                    <td colspan="5">Chưa có dữ liệu.</td>
                  </tr>
                </c:if>
              </tbody>
            </table>
          </div>
          <p class="muted">Ẩn sản phẩm đã phát sinh đơn hàng để giữ lịch sử giao dịch.</p>
        </section>
        <form action="${ctx}/admin/product-add" class="stack" enctype="multipart/form-data" id="editor" method="post">
        <%@ include file="/pages/common/product-fields.jspf" %>
          <div class="actions">
            <a class="btn" href="${ctx}/admin/products">Hủy</a>
            <button class="primary" name="action" value="save">Lưu sản phẩm</button>
          </div>
        </form>
      </div>
    </main>
    <%@ include file="/pages/common/footer.jspf" %>
  </body>
</html>
