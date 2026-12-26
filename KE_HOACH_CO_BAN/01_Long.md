# TV01 · Long · Tài khoản, phân quyền và địa chỉ

[Kế hoạch nhóm](README.md) · [Biên bản nghiệm thu](06_Nghiem_thu.md) · Nhánh `long`

**Bàn giao đầu tiên cho Phát ngày 24/12.** Khách tự đăng ký, chọn hàng, tạo địa chỉ ngay từ checkout và quay về đúng đơn đang nhập. Chỉ dùng tài khoản khách tạo qua web để chứng minh luồng này.

**Đã có** đăng ký, đăng nhập, đăng xuất, hai Filter và [AddressService](../src/main/java/sportshop/service/customer/AddressService.java). Thử ở tầng Service trên H2 đã lưu được địa chỉ, chọn lại mặc định và chặn người khác đặt mặc định. [PageServlet](../src/main/java/sportshop/servlet/PageServlet.java) hiện chỉ chuyển đến JSP xem trước.

## 23–24/12 · Nối địa chỉ và phiên

- [ ] **L1.** Kiểm tra `RegisterServlet`, `LoginServlet`, `LogoutServlet` và [hai Filter](../src/main/java/sportshop/filter/). Phiên khách có `userId`, `role=CUSTOMER` và `customerId`. Admin có đường vào quản trị từ giao diện. Sau khi đổi từ khách sang admin, phiên mới không còn thông tin khách cũ.
- [ ] **L2.** Tạo `servlet/customer/AddressServlet.java`, gỡ riêng `/addresses` khỏi `PageServlet`. GET gọi `list(customerId)`, đặt thuộc tính `addresses`. POST đọc `recipientName`, `phone`, `streetAddress`, `city`, `isDefault` từ [addresses.jsp](../src/main/webapp/pages/addresses.jsp), gọi `save(customerId, null, input)`. Lấy ID khách từ phiên.
- [ ] **L3.** Giữ `from=checkout` khi gửi form và cả khi nhập sai. Thành công trả về `/checkout?resume=1&addressId=…` với ID vừa lưu đã mã hóa URL. Khi đi từ tài khoản, về `/addresses`. Chỉ dùng hai đích cố định. Khi lưu lỗi, nạp lại danh sách và giữ trường hợp lệ.
- [ ] **L4.** Cùng Phát và Bình chạy C02, C04–C06. Kiểm tra khách B không thể dùng địa chỉ A. Gửi Phát mã địa chỉ thử và ảnh sau khi quay lại, còn đúng size M, ghi chú và địa chỉ vừa tạo.

## 25–27/12 · Hoàn thiện tài khoản

- [ ] **L5.** Trên cùng trang, thêm sửa, xóa và đặt mặc định bằng `save`, `delete`, `setDefault`. Chọn lại cùng một địa chỉ vẫn đúng một mặc định. Từ chối sửa hoặc xóa dữ liệu người khác. Xóa địa chỉ chưa dùng được, địa chỉ đã gắn đơn phải được bảo toàn.
- [ ] **L6.** Xử lý cùng Phát ca B07. Đề xuất kiểm tra ràng buộc đơn trong [AddressDAO](../src/main/java/sportshop/dao/customer/AddressDAO.java). Với địa chỉ đã gắn đơn, cho lưu thông tin nhận hàng mới thành địa chỉ khác và giải thích trên form. Giữ nguyên bản ghi đơn đang tham chiếu. Phát xác nhận kết quả ở cả trang khách lẫn admin.
- [ ] **L7.** Phối hợp Bình kiểm tra `ProfileService` khi nối hồ sơ và sở thích. Bình phụ trách hai Servlet và JSP. Long phụ trách dữ liệu tài khoản và quyền. Soát email trùng khi đổi hoa thường, đăng xuất, hết phiên, đăng nhập sai và truy cập `/admin/*` bằng khách.
- [ ] **L8.** Nhận phần OTP đang sửa cục bộ từ Phát. Đối chiếu đủ `PasswordRecoveryServlet`, `PasswordRecoveryService`, `PasswordUtil`, `UserDAO`, DTO, form và `WEB-INF/reset-password.jsp`, tránh ghép riêng một phần. Git `0e5d170` vẫn dùng màn hình xem trước. Không tạo thêm Servlet trùng hai URL. Thử OTP sai, hết hạn, dùng lại, đặt lại thành công và đăng nhập bằng mật khẩu mới. Ghi riêng phần chưa thử nếu thiếu SMTP.

## Bằng chứng hoàn thành

Gửi kết quả **C02, C05, B01, B07, B08, B10**, kèm ảnh khách A sau khi đăng nhập lại, kết quả khách B bị từ chối và mã đơn có địa chỉ được giữ nguyên. Che thông tin riêng, cookie và OTP.

**Đối chiếu việc cũ** · [Phiếu giai đoạn 1 của Long](../GIAI_DOAN_1/01_Long_Tai_khoan_Dia_chi.md) · `git show b9401a1:ke-hoach-29-12/TV01_Tai_khoan.md` · `git show cbe5419:docs/TV01_User.md`.
