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
      <form action="${ctx}/forgot-password" class="panel stack recovery" id="forgot" method="post">
        <h2>Hướng dẫn khôi phục qua OTP</h2>
        <label>Email<input name="email" placeholder="ban@example.com" required type="email"/>
        </label>
        <button formnovalidate="" id="send" name="action" type="submit" value="send">Gửi mã OTP</button>
        <label>Mã OTP<input inputmode="numeric" maxlength="6" name="otp" pattern="[0-9]{6}" placeholder="Nhập mã OTP 6 chữ số" required/>
        </label>
        <button class="primary" name="action" value="verify">Xác nhận OTP →</button>
        <a href="${ctx}/login">← Quay lại đăng nhập</a>
        <small>Không còn truy cập được email? Liên hệ hello@pacesport.vn để được hỗ trợ.</small>
      </form>
    </main>
    <%@ include file="/pages/common/footer.jspf" %>
  </body>
</html>
