const forgot = find('#forgot');
const message = find('[role=status]');
if (forgot) {
  let code;
  find('#send').onclick = () => {
    if (!forgot.elements.email.reportValidity()) return;
    code = '123456';
    message.textContent = 'Mã minh họa: ' + code;
  };
  forgot.onsubmit = event => {
    event.preventDefault();
    if (forgot.elements.otp.value === code) location.href = 'reset-password.html';
    else message.textContent = 'Hãy lấy mã và nhập đúng 6 chữ số.';
  };
} else {
  find('#reset').onsubmit = event => {
    event.preventDefault();
    const form = event.target;
    if (form.elements.password.value !== form.elements.repeat.value) {
      message.textContent = 'Mật khẩu xác nhận không khớp.';
      return;
    }
    form.reset();
    message.textContent = 'Đã kiểm tra biểu mẫu. Mật khẩu tài khoản chưa thay đổi.';
  };
}
