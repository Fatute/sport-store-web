# TV05 · Luân · Kho và hướng dẫn nối PostgreSQL cho cả nhóm

**NEWSPORTS · Giai đoạn 1**  |  [Long](01_Long_Tai_khoan_Dia_chi.md) · [Quang](02_Quang_San_pham.md) · [Bình](03_Binh_Gio_hang.md) · [Phát](04_Phat_Don_hang_COD.md) · **Luân**

**Kết quả cần bàn giao** — Một máy khác có thể chạy website bằng PostgreSQL, thấy đúng sản phẩm, theo dõi được nhập, xuất và hoàn kho. Luân phụ trách môi trường và kho. Các thành viên khác làm theo mục 2–5, sau đó mở file cá nhân để kiểm tra dữ liệu phân hệ của mình.

## 1. Công việc của Luân

| File | Cần làm |
|---|---|
| Tạo mẫu `scripts/postgres/persistence.example.xml` | Lưu mẫu ở mục 3 với thông tin giả để nhóm dùng khi clone. Mỗi máy giữ riêng `src/main/resources/META-INF/persistence.xml`. Không đưa mật khẩu hoặc WAR chứa cấu hình lên Git. |
| Đối chiếu [pom.xml](../pom.xml), [DBUtil.java](../src/main/java/sportshop/util/DBUtil.java), [main.java](../src/main/java/sportshop/util/main.java) | Kiểm tra JDK 21, EclipseLink, driver PostgreSQL và tên `sportshopPU`. Dùng lớp `main` thử kết nối. Không thêm một EntityManagerFactory khác. |
| Kiểm tra [AdminInventoryServlet.java](../src/main/java/sportshop/servlet/admin/AdminInventoryServlet.java) và [inventory.jsp](../src/main/webapp/pages/admin/inventory.jsp) | GET tạo `inventoryToken` trong session. POST gửi `csrf`, `variantId`, `action`, `quantity`, `note`. Kiểm tra thông báo, số dư và lịch sử sau redirect. |
| Kiểm tra [InventoryService.java](../src/main/java/sportshop/service/admin/InventoryService.java), [InventoryLogDAO.java](../src/main/java/sportshop/dao/admin/InventoryLogDAO.java) | Dùng `getStock`, `adjustStock`, `deductForOrder` và `restoreForOrder`. Giữ khóa biến thể. `InventoryLogDAO.deductForOrder` và `restoreForOrder` dùng EntityManager do OrderDAO truyền vào. Chỉ sửa khi số liệu hoặc khóa chưa đúng. |
| Sau khi chạy thử | Có thể tách phần SQL thử ở mục 5 thành `scripts/postgres/seed_gd1.sql`. Ghi rõ chỉ chạy trên DB thử mới. Thư mục `test-data/` hiện bị Git bỏ qua. |

## 2. Chọn nguồn dữ liệu trước khi cấu hình

**A. Nhóm đã có dữ liệu thật.** Dùng bản sao phát triển có quyền truy cập, ưu tiên dữ liệu đã ẩn thông tin cá nhân. Xin tên host, cổng, database, schema và tài khoản riêng từ người quản lý DB. Đặt `database.action=none`. Bỏ qua bước tạo bảng và INSERT mẫu. Các truy vấn dưới đây giả định bảng nằm trong `public`. Chỉ thực hiện đặt đơn, hủy, nhập và xuất trên môi trường được phép thử.

**B. Máy mới chưa có DB.** Trong pgAdmin, kết nối PostgreSQL 17, chọn Databases → Create → Database, tạo `newsports_dev` với encoding UTF8 và owner là tài khoản phát triển có quyền tạo bảng. Chọn đúng DB trong Query Tool. Dùng JPA tạo bảng một lần ở mục 4, sau đó nạp bộ thử nhỏ ở mục 5. Bộ này là dữ liệu giả lập lưu thật trong PostgreSQL.

