# SportShop — Phân công Servlet theo JSP và CSS

Phạm vi gồm **25 Servlet và 2 Filter** cho website dùng form HTML, JSP và CSS, không dùng JavaScript. Danh sách đã tính cả khôi phục mật khẩu và gợi ý theo sở thích. Thanh toán QR là phần mở rộng riêng.

| Thành viên | Phụ trách | Số Servlet | Package trong `sportshop.servlet` |
|---|---|---:|---|
| TV01 | Tài khoản và phân quyền | 5 | `auth` |
| TV02 | Trang chủ và sản phẩm | 3 | `product` |
| TV03 | Hồ sơ, giỏ hàng và đánh giá | 5 | `customer`, `cart` |
| TV04 | Đặt hàng và quản lý đơn | 7 | `order`, `admin` |
| TV05 | Quản trị sản phẩm, kho và doanh thu | 5 | `admin` |

Các URL dưới đây tính từ context của ứng dụng. Trong JSP, dùng `${ctx}` trước URL, ví dụ `action="${ctx}/cart"`. Dấu **—** nghĩa là không cần triển khai phương thức đó.

## TV01 — Tài khoản và phân quyền

| Servlet | URL | GET | POST |
|---|---|---|---|
| `LoginServlet` | `/login` | Hiện form đăng nhập | Xác thực và tạo phiên đăng nhập |
| `RegisterServlet` | `/register` | Hiện form đăng ký | Tạo tài khoản khách hàng |
| `LogoutServlet` | `/logout` | — | Hủy phiên và chuyển về trang chủ |
| `ForgotPasswordServlet` | `/forgot-password` | Hiện form nhập email | Yêu cầu gửi liên kết đặt lại mật khẩu |
| `ResetPasswordServlet` | `/reset-password` | Hiện form đặt mật khẩu mới | Kiểm tra token, đổi mật khẩu và vô hiệu hóa token |

TV01 phụ trách thêm hai Filter trong `sportshop.filter`:

- `AuthFilter` kiểm tra đăng nhập trên các URL cần tài khoản.
- `AdminFilter` kiểm tra quyền quản trị trên `/admin/*`.

Thống nhất tên thuộc tính session với cả nhóm. Giữ `customerId` cho các Servlet đặt hàng đang sử dụng. Chỉ lưu ID phù hợp với vai trò đã xác thực.

## TV02 — Trang chủ và sản phẩm

| Servlet | URL | GET | POST |
|---|---|---|---|
| `HomeServlet` | `/home` | Hiện sản phẩm nổi bật và gợi ý theo sở thích | — |
| `ProductListServlet` | `/products` | Tìm kiếm, lọc, sắp xếp và phân trang | — |
| `ProductDetailServlet` | `/product-detail` | Hiện sản phẩm, ảnh, biến thể và đánh giá theo `productId` | — |

TV02 và TV03 thống nhất cách lưu môn thể thao và thương hiệu. Khi khách chưa đăng nhập hoặc chưa chọn sở thích, trang chủ vẫn hiển thị sản phẩm đang bán.

## TV03 — Khách hàng, giỏ hàng và đánh giá

| Servlet | URL | GET | POST |
|---|---|---|---|
| `ProfileServlet` | `/profile` | Xem hồ sơ | Cập nhật hồ sơ và làm mới thông tin trong session |
| `AddressServlet` | `/addresses` | Liệt kê địa chỉ | Thêm, sửa, xóa hoặc đặt địa chỉ mặc định |
| `PreferencesServlet` | `/preferences` | Hiện lựa chọn đã lưu | Lưu môn thể thao và thương hiệu yêu thích |
| `CartServlet` | `/cart` | Xem giỏ hàng | Thêm, cập nhật số lượng hoặc xóa sản phẩm |
| `ReviewServlet` | `/reviews` | — | Thêm, sửa hoặc xóa đánh giá rồi quay lại chi tiết sản phẩm |

Ba Servlet đầu thuộc `customer`. Hai Servlet cuối thuộc `cart` và đã có bản API. Sửa trực tiếp mapping `/api/cart`, `/api/reviews` và cách đọc form, trả kết quả. Dùng `action=add`, `update` hoặc `remove` cho các thao tác giỏ hàng.

