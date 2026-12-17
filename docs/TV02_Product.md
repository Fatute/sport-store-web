# Thành viên 2 – Product Management

## 1. Phạm vi
**Class:** Product, ProductVariant, ProductImage, Category, Brand.

CRUD sản phẩm, biến thể, ảnh, danh mục, thương hiệu; tìm kiếm, lọc, phân trang.

## 2. Mapping ORM

| Quan hệ | Mapping | Fetch | Cascade | Ghi chú |
|---|---|---|---|---|
| Product → Category | ManyToOne | LAZY | Không | FK category_id |
| Category → Product | OneToMany | LAZY | Không | mappedBy category |
| Product → Brand | ManyToOne | LAZY | Không | FK brand_id |
| Brand → Product | OneToMany | LAZY | Không | mappedBy brand |
| Product → ProductVariant | OneToMany | LAZY | PERSIST, MERGE | mappedBy product |
| ProductVariant → Product | ManyToOne | LAZY | Không | FK product_id |
| ProductVariant → ProductImage | OneToMany | LAZY | ALL | mappedBy variant; orphanRemoval=true |
| ProductImage → ProductVariant | ManyToOne | LAZY | Không | FK variant_id |
| ProductImage → Product | ID | — | — | product_id |
| Category → Category | ID | — | — | parent_id |

## 3. DAO cần triển khai

| DAO | Phương thức |
|---|---|
| ProductDAO | insert, update, delete (có điều kiện), findById, findAll, findActiveProducts, findByCategoryId, findByBrandId, searchByName, findByPriceRange, updateActiveStatus, findWithPagination, findProductDetail |
| ProductVariantDAO | insert, update, delete (có điều kiện), findById, findByProductId, findBySku, findBySizeAndColor |
| ProductImageDAO | insert, update, delete, findById, findByProductId, findByVariantId, findThumbnail |
| CategoryDAO | insert, update, delete (có điều kiện), findById, findAll, findByParentId, findBySlug |
| BrandDAO | insert, update, delete (có điều kiện), findById, findAll |

## 4. Lưu ý nghiệp vụ

Chỉ dùng ALL và orphanRemoval cho ảnh nếu ảnh thuộc riêng biến thể. Kiểm tra product_id và variant_id nhất quán. Ưu tiên is_active thay vì xóa sản phẩm đã bán; không cascade REMOVE sang biến thể, danh mục hoặc thương hiệu.

## Quy ước chung
- JPA + EclipseLink; ID kiểu String theo sơ đồ. Entity đặt trong model, DAO đặt trong dao.
- Ưu tiên LAZY; dùng JOIN FETCH khi cần dữ liệu liên quan. LAZY ở quan hệ to-one là gợi ý, cần kiểm tra weaving.
- Quan hệ không có đường nối: giữ ID với @Column, truy vấn bằng find hoặc JPQL; không áp dụng fetch/cascade.
- Không cascade từ con sang cha. DAO dùng EntityManager; Service quản lý transaction chung cho nghiệp vụ nhiều DAO. Không xóa dữ liệu lịch sử tùy tiện.
- Tên bảng, FK, quan hệ ngược và chiến lược kế thừa dưới đây là đề xuất, cần đối chiếu ERD thực tế. Mỗi bên mappedBy phải khớp tên thuộc tính Java phía sở hữu.

## 5. Bàn giao
- Entity mapping và DAO tương ứng; Service, Servlet và giao diện thuộc module.
- Kiểm thử CRUD được phép, truy vấn theo ID, fetch và cascade; kiểm tra rollback và ràng buộc FK.
- Thống nhất interface với các module liên quan trước khi merge.
