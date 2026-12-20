# TV02 · Danh mục, sản phẩm và quản trị sản phẩm

**Bàn giao đầu tiên ngày 20/12** — Gửi TV03 và TV04 ví dụ P01 với V01, V02. Mọi nơi mua hàng phải dùng variantId thực của tổ hợp màu và size.

## Phạm vi

- DAO: ProductDAO, ProductVariantDAO, ProductImageDAO, CategoryDAO, BrandDAO.
- Trang: home, products, product-detail, admin/products, admin/product-add, admin/product-edit.
- JavaScript: home.js, cards.js, catalog.js, product-detail.js, admin/products.js. TV02 sở hữu phần hiển thị đánh giá và nút thêm giỏ trên trang chi tiết. TV03 cung cấp API. Phối hợp TV01 nếu thay đổi store.js.
- Package đề xuất: `sportshop.service.product`, `sportshop.servlet.product`.

## 1. Service · Xử lý nghiệp vụ


| Class và phương thức | Đầu ra và quy tắc |
|---|---|
| ProductService.listProducts(ProductQuery query) | `PageResponse<ProductCardResponse>` gồm items, page, size, total. Lọc active, từ khóa, thương hiệu, danh mục, khoảng giá, sắp xếp rồi mới phân trang. |
| ProductService.getProductDetail(productId) | ProductDetailResponse gồm productId, productName, brand, category, basePrice, variants, images. 404 nếu ngừng bán. |
| ProductService.getVariant(variantId) | VariantResponse cho TV03 và TV04 gồm variantId, productId, sku, size, color, price, active, imageUrl. Lấy tồn từ TV05. |
| CatalogService.listCategories(), listBrands() | Danh mục gồm categoryId, parentId, categoryName, slug. Thương hiệu gồm brandId và brandName. |
| AdminProductService.list(query), get(productId) | Trả cả sản phẩm ẩn để admin có thể mở bán lại. |
| AdminProductService.create(input), update(productId, input) | Lưu sản phẩm, biến thể và ảnh trong cùng giao dịch. Kiểm tra giá, SKU, cặp màu–size và ảnh đại diện. |
| AdminProductService.setActive(productId, active) | Đổi trạng thái bán. Giữ các biến thể đã có lịch sử đơn và kho. |

## 2. DTO · sportshop.dto.product

Ưu tiên danh sách công khai, chi tiết và chọn biến thể trước quản trị. ProductQuery lấy từ query string. Dùng categoryId và brandId làm giá trị của category và brand. Khi tạo mới, variantId do server sinh, ảnh ghép với biến thể theo SKU. Trước mắt dùng đường dẫn ảnh đã có trong webapp. Nếu nhóm chọn upload file, TV02 xử lý multipart riêng và trả ProductImageResponse. Không gửi URL blob tạo bởi trình duyệt vào DB.

Mỗi dòng dưới đây là chữ ký một Java record đề xuất, đặt trong file trùng tên. Request nhận JSON từ giao diện, Query nhận tham số URL, Response là dữ liệu trả cho giao diện.

```java
public record ProductQuery(String keyword, String category, String brand, BigDecimal minPrice, BigDecimal maxPrice, String sort, int page, int size) {}
public record ProductCardResponse(String productId, String productName, BigDecimal basePrice, String imageUrl) {}
public record CategoryResponse(String categoryId, String parentId, String categoryName, String slug) {}
public record BrandResponse(String brandId, String brandName, String logoUrl) {}
public record VariantResponse(String variantId, String productId, String sku, String size, String color, BigDecimal price, boolean active, long stock, String imageUrl) {}
public record ProductImageResponse(String imageId, String variantId, String imageUrl, boolean thumbnail) {}
public record ProductDetailResponse(String productId, String productName, String gender, BrandResponse brand, CategoryResponse category, BigDecimal basePrice, boolean active, List<VariantResponse> variants, List<ProductImageResponse> images) {}
public record VariantRequest(String variantId, String sku, String size, String color, BigDecimal price) {}
public record ProductImageRequest(String sku, String imageUrl, boolean thumbnail) {}
public record ProductRequest(String productName, String gender, BigDecimal basePrice, String categoryId, String brandId, List<VariantRequest> variants, List<ProductImageRequest> images) {}
public record ProductStatusRequest(String productId, boolean active) {}
```

