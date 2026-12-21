# SportShop · Quy tắc viết Servlet

Mỗi phương thức HTTP làm bốn việc theo thứ tự **kiểm tra quyền → đọc dữ liệu → gọi Service → trả kết quả**. Nếu có lỗi, trả lỗi một lần rồi dừng.

## 1. Mỗi lớp làm gì?

| Thành phần | Việc cần làm |
|---|---|
| Filter | Kiểm tra đăng nhập và quyền cho các URL được bảo vệ. Khi từ chối, trả lỗi rồi dừng trước khi gọi `chain.doFilter`. |
| Servlet | Đọc session, query hoặc JSON, gọi Service và chọn mã HTTP. |
| Request DTO | Chứa các trường khách được phép gửi. |
| Service | Kiểm tra quyền sở hữu tài nguyên, kiểm tra nghiệp vụ, tính tiền và tạo Response DTO. |
| DAO | Thực hiện truy vấn và quản lý toàn bộ transaction, kể cả rollback. Giữ các phương thức DAO static hiện có. |
| Response DTO, JsonUtil | Chỉ trả các trường giao diện cần. Dùng `JsonUtil.toJson(data)` để ghi JSON. |

Không import DAO, DBUtil hoặc JPA trong Servlet. Giữ Service dùng chung ở field `private final` nếu Service không lưu trạng thái từng người. Đặt ID người dùng, request, DTO và kết quả trong biến cục bộ của từng phương thức.

## 2. Cách viết từng phần của Servlet

1. **Khai báo** — Dùng `jakarta.servlet`, kế thừa `HttpServlet`. Đặt tên theo chức năng như `CartServlet`. Viết `@WebServlet("/api/cart")`, không thêm tên ứng dụng hoặc query vào annotation.
2. **Session** — Dùng `req.getSession(false)` khi kiểm tra đăng nhập. Lấy ID và quyền từ session do máy chủ tạo. Không lấy danh tính người thực hiện từ JSON hoặc query. Chỉ tạo phiên khi cần, đổi ID phiên sau đăng nhập và hủy phiên khi đăng xuất.
3. **Đầu vào** — Dùng `req.getParameter("productId")` cho query. Với JSON, đặt UTF-8 trước khi đọc, đọc body một lần vào Request DTO. Kiểm tra body rỗng, JSON sai và số không hợp lệ trước khi gọi Service.
4. **Gọi Service** — Truyền ID và DTO hoặc tham số cần thiết. Không truyền `req`, `resp` hay `HttpSession`. Ví dụ, Servlet đặt hàng gọi `checkoutService.placeOrder(customerId, body)` một lần. Service và DAO phụ trách các bước lưu đơn, trừ kho, tạo COD và cập nhật giỏ.
5. **Phản hồi** — Chọn mã HTTP, đặt kiểu nội dung trước khi lấy writer. Trả DTO trực tiếp hoặc `ErrorResponse(code, message)`. Không trả entity JPA, mật khẩu, SQL hoặc stack trace.

| Phương thức | Đọc dữ liệu | Ví dụ | Thành công |
|---|---|---|---|
| `doGet` | Query hoặc session | `GET /api/products/detail?productId=P01` | 200 + DTO |
| `doPost` | JSON | `POST /api/orders` | 201 khi tạo đơn, 200 khi chỉ xem trước |
| `doPut` | JSON | `PUT /api/cart` với `{"variantId":"V01","quantity":2}` | 200 + giỏ mới |
| `doDelete` | ID trên URL | `DELETE /api/cart?variantId=V01` | 200 + giỏ mới hoặc 204 nếu không có body |

Không dùng GET để thay đổi dữ liệu. Với 204, chỉ đặt status và kết thúc. Danh sách rỗng trả 200 với danh sách rỗng.

## 3. Mẫu đọc giỏ hàng

Đoạn này đặt trong `CartServlet` hiện có, thay các phần tương ứng. Dùng `customerId` theo mã giỏ hàng hiện tại. Import thêm `sportshop.util.JsonUtil` và `sportshop.dto.common.ErrorResponse`.

```java
private final CartService cartService = new CartService();

@Override
protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    HttpSession session = req.getSession(false);
    String customerId = session == null ? null : (String) session.getAttribute("customerId");
    if (customerId == null || customerId.isBlank()) {
        writeJson(resp, 401, new ErrorResponse("UNAUTHORIZED", "Chưa đăng nhập"));
        return;
    }

    CartResponse data = cartService.getCart(customerId);
    writeJson(resp, 200, data);
}

private void writeJson(HttpServletResponse resp, int status, Object data) throws IOException {
    resp.setStatus(status);
    resp.setContentType("application/json;charset=UTF-8");
    resp.getWriter().write(JsonUtil.toJson(data));
}
```

### Ví dụ đọc JSON khi thêm sản phẩm

Đặt đoạn sau trong `doPost` sau khi kiểm tra session. Import `com.google.gson.Gson` và `com.google.gson.JsonParseException`. Dự án hiện có `JsonUtil.toJson` để ghi JSON. Ví dụ dùng Gson để đọc `CartItemRequest` vì chưa có `JsonUtil.fromJson`.

