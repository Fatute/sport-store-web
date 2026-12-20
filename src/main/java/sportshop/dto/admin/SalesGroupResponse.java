package sportshop.dto.admin;

import java.math.BigDecimal;

public record SalesGroupResponse(String groupId, String groupName, Long unitsSold, BigDecimal grossSales) {}
