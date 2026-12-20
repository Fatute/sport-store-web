# TV05 · Kho, thống kê doanh thu và môi trường demo

**Bàn giao đầu tiên ngày 20/12** — Cung cấp hàm đọc tồn cho TV02–04, kiểm tra cấu hình PostgreSQL và thống nhất với TV04 cách trừ kho trong cùng giao dịch.

## Phạm vi

- DAO: InventoryLogDAO và StatisticsDAO. Tận dụng ProductVariantDAO để đọc SKU và thông tin biến thể. Model hiện tính tồn bằng tổng quantityChange của nhật ký.
- Trang admin/inventory, admin/revenue và hai file JS tương ứng. TV02 phụ trách quản trị sản phẩm, TV04 phụ trách quản trị đơn. TV01 chịu trách nhiệm AdminFilter.
- Package đề xuất: `sportshop.service.admin`, `sportshop.servlet.admin`. Dùng DBUtil đang có. Kiểm tra cấu hình EclipseLink và đóng EntityManagerFactory khi ứng dụng dừng.

## 1. Service · Xử lý nghiệp vụ


| Class và phương thức | Kết quả và quy tắc |
|---|---|
| InventoryService.getStock(variantId) | long. Tái sử dụng getInventoryQuantity. Không có log thì tồn 0. |
| InventoryService.listStock(keyword, status, threshold) | Danh sách StockResponse gồm variantId, sku, productName, size, color, stock, status. Ghép từ biến thể để không mất dòng chưa nhập. |
| InventoryService.adjustStock(adminId, input) | Kiểm tra số nguyên dương, loại IMPORT hoặc EXPORT, biến thể tồn tại. Khóa biến thể, tính delta có dấu, ghi log có admin và thời gian. Trả StockResponse mới. |
| InventoryService.deductForOrder(em, orderId, variantId, quantity) | Nội bộ TV04. Khóa biến thể, tính lại tồn trong cùng giao dịch. Không đủ trả OUT_OF_STOCK. Ghi EXPORT âm kèm orderId, không tự commit. |
| InventoryService.restoreForOrder(em, orderId, variantId, quantity) | Chỉ hoàn đúng lượng đã xuất khi đơn được hủy hợp lệ. TV04 khóa đơn, kiểm tra trạng thái và gọi duy nhất một lần. |
| InventoryService.listLogs(variantId, action, page, size) | InventoryLogResponse gồm logId, variantId, actionType, quantityChange, note, createdAt, adminId. Mới nhất trước, phân biệt log bán hàng tự động. |
| StatisticsService.summary(from, to), revenueByDay(from, to) | Tổng thu, số đơn đã thu và chuỗi ngày. Bổ sung truy vấn theo khoảng nếu thiếu, không gọi DAO từng ngày. |
| StatisticsService.topProducts(limit), byBrand(), byCategory() | Chuyển Object[] sang DTO có tên trường trước khi trả JSON. Nêu rõ doanh số hàng hóa trước phí và giảm giá. |

## 2. DTO · sportshop.dto.admin

Ưu tiên đọc tồn và trừ kho trước báo cáo. InventoryService.getStock trả long cho TV02 và TV03. deductForOrder và restoreForOrder chỉ gọi nội bộ từ TV04, không tạo Servlet công khai. Chuyển InventoryLog.createdAt từ Date sang LocalDateTime theo Asia/Ho_Chi_Minh. summary dùng revenueByDay để điền days. Với báo cáo nhóm chưa có số lượng bán, unitsSold để null. Không dùng 0 thay cho dữ liệu chưa tính.

Mỗi dòng dưới đây là chữ ký một Java record đề xuất, đặt trong file trùng tên. Request nhận JSON từ giao diện, Query nhận tham số URL, Response là dữ liệu trả cho giao diện.

