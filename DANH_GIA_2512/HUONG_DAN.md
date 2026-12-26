# Hướng dẫn tiếp theo cho NEWSPORTS

[Đánh giá 20 ca](README.md) · [Mẫu sở thích](01-so-thich.patch) · [Mẫu fuzzy search](02-fuzzy-search.patch) · [Kết quả thử](KET_QUA.txt)

**Nên làm theo thứ tự** dựng lại từ Git → nối hồ sơ, sở thích và đánh giá → kiểm tra QR → mở rộng tìm kiếm. Hai bản vá là ví dụ để học và thử riêng cho commit `233f8fe`. Đã kiểm thử chung trên bản sao với JDK 21, Tomcat 10.1 và PostgreSQL. Chưa áp dụng vào `src`. Chúng không sửa hồ sơ, đánh giá, cấu hình DB hoặc toàn bộ giao diện di động.

## 1. Bình và Quang nối sở thích

### Từ trang web đến dữ liệu

Mở [preferences.jsp](../src/main/webapp/pages/preferences.jsp) và đối chiếu [ProfileService](../src/main/java/sportshop/service/customer/ProfileService.java), [Customer](../src/main/java/sportshop/model/customer/Customer.java) và [HomeServlet](../src/main/java/sportshop/servlet/product/HomeServlet.java). Hai bảng `customer_favourite_sport` và `customer_favourite_brand` đã được ánh xạ. Không cần thêm bảng để lưu lựa chọn cơ bản.

1. Chuyển riêng `/preferences` khỏi [PageServlet](../src/main/java/sportshop/servlet/PageServlet.java) sang `PreferencesServlet` trong gói `servlet.customer`. Giữ URL trong AuthFilter. GET lấy `customerId` từ phiên, kiểm tra vai trò khách, nạp `preferences`, `brands` và `recommendations`. Tạo token CSRF và gửi trong ô ẩn.
2. Dùng `getParameterValues("sports")` và `getParameterValues("brands")` để nhận nhiều giá trị. Khi bỏ hết, trình duyệt không gửi tên trường. Chuyển giá trị thiếu thành `List.of()`. Loại trùng, kiểm tra môn hợp lệ và hãng có trong danh mục. Từ chối dữ liệu sai trước khi ghi.
3. POST kiểm tra token, gọi `profiles.updatePreferences(customerId, sports, brands)` rồi redirect `/home`. GET tiếp theo đánh dấu checkbox dựa trên dữ liệu đã lưu. Khi khách không chọn gì, trang chủ vẫn có sản phẩm nổi bật.
4. Dùng chung một cách đổi mã sở thích sang danh mục cho cả trang chủ và phần xem trước. [ProductService](../src/main/java/sportshop/service/product/ProductService.java) đã có `listRecommendedProducts` ưu tiên khớp cả hãng lẫn môn, rồi hãng, rồi môn, với tối đa 4 thẻ khi gọi từ trang chủ.

| Trường | Ví dụ đúng trong form | Điều cần thống nhất |
|---|---|---|
| `sports` | `running`, `football`, `badminton`, `pickleball` | Dữ liệu cũ có `Chạy bộ`, `Đá banh`, `Cầu lông`, `Pickleball`. Bản mẫu đổi tên cũ sang mã khi đọc và lưu mã ở lần ghi tiếp theo. |
| `brands` | `B01`, `B02` | Dữ liệu cũ có `Adidas`, `Nike`. Thử trực tiếp riêng hãng với `Adidas` trả 0 gợi ý, với `B01` trả 4. Tra tên theo danh mục để lấy ID thật. |
| `customerId` | Lấy từ session | Không thêm ô nhập mã khách vào form. Hai phiên độc lập phải thấy sở thích riêng. |

