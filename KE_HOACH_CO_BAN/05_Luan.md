# TV05 · Luân · PostgreSQL, quản trị sản phẩm, kho và doanh thu

[Kế hoạch nhóm](README.md) · [Biên bản nghiệm thu](06_Nghiem_thu.md) · Nhánh `luan`

**Bàn giao đầu tiên ngày 23/12.** Một thành viên khác có thể tự chạy ứng dụng với PostgreSQL, thấy ảnh và hai size của sản phẩm GD1, đăng nhập được bằng admin thử, nhập hàng và kiểm tra tồn.

**Đã có** các [Servlet quản trị](../src/main/java/sportshop/servlet/admin/), form sản phẩm nhiều biến thể, nhật ký kho và báo cáo. Git chỉ có tệp `src/main/resources/persistence.xml` rỗng ở phần cấu hình DB ứng dụng. [DBUtil](../src/main/java/sportshop/util/DBUtil.java) cần `sportshopPU`. [Cấu hình bỏ qua file](../.gitignore) loại cấu hình thật, `test-data` và ảnh thử khỏi bản clone.

## 23–24/12 · Dựng môi trường và bàn giao dữ liệu

- [ ] **K1.** Từ [hướng dẫn PostgreSQL giai đoạn 1](../GIAI_DOAN_1/05_Luan_Kho_PostgreSQL.md), chuẩn bị `scripts/postgres/persistence.example.xml` với thông tin giả, `seed_gd1.sql` và hướng dẫn cho JDK 21, Tomcat 10.1, PostgreSQL 17. Ghi rõ đường dẫn cục bộ `src/main/resources/META-INF/persistence.xml`, context và cách cấp admin thử riêng.
- [ ] **K2.** Dùng DB thử riêng. Ghi cách tạo schema lần đầu, chuyển về `database.action=none` và nạp dữ liệu đúng một lần. Kiểm tra khóa ngoại đánh giá và một thanh toán mỗi đơn. [Migration hiện có](../migrations/add_payment_review_fks.sql) chỉ bổ sung ràng buộc. Tránh đặt lại dữ liệu chung hoặc đưa mật khẩu và WAR chứa cấu hình lên Git.
- [ ] **K3.** Giao Quang `GD1-P`, `GD1-V1` size M tồn 10, `GD1-V2` size L ban đầu tồn 0, cùng giá 200.000đ. Dùng ảnh `images/shirt-green.svg` với context thực tế. Chuẩn bị thêm ba mã giảm theo B05 cùng Bình. Khách A, B phải tự tạo trên web.
- [ ] **K4.** Đợi Quang và Bình xác nhận đã thử chặn mua L, sau đó nhập **3 L** qua `/admin/inventory`. Kiểm tra nhật ký, tải lại trang và đối chiếu size có thể chọn. Gửi thời điểm nhập và số dư để nhóm bắt đầu C04.

## 25–27/12 · Kiểm chứng thao tác quản trị

- [ ] **K5.** Cùng Phát theo dõi hai đơn. Tìm `ORDER:<mã đơn>` và `CANCEL_ORDER:<mã đơn>` trong nhật ký. Tồn M phải đi qua **10 → 8 → 6 → 8**. Hủy lặp vẫn là 8. L vẫn còn 3. Giữ khóa biến thể và giao dịch chung giữa [OrderDAO](../src/main/java/sportshop/dao/order/OrderDAO.java) và [InventoryLogDAO](../src/main/java/sportshop/dao/admin/InventoryLogDAO.java).
- [ ] **K6.** Thử danh sách, tìm và chuyển trang, thêm, sửa, ngừng bán rồi bán lại ở `/admin/products`. Dùng [ProductFormServlet](../src/main/java/sportshop/servlet/admin/ProductFormServlet.java) với hai SKU khác giá và ảnh có sẵn. Kiểm tra trùng SKU, giá sai, đổi ảnh chính và giữ ảnh phụ. Hàng đã giao dịch cần giữ lịch sử. Quang xác nhận ở trang khách.
- [ ] **K7.** Trên [inventory.jsp](../src/main/webapp/pages/admin/inventory.jsp), thử phiếu nhập, xuất, số lượng 0 và xuất vượt tồn. Kiểm tra tìm theo SKU, trạng thái hết và sắp hết, khoảng ngày, nhật ký sau F5. Thử cùng Phát hai khách mua đơn vị cuối trên một SKU riêng.
- [ ] **K8.** Đối chiếu `/admin/revenue` với thời điểm `paidAt`, chỉ tính `COMPLETED` và `PAID`. Kiểm tra ngày đầu, cuối kỳ, ngày không thu và khoảng ngày sai. [AdminRevenueServlet](../src/main/java/sportshop/servlet/admin/AdminRevenueServlet.java) tính thực thu theo kỳ, còn danh mục, hãng và sản phẩm bán chạy lấy toàn kỳ. Ghi rõ kỳ và tiền hàng trước giảm giá, phí giao trên giao diện. Phân tích sâu theo hãng có thể làm sau.

## 28/12 · Bàn giao bản chạy

Nhờ một người khác làm lại C01 bằng đúng tài liệu vừa chuẩn bị. Gửi kết quả **C01, C03, C07–C10, B04, B05, B09, B10**, gồm cách dựng lại dữ liệu, ảnh nhập L, nhật ký hai đơn, tăng thực thu 430.000đ và số dư cuối. Nêu rõ commit, DB thử và context dùng khi báo cáo.

**Đối chiếu việc cũ** · [Phân công Servlet quản trị](../DANH_SACH_SERVLET.md) · `git show b9401a1:ke-hoach-29-12/TV05_Kho_thong_ke.md` · `git show cbe5419:docs/TV05_Inventory.md`.