```java
public record StockQuery(String keyword, String status, int threshold) {}
public record StockResponse(String variantId, String sku, String productName, String size, String color, long stock, String status) {}
public record StockAdjustmentRequest(String variantId, String action, int quantity, String note) {}
public record LogQuery(String variantId, String action, int page, int size) {}
public record InventoryLogResponse(String logId, String variantId, String actionType, int quantityChange, String note, LocalDateTime createdAt, String adminId) {}
public record RevenueQuery(LocalDate from, LocalDate to) {}
public record DailyRevenueResponse(LocalDate date, long paidOrders, BigDecimal revenue) {}
public record RevenueResponse(LocalDate from, LocalDate to, long paidOrders, BigDecimal revenue, List<DailyRevenueResponse> days) {}
public record SalesGroupResponse(String groupId, String groupName, Long unitsSold, BigDecimal grossSales) {}
```

## 3. Servlet · sportshop.servlet.admin

Tất cả URL dưới đây yêu cầu ADMIN. Đọc bảng từ trái sang phải. Dấu — nghĩa là không có body, lấy ID từ URL hoặc phiên. Các dòng trùng tên Servlet triển khai trong cùng một class.

| Servlet | HTTP và URL mẫu | Đầu vào | Hàm gọi | HTTP và kết quả |
|---|---|---|---|---|
| `AdminInventoryServlet` | `GET /api/admin/inventory?status=LOW&threshold=1` | `query → StockQuery` | `InventoryService.listStock` | `200 List<StockResponse>` |
| `AdminInventoryServlet` | `POST /api/admin/inventory` | `StockAdjustmentRequest` | `InventoryService.adjustStock` | `201 StockResponse` |
| `InventoryLogServlet` | `GET /api/admin/inventory/logs?variantId=V01&page=1&size=20` | `query → LogQuery` | `InventoryService.listLogs` | `200 PageResponse<InventoryLogResponse>` |
| `RevenueServlet` | `GET /api/admin/revenue?from=2026-12-01&to=2026-12-31` | `query → RevenueQuery` | `StatisticsService.summary` | `200 RevenueResponse` |
| `SalesReportServlet` | `GET /api/admin/reports?groupBy=product&limit=5` | `groupBy, limit` | `StatisticsService.topProducts, byBrand, byCategory` | `200 List<SalesGroupResponse>` |

GET, POST, PUT, DELETE tương ứng doGet, doPost, doPut, doDelete. Khi khai báo @WebServlet, chỉ lấy phần đường dẫn trước dấu ?.

**Ví dụ nhập kho**

```json
{"variantId":"V01","action":"IMPORT","quantity":2,"note":"Nhập bổ sung"}
```

- Kiểm tra quyền kể cả khi truy cập API trực tiếp. Không cho sửa hoặc xóa log cũ. Sai số liệu thì tạo phiếu điều chỉnh.
- Dùng chung thứ tự khóa variantId với TV04. InventoryLogDAO.insert hiện tự quản lý giao dịch, cần hàm nhận EntityManager khi gọi trong checkout. Không trừ kho lần thứ hai nếu TV04 đã ghi log trong bản nháp.
- Tính thực thu theo orders.total_amount với COMPLETED và PAID, dùng paidAt từ đầu ngày from đến trước đầu ngày sau to theo giờ Việt Nam. Đếm đơn theo orderId. Không cộng đơn hủy hoặc chưa thu tiền.
- Trước demo kiểm tra kết nối, đủ 19 bảng, khóa ngoại của reviews và ràng buộc duy nhất payments.order_id. Dùng cấu hình riêng cho từng máy. Không đưa thông tin kết nối vào Git, không tạo lại bảng hoặc nạp chồng dữ liệu trên DB chung.

## Nghiệm thu

- [ ] Trước khi thay đổi mẫu, V01 nhập 4 xuất 1 còn 3. V02 còn 1, V03 chưa có log và tồn 0. getLowStockProducts(1) bao gồm cả V03 và V02. Bộ lọc LOW riêng chỉ hiện V02.
- [ ] Xuất 4 đơn vị V01 trả 409, tồn vẫn 3. Hai khách cùng mua V02 cuối cùng chỉ một người thành công. Phối hợp TV04 kiểm thử rollback.
- [ ] 5 đơn đã thu được 2.220.000 đ toàn kỳ, tháng 12 là 1.250.000 đ. Theo hãng, tổng tiền hàng là 2.210.000 đ trước phí và chiết khấu.
- [ ] Gọi API không có phiên và với tài khoản khách để kiểm tra 401, 403. Chụp màn hình tồn kho trước và sau đơn COD, cùng báo cáo doanh thu.

