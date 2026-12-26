# NEWSPORTS · Biên bản nghiệm thu phần cơ bản

[Kế hoạch nhóm](README.md) · [Long](01_Long.md) · [Quang](02_Quang.md) · [Bình](03_Binh.md) · [Phát](04_Phat.md) · [Luân](05_Luan.md)

**Cách dùng.** Chạy trên Tomcat 10.1 và PostgreSQL thử. Người đứng đầu mỗi dòng chịu trách nhiệm ghi kết quả. Đổi ô trống thành “Đạt” hoặc “Lỗi”, kèm mã đơn, ảnh hoặc liên kết tới kết quả. Ghi “Chưa thử” nếu chưa chạy được. Các ô ban đầu để trống vì đây là danh sách kiểm tra trên bản web chung.

| Ngày chạy | Commit chung | Máy và context | Bộ dữ liệu | Người điều phối |
|---|---|---|---|---|
| … | … | … | GD1 | Phát |

## Chuẩn bị trước khi thử

- Luân chuẩn bị admin thử, một sản phẩm `GD1-P` có ảnh, hai biến thể xanh giá **200.000đ/chiếc**. M là `GD1-V1`, SKU `GD1-AO-M`, tồn 10. L là `GD1-V2`, SKU `GD1-AO-L`, tồn 0. Chỉ nhập L sau khi thử hết hàng ở C03.
- Long tạo hai khách A và B qua web ở hai phiên độc lập. A bắt đầu với giỏ rỗng, chưa có địa chỉ. B có địa chỉ riêng. Dùng địa chỉ và thông tin liên hệ thử.
- Ghi số đơn đã thu và thực thu đầu kỳ. Chạy C01–C10 liên tiếp trên cùng bộ dữ liệu. Dùng bản thử riêng cho các ca làm đổi dữ liệu sau đó. Không lấy tồn, giá hoặc số tổng của bộ `V01/V02` trong kế hoạch tháng 12 áp vào `GD1-V1/GD1-V2`.

## Ngày 25/12 · Khách mới mua hàng, quản trị thu tiền và hủy đơn

| Mã | Phụ trách | Thao tác và kết quả cần thấy | Kết quả và bằng chứng |
|---|---|---|---|
| C01 | Luân, Quang | Dựng từ bản Git trên máy thứ hai theo hướng dẫn, tạo WAR, khởi động không trùng URL. Mở trang chủ, tìm GD1, thấy ảnh, đăng nhập được bằng admin. Khởi động lại vẫn có dữ liệu. | ☐ |
| C02 | Long | Khách chưa đăng nhập vào giỏ được chuyển tới đăng nhập. A đăng ký, đăng xuất và đăng nhập lại. Chặn đăng ký email trùng khác hoa thường. Khách vào `/admin/orders` nhận 403. Admin mở được quản trị. | ☐ |
| C03 | Quang, Luân | M có thể chọn. L chưa có tồn nên không mua được. Thử mua 11 M bị chặn. Luân nhập 3 L rồi tải lại, thấy hai size khác ID. Tồn M/L là 10/3. | ☐ |
| C04 | Bình, Quang | Thêm M hai lần, thêm L, thử sửa số lượng, xóa và thêm lại. Chốt 2 M + 1 L thành 2 dòng, 3 chiếc, 600.000đ. B không thấy giỏ A. Chọn 0 dòng có cảnh báo, chọn 2 nhận đủ, chọn riêng M chỉ nhận M. | ☐ |
| C05 | Long, Phát | A chọn riêng M, nhập ghi chú, từ checkout đi thêm địa chỉ. Thử bỏ trống điện thoại rồi nhập đủ. Khi quay về vẫn chọn M, có ghi chú và địa chỉ vừa tạo. F5 không nhân đôi địa chỉ. | ☐ |
| C06 | Phát, Bình | Chọn COD, bỏ trống mã. Thấy 400.000đ tiền hàng + 30.000đ giao = **430.000đ** trước khi xác nhận. Bấm tính lại hai lần, chưa tạo đơn hoặc thanh toán, tồn M/L vẫn 10/3. | ☐ |
| C07 | Phát, Bình | Đặt đơn thứ nhất. Có đúng một đơn `PENDING`, một thanh toán `UNPAID`, chưa có `paidAt`. Tồn M/L là 8/3. Giỏ còn 1 L. F5 trang hoàn tất và thử gửi lặp không tạo thêm đơn. Mở đúng đơn trong lịch sử. | ☐ |
| C08 | Phát, Luân | Admin xác nhận rồi chuyển sang giao hàng. Thử hoàn tất khi chưa xác nhận thu phải bị chặn. Thu COD với `confirmCod=true`, thấy `COMPLETED/PAID` và `paidAt`. Thử lặp không đổi thời điểm thu. | ☐ |
| C09 | Phát, Luân | A thêm lại 2 M, chỉ mua M trong đơn thứ hai. Tồn M từ 8 còn 6. Hủy lúc `PENDING` về 8, trạng thái `CANCELLED`. Thử hủy lần hai vẫn 8. Đơn thứ nhất không thể hủy. Giỏ còn L. | ☐ |
| C10 | Luân, Phát | Đối chiếu hai phiếu xuất M, một phiếu hoàn M và báo cáo theo ngày thu. So với đầu kỳ, số đơn đã thu tăng **1**, thực thu tăng **430.000đ**, tiền hàng đã bán tăng **400.000đ**. Tồn M/L là **8/3**. | ☐ |

