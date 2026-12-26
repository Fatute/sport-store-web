# NEWSPORTS · Cập nhật 07:28 ngày 26/12/2026

**80% theo thang ngày 25/12**, tăng 2,5 điểm phần trăm. So sánh 233f8fe → 9104314 trên nhánh phat, cùng mã với main trên máy. Hai merge sáng nay là #42 Luân và #43 Long. Tổng cộng có 15 commit kể cả merge kể từ mốc đánh giá cũ.

Dùng [bảng 20 ca hôm qua](README.md) và cập nhật theo các kiểm thử liên quan. 14 đạt, 4 một phần (C01, B03, B08, B10), 2 chưa đạt (B02, B06). Phần chưa chạy lại giữ kết quả cũ, gồm kiểm thử cạnh tranh món cuối và giao diện trên trình duyệt.

| Ca | Thay đổi có bằng chứng |
|---|---|
| C01 | Git đã có bộ cài PostgreSQL, mẫu cấu hình và README. Dựng mới 19 bảng từ install.psql, mở trang chủ, tìm GD1, tải ảnh, đăng nhập admin và khởi động lại Tomcat thành công. Chưa kiểm tra trên máy thứ hai nên giữ nửa điểm. Nếu đạt bước này sẽ là 82,5%. |
| B01 | Tăng từ một phần lên đạt. Hồ sơ lưu được tên, số điện thoại và ngày sinh qua POST rồi đăng nhập lại. POST thiếu token bị chặn. Phần địa chỉ có kết quả ngày 25/12 và hôm nay tạo mới thành công. |
| B08 | Giỏ chặn thiếu csrfToken bằng 403, thiếu action khi đã có token trả 400, thêm L hết hàng trả 409. Thêm và sửa M thành công. ReviewServlet vẫn chưa kiểm tra CSRF. |
| B10 | Đã có nhãn toàn kỳ, tách tiền nhận và doanh thu hoàn tất. AdminDataErrorFilter bao phủ trang sản phẩm, kho và doanh thu, chưa bao phủ checkout. Chưa gây lại lỗi DB trong giao dịch hôm nay. Menu và CSS cố định 1.440 px không thay đổi. |
| B02, B06 | GET /preferences vẫn 405 và POST /reviews vẫn 404. Cần thay mapping /review và redirect về /product-detail?productId=… |
| B03 | Chưa đổi mã lọc, phân trang và fuzzy search. |

## Kiểm thử bổ sung

Maven verify ngoại tuyến build thành công. Không có test tự động trong src/test. Ba nhóm ServiceCheck trên H2 đạt. Kiểm tra web bằng HTTP với Tomcat 10.1 và PostgreSQL 17 riêng, cấu hình từ mẫu Git. Lần đầu EclipseLink báo 7360 với mật khẩu DB thử dạng 32 ký tự hex. Chạy lại với mật khẩu thử dạng UUID có gạch nối thành công. Chưa kết luận về các dạng mật khẩu khác.

KPI trong nhật ký theo thứ tự tổng tiền đã nhận, doanh thu đơn hoàn tất, số đơn đã thanh toán. Đơn COD thu 430.000đ. Đơn QR giả lập được admin xác nhận đưa tiền nhận lên 860.000đ trong khi doanh thu hoàn tất còn 430.000đ. Khi hoàn tất QR cả hai lên 860.000đ. Hủy đơn thứ ba hai lần vẫn giữ tồn M là 6. Không chuyển tiền hoặc gọi dịch vụ ảnh QR thật.

Bản vá 01-so-thich.patch cũ không còn áp dụng nguyên trạng. Sau khi chuyển /preferences sang Servlet riêng, PageServlet không còn URL nào nên có thể bỏ lớp này. Giữ ProfileServlet của Long. Bản 02-fuzzy-search.patch qua git apply --check, chưa ghép hoặc thử trên mã mới.

## Nhật ký chạy thành công

~~~
waiting for server to start.... done
server started
tables 19
GET home 200 
GET products?keyword=GD1 200 
GET images/shirt-green.svg 200 
POST login 302 /sport/admin/products
GET admin/products 200 
GET admin/inventory 200 
POST register 302 /sport/home
GET profile 200 
POST profile 403 
POST profile 200 
POST profile 302 /sport/profile
POST logout 302 /sport/home
POST login 302 /sport/home
GET profile 200 
profile persisted True
GET preferences 405 
POST reviews 404 
GET product-detail?productId=GD1-P 200 
POST cart 403 
POST cart 400 
POST cart 409 
POST cart 302 /sport/cart
GET cart 200 
POST cart 302 /sport/cart
GET addresses 200 
POST addresses 302 /sport/addresses
GET admin/revenue 200 
KPI ['0 đ', '0 đ', '0']
GET checkout?from=cart&selectedVariantIds=GD1-V1 200 
POST checkout 200 
total 430.000 đ
POST checkout 302 /sport/order-complete?orderId=7bbb1445-1d2e-4ef3-bac4-f60e191ea71f
GET order-complete?orderId=7bbb1445-1d2e-4ef3-bac4-f60e191ea71f 200 
GET admin/order-detail?orderId=7bbb1445-1d2e-4ef3-bac4-f60e191ea71f 200 
POST admin/orders 302 /sport/admin/orders
GET admin/revenue 200 
KPI ['0 đ', '0 đ', '0']
POST admin/orders 302 /sport/admin/orders
POST admin/orders 302 /sport/admin/orders
GET admin/revenue 200 
KPI ['430.000 đ', '430.000 đ', '1']
COMPLETED|PAID|430000 8
POST cart 302 /sport/cart
GET checkout?from=cart&selectedVariantIds=GD1-V1 200 
POST checkout 200 
total 430.000 đ
POST checkout 302 /sport/payment-qr?orderId=03866257-09ac-4fc1-b4c5-d2430b980b27
GET payment-qr?orderId=03866257-09ac-4fc1-b4c5-d2430b980b27 200 
GET admin/order-detail?orderId=03866257-09ac-4fc1-b4c5-d2430b980b27 200 
POST admin/orders 302 /sport/admin/orders
GET admin/revenue 200 
KPI ['860.000 đ', '430.000 đ', '2']
POST admin/orders 302 /sport/admin/orders
POST admin/orders 302 /sport/admin/orders
GET admin/revenue 200 
KPI ['860.000 đ', '860.000 đ', '2']
COMPLETED|PAID|430000 6
POST cart 302 /sport/cart
GET checkout?from=cart&selectedVariantIds=GD1-V1 200 
POST checkout 200 
total 430.000 đ
POST checkout 302 /sport/order-complete?orderId=fa1264b5-42d6-4282-a528-8a39129756fe
GET order-complete?orderId=fa1264b5-42d6-4282-a528-8a39129756fe 200 
GET order-detail?orderId=fa1264b5-42d6-4282-a528-8a39129756fe 200 
POST orders/cancel 302 /sport/orders
POST orders/cancel 200 
CANCELLED|UNPAID|430000 6
GET home 200 
POST login 302 /sport/admin/products
GET admin/revenue 200 
KPI ['860.000 đ', '860.000 đ', '2']
DONE
waiting for server to shut down.... done
server stopped
~~~
