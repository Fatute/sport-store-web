package sportshop.service.admin;

import sportshop.dao.admin.InventoryLogDAO;
import sportshop.dao.product.ProductVariantDAO;
import sportshop.model.order.OrderItem;
import sportshop.dto.admin.InventoryLogResponse;
import sportshop.dto.admin.StockAdjustmentRequest;
import sportshop.dto.admin.StockResponse;
import sportshop.model.admin.Admin;
import sportshop.model.admin.InventoryLog;
import sportshop.model.product.ProductVariant;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Locale;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * Service xử lý nghiệp vụ quản lý kho và nhật ký nhập/xuất với DTO pattern
 */
public class InventoryService {

    public static final int DEFAULT_THRESHOLD = 5;
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    // ========== LẤY TỒN KHO HIỆN TẠI ==========
    /**
     * Đọc số lượng tồn kho hiện tại của 1 biến thể (dùng cho TV02, TV03)
     * @param variantId ID biến thể sản phẩm
     * @return Số lượng tồn kho (trả về 0 nếu chưa có log)
     */
    public long getStock(String variantId) {
        if (variantId == null || variantId.isBlank()) {
            return 0L;
        }
        return InventoryLogDAO.getTotalQuantityChange(variantId);
    }

    // ========== DANH SÁCH TỒN KHO ==========
    /**
     * Lấy danh sách tồn kho của toàn bộ biến thể, hỗ trợ lọc theo từ khóa và trạng thái
     * @param keyword Từ khóa tìm kiếm (variantId, sku, productName)
     * @param status Trạng thái lọc (ALL, IN_STOCK, LOW, OUT_OF_STOCK)
     * @param threshold Ngưỡng cảnh báo sắp hết hàng
     * @return Danh sách StockResponse
     */
    public List<StockResponse> listStock(String keyword, String status, int threshold) {
        List<ProductVariant> variants = InventoryLogDAO.findAllVariantsWithProduct();
        Map<String, Long> stockMap = InventoryLogDAO.getAllStockMap();

        List<StockResponse> rows = new ArrayList<>();
        for (ProductVariant variant : variants) {
            long stock = stockMap.getOrDefault(variant.getVariantId(), 0L);
            rows.add(convertToStockResponse(variant, stock, resolveStockStatus(stock, threshold)));
        }
        return filterStock(rows, keyword, status);
    }

