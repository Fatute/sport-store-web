# NEWSPORTS · Cửa hàng đồ thể thao

Ứng dụng Java Servlet và JSP dùng EclipseLink (Jakarta Persistence) để kết nối PostgreSQL. Khách có thể xem sản phẩm, chọn biến thể, thêm vào giỏ và đặt hàng COD. Quản trị viên quản lý sản phẩm, kho, đơn hàng và doanh thu.

## Chạy lần đầu trên máy cá nhân

Chuẩn bị **JDK 21**, **Maven 3.9.x**, **Tomcat 10.1** và **PostgreSQL 17 hoặc 18**. Dùng pgAdmin 4 hoặc `psql` để chạy SQL. Maven tải thư viện JDBC và các phụ thuộc từ `pom.xml` khi build lần đầu.

### 1. Lấy mã nguồn

```powershell
git clone https://github.com/Fatute/sport-store-web.git
cd sport-store-web
java -version
mvn -version
```

Kiểm tra Maven đang dùng Java 21. Nếu nhóm chưa ghép bộ cài vào nhánh mặc định, chuyển sang nhánh đã chứa thư mục `scripts/postgres` trước khi tiếp tục.

### 2. Tạo database GD1 trên máy của bạn

Trong pgAdmin, kết nối PostgreSQL **cục bộ**, tạo database trống tên `sportshop_gd1` với mã hóa UTF-8. Mở Query Tool trên database vừa tạo, chạy toàn bộ từng tệp theo thứ tự sau. Dừng nếu có lỗi.

1. [schema.sql](scripts/postgres/schema.sql) tạo 19 bảng.
2. [add_payment_review_fks.sql](migrations/add_payment_review_fks.sql) kiểm tra và bổ sung ràng buộc thanh toán, đánh giá.
3. [orm_03_log_orders.sql](migrations/orm_03_log_orders.sql) liên kết phiếu kho với đơn hàng và giữ nguyên ghi chú.
4. [seed_gd1.sql](scripts/postgres/seed_gd1.sql) tạo dữ liệu mẫu. **Lưu email và mật khẩu admin từ Data Output** trước khi đóng Query Tool. Mật khẩu được tạo riêng cho mỗi lần cài.

Chỉ làm bước này một lần. Xem [hướng dẫn PostgreSQL](scripts/postgres/README.md) nếu dùng dòng lệnh, cần kiểm tra tồn kho hoặc gặp lỗi. Không chạy bộ cài trên database chung của nhóm.

### 3. Cấu hình kết nối

Từ thư mục chứa `pom.xml`, chạy PowerShell để tạo bản cấu hình riêng nếu chưa có.

```powershell
$config = 'src/main/resources/META-INF/persistence.xml'
New-Item -ItemType Directory -Force 'src/main/resources/META-INF' | Out-Null
if (!(Test-Path $config)) { Copy-Item 'scripts/postgres/persistence.example.xml' $config }
```

Mở `src/main/resources/META-INF/persistence.xml`, kiểm tra cổng, tên database, tài khoản PostgreSQL và thay `YOUR_LOCAL_PASSWORD` bằng mật khẩu **PostgreSQL**. Giữ `sportshopPU` và chế độ `none`. Viết `&` thành `&amp;`, `<` thành `&lt;` và `"` thành `&quot;` trong giá trị XML.

Git bỏ qua cấu hình riêng. WAR sau khi build chứa thông tin kết nối nên chỉ dùng trên máy của bạn. Không gửi WAR, mật khẩu hoặc cấu hình thật lên Git.

### 4. Build và chạy Tomcat

```powershell
mvn clean package
```

Trong IntelliJ có thể chọn Maven → Lifecycle → clean rồi package. Khi thấy `BUILD SUCCESS`, dừng Tomcat nếu đang chạy, chép `target/sport-store-web.war` vào thư mục `webapps` của Tomcat. Trên Windows, mở PowerShell tại thư mục Tomcat và chạy `.\bin\catalina.bat run`. Trên Linux hoặc macOS dùng `./bin/catalina.sh run`. Đặt `JAVA_HOME` trỏ đến JDK 21.

Nếu chạy bằng IntelliJ, chọn Tomcat 10.1, thêm artifact WAR exploded vào Deployment và đặt Application context là `/sport-store-web`. Chọn một cách chạy để tránh trùng cổng.

### 5. Kiểm tra kết quả

| Mở trang | Kết quả mong đợi |
|---|---|
| [Trang chủ](http://localhost:8080/sport-store-web/home) | Trang tải thành công |
| [Tìm GD1](http://localhost:8080/sport-store-web/products?keyword=GD1) | Có áo thể thao xanh GD1 và ảnh |
| [Chi tiết áo](http://localhost:8080/sport-store-web/product-detail?productId=GD1-P) | Giá 200.000đ, M còn hàng, L hết hàng |
| [Đăng nhập](http://localhost:8080/sport-store-web/login) rồi mở [kho](http://localhost:8080/sport-store-web/admin/inventory) | Dùng admin do seed tạo, M còn 10, L còn 0 |

Nếu đổi cổng hoặc context, sửa URL tương ứng. Khởi động lại Tomcat và kiểm tra sản phẩm vẫn còn. Để thử COD, đăng ký tài khoản khách riêng. Có thể bỏ qua VietQR và gửi email khi chạy thử GD1.

## Sau lần cài đầu

**Trước khi chạy bản Java có `InventoryLog.order`**, cập nhật DB cũ theo [hướng dẫn nâng cấp phiếu kho](scripts/postgres/README.md#nâng-cấp-phiếu-kho). Ứng dụng cần cột `inventory_logs.order_id` trên cả DB cục bộ và DB chung.

Khi cập nhật mã nguồn, đọc các migration mới của nhóm, build và triển khai lại nếu cần. Giữ nguyên database và cấu hình riêng. Không chạy lại schema hoặc seed mỗi lần khởi động.

- [Hướng dẫn PostgreSQL và xử lý lỗi](scripts/postgres/README.md)
- [Phân công Servlet](DANH_SACH_SERVLET.md)
- `scripts/` chứa các tệp hỗ trợ cài đặt và thử nghiệm. Maven và Tomcat không tự chạy các tệp SQL này. `scripts/demo/` chứa cấu hình H2 trong bộ nhớ cho thử nghiệm riêng, không dùng cho PostgreSQL.
