-- NEWSPORTS | PostgreSQL, schema public | 19 bảng | dữ liệu giả lập
-- Chạy toàn bộ một lần trên schema đã tạo bằng EclipseLink. Không xóa dữ liệu cũ.
-- Nếu trùng khóa, giao dịch sẽ bị hủy. Chạy ROLLBACK nếu pgAdmin còn báo lỗi transaction.
-- Mật khẩu được vô hiệu hóa. Tạo mật khẩu theo cơ chế đăng nhập của nhóm khi cần.
BEGIN;
SET LOCAL search_path TO public;

-- 01–03. JOINED: một dòng users cho mỗi tài khoản con.
INSERT INTO users (user_id, dtype, email, password_hash, full_name, phone_number) VALUES
('C01','Customer','an@example.com','!disabled','Nguyễn Minh An','0900000001'),
('C02','Customer','binh@example.com','!disabled','Trần Gia Bình','0900000002'),
('C03','Customer','chi@example.com','!disabled','Lê Mai Chi','0900000003'),
('C04','Customer','dung@example.com','!disabled','Phạm Anh Dũng','0900000004'),
('C05','Customer','ha@example.com','!disabled','Đỗ Thu Hà','0900000005'),
('AD01','Admin','kho01@example.com','!disabled','Võ Tuấn Kiệt','0900000011'),
('AD02','Admin','kho02@example.com','!disabled','Bùi Thanh Lan','0900000012'),
('AD03','Admin','kho03@example.com','!disabled','Hồ Quốc Huy','0900000013'),
('AD04','Admin','kho04@example.com','!disabled','Lý Hoàng Nam','0900000014'),
('AD05','Admin','kho05@example.com','!disabled','Đặng Ngọc Vy','0900000015');

INSERT INTO customers (user_id,date_of_birth) VALUES
('C01','2003-04-12'),('C02','2001-07-20'),('C03','2004-10-16'),
('C04','1999-02-08'),('C05','2002-06-01');
INSERT INTO admins (user_id) VALUES ('AD01'),('AD02'),('AD03'),('AD04'),('AD05');

-- 04–06. Mỗi khách có một địa chỉ mặc định.
INSERT INTO addresses (address_id,user_id,recipient_name,phone,street_address,city,is_default) VALUES
('A01','C01','Nguyễn Minh An','0900000001','12 Đường số 1','TP. Hồ Chí Minh',TRUE),
('A02','C02','Trần Gia Bình','0900000002','25 Đường số 2','Đà Nẵng',TRUE),
('A03','C03','Lê Mai Chi','0900000003','38 Đường số 3','Hà Nội',TRUE),
('A04','C04','Phạm Anh Dũng','0900000004','46 Đường số 4','Cần Thơ',TRUE),
('A05','C05','Đỗ Thu Hà','0900000005','59 Đường số 5','Huế',TRUE),
('A06','C01','Nguyễn Minh An','0900000001','88 Đường số 6','TP. Hồ Chí Minh',FALSE);
INSERT INTO customer_favourite_sport (user_id,sport) VALUES
('C01','Chạy bộ'),('C01','Bóng rổ'),('C02','Gym'),('C03','Yoga'),('C04','Bóng rổ'),('C05','Cầu lông');
INSERT INTO customer_favourite_brand (user_id,brand) VALUES
('C01','Nike'),('C01','Puma'),('C02','Adidas'),('C03','Asics'),('C04','Wilson'),('C05','Puma');

-- 07–11. Ảnh dùng đường dẫn tương đối từ thư mục webapp.
INSERT INTO brands (brand_id,brand_name,logo_url) VALUES
('B01','Nike',NULL),('B02','Adidas',NULL),('B03','Wilson',NULL),('B04','Puma',NULL),('B05','Asics',NULL);
INSERT INTO categories (category_id,parent_id,category_name,slug) VALUES
('K01',NULL,'Trang phục','trang-phuc'),('K02',NULL,'Dụng cụ','dung-cu'),('K03',NULL,'Túi thể thao','tui-the-thao'),
('K04','K01','Áo chạy bộ','ao-chay-bo'),('K05','K02','Bóng rổ','bong-ro'),('K06','K01','Áo tập gym','ao-tap-gym');
INSERT INTO products (product_id,product_name,gender,base_price,active,category_id,brand_id) VALUES
('P01','Áo chạy bộ Nike Aero','UNISEX',300000,TRUE,'K04','B01'),
('P02','Áo tập Adidas Training','MALE',420000,TRUE,'K06','B02'),
('P03','Bóng rổ Wilson Street','UNISEX',450000,TRUE,'K05','B03'),
('P04','Túi tập Puma Sport 35L','UNISEX',720000,TRUE,'K03','B04'),
('P05','Áo chạy bộ Asics Light','FEMALE',390000,TRUE,'K04','B05');
INSERT INTO product_variants (variant_id,product_id,sku,size,color,price) VALUES
('V01','P01','NK-AERO-GR-M','M','Xanh lá',300000),
('V02','P01','NK-AERO-CR-L','L','Kem',350000),
('V03','P02','AD-TRAIN-GR-L','L','Xanh lá',420000),
('V04','P03','WL-STREET-7','7','Cam',450000),
('V05','P04','PM-SPORT-35','35L','Đen',720000),
('V06','P05','AS-LIGHT-CR-S','S','Kem',390000);
INSERT INTO product_images (image_id,product_id,variant_id,image_url,thumbnail) VALUES
('IM01','P01','V01','images/shirt-green.svg',TRUE),
('IM02','P01','V02','images/shirt-cream.svg',FALSE),
('IM03','P02','V03','images/shirt-green-2.svg',TRUE),
('IM04','P03','V04','images/basketball.svg',TRUE),
('IM05','P04','V05','images/duffel-bag.svg',TRUE),
('IM06','P05','V06','images/shirt-cream.svg',TRUE);

