package sportshop.dto.order;

import java.util.List;

public record CheckoutRequest(String addressId,
                              List<String> selectedVariantIds,
                              String paymentMethod,
                              String couponCode,
                              String note) {

}
