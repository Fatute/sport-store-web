package sportshop.service.admin;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import sportshop.dao.admin.InventoryLogDAO;
import sportshop.dto.admin.InventoryLogResponse;
import sportshop.dto.admin.StockAdjustmentRequest;
import sportshop.dto.admin.StockResponse;
import sportshop.model.admin.Admin;
import sportshop.model.admin.InventoryLog;
import sportshop.model.product.ProductVariant;
import sportshop.util.DBUtil;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service xử lý nghiệp vụ quản lý kho và nhật ký nhập/xuất với DTO pattern
 */
public class InventoryService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private final InventoryLogDAO inventoryLogDAO;

    public InventoryService() {
        this.inventoryLogDAO = new InventoryLogDAO();
    }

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
        return inventoryLogDAO.getTotalQuantityChange(variantId);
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
        try {
            List<ProductVariant> variants = inventoryLogDAO.findAllVariantsWithProduct();
            Map<String, Long> stockMap = inventoryLogDAO.getAllStockMap();

            String kw = (keyword == null) ? "" : keyword.trim().toLowerCase();
            String stFilter = (status == null) ? "" : status.trim().toUpperCase();

            List<StockResponse> result = new ArrayList<>();
            for (ProductVariant v : variants) {
                long stock = stockMap.getOrDefault(v.getVariantId(), 0L);
                String productName = (v.getProduct() != null) ? v.getProduct().getProductName() : "";
                String stockStatus = resolveStockStatus(stock, threshold);

                if (!kw.isEmpty()) {
                    boolean match = v.getVariantId().toLowerCase().contains(kw)
                            || (v.getSku() != null && v.getSku().toLowerCase().contains(kw))
                            || productName.toLowerCase().contains(kw);
                    if (!match) {
                        continue;
                    }
                }

                if (!stFilter.isEmpty() && !"ALL".equals(stFilter) && !stFilter.equals(stockStatus)) {
                    continue;
                }

                result.add(convertToStockResponse(v, stock, stockStatus));
            }
            return result;
        } catch (Exception e) {
            System.out.println("Service Exception (listStock): " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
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

        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            System.out.println("InventoryService: Adjusting stock for variant " + input.variantId() + " (" + action + ")");

            ProductVariant variant = inventoryLogDAO.findVariantForUpdate(em, input.variantId());
            if (variant == null) {
                throw new IllegalStateException("NOT_FOUND: Không tìm thấy biến thể " + input.variantId());
            }

            Admin admin = inventoryLogDAO.findAdminById(em, adminId);
            if (admin == null) {
                throw new IllegalStateException("NOT_FOUND: Không tìm thấy admin " + adminId);
            }

            long currentStock = inventoryLogDAO.getTotalQuantityChange(em, input.variantId());
            int delta = "IMPORT".equals(action) ? input.quantity() : -input.quantity();
            long newStock = currentStock + delta;

            if (newStock < 0) {
                throw new IllegalStateException("OUT_OF_STOCK: Số lượng vượt tồn kho");
            }

            InventoryLog log = buildLog(
                    admin,
                    variant.getVariantId(),
                    action,
                    delta,
                    input.note() != null ? input.note().trim() : ""
            );

            inventoryLogDAO.insert(em, log);
            trans.commit();
            System.out.println("InventoryService: Adjusted stock successfully, newStock=" + newStock);

            return convertToStockResponse(variant, newStock, resolveStockStatus(newStock, 5));
        } catch (RuntimeException e) {
            System.out.println("InventoryService Exception (adjustStock): " + e.getMessage());
            if (trans.isActive()) {
                trans.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // ========== TRỪ KHO NỘI BỘ KHI CHECKOUT (TV04) ==========
    /**
     * Trừ kho trong cùng transaction checkout của TV04 (không tự commit hoặc đóng EntityManager)
     * @param em EntityManager đang mở từ OrderService
     * @param orderId Mã đơn hàng
     * @param variantId ID biến thể
     * @param quantity Số lượng cần trừ
     */
    public void deductForOrder(EntityManager em, String orderId, String variantId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("BAD_REQUEST: Số lượng đặt phải lớn hơn 0");
        }

        ProductVariant variant = inventoryLogDAO.findVariantForUpdate(em, variantId);
        if (variant == null) {
            throw new IllegalStateException("NOT_FOUND: Không tìm thấy biến thể " + variantId);
        }

        long currentStock = inventoryLogDAO.getTotalQuantityChange(em, variantId);
        if (currentStock < quantity) {
            throw new IllegalStateException("OUT_OF_STOCK: Số lượng vượt tồn kho");
        }

        InventoryLog log = buildLog(null, variantId, "EXPORT", -quantity, "ORDER:" + orderId);
        inventoryLogDAO.insert(em, log);
    }

    // ========== HOÀN KHO NỘI BỘ KHI HỦY ĐƠN (TV04) ==========
    /**
     * Hoàn lại tồn kho trong cùng transaction hủy đơn của TV04 (không tự commit hoặc đóng EntityManager)
     * @param em EntityManager đang mở từ OrderService
     * @param orderId Mã đơn hàng bị hủy
     * @param variantId ID biến thể
     * @param quantity Số lượng hoàn trả
     */
    public void restoreForOrder(EntityManager em, String orderId, String variantId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("BAD_REQUEST: Số lượng hoàn phải lớn hơn 0");
        }

        ProductVariant variant = inventoryLogDAO.findVariantForUpdate(em, variantId);
        if (variant == null) {
            throw new IllegalStateException("NOT_FOUND: Không tìm thấy biến thể " + variantId);
        }

        InventoryLog log = buildLog(null, variantId, "IMPORT", quantity, "CANCEL_ORDER:" + orderId);
        inventoryLogDAO.insert(em, log);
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
        try {
            List<InventoryLog> logs = inventoryLogDAO.findLogs(variantId, action, page, size);
            List<InventoryLogResponse> result = new ArrayList<>();
            for (InventoryLog log : logs) {
                result.add(convertToLogResponse(log));
            }
            return result;
        } catch (Exception e) {
            System.out.println("Service Exception (listLogs): " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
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
