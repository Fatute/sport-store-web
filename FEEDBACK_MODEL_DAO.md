# NEWSPORTS – Rà soát Model và DAO

Mốc kiểm tra `main` tại `9c49a69`. Đối chiếu 17 lớp Model, 15 DAO, cấu hình JPA và tài liệu TV01–TV05. **Chưa sẵn sàng tích hợp checkout.** Sửa P0 trước khi chia nhau kiểm thử từng DAO.

| Mức | Ý nghĩa |
|---|---|
| P0 | Chặn khởi động JPA |
| P1 | Truy vấn lỗi, thiếu chức năng chính hoặc có nguy cơ sai dữ liệu |
| P2 | Cần thống nhất thiết kế, chuẩn hóa hoặc bổ sung kiểm thử |

## Kết quả chạy thử

Java 21 biên dịch được toàn bộ nguồn Java bằng javac. EclipseLink 5.0.2 với H2 2.3.232 ở chế độ PostgreSQL và cấu hình riêng báo lỗi khi khởi tạo `sportshopPU` vì `OrderItem.order` không tồn tại. Chỉ trong bản sao tạm, đổi tên trường quan hệ thành `order` và chỉnh các tham chiếu trong accessor để kiểm tra tiếp. Khi gọi thử các phương thức đọc trên DB trống, 6 phương thức báo JPQLException.

| DAO | Phương thức lỗi sau khi đổi tên | Đường dẫn cần sửa |
|---|---|---|
| OrderItemDAO | findByVariantId | `oi.variant.variantId` → `oi.variantId` |
| StatisticsDAO | getTopSellingVariants | `oi.orderId = o.orderId` → `JOIN oi.order o` trong FROM |
| StatisticsDAO | getTopSellingProducts | Sửa liên kết order như trên và dùng `JOIN pv.product pr` |
| StatisticsDAO | getRevenueByCategory | Sửa như dòng trên và dùng `JOIN pr.category c` |
| StatisticsDAO | getRevenueByBrand | Sửa như dòng sản phẩm và dùng `JOIN pr.brand b` |
| StatisticsDAO | getLowStockProducts | `pv.productId` không tồn tại, dùng `JOIN pv.product pr` |

Chưa kiểm thử PostgreSQL thật, WAR/Tomcat, CRUD đầy đủ hay tải đồng thời. Thư mục db chưa có DDL để xác nhận tên cột, khóa ngoại và ràng buộc thực tế. Các mục dưới đây ngoài kết quả chạy thử là nhận xét từ mã nguồn và tài liệu.

## TV04 – Đơn hàng và thanh toán

**P0 – Order.java và OrderItem.java.** `Order.orderItems` dùng `mappedBy = "order"` trong khi trường sở hữu là `private Order orderId`. JPA đối chiếu tên thuộc tính Java. Giữ tên cột SQL `order_id`, đổi trường thành `order`. Getter hiện tại có thể dereference null. Setter hiện tại gọi `this.orderId.setOrderId(...)`, có thể gây NullPointerException hoặc thay đổi khóa chính của đơn cha. Thay cả hai bằng accessor nhận và trả về Order.

```java
// OrderItem.java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "order_id", nullable = false)
private Order order;

public Order getOrder() { return order; }
public void setOrder(Order order) { this.order = order; }

// Order.java
public void addItem(OrderItem item) {
    item.setOrder(this);
    orderItems.add(item);
}
```

Giữ PERSIST, MERGE và orphanRemoval=false. Constructor nhận danh sách nên khởi tạo danh sách riêng rồi gọi addItem cho từng phần tử để phía sở hữu thực sự ghi khóa ngoại.

