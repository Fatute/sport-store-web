package sportshop.dto.order;

import java.math.BigDecimal;

public record OrderItemReponse(String variantId,
                               String name,
                               String size,
                               String color,
                               int quantity,
                               BigDecimal unitPrice,
                               BigDecimal lineTotal) {

}
