package sportshop.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

// Chỉ hiển thị giao diện. Khi viết Servlet nghiệp vụ, chuyển URL tương ứng sang Servlet đó.
@WebServlet({
        "/home", "/products", "/product-detail", "/login", "/register",
        "/forgot-password", "/reset-password", "/profile", "/preferences", "/addresses",
        "/cart", "/checkout", "/orders", "/order-detail", "/order-complete",
        "/admin/orders", "/admin/order-detail", "/admin/products",
        "/admin/product-add", "/admin/product-edit", "/admin/inventory", "/admin/revenue"
})
public class PageServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        if ("/orders".equals(path)) {
            path = "/order";
        }
        String view = "/pages" + path + ".jsp";
        request.setAttribute("previewPage", true);
        request.getRequestDispatcher(view).forward(request, response);
    }
}
