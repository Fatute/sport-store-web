<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width,initial-scale=1" name="viewport"/>
    <title>Địa chỉ giao hàng — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/store.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
  </head>
  <body>
    <%@ include file="/pages/common/header.jspf" %>
    <p class="crumb">
    <a href="${ctx}/home">Trang chủ</a>
    /　Địa chỉ giao hàng</p>
    <main>
      <div class="bar">
        <h1>Địa chỉ giao hàng</h1>
        <a class="btn primary" href="#address">+ Thêm địa chỉ</a>
      </div>
      <div class="account">
        <aside class="panel stack menu">
          <%@ include file="/pages/common/menu.jspf" %></aside>
        <section id="addresses">
          <c:forEach var="a" items="${addresses}">
            <article class="panel"><b><c:out value="${a.recipientName()}"/></b> · <c:out value="${a.phone()}"/>
              <p><c:out value="${a.streetAddress()}"/>, <c:out value="${a.city()}"/>
              </p>
              <c:if test="${a.isDefault()}">
                Mặc định
              </c:if>
            </article>
          </c:forEach>
          <c:if test="${empty addresses}">
            Chưa có địa chỉ giao hàng.
          </c:if>
        </section>
      </div>
      <section>
        <form action="${ctx}/addresses" class="stack" id="address" method="post">
          <h2>Địa chỉ giao hàng</h2>
          <label>Tỉnh / Thành phố<input name="city" required>
          </label>
          <label>Người nhận<input name="recipientName" required/>
          </label>
          <label>Số điện thoại<input name="phone" required type="tel"/>
          </label>
          <label>Địa chỉ cụ thể<textarea name="streetAddress" required></textarea>
          </label>
          <label><input type="checkbox" name="isDefault" value="true"> Mặc định</label>
          <div class="actions">
            <button class="primary">Lưu địa chỉ</button>
          </div>
        </form>
      </section>
    </main>
    <%@ include file="/pages/common/footer.jspf" %>
  </body>
</html>
