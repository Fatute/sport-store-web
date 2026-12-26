# TV01 · Long · Tài khoản, phiên và địa chỉ giao hàng

**NEWSPORTS · Giai đoạn 1**  |  **Long** · [Quang](02_Quang_San_pham.md) · [Bình](03_Binh_Gio_hang.md) · [Phát](04_Phat_Don_hang_COD.md) · [Luân](05_Luan_Kho_PostgreSQL.md)

**Kết quả cần bàn giao** — Khách mới đăng ký, tạo được địa chỉ đầu tiên và chọn được địa chỉ đó ở checkout. Đây là phần đang chặn khách mới mua hàng. Long phụ trách vì đã viết AddressService. Bình kiểm tra đường quay lại giỏ, Phát nhận dữ liệu ở checkout.

> **Trước khi chạy** — Dùng [hướng dẫn PostgreSQL của Luân](05_Luan_Kho_PostgreSQL.md) để chọn đúng DB và cấu hình máy. Các đường dẫn bắt đầu bằng `/` tính từ context của ứng dụng. Ví dụ nếu context là `/sport`, mở `/sport/home`.

## 1. Sửa theo thứ tự

| Thứ tự | File | Việc làm |
|---|---|---|
| 1 · Sửa | [PageServlet.java](../src/main/java/sportshop/servlet/PageServlet.java) | Bỏ riêng `"/addresses"` khỏi danh sách xem trước khi thêm Servlet mới. Giữ các URL khác. Hiện trang GET mở được nhưng POST trả 405. |
| 2 · Tạo | `src/main/java/sportshop/servlet/customer/AddressServlet.java` | Khai báo `@WebServlet("/addresses")`. Viết GET tải danh sách và POST thêm địa chỉ. Có đúng một Servlet nhận URL này. |
| 3 · Sửa | [addresses.jsp](../src/main/webapp/pages/addresses.jsp) | Giữ form POST, hiển thị danh sách và thông báo lỗi. Khi nhập thiếu, giữ dữ liệu hợp lệ, xuất chuỗi bằng JSTL `c:out`. Thêm đường quay lại checkout theo quy ước ở mục 3. |
| 4 · Kiểm tra | [RegisterServlet.java](../src/main/java/sportshop/servlet/auth/RegisterServlet.java), [LoginServlet.java](../src/main/java/sportshop/servlet/auth/LoginServlet.java), [LogoutServlet.java](../src/main/java/sportshop/servlet/auth/LogoutServlet.java) | Kiểm tra đăng ký xong có phiên khách, đăng nhập lại vẫn cùng ID và đăng xuất hủy phiên. |
| 5 · Kiểm tra | [AuthFilter.java](../src/main/java/sportshop/filter/AuthFilter.java), [AdminFilter.java](../src/main/java/sportshop/filter/AdminFilter.java) | Giữ bảo vệ `/addresses`. Đăng nhập bằng admin cũng có `userId`, nên kiểm tra thêm `customerId` khi thao tác dữ liệu khách. |

**Tận dụng code hiện có** — [AddressService.java](../src/main/java/sportshop/service/customer/AddressService.java) đã có `list`, `save`, `setDefault`, `delete`. Đọc [AddressRequest.java](../src/main/java/sportshop/dto/auth/AddressRequest.java) và [AddressResponse.java](../src/main/java/sportshop/dto/auth/AddressResponse.java) trước khi nối. Servlet gọi Service. DAO tự quản lý giao dịch.

## 2. Nối form với PostgreSQL

1. GET lấy session hiện tại. Chưa đăng nhập thì chuyển tới `/login` và dừng. Nếu có phiên nhưng thiếu vai trò khách, từ chối thao tác của khách.
2. Lấy `customerId` từ session, gọi `addressService.list(customerId)`, gán request attribute `addresses` rồi forward tới `/pages/addresses.jsp`.
3. POST đọc UTF-8 và tạo DTO theo đúng thứ tự dưới đây. Checkbox bỏ trống được hiểu là `false`.

```java
AddressRequest input = new AddressRequest(
    request.getParameter("recipientName"),
    request.getParameter("phone"),
    request.getParameter("streetAddress"),
    request.getParameter("city"),
    "true".equals(request.getParameter("isDefault"))
);
AddressResponse saved = addressService.save(customerId, null, input);
```

4. `null` ở vị trí `addressId` có nghĩa là tạo mới. Dùng `saved.addressId()` để chọn địa chỉ vừa lưu. Khi thành công, redirect để F5 không gửi lại form. Khi dữ liệu sai, tải lại danh sách, đặt `error` rồi forward. Lỗi quyền sở hữu trả 403.
5. Đăng ký khách A qua web bằng email thử `khach-a@example.test`. Thêm địa chỉ rồi kiểm tra trên đúng DB. Nếu dùng email khác, thay điều kiện trong câu SQL.

```sql
SELECT u.user_id, c.user_id IS NOT NULL AS la_khach,
       a.address_id, a.city, a.is_default
FROM users u
LEFT JOIN customers c ON c.user_id = u.user_id
LEFT JOIN addresses a ON a.user_id = c.user_id
WHERE u.email = 'khach-a@example.test';
```

Cần thấy `la_khach = true` và `address_id` có giá trị sau khi lưu. Nếu chỉ có bản ghi khách, kiểm tra POST có tới AddressServlet hay vẫn bị PageServlet nhận. Nếu DB có địa chỉ nhưng trang trống, kiểm tra tên `addresses` và đúng session.

## 3. Nối với các bạn

| Đầu mối | Thống nhất trước khi ghép |
|---|---|
| Bình | Phiên khách gồm `userId`, `customerId` và `role=CUSTOMER`. Gửi một ID thử để Bình kiểm tra giỏ theo tài khoản. Không truyền ID khách qua hidden input. |
| Phát | Phát giữ lựa chọn checkout trong session theo khóa đề xuất `checkoutDraft`. Link thêm địa chỉ dùng `/addresses?from=checkout`. Long giữ `from` qua form, sau khi lưu chuyển về `/checkout?resume=1&addressId=...` với ID đã mã hóa URL. Chỉ chấp nhận đích nội bộ cố định. Đi từ trang tài khoản thì quay về `/addresses`. |
| Quang | Sau đăng nhập và đăng ký, trang đích `/home` phải lên được. Thử vào chi tiết một sản phẩm và thêm giỏ sau khi đăng nhập. |
| Luân | Xác nhận đang dùng cùng database hoặc cùng bộ dữ liệu. Thử với một admin được cấp riêng và hai khách tạo qua web. |

## 4. Nghiệm thu trước khi báo xong

- [ ] Khách A đăng ký, tạo địa chỉ đầu tiên, F5 không nhân đôi. Đăng xuất rồi đăng nhập lại vẫn còn địa chỉ.
- [ ] Tạo thêm địa chỉ mặc định, chỉ còn một địa chỉ mặc định. Bỏ trống điện thoại thì báo lỗi và không ghi thêm dòng.
- [ ] Từ checkout chỉ chọn size M, đi thêm địa chỉ rồi trở về. Size M và địa chỉ mới vẫn được chọn.
- [ ] Khách B không thấy và không dùng được địa chỉ của A. Khách thường không vào được `/admin/orders`.
- [ ] Gửi Phát mã địa chỉ thử, kết quả GET/POST và phiên bản nhánh đã chạy. Không gửi mật khẩu, cookie hay địa chỉ cá nhân.

**Để sau** — Hồ sơ đầy đủ, sở thích, OTP, đổi mật khẩu và giao diện quản lý địa chỉ nâng cao.