## TV04 — Đặt hàng và quản lý đơn

| Servlet | URL | GET | POST |
|---|---|---|---|
| `CheckoutServlet` | `/checkout` | Xem thông tin thanh toán | Tính lại tiền với `preview` hoặc đặt hàng với `placeOrder` |
| `OrderServlet` | `/orders` | Xem lịch sử đơn của khách | — |
| `OrderDetailServlet` | `/order-detail` | Xem chi tiết đơn của khách | — |
| `OrderCancelServlet` | `/orders/cancel` | — | Yêu cầu hủy đơn và hoàn kho khi đủ điều kiện |
| `OrderCompleteServlet` | `/order-complete` | Hiện xác nhận đặt hàng thành công | — |
| `AdminOrderServlet` | `/admin/orders` | Xem và lọc danh sách đơn | Cập nhật trạng thái, xác nhận thu tiền COD |
| `AdminOrderDetailServlet` | `/admin/order-detail` | Xem chi tiết đơn trong trang quản trị | — |

Cả 7 Servlet đã có trong dự án. Năm Servlet đầu thuộc `order`, hai Servlet cuối thuộc `admin`. Trang đặt hàng thành công không xác nhận đã thu tiền COD.

**Mở rộng khi triển khai QR** — Thêm `PaymentServlet` tại `/payment`. GET hiển thị thông tin chuyển khoản. POST ghi nhận khách báo đã chuyển tiền. Chỉ chuyển sang `PAID` sau khi xác minh giao dịch. Khi đó tổng số tăng lên 26 Servlet.

## TV05 — Quản trị sản phẩm, kho và doanh thu

| Servlet | URL | GET | POST |
|---|---|---|---|
| `AdminProductServlet` | `/admin/products` | Xem và lọc sản phẩm | Bật hoặc ngừng bán |
| `AdminProductAddServlet` | `/admin/product-add` | Hiện form thêm sản phẩm | Lưu sản phẩm, biến thể và ảnh |
| `AdminProductEditServlet` | `/admin/product-edit` | Nạp dữ liệu vào form sửa | Cập nhật sản phẩm, biến thể và ảnh |
| `AdminInventoryServlet` | `/admin/inventory` | Xem tồn kho và lịch sử nhập xuất | Ghi phiếu nhập hoặc xuất kho |
| `AdminRevenueServlet` | `/admin/revenue` | Xem doanh thu theo khoảng ngày | — |

## Các Servlet có thể bỏ hoặc gộp

| Thành phần | Cách xử lý |
|---|---|
| `MeServlet` | Đọc thông tin người dùng từ session trong JSP. |
| `CouponServlet` | Dùng `CheckoutServlet` với `action=preview`. Giữ `CouponService`. Chỉ bỏ API cũ khi không còn nơi gọi. |
| `InventoryLogServlet` | Đưa lịch sử kho vào thuộc tính `logs` trong `AdminInventoryServlet`. |
| `CheckoutPreviewServlet`, `RecommendationServlet` | Dùng lần lượt `CheckoutServlet` và `HomeServlet`. |
| `CategoryServlet`, `BrandServlet` | Nạp dữ liệu bộ lọc ngay trong `ProductListServlet`. |
| `PageServlet` | Gỡ từng URL khi Servlet nghiệp vụ tương ứng được thêm. Chỉ xóa lớp sau khi chuyển hết URL xem trước. |

## Kiểm tra trước khi merge

- [ ] Mỗi URL chỉ được khai báo ở một Servlet. Kiểm tra cả `PageServlet` để tránh trùng mapping khi khởi động Tomcat.
- [ ] Phương thức, URL và tên tham số của form JSP khớp với Servlet. Dùng `getParameterValues()` cho danh sách chọn nhiều.
- [ ] Lấy ID người đăng nhập từ session. Kiểm tra quyền sở hữu dữ liệu và quyền quản trị.
- [ ] Servlet gọi Service để xử lý nghiệp vụ. DAO static quản lý transaction.
- [ ] GET và thao tác xem trước dùng `setAttribute()` rồi `forward()`. Sau POST ghi dữ liệu thành công, dùng `sendRedirect()` để tải lại trang không gửi lại form.
