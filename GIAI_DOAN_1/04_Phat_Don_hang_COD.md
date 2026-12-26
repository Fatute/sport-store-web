# TV04 · Phát · Checkout, đơn hàng và COD

**NEWSPORTS · Giai đoạn 1**  |  [Long](01_Long_Tai_khoan_Dia_chi.md) · [Quang](02_Quang_San_pham.md) · [Bình](03_Binh_Gio_hang.md) · **Phát** · [Luân](05_Luan_Kho_PostgreSQL.md)

**Mục tiêu bàn giao** — Khách mới chọn hai chiếc size M trong giỏ có cả M và L, thêm địa chỉ, thấy tổng tiền rồi đặt COD. Size L vẫn ở trong giỏ. Admin xác nhận thu tiền cho đơn đầu tiên. Đơn thứ hai được hủy và hoàn kho đúng một lần.

**Bắt đầu bằng hai file** — [CheckoutServlet.java](../src/main/java/sportshop/servlet/order/CheckoutServlet.java) và [checkout.jsp](../src/main/webapp/pages/checkout.jsp). Làm P1 ngay cả khi chưa nhận được trang địa chỉ của Long. Các mục dưới đây là kế hoạch và tiêu chí kiểm thử, chưa phải tính năng đã hoàn thành.

## 1. Việc cần làm theo thứ tự

| Ưu tiên | Việc của Phát | Điều kiện để chuyển bước |
|---|---|---|
| P1 · Làm ngay | Sửa cách nhận và hiển thị dòng giỏ đã chọn | Chọn 0, 1 hoặc 2 dòng đều hiển thị đúng. Không tự mua thêm dòng khác. |
| P2 · Ghép với Long | Giữ lựa chọn khi chuyển trang thêm địa chỉ | Khách mới thêm được địa chỉ, quay lại vẫn đúng size, ghi chú và địa chỉ vừa tạo. |
| P3 · Ghép với Bình và Luân | Hiện tổng trước khi đặt, kiểm tra ghi đơn và số dư | Preview không ghi. Đặt thành công có một mã đơn và một thanh toán chưa thu. |
| P4 · Nghiệm thu | Kiểm tra lịch sử, quyền, COD và hủy đơn | Có hai mã đơn thử, kết quả trong PostgreSQL khớp giao diện và nhật ký kho. |

### P1. Nhận đúng hàng từ giỏ

**Hiện trạng.** GET chỉ nạp giỏ và địa chỉ. JSP tự đánh dấu toàn bộ khi thiếu `selectedVariantIds`. Trình duyệt cũng bỏ trường này khi khách bỏ chọn hết. Vì vậy cần phân biệt hai cách vào trang.

- [ ] Trong `doGet()`, lấy `customerId` từ session. Đọc `from` và `getParameterValues("selectedVariantIds")`. Tải giỏ một lần, so ID với `cart.items()` của khách. Khi có ID lạ, trùng hoặc rỗng, báo chọn lại.
- [ ] Với `from=cart` và không có dòng nào, quay lại giỏ kèm thông báo một lần. Đề xuất khóa session `cartError` để Bình đọc, gán vào request `error` rồi xóa. Mở trực tiếp `/checkout` thì hiện danh sách để khách tự chọn.
- [ ] Trong `showCheckout()`, truyền danh sách hợp lệ bằng request attribute `selectedIds`, luôn có giá trị kể cả danh sách rỗng. Giữ `cart` và `addresses`. Trong JSP bỏ biến `selected` dựa trên `paramValues`, chỉ đánh dấu dòng khi `selectedIds.contains(item.variantId())`.
- [ ] Khi POST lỗi, nạp lại giỏ, địa chỉ và các trường còn hợp lệ trước khi forward. Dùng `error` để header hiển thị thông báo. Kiểm tra trường hợp bỏ chọn hết ngay trên checkout.

**Thử nhanh khi Bình chưa ghép form** — Đăng nhập bằng khách đã có cả hai size trong giỏ. Mở các đường dẫn sau, thêm context ứng dụng phía trước và thay mã nếu dùng dữ liệu khác.

