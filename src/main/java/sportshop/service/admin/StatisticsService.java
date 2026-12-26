package sportshop.service.admin;

import sportshop.dao.admin.StatisticsDAO;
import sportshop.dto.admin.DailyRevenueResponse;
import sportshop.dto.admin.RevenueResponse;
import sportshop.dto.admin.SalesGroupResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class StatisticsService {

    private void validateDateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Thiếu khoảng thời gian");
        }

        if (from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "Ngày bắt đầu không được sau ngày kết thúc"
            );
        }
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }

        if (value instanceof BigDecimal amount) {
            return amount;
        }

        return new BigDecimal(value.toString());
    }

    private SalesGroupResponse toSalesGroupResponse(Object[] row,
                                                    boolean hasUnitsSold) {
        String groupId = (String) row[0];
        String groupName = (String) row[1];

        Long unitsSold = hasUnitsSold && row[2] != null
                ? ((Number) row[2]).longValue() : null;

        BigDecimal grossSales = toBigDecimal(
                hasUnitsSold ? row[3] : row[2]
        );

        return new SalesGroupResponse(
                groupId,
                groupName,
                unitsSold,
                grossSales
        );
    }

    private List<SalesGroupResponse> toSalesGroupResponses(
            List<Object[]> rows, boolean hasUnitsSold) {

        List<SalesGroupResponse> result = new ArrayList<>();

        for (Object[] row : rows) {
            result.add(toSalesGroupResponse(row, hasUnitsSold));
        }

        return result;
    }

    public RevenueResponse summary(LocalDate from, LocalDate to) {
        List<DailyRevenueResponse> days = revenueByDay(from, to);

        long paidOrders = 0;
        BigDecimal receivedAmount = BigDecimal.ZERO;
        BigDecimal revenue = BigDecimal.ZERO;

        for (DailyRevenueResponse day : days) {
            paidOrders += day.paidOrders();
            receivedAmount = receivedAmount.add(day.receivedAmount());
            revenue = revenue.add(day.revenue());
        }

        return new RevenueResponse(
                from,
                to,
                paidOrders,
                receivedAmount,
                revenue,
                days
        );
    }

    public List<DailyRevenueResponse> revenueByDay(
            LocalDate from, LocalDate to) {

        validateDateRange(from, to);

        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.plusDays(1).atStartOfDay();

        List<Object[]> rows = StatisticsDAO.getPaidOrderRows(start, end);

        Map<LocalDate, Long> orderCount = new HashMap<>();
        Map<LocalDate, BigDecimal> receivedByDate = new HashMap<>();
        Map<LocalDate, BigDecimal> revenueByDate = new HashMap<>();

        Set<String> paidOrderIds = new HashSet<>();

        for (Object[] row : rows) {
            LocalDateTime paidAt = (LocalDateTime) row[0];
            String orderId = (String) row[1];
            BigDecimal amount = toBigDecimal(row[2]);

            if (!paidOrderIds.add(orderId)) {
                continue;
            }

            LocalDate date = paidAt.toLocalDate();

            orderCount.merge(date, 1L, Long::sum);
            receivedByDate.merge(date, amount, BigDecimal::add);
            // Đơn hoàn tất sau ngày thu vẫn được tính về ngày thu ban đầu.
            if ("COMPLETED".equals(row[3])) {
                revenueByDate.merge(date, amount, BigDecimal::add);
            }
        }

        List<DailyRevenueResponse> result = new ArrayList<>();

        for (LocalDate date = from;
             !date.isAfter(to);
             date = date.plusDays(1)) {

            long paidOrders = orderCount.getOrDefault(date, 0L);

            BigDecimal revenue = revenueByDate.getOrDefault(
                    date, BigDecimal.ZERO
            );

            result.add(new DailyRevenueResponse(
                    date,
                    paidOrders,
                    receivedByDate.getOrDefault(date, BigDecimal.ZERO),
                    revenue
            ));
        }

        return result;
    }

    // Doanh số hàng hóa trước phí vận chuyển và giảm giá.
    public List<SalesGroupResponse> topProducts(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException(
                    "Số lượng sản phẩm phải lớn hơn 0"
            );
        }

        List<Object[]> rows = StatisticsDAO.getTopSellingProducts(limit);

        return toSalesGroupResponses(rows, true);
    }

    public List<SalesGroupResponse> byBrand() {
        List<Object[]> rows = StatisticsDAO.getRevenueByBrand();

        return toSalesGroupResponses(rows, false);
    }

    public List<SalesGroupResponse> byCategory() {
        List<Object[]> rows = StatisticsDAO.getRevenueByCategory();

        return toSalesGroupResponses(rows, false);
    }
}
