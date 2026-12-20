# TV01 · Tài khoản, phân quyền và địa chỉ

**Bàn giao đầu tiên ngày 20/12** — Cho TV02–05 đăng nhập được bằng tài khoản thử và đọc phiên qua `GET /api/auth/me`. TV01 sở hữu cấu trúc session, bộ lọc quyền và hàm gọi API dùng chung.

## Phạm vi

- DAO: UserDAO, CustomerDAO, AdminDAO, AddressDAO. Customer và Admin dùng chung khóa userId của User.
- Trang: login, register, profile, addresses, preferences, forgot-password, reset-password.
- JavaScript: auth.js, account.js, preferences.js, recovery.js. TV01 quản lý hàm gọi API và trạng thái đăng nhập trên header trong common.js. TV03 cung cấp số lượng giỏ.
- Đặt Service trong `sportshop.service.admin`, Servlet trong `sportshop.servlet.auth`, Filter trong `sportshop.filter`.

## 1. Service · Xử lý nghiệp vụ


| Class và phương thức | Đầu ra và quy tắc |
|---|---|
| AuthService.register(RegisterRequest input) | UserResponse. Chuẩn hóa email, kiểm tra trùng, tạo ID và băm mật khẩu bằng thư viện đã thống nhất. Chỉ tạo Customer, bỏ qua role gửi lên. |
| AuthService.login(String email, String password) | UserResponse. Kiểm tra hash, lấy vai trò từ lớp Customer hoặc Admin. Thông báo chung khi đăng nhập sai. |
| AuthService.getCurrentUser(String userId) | UserResponse gồm userId, fullName, email, role. Không trả passwordHash. |
| ProfileService.getProfile(customerId), updateProfile(customerId, input) | ProfileResponse gồm fullName, phoneNumber, dateOfBirth, email. Chỉ cập nhật trường cho phép. |
| ProfileService.getPreferences(customerId), updatePreferences(customerId, sports, brands) | PreferencesResponse gồm hai mảng sports và brands. Đọc collection trước khi đóng EntityManager. |
| AddressService.list(customerId), save(customerId, addressId, input) | Danh sách hoặc AddressResponse. ID mới do server sinh. Kiểm tra người nhận, điện thoại, địa chỉ và chủ sở hữu khi sửa. |
| AddressService.setDefault(customerId, addressId), delete(customerId, addressId) | Tối đa một mặc định. Chặn xóa địa chỉ đang nằm trên đơn hàng. |
| PasswordRecoveryService.request(email), reset(token, newPassword) | Phần mở rộng. Token một lần có hạn, phản hồi yêu cầu giống nhau cho mọi email. Chỉ bật khi có dịch vụ gửi thư. |

## 2. DTO · sportshop.dto.auth

Ưu tiên đăng nhập, phiên, phân quyền và địa chỉ trước hồ sơ và khôi phục mật khẩu. Hai DTO cuối và RecoveryServlet là phần mở rộng. TV01 viết thêm hai record dùng chung trong sportshop.dto.common gồm ErrorResponse(String code, String message) và PageResponse<T>(List<T> items, int page, int size, long total). Bàn giao JsonUtil.read(request, type) và JsonUtil.write(response, status, body) cho cả nhóm. Không ghi mật khẩu hoặc token vào log.

Mỗi dòng dưới đây là chữ ký một Java record đề xuất, đặt trong file trùng tên. Request nhận JSON từ giao diện, Query nhận tham số URL, Response là dữ liệu trả cho giao diện.

```java
public record RegisterRequest(String fullName, String email, String phoneNumber, String password) {}
public record LoginRequest(String email, String password) {}
public record UserResponse(String userId, String fullName, String email, String role) {}
public record ProfileRequest(String fullName, String phoneNumber, LocalDate dateOfBirth) {}
public record ProfileResponse(String fullName, String email, String phoneNumber, LocalDate dateOfBirth) {}
public record PreferencesRequest(List<String> sports, List<String> brands) {}
public record PreferencesResponse(List<String> sports, List<String> brands) {}
public record AddressRequest(String recipientName, String phone, String streetAddress, String city, boolean isDefault) {}
public record AddressResponse(String addressId, String recipientName, String phone, String streetAddress, String city, boolean isDefault) {}
public record DefaultAddressRequest(String addressId) {}
public record ForgotPasswordRequest(String email) {}
public record ResetPasswordRequest(String token, String newPassword) {}
```

