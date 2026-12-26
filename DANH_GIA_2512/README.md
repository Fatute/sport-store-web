# NEWSPORTS · Kết quả kiểm thử ngày 25/12/2026

**Mức hoàn thành ước tính 77,5%.** Có **13/20 ca đạt trọn vẹn (65%)**, 5 ca đạt một phần và 2 ca chưa dùng được từ giao diện. Khách mới đã tự mua COD được sau khi cấu hình PostgreSQL. Nhóm cần sửa cách dựng dự án từ Git, các trang tài khoản, đánh giá và giao diện thanh toán trước khi chốt demo.

[Hướng dẫn sở thích, VietQR và fuzzy search](HUONG_DAN.md) · [Trích kết quả chạy](KET_QUA.txt) · [Biên bản gốc](../KE_HOACH_CO_BAN/06_Nghiem_thu.md)

## Phạm vi và cách tính

- Nhánh `phat` tại `233f8fea259c70bf74331296f627067ceb63f946`, cùng commit với `main` trên máy. Đối chiếu mã Git, mã làm việc và kế hoạch nằm ngoài Git. Dự án VietTech trong Downloads chỉ dùng để tham khảo thuật toán tìm kiếm.
- Chấm đều 20 ca của nhóm. Đạt = 1 điểm, một phần = 0,5, chưa chạy được thao tác cốt lõi từ giao diện = 0. Kết quả `(13 + 5 × 0,5) / 20 = 77,5%`. Đây là thước đo tiến độ tự quy ước. Nhóm chưa cung cấp thang điểm môn học. Tỷ lệ này không đo độ bao phủ mã nguồn.
- C01–C10 đạt 9 trọn vẹn, 1 một phần, tương đương **95%**. B01–B10 đạt 4 trọn vẹn, 4 một phần, 2 chưa đạt, tương đương **60%**. Sở thích nằm trong B02. VietQR, gửi OTP thật và fuzzy search được ghi riêng. Không cộng điểm hai bản vá mẫu.
- JDK 21, Maven 3.9.6 ngoại tuyến, Tomcat 10.1.61, PostgreSQL 17.11 tạm và H2 trong bộ nhớ. Dùng 85 sản phẩm mẫu, thêm GD1-P và một sản phẩm để thử quản trị. Hai khách mới đăng ký qua web, một admin mẫu và các phiên thử riêng. Mọi kiểm tra ghi dữ liệu dùng DB tách biệt. Không yêu cầu tài khoản ngân hàng hoặc gửi thư ra ngoài.
- Kiểm thử HTTP trực tiếp theo từng phiên và đối chiếu SQL. Trên trình duyệt đã mở danh sách, chi tiết, thử chọn size, đăng nhập, mở sở thích, thêm giỏ, tạo địa chỉ và tính tổng. Đặt đơn, xác nhận quản trị, hủy, ghi đồng thời và VietQR được thử qua HTTP. Chưa kiểm tra trên máy vật lý thứ hai hoặc rà mọi màn hình ở mọi kích thước.

## Kết quả luồng mua hàng

