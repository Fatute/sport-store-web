# Thành viên 4 – Order & Payment

## 1. Phạm vi
**Class:** Order, OrderItem, Payment.

Checkout, đặt hàng, thanh toán, lịch sử mua hàng, cập nhật trạng thái và hủy đơn.

## 2. Mapping ORM

| Quan hệ | Mapping | Fetch | Cascade | Ghi chú |
|---|---|---|---|---|
| Order → Customer | ManyToOne | LAZY | Không | FK user_id |
| Order → Coupon | ManyToOne | LAZY | Không | FK coupon_id |
| Order → OrderItem | OneToMany | LAZY | PERSIST, MERGE | mappedBy order; orphanRemoval=false |
| OrderItem → Order | ManyToOne | LAZY | Không | FK order_id |
| Order → Address | ID | — | — | address_id |
| OrderItem → ProductVariant | ID | — | — | variant_id |
| Payment → Order | ID | — | — | order_id |

## 3. DAO cần triển khai

| DAO | Phương thức |
|---|---|
| OrderDAO | insert, update, delete (chỉ đơn nháp nếu được phép), findById, findAll, findByCustomerId, findByStatus, findByCouponId, updateStatus, cancelOrder, findWithItems, countByStatus |
| OrderItemDAO | insert, update, delete (chỉ đơn nháp), findById, findByOrderId, findByVariantId |
| PaymentDAO | insert, update, findById, findByOrderId, findByTransactionCode, findByStatus, updateStatus; không delete thông thường |

## 4. Lưu ý nghiệp vụ

Không cascade REMOVE hoặc orphanRemoval cho chi tiết đơn đã ghi nhận. Hủy bằng status. Lưu giá tại thời điểm mua, cân nhắc BigDecimal và snapshot địa chỉ. Coupon nên là 0..1 nếu không bắt buộc. Cần created_at cho thống kê. Phối hợp TV3 và TV5 để checkout, trừ kho và làm rỗng giỏ trong transaction phù hợp; không giữ transaction DB trong lúc chờ cổng thanh toán.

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
