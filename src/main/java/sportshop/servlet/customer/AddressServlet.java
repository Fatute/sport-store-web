package sportshop.servlet.customer;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import sportshop.dto.auth.AddressRequest;
import sportshop.dto.auth.AddressResponse;
import sportshop.service.customer.AddressService;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@WebServlet("/addresses")
public class AddressServlet extends HttpServlet {

    private final AddressService service = new AddressService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String customerId = getCustomerId(request, response);
        if (customerId == null) return;

        showPage(request, response, customerId, null);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String customerId = getCustomerId(request, response);
        if (customerId == null) return;

        HttpSession session = request.getSession(false);
        String token = (String) session.getAttribute("addressCsrf");
        if (token == null || !token.equals(request.getParameter("csrf"))) {
            response.sendError(403);
            return;
        }
        session.removeAttribute("addressCsrf");

        String action = request.getParameter("action");
        String addressId = request.getParameter("addressId");

        try {
            // Xóa địa chỉ
            if ("delete".equals(action)) {
                service.delete(customerId, addressId);
            }

            // Đặt mặc định
            else if ("default".equals(action)) {
                service.setDefault(customerId, addressId);
            }

            // Thêm hoặc sửa địa chỉ
            else if ("save".equals(action)) {

                AddressRequest input = new AddressRequest(
                        request.getParameter("recipientName"),
                        request.getParameter("phone"),
                        request.getParameter("streetAddress"),
                        request.getParameter("city"),
                        "true".equals(request.getParameter("isDefault"))
                );

                AddressResponse saved =
                        service.save(customerId, addressId, input);

                if ("checkout".equals(request.getParameter("from"))) {
                    String id = URLEncoder.encode(
                            saved.addressId(), StandardCharsets.UTF_8);

                    response.sendRedirect(
                            request.getContextPath()
                                    + "/checkout?resume=1&addressId=" + id);
                    return;
                }
            }

            else {
                response.sendError(400);
                return;
            }

            String page = request.getContextPath() + "/addresses";

            if ("checkout".equals(request.getParameter("from"))) {
                page += "?from=checkout";
            }

            response.sendRedirect(page);

        } catch (SecurityException e) {
            response.sendError(403);
        } catch (IllegalArgumentException | IllegalStateException e) {
            request.setAttribute("error", e.getMessage());

            AddressResponse form = null;

            if ("save".equals(action)) {
                form = new AddressResponse(
                        addressId,
                        request.getParameter("recipientName"),
                        request.getParameter("phone"),
                        request.getParameter("streetAddress"),
                        request.getParameter("city"),
                        "true".equals(request.getParameter("isDefault"))
                );
            }

            showPage(request, response, customerId, form);
        }
    }

    private void showPage(HttpServletRequest request,
                          HttpServletResponse response,
                          String customerId,
                          AddressResponse form)
            throws ServletException, IOException {

        List<AddressResponse> addresses = service.list(customerId);

        // Lấy địa chỉ cần sửa
        String editId = request.getParameter("editId");

        if (form == null && editId != null) {
            for (AddressResponse a : addresses) {
                if (editId.equals(a.addressId())) {
                    form = a;
                    break;
                }
            }

            if (form == null) {
                request.setAttribute("error", "Không tìm thấy địa chỉ");
            }
        }

        // Form trống khi thêm mới
        if (form == null) {
            form = new AddressResponse("", "", "", "", "", false);
        }

        request.getSession().setAttribute("addressCsrf", UUID.randomUUID().toString());
        request.setAttribute("addresses", addresses);
        request.setAttribute("addressForm", form);

        request.getRequestDispatcher("/pages/addresses.jsp")
                .forward(request, response);
    }

    private String getCustomerId(HttpServletRequest request,
                                 HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return null;
        }

        return (String) session.getAttribute("customerId");
    }
}
