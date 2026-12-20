package sportshop.service.admin;

import sportshop.dao.admin.StatisticsDAO;
import sportshop.dto.admin.DailyRevenueResponse;
import sportshop.dto.admin.RevenueResponse;
import sportshop.dto.admin.SalesGroupResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service xử lý logic thống kê doanh thu và báo cáo bán hàng với DTO pattern
 */
public class StatisticsService {

    private final StatisticsDAO statisticsDAO;

    public StatisticsService() {
        this.statisticsDAO = new StatisticsDAO();
    }

    // ========== TỔNG HỢP DOANH THU ==========
    /**
     * Tổng hợp doanh thu và số đơn đã thanh toán trong khoảng ngày [from, to]
     * 
     * @param from Ngày bắt đầu
     * @param to   Ngày kết thúc
     * @return RevenueResponse gồm tổng kỳ và chi tiết từng ngày
     */
    public RevenueResponse summary(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) {
            throw new IllegalArgumentException("BAD_REQUEST: Khoảng ngày không hợp lệ");
        }

        List<DailyRevenueResponse> days = revenueByDay(from, to);
        long totalPaidOrders = 0L;
        BigDecimal totalRevenue = BigDecimal.ZERO;

        for (DailyRevenueResponse day : days) {
            totalPaidOrders += day.paidOrders();
            totalRevenue = totalRevenue.add(day.revenue());
        }

        return new RevenueResponse(from, to, totalPaidOrders, totalRevenue, days);
    }

    // ========== DOANH THU THEO NGÀY ==========
    /**
     * Thống kê doanh thu từng ngày trong khoảng [from, to] bằng 1 câu truy vấn duy
     * nhất
     * 
     * @param from Ngày bắt đầu
     * @param to   Ngày kết thúc
     * @return Danh sách DailyRevenueResponse đủ các ngày từ from đến to
     */
    public List<DailyRevenueResponse> revenueByDay(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) {
            throw new IllegalArgumentException("BAD_REQUEST: Khoảng ngày không hợp lệ");
        }

        try {
            LocalDateTime start = from.atStartOfDay();
            LocalDateTime end = to.plusDays(1).atStartOfDay();
            List<Object[]> rows = statisticsDAO.getPaidOrderRows(start, end);

            Map<LocalDate, long[]> countMap = new LinkedHashMap<>();
            Map<LocalDate, BigDecimal> revenueMap = new LinkedHashMap<>();
            for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
                countMap.put(d, new long[] { 0L });
                revenueMap.put(d, BigDecimal.ZERO);
            }

            for (Object[] row : rows) {
                LocalDateTime paidAt = (LocalDateTime) row[0];
                BigDecimal amount = toBigDecimal(row[2]);
                LocalDate date = paidAt.toLocalDate();

                if (countMap.containsKey(date)) {
                    countMap.get(date)[0]++;
                    revenueMap.put(date, revenueMap.get(date).add(amount));
                }
            }

            List<DailyRevenueResponse> days = new ArrayList<>();
            for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
                days.add(new DailyRevenueResponse(d, countMap.get(d)[0], revenueMap.get(d)));
            }
            return days;
        } catch (Exception e) {
            System.out.println("Service Exception (revenueByDay): " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // ========== TOP SẢN PHẨM BÁN CHẠY ==========
    /**
     * Lấy danh sách top sản phẩm bán chạy nhất (doanh số hàng hóa trước phí và giảm
     * giá)
     * 
     * @param limit Số lượng sản phẩm cần lấy
     * @return Danh sách SalesGroupResponse
     */
    public List<SalesGroupResponse> topProducts(int limit) {
        try {
            int safeLimit = Math.max(limit, 1);
            List<Object[]> rows = statisticsDAO.getTopSellingProducts(safeLimit);

            List<SalesGroupResponse> result = new ArrayList<>();
            for (Object[] row : rows) {
                result.add(convertToSalesGroupResponse(row, true));
            }
            return result;
        } catch (Exception e) {
            System.out.println("Service Exception (topProducts): " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // ========== DOANH SỐ THEO THƯƠNG HIỆU ==========
    /**
     * Thống kê doanh số theo từng thương hiệu (unitsSold để null vì chưa tính từ
     * DAO)
     * 
     * @return Danh sách SalesGroupResponse
     */
    public List<SalesGroupResponse> byBrand() {
        try {
            List<Object[]> rows = statisticsDAO.getRevenueByBrand();
            List<SalesGroupResponse> result = new ArrayList<>();
            for (Object[] row : rows) {
                result.add(convertToSalesGroupResponse(row, false));
            }
            return result;
        } catch (Exception e) {
            System.out.println("Service Exception (byBrand): " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // ========== DOANH SỐ THEO DANH MỤC ==========
    /**
     * Thống kê doanh số theo từng danh mục sản phẩm (unitsSold để null vì chưa tính
     * từ DAO)
     * 
     * @return Danh sách SalesGroupResponse
     */
    public List<SalesGroupResponse> byCategory() {
        try {
            List<Object[]> rows = statisticsDAO.getRevenueByCategory();
            List<SalesGroupResponse> result = new ArrayList<>();
            for (Object[] row : rows) {
                result.add(convertToSalesGroupResponse(row, false));
            }
            return result;
        } catch (Exception e) {
            System.out.println("Service Exception (byCategory): " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // ========== HELPER METHODS ==========

    private SalesGroupResponse convertToSalesGroupResponse(Object[] row, boolean hasUnitsSold) {
        String groupId = (String) row[0];
        String groupName = (String) row[1];
        Long unitsSold = hasUnitsSold && row[2] != null ? ((Number) row[2]).longValue() : null;
        BigDecimal grossSales = toBigDecimal(hasUnitsSold ? row[3] : row[2]);
        return new SalesGroupResponse(groupId, groupName, unitsSold, grossSales);
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal bd) {
            return bd;
        }
        if (value instanceof Number num) {
            return BigDecimal.valueOf(num.doubleValue());
        }
        return new BigDecimal(value.toString());
    }
}