## 3. Servlet · sportshop.servlet.product

Đọc bảng từ trái sang phải. Dấu — nghĩa là không có body, lấy ID từ URL hoặc phiên. Các dòng trùng tên Servlet triển khai trong cùng một class.

| Servlet | HTTP và URL mẫu | Đầu vào | Hàm gọi | HTTP và kết quả |
|---|---|---|---|---|
| `ProductListServlet` | `GET /api/products` | `query → ProductQuery` | `ProductService.listProducts` | `200 PageResponse<ProductCardResponse>` |
| `ProductDetailServlet` | `GET /api/products/detail?productId=P01` | — | `ProductService.getProductDetail` | `200 ProductDetailResponse` |
| `CategoryServlet` | `GET /api/categories` | — | `CatalogService.listCategories` | `200 List<CategoryResponse>` |
| `BrandServlet` | `GET /api/brands` | — | `CatalogService.listBrands` | `200 List<BrandResponse>` |
| `AdminProductServlet` | `GET /api/admin/products` | `query → ProductQuery` | `AdminProductService.list` | `200 PageResponse<ProductDetailResponse>` |
| `AdminProductServlet` | `GET /api/admin/products?productId=P01` | — | `AdminProductService.get` | `200 ProductDetailResponse` |
| `AdminProductServlet` | `POST /api/admin/products` | `ProductRequest` | `AdminProductService.create` | `201 ProductDetailResponse` |
| `AdminProductServlet` | `PUT /api/admin/products?productId=P01` | `ProductRequest` | `AdminProductService.update` | `200 ProductDetailResponse` |
| `ProductStatusServlet` | `PUT /api/admin/products/status` | `ProductStatusRequest` | `AdminProductService.setActive` | `200 ProductDetailResponse` |

GET, POST, PUT, DELETE tương ứng doGet, doPost, doPut, doDelete. Khi khai báo @WebServlet, chỉ lấy phần đường dẫn trước dấu ?.

## Hợp đồng với nhóm

```json
{"productId":"P01","productName":"Áo chạy bộ Nike Aero","variants":[{"variantId":"V01","color":"Xanh lá","size":"M","price":300000,"stock":3},{"variantId":"V02","color":"Kem","size":"L","price":350000,"stock":1}]}
```

- Gọi GET /api/reviews?productId=P01 từ TV03. Gửi POST /api/cart với variantId và quantity. Nếu có nhiều biến thể, yêu cầu chọn đủ màu và size.
- TV05 cung cấp getStock(variantId). Không tự cộng/trừ kho khi sửa thông tin sản phẩm. TV04 dùng giá DB lúc đặt.
- Khi lưu, gán phía sở hữu ProductVariant.product và ProductImage.variant. Kiểm tra accessor đang có trước khi ghép. Không giả định cascade đã được khai báo. Đọc ảnh trước khi đóng EntityManager.

## Nghiệm thu

- [ ] Trang chủ và danh sách đọc được 5 sản phẩm mẫu. K04 có 2 sản phẩm, B01 có 1.
- [ ] P01 đổi màu và size cập nhật đúng 300.000 hoặc 350.000 đ. V03 tồn 0 phải khóa nút mua.
- [ ] Tìm kiếm và đổi trang không làm mất bộ lọc. Gọi trực tiếp API quản trị bằng tài khoản khách nhận 403.
- [ ] Admin tạo, sửa và ẩn một sản phẩm thử. Tải lại trang khách để xác nhận sản phẩm đã ẩn.
- [ ] Chụp chi tiết P01 và bằng chứng thêm đúng V02 vào giỏ.

## Quy ước tích hợp chung

