<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width,initial-scale=1" name="viewport"/>
    <title>Đặt lại mật khẩu — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/store.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
  </head>
  <body>
    <%@ include file="/pages/common/header.jspf" %>
    <p class="crumb">
    <a href="${ctx}/home">Trang chủ</a>
    /　Đặt lại mật khẩu</p>
    <main>
      <div class="bar">
        <h1>Đặt lại mật khẩu</h1>
      </div>
      <form action="${ctx}/reset-password" class="panel stack recovery" id="reset" method="post">
        <input type="hidden" name="csrf" value="${sessionScope.recoveryToken}">
        <label>Mật khẩu mới<input autocomplete="new-password" minlength="12" maxlength="128" name="newPassword" required type="password"/>
        </label>
        <small>Dùng từ 12 đến 128 ký tự và không trùng mật khẩu cũ.</small>
        <label>Xác nhận mật khẩu mới<input autocomplete="new-password" name="repeat" required type="password"/>
        </label>
        <button class="primary">Lưu mật khẩu mới →</button>
        <a href="${ctx}/forgot-password">← Quay lại xác thực OTP</a>
        <a href="${ctx}/login">Đăng nhập</a>
      </form>
    </main>
    <%@ include file="/pages/common/footer.jspf" %>
  </body>
</html>
