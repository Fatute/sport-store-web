package sportshop.service.product;

import sportshop.dto.common.PageResponse;
import sportshop.dto.product.ProductDetailResponse;
import sportshop.dto.product.ProductQuery;
import sportshop.dto.product.ProductRequest;

public class AdminProductService {

    public PageResponse<ProductDetailResponse> list(ProductQuery query) {
        // TODO: Lọc và phân trang cả sản phẩm ẩn.
        throw new UnsupportedOperationException("Chưa triển khai AdminProductService.list");
    }

    public ProductDetailResponse get(String productId) {
        // TODO: Lấy đầy đủ sản phẩm, biến thể và ảnh, kể cả khi ngừng bán.
        throw new UnsupportedOperationException("Chưa triển khai AdminProductService.get");
    }

    public ProductDetailResponse create(ProductRequest input) {
        // TODO: Kiểm tra giá, SKU, màu, size và ảnh rồi lưu trong cùng giao dịch.
        throw new UnsupportedOperationException("Chưa triển khai AdminProductService.create");
    }

    public ProductDetailResponse update(String productId, ProductRequest input) {
        // TODO: Cập nhật sản phẩm, biến thể và ảnh, giữ các biến thể có lịch sử.
        throw new UnsupportedOperationException("Chưa triển khai AdminProductService.update");
    }

    public ProductDetailResponse setActive(String productId, boolean active) {
        // TODO: Đổi trạng thái bán và trả chi tiết sau khi lưu.
        throw new UnsupportedOperationException("Chưa triển khai AdminProductService.setActive");
    }
}
