# NEWSPORTS · Kế hoạch hoàn thành phần cơ bản

**23–29/12/2026 · 5 thành viên · sport-store-web**

Bản đối chiếu ngày 23/12 trên nhánh `phat`, commit `0e5d170` và phần khôi phục mật khẩu đang sửa trên máy.

**Việc cần ghép trước là địa chỉ giao hàng với checkout.** Long nhận form địa chỉ, Phát giữ lựa chọn của khách. Trong lúc đó Luân chuẩn bị PostgreSQL, Quang kiểm tra hai size và Bình thử giỏ. Ngày 25/12, một khách mới phải tự mua được hàng từ đầu đến cuối mà không cần sửa dữ liệu khách bằng SQL.

## 1. Phân công và kết quả cần giao

Bấm tên để mở phiếu việc của từng người. Mỗi phiếu có thứ tự thực hiện, file liên quan, người nhận và ca kiểm tra.

| Người chịu trách nhiệm | Giao trước khi ghép ngày 25/12 | Hoàn thiện đến hết 27/12 |
|---|---|---|
| [TV01 · Long](01_Long.md) | Phiên khách và admin, quyền truy cập, thêm địa chỉ đầu tiên rồi quay về checkout | Sửa, xóa, đặt mặc định, bảo vệ địa chỉ của đơn cũ, kiểm tra khôi phục mật khẩu |
| [TV02 · Quang](02_Quang.md) | Trang chủ, danh sách và chi tiết dùng dữ liệu thật, chọn đúng biến thể, chặn hàng ẩn hoặc hết | Tìm, lọc, sắp xếp, phân trang, gợi ý cơ bản và giao diện đánh giá |
| [TV03 · Bình](03_Binh.md) | Giỏ tách theo khách, thêm, gộp, sửa, xóa và chuyển đúng dòng được chọn | Mã giảm giá, xử lý đánh giá, nối hồ sơ và sở thích với Service |
| [TV04 · Phát](04_Phat.md) | Giữ giỏ khi thêm địa chỉ, hiện tổng trước khi đặt, tạo đơn COD, xem, hủy, quản trị và xác nhận thu | Chống ghi lặp, giữ lịch sử đơn, lọc đơn, đối chiếu tiền với Bình và Luân, ghép bản chung |
| [TV05 · Luân](05_Luan.md) | Máy khác dựng được PostgreSQL, có admin thử và hai size, tra được xuất và hoàn kho theo đơn | Quản trị sản phẩm, nhập xuất, báo cáo thực thu, thử mua đồng thời và dựng lại bản demo |

## 2. Lịch thực hiện

| Ngày | Việc nhóm cần hoàn thành | Điều kiện chuyển bước |
|---|---|---|
| **23/12** | Luân bàn giao dữ liệu GD1 và cách chạy. Long và Phát chốt cách quay về từ trang địa chỉ. Quang giao mã hai size cho Bình. Bình và Phát thử chọn 0, 1, 2 dòng. | Có máy thứ hai mở được sản phẩm. Các cặp thống nhất tên trường và ai sửa từng file. |
| **24/12** | Ghép phần khách theo thứ tự tài khoản → sản phẩm → giỏ → địa chỉ → tính tiền. Luân thử thao tác quản trị và đối chiếu kho. | Khách mới chọn riêng M, đi thêm địa chỉ rồi quay lại vẫn thấy M và tổng **430.000đ**. |
| **25/12** | Phát điều phối [C01–C10](06_Nghiem_thu.md). Chạy hai đơn riêng trên cùng bản PostgreSQL. | Đơn đầu đã thu tiền, đơn sau đã hủy, tồn M còn 8, thực thu tăng đúng 430.000đ. Ghi hai mã đơn. |
| **26/12** | Sửa lỗi còn chặn mua hàng trước. Ghép hồ sơ, sở thích, tìm kiếm, mã giảm, đánh giá, quản trị sản phẩm, kho và lọc đơn. | Mỗi trang đọc và ghi đúng dữ liệu của người dùng. Các bộ lọc có tác dụng. |
| **27/12** | Chạy [B01–B10](06_Nghiem_thu.md). Kiểm tra quyền bằng hai khách, lịch sử đơn, lỗi giữa giao dịch và cùng mua món cuối. | Mỗi người nộp mã commit, kết quả, ảnh đã che dữ liệu riêng và phần mô tả để báo cáo. |
| **28/12** | Luân dựng lại từ bản Git chốt trên máy thứ hai. Phát điều phối chạy lại các ca chính, cả nhóm tập demo và chuẩn bị dữ liệu dự phòng. | Ghi commit dùng báo cáo. Mọi ca bắt buộc đạt trên cùng phiên bản. Mọi sửa đổi sau đó phải chạy lại ca liên quan. |
| **29/12** | Báo cáo theo luồng Long → Quang → Bình → Phát → Luân. | Dùng đơn vừa tạo để chứng minh thay đổi ở giỏ, trạng thái thu tiền, tồn kho và báo cáo. |

