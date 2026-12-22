package sportshop.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter("/admin/*")
public class AdminFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        Object userId = session == null ? null : session.getAttribute("userId");

        if (!(userId instanceof String id) || id.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        Object role = session.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN); // 403
            resp.setContentType("text/plain;charset=UTF-8");
            resp.getWriter().write("Bạn không có quyền truy cập chức năng quản trị.");
            return;
        }

        chain.doFilter(request, response);
    }
}