| Đường dẫn | Mong đợi |
|---|---|
| `/checkout?from=cart` | Về giỏ, báo cần chọn sản phẩm |
| `/checkout?from=cart&selectedVariantIds=GD1-V1` | Chỉ M được chọn |
| `/checkout?from=cart&selectedVariantIds=GD1-V1&selectedVariantIds=GD1-V2` | Cả M và L được chọn |
| `/checkout` | Cho tự chọn, chưa đánh dấu dòng nào |

### P2. Đi thêm địa chỉ rồi quay lại

**Hiện trạng.** Link đến `/addresses` không mang theo thay đổi trên form. [PageServlet](../src/main/java/sportshop/servlet/PageServlet.java) chỉ xem trước địa chỉ. Long chịu trách nhiệm thay bằng Servlet có GET và POST. Phát làm hai đầu đi và về tại checkout.

1. Đổi link thành nút trong form checkout với `name="action" value="addAddress" formnovalidate`. Xử lý action này trong `doPost()` trước khi gọi preview hoặc đặt đơn vì khách chưa có `addressId`.
2. Lưu tạm `checkoutDraft` trong session gồm `customerId`, ID và số lượng đã chọn, `note`, `couponCode`. Chỉ lưu lúc cần rời trang. Không lưu Entity, giá hoặc tổng thanh toán. Redirect tới `/addresses?from=checkout`.
3. Long lưu địa chỉ rồi redirect về `/checkout?resume=1&addressId=...`. Trong GET kiểm tra đúng khách, địa chỉ thuộc danh sách của khách và số lượng trong giỏ chưa đổi. Nếu bản nháp hết hạn hoặc dữ liệu lệch, báo chọn lại.
4. Khôi phục `selectedIds`, `selectedAddressId`, `note` và `couponCode` qua request. JSP đọc các giá trị này thay cho việc chỉ đọc `param.*`. Ưu tiên địa chỉ vừa tạo, sau đó mới đến mặc định. Dùng `c:out` cho chuỗi người dùng nhập. Xóa bản nháp sau khi khôi phục hoặc khi phiên không còn hợp lệ.

### P3. Tính tiền và đặt đơn

- [ ] Dùng lại [CheckoutRequest](../src/main/java/sportshop/dto/order/CheckoutRequest.java) theo thứ tự `addressId, selectedVariantIds, paymentMethod, couponCode, note`. Giai đoạn này thử `COD`, mã giảm để trống. Không lấy giá hoặc ID khách từ form.
- [ ] Hiện tổng tiền trước khi khách xác nhận. Hiện tại tổng là dấu gạch khi chưa có `preview` nhưng vẫn có thể bấm đặt. Cách đơn giản với JSP là cho chỉnh lựa chọn rồi bấm **Tính lại**. Khi có kết quả, hiện phần xác nhận đúng các dòng vừa tính và nút **Đặt hàng**. Có đường quay lại để sửa. Chưa có địa chỉ thì hướng dẫn thêm địa chỉ.
- [ ] POST `action=preview` gọi `checkoutService.preview(...)`, gán `preview` rồi forward. POST `action=placeOrder` gọi `checkoutService.placeOrder(...)` để máy chủ tính lại. Thành công mới redirect tới `/order-complete?orderId=...`. Không tự tạo thanh toán lần hai.
- [ ] Giữ [CheckoutService](../src/main/java/sportshop/service/order/CheckoutService.java) kiểm tra chủ địa chỉ, dòng giỏ, trạng thái bán, giá và tồn. Chỉ sửa Service khi tái hiện được lỗi. Khi hết hàng hoặc giỏ thay đổi, bỏ kết quả tính cũ và yêu cầu kiểm tra lại.

### P4. Rà lại các trang đơn hàng đã có