| Ca | Kết quả | Quan sát |
|---|---|---|
| C01 | Một phần | Bản Git build WAR được nhưng `/home` trả 500 vì không tìm thấy `sportshopPU`. Cấp cấu hình riêng thì trang chủ, sản phẩm, ảnh và admin hoạt động. Dữ liệu còn sau khi khởi động lại Tomcat. |
| C02 | Đạt | Khách vãng lai vào giỏ bị chuyển đăng nhập. Đăng ký, đăng xuất và đăng nhập lại thành công. Email khác chữ hoa bị từ chối 409. Khách bị 403 ở 6 trang quản trị, admin được 200. |
| C03 | Đạt | Ban đầu chỉ M mua được. Mua L hết hàng hoặc mua 11 M trả 409. Nhập 3 L qua admin, chi tiết cho chọn hai mã khác nhau. |
| C04 | Đạt | Thêm, gộp, sửa, xóa, thêm lại và tách giỏ A/B đúng. 2 M + 1 L = 600.000đ. Bỏ hết có cảnh báo, chọn một hoặc hai dòng đều đúng. |
| C05 | Đạt | Chọn M và ghi chú, đi thêm địa chỉ. Chặn điện thoại trống. Lưu xong giữ M, ghi chú và chọn đúng địa chỉ mới. F5 không nhân đôi. URL khôi phục chỉ dùng một lần, F5 lần nữa quay về giỏ. |
| C06 | Đạt | Tính lại nhiều lần ra 400.000đ + 30.000đ = 430.000đ. Số đơn và thanh toán đều giữ ở 50, tồn M/L vẫn 10/3. |
| C07 | Đạt | Một đơn PENDING, một thanh toán UNPAID, chưa có paidAt. Kho 8/3, giỏ còn L. F5 trang hoàn tất không ghi thêm. Gửi lại form cũ trả 403. Mở được lịch sử. |
| C08 | Đạt | Xác nhận → giao hàng → chặn hoàn tất nếu chưa thu → xác nhận COD → COMPLETED/PAID. Thử lặp không đổi giờ thu. |
| C09 | Đạt | Đơn thứ hai làm tồn M giảm 8 → 6. Hủy hai lần chỉ hoàn về 8. Không hủy được đơn đã hoàn tất. Giỏ còn 1 L. |
| C10 | Đạt | Hai lần xuất −2 M và một lần hoàn +2 M. Tăng 1 đơn đã thu, 430.000đ thực thu, 400.000đ tiền hàng. Tồn 8 M và 3 L. |

### Hai đơn dùng để đối chiếu C07–C10

| Mã đơn thử | Trạng thái | Bằng chứng |
|---|---|---|
| `4539bbc2-197b-4438-af8d-b939ccd6907d` | COMPLETED / PAID | 430.000đ, thu lúc 09:37:46 ngày 25/12. Một phiếu xuất 2 M. |
| `e29791eb-0498-48ec-bc2e-76f81590caef` | CANCELLED / UNPAID | 430.000đ, chưa thu. Một phiếu xuất và một phiếu hoàn 2 M. |

Số dư trên được chốt ngay sau C10. Các thử nghiệm coupon, đồng thời và QR chạy sau mốc này trên cùng DB tạm. Ví dụ, sau khi hoàn tất thêm một đơn QR, báo cáo ngày tăng lên 860.000đ.

## Kết quả chức năng còn lại

| Ca | Kết quả | Quan sát và việc còn thiếu |
|---|---|---|
| B01 | Một phần | Tạo, sửa, chọn mặc định lặp, xóa địa chỉ chưa dùng và giữ lịch sử đều đúng. GET `/profile` trả 405. POST trả 200 nhưng không lưu. Gọi thẳng ProfileService lưu được. |
| B02 | Chưa đạt | Bấm “Điều chỉnh sở thích” trả 405. POST `/preferences` trả 200 nhưng bảng môn và hãng của khách mới vẫn rỗng. Service lưu, bỏ trùng và xóa hết được. Khi đã lưu đúng mã qua Service, đăng nhập lại thấy gợi ý đúng. |
| B03 | Một phần | Lọc từ khóa, danh mục, hãng, giá và tồn hoạt động với bộ lọc giao diện. Hàng ẩn, ID sai và trang vượt phạm vi trả 404. Link trang sau mất `minPrice`, `maxPrice` và `size`. URL thứ hai đúng tham số trả 200 với 2 sản phẩm, link tự sinh trả 404. |
| B04 | Đạt | Tạo hai SKU khác giá, sửa giá và ảnh. Từ chối SKU trùng và xuất vượt tồn. Kho tìm đúng AA-M, nhập 4 xuất 2 còn 2 sau tải lại. Ẩn làm chi tiết trả 404 và chặn giỏ cũ, mở lại trả 200. Ô tìm sản phẩm quản trị riêng chưa hỗ trợ SKU. |
| B05 | Đạt | Tổng thường 430.000đ, PACE10 còn 390.000đ, NEWSPORTS còn 550.000đ. Chặn OLD20, NEXT15, mã sai và thay mã sau khi tính. Đơn có PACE10 lưu 390.000đ. Tham số tổng do client gửi không thay đổi tiền đơn. |
| B06 | Chưa đạt | Form POST `/reviews` trả 404. Gọi `/review` ghi được nhưng redirect `/product?id=…` cũng 404. Thử trực tiếp thấy trung bình 4 → 3,5 → 3, chặn 6 sao và chặn người khác sửa/xóa. |
| B07 | Đạt | Lọc mã, trạng thái và tháng ở cả khách và admin. Tháng sai trả 400. Đổi giá M thành 222.000đ và sửa điện thoại, địa chỉ sau mua. Đơn đầu giữ giá 200.000đ, người nhận và địa chỉ cũ. |
| B08 | Một phần | Khách B không xem, hủy đơn hoặc dùng, sửa địa chỉ của A. Checkout, địa chỉ, hủy đơn và quản trị chặn thiếu CSRF. Giỏ và đường ghi đánh giá vẫn nhận POST không có token. |
| B09 | Đạt | Chủ động gây lỗi ở bước commit trên DB thử. Số đơn, thanh toán, dòng đơn, phiếu kho và dòng giỏ trước và sau đều là 54/54/74/170/52. Hai phiên cùng đặt V60 còn 1, đúng một đơn thành công, tồn 0, người còn lại giữ giỏ. Giao diện lỗi DB còn trả 500 thô. |
| B10 | Một phần | Báo cáo ngày trống về 0, khoảng ngày sai trả 400. Các khối theo danh mục và bán chạy lấy toàn kỳ nhưng thiếu nhãn. Menu, số giỏ, độ rộng giao diện và dựng lại từ Git còn lỗi. Chưa nghiệm thu trên máy thứ hai. |

