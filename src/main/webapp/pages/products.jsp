<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width,initial-scale=1" name="viewport"/>
    <title>Danh sách sản phẩm — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/store.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
  </head>
  <body>
    <%@ include file="/pages/common/header.jspf" %>
    <p class="crumb">
    <a href="${ctx}/home">Trang chủ</a>
    /　Danh sách sản phẩm</p>
    <main>
      <div class="bar">
        <h1>Danh sách sản phẩm</h1>
      </div>
      <div class="catalog">
        <form action="${ctx}/products" class="panel stack" id="filters" method="get">
          <div class="steps">
            <h2>Bộ lọc</h2>
            <a href="${ctx}/products">Xóa bộ lọc</a>
          </div>
          <label>Tìm sản phẩm
            <input name="keyword" placeholder="Tên sản phẩm" type="search" value="<c:out value='${selectedKeyword}'/>"/>
          </label>
          <label>Danh mục
            <select name="cat">
              <option value="">Tất cả</option>
              <c:forEach var="c" items="${categories}">
                <option value="<c:out value='${c.categoryId()}'/>" ${selectedCategory eq c.categoryId() ? 'selected' : ''}>
                  <c:out value="${c.categoryName()}"/>
                </option>
              </c:forEach>
            </select>
          </label>
          <label>Thương hiệu
            <select name="brand">
              <option value="">Tất cả</option>
              <c:forEach var="b" items="${brands}">
                <option value="<c:out value='${b.brandId()}'/>" ${selectedBrand eq b.brandId() ? 'selected' : ''}>
                  <c:out value="${b.brandName()}"/>
                </option>
              </c:forEach>
            </select>
          </label>
          <label>Khoảng giá
            <select name="price">
              <option value="">Tất cả</option>
              <option value="low" ${selectedPrice eq 'low' ? 'selected' : ''}>Dưới 500.000đ</option>
              <option value="mid" ${selectedPrice eq 'mid' ? 'selected' : ''}>500.000đ – 1.000.000đ</option>
              <option value="high" ${selectedPrice eq 'high' ? 'selected' : ''}>Trên 1.000.000đ</option>
            </select>
          </label>
          <label class="actions">
            <input name="available" type="checkbox" value="true" ${selectedAvailable ? 'checked' : ''}/> Còn hàng
          </label>
          <button class="primary" type="submit">Áp dụng bộ lọc</button>
        </form>
        <section class="stack">
          <div class="bar">
            <b aria-live="polite" id="count">${empty totalProducts ? 0 : totalProducts} sản phẩm</b>
            <div class="actions">
              <select aria-label="Sắp xếp" form="filters" id="sort" name="sort">
                <option value="">Thứ tự đề xuất</option>
                <option value="asc" ${selectedSort eq 'asc' or selectedSort eq 'priceAsc' ? 'selected' : ''}>Giá tăng dần</option>
                <option value="desc" ${selectedSort eq 'desc' or selectedSort eq 'priceDesc' ? 'selected' : ''}>Giá giảm dần</option>
              </select>
              <button form="filters" type="submit">Sắp xếp</button>
            </div>
          </div>
          <div class="cards">
            <c:set var="cards" value="${products}"/>
            <%@ include file="/pages/common/cards.jspf" %>
          </div>
          <%-- Giữ nguyên toàn bộ điều kiện lọc khi chuyển trang. --%>
          <c:if test="${totalPages > 1}">
            <nav class="actions" aria-label="Phân trang sản phẩm">
              <c:if test="${currentPage > 1}">
                <c:url var="prevUrl" value="/products">
                  <c:param name="page" value="${currentPage - 1}"/>
                  <c:if test="${not empty selectedKeyword}"><c:param name="keyword" value="${selectedKeyword}"/></c:if>
                  <c:if test="${not empty selectedCategory}"><c:param name="cat" value="${selectedCategory}"/></c:if>
                  <c:if test="${not empty selectedBrand}"><c:param name="brand" value="${selectedBrand}"/></c:if>
                  <c:if test="${not empty selectedPrice}"><c:param name="price" value="${selectedPrice}"/></c:if>
                  <c:if test="${selectedAvailable}"><c:param name="available" value="true"/></c:if>
                  <c:if test="${not empty selectedSort}"><c:param name="sort" value="${selectedSort}"/></c:if>
                </c:url>
                <a class="btn" href="<c:out value='${prevUrl}'/>">Trang trước</a>
              </c:if>
              <span>Trang ${currentPage} / ${totalPages}</span>
              <c:if test="${currentPage < totalPages}">
                <c:url var="nextUrl" value="/products">
                  <c:param name="page" value="${currentPage + 1}"/>
                  <c:if test="${not empty selectedKeyword}"><c:param name="keyword" value="${selectedKeyword}"/></c:if>
                  <c:if test="${not empty selectedCategory}"><c:param name="cat" value="${selectedCategory}"/></c:if>
                  <c:if test="${not empty selectedBrand}"><c:param name="brand" value="${selectedBrand}"/></c:if>
                  <c:if test="${not empty selectedPrice}"><c:param name="price" value="${selectedPrice}"/></c:if>
                  <c:if test="${selectedAvailable}"><c:param name="available" value="true"/></c:if>
                  <c:if test="${not empty selectedSort}"><c:param name="sort" value="${selectedSort}"/></c:if>
                </c:url>
                <a class="btn" href="<c:out value='${nextUrl}'/>">Trang sau</a>
              </c:if>
            </nav>
          </c:if>
        </section>
      </div>
    </main>
    <%@ include file="/pages/common/footer.jspf" %>
  </body>
</html>
