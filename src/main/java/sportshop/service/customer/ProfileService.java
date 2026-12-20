package sportshop.service.customer;

import java.util.List;
import sportshop.dto.auth.PreferencesResponse;
import sportshop.dto.auth.ProfileRequest;
import sportshop.dto.auth.ProfileResponse;

public class ProfileService {

    public ProfileResponse getProfile(String customerId) {
        // TODO: Lấy hồ sơ của khách đăng nhập.
        throw new UnsupportedOperationException("Chưa triển khai ProfileService.getProfile");
    }

    public ProfileResponse updateProfile(String customerId, ProfileRequest input) {
        // TODO: Chỉ cập nhật họ tên, số điện thoại và ngày sinh.
        throw new UnsupportedOperationException("Chưa triển khai ProfileService.updateProfile");
    }

    public PreferencesResponse getPreferences(String customerId) {
        // TODO: Đọc danh sách môn thể thao và thương hiệu trước khi đóng phiên JPA.
        throw new UnsupportedOperationException("Chưa triển khai ProfileService.getPreferences");
    }

    public PreferencesResponse updatePreferences(String customerId, List<String> sports, List<String> brands) {
        // TODO: Kiểm tra và lưu cả hai danh sách sở thích trong cùng giao dịch.
        throw new UnsupportedOperationException("Chưa triển khai ProfileService.updatePreferences");
    }
}
