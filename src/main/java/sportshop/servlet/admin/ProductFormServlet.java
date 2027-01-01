package sportshop.servlet.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.product.*;
import sportshop.service.product.AdminProductService;
import sportshop.service.product.CatalogService;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.util.*;

/** Dùng chung cho hai form quản trị. Chỉ hai lớp con đăng ký URL với Tomcat. */
abstract class ProductFormServlet extends HttpServlet {
    protected final AdminProductService adminProductService = new AdminProductService();
    private final CatalogService catalogService = new CatalogService();
    private static final String TOKEN = "productFormToken";

    // Khi thêm mới chưa có sản phẩm để nạp. Trang sửa ghi đè phương thức này.
    protected ProductDetailResponse loadProduct(HttpServletRequest req) {
        return null;
    }

    protected void prepareView(HttpServletRequest req) {
        // Trang thêm nạp thêm bảng sản phẩm bên cạnh form.
    }

    protected abstract ProductDetailResponse save(ProductDetailResponse current, ProductRequest input);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        if (session.getAttribute(TOKEN) == null) {
            session.setAttribute(TOKEN, UUID.randomUUID().toString());
        }
        ProductDetailResponse current;
        try {
            current = loadProduct(req);
        } catch (IllegalArgumentException e) {
            resp.sendError(400);
            return;
        } catch (NoSuchElementException e) {
            resp.sendError(404);
            return;
        }
        int rows = current == null ? 1 : Math.max(1, current.variants().size());
        showForm(req, resp, current, rows, null);
    }

    // Forward giữ các tham số vừa nhập khi thêm dòng biến thể hoặc sửa lỗi.
    private void showForm(HttpServletRequest req, HttpServletResponse resp,
                          ProductDetailResponse current, int rows, String error)
            throws ServletException, IOException {
        req.setAttribute("product", current);
        req.setAttribute("submitted", "POST".equals(req.getMethod()));
        req.setAttribute("variantCount", rows);
        req.setAttribute("categories", catalogService.listCategories());
        req.setAttribute("brands", catalogService.listBrands());
        req.setAttribute("error", error);
        req.setAttribute("thumbnail", thumbnail(current));
        prepareView(req);
        String view = current == null ? "product-add" : "product-edit";
        req.getRequestDispatcher("/pages/admin/" + view + ".jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || !(session.getAttribute(TOKEN) instanceof String token) // vua kiem tra vua khai bao bien token = session.getAttribute(TOKEN)
                || !token.equals(req.getParameter("csrf"))) {
            resp.sendError(403);
            return;
        }

        String action = req.getParameter("action");
        String[] skus = req.getParameterValues("variantSku");
        if (skus == null || !("save".equals(action) || "addVariant".equals(action))) {
            resp.sendError(400);
            return;
        }
        ProductDetailResponse current;
        try {
            current = loadProduct(req);
        } catch (IllegalArgumentException e) {
            resp.sendError(400);
            return;
        } catch (NoSuchElementException e) {
            resp.sendError(404);
            return;
        }

        // Nút thêm dòng chỉ dựng lại form, chưa ghi dữ liệu vào database.
        if ("addVariant".equals(action)) {
            showForm(req, resp, current, skus.length + 1, null);
            return;
        }

        ProductDetailResponse saved;
        try {
            String gender = required(req.getParameter("gender"), "Giới tính");
            if (!Set.of("MALE", "FEMALE", "UNISEX").contains(gender)) {
                throw new IllegalArgumentException("Giới tính không hợp lệ.");
            }
            List<VariantRequest> variants = readVariants(req, current, skus);
            ProductRequest input = new ProductRequest(
                    required(req.getParameter("productName"), "Tên sản phẩm"),
                    gender, price(req.getParameter("basePrice"), "Giá bán"),
                    required(req.getParameter("categoryId"), "Danh mục"),
                    required(req.getParameter("brandId"), "Thương hiệu"),
                    variants, readImages(req.getParameter("imageUrl"), current, variants));
            saved = save(current, input);
        } catch (IllegalArgumentException | IllegalStateException | NoSuchElementException e) {
            showForm(req, resp, current, skus.length, e.getMessage());
            return;
        }

        // AdminProductServlet đọc thông báo một lần sau khi chuyển hướng.
        String message = current == null ? "Đã thêm sản phẩm " : "Đã cập nhật sản phẩm ";
        session.setAttribute("productSuccess", message + saved.productName() + ".");
        resp.sendRedirect(req.getContextPath() + "/admin/products");
    }

    //Kiểm tra dữ liệu bắt buộc và loại bỏ khoảng trắng ở đầu, cuối chuỗi
    protected static String required(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " không được để trống.");
        }
        return value.trim();
    }

    private static BigDecimal price(String value, String label) {
        String text = required(value, label);
        if (!text.matches("[0-9]+([.][0-9]+)?")) {
            throw new IllegalArgumentException(label + " phải là số không âm.");
        }
        BigDecimal result = new BigDecimal(text);
        if (!Double.isFinite(result.doubleValue())) {
            throw new IllegalArgumentException(label + " quá lớn.");
        }
        return result;
    }

    private static List<VariantRequest> readVariants(HttpServletRequest req,
                                                     ProductDetailResponse current, String[] skus) {
        String[] ids = req.getParameterValues("variantId");
        String[] sizes = req.getParameterValues("variantSize");
        String[] colors = req.getParameterValues("variantColor");
        String[] prices = req.getParameterValues("variantPrice");
        for (String[] values : new String[][] {ids, sizes, colors, prices}) {
            if (values == null || values.length != skus.length) {
                throw new IllegalArgumentException("Thiếu dữ liệu biến thể. Hãy tải lại trang.");
            }
        }

        // Service có thể xóa biến thể bị bỏ sót. Chỉ lưu khi form chứa đủ mã hiện có.
        Set<String> remaining = new HashSet<>();
        if (current != null) {
            for (VariantResponse variant : current.variants()) {
                remaining.add(variant.variantId());
            }
        }
        List<VariantRequest> variants = new ArrayList<>();
        for (int i = 0; i < skus.length; i++) {
            String id = ids[i].isBlank() ? null : ids[i];
            if (id != null && !remaining.remove(id)) {
                throw new IllegalArgumentException("Mã biến thể sai hoặc trùng. Hãy tải lại trang.");
            }
            if (id == null && skus[i].isBlank() && sizes[i].isBlank()
                    && colors[i].isBlank() && prices[i].isBlank()) {
                continue;
            }
            String row = " ở dòng " + (i + 1);
            variants.add(new VariantRequest(id, required(skus[i], "SKU" + row),
                    required(sizes[i], "Size" + row), required(colors[i], "Màu" + row),
                    price(prices[i], "Giá" + row)));
        }
        if (!remaining.isEmpty()) {
            throw new IllegalArgumentException("Danh sách biến thể đã thay đổi. Hãy tải lại trang.");
        }
        return variants;
    }

    private static String thumbnail(ProductDetailResponse current) {
        if (current == null) return "";
        for (ProductImageResponse image : current.images()) {
            if (image.thumbnail()) {
                return Objects.requireNonNull(image.imageUrl());
            }
        }
        return "";
    }

    private static String findSku(String variantId, List<VariantRequest> variants) {
        for (VariantRequest variant : variants) {
            if (variantId.equals(variant.variantId())) {
                return Objects.requireNonNull(variant.sku());
            }
        }
        throw new IllegalArgumentException("Không tìm thấy biến thể của ảnh.");
    }

    private static List<ProductImageRequest> readImages(String value, ProductDetailResponse current,
                                                         List<VariantRequest> variants) {
        // null yêu cầu Service giữ nguyên toàn bộ ảnh cũ.
        if (value == null || value.isBlank() || value.trim().equals(thumbnail(current))) {
            return null;
        }
        String url = value.trim();
        URI uri;
        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Đường dẫn ảnh không hợp lệ.");
        }
        boolean local = url.startsWith("/") && !url.startsWith("//");
        boolean web = uri.getHost() != null && uri.getUserInfo() == null
                && ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()));
        if (!local && !web) {
            throw new IllegalArgumentException("Dùng URL HTTP(S) hoặc đường dẫn ảnh bắt đầu bằng /.");
        }

        // DAO thay cả danh sách ảnh. Giữ các ảnh phụ và liên kết ảnh biến thể theo SKU mới.
        List<ProductImageRequest> images = new ArrayList<>();
        images.add(new ProductImageRequest(null, url, true));
        if (current != null) {
            for (ProductImageResponse old : current.images()) {
                if (old.thumbnail() && old.variantId() == null) continue;
                String sku = null;
                if (old.variantId() != null) {
                    sku = findSku(old.variantId(), variants);
                }
                images.add(new ProductImageRequest(sku, old.imageUrl(), false));
            }
        }
        return images;
    }
}
