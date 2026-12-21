<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width, initial-scale=1.0" name="viewport"/>
    <title>Đăng nhập — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/auth.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
  </head>
  <body>
    <div class="page-shell">
      <%@ include file="/pages/common/header.jspf" %>
      <main class="auth-main">
        <section aria-labelledby="login-title" class="auth-section--login">
          <form action="${ctx}/login" class="auth-card auth-card--login" id="login-form" method="post">
            <h1 class="auth-card__title" id="login-title">Đăng nhập</h1>
            <label class="auth-field__label login-label-email" for="login-email">Email</label>
            <input autocomplete="email" class="auth-field__input login-input-email" id="login-email" name="email" placeholder="ban@example.com" required type="email"/>
            <label class="auth-field__label login-label-pass" for="login-password">Mật khẩu</label>
            <input autocomplete="current-password" class="auth-field__input login-input-pass" id="login-password" name="password" placeholder="Nhập mật khẩu của bạn" required type="password"/>
            <label class="login-remember-wrap" for="login-remember">
            <input class="auth-checkbox" id="login-remember" name="remember" type="checkbox"/>
            <span>Ghi nhớ đăng nhập</span>
            </label>
            <a class="login-forgot" href="${ctx}/forgot-password" id="login-forgot">Quên mật khẩu?</a>
            <c:if test="${not empty error}">
              <p class="auth-error" role="alert">
                <c:out value="${error}"/>
              </p>
            </c:if>
            <button class="btn-primary auth-submit login-submit" type="submit">Đăng nhập  →</button>
          </form>
          <div class="login-switch">
            <span class="login-switch__muted">Chưa có tài khoản?</span>
            <a class="login-switch__link" href="${ctx}/register">Đăng ký</a>
          </div>
        </section>
      </main>
      <%@ include file="/pages/common/footer.jspf" %>
    </div>
  </body>
</html>
