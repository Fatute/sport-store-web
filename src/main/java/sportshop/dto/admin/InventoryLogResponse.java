package sportshop.dto.admin;

import java.time.LocalDateTime;

public record InventoryLogResponse(String logId, String variantId, String actionType, int quantityChange, String note, LocalDateTime createdAt, String adminId) {}