**C. Có bản sao do nhóm cung cấp.** Khôi phục bản sao vào DB thử mới bằng Restore cho file backup dạng custom hoặc chạy file SQL đã rà soát bằng công cụ phù hợp. Kiểm tra DB đích trước khi làm. Giữ `none`, không chạy thêm bộ thử nhỏ. Không chạy `test-data/Start-Test.cmd` trên dữ liệu cần giữ vì quy trình này đặt lại các bảng thử. [add_payment_review_fks.sql](../migrations/add_payment_review_fks.sql) chỉ bổ sung ràng buộc, không tạo đầy đủ schema.

### Kiểm tra mình đang kết nối tới đâu

```sql
SELECT current_database(), current_user, current_schema(), inet_server_port();
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public' AND table_type = 'BASE TABLE'
ORDER BY table_name;
```

Đối chiếu các nhóm bảng sau khi đã tạo hoặc khôi phục. Nếu thiếu bảng, kiểm tra đúng schema và quyền tài khoản trước khi sửa code.

| Người đối chiếu | Bảng cần có |
|---|---|
| Long | `users`, `customers`, `admins`, `addresses`, `customer_favourite_sport`, `customer_favourite_brand` |
| Quang | `brands`, `categories`, `products`, `product_variants`, `product_images` |
| Bình | `carts`, `cart_items`, `coupons`, `reviews` |
| Phát | `orders`, `order_items`, `payments` |
| Luân | `inventory_logs` và liên kết tới `product_variants` |

## 3. Kết nối ứng dụng với PostgreSQL

1. Chờ Quang bàn giao bản biên dịch được. Mở thư mục chứa `pom.xml` trong IntelliJ, chọn JDK 21 cho Project SDK và Maven. Reload Maven.
2. Tạo thư mục `src/main/resources/META-INF` nếu thiếu. Nếu file cấu hình đã tồn tại, giữ bản sao riêng và chỉnh đúng các thuộc tính cần thiết. File `src/main/resources/persistence.xml` ở ngoài META-INF đang rỗng. DBUtil hiện không đọc tự động `.env` hay `DB_URL`.
3. Dùng mẫu dưới đây trong **`src/main/resources/META-INF/persistence.xml`**. Thay host, cổng, tên DB, user và mật khẩu ở máy cá nhân. `localhost` chỉ dùng khi DB chạy cùng máy. Ký tự đặc biệt trong thuộc tính XML cần escape, ví dụ `&` viết thành `&amp;`.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="https://jakarta.ee/xml/ns/persistence"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence https://jakarta.ee/xml/ns/persistence/persistence_3_2.xsd"
    version="3.2">
  <persistence-unit name="sportshopPU" transaction-type="RESOURCE_LOCAL">
    <provider>org.eclipse.persistence.jpa.PersistenceProvider</provider>
    <exclude-unlisted-classes>false</exclude-unlisted-classes>
    <properties>
      <property name="jakarta.persistence.jdbc.driver" value="org.postgresql.Driver"/>
      <property name="jakarta.persistence.jdbc.url" value="jdbc:postgresql://localhost:5432/newsports_dev"/>
      <property name="jakarta.persistence.jdbc.user" value="THAY_USER"/>
      <property name="jakarta.persistence.jdbc.password" value="THAY_MAT_KHAU"/>
      <property name="jakarta.persistence.schema-generation.database.action" value="none"/>
    </properties>
  </persistence-unit>
