# Thành viên 3 – Shopping Cart & Marketing

## 1. Phạm vi
**Class:** Cart, CartItem, Coupon, Review.

Giỏ hàng, mã giảm giá, đánh giá sản phẩm; CRUD coupon và review.

## 2. Mapping ORM

| Quan hệ | Mapping | Fetch | Cascade | Ghi chú |
|---|---|---|---|---|
| Cart → Customer | OneToOne | LAZY | Không | FK user_id unique |
| Cart → CartItem | ElementCollection | LAZY | Tự quản lý | @Embeddable; bảng cart_items, FK cart_id |
| CartItem → ProductVariant | ID | — | — | variant_id |
| Coupon → Order | OneToMany | LAZY | Không | mappedBy coupon |
| Review → User | ID | — | — | user_id |
| Review → Product | ID | — | — | product_id |

## 3. DAO cần triển khai

| DAO | Phương thức |
|---|---|
| CartDAO | insert, update, delete, findById, findByCustomerId, addItem, updateQuantity, removeItem, clearCart, findItems |
| CartItem | Không có DAO riêng; CRUD thông qua CartDAO |
| CouponDAO | insert, update, delete (có điều kiện), findById, findByCode, findAll, findValidCoupons, findExpiredCoupons |
| ReviewDAO | insert, update, delete, findById, findByProductId, findByUserId, getAverageRating, countByProductId |

## 4. Lưu ý nghiệp vụ

CartItem không có ID trong hình nên chọn @Embeddable. Nếu ERD có PK riêng hoặc PK phức hợp thì dùng Entity + OneToMany ALL, orphanRemoval=true. Giỏ hàng nên cho phép 0..* item; kiểm tra trùng variant và số lượng dương. Không xóa đơn hàng khi xóa coupon.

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
