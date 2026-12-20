package sportshop.service.product;

import sportshop.dto.common.PageResponse;
import sportshop.dto.product.ProductCardResponse;
import sportshop.dto.product.ProductDetailResponse;
import sportshop.dto.product.ProductQuery;
import sportshop.dto.product.VariantResponse;

public class ProductService {

    public PageResponse<ProductCardResponse> listProducts(ProductQuery query) {
        // TODO: Lọc sản phẩm đang bán, sắp xếp và tính tổng trước khi phân trang.
        throw new UnsupportedOperationException("Chưa triển khai ProductService.listProducts");
    }

    public ProductDetailResponse getProductDetail(String productId) {
        // TODO: Lấy biến thể và ảnh, báo không tìm thấy nếu sản phẩm ngừng bán.
        throw new UnsupportedOperationException("Chưa triển khai ProductService.getProductDetail");
    }

    public VariantResponse getVariant(String variantId) {
        // TODO: Lấy giá hiện tại, trạng thái bán, ảnh và tồn kho từ InventoryService.
        throw new UnsupportedOperationException("Chưa triển khai ProductService.getVariant");
    }
}