Mẫu `01-so-thich.patch` bổ sung Pickleball, chuyển logic ghép môn từ HomeServlet vào `PreferenceOptions` để dùng chung, giữ cách ghép bằng từ khóa của dự án. Bộ 85 sản phẩm chưa có danh mục riêng cho tập luyện và đạp xe. Nếu nhóm thêm môn mới, cập nhật danh mục, khóa môn và checkbox cùng lúc. Khi dữ liệu ổn định nên gắn mã môn với danh mục rõ ràng để tránh ghép nhầm do tên gần nhau.

**Ca tự thử** — Đăng nhập khách A, chọn chạy bộ và Pickleball cùng hai hãng Nike, Selkirk. Lưu rồi đăng xuất và vào lại. A vẫn thấy đủ bốn lựa chọn, B không thấy lựa chọn của A. Bỏ hết rồi lưu, gợi ý riêng biến mất. Gửi hãng không tồn tại bị 400 và thiếu CSRF bị 403.

**Việc sát bên** — `/profile` vẫn cần `ProfileServlet` tương tự. GET gắn `profile = getProfile(customerId)`. POST nhận `fullName`, `phoneNumber` và `dateOfBirth`, chuyển ngày trống thành null, báo lỗi nếu ngày sai, tạo `ProfileRequest` rồi gọi `updateProfile`. Email chỉ đọc. Khi hai URL đã có Servlet riêng, bỏ PageServlet xem trước.

## 2. Phát và Luân kiểm tra VietQR

### Bật đúng cấu hình

[VietQr.java](../src/main/java/sportshop/service/order/VietQr.java) lấy ba giá trị bằng `System.getenv` khi lớp được nạp. Trong IntelliJ, mở cấu hình chạy Smart Tomcat, điền các biến vào **Environment variables** của tiến trình Tomcat rồi khởi động lại. Chỉ ghi file `.env` không đảm bảo Tomcat đọc được biến.

| Biến | Giá trị cần dùng |
|---|---|
| `VIETQR_BANK_ID` | Mã BIN hoặc mã ngân hàng được nhà cung cấp hỗ trợ |
| `VIETQR_ACCOUNT_NO` | Số tài khoản thụ hưởng đúng, giữ dạng chuỗi để tránh mất số 0 đầu |
| `VIETQR_ACCOUNT_NAME` | Tên người nhận hiển thị cạnh QR |

Giữ thông tin thật ngoài Git. Dùng dữ liệu giả khi chỉ kiểm tra nhánh xử lý nội bộ. Chuỗi `TESTONLY` qua điều kiện kiểm tra định dạng trong mã nhưng không chứng minh ngân hàng hoặc tài khoản hợp lệ. Nếu bỏ cấu hình, lựa chọn QR phải bị khóa và COD vẫn chạy.

### Đường đi của một đơn 430.000đ

| Thao tác | Kết quả phải thấy |
|---|---|
| Chọn VIETQR, đi thêm địa chỉ rồi trở về | Vẫn chọn QR và đúng dòng giỏ. Tính lại từ giá và tồn trên máy chủ. |
| Đặt đơn | [CheckoutServlet](../src/main/java/sportshop/servlet/order/CheckoutServlet.java) chuyển sang `/payment-qr?orderId=…`. Đơn PENDING, thanh toán UNPAID, chưa có paidAt. |
| Chủ đơn mở lại QR | [PaymentQrServlet](../src/main/java/sportshop/servlet/order/PaymentQrServlet.java) trả 200 và `Cache-Control: no-store`. URL ảnh có `amount=430000` và `addInfo=NS` kèm 32 ký tự UUID bỏ gạch nối. Người chưa đăng nhập được chuyển tới login, khách khác nhận 404. |
| Admin xác nhận khi chưa tích ô đối chiếu | Trạng thái vẫn PENDING/UNPAID. Mở trang hoặc quét QR không phải bằng chứng đã nhận tiền. |
| Admin đối chiếu đủ tiền và mã đơn, gửi `confirmTransfer=true` khi chuyển CONFIRMED | [PaymentDAO](../src/main/java/sportshop/dao/order/PaymentDAO.java) khóa đơn và thanh toán, ghi CONFIRMED/PAID cùng paidAt. Gửi lại không đổi giờ thu. QR cũ chuyển về chi tiết. |
| Giao và hoàn tất | SHIPPING → COMPLETED, giữ PAID và paidAt, không yêu cầu thu COD thêm. Hủy lúc chờ thanh toán phải hoàn kho một lần và vô hiệu trang QR của đơn đó. |