## Thứ tự khắc phục đề xuất

| Ưu tiên | Đầu việc | Cách xác nhận đã sửa |
|---|---|---|
| P0 · Luân | [DBUtil](../src/main/java/sportshop/util/DBUtil.java) cần `META-INF/persistence.xml`. File cấu hình thật bị bỏ qua, còn `src/main/resources/persistence.xml` trong Git có 0 byte. Đưa vào Git file mẫu không chứa bí mật, hướng dẫn tạo đúng đường dẫn, schema và seed GD1 tối thiểu. Có thể dùng ảnh SVG sẵn có. | Từ bản clone mới, làm theo README, build và mở `/home`, `/products?keyword=GD1`, đăng nhập admin. Khởi động lại kiểm tra dữ liệu. |
| P0 · Bình, Long | [PageServlet](../src/main/java/sportshop/servlet/PageServlet.java) chỉ có doPost chuyển tới JSP. Tách từng URL cho Servlet có GET, POST, phiên khách, CSRF và lưu qua ProfileService. | Khách mở hồ sơ, sửa tên, điện thoại, ngày sinh. Mở sở thích, chọn nhiều mục, lưu, đăng nhập lại, bỏ chọn hết rồi lưu lần nữa. |
| P0 · Bình, Quang | [ReviewServlet](../src/main/java/sportshop/servlet/cart/ReviewServlet.java) dòng 17 và 67. Dùng thống nhất POST `/reviews` như JSP và AuthFilter. Chuyển về `/product-detail?productId=…` có mã hóa tham số. Giữ ba action và lấy chủ bài từ phiên. | Dùng hai khách thao tác ngay trên trang chi tiết. Mỗi lần ghi phải quay lại đúng sản phẩm, đúng điểm trung bình và đúng nút sửa/xóa. |
| P1 · Long, Bình | Bổ sung CSRF cho form thêm, sửa, xóa giỏ và đánh giá, rà cả logout và coupon. [CartServlet](../src/main/java/sportshop/servlet/cart/CartServlet.java) dòng 54 và ReviewServlet dòng 51 gọi `action.equals` khi thiếu action gây 500. Kiểm tra action rỗng hoặc lạ trước và trả 400. | Thiếu CSRF trả 403, action sai với token hợp lệ trả 400. Kiểm tra DB không đổi. |
| P1 · Bình, Phát | [cart.css](../src/main/webapp/css/pages/cart.css) dòng 4, 61 và [checkout.css](../src/main/webapp/css/pages/checkout.css) dòng 4, 62 cố định 1.440 px. Ở 1.280 px phần tổng tiền bị cắt. Ở 390 px checkout vẫn rộng 1.440 px. Dùng khung co giãn, bỏ chiều rộng cứng trên cột con, xếp một cột khi hẹp. [base.css](../src/main/webapp/css/base.css) dòng 266 đặt footer lệch trái 1.150 px. | Kiểm tra lại 390, 768, 1.280 và 1.440 px. Không cần cuộn ngang để thấy số tiền, nút tính lại hoặc đặt hàng. |
| P1 · Quang, Bình | [header.jspf](../src/main/webapp/pages/common/header.jspf) gửi `nam, nu, phu-kien, uu-dai` nhưng dữ liệu phân loại theo môn nên cả bốn đường vào đều rỗng. Badge trang chủ hiện 0 trong khi giỏ có 1. Dùng danh mục thật và cấp số lượng giỏ chung. Giữ toàn bộ tham số khi phân trang. | Từ menu mở ra kết quả đúng. Thêm hàng rồi quay về trang chủ vẫn thấy đúng số lượng. |
| P1 · Phát, Luân | Bắt lỗi giao dịch tại biên Servlet, ghi log nội bộ và hiện thông báo có thể thử lại. Đặt nhãn “toàn kỳ” trên các khối không dùng khoảng ngày. Tách rõ tiền nhận và đơn hoàn tất khi thêm QR. | Ca rollback không lộ stack trace. Chọn ngày không bán được hàng không làm người đọc hiểu nhầm số toàn kỳ là số của ngày đó. |
| P2 · Cả nhóm | Đưa test hồi quy vào Maven hoặc script được Git theo dõi. Cập nhật kiểm tra danh mục để gọi Servlet thật và kiểm tra từng trang. Đồng bộ hướng dẫn mật khẩu, xử lý hoặc bỏ tùy chọn “Ghi nhớ đăng nhập” đang chưa được LoginServlet đọc. | Máy mới có thể chạy lại một lệnh và thấy số bài kiểm thử thực sự được thực thi. |

