package sportshop.dto.admin;

public record StockAdjustmentRequest(String variantId, String action, int quantity, String note) {}
