package sportshop.servlet.product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sportshop.dto.product.ProductCardResponse;
import sportshop.dto.product.ProductQuery;
import sportshop.service.product.ProductService;

import java.io.IOException;
import java.util.List;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    private final ProductService productService = new ProductService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ProductQuery query = new ProductQuery(null, null, null, null, null, null, 1, 12);
        List<ProductCardResponse> all = productService.listProducts(query).items();
        List<ProductCardResponse> featured = all.size() > 4 ? all.subList(0, 4) : all;

        req.setAttribute("bestsellers", featured);
        req.setAttribute("recommendations", featured);
        req.setAttribute("products", all);
        req.getRequestDispatcher("/pages/home.jsp").forward(req, resp);
    }
}