- **P1 – OrderItemDAO dòng 77 và 99.** Sau thay đổi trên, giữ `oi.order.orderId = :orderId`. TV04 quy định variant là ID chuỗi nên dùng `oi.variantId = :variantId`. Không cần thêm entity variant chỉ để sửa JPQL.
- **P1 – Order.** Constructor nhận Address nhưng bỏ qua. Bổ sung `addressId` theo TV04 và thời điểm tạo đơn. Vì checkout.js thu tên, điện thoại, địa chỉ đầy đủ, nên lưu thêm bản sao thông tin nhận hàng lúc đặt để việc sửa sổ địa chỉ không làm đổi lịch sử. Nếu cho nhập địa chỉ mới, cần quy định cách lưu khi chưa có ID.
- **P1 – Payment và PaymentDAO.** Thiếu `findByTransactionCode`. `findByOrderId` gọi getSingleResult nhưng mapping không đảm bảo order_id duy nhất. Nếu cho thanh toán lại, trả danh sách và xác định giao dịch thành công. Nếu mỗi đơn chỉ có một bản ghi, thêm ràng buộc unique. Khi chuyển sang PAID, cập nhật paidAt trong cùng giao dịch để báo cáo theo ngày ghi nhận được. Kiểm tra tên cột `pay_at` với DDL.
- **P1 – OrderDAO.** cancelOrder đã giới hạn PENDING. updateStatus cho đổi tự do nên cần kiểm tra trạng thái nguồn và đích, tránh ghi đè đơn đã hủy. Kiểm tra số dòng cập nhật. Đảm bảo đơn đã chốt không bị sửa chi tiết qua update/merge.
- **P2 – OrderDAO và OrderItemDAO.** Thiếu delete có điều kiện theo TV04. Chỉ triển khai khi nhóm hỗ trợ đơn nháp. Nếu không, ghi rõ quyết định trong tài liệu. Không xóa lịch sử thanh toán.

**Kiểm thử:** lưu đơn hai dòng rồi đọc lại bằng findWithItems và tìm theo variant. Đổi địa chỉ khách sau đặt hàng, hủy hai lần, thanh toán lại và kiểm tra doanh thu chỉ cộng một lần.

## TV05 – Kho và thống kê

- **P1 – StatisticsDAO.** Sửa năm truy vấn trong bảng. Với variantId dạng chuỗi, có thể dùng mẫu bên dưới. Khi tính doanh thu, cần thống nhất điều kiện COMPLETED và PAID. Tổng hiện nối trực tiếp Payment nên hai bản ghi PAID có thể nhân đôi số tiền. Dùng EXISTS nếu chỉ cần xác nhận đã thanh toán và quy định mốc thanh toán duy nhất cho báo cáo theo kỳ. Báo cáo theo hãng và danh mục đang lấy giá dòng hàng trước giảm giá, chỉ lọc COMPLETED. Cần ghi rõ doanh số gộp hoặc phân bổ giảm giá nếu yêu cầu khớp tổng thu.
- **P1 – Kiểu tiền.** Order.totalAmount là BigDecimal nhưng bốn hàm tổng doanh thu dùng Double và 0.0. Dùng `SUM(o.totalAmount)` với BigDecimal và xử lý null thành BigDecimal.ZERO. Đồng bộ giá sản phẩm, biến thể, đơn giá lúc mua và giá trị coupon dạng tiền. Kiểm thử cả dữ liệu có số lẻ.
- **P1 – getLowStockProducts.** Truy vấn bắt đầu từ InventoryLog bỏ sót biến thể chưa có log. Bắt đầu từ ProductVariant, ghép trái log theo variant_id rồi COALESCE về 0. Có thể dùng SQL native nếu cần. Ghi tồn đầu kỳ bằng log và kiểm tra đồng thời khi xuất kho.
- **P1 – InventoryLogDAO.insert.** Đang rollback rồi chỉ in stack trace, khiến bên gọi có thể hiểu là đã ghi kho. Ném lại ngoại lệ và cho phép dùng transaction chung. Đặt createQuery và setParameter trong try-with-resources để lỗi JPQL cũng đóng EntityManager.
- **P2 – InventoryLog.** Giữ cách ghi nối tiếp, không sửa/xóa log cũ. Bổ sung thời điểm mặc định qua PrePersist nếu chưa có, kiểm tra biến thể tồn tại và dấu của quantityChange. Chuẩn hóa `Select i IventoryLog ...` thành `SELECT i FROM InventoryLog i ORDER BY i.createdAt DESC`. EclipseLink đã chấp nhận alias thừa trong lần thử.

