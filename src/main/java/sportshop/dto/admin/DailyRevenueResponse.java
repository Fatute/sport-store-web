package sportshop.dto.admin;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailyRevenueResponse(LocalDate date, long paidOrders,
                                   BigDecimal receivedAmount, BigDecimal revenue) {}
