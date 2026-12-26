# TV03 · Bình · Giỏ, mã giảm giá, đánh giá và trang khách hàng

[Kế hoạch nhóm](README.md) · [Biên bản nghiệm thu](06_Nghiem_thu.md) · Nhánh `binh`

**Bàn giao đầu tiên cho Phát ngày 24/12.** Giỏ có 2 chiếc M và 1 chiếc L. Chọn riêng M thì checkout nhận đúng một `variantId`, tiền hàng 400.000đ. Khi hoàn tất, L vẫn ở trong giỏ.

**Đã có** [CartServlet, ReviewServlet và CouponServlet](../src/main/java/sportshop/servlet/cart/). Form giỏ đã gửi `from=cart` và có xử lý `cartError`. Thử riêng ở tầng Service đã đạt các ca mua một phần, coupon, thêm, sửa và xóa đánh giá. Cần nối và thử lại với JSP.

## 23–24/12 · Hoàn thiện giỏ

- [ ] **G1.** Dùng `customerId` từ phiên Long cấp. Trong `CartServlet`, xử lý khi thiếu hoặc sai `action` trước khi so sánh. Kiểm tra ID, số lượng rỗng, 0, âm hoặc vượt tồn. Báo lỗi dễ hiểu và giữ giỏ cũ. `add` cộng dồn, `update` thay số lượng, `remove` xóa đúng một dòng.
- [ ] **G2.** Cùng Quang kiểm tra size, màu, số lượng và thành tiền trên [cart.jsp](../src/main/webapp/pages/cart.jsp). Bổ sung ảnh và đơn giá biến thể từ `CartItemResponse`. Gửi Long giá trị `totalUnits` để số trên header đúng sau khi thêm, xóa, mua hoặc chuyển trang.
- [ ] **G3.** Thử GET `/checkout?from=cart` với 0, 1 và 2 giá trị cùng tên `selectedVariantIds`. Giữ `couponCode` và `note`. Nếu bỏ chọn hết, cảnh báo đúng một lần. Kiểm tra cùng Phát cả trường hợp bỏ hết ngay trên checkout.
- [ ] **G4.** Sau khi Long nối địa chỉ, cùng Phát thử đi thêm địa chỉ rồi đặt M. Ghi lại giỏ trước và sau. Thử đặt lỗi để xác nhận giỏ vẫn còn nguyên cả hai dòng.

## 25–27/12 · Ghép các chức năng còn thiếu

- [ ] **G5.** Cùng Phát dùng [CouponService](../src/main/java/sportshop/service/cart/CouponService.java) làm nơi duy nhất tính giảm trên các dòng đã chọn. Thử `PACE10`, `NEWSPORTS` và `OLD20` theo B05. Tính lại khi đặt. Kiểm tra nơi gọi `/coupon` trước khi gộp hoặc bỏ đường cũ, tránh dùng lại giảm giá trong phiên cho giỏ đã thay đổi.
- [ ] **G6.** Sửa [ReviewServlet](../src/main/java/sportshop/servlet/cart/ReviewServlet.java) nhận POST `/reviews` như `AuthFilter`. Chốt với Quang ba action `add/update/delete`. Sau khi ghi, chuyển về `/product-detail?productId=…` để nạp lại cả sản phẩm và `reviews`. Xác thực điểm 1–5 và chủ đánh giá tại Service. Bổ sung cờ cho phép sửa theo phiên nếu cần vì `ReviewResponse` chỉ có tên tác giả. Không dùng tên để xác định quyền.
- [ ] **G7.** Tạo `servlet/customer/ProfileServlet.java` và `PreferencesServlet.java`. Gỡ hai URL tương ứng khỏi `PageServlet` trên bản đã ghép thay đổi của Long. Nối [profile.jsp](../src/main/webapp/pages/profile.jsp) với `getProfile/updateProfile` của [ProfileService](../src/main/java/sportshop/service/customer/ProfileService.java). Giữ email chỉ đọc, cho sửa tên, số điện thoại và ngày sinh.
- [ ] **G8.** Nối [preferences.jsp](../src/main/webapp/pages/preferences.jsp) với `getPreferences/updatePreferences`. GET nạp `preferences` và `brands` từ danh mục thật. POST dùng `getParameterValues` cho `sports`, `brands`. Bỏ chọn hết phải lưu được danh sách rỗng. Gửi Quang một ví dụ môn thể thao và `brandId` có thật để kiểm tra trang chủ.

## Bằng chứng hoàn thành

Gửi kết quả **C04–C07, B01, B02, B05, B06**, kèm ảnh giỏ trước và sau, tổng giảm, đánh giá sau khi sửa và sở thích sau khi đăng nhập lại. Bình giữ Servlet xử lý đánh giá, Quang giữ giao diện chi tiết, Long hỗ trợ Service tài khoản.

**Đối chiếu việc cũ** · [Phiếu giai đoạn 1 của Bình](../GIAI_DOAN_1/03_Binh_Gio_hang.md) · [phân công JSP](../DANH_SACH_SERVLET.md) · `git show b9401a1:ke-hoach-29-12/TV03_Gio_hang.md` · `git show cbe5419:docs/TV03_Cart.md`.