Mốc ngày 25, 28 và 29 lấy từ bộ `ke-hoach-29-12`. Đây là lịch đề xuất theo tài liệu nhóm. Chưa thấy đề bài hoặc thang điểm riêng trong kho mã.

**Phạm vi nghiệm thu.** C01–C10 là luồng mua hàng bắt buộc chạy trước. B01–B10 hoàn tất các chức năng cơ bản còn lại của năm phân hệ. OTP có trong danh sách Servlet nên Long phải kiểm tra phần đã viết và ghi rõ tình trạng gửi thư. VietQR là phần mở rộng đã có mã. Nếu thiếu cấu hình dịch vụ ngoài, giữ COD hoạt động và tắt đường vào chức năng chưa sẵn sàng. Hoãn tải ảnh nâng cao, gợi ý phức tạp và biểu đồ bổ sung.

## 3. Những điểm đã thay đổi so với tài liệu cũ

| Ghi nhận khi đối chiếu | Quyết định cho đợt này |
|---|---|
| Tài liệu ngày 22/12 ghi lỗi `ProductServletHelper`. Hiện helper ở gói `product`, Luân đã có `ProductFormServlet` cho admin. | Hai bản đều build được. Quang kiểm tra trang khách, Luân thử thao tác ghi ở trang admin. Không cần tách lại helper theo hướng dẫn cũ. |
| `cart.jsp` đã gửi `from=cart`. `CheckoutServlet` đã xử lý bỏ chọn hết và `CartServlet` đã đọc `cartError`. | Bình và Phát kiểm tra lại bằng trình duyệt. Phần còn thiếu là giữ dữ liệu khi rời checkout và bắt buộc thấy tổng trước khi xác nhận. |
| [PageServlet](../src/main/java/sportshop/servlet/PageServlet.java) chỉ có GET cho `/addresses`, `/profile`, `/preferences`. Trên Git còn hai URL khôi phục mật khẩu. | Long chuyển địa chỉ sang Servlet thật. Bình chuyển hồ sơ và sở thích. Phát bàn giao thay đổi OTP cục bộ cho Long trước khi ghép cùng file. |
| [ReviewServlet](../src/main/java/sportshop/servlet/cart/ReviewServlet.java) nhận `/review`, còn form và Filter dùng `/reviews`. Service xử lý được thêm, sửa, xóa. | Bình sửa URL và chuyển hướng. Quang sửa form trong trang chi tiết. |
| Thử sửa địa chỉ đã dùng cho đơn trên H2 làm địa chỉ hiển thị của đơn cũ thay đổi. [OrderService](../src/main/java/sportshop/service/order/OrderService.java) đọc lại từ sổ địa chỉ. | Long bảo vệ địa chỉ đã được dùng. Phát chịu trách nhiệm kiểm tra thông tin nhận hàng của đơn sau khi sửa sổ. Chạy lại B07. |
| TV04 cũ ghi miễn phí từ 699.000đ. [CheckoutService](../src/main/java/sportshop/service/order/CheckoutService.java), đầu trang và chi tiết hiện dùng **500.000đ**. | Dùng mốc 500.000đ trên tiền hàng đã chọn trước giảm giá. Dưới mốc thu 30.000đ. Dùng dữ liệu GD1 của giai đoạn 1 cho mọi số liệu ở đây. |

**Đã kiểm tra ngày 23/12.** Đóng gói Maven ngoại tuyến bằng JDK 21 trên hai bản sao tách biệt, gồm Git `0e5d170` và bản làm việc. Cả hai tạo được WAR và qua `scripts/demo/ServiceCheck.java` với H2 trong bộ nhớ. Bản làm việc còn được thử riêng về địa chỉ, hồ sơ, sở thích, quyền tác giả đánh giá, coupon và đặt một phần giỏ. Các bước kiểm tra web trên Tomcat và PostgreSQL trong [biên bản](06_Nghiem_thu.md) vẫn cần thực hiện. Build thành công chưa chứng minh máy mới có cấu hình DB.

