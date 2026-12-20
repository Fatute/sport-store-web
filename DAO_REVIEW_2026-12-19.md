# NEWSPORTS – Kết quả kiểm thử DAO ngày 19/12/2026

Nhánh `phat`, commit `e1601d2` và các thay đổi cục bộ tại thời điểm kiểm tra. Dùng Java 21, EclipseLink 5.0.2, H2 2.3.232 ở chế độ PostgreSQL, 116 dòng từ `seed_newsports.sql`. Các thao tác ghi chỉ chạy trên dữ liệu tạm. Chưa kiểm thử PostgreSQL thật, nhiều phiên đồng thời hay API.

## Kết quả cần xử lý trước khi ghép nhánh

Đã gọi 73 phương thức đọc, tính cả các phiên bản cùng tên khác tham số, trên 15 DAO hiện có. 72 lần gọi trả kết quả, một lần phát sinh ngoại lệ. Đã thử thêm các thao tác ghi và truy vấn lại dữ liệu. Một hàm chạy hết vẫn có thể ghi sai hoặc bỏ qua lỗi.

| Phiên bản | Kết quả kiểm tra hai DAO khác nhau giữa máy và Git |
|---|---|
| Bản đang làm việc | Chỉ còn StatisticsDAO.getLowStockProducts lỗi khi truy vấn |
| Thay hai file DAO bằng bản từ e1601d2 trong môi trường tạm | StatisticsDAO lỗi getTopSellingVariants, getTopSellingProducts, getLowStockProducts, getRevenueByCategory, getRevenueByBrand. OrderItemDAO lỗi findByVariantId |

Các thay đổi cục bộ sửa đường dẫn JPQL chưa được commit. Khi ghép nhánh, đối chiếu `git diff` của hai file. Bản cũ dùng `oi.variant.variantId` trong khi OrderItem chỉ có `variantId`. Thống kê phải dùng các quan hệ `oi.order`, `pv.product`, `pr.category` và `pr.brand` đúng với Model.

## Lỗi đã tái hiện

Số dòng theo bản đang làm việc. Chạy các ca phá vỡ ràng buộc trên database thử nghiệm riêng.

| Ưu tiên | Vị trí | Cách tái hiện và kết quả thực tế | Hướng sửa và điều kiện đạt |
|---|---|---|---|
| Cao | StatisticsDAO.java:271, getLowStockProducts | Gọi với ngưỡng 1. EclipseLink-6015 báo Invalid query key [quantityChange] khi nối InventoryLog bằng variantId. | Dùng truy vấn SQL tổng hợp theo variant_id rồi LEFT JOIN từ product_variants hoặc ánh xạ quan hệ trước khi JOIN. Phải trả V03 tồn 0 dù chưa có log và V02 tồn 1. |
| Cao | AddressDAO.java:102, setDefaultAddress | C01 đang chọn A01. Chọn lại A01 trả true nhưng SQL đếm 0 địa chỉ mặc định. Chuyển sang A06 được 1, chọn lại A06 còn 0. | Bulk UPDATE không đồng bộ đối tượng đã đọc. Chỉ bỏ mặc định ở địa chỉ khác hoặc cập nhật cả hai bằng SQL trong cùng giao dịch rồi làm mới dữ liệu. Chọn lại phải giữ đúng 1 dòng. |
| Cao | CartDAO.java:67, addItem | Thêm V01 với số lượng -2 vào giỏ mới. DB lưu -2. Hàm chỉ kiểm tra item null. | Chặn quantity <= 0 và ID trống trước khi gộp. Thêm CHECK ở DB. Thử cả dòng mới và dòng đã có, giỏ phải giữ nguyên. |
| Cao | ProductVariantDAO.java:53, delete | Trên bản sao, gỡ IM02 và V02 khỏi G01 rồi xóa V02. Hàm trả true dù OI05 và nhật ký kho vẫn tham chiếu V02. | Bảo vệ order_items và inventory_logs bằng FK và kiểm tra lịch sử. Ngừng bán thay cho xóa biến thể đã giao dịch. Kiểm tra báo cáo lịch sử vẫn có V02. |
| Cao | InventoryLogDAO.java:12 và BrandDAO.java:12, insert | Ghi trùng log LX hoặc brand B01. H2 báo 23505 nhưng hàm chỉ in lỗi rồi trả về bình thường. Service không biết thao tác thất bại. | Rollback và ném lại lỗi có nguyên nhân gốc. Khi dùng transaction chung, để Service quyết định rollback toàn bộ. |
| Cao | UserDAO.java:10, 89, 101 | Thêm AN@example.com khi đã có an@example.com. Đếm theo LOWER(email) được 2. findByEmail chỉ lấy dòng đầu. | Chuẩn hóa trim và chữ thường lúc ghi. Kiểm tra trùng hiện có trước khi tạo unique index trên lower(trim(email)) ở PostgreSQL. |
| Vừa | PaymentDAO.java:121, updateStatus | Đổi PX từ UNPAID sang PAID. paid_at vẫn NULL nên thống kê ngày/tháng bỏ sót khoản thu. | Ghi thời điểm thu cùng lúc đổi trạng thái, giữ thời điểm đầu khi gọi lặp. Đối chiếu tổng ngày và tổng kỳ. |
| Vừa | OrderDAO.java:155, updateStatus và OrderItemDAO.java:36, update | Hủy OX từ PENDING thành công. Sau đó updateStatus vẫn đổi CANCELLED thành COMPLETED. Cập nhật quantity trên dòng của đơn đã chốt cũng thành công. | Chốt quy tắc chuyển trạng thái với Service. Kiểm tra trạng thái nguồn trong câu UPDATE và chặn sửa chi tiết sau khi chốt. |

