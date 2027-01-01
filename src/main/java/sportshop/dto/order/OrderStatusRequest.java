package sportshop.dto.order;

public record OrderStatusRequest(String orderId,
                                 String status,
                                 boolean confirmCod,
                                 boolean confirmTransfer) {}
