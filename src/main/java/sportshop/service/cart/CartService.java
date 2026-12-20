package sportshop.service.cart;

import jakarta.persistence.EntityManager;
import java.util.List;
import sportshop.dto.cart.CartResponse;
import sportshop.model.cart.CartItem;

public class CartService {

    public CartResponse getCart(String customerId) {
        // TODO: Đọc giỏ, tính tổng tiền và số lượng, trả danh sách rỗng nếu chưa có giỏ.
        throw new UnsupportedOperationException("Chưa triển khai CartService.getCart");
    }

    public CartResponse addToCart(String customerId, String variantId, int quantity) {
        // TODO: Tạo giỏ nếu cần, gộp biến thể và kiểm tra tồn sau khi cộng.
        throw new UnsupportedOperationException("Chưa triển khai CartService.addToCart");
    }

    public CartResponse updateQuantity(String customerId, String variantId, int quantity) {
        // TODO: Kiểm tra dòng thuộc giỏ, số lượng dương và không vượt tồn.
        throw new UnsupportedOperationException("Chưa triển khai CartService.updateQuantity");
    }

    public CartResponse removeFromCart(String customerId, String variantId) {
        // TODO: Chỉ xóa dòng thuộc giỏ khách đăng nhập rồi trả giỏ mới.
        throw new UnsupportedOperationException("Chưa triển khai CartService.removeFromCart");
    }

    public List<CartItem> loadSelected(EntityManager em, String customerId, List<String> ids) {
        // TODO: Khóa và đọc các dòng đã chọn theo thứ tự ID trong giao dịch của TV04.
        throw new UnsupportedOperationException("Chưa triển khai CartService.loadSelected");
    }

    public int removeSelected(EntityManager em, String customerId, List<String> ids) {
        // TODO: Trả số dòng thực xóa, không commit hoặc đóng phiên của TV04.
        throw new UnsupportedOperationException("Chưa triển khai CartService.removeSelected");
    }
}
