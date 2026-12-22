<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width,initial-scale=1" name="viewport"/>
    <title>Quản lý sản phẩm — NEWSPORTS</title>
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
        <h1>Quản lý sản phẩm</h1>
        <a class="btn primary" href="${ctx}/admin/product-add">+ Thêm sản phẩm</a>
      </div>
      <div class="stack">
        <section class="panel stack">
          <div class="bar">
            <h2>Danh sách sản phẩm (${totalProducts})</h2>
            <form class="actions" action="${ctx}/admin/products" method="get">
              <input aria-label="Tìm theo tên sản phẩm" id="search" name="keyword"
                     placeholder="Tìm theo tên sản phẩm" type="search"
                     value="<c:out value='${keyword}'/>"/>
              <button type="submit" class="primary">Tìm kiếm</button>
              <c:if test="${not empty keyword}">
                <a class="btn" href="${ctx}/admin/products">Xóa bộ lọc</a>
              </c:if>
            </form>
          </div>
          <c:if test="${not empty success}">
            <p role="status"><c:out value="${success}"/></p>
          </c:if>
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
                      <form class="actions" action="${ctx}/admin/products" method="post">
                        <a class="btn" href="<c:out value='${detailUrl}'/>">Sửa</a>
                        <input type="hidden" name="productId" value="<c:out value='${p.productId()}'/>"/>
                        <input type="hidden" name="csrf" value="${sessionScope.productToken}"/>
                        <%-- Gửi trạng thái mới của sản phẩm khi admin bấm nút. --%>
                        <button type="submit" name="active" value="${!p.active()}">
                          ${p.active() ? 'Ngừng bán' : 'Bật bán'}
                        </button>
                      </form>
                    </td>
                  </tr>
                </c:forEach>
                <c:if test="${empty products}">
                  <tr>
                    <td colspan="5">${empty keyword ? 'Chưa có sản phẩm.' : 'Không tìm thấy sản phẩm phù hợp.'}</td>
                  </tr>
                </c:if>
              </tbody>
            </table>
          </div>
          <%-- Giữ từ khóa tìm kiếm khi chuyển trang. --%>
          <c:if test="${totalPages > 1}">
            <nav class="actions" aria-label="Phân trang sản phẩm">
              <c:if test="${currentPage > 1}">
                <c:url var="prevUrl" value="/admin/products">
                  <c:param name="page" value="${currentPage - 1}"/>
                  <c:param name="keyword" value="${keyword}"/>
                </c:url>
                <a class="btn" href="<c:out value='${prevUrl}'/>">Trang trước</a>
              </c:if>
              <span>Trang ${currentPage} / ${totalPages}</span>
              <c:if test="${currentPage < totalPages}">
                <c:url var="nextUrl" value="/admin/products">
                  <c:param name="page" value="${currentPage + 1}"/>
                  <c:param name="keyword" value="${keyword}"/>
                </c:url>
                <a class="btn" href="<c:out value='${nextUrl}'/>">Trang sau</a>
              </c:if>
            </nav>
          </c:if>
          <p class="muted">Ẩn sản phẩm đã phát sinh đơn hàng để giữ lịch sử giao dịch.</p>
        </section>
      </div>
    </main>
    <%@ include file="/pages/common/footer.jspf" %>
  </body>
</html>
