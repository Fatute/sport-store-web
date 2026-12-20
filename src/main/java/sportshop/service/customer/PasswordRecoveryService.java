package sportshop.service.customer;



public class PasswordRecoveryService {

    public void request(String email) {
        // TODO: Khi có dịch vụ mail, gửi mã một lần có hạn và phản hồi giống nhau cho mọi email.
        throw new UnsupportedOperationException("Chưa triển khai PasswordRecoveryService.request");
    }

    public void reset(String token, String newPassword) {
        // TODO: Kiểm tra hạn, băm mật khẩu và vô hiệu hóa mã trong cùng giao dịch.
        throw new UnsupportedOperationException("Chưa triển khai PasswordRecoveryService.reset");
    }
}
