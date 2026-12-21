<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width,initial-scale=1" name="viewport"/>
    <title>Chỉnh sửa sản phẩm — NEWSPORTS</title>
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
        <h1>Chỉnh sửa sản phẩm</h1>
        <a class="btn" href="${ctx}/admin/products">← Danh sách sản phẩm</a>
      </div>
      <form action="${ctx}/admin/product-edit" class="stack" enctype="multipart/form-data" id="editor" method="post">
        <%@ include file="/pages/common/product-fields.jspf" %>
        <div class="actions">
          <a class="btn" href="${ctx}/admin/products">Hủy</a>
          <button class="primary" name="action" value="save">Lưu thay đổi</button>
        </div>
      </form>
    </main>
    <%@ include file="/pages/common/footer.jspf" %>
  </body>
</html>