```java
req.setCharacterEncoding("UTF-8");
try {
    CartItemRequest body = new Gson().fromJson(req.getReader(), CartItemRequest.class);
    if (body == null) {
        writeJson(resp, 400, new ErrorResponse("BAD_REQUEST", "Thiếu dữ liệu giỏ hàng"));
        return;
    }
    CartResponse data = cartService.addToCart(customerId, body.variantId(), body.quantity());
    writeJson(resp, 200, data);
} catch (JsonParseException e) {
    writeJson(resp, 400, new ErrorResponse("BAD_REQUEST", "JSON không hợp lệ"));
} catch (CartService.NotFoundException e) {
    writeJson(resp, 404, new ErrorResponse("NOT_FOUND", "Không tìm thấy biến thể"));
} catch (CartService.OutOfStockException e) {
    writeJson(resp, 409, new ErrorResponse("OUT_OF_STOCK", "Số lượng vượt tồn kho"));
} catch (IllegalArgumentException e) {
    writeJson(resp, 400, new ErrorResponse("BAD_REQUEST", "Kiểm tra mã biến thể và số lượng"));
}
```

## 4. Phân công theo kế hoạch nhóm

Đây là các API cần triển khai hoặc hoàn thiện. Hiện thư mục Servlet mới có `CartServlet`, `CouponServlet` và `ReviewServlet`, cả ba còn phần đọc hoặc ghi JSON cần hoàn thiện.

| Thành viên | API và Service | Điểm cần kiểm tra |
|---|---|---|
| TV1 · Tài khoản | `/api/auth/register`, `/login`, `/me`, `/logout` cùng tiền tố `/api/auth`. Gọi `AuthService` cho đăng ký, đăng nhập và lấy hồ sơ. | Kiểm tra đăng nhập sai, đăng xuất rồi gọi lại API riêng tư. Thống nhất key session với các nhóm. |
| TV2 · Sản phẩm | GET `/api/products` và `/api/products/detail`. Gọi `ProductService.listProducts` hoặc `getProductDetail`. | Cho khách chưa đăng nhập xem. Kiểm tra phân trang, thiếu ID và sản phẩm không tồn tại. |
| TV3 · Khách hàng, địa chỉ và giỏ | `/api/cart` gọi `CartService`. GET và POST `/api/addresses` gọi `AddressService`. | Kiểm tra thêm, sửa, xóa, vượt tồn và truy cập địa chỉ của khách khác. |
| TV4 · Giảm giá và đơn hàng | `/api/coupons/validate`, `/api/orders/preview`, `/api/orders`, `/api/orders/detail`. Gọi `CouponService`, `CheckoutService`, `OrderService`. | Xem trước không tạo đơn. Máy chủ tính tiền. Khách chỉ xem và hủy đơn của mình. |
| TV5 · Quản trị và kho | `/api/admin/inventory` và `/api/admin/inventory/logs`. Gọi `InventoryService.listStock`, `adjustStock`, `listLogs`. | Kiểm tra quyền admin trước khi ghi kho. Thử tài khoản khách và xuất vượt tồn. |

**Đánh giá sản phẩm.** Với `/api/reviews`, dùng `ReviewService.list(productId)` để xem. Khi thêm, sửa hoặc xóa, lấy `userId` từ session. Thử sửa đánh giá của tài khoản khác để kiểm tra quyền sở hữu.

**Cần thống nhất trước khi ghép đăng nhập.** Giỏ và mã giảm giá đang đọc `customerId`, đánh giá đọc `userId`. Đề xuất TV1 lưu `userId` và `role` cho mọi tài khoản, đồng thời đặt `customerId` bằng `userId` cho khách để tương thích với mã hiện tại. Với API admin, chỉ dùng `userId` làm `adminId` sau khi xác nhận quyền admin. Xóa thông tin phiên cũ khi đổi tài khoản.

## 5. Mã lỗi và kiểm tra trước khi bàn giao

| HTTP | code | Khi nào dùng |
|---|---|---|
| 400 | BAD_REQUEST | Thiếu dữ liệu, sai kiểu hoặc JSON lỗi |
| 401 | UNAUTHORIZED | Chưa đăng nhập hoặc phiên hết hạn |
| 403 | FORBIDDEN | Đã đăng nhập nhưng thiếu quyền truy cập chức năng |
| 404 | NOT_FOUND | Tài nguyên không tồn tại hoặc không thuộc người dùng đang tra cứu |
| 409 | OUT_OF_STOCK hoặc CONFLICT | Vượt tồn hoặc trạng thái đơn đã thay đổi |
| 500 | INTERNAL_ERROR | Lỗi ngoài dự kiến. Ghi log ở máy chủ và trả thông báo chung qua bộ xử lý lỗi của ứng dụng. |

- [ ] URL, HTTP method và tên trường JSON khớp với JavaScript.
- [ ] Đã thử một yêu cầu hợp lệ và một yêu cầu thiếu hoặc sai dữ liệu.
- [ ] Đã thử thiếu phiên và sai quyền nếu API cần đăng nhập.
- [ ] Mỗi nhánh chỉ ghi phản hồi một lần. Sau lỗi không tiếp tục gọi Service.
- [ ] Không còn TODO đọc hoặc ghi JSON trong API bàn giao.