| Luồng | File Phát kiểm tra | Tiêu chí |
|---|---|---|
| Trang hoàn tất | [OrderCompleteServlet](../src/main/java/sportshop/servlet/order/OrderCompleteServlet.java), [order-complete.jsp](../src/main/webapp/pages/order-complete.jsp) | Đúng mã đơn và tổng. COD mới đặt vẫn là `UNPAID`. F5 không tạo thêm đơn. |
| Lịch sử và chi tiết | [OrderServlet](../src/main/java/sportshop/servlet/order/OrderServlet.java), [OrderDetailServlet](../src/main/java/sportshop/servlet/order/OrderDetailServlet.java), [order.jsp](../src/main/webapp/pages/order.jsp), [order-detail.jsp](../src/main/webapp/pages/order-detail.jsp) | Khách khác không xem được đơn. Ẩn các bộ lọc chưa xử lý nếu còn hiện. |
| Hủy | [OrderCancelServlet](../src/main/java/sportshop/servlet/order/OrderCancelServlet.java), [OrderService](../src/main/java/sportshop/service/order/OrderService.java) | POST `/orders/cancel` lấy `orderId`. Chỉ chủ đơn được hủy đơn của mình khi còn `PENDING`. Lần hủy sau không hoàn lần hai. |
| Quản trị | [AdminOrderServlet](../src/main/java/sportshop/servlet/admin/AdminOrderServlet.java), [AdminOrderDetailServlet](../src/main/java/sportshop/servlet/admin/AdminOrderDetailServlet.java), [orders.jsp](../src/main/webapp/pages/admin/orders.jsp), [order-detail.jsp](../src/main/webapp/pages/admin/order-detail.jsp) | Khách thường bị từ chối. Admin POST `orderId`, `status`, chỉ thêm `confirmCod=true` khi hoàn tất. Kiểm tra cả yêu cầu thiếu xác nhận. |

## 2. Giữ cách quản lý giao dịch đã khôi phục

Phát sửa luồng Servlet và JSP trước. DAO tự quản lý giao dịch JPA như bản `32ba958`. Giữ nguyên các điểm ghi chung dưới đây để lỗi ở bước sau có thể hoàn tác bước trước.

| Nghiệp vụ | Điểm ghi dữ liệu | Điều cần tránh |
|---|---|---|
| Đặt hàng | [OrderDAO.placeOrder](../src/main/java/sportshop/dao/order/OrderDAO.java) lưu đơn, thanh toán, khóa dòng giỏ, trừ kho và xóa dòng đã mua. | Không tách thành các lần gọi DAO tự commit riêng ở Service. |
| Hủy đơn | `OrderDAO.cancelOrder` khóa đơn, kiểm tra trạng thái và gọi [InventoryLogDAO](../src/main/java/sportshop/dao/admin/InventoryLogDAO.java) để hoàn kho bằng cùng EntityManager. | Không ghi thêm một phiếu nhập thủ công khi hủy. |
| Thu COD | [AdminOrderService](../src/main/java/sportshop/service/order/AdminOrderService.java) → [PaymentService](../src/main/java/sportshop/service/order/PaymentService.java) → [PaymentDAO.confirmCodAndCompleteOrder](../src/main/java/sportshop/dao/order/PaymentDAO.java). | Không cập nhật riêng `COMPLETED` trước khi thu tiền. |

## 3. Chốt với bốn thành viên

| Bạn | Phát cần nhận | Phát bàn giao lại |
|---|---|---|
| Bình | Form GET có `from=cart`, ID lặp theo từng dòng và cách hiện `cartError`. | Kết quả thử 0, 1, 2 dòng và giỏ còn lại sau đặt. |
| Long | Phiên `customerId`, địa chỉ thật của khách và redirect `resume=1`. | URL đi thêm địa chỉ và kết quả khôi phục size, ghi chú. |
| Quang | Bản build sạch sau khi sửa helper sản phẩm, mã biến thể và giá. | Đối chiếu giá từng size ở chi tiết, giỏ và đơn. |
| Luân | [PostgreSQL và dữ liệu thử](05_Luan_Kho_PostgreSQL.md), tài khoản admin thử. V1 tồn 10, V2 cần nhập 3 sau khi thử hết hàng. | Hai mã đơn, số lượng xuất và hoàn, trạng thái thanh toán. |