```sql
SELECT pr.productId, pr.productName, SUM(oi.quantity)
FROM OrderItem oi JOIN oi.order o, ProductVariant pv JOIN pv.product pr
WHERE oi.variantId = pv.variantId AND o.status = :orderStatus
GROUP BY pr.productId, pr.productName
ORDER BY SUM(oi.quantity) DESC
```

Mẫu JPQL trên minh họa liên kết và số lượng. Giữ thêm cột tiền nếu bên gọi cần đủ bốn giá trị.

**Kiểm thử:** biến thể chưa nhập, nhập 10 xuất 3, đơn hoàn tất chưa trả tiền, hai giao dịch cùng đơn, giao dịch đúng đầu ngày và đầu tháng kế tiếp.

## TV01 – Tài khoản, khách hàng và địa chỉ

- **Đã phù hợp:** User dùng JOINED. Customer và Admin dùng khóa chung user_id. Quan hệ Customer–Address, Customer–Cart và Admin–InventoryLog có phía sở hữu tương ứng.
- **P1 – AddressDAO.setDefaultAddress.** Đọc target trước bulk UPDATE rồi đặt lại true trên entity đang được quản lý. Khi chọn lại chính địa chỉ mặc định, JPA có thể thấy giá trị Java không đổi và không ghi lại true. Dùng hai UPDATE có điều kiện trong cùng transaction sau khi xác minh quyền sở hữu, kiểm tra số dòng và làm mới persistence context. Với PostgreSQL, cân nhắc unique index có điều kiện trên user_id khi is_default=true.
- **P1 – UserDAO.** Tìm email không phân biệt hoa thường nhưng unique trên email nguyên bản có thể cho phép hai giá trị khác nhau về hoa thường. Chuẩn hóa khi ghi và dùng ràng buộc tương ứng trong DB.
- **P2 – UserDAO, CustomerDAO, AdminDAO, AddressDAO.** Các hàm delete đang bị comment. Chốt chính sách vô hiệu hóa tài khoản hoặc xóa có điều kiện. Kiểm tra đơn hàng, nhật ký và địa chỉ từng được tham chiếu. Bổ sung kiểm thử cập nhật sở thích và đọc sau khi đóng EntityManager.

**Kiểm thử:** chọn lại địa chỉ mặc định, chọn địa chỉ người khác, tạo hai email chỉ khác chữ hoa và lưu Customer kèm Cart.

## TV02 – Sản phẩm

- **Đã phù hợp:** đủ năm DAO theo TV02. Product liên kết Brand và Category, các truy vấn tìm theo hai quan hệ này dùng đúng tên trường.
- **P1 – ProductVariant và ProductImage.** Thiếu getter/setter cho `ProductVariant.product` và `ProductImage.variant`. Các constructor cũng không gán hai quan hệ này. JPA đọc được bằng field access nhưng code tạo mới khó gán phía sở hữu. Bổ sung accessor và helper hai chiều. Đồng bộ ProductImage.productId với variant.product.productId khi có variant.
- **P1 – Product và ProductVariant.** So với TV02, thiếu PERSIST/MERGE trên variants và ALL với orphanRemoval=true trên productImages. Chỉ dùng xóa ảnh tự động nếu ảnh thuộc riêng một biến thể. Khởi tạo danh sách ở khai báo trường.
- **P1 – ProductDAO và ProductVariantDAO.** Khi xóa mới kiểm tra một số liên kết như ảnh, biến thể. Cần bảo vệ Review, CartItem, OrderItem và InventoryLog đang lưu ID chuỗi bằng FK hoặc kiểm tra tương ứng. Ưu tiên ngừng bán sản phẩm đã phát sinh lịch sử.
- **P2 – Brand và Category.** Khai báo collection bằng List, khởi tạo bằng ArrayList. Thống nhất null cho danh mục gốc. Rà soát tên cột mặc định như categoryId, parentId, productName, basePrice và ProductImage.productId so với snake_case trong DDL.
- **P2 – ProductImageDAO, CategoryDAO và ProductVariantDAO.** Đảm bảo SKU, slug và ảnh đại diện có tính duy nhất theo phạm vi nghiệp vụ. findProductDetail tải variants nhưng chưa tải ảnh. Nếu trang cần ảnh, dùng truy vấn bổ sung hoặc DTO trước khi đóng EntityManager. Áp bộ lọc active cho luồng khách hàng.