Trang dùng mẫu `qr_only.svg` của [VietQR Quick Link](https://www.vietqr.io/qr-dong). Theo quy ước của Quick Link, nội dung tối đa 50 ký tự, không có ký tự đặc biệt. Chuỗi thử có 34 ký tự chữ và số. Khi thử tích hợp thực tế, kiểm tra tên người nhận, số tiền và nội dung trên màn hình xem trước của ứng dụng ngân hàng, rồi dừng trước khi xác nhận giao dịch. Ảnh QR và khả năng nhận tiền thật chưa được kiểm chứng trong đợt này.

### Những điểm cần quyết định trước demo

- **Ý nghĩa doanh thu.** [StatisticsDAO](../src/main/java/sportshop/dao/admin/StatisticsDAO.java) dòng 16 chỉ cộng đơn COMPLETED và PAID theo ngày paidAt. Đã quan sát KPI giữ 430.000đ sau khi admin xác nhận thêm 430.000đ QR, sau khi giao xong mới tăng thành 860.000đ. Nếu giữ công thức, đổi nhãn cho đúng. Nếu cần báo số tiền đã nhận, thêm một chỉ số riêng theo PAID và paidAt. Tách doanh số hàng đã giao để không cộng nhầm phí vận chuyển.
- **Đối soát.** Hiện xác nhận bằng checkbox, `transaction_code` của đơn thử còn null. Có thể bổ sung mã giao dịch thật do admin tra trên sao kê, ghi người và giờ xác nhận, chặn trùng mã trong DB. Mã `NS…` là nội dung tham chiếu của đơn, khác với mã giao dịch do ngân hàng cấp.
- **Chuyển tiền đến muộn.** Nếu đơn đã hủy nhưng có tiền về, đưa vào danh sách đối soát thủ công. Không tự mở lại đơn đã hoàn kho. Với bài cơ bản, giữ cách xác nhận thủ công và ghi rõ giới hạn. Chỉ thiết kế webhook khi đã có nhà cung cấp và môi trường thử.

## 3. Quang làm fuzzy search

“Fuji search” được hiểu là **fuzzy search**, tìm gần đúng như `searchProducts` trong dự án VietTech tham khảo. Bản NEWSPORTS đang so chuỗi bằng `LOWER … LIKE` trên tên hoặc mã trong [ProductDAO](../src/main/java/sportshop/dao/product/ProductDAO.java) dòng 397. Trên DB thử locale C, `Chạy bộ` tìm thấy nhưng `chay bo` không thấy. `adidas` tìm được, `adiddas` không có kết quả.

### Cách đọc bản mẫu 02

1. Giữ GET `/products?keyword=…` và [ProductListServlet](../src/main/java/sportshop/servlet/product/ProductListServlet.java). Khi từ khóa trống, giữ truy vấn danh sách cũ. Khi có từ khóa, giữ điều kiện đang bán, hãng, danh mục, khoảng giá và còn hàng trước khi tìm.
2. Trong `ProductService.listProducts(query, availableOnly)`, lấy tập sản phẩm ứng viên với `keyword=null`. Nếu dùng LIKE với chữ gõ sai trước, sản phẩm cần tìm có thể bị loại ngay. Nếu chỉ tìm trong 12 sản phẩm của trang đầu, sẽ bỏ sót các trang sau.
3. `ProductSearch.normalize` chuyển chữ thường, đổi `đ` thành `d`, tách dấu Unicode bằng NFD, bỏ dấu và gộp khoảng trắng. Chuẩn hóa truy vấn và dữ liệu cùng cách. Đọc các SKU theo nhóm qua `ProductVariantDAO.findByProductIds`.
4. Ưu tiên khớp mã sản phẩm hoặc SKU, tên đầy đủ, tiền tố rồi từng từ. Mỗi từ truy vấn phải khớp một phần dữ liệu. Với từ chữ cái từ 4 ký tự, mẫu cho phép thêm, xóa, thay một chữ hoặc đảo hai chữ liền nhau. Không nới lỏng như vậy với số và mã ngắn. Đây là mẫu giới hạn một lỗi, không cần thêm thư viện.
5. Dùng điểm liên quan khi chưa chọn sắp xếp. Nếu khách chọn giá, giữ thứ tự giá của DAO. Tính `total` trên tập đã lọc, sau đó cắt đúng trang rồi mới tải ảnh. Link Trước/Sau giữ `size`, `minPrice`, `maxPrice` và các trường cũ.

| Thử trên bộ GD1 và 85 sản phẩm | Kết quả bản mẫu |
|---|---|
| `ao gd1`, `Áo GD1`, `Chay bo`, `ao nike chay bo` | Có GD1-P |
| `GD1-AO-M` hoặc `GD1-P` | GD1-P đứng đầu |
| `adiddas` hoặc `adiads` | Tìm được Adidas, có P18 |
| `xyzxyzxyz`, `GD1` kèm hãng B01, SKU M kèm K01 | Rỗng |
| `P59` với `available=true` | Không hiện món hết hàng |
| `adiddas`, B01, còn hàng, giá 10.000–3.000.000đ, 2 sản phẩm/trang, tăng dần | Giữ tham số sang trang 2, bốn giá đầu là 259.000, 259.000, 259.000 và 309.000đ |

**Giới hạn của ví dụ** — Quét danh sách ứng viên trong Java phù hợp bài demo nhỏ này. Mẫu giới hạn từ khóa 100 ký tự, chưa đo tải với danh mục lớn. Khi dữ liệu tăng, nên chuyển xếp hạng và phân trang xuống DB rồi đo lại. Mẫu chỉ thay phần tìm của khách. `/admin/products` vẫn tìm theo tên và ID, `/admin/inventory` đã tìm được SKU.

## 4. Dùng thử các bản vá

Từ thư mục dự án, kiểm tra trên nhánh hoặc bản sao dùng để thực hành. Hai lệnh sau chỉ kiểm tra khả năng áp dụng.

```powershell
git apply --check DANH_GIA_2512/01-so-thich.patch
git apply --check DANH_GIA_2512/02-fuzzy-search.patch
```

Khi muốn ghép, chỉ chạy dòng tương ứng với phần cần thử trên bản sao. Maven cần JDK 21. Máy kiểm thử dùng Maven trong `.m2/wrapper` vì `mvn` chưa có trong PATH. Có thể chạy mục **Lifecycle → verify** trong IntelliJ.

```powershell
git apply DANH_GIA_2512/01-so-thich.patch
git apply DANH_GIA_2512/02-fuzzy-search.patch
mvn verify
```

Cấp cấu hình `sportshopPU` trỏ tới PostgreSQL thử và triển khai WAR trực tiếp trên Tomcat. Tránh dùng `TestCatalogFilter` khi đánh giá tìm kiếm vì nó bỏ qua Servlet thực. Không chạy `Start-Test.ps1` vào bộ dữ liệu cần giữ vì script sẽ nạp lại 19 bảng. Chạy lại B02, B03, B08 và kiểm tra giỏ, checkout sau khi ghép. Mỗi bản vá đã qua `git apply --check` ở commit gốc. Nếu nhóm đổi các tệp liên quan, đối chiếu lại từng thay đổi trước khi áp dụng.
