package sportshop.servlet.auth;

import jakarta.mail.MessagingException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import sportshop.dto.auth.ResetPasswordRequest;
import sportshop.service.customer.PasswordRecoveryService;
import sportshop.service.customer.PasswordRecoveryService.Recovery;

import java.io.IOException;
import java.util.UUID;

@WebServlet({"/forgot-password", "/reset-password"})
public class PasswordRecoveryServlet extends HttpServlet {
    private final PasswordRecoveryService service = new PasswordRecoveryService();

    private void showForgot(HttpServletRequest req, HttpServletResponse resp, Recovery recovery)
            throws ServletException, IOException {
        req.setAttribute("otpRequested", recovery.waitingForOtp());
        req.getRequestDispatcher("/pages/forgot-password.jsp").forward(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setHeader("Cache-Control", "no-store");
        HttpSession session = req.getSession();
        Recovery recovery = (Recovery) session.getAttribute("passwordRecovery");
        if (recovery == null) {
            recovery = new Recovery();
            session.setAttribute("passwordRecovery", recovery);
            session.setAttribute("recoveryToken", UUID.randomUUID().toString());
        }
        if ("/reset-password".equals(req.getServletPath())) {
            if (!recovery.canReset()) {
                resp.sendRedirect(req.getContextPath() + "/forgot-password");
                return;
            }
            req.getRequestDispatcher("/WEB-INF/reset-password.jsp").forward(req, resp);
        } else {
            showForgot(req, resp, recovery);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        HttpSession session = req.getSession(false);
        Recovery recovery = session == null ? null : (Recovery) session.getAttribute("passwordRecovery");
        if (recovery == null) {
            resp.sendRedirect(req.getContextPath() + "/forgot-password");
            return;
        }
        // Xử lý lần lượt các lần gửi từ cùng một phiên, kể cả khi mở hai tab.
        synchronized (recovery) {
            String token = (String) session.getAttribute("recoveryToken");
            if (token == null || !token.equals(req.getParameter("csrf"))) {
                resp.sendError(403);
                return;
            }
            if ("/reset-password".equals(req.getServletPath())) {
                reset(req, resp, recovery);
                return;
            }
            try {
                String action = req.getParameter("action");
                if ("send".equals(action)) {
                    try {
                        service.sendEmailChangePassword(recovery, req.getParameter("email"));
                    } catch (MessagingException e) {
                        log("Không gửi được OTP qua SMTP", e);
                    }
                    req.setAttribute("success", "Nếu email đã đăng ký, hãy kiểm tra hộp thư để lấy mã OTP.");
                } else if ("verify".equals(action)) {
                    service.verifyOTP(recovery, req.getParameter("otp"));
                    req.changeSessionId();
                    session.setAttribute("recoveryToken", UUID.randomUUID().toString());
                    resp.sendRedirect(req.getContextPath() + "/reset-password");
                    return;
                } else {
                    resp.sendError(400);
                    return;
                }
            } catch (IllegalArgumentException e) {
                req.setAttribute("error", e.getMessage());
            }
            showForgot(req, resp, recovery);
        }
    }

    private void reset(HttpServletRequest req, HttpServletResponse resp, Recovery recovery)
            throws ServletException, IOException {
        if (!recovery.canReset()) {
            resp.sendRedirect(req.getContextPath() + "/forgot-password");
            return;
        }
        ResetPasswordRequest input = new ResetPasswordRequest(
                req.getParameter("newPassword"), req.getParameter("repeat"));
        try {
            service.resetPassword(recovery, input);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            if (recovery.canReset()) {
                req.getRequestDispatcher("/WEB-INF/reset-password.jsp").forward(req, resp);
            } else {
                showForgot(req, resp, recovery);
            }
            return;
        }
        req.getSession(false).invalidate();
        req.getSession(true).setAttribute("passwordReset", true);
        resp.sendRedirect(req.getContextPath() + "/login");
    }
}
