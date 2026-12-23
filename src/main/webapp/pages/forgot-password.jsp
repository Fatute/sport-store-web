<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width,initial-scale=1" name="viewport"/>
    <title>Quên mật khẩu — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/store.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
  </head>
  <body>
    <%@ include file="/pages/common/header.jspf" %>
    <p class="crumb">
    <a href="${ctx}/home">Trang chủ</a>
    /　Quên mật khẩu</p>
    <main>
      <div class="bar">
        <h1>Quên mật khẩu</h1>
      </div>
      <section class="panel stack recovery">
        <c:if test="${otpRequested}">
          <form action="${ctx}/forgot-password" class="stack" method="post">
            <input type="hidden" name="csrf" value="${sessionScope.recoveryToken}">
            <input type="hidden" name="action" value="verify">
            <label>Mã OTP<input autocomplete="one-time-code" inputmode="numeric" maxlength="6" name="otp" pattern="[0-9]{6}" placeholder="Nhập mã OTP 6 chữ số" required/></label>
            <small>Mã có hiệu lực 5 phút. Hoàn tất đặt lại mật khẩu trong cùng trình duyệt.</small>
            <button class="primary">Xác nhận OTP →</button>
          </form>
        </c:if>
        <form action="${ctx}/forgot-password" class="stack" method="post">
          <input type="hidden" name="csrf" value="${sessionScope.recoveryToken}">
          <input type="hidden" name="action" value="send">
          <label>Email<input name="email" autocomplete="email" maxlength="150" placeholder="ban@example.com" required type="email"/></label>
          <button>${otpRequested ? 'Gửi mã mới sau 60 giây' : 'Gửi mã OTP'}</button>
        </form>
        <a href="${ctx}/login">← Quay lại đăng nhập</a>
      </section>
    </main>
    <%@ include file="/pages/common/footer.jspf" %>
  </body>
</html>
