package sportshop.servlet.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.auth.UserResponse;
import sportshop.service.customer.AuthService;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);

        if (session != null && Boolean.TRUE.equals(session.getAttribute("passwordReset"))) {
            session.removeAttribute("passwordReset");
            req.setAttribute("success", "Đặt lại mật khẩu thành công. Hãy đăng nhập bằng mật khẩu mới.");
        }

        req.getRequestDispatcher("/pages/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String email = req.getParameter("email");
        String password = req.getParameter("password");

        try {
            UserResponse user = authService.login(email, password);

            // Hủy session cũ sau khi xác thực thành công.
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session = req.getSession(true);
            session.setAttribute("userId", user.userId());
            session.setAttribute("role", user.role());

            if ("CUSTOMER".equals(user.role())) {
                session.setAttribute("customerId", user.userId());
            }

            if ("ADMIN".equals(user.role())) {
                resp.sendRedirect(req.getContextPath() + "/admin/products");
            } else {
                resp.sendRedirect(req.getContextPath() + "/home");
            }

        } catch (SecurityException e) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            req.setAttribute("errorCode", "UNAUTHORIZED");
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/pages/login.jsp").forward(req, resp);
        }
    }
}