</persistence>
```

4. Kiểm tra `git check-ignore src/main/resources/META-INF/persistence.xml` in ra đúng đường dẫn. Giữ mẫu không có bí mật riêng với file máy. Chỉ chia sẻ thông số kết nối qua kênh phù hợp.

## 4. Tạo bảng nếu cần, build và mở web

- **DB mới hoàn toàn rỗng** — Chỉ trên DB riêng vừa tạo, tạm đổi giá trị thuộc tính `jakarta.persistence.schema-generation.database.action` thành `create`. Chạy lớp `sportshop.util.main` một lần. Kiểm tra danh sách bảng ở mục 2. Đổi lại `none` và build lại trước khi chạy web.
- **DB đã có bảng** — Giữ `none` ngay từ đầu. Không bật `drop-and-create`. Cấu hình đã thấy trên máy khi rà soát đang là `create`, cần kiểm tra lại trước khi chuyển DB.
- Chạy `sportshop.util.main` trong IntelliJ hoặc dùng PowerShell sau khi đã build. Kết quả `Database connected! Result: 1` xác nhận truy vấn kết nối. Nó chưa chứng minh ứng dụng trỏ đúng bộ dữ liệu.

```powershell
mvn clean package
Test-Path 'target/classes/META-INF/persistence.xml'
java -cp "target/classes;target/sport-store-web/WEB-INF/lib/*" sportshop.util.main
```

Nếu PowerShell không nhận `mvn`, chạy `clean` rồi `package` trong Maven của IntelliJ. Nếu JPA báo thiếu `sportshopPU`, kiểm tra đúng đường dẫn, tên unit và cấu hình đã được chép vào `target/classes`.

Triển khai `target/sport-store-web.war` trên Tomcat 10.1 bằng JDK 21. Ví dụ đặt application context `/sport` trong cấu hình chạy và mở `http://localhost:8080/sport/home`. Nếu deploy WAR theo tên mặc định, thường dùng `/sport-store-web/home`. Khi đổi JDBC, dừng server, build lại và triển khai lại. Không đưa WAR chứa mật khẩu lên kho chung.

## 5. Đưa dữ liệu PostgreSQL lên giao diện

### Khi đã có dữ liệu của nhóm

Dùng câu SELECT sau để chọn một sản phẩm đang bán có ít nhất hai biến thể. Gửi ID thực cho Quang, Bình và Phát. Thay mã GD1 trong các bài kiểm tra bằng mã vừa lấy. Nếu giá khác, Phát tính lại số tiền mong đợi theo giá biến thể và phí vận chuyển.

```sql
SELECT p.product_id, p.product_name, v.variant_id, v.sku, v.size, v.color, v.price,
       COALESCE(SUM(l.quantity_change), 0) AS ton
FROM products p
JOIN product_variants v ON v.product_id = p.product_id
LEFT JOIN inventory_logs l ON l.variant_id = v.variant_id
WHERE p.active IS TRUE AND v.price > 0
  AND p.product_id IN (
      SELECT product_id FROM product_variants
      GROUP BY product_id HAVING COUNT(*) >= 2
  )
GROUP BY p.product_id, p.product_name, v.variant_id, v.sku, v.size, v.color, v.price
ORDER BY p.product_id, v.variant_id;
```

**Lần theo một dòng dữ liệu** — Mở `/products?keyword=GD1` hoặc tìm theo tên thật. ProductListServlet gọi ProductService, DAO tạo EntityManager từ `DBUtil.getEmFactory()`, Servlet đặt `products`, JSP chuyển sang `cards` để [cards.jspf](../src/main/webapp/pages/common/cards.jspf) hiển thị. Mở chi tiết bằng `productId`, đối chiếu từng `variantId` với SQL. Ảnh phải có file tương ứng hoặc URL hợp lệ. Chỉ sao chép database sẽ không mang theo thư mục ảnh.

### Chỉ cho DB thử mới có bảng trống

Chạy một lần bằng pgAdmin Query Tool. Đổi `/sport` trong đường dẫn ảnh nếu context khác. Nếu trùng khóa, dừng và kiểm tra DB đích. Không xóa dữ liệu để chạy lại. V2 chưa có log nên tồn bằng 0.

```sql
BEGIN;
INSERT INTO brands (brand_id, brand_name) VALUES ('GD1-B', 'NEWSPORTS');
INSERT INTO categories (category_id, category_name, slug)
VALUES ('GD1-C', 'Áo thể thao', 'ao-the-thao');
INSERT INTO products (product_id, product_name, gender, base_price, active, category_id, brand_id)
VALUES ('GD1-P', 'Áo chạy bộ GD1', 'UNISEX', 200000, true, 'GD1-C', 'GD1-B');
INSERT INTO product_variants (variant_id, product_id, sku, size, color, price)
VALUES ('GD1-V1', 'GD1-P', 'GD1-AO-M', 'M', 'Xanh', 200000),
       ('GD1-V2', 'GD1-P', 'GD1-AO-L', 'L', 'Xanh', 200000);
INSERT INTO product_images (image_id, product_id, image_url, thumbnail)
VALUES ('GD1-I', 'GD1-P', '/sport/images/shirt-green.svg', true);
INSERT INTO inventory_logs (log_id, variant_id, action_type, quantity_change, note, created_at)
VALUES ('GD1-L', 'GD1-V1', 'IMPORT', 10, 'Tồn đầu kỳ thử nghiệm', CURRENT_TIMESTAMP);
COMMIT;
```