| Đối chiếu cuối buổi | Mã đơn thực tế | Trạng thái thực tế | Phiếu kho và thời điểm thu |
|---|---|---|---|
| Đơn thứ nhất, thu COD | … | … | … |
| Đơn thứ hai, hủy trước khi thu | … | … | … |

## Ngày 26–27/12 · Nghiệm thu đủ năm phân hệ

| Mã | Phụ trách | Thao tác và kết quả cần thấy | Kết quả và bằng chứng |
|---|---|---|---|
| B01 | Bình, Long | Sửa hồ sơ, đăng nhập lại vẫn đúng tên, điện thoại và ngày sinh. Tạo hai địa chỉ, sửa, chọn lại cùng mặc định vẫn chỉ một mặc định. Xóa được địa chỉ chưa dùng. Địa chỉ đã gắn đơn được bảo toàn. | ☐ |
| B02 | Bình, Quang | Chọn nhiều môn và hãng, lưu rồi đăng nhập lại. Có hãng khớp thì trang chủ ưu tiên sản phẩm đang bán phù hợp. Bỏ chọn hết vẫn lưu được. Khách vãng lai thấy sản phẩm nổi bật. | ☐ |
| B03 | Quang | Dùng đủ sản phẩm để qua trang 2. Kết hợp từ khóa, danh mục, hãng, giá, còn hàng và sắp xếp. Đổi trang giữ bộ lọc. Kết quả rỗng không có sản phẩm mẫu. Mã không tồn tại hoặc sản phẩm ẩn trả 404. | ☐ |
| B04 | Luân, Quang | Admin tạo sản phẩm hai SKU khác giá, sửa ảnh và giá, nhập và xuất, tìm theo SKU. Thử trùng SKU, xuất vượt tồn và F5. Ngừng bán, thử mua bằng giỏ đã có rồi mở bán lại. Số dư và lịch sử phải đúng. | ☐ |
| B05 | Bình, Phát | Thử các tổng ở bảng dưới. Đổi lựa chọn sau khi tính thì phải xác nhận lại. Mã sai, chưa tới hạn hoặc hết hạn báo lỗi. Không chấp nhận số tiền do trình duyệt gửi. | ☐ |
| B06 | Bình, Quang | Trên sản phẩm chưa có đánh giá, A cho 5 sao, B cho 3 sao. Hiện 2 đánh giá, trung bình 4. A sửa thành 4, trung bình 3,5. A xóa thì còn 1 đánh giá, trung bình 3. Chặn 6 sao và B sửa hoặc xóa bài A. | ☐ |
| B07 | Phát, Long | Lọc đơn bằng mã, trạng thái và tháng ở cả khách và admin. Ghi thông tin đơn trước khi cập nhật giá và địa chỉ. Sau khi sửa sổ địa chỉ, đơn cũ vẫn giữ giá, người nhận, điện thoại, địa chỉ lúc mua. | ☐ |
| B08 | Long, Phát | B không xem hoặc hủy được đơn A, không dùng hoặc sửa địa chỉ A. Thử khách vào các trang quản trị, hết phiên và gửi form ghi thiếu mã CSRF. Dữ liệu không đổi. Ghi riêng kết quả kiểm tra OTP và QR ở dưới. | ☐ |
| B09 | Phát, Luân | Trên DB thử, tạo tình huống ghi đơn lỗi sau bước ghi đầu. Đơn, chi tiết, thanh toán, nhật ký, giỏ đều hoàn tác. Với một SKU khác chỉ còn 1, cho A và B cùng đặt. Chỉ 1 đơn thành công, tồn 0, giỏ người còn lại giữ nguyên. | ☐ |
| B10 | Luân, cả nhóm | Kiểm tra báo cáo ngày thu, ngày trống, khoảng ngày sai và nhãn số liệu toàn kỳ. Chạy lại từ bản Git chốt với cấu hình riêng, kiểm tra menu, thông báo lỗi, trang 404, nút và liên kết đang hiển thị. Đủ ảnh từng người và phương án dựng lại dữ liệu. | ☐ |

