package sportshop.dto.order;

import java.util.Map;

public record Draft(String owner, CheckoutRequest input, Map<String, Integer> quantities) {
}
