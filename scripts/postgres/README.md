# PostgreSQL cho NEWSPORTS

Bộ cài GD1 tạo một cửa hàng nhỏ để kiểm tra đăng nhập, sản phẩm, kho và đặt hàng COD. Mỗi thành viên dùng một database cục bộ riêng. Dữ liệu gồm một sản phẩm với hai size. Bộ 85 sản phẩm trong báo cáo kiểm thử của nhóm không nằm trong bộ cài này.

## Cài lần đầu

Chọn **một** trong hai cách dưới đây. Kiểm tra đúng máy chủ, cổng và database trước khi chạy. Tài khoản PostgreSQL cần có quyền tạo database hoặc được cấp sẵn database trống có quyền tạo bảng trong schema `public`.

### Cách A · pgAdmin 4

1. Kết nối máy chủ cục bộ. Trong Databases → Create → Database, tạo `sportshop_gd1` mã hóa UTF-8, chọn tài khoản sẽ dùng để kết nối ứng dụng làm chủ sở hữu.
2. Mở Query Tool trên database này. Chạy `SELECT current_database(), current_user, inet_server_port();` để xác nhận kết nối.
3. Mở và chạy toàn bộ từng file bằng F5, theo đúng thứ tự trong bảng. Nếu gặp lỗi, dừng tại bước đó. Nếu phiên đang báo giao dịch lỗi, chạy riêng `ROLLBACK;` trước khi kiểm tra tiếp.

| Bước | File | Kết quả |
|---|---|---|
| 1 | [schema.sql](schema.sql) | Tạo 19 bảng từ cấu trúc entity hiện tại. Dừng nếu public đã có bảng. |
| 2 | [add_payment_review_fks.sql](../../migrations/add_payment_review_fks.sql) | Mỗi đơn có tối đa một thanh toán. Thanh toán tham chiếu đơn, đánh giá tham chiếu người dùng và sản phẩm. Kiểm tra 4 dòng có `convalidated = true`. |
| 3 | [orm_03_log_orders.sql](../../migrations/orm_03_log_orders.sql) | Thêm order_id tùy chọn trên phiếu kho. Kiểm tra FK tới orders có `convalidated = true`. |
| 4 | [seed_gd1.sql](seed_gd1.sql) | Thêm sản phẩm, phiếu kho, mã giảm giá, admin và hiện thông tin đăng nhập ở Data Output. |

Lưu riêng mật khẩu admin rồi đóng Query Tool. Không dùng `install.psql` trong pgAdmin vì các lệnh bắt đầu bằng dấu gạch chéo ngược chỉ dành cho psql.

### Cách B · Dòng lệnh

Đứng tại thư mục chứa `pom.xml`. Thêm thư mục `bin` của PostgreSQL vào PATH nếu cần. Thay cổng và tên người dùng theo máy. Bỏ qua lệnh đầu nếu đã có database trống đúng tên.

```powershell
createdb -h localhost -p 5432 -U postgres -E UTF8 -T template0 sportshop_gd1
psql -X -h localhost -p 5432 -U postgres -d sportshop_gd1 -f scripts/postgres/install.psql
```

[install.psql](install.psql) gọi lần lượt bốn file ở cách A và dừng khi có lỗi. Lưu thông tin admin ở cuối kết quả, không chia sẻ ảnh chụp chứa mật khẩu. Nếu một bước lỗi, các bước trước đó có thể đã được lưu. Kiểm tra và chạy tiếp từ bước bị lỗi bằng cách A.

## Nâng cấp phiếu kho

1. Sao lưu DB và thử phục hồi sang DB riêng. Với DB đã cài GD1, chạy [orm_03_log_orders.sql](../../migrations/orm_03_log_orders.sql) trên bản sao trước. Không chạy lại schema, seed hoặc bộ cài. Migration này dùng trực tiếp cấu trúc GD1, không cần đổi kiểu `variant_id`.
2. Phiếu thủ công có admin và không gắn đơn. Phiếu hệ thống chưa liên kết chỉ được gắn khi mã đơn khớp duy nhất và đơn có dòng hàng cùng biến thể. Phiếu xuất cũ dùng `ORDER:<id>` hoặc mã đơn, phiếu hoàn dùng `CANCEL_ORDER:<id>`. Ghi chú được giữ nguyên.
3. Migration đối chiếu từng biến thể. Đơn nháp chưa xuất, các đơn khác đã xuất đủ và chỉ đơn CANCELLED đã hoàn đủ. Nếu dữ liệu khác quy tắc này hoặc có phiếu mơ hồ, toàn bộ khối DO sẽ hoàn tác. Đối chiếu mã phiếu hoặc mã đơn được báo với chứng từ trước khi thử lại. Không xóa phiếu để vượt kiểm tra.
4. Khi triển khai, dừng các tiến trình ghi của bản cũ, sao lưu mới và chạy migration một lần trên DB đích. Kiểm tra FK đã xác thực, tổng tồn và số phiếu trước và sau. Truy vấn dưới đây phải trả về 0 dòng. Chỉ sau đó mới mở lại ứng dụng bằng bản Java mới. Không để bản cũ tiếp tục tạo phiếu thiếu liên kết.

