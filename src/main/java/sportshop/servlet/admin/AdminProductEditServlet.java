package sportshop.servlet.admin;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import sportshop.dto.product.ProductDetailResponse;
import sportshop.dto.product.ProductRequest;

@WebServlet("/admin/product-edit")
public class AdminProductEditServlet extends ProductFormServlet {
    @Override
    protected ProductDetailResponse loadProduct(HttpServletRequest req) {
        return adminProductService.get(required(req.getParameter("productId"), "Mã sản phẩm"));
    }

    @Override
    protected ProductDetailResponse save(ProductDetailResponse current, ProductRequest input) {
        // Trạng thái bán được quản lý riêng ở trang danh sách.
        return adminProductService.update(current.productId(), input);
    }
}
