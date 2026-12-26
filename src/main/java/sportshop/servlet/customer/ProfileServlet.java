package sportshop.servlet.customer;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.auth.ProfileRequest;
import sportshop.dto.auth.ProfileResponse;
import sportshop.service.customer.ProfileService;
import sportshop.util.CsrfToken;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private final ProfileService profiles = new ProfileService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String customerId = getCustomerId(request, response);
        if (customerId == null) return;

        ProfileResponse profile = profiles.getProfile(customerId);
        HttpSession session = request.getSession(false);
        if (Boolean.TRUE.equals(session.getAttribute("profileSaved"))) {
            session.removeAttribute("profileSaved");
            request.setAttribute("success", "Đã lưu thông tin cá nhân.");
        }
        showProfile(request, response, profile, Map.of(
                "fullName", profile.fullName() == null ? "" : profile.fullName(),
                "phoneNumber", profile.phoneNumber() == null ? "" : profile.phoneNumber(),
                "dateOfBirth", profile.dateOfBirth() == null ? "" : profile.dateOfBirth().toString()));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String customerId = getCustomerId(request, response);
        if (customerId == null) return;
        if (!CsrfToken.isValid(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String fullName = value(request, "fullName");
        String phoneNumber = value(request, "phoneNumber");
        String dateOfBirth = value(request, "dateOfBirth");
        Map<String, String> form = Map.of("fullName", fullName,
                "phoneNumber", phoneNumber, "dateOfBirth", dateOfBirth);
        try {
            if (fullName.isBlank() || fullName.length() > 60) {
                throw new IllegalArgumentException("Họ tên phải có từ 1 đến 60 ký tự.");
            }
            LocalDate birthDate = dateOfBirth.isEmpty() ? null : LocalDate.parse(dateOfBirth);
            if (birthDate != null && birthDate.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("Ngày sinh không được ở tương lai.");
            }
            profiles.updateProfile(customerId, new ProfileRequest(fullName, phoneNumber, birthDate));
            request.getSession(false).setAttribute("profileSaved", true);
            response.sendRedirect(request.getContextPath() + "/profile");
        } catch (DateTimeParseException e) {
            request.setAttribute("error", "Ngày sinh không hợp lệ.");
            showProfile(request, response, profiles.getProfile(customerId), form);
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            showProfile(request, response, profiles.getProfile(customerId), form);
        }
    }

    private void showProfile(HttpServletRequest request, HttpServletResponse response,
                             ProfileResponse profile, Map<String, String> form)
            throws ServletException, IOException {
        request.setAttribute("profile", profile);
        request.setAttribute("profileForm", form);
        request.setAttribute("csrfToken", CsrfToken.getOrCreate(request.getSession(false)));
        request.getRequestDispatcher("/pages/profile.jsp").forward(request, response);
    }

    private String getCustomerId(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("customerId") instanceof String id && !id.isBlank()) {
            return id;
        }
        response.sendRedirect(request.getContextPath() + "/login");
        return null;
    }

    private String value(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }
}
