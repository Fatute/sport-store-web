-- Chạy cả file một lần trong Query Tool của DB thử sportshop_gd1.
BEGIN;
SET LOCAL search_path = public;
SET LOCAL TIME ZONE 'Asia/Ho_Chi_Minh';

DO $$
BEGIN
    IF current_database() <> 'sportshop_gd1' THEN
        RAISE EXCEPTION 'Hãy chọn database thử sportshop_gd1';
    END IF;
    IF EXISTS (SELECT 1 FROM products WHERE product_id = 'GD1-P') THEN
        RAISE EXCEPTION 'Đã có GD1-P. Giữ nguyên dữ liệu và tồn kho hiện tại.';
    END IF;
END $$;

-- Tạo mật khẩu riêng cho mỗi máy. AuthService của dự án đọc SHA-256 dạng hex.
CREATE TEMP TABLE gd1_login AS
SELECT 'admin.gd1@example.com' AS email, gen_random_uuid()::text AS password;

INSERT INTO users (user_id, dtype, email, full_name, password_hash)
SELECT 'GD1-ADMIN', 'Admin', email, 'Admin GD1',
       encode(sha256(convert_to(password, 'UTF8')), 'hex')
FROM gd1_login;
INSERT INTO admins (user_id) VALUES ('GD1-ADMIN');

INSERT INTO brands (brand_id, brand_name) VALUES ('GD1-B', 'NEWSPORTS');
INSERT INTO categories (category_id, category_name, slug)
VALUES ('GD1-C', 'Áo thể thao', 'ao-the-thao');
INSERT INTO products (product_id, product_name, gender, base_price, active, category_id, brand_id)
VALUES ('GD1-P', 'Áo thể thao xanh GD1', 'UNISEX', 200000, true, 'GD1-C', 'GD1-B');
INSERT INTO product_variants (variant_id, product_id, sku, size, color, price)
VALUES ('GD1-V1', 'GD1-P', 'GD1-AO-M', 'M', 'Xanh', 200000),
       ('GD1-V2', 'GD1-P', 'GD1-AO-L', 'L', 'Xanh', 200000);
INSERT INTO product_images (image_id, product_id, image_url, thumbnail)
VALUES ('GD1-IMG', 'GD1-P', 'images/shirt-green.svg', true);

-- Tồn = tổng quantity_change. L chưa có phiếu nên tồn bằng 0.
INSERT INTO inventory_logs (log_id, admin_id, variant_id, action_type, quantity_change, note, created_at)
VALUES ('GD1-IN-M', 'GD1-ADMIN', 'GD1-V1', 'IMPORT', 10, 'Nhập đầu kỳ GD1', LOCALTIMESTAMP);

INSERT INTO coupons (coupon_id, code, discount_type, discount_value, created_at, expired_at)
VALUES ('GD1-CP1', 'PACE10', 'PERCENT', 10, CURRENT_DATE - 1, CURRENT_DATE + 90),
       ('GD1-CP2', 'NEWSPORTS', 'FIXED', 50000, CURRENT_DATE - 1, CURRENT_DATE + 90),
       ('GD1-CP3', 'OLD20', 'PERCENT', 20, CURRENT_DATE - 30, CURRENT_DATE - 1);
COMMIT;

-- Lưu riêng kết quả này rồi đóng Query Tool để xóa bảng tạm.
SELECT email, password FROM gd1_login;
