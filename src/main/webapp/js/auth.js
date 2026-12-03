/* NEWSPORTS — Auth Interactions (Login & Register) */
(function (window) {
  'use strict';

  function initLogin() {
    var form = document.getElementById('login-form');
    if (!form) return;

    var emailInput = document.getElementById('login-email');
    var passInput = document.getElementById('login-password');
    var rememberCheck = document.getElementById('login-remember');
    var errorEl = document.getElementById('login-error');
    var forgotLink = document.getElementById('login-forgot');

    var savedEmail = window.localStorage.getItem('newsports_remember_email');
    if (savedEmail && emailInput) {
      emailInput.value = savedEmail;
      if (rememberCheck) rememberCheck.checked = true;
    }

    if (forgotLink) {
      forgotLink.addEventListener('click', function (e) {
        e.preventDefault();
        window.NewSports.showToast('Liên kết đặt lại mật khẩu đã được gửi đến email của bạn.');
      });
    }

    form.addEventListener('submit', function (e) {
      e.preventDefault();
      var email = emailInput.value.trim();
      var pass = passInput.value;

      if (!email || email.indexOf('@') === -1) {
        errorEl.textContent = 'Vui lòng nhập địa chỉ email hợp lệ.';
        errorEl.classList.add('is-visible');
        emailInput.focus();
        return;
      }
      if (!pass) {
        errorEl.textContent = 'Vui lòng nhập mật khẩu của bạn.';
        errorEl.classList.add('is-visible');
        passInput.focus();
        return;
      }

      errorEl.classList.remove('is-visible');
      if (rememberCheck && rememberCheck.checked) {
        window.localStorage.setItem('newsports_remember_email', email);
      } else {
        window.localStorage.removeItem('newsports_remember_email');
      }

      var isAdmin = email.toLowerCase().indexOf('admin') !== -1;
      var displayName = isAdmin ? 'Admin' : email.split('@')[0];
      window.NewSports.saveUser({ name: displayName, email: email, isAdmin: isAdmin });
      window.NewSports.showToast('Đăng nhập thành công!');

      setTimeout(function () {
        window.location.href = isAdmin ? 'admin/inventory.html' : 'home.html';
      }, 450);
    });
  }

  function initRegister() {
    var form = document.getElementById('register-form');
    if (!form) return;

    var nameInput = document.getElementById('reg-name');
    var emailInput = document.getElementById('reg-email');
    var passInput = document.getElementById('reg-password');
    var confirmInput = document.getElementById('reg-confirm');
    var termsCheck = document.getElementById('reg-terms');
    var errorEl = document.getElementById('reg-error');

    form.addEventListener('submit', function (e) {
      e.preventDefault();
      var fullName = nameInput.value.trim();
      var email = emailInput.value.trim();
      var pass = passInput.value;
      var confirm = confirmInput.value;

      if (!fullName) {
        errorEl.textContent = 'Vui lòng nhập họ và tên của bạn.';
        errorEl.classList.add('is-visible');
        nameInput.focus();
        return;
      }
      if (!email || email.indexOf('@') === -1) {
        errorEl.textContent = 'Vui lòng nhập email hợp lệ.';
        errorEl.classList.add('is-visible');
        emailInput.focus();
        return;
      }
      if (pass.length < 8 || !/[a-zA-Z]/.test(pass) || !/[0-9]/.test(pass)) {
        errorEl.textContent = 'Mật khẩu cần tối thiểu 8 ký tự, gồm cả chữ và số.';
        errorEl.classList.add('is-visible');
        passInput.focus();
        return;
      }
      if (pass !== confirm) {
        errorEl.textContent = 'Xác nhận mật khẩu chưa khớp.';
        errorEl.classList.add('is-visible');
        confirmInput.focus();
        return;
      }
      if (!termsCheck.checked) {
        errorEl.textContent = 'Vui lòng đồng ý với Điều khoản và Chính sách bảo mật.';
        errorEl.classList.add('is-visible');
        return;
      }

      errorEl.classList.remove('is-visible');
      window.NewSports.saveUser({ name: fullName, email: email, isAdmin: false });
      window.NewSports.showToast('Tạo tài khoản thành công! Tiếp tục chọn sở thích.');

      setTimeout(function () {
        window.location.href = 'preferences.html';
      }, 450);
    });
  }

  document.addEventListener('DOMContentLoaded', function () {
    initLogin();
    initRegister();
  });
})(window);