## 3. Servlet · sportshop.servlet.auth

Đọc bảng từ trái sang phải. Dấu — nghĩa là không có body, lấy ID từ URL hoặc phiên. Các dòng trùng tên Servlet triển khai trong cùng một class.

| Servlet | HTTP và URL mẫu | Đầu vào | Hàm gọi | HTTP và kết quả |
|---|---|---|---|---|
| `RegisterServlet` | `POST /api/auth/register` | `RegisterRequest` | `AuthService.register` | `201 UserResponse` |
| `LoginServlet` | `POST /api/auth/login` | `LoginRequest` | `AuthService.login` | `200 UserResponse` |
| `MeServlet` | `GET /api/auth/me` | `session.userId` | `AuthService.getCurrentUser` | `200 UserResponse` |
| `LogoutServlet` | `POST /api/auth/logout` | `session` | `session.invalidate()` | `204` |
| `ProfileServlet` | `GET /api/profile` | — | `ProfileService.getProfile` | `200 ProfileResponse` |
| `ProfileServlet` | `PUT /api/profile` | `ProfileRequest` | `ProfileService.updateProfile` | `200 ProfileResponse` |
| `PreferencesServlet` | `GET /api/preferences` | — | `ProfileService.getPreferences` | `200 PreferencesResponse` |
| `PreferencesServlet` | `PUT /api/preferences` | `PreferencesRequest` | `ProfileService.updatePreferences` | `200 PreferencesResponse` |
| `AddressServlet` | `GET /api/addresses` | — | `AddressService.list` | `200 List<AddressResponse>` |
| `AddressServlet` | `POST /api/addresses` | `AddressRequest` | `AddressService.save` | `201 AddressResponse` |
| `AddressServlet` | `PUT /api/addresses?addressId=A01` | `AddressRequest` | `AddressService.save` | `200 AddressResponse` |
| `AddressServlet` | `DELETE /api/addresses?addressId=A01` | — | `AddressService.delete` | `204` |
| `DefaultAddressServlet` | `PUT /api/addresses/default` | `DefaultAddressRequest` | `AddressService.setDefault` | `200 AddressResponse` |
| `RecoveryServlet` | `POST /api/auth/forgot-password` | `ForgotPasswordRequest` | `PasswordRecoveryService.request` | `204` |
| `RecoveryServlet` | `POST /api/auth/reset-password` | `ResetPasswordRequest` | `PasswordRecoveryService.reset` | `204` |

GET, POST, PUT, DELETE tương ứng doGet, doPost, doPut, doDelete. Khi khai báo @WebServlet, chỉ lấy phần đường dẫn trước dấu ?.

**AuthFilter** kiểm tra phiên với profile, preferences, addresses, cart, coupons, orders và thao tác ghi reviews. Cho phép đọc sản phẩm, danh mục và đánh giá công khai. **AdminFilter** bảo vệ toàn bộ /api/admin/*, kiểm tra cả phiên và vai trò. Tránh chặn login hoặc trả HTML cho API. Chặn yêu cầu ghi khác nguồn và thống nhất kiểm tra CSRF cho các API dùng cookie.

## Dữ liệu trao đổi

```json
{"userId":"C01","fullName":"Nguyễn Minh An","email":"an@example.com","role":"CUSTOMER"}
```

TV04 nhận từ GET /api/addresses các trường addressId, recipientName, phone, streetAddress, city, isDefault. Nếu giao diện tách phường và quận, ghép vào streetAddress trước khi lưu. ID thuộc session không lấy từ body.

## Nghiệm thu

- [ ] Tạo tài khoản thử mới hoặc đặt lại mật khẩu thử bằng hàm băm. Các dòng seed dùng `!disabled`, không dùng chuỗi này làm mật khẩu.
- [ ] Đăng ký hai email chỉ khác hoa thường trả 409 ở lần hai. Đăng nhập, tải lại và đăng xuất giữ đúng trạng thái.
- [ ] C01 chọn lại A01 vẫn có đúng một mặc định. C01 không sửa được A02 của C02.
- [ ] Gọi API kho khi chưa đăng nhập nhận 401, khách nhận 403, quản trị viên nhận 200.
- [ ] Chụp phản hồi /me đã che thông tin nhạy cảm và kết quả kiểm tra phân quyền.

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