```sql
SELECT log_id FROM inventory_logs
WHERE (admin_id IS NULL) = (order_id IS NULL);
```

Khi đặt đơn, hệ thống ghi EXPORT âm. Khi hủy, hệ thống ghi IMPORT dương cho cùng đơn và biến thể. Số xuất theo đơn và lượng còn phải hoàn được tính bằng quan hệ đơn hàng, độc lập với nội dung ghi chú.

## Bỏ cột mã giao dịch cũ

Với database đã có bảng `payments`, sao lưu và chuyển các ứng dụng dùng chung sang bản Java mới trước khi chạy [orm_04_drop_payment_transaction_code.sql](../../migrations/orm_04_drop_payment_transaction_code.sql). Bản cũ có thể lỗi khi đọc thanh toán sau khi cột bị xóa. Script dừng nếu còn giá trị khác `NULL`. Có thể chạy lại nếu cột đã được bỏ.

Bộ cài mới đã bỏ cột này. Nội dung chuyển khoản VietQR vẫn được tạo từ mã đơn hàng.

## Kết nối ứng dụng và kiểm tra

Quay lại [README chính, bước 3](../../README.md#3-cấu-hình-kết-nối) để chép [cấu hình mẫu](persistence.example.xml), nhập mật khẩu PostgreSQL, build và chạy Tomcat. Giữ chế độ tạo bảng là `none` cả ở lần chạy đầu tiên.

Dùng email `admin.gd1@example.com` và mật khẩu do seed tạo để đăng nhập web. Thêm context của ứng dụng vào trước mỗi đường dẫn dưới đây.

| Đường dẫn | Kết quả cần thấy |
|---|---|
| `/products?keyword=GD1` | Áo thể thao xanh GD1, ảnh `images/shirt-green.svg` |
| `/product-detail?productId=GD1-P` | GD1-V1 (GD1-AO-M) và GD1-V2 (GD1-AO-L), cùng giá 200.000đ |
| `/login` → `/admin/inventory` | M còn 10, L còn 0, có một phiếu nhập M |

Đối chiếu trong pgAdmin bằng cách cộng các phiếu kho theo từng size.

```sql
SELECT v.variant_id, v.sku, v.price, COALESCE(SUM(l.quantity_change), 0) AS ton
FROM product_variants v
LEFT JOIN inventory_logs l ON l.variant_id = v.variant_id
WHERE v.product_id = 'GD1-P'
GROUP BY v.variant_id, v.sku, v.price
ORDER BY v.variant_id;
```

Khách A và B tự đăng ký trên web. Bình có thể thử `PACE10` (2 M giảm 40.000đ),
`NEWSPORTS` (2 M + 1 L giảm 50.000đ) và `OLD20` (đã hết hạn).
Hai mã đầu hết hạn lúc 0 giờ ngày thứ 90 sau ngày nạp theo giờ Việt Nam.
Giữ L ở mức 0 cho tới khi Quang và Bình thử xong trường hợp hết hàng.
Sang K4, admin mới nhập 3 L trên web.

## Xử lý lỗi

| Hiện tượng | Cách kiểm tra |
|---|---|
| HTTP 500, log báo thiếu `sportshopPU` | Kiểm tra đường dẫn và tên file XML trong README chính. Sau khi build, chạy `jar tf target/sport-store-web.war` và tìm `WEB-INF/classes/META-INF/persistence.xml`. Build và triển khai lại sau mỗi lần sửa cấu hình. |
| Connection refused hoặc password authentication failed | Kiểm tra dịch vụ PostgreSQL, cổng, tên đăng nhập và mật khẩu trong XML bằng chính tài khoản đã kết nối pgAdmin. |
| relation does not exist | Đối chiếu tên database trong URL JDBC với Query Tool. Kiểm tra đã chạy schema và migration trên đúng database. |
| Đã có bảng hoặc đã có GD1-P | Không xóa dữ liệu. Kiểm tra các bước đã hoàn tất và tồn kho, bỏ qua seed nếu GD1 đã có. |
| HTTP 404 khi mở trang chủ | Kiểm tra Tomcat đã triển khai thành công, đúng cổng và context. Truy cập đường dẫn kết thúc bằng `/home`. |

Khi nhóm thay đổi ánh xạ entity, đối chiếu lại `schema.sql` cho lần cài mới và chuẩn bị migration riêng cho database đã có dữ liệu.
