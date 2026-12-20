package sportshop.dto.admin;

public record StockResponse(String variantId, String sku, String productName, String size, String color, long stock, String status) {}
