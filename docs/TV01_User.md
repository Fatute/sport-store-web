# Thành viên 1 – User & Authentication

## 1. Phạm vi
**Class:** User, Admin, Customer, Address.

Cấu hình persistence.xml, JPAUtil, GenericDAO; đăng nhập, đăng ký, phân quyền, hồ sơ, địa chỉ; quản lý GitHub.

## 2. Mapping ORM

| Quan hệ | Mapping | Fetch | Cascade | Ghi chú |
|---|---|---|---|---|
| User → Admin/Customer | Kế thừa | — | — | JOINED nếu có ba bảng dùng chung PK |
| Customer → Address | OneToMany | LAZY | PERSIST, MERGE | mappedBy customer |
| Address → Customer | ManyToOne | LAZY | Không | FK user_id |
| Customer → Cart | OneToOne | LAZY | PERSIST, MERGE | mappedBy customer |
| Customer → Order | OneToMany | LAZY | Không | mappedBy customer |
| Admin → InventoryLog | OneToMany | LAZY | Không | mappedBy admin |
| Customer → favourite_sport, favourite_brand | ElementCollection | LAZY | Tự quản lý | Bảng collection riêng |

## 3. DAO cần triển khai

| DAO | Phương thức |
|---|---|
| UserDAO | insert, update, delete (có điều kiện), findById, findByEmail, existsByEmail, updatePassword |
| AdminDAO | insert, update, delete (có điều kiện), findById, findAll |
| CustomerDAO | insert, update, delete (có điều kiện), findById, findAll, searchByName |
| AddressDAO | insert, update, delete (nếu không bị tham chiếu), findById, findByCustomerId, findDefaultAddress, setDefaultAddress |

## 4. Lưu ý nghiệp vụ

Không cascade REMOVE sang Order hoặc InventoryLog. Không orphanRemoval cho Address nếu đơn hàng còn tham chiếu. Kiểm tra chiến lược JOINED với ERD; lưu ngày sinh bằng LocalDate nếu chỉ cần ngày.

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
