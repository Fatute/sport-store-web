# TV02 · Quang · Trang chủ, danh sách và chi tiết sản phẩm

[Kế hoạch nhóm](README.md) · [Biên bản nghiệm thu](06_Nghiem_thu.md) · Nhánh `quang`

**Bàn giao đầu tiên cho Bình ngày 23/12.** Gửi link chi tiết, mã sản phẩm, hai `variantId`, SKU, giá và tồn thực tế. Bình phải thêm đúng size bằng form trên trang chi tiết.

**Đã có** [ba Servlet sản phẩm và helper](../src/main/java/sportshop/servlet/product/). Lỗi build trong phiếu giai đoạn 1 đã được xử lý. Luân giữ trang quản trị. Quang kiểm tra dữ liệu sản phẩm sau khi Luân thêm, sửa hoặc ẩn.

## 23–24/12 · Mua đúng biến thể

- [ ] **Q1.** Mở `/home`, `/products?keyword=GD1` và `/product-detail?productId=GD1-P` với dữ liệu Luân giao. Đối chiếu ảnh, tên, giá và đường dẫn trong [cards.jspf](../src/main/webapp/pages/common/cards.jspf). Đổi context Tomcat vẫn phải tải được ảnh.
- [ ] **Q2.** Trong [product-detail.jsp](../src/main/webapp/pages/product-detail.jsp), hiển thị màu, size và giá từng biến thể. Khi hết toàn bộ, báo hết hàng và khóa nút mua. Sản phẩm ẩn hoặc không tồn tại cần trả HTTP 404 từ `ProductDetailServlet`. Hiện Servlet bắt lỗi rồi vẫn chuyển tới JSP.
- [ ] **Q3.** Gửi POST `/cart` với `action=add`, `variantId`, `quantity`. Thử `GD1-V1` size M tồn 10 và `GD1-V2` size L tồn 0. Sau khi Luân nhập 3 chiếc L, thử cả hai. Dùng thêm một sản phẩm có hai giá khác nhau để phát hiện nhầm giá gốc với giá biến thể.
- [ ] **Q4.** Kiểm tra cùng Bình và Phát rằng một mặt hàng đã vào giỏ rồi bị Luân ngừng bán sẽ bị chặn khi đặt. Dùng sản phẩm thử riêng để giữ nguyên dữ liệu demo.

## 25–27/12 · Hoàn chỉnh các trang khách

- [ ] **Q5.** [products.jsp](../src/main/webapp/pages/products.jsp) còn danh mục viết sẵn, ô `available` chưa được Servlet xử lý và chưa dùng `pageResult` để chuyển trang. Nạp `categories`, `brands` thật, ghép tìm theo tên, khoảng giá, còn hàng và sắp xếp. Lọc trước khi phân trang. Giữ điều kiện khi chuyển trang. Gửi Long danh sách liên kết danh mục hợp lệ cho header.
- [ ] **Q6.** [HomeServlet](../src/main/java/sportshop/servlet/product/HomeServlet.java) đang gán cùng nhóm sản phẩm đầu cho cả hai khối. Nhận `brandId` và mã môn từ Bình. Ưu tiên sản phẩm đang bán của hãng đã chọn, đối chiếu môn với danh mục có dữ liệu phù hợp. Khi chưa có sở thích hoặc không có kết quả, hiện sản phẩm nổi bật. Chỉ ghi “Bán chạy” nếu dùng số lượng bán thực tế do Luân cung cấp.
- [ ] **Q7.** Quang là người sửa `product-detail.jsp`. Dùng `reviews.items()`, `averageRating()`, `count()`. Form POST `/reviews` cần `action=add`, `productId`, `rating`, `comment`. Form sửa và xóa gửi `reviewId` với `action=update` hoặc `delete`. Chỉ hiện nút cho tác giả theo dữ liệu Bình cung cấp.
- [ ] **Q8.** Kiểm tra dữ liệu rỗng, hết hàng, tìm không ra, ảnh bị thiếu và trang không tồn tại. Luân thay giá hoặc ẩn sản phẩm thì trang khách phải phản ánh đúng sau khi tải lại.

## Bằng chứng hoàn thành

Gửi kết quả **C03, C04, B02–B04, B06**, kèm ảnh tìm kiếm có bộ lọc, trang chi tiết với hai giá, giỏ nhận đúng biến thể và đánh giá sau khi tải lại.

**Đối chiếu việc cũ** · [Phiếu giai đoạn 1 của Quang](../GIAI_DOAN_1/02_Quang_San_pham.md) · `git show b9401a1:ke-hoach-29-12/TV02_San_pham.md` · `git show cbe5419:docs/TV02_Product.md`.
