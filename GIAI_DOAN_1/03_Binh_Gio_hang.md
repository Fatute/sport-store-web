# TV03 · Bình · Giỏ hàng và chọn sản phẩm thanh toán

**NEWSPORTS · Giai đoạn 1**  |  [Long](01_Long_Tai_khoan_Dia_chi.md) · [Quang](02_Quang_San_pham.md) · **Bình** · [Phát](04_Phat_Don_hang_COD.md) · [Luân](05_Luan_Kho_PostgreSQL.md)

**Kết quả cần bàn giao** — Khách thêm đúng biến thể, cập nhật được số lượng, xóa được dòng và chỉ thanh toán các dòng đã chọn. Bình phụ trách đến lúc gửi lựa chọn sang checkout. Phát phụ trách trang nhận.

> **Trước khi chạy** — Dùng [hướng dẫn PostgreSQL của Luân](05_Luan_Kho_PostgreSQL.md) để chọn đúng DB và cấu hình máy. Các đường dẫn bắt đầu bằng `/` tính từ context của ứng dụng. Ví dụ nếu context là `/sport`, mở `/sport/home`.

## 1. File cần sửa và file cần kiểm tra

| File | Việc làm |
|---|---|
| Sửa [CartServlet.java](../src/main/java/sportshop/servlet/cart/CartServlet.java) | Giữ GET tải `CartResponse` vào `cart`. POST lấy `customerId` từ session. So sánh kiểu `"add".equals(action)` để tránh lỗi khi thiếu tham số. Từ chối action lạ, số lượng sai hoặc ID trống. Ghi thành công redirect về giỏ. |
| Sửa [cart.jsp](../src/main/webapp/pages/cart.jsp) | Hiện đúng size, màu, giá biến thể, số lượng và tiền từng dòng. Giữ form GET `select-items` riêng với các form sửa và xóa. Thêm dấu hiệu `from=cart` theo mục 2. |
| Kiểm tra [CartService.java](../src/main/java/sportshop/service/cart/CartService.java) | Dùng `addToCart`, `updateQuantity`, `removeFromCart`, `getCart`. Kiểm tra gộp theo biến thể, số lượng sau khi cộng và tồn kho. Chỉ sửa nếu kiểm thử sai. |
| Kiểm tra [CartDAO.java](../src/main/java/sportshop/dao/cart/CartDAO.java), [CartResponse.java](../src/main/java/sportshop/dto/cart/CartResponse.java), [CartItemResponse.java](../src/main/java/sportshop/dto/cart/CartItemResponse.java) | Một giỏ theo khách, một dòng theo cặp `cartId + variantId`. Đối chiếu `items`, `totalUnits`, `subtotal`, `lineTotal` và `stock`. DAO mở và đóng EntityManager qua `DBUtil`. |
| Phối hợp [product-detail.jsp](../src/main/webapp/pages/product-detail.jsp), [checkout.jsp](../src/main/webapp/pages/checkout.jsp) | Quang sở hữu form thêm giỏ. Phát sửa logic chọn ở checkout. Bình cung cấp ví dụ request và cùng thử trên web. |

## 2. Thống nhất dữ liệu đầu vào và đầu ra

| Luồng | Dữ liệu gửi | Kết quả |
|---|---|---|
| Quang → Bình | POST `/cart` với `action=add&variantId=GD1-V1&quantity=1` | Thêm một size M. Gửi lần hai thì cùng dòng tăng lên 2. |
| Sửa trong giỏ | POST `/cart` với `action=update&variantId=GD1-V1&quantity=2` | Đặt số lượng bằng 2, không cộng thêm 2. |
| Xóa trong giỏ | POST `/cart` với `action=remove&variantId=GD1-V2` | Chỉ xóa size L của khách hiện tại. |
| Bình → Phát | GET `/checkout?from=cart&selectedVariantIds=GD1-V1&selectedVariantIds=GD1-V2` | Một trường lặp cho từng dòng. Có thể chuyển kèm `note` và `couponCode`. |

**Lỗi cần ưu tiên** — Khi bỏ chọn tất cả, trình duyệt bỏ hẳn trường checkbox. Trang checkout hiện tự đánh dấu mọi dòng nếu thiếu `selectedVariantIds`. Nhóm phải phân biệt “đi từ giỏ và chọn 0 dòng” với “mở checkout trực tiếp”.

- Bình thêm `<input type="hidden" name="from" value="cart">` vào form `select-items`. Kiểm tra từng checkbox có `form="select-items"` và value là `item.variantId()`.
- Phát nhận `from=cart` kèm danh sách trống thì quay lại giỏ với thông báo chọn ít nhất một dòng. Bình hiển thị thông báo một lần. POST checkout thiếu ID cũng phải bị từ chối.
- Tạm tính cả giỏ vẫn là `cart.subtotal()`. Tổng của riêng các dòng đã chọn do Phát tính lại trong preview. Không gửi giá tiền làm căn cứ đặt đơn.
- Nếu nhập vượt tồn, giữ giỏ cũ và hiện thông báo dễ hiểu. Phân biệt lỗi 400 do đầu vào, 404 do không có biến thể và 409 do tồn kho.

## 3. Nối PostgreSQL và đối chiếu

Long tạo khách A qua web. Quang cung cấp link sản phẩm. Luân xác nhận V1 còn 10, V2 chưa nhập. Thử thêm V2 khi tồn 0 trước, sau đó nhờ Luân nhập 3 để thử giỏ hai dòng. Thay email bên dưới nếu nhóm dùng khách khác.

```sql
SELECT c.cart_id, i.variant_id, i.quantity, v.price,
       i.quantity * v.price AS thanh_tien
FROM carts c
JOIN users u ON u.user_id = c.user_id
JOIN cart_items i ON i.cart_id = c.cart_id
JOIN product_variants v ON v.variant_id = i.variant_id
WHERE u.email = 'khach-a@example.test'
ORDER BY i.variant_id;
```

Với 2 size M và 1 size L, kết quả phải có hai dòng với thành tiền lần lượt là 400.000đ và 200.000đ. Chọn riêng M sang checkout thì tổng cả giỏ là 600.000đ nhưng tiền hàng cần thanh toán chỉ 400.000đ. Thêm vào giỏ chưa làm giảm tồn kho.

## 4. Nghiệm thu và bàn giao

- [ ] Long kiểm tra khách A và B có giỏ tách biệt. Chưa đăng nhập vào giỏ được chuyển về login.
- [ ] Quang và Bình thử thêm trùng size, thêm size khác, cập nhật, xóa, số lượng 0 và vượt tồn. F5 sau POST không cộng thêm.
- [ ] Bình và Phát thử chọn 0, 1 và 2 dòng. Thêm địa chỉ từ checkout rồi quay về vẫn giữ đúng lựa chọn.
- [ ] Sau khi mua riêng M, SQL chỉ còn L. Nếu đặt hàng thất bại, các dòng trước khi đặt vẫn còn. Luân xác nhận tồn không đổi khi thất bại.
- [ ] Gửi Phát ví dụ URL và số lượng hai dòng trước và sau đặt. Thống nhất lại dữ liệu nếu nhóm thử nhiều lần.

**Để sau** — Mã giảm giá và đánh giá. Khi mở lại đánh giá, cùng Quang và Long thống nhất `/reviews` với [ReviewServlet.java](../src/main/java/sportshop/servlet/cart/ReviewServlet.java), AuthFilter và form. Bổ sung `action=add`, trả về `/product-detail?productId=...`.