-- 12–13. C01 chọn V01 + PACE10 = 570.000 đ. Cả giỏ + NEWSPORTS = 900.000 đ.
INSERT INTO carts (cart_id,user_id) VALUES
('G01','C01'),('G02','C02'),('G03','C03'),('G04','C04'),('G05','C05');
INSERT INTO cart_items (cart_id,variant_id,quantity) VALUES
('G01','V01',2),('G01','V02',1),('G02','V04',1),('G03','V06',1),
('G04','V05',1),('G05','V01',1),('G05','V04',1);

-- 14. PERCENT lưu số phần trăm, FIXED lưu số đồng. OLD20 đã hết hạn.
INSERT INTO coupons (coupon_id,code,discount_type,discount_value,created_at,expired_at) VALUES
('CP01','PACE10','PERCENT',10,'2026-10-01','2027-03-01'),
('CP02','NEWSPORTS','FIXED',50000,'2026-10-01','2027-03-01'),
('CP03','RUN15','PERCENT',15,'2026-12-01','2027-01-15'),
('CP04','SAVE30','FIXED',30000,'2026-11-01','2027-02-01'),
('CP05','OLD20','PERCENT',20,'2026-09-01','2026-10-01');

-- 15–17. Phí giao 30.000 đ nếu tiền hàng dưới 699.000 đ trước giảm.
INSERT INTO orders (order_id,user_id,address_id,coupon_id,created_at,total_amount,status,note) VALUES
('O01','C01','A01','CP01','2026-11-10 08:15',300000,'COMPLETED','Giao giờ hành chính'),
('O02','C02','A02','CP02','2026-11-24 09:30',670000,'COMPLETED',NULL),
('O03','C03','A03',NULL,'2026-12-02 10:00',420000,'COMPLETED','Gọi trước khi giao'),
('O04','C04','A04','CP04','2026-12-08 14:00',450000,'COMPLETED',NULL),
('O05','C05','A05',NULL,'2026-12-14 15:20',380000,'COMPLETED',NULL),
('O06','C01','A06',NULL,'2026-12-18 11:20',480000,'CANCELLED','Hủy trước khi xuất kho');
INSERT INTO order_items (order_item_id,order_id,variant_id,quantity,unit_price) VALUES
('OI01','O01','V01',1,300000),('OI02','O02','V05',1,720000),
('OI03','O03','V06',1,390000),('OI04','O04','V04',1,450000),
('OI05','O05','V02',1,350000),('OI06','O06','V04',1,450000);
INSERT INTO payments (payment_id,order_id,payment_method,transaction_code,payment_status,paid_at) VALUES
('PM01','O01','COD','COD-001','PAID','2026-11-12 14:15'),
('PM02','O02','COD','COD-002','PAID','2026-11-26 11:30'),
('PM03','O03','COD','COD-003','PAID','2026-12-04 16:00'),
('PM04','O04','COD','COD-004','PAID','2026-12-10 13:00'),
('PM05','O05','COD','COD-005','PAID','2026-12-16 10:20'),
('PM06','O06','COD',NULL,'UNPAID',NULL);

-- 18. Mỗi đánh giá ứng với một sản phẩm khách đã nhận.
INSERT INTO reviews (review_id,user_id,product_id,rating,comment) VALUES
('R01','C01','P01',5,'Áo size M vừa người, chạy buổi sáng rất thoáng.'),
('R02','C02','P04',4,'Túi rộng, đựng vừa giày và hai bộ đồ tập.'),
('R03','C03','P05',5,'Vải nhẹ, màu kem đúng như hình.'),
('R04','C04','P03',4,'Bóng bám tay tốt khi chơi ngoài sân.'),
('R05','C05','P01',3,'Áo đẹp nhưng tay áo hơi dài.');

-- 19. Tồn V01..V06 lần lượt 3, 1, 0, 7, 4, 5. V03 chưa nhập lần nào.
INSERT INTO inventory_logs (log_id,admin_id,variant_id,action_type,quantity_change,note,created_at) VALUES
('L01','AD01','V01','IMPORT',4,'Nhập đầu kỳ','2026-11-01 08:00'),
('L02','AD02','V02','IMPORT',2,'Nhập đầu kỳ','2026-11-01 08:10'),
('L03','AD03','V04','IMPORT',8,'Nhập đầu kỳ','2026-11-01 08:20'),
('L04','AD04','V05','IMPORT',5,'Nhập đầu kỳ','2026-11-01 08:30'),
('L05','AD05','V06','IMPORT',6,'Nhập đầu kỳ','2026-11-01 08:40'),
('L06','AD01','V01','EXPORT',-1,'O01','2026-11-10 08:16'),
('L07','AD04','V05','EXPORT',-1,'O02','2026-11-24 09:31'),
('L08','AD05','V06','EXPORT',-1,'O03','2026-12-02 10:01'),
('L09','AD03','V04','EXPORT',-1,'O04','2026-12-08 14:01'),
('L10','AD02','V02','EXPORT',-1,'O05','2026-12-14 15:21');
COMMIT;

-- Doanh thu mẫu dự kiến 2.220.000 đ.
SELECT COUNT(*) AS so_don_da_thu, SUM(o.total_amount) AS doanh_thu_vnd
FROM orders o JOIN payments p ON p.order_id = o.order_id
WHERE o.status = 'COMPLETED' AND p.payment_status = 'PAID'
  AND o.order_id IN ('O01','O02','O03','O04','O05','O06');
