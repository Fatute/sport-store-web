<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width, initial-scale=1.0" name="viewport"/>
    <title>Tạo tài khoản — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/auth.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
  </head>
  <body>
    <div class="page-shell">
      <%@ include file="/pages/common/header.jspf" %>
      <main class="auth-main">
        <section aria-labelledby="register-title" class="auth-section--register">
          <form action="${ctx}/register" class="auth-card auth-card--register" id="register-form" method="post">
            <h1 class="auth-card__title" id="register-title">Tạo tài khoản</h1>

            <c:if test="${not empty error}">
              <p class="auth-error" role="alert" data-error-code="<c:out value='${errorCode}'/>">
                <c:out value="${error}"/>
              </p>
            </c:if>

            <label class="auth-field__label reg-label-name" for="reg-name">Họ và tên</label>
            <input autocomplete="name" class="auth-field__input reg-input-name" id="reg-name" name="fullName" placeholder="Nhập họ và tên của bạn" required type="text"/>
            <label class="auth-field__label reg-label-email" for="reg-email">Email</label>
            <input autocomplete="email" class="auth-field__input reg-input-email" id="reg-email" name="email" placeholder="ban@example.com" required type="email"/>
            <label class="phone-field">Số điện thoại<input type="tel" name="phoneNumber" required>
            </label>
            <label class="auth-field__label reg-label-pass" for="reg-password">Mật khẩu</label>
            <input autocomplete="new-password" class="auth-field__input reg-input-pass" id="reg-password" name="password" placeholder="Tạo mật khẩu" required type="password"/>
            <p class="reg-pass-hint">Tối thiểu 8 ký tự, gồm chữ và số.</p>
            <label class="auth-field__label reg-label-confirm" for="reg-confirm">Xác nhận mật khẩu</label>
            <input autocomplete="new-password" class="auth-field__input reg-input-confirm" id="reg-confirm" name="confirmPassword" placeholder="Nhập lại mật khẩu" required type="password"/>
            <input class="auth-checkbox reg-terms-check" id="reg-terms" name="terms" required type="checkbox"/>
            <label class="reg-terms-text1" for="reg-terms">Tôi đồng ý với Điều khoản sử dụng và</label>
            <span class="reg-terms-text2">Chính sách bảo mật của NEWSPORTS.</span>
            <button class="btn-primary auth-submit reg-submit" type="submit">Tạo tài khoản  →</button>
            <div class="reg-switch">
              <span class="login-switch__muted">Đã có tài khoản?</span>
              <a class="login-switch__link" href="${ctx}/login">Đăng nhập</a>
            </div>
          </form>
        </section>
      </main>
      <%@ include file="/pages/common/footer.jspf" %>
    </div>
  </body>
</html>
