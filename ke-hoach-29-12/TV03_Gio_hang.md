# TV03 · Giỏ hàng, mã giảm giá và đánh giá

**Bàn giao đầu tiên ngày 20/12** — Chốt CartResponse, cách chọn các dòng thanh toán và giao diện CouponService với TV04. TV03 chịu trách nhiệm duy nhất về quy tắc giảm giá.

## Phạm vi

- DAO: CartDAO, CouponDAO, ReviewDAO. CartItem là Entity dùng khóa ghép CartItemId(cartId, variantId). Thao tác thông qua CartDAO.
- Trang cart và cart.js. Gửi TV02 ví dụ gọi giỏ và đánh giá để TV02 ghép vào product-detail.js. Cung cấp TV01 hàm cập nhật số lượng trên header.
- Package đề xuất: `sportshop.service.cart`, `sportshop.servlet.cart`. CouponDAO ở dao.order, ReviewDAO ở dao.product.

## 1. Service · Xử lý nghiệp vụ


| Class và phương thức | Đầu ra và quy tắc |
|---|---|
| CartService.getCart(customerId) | CartResponse gồm cartId, items, totalUnits, subtotal. Khách chưa có giỏ nhận items rỗng. |
| CartService.addToCart(customerId, variantId, quantity) | Tạo giỏ nếu cần. Gộp theo variantId, kiểm tra tổng sau khi cộng và trả CartResponse. |
| CartService.updateQuantity(customerId, variantId, quantity) | Thay số lượng, yêu cầu số nguyên dương, có trong giỏ, không vượt tồn. |
| CartService.removeFromCart(customerId, variantId) | Chỉ xóa dòng của người đang đăng nhập. Trả giỏ mới. |
| CartService.loadSelected(em, customerId, ids), removeSelected(em, customerId, ids) | Hàm nội bộ cho TV04. Đọc và khóa đúng các dòng cần mua, trả số dòng thực xóa. Dùng EntityManager do TV04 truyền vào. |
| CouponService.validate(customerId, CouponRequest input) | DiscountResponse. Đọc các dòng đã chọn, tính tiền hàng và gọi calculateDiscount. |
| CouponService.calculateDiscount(em, code, subtotal, now) | DiscountResponse gồm couponId, code, discount. Không có mã thì giảm 0. Kiểm tra ngày bắt đầu và hạn dùng, chuẩn hóa mã. |
| ReviewService.list(productId) | ReviewPageResponse gồm items, averageRating, count. Chỉ trả tên hiển thị của tác giả. |
| ReviewService.add(userId, input), update(userId, input), delete(userId, reviewId) | Xác nhận sản phẩm tồn tại, điểm nguyên 1–5. Sửa/xóa phải kiểm tra tác giả. Không nhận userId từ body. |

## 2. DTO · sportshop.dto.cart

Ưu tiên giỏ và mã giảm giá trước đánh giá. Dùng chung CartItemRequest cho POST và PUT, phân biệt cộng thêm với thay số lượng. CouponService.validate(customerId, CouponRequest) tính lại tiền các dòng đã chọn, rồi gọi calculateDiscount. Hai hàm loadSelected và removeSelected dành cho TV04, không mở URL riêng. Không cho phép trình duyệt tự gửi subtotal hoặc discount để xác nhận giá.

Mỗi dòng dưới đây là chữ ký một Java record đề xuất, đặt trong file trùng tên. Request nhận JSON từ giao diện, Query nhận tham số URL, Response là dữ liệu trả cho giao diện.

```java
public record CartItemRequest(String variantId, int quantity) {}
public record CartItemResponse(String variantId, String productId, String name, String size, String color, String imageUrl, BigDecimal unitPrice, int quantity, BigDecimal lineTotal, long stock) {}
public record CartResponse(String cartId, List<CartItemResponse> items, int totalUnits, BigDecimal subtotal) {}
public record CouponRequest(String couponCode, List<String> selectedVariantIds) {}
public record DiscountResponse(String couponId, String code, BigDecimal discount) {}
public record ReviewCreateRequest(String productId, int rating, String comment) {}
public record ReviewUpdateRequest(String reviewId, int rating, String comment) {}
public record ReviewResponse(String reviewId, String productId, String authorName, int rating, String comment) {}
public record ReviewPageResponse(List<ReviewResponse> items, double averageRating, long count) {}
```