## Kiểm thử công cụ và giới hạn

- `mvn -o -B verify` trên hai thư mục build mới đều biên dịch 137 tệp và tạo WAR. `src/test` chưa có lớp test. Hai lần chạy [ServiceCheck.java](../scripts/demo/ServiceCheck.java) với H2 đều qua đăng ký, đăng nhập, thu COD, kiểm tra hoàn tác, đặt và hủy. Script và bộ dữ liệu thử có trên máy nhưng chưa được Git theo dõi đầy đủ.
- `Start-Test.ps1 -Check` được chạy trên **bản sao** vì script gốc xóa dữ liệu thử cũ khi nạp lại. Bộ SQL 19 bảng qua kiểm tra. WAR thiếu thư mục `WEB-INF/classes/META-INF` nên cần tạo thư mục trong bản thử. Sau đó script đếm 85 ảnh, 17 ảnh K05, 0 ảnh P85 rồi báo lỗi. [TestCatalogFilter](../test-data/TestCatalogFilter.java) chuyển thẳng sang JSP, thiếu `mainImageUrl` do Servlet thật cung cấp. Với Servlet thật, 8 trang có 87 mã không trùng, đủ 85 trang chi tiết mẫu có ảnh chính và 91 tài nguyên được kiểm tra đều tải được.
- OTP đã thử sai 5 lần trên web, chặn reset trước xác minh. Test Service thay riêng hàm gửi thư bằng hộp thư giả trong bộ nhớ, kiểm tra mã sai, đúng, dùng lại, đổi một lần, mật khẩu cũ bị từ chối và mật khẩu mới đăng nhập được. Chưa kiểm chứng thư SMTP thật hoặc đợi hết 5 phút. Khi thiếu cấu hình, PasswordRecoveryServlet vẫn hiện thông báo kiểm tra email sau lỗi gửi.
- VietQR đã thử chế độ tắt và bật bằng thông tin giả, kiểm tra URL ảnh, quyền chủ đơn và các chuyển trạng thái. Chưa tải ảnh từ nhà cung cấp, quét bằng ứng dụng ngân hàng hoặc chuyển tiền. Các máy chủ thử đã dừng. Mã ứng dụng gốc được giữ nguyên.
