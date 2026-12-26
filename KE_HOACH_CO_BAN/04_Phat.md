# TV04 · Phát · Checkout, đơn hàng, COD và tích hợp

[Kế hoạch nhóm](README.md) · [Biên bản nghiệm thu](06_Nghiem_thu.md) · Nhánh `phat`

**Bàn giao đầu tiên ngày 24/12.** Khách chọn M, ghi chú, thêm địa chỉ rồi thấy đúng tổng trước khi đặt. **Ngày 25/12** bàn giao cho Luân hai mã đơn, một đơn hoàn tất và một đơn hủy.

**Đã có** xử lý `from=cart`, `selectedIds`, `cartError`, tính thử, đặt đơn, COD, VietQR và các trang quản trị đơn. [checkout.jsp](../src/main/webapp/pages/checkout.jsp) hiện dùng liên kết bình thường đi tới địa chỉ. Nút đặt hàng vẫn có thể bật khi tổng tiền đang là dấu gạch. Dùng [hướng dẫn cũ](../HUONG_DAN_SUA_CHECKOUT_PHAT.md) từ mục 3, giữ lại các thay đổi mới về VietQR.

## 23–24/12 · Giữ thông tin trước khi đặt

- [ ] **P1.** Bàn giao thay đổi OTP cục bộ cho Long cùng danh sách file chưa được Git theo dõi. Chốt với Bình các trường `from=cart`, `selectedVariantIds`, `note`, `couponCode`. Đối chiếu lựa chọn với giỏ của phiên. Thiếu, lặp hoặc sai ID phải yêu cầu chọn lại.
- [ ] **P2.** Trong [CheckoutServlet](../src/main/java/sportshop/servlet/order/CheckoutServlet.java), nhận `action=addAddress` trước bước kiểm tra địa chỉ. JSP dùng nút gửi form có `formnovalidate`. Lưu `checkoutDraft` trong phiên gồm ID khách, các ID và số lượng, ghi chú, mã giảm, phương thức thanh toán. Chuyển đến `/addresses?from=checkout`.
- [ ] **P3.** Nhận `/checkout?resume=1&addressId=…` từ Long. Xác nhận đúng khách, đúng chủ địa chỉ, giỏ chưa đổi. Khôi phục lựa chọn và trường nhập, chọn địa chỉ mới, xóa bản nháp. Khi dữ liệu lệch, báo chọn lại. Không lấy giá hoặc tổng từ bản nháp.
- [ ] **P4.** Tách bước `preview` và xác nhận `placeOrder`. Hiện tiền hàng, giảm, phí và tổng trước khi đặt. Nếu khách sửa giỏ, mã, giá hoặc số lượng thay đổi, tính lại và yêu cầu xác nhận lại. Chỉ chuyển đến trang hoàn tất sau khi ghi thành công. Kiểm tra F5 và bấm gửi hai lần.

## 25–27/12 · Đơn hàng và quản trị

- [ ] **P5.** Giữ [OrderDAO.placeOrder](../src/main/java/sportshop/dao/order/OrderDAO.java) ghi đơn, chi tiết, thanh toán, xuất kho và xóa đúng các dòng mua trong cùng giao dịch. Kiểm tra lỗi giữa chừng cùng Luân. Sau khi đặt COD phải có đúng một `Payment` ở `UNPAID` và đơn `PENDING`.
- [ ] **P6.** Đối chiếu `/order-complete`, `/orders`, `/order-detail`, `/orders/cancel` và hai trang đơn của admin. Kiểm tra quyền xem và hủy. Admin chuyển `PENDING → CONFIRMED → SHIPPING → COMPLETED`. Chỉ bước cuối nhận `confirmCod=true`. Hủy khi `PENDING` và chưa thu, hoàn một lần. Chuyển sai bước hoặc lặp không làm đổi kho và `paidAt`.
- [ ] **P7.** [OrderServlet](../src/main/java/sportshop/servlet/order/OrderServlet.java) chưa đọc bộ lọc, [AdminOrderServlet](../src/main/java/sportshop/servlet/admin/AdminOrderServlet.java) mới đọc `status`. Nối `keyword`, `status`, `month` theo ngày đặt cho cả hai, giữ phạm vi khách hiện tại. Hiện lại lựa chọn và thông báo khi không có kết quả.
- [ ] **P8.** Kiểm tra B07 với Long. Ghi lại giá mua và địa chỉ của đơn, sửa sổ địa chỉ và giá sản phẩm rồi tải lại cả hai trang chi tiết. Long giữ bản ghi địa chỉ đã dùng. Phát xác nhận thông tin đơn cũ vẫn đúng, kể cả người nhận và điện thoại.
- [ ] **P9.** Nếu VietQR đang bật, kiểm tra bằng dữ liệu thử. Chỉ admin xác nhận đã đối chiếu mới chuyển sang đã thu. Khi cấu hình thiếu, COD vẫn chạy được. Giữ đường vào `/payment-qr` đúng chủ đơn. Không cần chuyển tiền thật.

## Bằng chứng hoàn thành

Điều phối **C01–C10** ngày 25 và **B05, B07–B10** ngày 27–28. Ghi commit chung, hai mã đơn, trạng thái, `paidAt`, tổng tiền, giỏ còn lại và đối chiếu kho. Tổng hợp lỗi theo người nhận và chạy lại ca liên quan trước khi chốt.

**Đối chiếu việc cũ** · [Phiếu giai đoạn 1 của Phát](../GIAI_DOAN_1/04_Phat_Don_hang_COD.md) · `git show b9401a1:ke-hoach-29-12/TV04_Don_hang.md` · `git show cbe5419:docs/TV04_Order.md`.