## 4. Quy tắc bàn giao để tránh sửa trùng

- **Long và Bình** cùng dùng `PageServlet`. Mỗi người bỏ đúng URL khi Servlet mới trong cùng thay đổi đã nhận được GET và POST. Bỏ lớp xem trước khi không còn URL. Long ghép phần đăng nhập trên header, Bình cung cấp số lượng giỏ, Quang đối chiếu liên kết danh mục.
- **Quang và Luân** chia theo trang. Quang giữ trang khách và phần truy vấn sản phẩm dùng chung. Luân giữ trang quản trị, phối hợp Quang nếu cần đổi Service hoặc DTO sản phẩm.
- **Bình và Phát** dùng chung `CouponService` của Bình. Phát tính lại tổng ở máy chủ, giữ một giao dịch đặt hàng trong `OrderDAO.placeOrder`. Luân đối chiếu nhật ký, tránh trừ kho hai lần.
- **Long** thống nhất cách tạo và kiểm tra mã CSRF. Mỗi người bổ sung kiểm tra trên các form ghi dữ liệu của mình trước B08, giữ các form quản trị đã có mã hợp lệ.
- **Cả nhóm** dùng JSP/JSTL, form GET/POST và Servlet gọi Service. Kiểm tra phiên và quyền sở hữu trước khi thao tác dữ liệu cá nhân. Sau khi ghi thành công, chuyển hướng để tải lại trang an toàn. Mỗi người làm trên nhánh cùng tên, cập nhật từ cùng bản chung trước khi ghép.

## 5. Căn cứ phân công

| Tài liệu công việc | Nội dung kế thừa |
|---|---|
| [OR_MAPPING_PLAN.md](../OR_MAPPING_PLAN.md) và [5 file Model/DAO tại cbe5419](https://github.com/Fatute/sport-store-web/tree/cbe541979032085bc0a5cee12ffe8ad141ed2b31/docs) | Giữ năm phân hệ, chủ sở hữu dữ liệu và quy tắc bảo toàn lịch sử. |
| [5 phiếu TV01–TV05 tại b9401a1](https://github.com/Fatute/sport-store-web/tree/b9401a14e197dd159d49dee905ca3777395f4d37/ke-hoach-29-12) và [rà soát DAO ngày 19/12](https://github.com/Fatute/sport-store-web/blob/b9401a14e197dd159d49dee905ca3777395f4d37/DAO_REVIEW_2026-12-19.md) | Giữ lịch, nghiệp vụ, ca thử dữ liệu sai và điều kiện bàn giao. Các lỗi cũ là ca cần thử lại. |
| [DANH_SACH_SERVLET.md](../DANH_SACH_SERVLET.md) và [hướng dẫn JSP tại a6d1afc](https://github.com/Fatute/sport-store-web/blob/a6d1afc2d6ac6e2094453259174a46b8cf5bfad8/HUONG_DAN_JSP.md) | Dùng form JSP thay cho các ví dụ API/JS cũ. Bình nhận hồ sơ và sở thích. Luân nhận quản trị sản phẩm theo phân công Servlet và commit `f363db2`. |
| [Rà soát tích hợp ngày 22/12](../RA_SOAT_VA_PHAN_CONG_TICH_HOP.md), [5 phiếu giai đoạn 1](../GIAI_DOAN_1/) và [hướng dẫn checkout](../HUONG_DAN_SUA_CHECKOUT_PHAT.md) | Giữ Long phụ trách địa chỉ vì đã có AddressService. Dùng quy ước trở về checkout và hai đơn COD của giai đoạn 1. |

Các tệp lịch sử có thể đọc tại máy bằng `git show b9401a1:ke-hoach-29-12/TV04_Don_hang.md` và lệnh tương tự ghi ở từng phiếu. Một số tài liệu ngày 22/12 và script kiểm tra H2 đang nằm ngoài Git. Khi gửi bộ kế hoạch, chuyển đủ bảy file cùng thư mục để nhóm đọc được các phiếu và biên bản.
