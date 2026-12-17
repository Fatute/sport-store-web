# Thành viên 5 – Inventory & Statistics

## 1. Phạm vi
**Class:** InventoryLog.

Nhập xuất kho, lịch sử kho, dashboard, thống kê doanh thu và sản phẩm bán chạy.

## 2. Mapping ORM

| Quan hệ | Mapping | Fetch | Cascade | Ghi chú |
|---|---|---|---|---|
| InventoryLog → Admin | ManyToOne | LAZY | Không | FK admin_id |
| InventoryLog → ProductVariant | ID | — | — | variant_id |

## 3. DAO cần triển khai

| DAO | Phương thức |
|---|---|
| InventoryLogDAO | insert, findById, findAll, findByVariantId, findByAdminId, findByActionType, getTotalQuantityChange, getTotalImported, getTotalExported; không update/delete thông thường |
| StatisticsDAO | getTotalRevenue, getRevenueByDate, getRevenueByMonth, getRevenueByYear, getTotalOrders, getOrdersByStatus, getTotalCustomers, getTotalProducts, getTopSellingProducts, getTopSellingVariants, getRevenueByCategory, getRevenueByBrand, getInventoryQuantity, getLowStockProducts |

## 4. Lưu ý nghiệp vụ

InventoryLog dạng append-only; sai thì ghi bản điều chỉnh. Cần thống nhất quantity_change có dấu và tồn kho ban đầu, bổ sung created_at. ProductVariant chưa có stock_quantity: thống nhất lưu tồn kho hoặc tính từ log; kiểm soát đồng thời khi trừ kho. StatisticsDAO không cần Entity riêng; thống nhất trạng thái đơn/thanh toán được tính doanh thu, tránh đếm trùng.

## Quy ước chung
- JPA + EclipseLink; ID kiểu String theo sơ đồ. Entity đặt trong model, DAO đặt trong dao.
- Ưu tiên LAZY; dùng JOIN FETCH khi cần dữ liệu liên quan. LAZY ở quan hệ to-one là gợi ý, cần kiểm tra weaving.
- Quan hệ không có đường nối: giữ ID với @Column, truy vấn bằng find hoặc JPQL; không áp dụng fetch/cascade.
- Không cascade từ con sang cha. DAO dùng EntityManager; Service quản lý transaction chung cho nghiệp vụ nhiều DAO. Không xóa dữ liệu lịch sử tùy tiện.
- Tên bảng, FK, quan hệ ngược và chiến lược kế thừa dưới đây là đề xuất, cần đối chiếu ERD thực tế. Mỗi bên mappedBy phải khớp tên thuộc tính Java phía sở hữu.

## 5. Bàn giao
- Entity mapping và DAO tương ứng; Service, Servlet và giao diện thuộc module.
- Kiểm thử CRUD được phép, truy vấn theo ID, fetch và cascade; kiểm tra rollback và ràng buộc FK.
- Thống nhất interface với các module liên quan trước khi merge.