    private List<StockResponse> filterStock(List<StockResponse> rows, String keyword, String status) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        String filter = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
        List<StockResponse> result = new ArrayList<>();
        for (StockResponse item : rows) {
            boolean matchesStatus = filter.isEmpty() || "ALL".equals(filter) || filter.equals(item.status());
            if (!matchesStatus) {
                continue;
            }
            if (key.isEmpty() || item.variantId().toLowerCase(Locale.ROOT).contains(key)
                    || (item.sku() != null && item.sku().toLowerCase(Locale.ROOT).contains(key))
                    || (item.productName() != null && item.productName().toLowerCase(Locale.ROOT).contains(key))) {
                result.add(item);
            }
        }
        return List.copyOf(result);
    }

    public record InventoryReport(List<StockResponse> variants, List<StockResponse> stocks,
            Map<String, Long> imported, Map<String, Long> sold,
            long totalStock, long totalImported, long totalExported, long lowStockCount) {}

    public InventoryReport getInventoryReport(LocalDate from, LocalDate to, String keyword, String status) {
        if (from == null || to == null || from.isAfter(to)) {
            throw new IllegalArgumentException("Khoảng ngày không hợp lệ");
        }
        Date start = Date.from(from.atStartOfDay(VN_ZONE).toInstant());
        Date end = Date.from(to.plusDays(1).atStartOfDay(VN_ZONE).toInstant());
        List<StockResponse> all = listStock(null, null, DEFAULT_THRESHOLD);
        Map<String, Long> imported = InventoryLogDAO.getImportedQuantityMap(start, end);
        Map<String, Long> sold = InventoryLogDAO.getSoldQuantityMap(start, end);

        // Bộ lọc chỉ áp dụng cho bảng. Các chỉ số bên trên luôn tính cho toàn kho.
        long totalStock = 0;
        long lowStockCount = 0;
        for (StockResponse item : all) {
            totalStock += item.stock();
            if (item.stock() <= DEFAULT_THRESHOLD) {
                lowStockCount++;
            }
        }

        long totalImported = 0;
        for (long quantity : imported.values()) {
            totalImported += quantity;
        }
        long totalExported = 0;
        for (long quantity : sold.values()) {
            totalExported += quantity;
        }

        return new InventoryReport(all, filterStock(all, keyword, status), imported, sold,
                totalStock, totalImported, totalExported, lowStockCount);
    }

    // ========== NHẬP / XUẤT KHO THỦ CÔNG ==========
    /**
     * Điều chỉnh tồn kho thủ công bởi Admin (IMPORT hoặc EXPORT)
     * @param adminId ID của admin thực hiện
     * @param input DTO chứa variantId, action, quantity, note
     * @return StockResponse sau khi cập nhật
     */
    public StockResponse adjustStock(String adminId, StockAdjustmentRequest input) {
        if (input == null || input.variantId() == null || input.variantId().isBlank()) {
            throw new IllegalArgumentException("BAD_REQUEST: Thiếu variantId");
        }
        if (input.quantity() <= 0) {
            throw new IllegalArgumentException("BAD_REQUEST: Số lượng phải là số nguyên dương");
        }
        String action = (input.action() == null) ? "" : input.action().trim().toUpperCase();
        if (!"IMPORT".equals(action) && !"EXPORT".equals(action)) {
            throw new IllegalArgumentException("BAD_REQUEST: action phải là IMPORT hoặc EXPORT");
        }

        if (adminId == null || adminId.isBlank()) {
            throw new IllegalArgumentException("BAD_REQUEST: Thiếu mã admin");
        }
        int delta = "IMPORT".equals(action) ? input.quantity() : -input.quantity();
        String note = input.note() == null ? "" : input.note().trim();
        InventoryLog log = buildLog(null, input.variantId(), action, delta, note);
        ProductVariant variant = ProductVariantDAO.findDetailById(input.variantId());
        if (variant == null) throw new StockException("Không tìm thấy biến thể", false);
        try {
            long stock = InventoryLogDAO.adjustStock(adminId, log);
            return convertToStockResponse(variant, stock, resolveStockStatus(stock, DEFAULT_THRESHOLD));
        } catch (InventoryLogDAO.OutOfStockException e) {
            throw new StockException("Số lượng xuất vượt tồn kho.", true);
        } catch (InventoryLogDAO.NotFoundException e) {
            throw new StockException("Không tìm thấy biến thể hoặc quản trị viên.", false);
        }
    }

    public static class StockException extends IllegalStateException {
        private final boolean outOfStock;

        public StockException(String message, boolean outOfStock) {
            super(message);
            this.outOfStock = outOfStock;
        }

        public boolean outOfStock() {
            return outOfStock;
        }
    }

    // Sắp xếp theo mã biến thể để đặt và hủy đơn khóa kho theo cùng thứ tự.
    public List<InventoryLog> buildOrderLogs(String orderId, List<OrderItem> items, boolean restore) {
        Map<String, Integer> quantities = new TreeMap<>();
        for (OrderItem item : items) {
            String variantId = item.getVariantId();
            int previousQuantity = quantities.getOrDefault(variantId, 0);
            // Gộp các dòng cùng biến thể, vẫn kiểm tra tràn số khi cộng.
            int totalQuantity = Math.addExact(previousQuantity, item.getQuantity());
            quantities.put(variantId, totalQuantity);
        }
        List<InventoryLog> logs = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            String variantId = entry.getKey();
            int quantity = entry.getValue();
            if (restore) {
                logs.add(buildOrderRestoreLog(orderId, variantId, quantity));
            } else {
                logs.add(buildOrderExportLog(orderId, variantId, quantity));
            }
        }
        return logs;
    }

    private void validateOrderStock(String orderId, String variantId, int quantity) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Thiếu mã đơn hàng");
        }
        if (variantId == null || variantId.isBlank()) {
            throw new IllegalArgumentException("Thiếu mã biến thể");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0");
        }
    }

    public InventoryLog buildOrderExportLog(String orderId, String variantId, int quantity) {
        validateOrderStock(orderId, variantId, quantity);
        return buildLog(null, variantId, "EXPORT", -quantity, "ORDER:" + orderId);
    }

    public InventoryLog buildOrderRestoreLog(String orderId, String variantId, int quantity) {
        validateOrderStock(orderId, variantId, quantity);
        return buildLog(null, variantId, "IMPORT", quantity, "CANCEL_ORDER:" + orderId);
    }

    // ========== LỊCH SỬ NHẬP / XUẤT KHO ==========
    /**
     * Lấy danh sách lịch sử kho có lọc và phân trang (mới nhất lên đầu)
     * @param variantId Lọc theo variantId (null/rỗng nếu lấy tất cả)
     * @param action Lọc theo loại hành động IMPORT/EXPORT (null/rỗng nếu lấy tất cả)
     * @param page Trang hiện tại (bắt đầu từ 1)
     * @param size Số bản ghi mỗi trang
     * @return Danh sách InventoryLogResponse
     */
    public List<InventoryLogResponse> listLogs(String variantId, String action, int page, int size) {
        if (page < 1 || size < 1) throw new IllegalArgumentException("Trang và kích thước phải dương");
        List<InventoryLog> logs = InventoryLogDAO.findLogs(variantId, action, page, size);
        List<InventoryLogResponse> result = new ArrayList<>();
        for (InventoryLog log : logs) {
            result.add(convertToLogResponse(log));
        }
        return result;
    }

    // ========== HELPER METHODS ==========

    private InventoryLog buildLog(Admin admin, String variantId, String actionType, int quantityChange, String note) {
        InventoryLog log = new InventoryLog();
        log.setLogId(UUID.randomUUID().toString());
        log.setAdmin(admin);
        log.setVariantId(variantId);
        log.setActionType(actionType);
        log.setQuantityChange(quantityChange);
        log.setNote(note);
        log.setCreatedAt(new java.util.Date());
        return log;
    }

    private StockResponse convertToStockResponse(ProductVariant variant, long stock, String stockStatus) {
        String productName = (variant.getProduct() != null) ? variant.getProduct().getProductName() : "";
        return new StockResponse(
                variant.getVariantId(),
                variant.getSku(),
                productName,
                variant.getSize(),
                variant.getColor(),
                stock,
                stockStatus
        );
    }

    private InventoryLogResponse convertToLogResponse(InventoryLog log) {
        String adminId = (log.getAdmin() != null) ? log.getAdmin().getUserId() : null;
        return new InventoryLogResponse(
                log.getLogId(),
                log.getVariantId(),
                log.getActionType(),
                log.getQuantityChange(),
                log.getNote(),
                log.getCreatedAt() == null ? null : LocalDateTime.ofInstant(log.getCreatedAt().toInstant(), VN_ZONE),
                adminId
        );
    }

    private String resolveStockStatus(long stock, int threshold) {
        if (stock <= 0) {
            return "OUT_OF_STOCK";
        }
        if (stock <= threshold) {
            return "LOW";
        }
        return "IN_STOCK";
    }
}
