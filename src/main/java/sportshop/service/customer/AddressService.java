package sportshop.service.customer;

import java.util.List;
import sportshop.dto.auth.AddressRequest;
import sportshop.dto.auth.AddressResponse;

public class AddressService {

    public List<AddressResponse> list(String customerId) {
        // TODO: Chỉ lấy địa chỉ thuộc khách đăng nhập.
        throw new UnsupportedOperationException("Chưa triển khai AddressService.list");
    }

    public AddressResponse save(String customerId, String addressId, AddressRequest input) {
        // TODO: Tạo ID khi thêm mới, kiểm tra chủ sở hữu khi sửa và xác thực địa chỉ.
        throw new UnsupportedOperationException("Chưa triển khai AddressService.save");
    }

    public AddressResponse setDefault(String customerId, String addressId) {
        // TODO: Kiểm tra quyền sở hữu và đảm bảo tối đa một địa chỉ mặc định.
        throw new UnsupportedOperationException("Chưa triển khai AddressService.setDefault");
    }

    public void delete(String customerId, String addressId) {
        // TODO: Chặn xóa địa chỉ của người khác hoặc đang được đơn hàng sử dụng.
        throw new UnsupportedOperationException("Chưa triển khai AddressService.delete");
    }
}
