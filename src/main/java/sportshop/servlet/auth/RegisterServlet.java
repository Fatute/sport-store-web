package sportshop.servlet.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.auth.RegisterRequest;
import sportshop.dto.auth.UserResponse;
import sportshop.service.customer.AuthService;

import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/pages/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        String phoneNumber = req.getParameter("phoneNumber");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String terms = req.getParameter("terms");

        try {
            if (terms == null) {
                throw new IllegalArgumentException("Bạn cần đồng ý với điều khoản sử dụng");
            }

            if (password == null || !password.equals(confirmPassword)) {
                throw new IllegalArgumentException("Mật khẩu xác nhận không khớp");
            }

            RegisterRequest body =
                    new RegisterRequest(fullName, email, phoneNumber, password);

            UserResponse user = authService.register(body);

            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session = req.getSession(true);
            session.setAttribute("userId", user.userId());
            session.setAttribute("customerId", user.userId());
            session.setAttribute("role", user.role());

            // Sau khi đăng ký xong, dẫn sang trang chọn sở thích để cá nhân hóa trang chủ.
            resp.sendRedirect(req.getContextPath() + "/preferences");

        } catch (IllegalStateException e) {
            // Ví dụ: email đã được sử dụng.
            resp.setStatus(HttpServletResponse.SC_CONFLICT); // 409
            req.setAttribute("errorCode", "CONFLICT");
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/pages/register.jsp").forward(req, resp);

        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 400
            req.setAttribute("errorCode", "BAD_REQUEST");
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/pages/register.jsp").forward(req, resp);
        }
    }
}