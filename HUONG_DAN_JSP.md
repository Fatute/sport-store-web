# SportShop · Ghép Servlet với JSP

Chạy ứng dụng trên Tomcat 10.1 bằng Java 21. Mở đường dẫn gốc của ứng dụng để vào trang chủ. Nếu triển khai file `sport-store-web.war` theo tên mặc định, đường dẫn là `/sport-store-web/`.

## Chuyển một trang từ xem trước sang dùng dữ liệu thật

1. Tìm URL trong `src/main/java/sportshop/servlet/PageServlet.java`. Đây là Servlet chỉ dành cho GET xem giao diện, không đăng nhập, truy vấn database hay lưu form. Bỏ URL đó khỏi danh sách trước khi khai báo cùng URL trên Servlet nghiệp vụ.
2. Trong Servlet nghiệp vụ, kiểm tra session và quyền, gọi Service, gắn DTO bằng `request.setAttribute` rồi forward sang JSP. Không đặt dữ liệu cá nhân vào biến dùng chung của Servlet. Bảo vệ các URL quản trị trước khi nối dữ liệu thật.
3. Với POST, đọc UTF-8 trước khi lấy tham số, kiểm tra quyền và token CSRF, gọi Service rồi redirect khi thành công. Nếu có lỗi, nạp lại dữ liệu của trang, đặt thuộc tính `error` và forward. Header dùng chung hiển thị `error` và `success`.

Ví dụ trong `doGet` sau khi đã lấy `customerId` từ phiên đăng nhập

```java
request.setAttribute("orders", orderService.listOrders(customerId));
request.getRequestDispatcher("/pages/order.jsp").forward(request, response);
```

## Dữ liệu cho từng trang

Tất cả tên file bên dưới tính từ `src/main/webapp/pages/`. Dùng các tên trong cột cuối làm khóa của `request.setAttribute`. Các DTO dạng record được đọc bằng accessor, ví dụ `${order.orderId()}`.

| GET | JSP | Thuộc tính |
|---|---|---|
| `/home` | home.jsp | `bestsellers`, `recommendations`, `products` là danh sách ProductCardResponse |
| `/products` | products.jsp | `products` là danh sách ProductCardResponse, dùng `page.items()` nếu Service trả PageResponse |
| `/product-detail?productId=...` | product-detail.jsp | `product` là ProductDetailResponse, `reviews` là ReviewPageResponse |
| `/login`, `/register`, `/forgot-password`, `/reset-password` | File JSP cùng tên | Form gửi POST về URL tương ứng |
| `/profile` | profile.jsp | `profile` là ProfileResponse |
| `/preferences` | preferences.jsp | `preferences` là PreferencesResponse, `brands` là danh sách BrandResponse |
| `/addresses` | addresses.jsp | `addresses` là danh sách AddressResponse |
| `/cart` | cart.jsp | `cart` là CartResponse |
| `/checkout` | checkout.jsp | `cart`, `addresses`, `preview` là CheckoutResponse sau khi tính lại |
| `/orders`, `/admin/orders` | order.jsp, admin/orders.jsp | `orders` là danh sách OrderSummaryResponse |
| `/order-detail`, `/order-complete`, `/admin/order-detail` | File JSP cùng tên | `order` là OrderDetailResponse. Lấy `orderId` từ query và kiểm tra quyền xem đơn |
| `/admin/products`, `/admin/product-add`, `/admin/product-edit` | File JSP cùng tên trong admin | `products` là danh sách ProductDetailResponse, `product` là sản phẩm đang sửa, `categories` là danh sách CategoryResponse |
| `/admin/inventory` | admin/inventory.jsp | `stocks`, `logs`, `totalStock`, `totalImported`, `totalExported`, `lowStockCount` |
| `/admin/revenue` | admin/revenue.jsp | `revenue` là RevenueResponse, `byCategory` và `topProducts` là danh sách SalesGroupResponse |

## Form đơn hàng

- Trang giỏ hàng gửi GET tới `/checkout`. Đọc các checkbox bằng `request.getParameterValues("selectedVariantIds")`.
- POST `/checkout` có các trường `addressId`, `selectedVariantIds`, `paymentMethod`, `couponCode`, `note`. Chỉ tạo đơn khi `action=placeOrder`. Với `action=preview`, gọi `preview()` và hiển thị lại trang. Service tính giá và tồn kho.
- POST `/orders/cancel` nhận `orderId`. POST `/admin/orders` nhận `orderId`, `status` và `confirmCod`.

Các trang xem trước dùng sản phẩm minh họa từ giao diện cũ khi có `previewPage`. Các trang đơn hàng, tài khoản và quản trị cần DTO thật để hiển thị dữ liệu. Không dùng `PageServlet` thay cho Filter phân quyền hoặc Servlet xử lý POST.
