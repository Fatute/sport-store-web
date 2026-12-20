package sportshop.dto.admin;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RevenueResponse(LocalDate from, LocalDate to, long paidOrders, BigDecimal revenue, List<DailyRevenueResponse> days) {}
