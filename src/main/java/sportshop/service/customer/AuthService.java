package sportshop.service.customer;

import sportshop.dto.auth.RegisterRequest;
import sportshop.dto.auth.UserResponse;

public class AuthService {

    public UserResponse register(RegisterRequest input) {
        // TODO: Chuẩn hóa email, kiểm tra trùng, băm mật khẩu và chỉ tạo tài khoản Customer.
        throw new UnsupportedOperationException("Chưa triển khai AuthService.register");
    }

    public UserResponse login(String email, String password) {
        // TODO: Kiểm tra mật khẩu, lấy vai trò từ tài khoản và dùng chung thông báo khi sai.
        throw new UnsupportedOperationException("Chưa triển khai AuthService.login");
    }

    public UserResponse getCurrentUser(String userId) {
        // TODO: Đọc tài khoản theo ID trong phiên và chỉ trả thông tin công khai.
        throw new UnsupportedOperationException("Chưa triển khai AuthService.getCurrentUser");
    }
}