Đây là bộ hàng và tồn đầu kỳ. **Khách đăng ký qua web**. Để kiểm tra quản trị, dùng tài khoản admin thử đã được cấp. Nếu chưa có, Long và Luân chuẩn bị tài khoản admin bằng quy trình khởi tạo riêng trên DB thử, dùng cùng cách băm của AuthService và đúng mapping `User → Admin`. Không dùng form đăng ký khách để tự gán vai trò. Nếu cần dựng demo từ đầu, máy gốc có `test-data/seed_newsports_85.sql` kèm tài khoản thử, chỉ dùng trên DB trống riêng thay cho bộ GD1 và thay các ID đối chiếu. Tệp này không có sẵn trong bản clone.

### Kiểm tra tồn trước và sau từng thao tác

```sql
SELECT v.variant_id, v.sku, v.size, v.price,
       COALESCE(SUM(l.quantity_change), 0) AS ton
FROM product_variants v
LEFT JOIN inventory_logs l ON l.variant_id = v.variant_id
WHERE v.product_id = 'GD1-P'
GROUP BY v.variant_id, v.sku, v.size, v.price
ORDER BY v.variant_id;
```

| Bước | Thao tác của nhóm | V1 · M | V2 · L |
|---|---|---:|---:|
| 1 | Luân nạp bộ nhỏ, Quang kiểm tra L hết hàng | 10 | 0 |
| 2 | Luân vào `/admin/inventory` nhập 3 chiếc L | 10 | 3 |
| 3 | Bình thêm 2 M và 1 L, Phát chỉ preview M | 10 | 3 |
| 4 | Khách đặt 2 M, admin hoàn tất COD | 8 | 3 |
| 5 | Khách đặt thêm 2 M trên đơn thứ hai | 6 | 3 |
| 6 | Hủy đơn thứ hai khi còn PENDING | 8 | 3 |
| 7 | Thử hủy lại, phải bị từ chối | 8 | 3 |

## 6. Bàn giao và xử lý lỗi

- [ ] **Cho Long** — Thông số DB không kèm bí mật, cách lấy tài khoản thử. Kiểm tra đăng ký khách A và B qua web, mỗi khách có địa chỉ riêng.
- [ ] **Cho Quang** — Gửi mã sản phẩm, hai mã biến thể, giá, tồn, URL ảnh. Nếu danh sách trống, kiểm tra `active` và bộ lọc, xem đúng DB và dữ liệu đã commit.
- [ ] **Cho Bình** — Xác nhận thời điểm nhập 3 chiếc L. Nếu có sản phẩm nhưng không chọn được size, kiểm tra tồn theo `variant_id` và trạng thái bán.
- [ ] **Cho Phát** — Đối chiếu hai mã đơn và nhật ký `ORDER:`, `CANCEL_ORDER:`. Thử xuất vượt tồn, kiểm tra bị chặn và số dư không âm.
- [ ] **Chốt môi trường** — Khởi động lại Tomcat và kiểm tra dữ liệu vẫn còn. Chạy lại trên máy thứ hai. Kết quả H2 chỉ dùng kiểm tra Service. Bản H2 demo từng có lỗi so sánh boolean với số khi tải danh sách, nên cần nghiệm thu web trên PostgreSQL.

**Để sau** — Biểu đồ, thống kê theo nhóm và top sản phẩm. Ưu tiên sổ kho đúng trước khi mở rộng báo cáo.