**Khi đang chờ** — Nếu lỗi `ProductServletHelper` còn chặn build, chuyển thông báo lỗi cho Quang. Phát vẫn có thể hoàn thành P1 và phần nhận dữ liệu P2. Khi đã build được nhưng Long chưa nối xong, thử P3 bằng khách có sẵn địa chỉ. Chỉ đánh dấu hoàn thành khi khách mới đi được toàn bộ luồng.

## 4. Đối chiếu dữ liệu thật

Thay mọi `THAY_MA_DON` bằng ID lấy từ trang hoàn tất. Một đơn có nhiều dòng hàng nên truy vấn đầu có thể trả nhiều dòng.

```sql
SELECT o.order_id, o.status, o.total_amount, p.payment_method,
       p.payment_status, p.paid_at, i.variant_id, i.quantity, i.unit_price
FROM orders o
JOIN order_items i ON i.order_id = o.order_id
LEFT JOIN payments p ON p.order_id = o.order_id
WHERE o.order_id = 'THAY_MA_DON';

SELECT action_type, variant_id, quantity_change, note
FROM inventory_logs
WHERE note IN ('ORDER:THAY_MA_DON', 'CANCEL_ORDER:THAY_MA_DON')
ORDER BY created_at;
```

- **Đơn A** — Chọn hai chiếc V1, mỗi chiếc 200.000đ, không mã. Preview phải ra 430.000đ. Sau đặt tồn 10 → 8, chỉ V1 được xóa khỏi giỏ. Admin chuyển `PENDING → CONFIRMED → SHIPPING → COMPLETED` kèm `confirmCod=true` ở bước cuối. Kiểm tra `PAID` và `paid_at` có giá trị.
- **Đơn B** — Mua lại hai chiếc V1. Tồn 8 → 6. Hủy khi còn `PENDING` thì về 8, có đúng một lần hoàn cho biến thể này. Gửi hủy lần nữa không tăng tồn.
- **Lỗi có kiểm soát** — Cùng Luân chạy [ServiceCheck.java](../scripts/demo/ServiceCheck.java) bằng [check-transactions.ps1](../scripts/demo/check-transactions.ps1) sau khi build. Bài này dùng H2 riêng. Trên PostgreSQL thử hai khách mua cùng đơn vị cuối và kiểm tra chỉ một giao dịch thành công.

## 5. Phiếu bàn giao của Phát

Sau khi build bằng JDK 21, chạy từ thư mục có `pom.xml` trong PowerShell. Kiểm tra mã thoát của Maven trước khi dùng kết quả build.

```powershell
mvn clean package
if ($LASTEXITCODE -eq 0) { ./scripts/demo/check-transactions.ps1 }
```

Bài H2 kiểm tra DAO và Service. Các mục liên quan form, chuyển trang và phân quyền bên dưới cần thử riêng trên Tomcat với PostgreSQL thử nghiệm.

| Mục | Kết quả mong đợi | Ghi kết quả thực tế |
|---|---|---|
| Giỏ trống lựa chọn | Không tự chọn cả giỏ | ☐ |
| Khách mới tạo địa chỉ | Trở lại checkout đúng size và ghi chú | ☐ |
| Preview hai lần | Tổng 430.000đ, kho và giỏ không đổi | ☐ |
| Đơn A | V1 còn 8, V2 vẫn trong giỏ, sau thu tiền là COMPLETED và PAID | ☐ Mã đơn … |
| Đơn B | V1 từ 8 xuống 6, hủy về 8, hủy lại vẫn 8 | ☐ Mã đơn … |
| Quyền và lỗi | Khách khác không xem hoặc hủy được đơn. Không xác nhận thu tiền thì không hoàn tất. Không ghi dở khi giỏ sai số lượng. | ☐ |
| Bản chung | Ghi mã commit, máy thứ hai đã thử và lỗi còn mở | ☐ |

**Để sau** — QR, chuyển khoản, lọc lịch sử theo tháng và báo cáo nâng cao.
