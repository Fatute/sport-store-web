<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width,initial-scale=1" name="viewport"/>
    <title>Thông tin cá nhân — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/store.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
  </head>
  <body>
    <%@ include file="/pages/common/header.jspf" %>
    <p class="crumb">
    <a href="${ctx}/home">Trang chủ</a>
    /　Thông tin cá nhân</p>
    <main>
      <div class="bar">
        <h1>Thông tin cá nhân</h1>
      </div>
      <div class="account">
        <aside class="panel stack menu">
          <%@ include file="/pages/common/menu.jspf" %></aside>
        <form action="${ctx}/profile" class="panel stack" id="profile" method="post">
          <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>"/>
          <h2>Hồ sơ của tôi</h2>
          <p class="muted">Cập nhật thông tin liên hệ để nhận thông báo về đơn hàng.</p>
          <div class="grid">
            <label>Họ và tên<input maxlength="60" name="fullName" required value="<c:out value='${profileForm.fullName}'/>"/>
            </label>
            <label>Số điện thoại<input name="phoneNumber" placeholder="090 ••• 3456" type="tel" value="<c:out value='${profileForm.phoneNumber}'/>"/>
            </label>
            <label>Email<input name="email" readonly required type="email" value="<c:out value='${profile.email()}'/>"/>
            </label>
            <label>Ngày sinh<input name="dateOfBirth" type="date" value="<c:out value='${profileForm.dateOfBirth}'/>"/>
            </label>
          </div>
          <hr/>
          <div class="bar"><b>Mật khẩu　••••••••</b>
            <a class="btn" href="${ctx}/forgot-password">Đổi mật khẩu</a>
          </div>
          <hr/>
          <div class="actions">
            <a class="btn" href="${ctx}/home">Hủy</a>
            <button class="primary">Lưu thay đổi</button>
          </div>
        </form>
      </div>
    </main>
    <%@ include file="/pages/common/footer.jspf" %>
  </body>
</html>
