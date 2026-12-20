# TV04 · Checkout, đơn hàng, thanh toán COD và quản trị đơn

**Bàn giao đầu tiên ngày 20/12** — Chạy thử preview với C01, công bố JSON thành công và JSON lỗi. TV04 điều phối giao dịch đặt hàng và quản lý trạng thái đơn.

## Phạm vi và code có sẵn

- DAO: OrderDAO, OrderItemDAO, PaymentDAO. Phối hợp AddressDAO của TV01, giá của TV02, giỏ và coupon của TV03, tồn kho của TV05.
- Trang checkout, order-complete, orders, order-detail, admin/orders và admin/order-detail. Phụ trách checkout.js, order-complete.js và orders.js dùng chung cho khách và admin.
- Có bản nháp cục bộ `sportshop.service.CheckoutService` và `sportshop.servlet.order.OrderServlet`. Kiểm tra file khi nhận nhánh vì hiện chưa được Git theo dõi. Một OrderServlet đã nhận ba đường dẫn, không khai báo thêm Servlet trùng URL. Không coi bản nháp là luồng đã nghiệm thu.

## 1. Service · Xử lý nghiệp vụ

Giữ CheckoutService hiện có ở sportshop.service, đặt OrderService và AdminOrderService cùng package sportshop.service.order với PaymentService. Các tên Request, Receipt và Detail trong bảng là tên cũ của bản nháp, xem mục 2 để chuyển đổi.


| Class và phương thức | Kết quả và việc cần hoàn thiện |
|---|---|
| CheckoutService.preview(customerId, Request input) | Receipt gồm subtotal, shipping, discount, total. Không ghi đơn, thay kho hoặc sửa giỏ. Bản nháp yêu cầu addressId và COD. |
| CheckoutService.placeOrder(customerId, Request input) | Receipt có thêm orderId sau commit. Tính lại toàn bộ giá và ưu đãi. Dùng hàm chung của TV03 và TV05 thay cho logic lặp. |
| CheckoutService.orders(customerId, orderId) | Bản nháp trả danh sách Detail. ID null lấy lịch sử, có ID lọc theo khách và mã. Bổ sung ngày, thông tin người nhận, tên, màu, size và paymentStatus cho màn hình chi tiết. |
| OrderService.listOrders(customerId), getOrderDetail(customerId, orderId) | Trả danh sách OrderSummaryResponse hoặc một OrderDetailResponse. Lọc quyền ngay trong truy vấn. |
| OrderService.cancel(customerId, orderId) | Kiểm tra chủ đơn và PENDING. Đổi CANCELLED và hoàn kho đúng một lần nếu đã xuất. |
| AdminOrderService.list(status), detail(orderId), changeStatus(adminId, OrderStatusRequest input) | Lọc, xem và chuyển trạng thái. Chặn chuyển từ trạng thái cuối. Hủy qua cùng nghiệp vụ hoàn kho. |
| PaymentService.createCod(em, order), confirmPaid(em, orderId, time) | Mỗi đơn tối đa một Payment. Thu COD khi admin xác nhận giao và thu tiền. Chỉ ghi paidAt lần đầu, cùng giao dịch hoàn tất đơn. |

## 2. DTO · sportshop.dto.order

Ưu tiên đặt COD, đọc chi tiết và kiểm tra quyền trước hủy đơn. Tách Request → CheckoutRequest, Receipt → CheckoutResponse, Line → OrderItemResponse, Detail → OrderDetailResponse. Preview chưa có orderId. Tách orders(customerId, orderId) thành OrderService.listOrders(customerId) và getOrderDetail(customerId, orderId). Sửa import và kiểu đọc JSON ở OrderServlet cùng lúc.

PaymentService đã có trong sportshop.service.order. Tận dụng createCod và confirmPaid. Chỉ gọi confirmPaid khi quản trị viên xác nhận đã thu COD, thời điểm do server tạo. Không nhận paymentStatus, paidAt hoặc tổng tiền từ body. Thanh toán nằm trong OrderDetailResponse, không cần PaymentServlet riêng cho COD. OrderStatusRequest.confirmCod phải là true khi hoàn tất thu tiền. Không cho phép gọi updateStatus để bỏ qua bước này.

Mỗi dòng dưới đây là chữ ký một Java record đề xuất, đặt trong file trùng tên. Request nhận JSON từ giao diện, Query nhận tham số URL, Response là dữ liệu trả cho giao diện.

```java
public record CheckoutRequest(String addressId, List<String> selectedVariantIds, String paymentMethod, String couponCode, String note) {}
public record CheckoutResponse(String orderId, BigDecimal subtotal, BigDecimal shipping, BigDecimal discount, BigDecimal total) {}
public record OrderItemResponse(String variantId, String name, String size, String color, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {}
public record PaymentResponse(String paymentId, String orderId, String paymentMethod, String paymentStatus, LocalDateTime paidAt) {}
public record OrderSummaryResponse(String orderId, LocalDateTime createdAt, String status, int totalUnits, BigDecimal total, String paymentStatus) {}
public record OrderDetailResponse(String orderId, LocalDateTime createdAt, String status, String recipientName, String recipientPhone, String fullAddress, List<OrderItemResponse> items, BigDecimal total, PaymentResponse payment) {}
public record CancelOrderRequest(String orderId) {}
public record OrderStatusRequest(String orderId, String status, boolean confirmCod) {}
```

