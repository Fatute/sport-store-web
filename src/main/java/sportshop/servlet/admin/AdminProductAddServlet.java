package sportshop.servlet.admin;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import sportshop.dto.product.ProductDetailResponse;
import sportshop.dto.product.ProductRequest;
import sportshop.dto.product.ProductQuery;

@WebServlet("/admin/product-add")
public class AdminProductAddServlet extends ProductFormServlet {
    private static final int PAGE_SIZE = 12;

    // Bảng bên trái chỉ hiển thị trang đầu của danh sách quản trị.
    @Override
    protected void prepareView(HttpServletRequest req) {
        ProductQuery query = new ProductQuery(null, null, null, null, null, null, 1, PAGE_SIZE);
        req.setAttribute("products", adminProductService.list(query).items());
    }

    @Override
    protected ProductDetailResponse save(ProductDetailResponse current, ProductRequest input) {
        // Service tự sinh mã và bật bán sản phẩm mới.
        return adminProductService.create(input);
    }
}