## Kết quả theo phân hệ

| DAO | Đã thử và lưu ý |
|---|---|
| AdminDAO | Đọc 5 admin, tìm theo ID, thêm và sửa tên thành công. |
| CustomerDAO | Đọc 5 khách, tìm theo tên và ID, thêm và sửa tên thành công. |
| UserDAO | Tìm email, kiểm tra tồn tại, cập nhật tài khoản và gọi đổi mật khẩu. Cần xử lý email trùng như trên. |
| AddressDAO | C01 có 2 địa chỉ. Thêm, sửa được. Lỗi chọn lại địa chỉ mặc định. |
| BrandDAO | Thêm, sửa, xóa brand tạm thành công. Lỗi trùng khóa bị bỏ qua. |
| CategoryDAO | 6 danh mục, K01 có 2 nhánh con. Thêm, sửa, xóa được. |
| ProductDAO | 5 sản phẩm đang bán, B01 có 1, K04 có 2. Đã thử phân trang, giá, chi tiết, CRUD và đổi active. |
| ProductImageDAO | P01 có 2 ảnh, tìm được thumbnail. Thêm, sửa, xóa ảnh tạm thành công. |
| ProductVariantDAO | P01 có 2 biến thể. Tìm SKU, màu và size, CRUD cơ bản chạy được. Cần chặn xóa biến thể đã bán. |
| CartDAO | G01 có 2 dòng. Thêm trùng, cập nhật, xóa và làm trống giỏ chạy được. Cần chặn số lượng âm. |
| OrderDAO | 6 đơn, 5 hoàn tất, C01 có 2 đơn. Hủy lần hai bị từ chối. updateStatus vẫn có thể bỏ qua quy tắc. |
| OrderItemDAO | Bản cục bộ tìm V04 được 2 dòng, O01 được 1. Kiểm tra quyền sửa đơn đã chốt. |
| PaymentDAO | 5 PAID, 1 UNPAID, tìm theo đơn thành công. Cần cập nhật paid_at. |
| InventoryLogDAO | 10 log ban đầu. V01 nhập 4, xuất 1, còn 3. Cần truyền lỗi ghi về bên gọi. |
| StatisticsDAO | Tổng thu 2.220.000 đ, tháng 12 là 1.250.000 đ, ngày 04/12 là 420.000 đ. Lỗi danh sách sắp hết hàng. |

## Điểm cần thống nhất và phần còn thiếu

- Tổng theo hãng hoặc danh mục là 2.210.000 đ tiền hàng trước giảm giá và phí giao. Tổng thực thu là 2.220.000 đ. Hai chỉ số khác nhau 10.000 đ. Các hàm theo nhóm chỉ lọc COMPLETED, còn tổng thu lọc thêm PAID. Đặt tên rõ hoặc thống nhất công thức trước khi trình bày.
- Đọc mã thấy CategoryDAO, ProductDAO, ProductImageDAO và ProductVariantDAO cũng bắt lỗi rồi in stack trace ở insert/update. Cần kiểm tra lỗi trùng khóa giống BrandDAO. Một số hàm đọc trả null khi xảy ra lỗi, dễ nhầm với không có dữ liệu.
- Chưa có CouponDAO và ReviewDAO. PaymentDAO thiếu findByTransactionCode. Các hàm delete có điều kiện của nhóm tài khoản đang bị comment. Cần chốt yêu cầu xóa, đặc biệt đối với lịch sử giao dịch.
- Trước khi báo cáo, chạy lại trên PostgreSQL thử nghiệm với schema cùng phiên bản. Kiểm tra rollback khi một bước thanh toán thất bại và hai khách cùng mua biến thể cuối cùng.