## 3. Servlet · sportshop.servlet.cart

Đọc bảng từ trái sang phải. Dấu — nghĩa là không có body, lấy ID từ URL hoặc phiên. Các dòng trùng tên Servlet triển khai trong cùng một class.

| Servlet | HTTP và URL mẫu | Đầu vào | Hàm gọi | HTTP và kết quả |
|---|---|---|---|---|
| `CartServlet` | `GET /api/cart` | — | `CartService.getCart` | `200 CartResponse` |
| `CartServlet` | `POST /api/cart` | `CartItemRequest` | `CartService.addToCart` | `200 CartResponse` |
| `CartServlet` | `PUT /api/cart` | `CartItemRequest` | `CartService.updateQuantity` | `200 CartResponse` |
| `CartServlet` | `DELETE /api/cart?variantId=V01` | — | `CartService.removeFromCart` | `200 CartResponse` |
| `CouponServlet` | `POST /api/coupons/validate` | `CouponRequest` | `CouponService.validate` | `200 DiscountResponse` |
| `ReviewServlet` | `GET /api/reviews?productId=P01` | — | `ReviewService.list` | `200 ReviewPageResponse` |
| `ReviewServlet` | `POST /api/reviews` | `ReviewCreateRequest` | `ReviewService.add` | `201 ReviewResponse` |
| `ReviewServlet` | `PUT /api/reviews` | `ReviewUpdateRequest` | `ReviewService.update` | `200 ReviewResponse` |
| `ReviewServlet` | `DELETE /api/reviews?reviewId=R01` | — | `ReviewService.delete` | `204` |

GET, POST, PUT, DELETE tương ứng doGet, doPost, doPut, doDelete. Khi khai báo @WebServlet, chỉ lấy phần đường dẫn trước dấu ?.

## Bàn giao và tính tiền

Ví dụ một dòng trong CartResponse.items

```json
{"variantId":"V01","productId":"P01","name":"Áo chạy bộ Nike Aero","size":"M","color":"Xanh lá","imageUrl":"images/shirt-green.svg","unitPrice":300000,"quantity":2,"lineTotal":600000,"stock":3}
```

- TV02 cung cấp thông tin biến thể, TV05 cung cấp tồn. Cấm thêm sản phẩm ẩn. Thiếu hàng trả 409 OUT_OF_STOCK và giữ nguyên giỏ.
- Chuyển selectedVariantIds, couponCode và note sang checkout. Có thể giữ lựa chọn tạm trong sessionStorage. TV04 phải đọc lại giỏ ở server. Không dùng giỏ mặc định khi thiếu lựa chọn.
- PERCENT lưu 10 cho mức 10%, làm tròn HALF_UP đến đồng. FIXED lưu số đồng. Mức giảm tối đa bằng tiền hàng. Hợp lệ khi createdAt ≤ now < expiredAt, mốc null là không giới hạn. TV04 tính phí giao hàng.
- Đề xuất ưu tiên tiếp theo nếu còn thời gian: quản trị mã giảm giá. Chưa có trang quản lý coupon trong bộ giao diện hiện tại.

## Nghiệm thu

- [ ] C01 có G01 gồm 2 × V01 và 1 × V02. Tổng tiền hàng 950.000 đ, tổng số lượng 3.
- [ ] Thử thêm V03, đặt V01 thành 4 hoặc số lượng âm. Không ghi sai giỏ. Thử POST và PUT riêng để chứng minh hai hành vi.
- [ ] PACE10 giảm 60.000 đ trên 2 × V01. NEWSPORTS giảm 50.000 đ cho cả giỏ. OLD20 bị từ chối.
- [ ] P01 có 2 đánh giá, trung bình 4,0. Từ chối 6 sao, không cho C02 sửa R01 của C01.
- [ ] Sau đơn chỉ mua V01, giỏ vẫn còn V02. Chụp trước và sau khi tải lại trang.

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