## Quy ước tích hợp chung

- Tách package DTO khỏi Service. Service nhận DTO hoặc các tham số đã kiểm tra, lấy dữ liệu qua DAO và dựng Response khi EntityManager còn mở. Servlet chuyển JSON thành Request, gọi Service và ghi Response. Không thêm annotation JPA vào DTO.
- Dùng Java 21 record và Gson theo pom.xml hiện tại. TV01 cấu hình JsonUtil cho LocalDate và LocalDateTime theo ISO 8601, giờ Việt Nam. TV01 giữ ErrorResponse và PageResponse trong sportshop.dto.common. Các lớp Request và Response nội bộ do từng thành viên quản lý. Tiền tính bằng BigDecimal, JSON trả số VND chưa định dạng.
- Thống nhất trước khi code: TV01 cung cấp phiên và địa chỉ, TV02 cung cấp variantId và giá, TV03 cung cấp dòng giỏ và mức giảm, TV04 điều phối đơn và thu COD, TV05 kiểm tra tồn và ghi log. Khi ghép checkout, chỉ TV04 mở và kết thúc transaction.

- Java 21, Jakarta Servlet, EclipseLink, PostgreSQL. Giữ HTML/JS hiện có, gọi fetch theo context path của ứng dụng. URL trong tài liệu tính từ sau context path. Chuyển dần dữ liệu mẫu sang API, không tự hiển thị thành công khi server báo lỗi.
- TV01 thống nhất session userId, role (CUSTOMER hoặc ADMIN), customerId cho khách hoặc adminId cho quản trị. ID kiểu String. Servlet lấy định danh từ session, kiểm tra quyền trước khi gọi Service. Không lưu EntityManager hay dữ liệu từng khách trong biến dùng chung của Servlet.
- Dùng JSON UTF-8 và DTO (đối tượng dữ liệu trả về). Không trả trực tiếp Entity có liên kết hai chiều. Thành công 200, tạo mới 201, xóa không có nội dung 204. Lỗi gồm code và message, ví dụ `{"code":"OUT_OF_STOCK","message":"Số lượng vượt tồn kho"}`. Dùng 400 cho dữ liệu sai, 401 thiếu phiên, 403 sai quyền, 404 không tìm thấy, 409 xung đột.
- Service quản lý giao dịch có nhiều bước. `em` là cùng một EntityManager do Service mở. Các hàm DAO tham gia giao dịch này không tự commit hoặc đóng em. Giữ các hàm cũ cho thao tác độc lập. Không chia một lần đặt hàng thành nhiều giao dịch.
- Tên lớp và URL là phân công đề xuất, ngoại trừ bản nháp checkout đã ghi rõ. Viết Service và Servlet trong phần phụ trách. Nếu thiếu truy vấn, phối hợp người quản lý DAO đó. Không cùng sửa file chung khi chưa chốt người ghép.

## Mốc bàn giao đến 29/12/2026

| Hạn | Kết quả cần bàn giao |
|---|---|
| 19–20/12 | Chốt tên hàm, dữ liệu JSON và người nhận. Kiểm tra mã nguồn trên nhánh làm việc. |
| 21–22/12 | Hoàn thành Service chính, kiểm thử ca đúng và sai trên DB thử. |
| 23–24/12 | Ghép Servlet và JS, gửi mẫu request, response và ảnh kết quả cho nhóm. |
| 25/12 | Chạy xuyên suốt đăng nhập → chọn biến thể → giỏ → đặt COD → xem lại đơn → kiểm tra kho. |
| 26–27/12 | Sửa lỗi tích hợp, hoàn thiện phần mở rộng nếu luồng chính ổn định. Nộp ảnh và mô tả nghiệp vụ cho báo cáo. |
| 28–29/12 | Ngày 28 chốt bản chạy, tập demo và chuẩn bị dữ liệu dự phòng. Ngày 29 báo cáo. |

Dùng dữ liệu từ `seed_newsports.sql` trên DB thử độc lập. Các ca làm thay đổi tồn hoặc giỏ cần bắt đầu lại từ cùng trạng thái. Khi bàn giao ghi mã commit, đầu vào, kết quả mong đợi, kết quả thực tế và lỗi còn mở.