### Số tiền mẫu cho B05

Dùng giỏ thử mới có 2 M và 1 L. Bình cung cấp quy tắc giảm, Luân tạo mã còn hạn hoặc hết hạn tương ứng. Phí giao căn cứ tiền hàng trước giảm. Chỉ dùng `preview` khi so sánh nhiều ca liên tiếp. Thử đặt một ca có mã trên dữ liệu riêng và so lại tổng đã lưu.

| Dòng chọn | Mã | Tiền hàng | Giảm | Phí giao | Tổng cần trả |
|---|---|---:|---:|---:|---:|
| 2 M | Trống | 400.000đ | 0đ | 30.000đ | 430.000đ |
| 2 M | `PACE10` giảm 10% | 400.000đ | 40.000đ | 30.000đ | 390.000đ |
| 2 M + 1 L | `NEWSPORTS` giảm cố định | 600.000đ | 50.000đ | 0đ | 550.000đ |
| 2 M | `OLD20` đã hết hạn | 400.000đ | — | — | Báo lỗi, không tạo đơn |

### Phần phụ thuộc cấu hình

- [ ] **Long kiểm tra OTP** bằng hộp thư thử. Từ chối mã sai, hết hạn hoặc dùng lại. Sau khi đổi mật khẩu, mật khẩu cũ bị từ chối. Nếu chưa có SMTP, ghi phần chưa thử và kiểm tra giao diện không hứa gửi thư.
- [ ] **Phát kiểm tra VietQR** khi bật. Đơn chưa được đối chiếu vẫn chưa thu, khách B không mở được QR của A. Thử xác nhận bằng dữ liệu giả lập. Khi tắt cấu hình, vẫn đặt COD được.

## Ngày 28/12 · Chốt bản báo cáo

Chạy lại C01–C10 trên bản chốt với bộ GD1 độc lập. Thử lại các ca B bị ảnh hưởng bởi thay đổi. Ghi lại từng lỗi còn mở theo mẫu dưới. Không đánh dấu hoàn thành khi còn sai quyền, tiền, tồn, lịch sử hoặc máy thứ hai chưa chạy được.

| Mã ca | Thực tế khác mong đợi | Người sửa | Hạn | Commit sửa | Người thử lại và kết quả |
|---|---|---|---|---|---|
| … | … | … | … | … | … |

Mỗi người gửi phần mô tả nghiệp vụ ngắn, ảnh kết quả đã che dữ liệu riêng và mã commit. Phát tổng hợp theo thứ tự demo trong [kế hoạch nhóm](README.md). Luân giữ bộ dữ liệu dự phòng.