- Tách package DTO khỏi Service. Service nhận DTO hoặc các tham số đã kiểm tra, lấy dữ liệu qua DAO và dựng Response khi EntityManager còn mở. Servlet chuyển JSON thành Request, gọi Service và ghi Response. Không thêm annotation JPA vào DTO.
- Dùng Java 21 record và Gson theo pom.xml hiện tại. TV01 cấu hình JsonUtil cho LocalDate và LocalDateTime theo ISO 8601, giờ Việt Nam. TV01 giữ ErrorResponse và PageResponse trong sportshop.dto.common. Các lớp Request và Response nội bộ do từng thành viên quản lý. Tiền tính bằng BigDecimal, JSON trả số VND chưa định dạng.
- Thống nhất trước khi code: TV01 cung cấp phiên và địa chỉ, TV02 cung cấp variantId và giá, TV03 cung cấp dòng giỏ và mức giảm, TV04 điều phối đơn và thu COD, TV05 kiểm tra tồn và ghi log. Khi ghép checkout, chỉ TV04 mở và kết thúc transaction.

- Java 21, Jakarta Servlet, EclipseLink, PostgreSQL. Giữ HTML/JS hiện có, gọi fetch theo context path của ứng dụng. URL trong tài liệu tính từ sau context path. Chuyển dần dữ liệu mẫu sang API, không tự hiển thị thành công khi server báo lỗi.
- TV01 thống nhất session userId, role (CUSTOMER hoặc ADMIN), customerId cho khách hoặc adminId cho quản trị. ID kiểu String. Servlet lấy định danh từ session, kiểm tra quyền trước khi gọi Service. Không lưu EntityManager hay dữ liệu từng khách trong biến dùng chung của Servlet.
- Dùng JSON UTF-8 và DTO (đối tượng dữ liệu trả về). Không trả trực tiếp Entity có liên kết hai chiều. Thành công 200, tạo mới 201, xóa không có nội dung 204. Lỗi gồm code và message, ví dụ `{"code":"OUT_OF_STOCK","message":"Số lượng vượt tồn kho"}`. Dùng 400 cho dữ liệu sai, 401 thiếu phiên, 403 sai quyền, 404 không tìm thấy, 409 xung đột.
- Service quản lý giao dịch có nhiều bước. `em` là cùng một EntityManager do Service mở. Các hàm DAO tham gia giao dịch này không tự commit hoặc đóng em. Giữ các hàm cũ cho thao tác độc lập. Không chia một lần đặt hàng thành nhiều giao dịch.
- Tên lớp và URL là phân công đề xuất, ngoại trừ bản nháp checkout đã ghi rõ. Viết Service và Servlet trong phần phụ trách. Nếu thiếu truy vấn, phối hợp người quản lý DAO đó. Không cùng sửa file chung khi chưa chốt người ghép.

## Mốc bàn giao đến 29/12/2026

| Hạn | Kết quả cần bàn giao |
|---|---|
| 19–20/12 | Chốt tên hàm, dữ liệu JSON và người nhận. Kiểm tra mã nguồn trên nhánh làm việc. |
| 21–22/12 | Hoàn thành Service chính, kiểm thử ca đúng và sai trên DB thử. |
| 23–24/12 | Ghép Servlet và JS, gửi mẫu request, response và ảnh kết quả cho nhóm. |
| 25/12 | Chạy xuyên suốt đăng nhập → chọn biến thể → giỏ → đặt COD → xem lại đơn → kiểm tra kho. |
| 26–27/12 | Sửa lỗi tích hợp, hoàn thiện phần mở rộng nếu luồng chính ổn định. Nộp ảnh và mô tả nghiệp vụ cho báo cáo. |
| 28–29/12 | Ngày 28 chốt bản chạy, tập demo và chuẩn bị dữ liệu dự phòng. Ngày 29 báo cáo. |

Dùng dữ liệu từ `seed_newsports.sql` trên DB thử độc lập. Các ca làm thay đổi tồn hoặc giỏ cần bắt đầu lại từ cùng trạng thái. Khi bàn giao ghi mã commit, đầu vào, kết quả mong đợi, kết quả thực tế và lỗi còn mở.
