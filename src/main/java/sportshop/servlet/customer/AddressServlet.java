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

        String action = request.getParameter("action");
        String addressId = request.getParameter("addressId");

        // Chuyển từ checkout sang trang địa chỉ
        if ("openFromCheckout".equals(action)) {
            HttpSession session = request.getSession();

            session.setAttribute("draftItems",
                    request.getParameterValues("selectedVariantIds"));
            session.setAttribute("draftNote",
                    request.getParameter("note"));
            session.setAttribute("draftCoupon",
                    request.getParameter("couponCode"));
            session.setAttribute("draftPayment",
                    request.getParameter("paymentMethod"));

            response.sendRedirect(
                    request.getContextPath() + "/addresses?from=checkout");
            return;
        }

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