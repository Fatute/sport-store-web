# TV02 · Quang · Sản phẩm và biến thể

**NEWSPORTS · Giai đoạn 1**  |  [Long](01_Long_Tai_khoan_Dia_chi.md) · **Quang** · [Bình](03_Binh_Gio_hang.md) · [Phát](04_Phat_Don_hang_COD.md) · [Luân](05_Luan_Kho_PostgreSQL.md)

**Kết quả cần bàn giao** — Từ bản clone sạch, nhóm build được dự án. Khách vào danh sách, mở chi tiết và thêm đúng size vào giỏ. Quang xử lý lỗi dùng chung giữa Servlet sản phẩm và quản trị, Luân hỗ trợ dữ liệu và kho.

> **Trước khi chạy** — Dùng [hướng dẫn PostgreSQL của Luân](05_Luan_Kho_PostgreSQL.md) để chọn đúng DB và cấu hình máy. Các đường dẫn bắt đầu bằng `/` tính từ context của ứng dụng. Ví dụ nếu context là `/sport`, mở `/sport/home`.

## 1. Gỡ lỗi biên dịch trước

Helper đã chuyển sang gói `sportshop.servlet.admin`. Lớp và các hàm xử lý tham số chỉ truy cập được trong cùng gói. Kiểm tra cả import cũ lẫn quyền truy cập sau khi đổi package.

| File | Việc làm |
|---|---|
| [ProductServletHelper.java](../src/main/java/sportshop/servlet/admin/ProductServletHelper.java) | Tách `trim`, `isBlank`, `parseInt` và `parseOptionalMoney` sang lớp dùng chung công khai. Giữ kiểm tra admin, thông báo và upload tại helper quản trị. Sửa lời gọi nội bộ hoặc dùng static import bốn hàm. |
| Tạo `src/main/java/sportshop/servlet/common/RequestParams.java` | Đề xuất `public final class RequestParams` với bốn hàm `public static`. Giữ nguyên cách xử lý chuỗi trống và số không hợp lệ. |
| [ProductListServlet.java](../src/main/java/sportshop/servlet/product/ProductListServlet.java), [ProductDetailServlet.java](../src/main/java/sportshop/servlet/product/ProductDetailServlet.java) | Chuyển các lời gọi xử lý tham số sang `RequestParams`. Bỏ phụ thuộc helper thuộc gói quản trị. |
| [AdminProductAddServlet.java](../src/main/java/sportshop/servlet/admin/AdminProductAddServlet.java), [AdminProductEditServlet.java](../src/main/java/sportshop/servlet/admin/AdminProductEditServlet.java), [AdminProductServlet.java](../src/main/java/sportshop/servlet/admin/AdminProductServlet.java) | Bỏ import cũ `sportshop.servlet.product.ProductServletHelper` nếu còn. Helper cùng gói admin có thể dùng trực tiếp. Kiểm tra cả ba trang sau khi tách hàm. |

Chạy `mvn clean package` từ thư mục có `pom.xml` bằng JDK 21 hoặc chạy hai mục tiêu `clean` và `package` trong IntelliJ. Kiểm tra không còn lớp cũ trong gói product. Bàn giao bản build được cho cả nhóm ngay, rồi làm phần giao diện.

## 2. Nối các trang với dữ liệu thật

1. **Trang chủ** — [HomeServlet.java](../src/main/java/sportshop/servlet/product/HomeServlet.java) và [home.jsp](../src/main/webapp/pages/home.jsp). Hiện `bestsellers` và `recommendations` lấy cùng danh sách đầu tiên. Giai đoạn này hiển thị một khối “Sản phẩm nổi bật” từ Service. DB rỗng thì báo trống.
2. **Danh sách** — [products.jsp](../src/main/webapp/pages/products.jsp) dùng `products` từ ProductListServlet. Nối `categories` từ CatalogService thay cho lựa chọn viết sẵn. Giá trị danh mục là ID hoặc slug có thật. Ẩn ô `available` nếu chưa xử lý. Kiểm tra [cards.jspf](../src/main/webapp/pages/common/cards.jspf) mở `/product-detail?productId=...`.
3. **Chi tiết** — [product-detail.jsp](../src/main/webapp/pages/product-detail.jsp) đọc `product` và `product.variants()`. Kiểm tra tên, ảnh, màu, size và giá bán từng biến thể. Trang đã lọc `v.active()` và `v.stock() > 0`. Nếu không còn lựa chọn, báo hết hàng và vô hiệu hóa nút thêm. Sản phẩm không tồn tại hoặc đã ẩn cần trả 404 và dừng xử lý.
4. **Nguồn dữ liệu** — Đối chiếu [ProductService.java](../src/main/java/sportshop/service/product/ProductService.java) và [CatalogService.java](../src/main/java/sportshop/service/product/CatalogService.java). Khi ảnh không hiện, kiểm tra `image_url` đúng context và tệp ảnh thực sự được đóng gói trong WAR. Không lấp kết quả trống bằng sản phẩm mẫu.

Trong pgAdmin, tìm hai biến thể của cùng sản phẩm. Dùng `GD1-P` khi chạy bộ dữ liệu ở file Luân, hoặc thay bằng ID nhóm chọn.

```sql
SELECT p.product_id, p.product_name, p.active, c.category_name, b.brand_name,
       v.variant_id, v.sku, v.size, v.color, v.price, i.image_url
FROM products p
JOIN categories c ON c.category_id = p.category_id
JOIN brands b ON b.brand_id = p.brand_id
JOIN product_variants v ON v.product_id = p.product_id
LEFT JOIN product_images i ON i.product_id = p.product_id AND i.thumbnail
WHERE p.product_id = 'GD1-P'
ORDER BY v.variant_id;
```

## 3. Bàn giao cho nhóm

| Đầu mối | Nội dung |
|---|---|
| Luân | Chốt mã sản phẩm, SKU, ảnh và tồn đầu. Bộ thử dùng `GD1-P`, `GD1-V1` size M tồn 10, `GD1-V2` size L tồn 0. Hai size cùng giá 200.000đ. Luân nhập thêm size L sau khi kiểm tra hết hàng. |
| Bình | Form POST `/cart` gửi `action=add`, `variantId`, `quantity`. Ví dụ `action=add&variantId=GD1-V1&quantity=2`. Cả hai thống nhất Quang sửa form trong trang chi tiết, Bình sửa CartServlet. |
| Phát | Gửi mã biến thể, giá và trạng thái đang bán. Checkout phải tự đọc lại giá. Kiểm tra tổng tiền theo giá biến thể. |
| Long | Thử đăng nhập rồi quay về trang chủ. Chi tiết được xem công khai, giỏ cần phiên khách. |

## 4. Nghiệm thu

- [ ] Build sạch thành công và không còn import helper từ package cũ. Tomcat mở được trang chủ, danh sách, chi tiết và các trang sản phẩm admin đúng quyền.
- [ ] Tìm “GD1” thấy sản phẩm, mở đúng mã, ảnh tải được. Thử ID không tồn tại.
- [ ] Size L tồn 0 không mua được. Sau khi Luân nhập 3, tải lại thấy size L. Hai size có `variantId` khác nhau.
- [ ] Mở giỏ cùng Bình, xác nhận đúng SKU, size và giá. Gửi nhóm đường dẫn chi tiết, mã sản phẩm, hai mã biến thể và kết quả build.

**Để sau** — Cá nhân hóa, bán chạy theo doanh thu, upload nâng cao và bộ lọc phức tạp. Khi chưa ghép đánh giá, Quang tạm ẩn form đang gửi đến URL chưa khớp.
