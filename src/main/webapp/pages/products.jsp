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
          <label>Tìm sản phẩm<input name="keyword" placeholder="Tên sản phẩm" type="search" value="<c:out value='${param.keyword}'/>"/>
          </label>
          <label>Danh mục<select name="cat">
            <option value="">Tất cả</option>
            <option value="nam">Nam</option>
            <option value="nu">Nữ</option>
            <option value="phu-kien">Phụ kiện</option>
            <option value="uu-dai">Ưu đãi</option>
            <option value="runner">Giày thể thao</option>
            <option value="dryfit">Quần áo</option>
            <option value="court">Dụng cụ</option>
          </select>
          </label>
          <label>Khoảng giá<select name="price">
            <option value="">Tất cả</option>
            <option value="low">Dưới 500.000đ</option>
            <option value="mid">500.000đ – 1.000.000đ</option>
            <option value="high">Trên 1.000.000đ</option>
          </select>
          </label>
          <label class="actions"><input name="available" type="checkbox"/> Còn hàng</label>
          <button class="primary">Áp dụng bộ lọc</button>
        </form>
        <section class="stack">
          <div class="bar"><b aria-live="polite" id="count">
            <c:if test="${products != null}">
              ${products.size()} sản phẩm
            </c:if></b>
            <select aria-label="Sắp xếp" form="filters" id="sort" name="sort">
              <option value="">Thứ tự đề xuất</option>
              <option value="asc">Giá tăng dần</option>
              <option value="desc">Giá giảm dần</option>
            </select>
          </div>
          <div class="cards"><c:set var="cards" value="${products}"/>
            <%@ include file="/pages/common/cards.jspf" %>
          </div>
        </section>
      </div>
    </main>
    <%@ include file="/pages/common/footer.jspf" %>
  </body>
</html>