**Kiểm thử:** tạo sản phẩm hai biến thể kèm ảnh, đọc lại khóa ngoại, tìm theo SKU, thử xóa biến thể đã bán và kiểm tra kết quả tìm sản phẩm ngừng bán.

## TV03 – Giỏ hàng, coupon và đánh giá

- **Đã phù hợp:** CartItem là Embeddable trong ElementCollection. Theo TV03, giữ variantId dạng String và quản lý qua CartDAO. Không thiếu CartItemDAO. Coupon.orders không cascade xóa đơn.
- **P1 – CartDAO.addItem.** Điều kiện chỉ kiểm tra item null dù thông báo yêu cầu số lượng dương. Kiểm tra variantId null/rỗng, quantity > 0, biến thể còn bán và tồn kho. Giữ logic gộp cùng biến thể. Thêm unique(cart_id, variant_id), CHECK quantity > 0 và cơ chế chống mất cập nhật khi hai yêu cầu đồng thời.
- **P1 – CouponDAO chưa có.** Bổ sung insert, update, delete có điều kiện, findById, findByCode, findAll, findValidCoupons, findExpiredCoupons. Thống nhất hiệu lực đầu/cuối, trường hợp không ngày hết hạn, giới hạn phần trăm và mức giảm tối đa. Tính lại giảm giá ở server.
- **P1 – ReviewDAO chưa có.** Bổ sung insert, update, delete, findById, findByProductId, findByUserId, getAverageRating, countByProductId. Kiểm tra rating từ 1 đến 5, người viết và sản phẩm tồn tại, quyền sửa/xóa. Quy định kết quả trung bình khi chưa có đánh giá.
- **P2 – CartDAO.** Thiếu delete theo TV03. Phân biệt xóa giỏ với clearCart. Khi checkout chỉ xóa dòng đã mua như checkout.js. updateQuantity và removeItem nên trả kết quả khi không tìm thấy variant.

**Kiểm thử:** thêm 0 hoặc số âm, thêm trùng biến thể, mua một phần giỏ, coupon vừa hết hạn, đánh giá ngoài khoảng và sản phẩm chưa có đánh giá.

## Việc chung trước khi tích hợp

1. **Cấu hình.** Git theo dõi file rỗng `src/main/resources/persistence.xml`. File thực trong META-INF bị ignore. Bổ sung mẫu đúng vị trí và hướng dẫn nạp thông tin kết nối ngoài Git. DBUtil dùng EclipseLink, các thuộc tính hibernate.hikari không cấu hình pool cho provider này. Tránh schema-generation=create khi dùng DB chung đã có bảng.
2. **Transaction.** DAO đang tự mở EntityManager và commit riêng. Cho phép Service truyền cùng EntityManager vào các DAO ghi đơn, chi tiết, thanh toán, log kho và giỏ. Thử gây lỗi ở bước ghi log và xác nhận mọi thay đổi cùng rollback. Tách thời gian chờ cổng thanh toán khỏi transaction DB.
3. **Khóa và ràng buộc.** Nhiều ID String khởi tạo bằng chuỗi rỗng. Thống nhất nơi sinh ID trước persist, từ chối ID rỗng. Bổ sung DDL hoặc migration để kiểm tra FK cho các trường lưu ID thuần. Chưa có test tự động trong src/test.
4. **Thứ tự nghiệm thu.** Khởi tạo JPA → chạy mọi truy vấn đọc → kiểm thử ghi và rollback → kiểm thử PostgreSQL với dữ liệu mẫu → ghép Service, Servlet và giao diện. Frontend hiện vẫn lưu dữ liệu ở trình duyệt.