## 3. Servlet · sportshop.servlet.order

Đọc bảng từ trái sang phải. Dấu — nghĩa là không có body, lấy ID từ URL hoặc phiên. Các dòng trùng tên Servlet triển khai trong cùng một class.

| Servlet | HTTP và URL mẫu | Đầu vào | Hàm gọi | HTTP và kết quả |
|---|---|---|---|---|
| `OrderServlet` | `POST /api/orders/preview` | `CheckoutRequest` | `CheckoutService.preview` | `200 CheckoutResponse` |
| `OrderServlet` | `POST /api/orders` | `CheckoutRequest` | `CheckoutService.placeOrder` | `201 CheckoutResponse` |
| `OrderServlet` | `GET /api/orders` | — | `OrderService.listOrders` | `200 List<OrderSummaryResponse>` |
| `OrderServlet` | `GET /api/orders/detail?orderId=O01` | — | `OrderService.getOrderDetail` | `200 OrderDetailResponse` |
| `CancelOrderServlet` | `POST /api/orders/cancel` | `CancelOrderRequest` | `OrderService.cancel` | `200 OrderDetailResponse` |
| `AdminOrderServlet` | `GET /api/admin/orders?status=PENDING` | — | `AdminOrderService.list` | `200 List<OrderSummaryResponse>` |
| `AdminOrderServlet` | `GET /api/admin/orders?orderId=O01` | — | `AdminOrderService.detail` | `200 OrderDetailResponse` |
| `AdminOrderServlet` | `PUT /api/admin/orders` | `OrderStatusRequest` | `AdminOrderService.changeStatus` | `200 OrderDetailResponse` |

GET, POST, PUT, DELETE tương ứng doGet, doPost, doPut, doDelete. Khi khai báo @WebServlet, chỉ lấy phần đường dẫn trước dấu ?.

## Hợp đồng đặt hàng

POST preview và POST tạo đơn dùng chung dữ liệu sau.

```json
{"addressId":"A01","selectedVariantIds":["V01"],"paymentMethod":"COD","couponCode":"PACE10","note":"Giao giờ hành chính"}
```

Kết quả tạo đơn mẫu, mã đơn do server sinh.

```json
{"orderId":"O_NEW","subtotal":600000,"shipping":30000,"discount":60000,"total":570000}
```

1. Lấy customerId từ session, kiểm tra địa chỉ thuộc khách, danh sách khác rỗng, không lặp. Chỉ nhận COD ở mốc demo.
2. Mở một giao dịch, khóa giỏ và các biến thể theo thứ tự ID cố định. TV03 đọc dòng được chọn, TV02 cung cấp giá hiện hành. Từ chối biến thể ẩn, hết hàng hoặc đã bị gỡ.
3. TV03 tính coupon. Phí giao 30.000 đ khi subtotal dưới 699.000 đ, còn lại miễn phí. Tổng = subtotal + shipping − discount. Dùng BigDecimal cho phép tính.
4. Lưu Order PENDING kèm OrderItem bằng cascade và addOrderItem. Lưu đơn giá lúc mua. Không gọi OrderItemDAO.insert riêng cho đơn PENDING vì DAO chỉ cho thêm trực tiếp khi DRAFT.
5. TV05 ghi xuất kho theo mã đơn, PaymentService tạo COD UNPAID, TV03 xóa đúng các dòng mua. Nếu có lỗi, rollback cả giao dịch. Sau commit mới trả 201. Khóa nút đặt trong lúc chờ.
6. Trang kết quả đọc lại bằng orderId. Bỏ dữ liệu mẫu của orders.js. Ánh xạ PENDING, CONFIRMED, SHIPPING, COMPLETED, CANCELLED theo thứ tự hiển thị 0–4. Hiện Model chỉ có addressId và totalAmount, nên chốt cách lưu bản sao địa chỉ và các khoản phí nếu phải hiển thị lịch sử chính xác khi dữ liệu thay đổi.

## Nghiệm thu trên các bản dữ liệu độc lập

- [ ] C01 dùng A02 hoặc danh sách rỗng bị từ chối. C02 không đọc được O01.
- [ ] 2 × V01 với PACE10 thành 570.000 đ, V01 còn 1, V02 còn trong giỏ. Một Payment UNPAID.
- [ ] Cả giỏ G01 với NEWSPORTS thành 900.000 đ, phí 0. Cố ý gây lỗi ghi Payment trên DB thử, xác nhận không có đơn, log hay thay đổi giỏ còn sót.
- [ ] Hủy hai lần chỉ hoàn kho một lần. Xác nhận thu tiền lặp không đổi paidAt. Tải lại trang vẫn thấy giá cũ dù giá bán đã đổi.
- [ ] Chụp phản hồi tạo đơn, chi tiết sau tải lại và kết quả đối chiếu với TV05.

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
