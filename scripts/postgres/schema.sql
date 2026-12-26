-- GD1: cấu trúc từ các entity EclipseLink. Chạy tiếp migrations/add_payment_review_fks.sql.
BEGIN;
SET LOCAL search_path = public;
DO $$
BEGIN
    IF current_database() <> 'sportshop_gd1' THEN
        RAISE EXCEPTION 'Chỉ cài trên database thử sportshop_gd1';
    END IF;
    IF EXISTS (SELECT FROM pg_tables WHERE schemaname = 'public') THEN
        RAISE EXCEPTION 'Schema public đã có bảng. Dừng để giữ nguyên dữ liệu.';
    END IF;
END $$;

CREATE TABLE products (
    product_id VARCHAR(255) NOT NULL,
    active BOOLEAN,
    base_price FLOAT,
    gender VARCHAR(255),
    product_name VARCHAR(255),
    brand_id VARCHAR(255),
    category_id VARCHAR(255),
    PRIMARY KEY (product_id)
);

CREATE TABLE payments (
    payment_id VARCHAR(255) NOT NULL,
    order_id VARCHAR(255) NOT NULL,
    paid_at TIMESTAMP,
    payment_method VARCHAR(255),
    payment_status VARCHAR(255),
    transaction_code VARCHAR(255),
    PRIMARY KEY (payment_id)
);

CREATE TABLE cart_items (
    quantity INTEGER NOT NULL,
    cart_id VARCHAR(255) NOT NULL,
    variant_id VARCHAR(255) NOT NULL,
    PRIMARY KEY (cart_id, variant_id)
);

CREATE TABLE users (
    user_id VARCHAR(50) NOT NULL,
    DTYPE VARCHAR(31),
    email VARCHAR(150) NOT NULL UNIQUE,
    full_name VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20),
    PRIMARY KEY (user_id)
);

CREATE TABLE customers (
    user_id VARCHAR(50) NOT NULL,
    date_of_birth DATE,
    PRIMARY KEY (user_id)
);

CREATE TABLE addresses (
    address_id VARCHAR(50) NOT NULL,
    city VARCHAR(100) NOT NULL,
    is_default BOOLEAN NOT NULL,
    phone VARCHAR(20) NOT NULL,
    recipient_name VARCHAR(150) NOT NULL,
    street_address VARCHAR(255) NOT NULL,
    user_id VARCHAR(50) NOT NULL,
    PRIMARY KEY (address_id)
);

CREATE TABLE brands (
    brand_id VARCHAR(255) NOT NULL,
    brand_name VARCHAR(255),
    logo_url VARCHAR(255),
    PRIMARY KEY (brand_id)
);

CREATE TABLE product_variants (
    variant_id VARCHAR(255) NOT NULL,
    color VARCHAR(255),
    price FLOAT,
    size VARCHAR(255),
    sku VARCHAR(255),
    product_id VARCHAR(255),
    PRIMARY KEY (variant_id)
);

CREATE TABLE orders (
    order_id VARCHAR(255) NOT NULL,
    address_id VARCHAR(50),
    created_at TIMESTAMP NOT NULL,
    note VARCHAR(255),
    status VARCHAR(255),
    total_amount DECIMAL(38) NOT NULL,
    coupon_id VARCHAR(255),
    user_id VARCHAR(50) NOT NULL,
    PRIMARY KEY (order_id)
);

CREATE TABLE carts (
    cart_id VARCHAR(255) NOT NULL,
    user_id VARCHAR(50) NOT NULL UNIQUE,
    PRIMARY KEY (cart_id)
);

CREATE TABLE product_images (
    image_id VARCHAR(255) NOT NULL,
    image_url VARCHAR(255),
    product_id VARCHAR(255),
    thumbnail BOOLEAN,
    variant_id VARCHAR(255),
    PRIMARY KEY (image_id)
);

CREATE TABLE order_items (
    order_item_id VARCHAR(255) NOT NULL,
    quantity INTEGER NOT NULL,
    unit_price FLOAT NOT NULL,
    variant_id VARCHAR(255) NOT NULL,
    order_id VARCHAR(255) NOT NULL,
    PRIMARY KEY (order_item_id)
);

CREATE TABLE inventory_logs (
    log_id VARCHAR(255) NOT NULL,
    action_type VARCHAR(255),
    created_at TIMESTAMP,
    note VARCHAR(255),
    quantity_change INTEGER,
    variant_id VARCHAR(255),
    admin_id VARCHAR(50),
    PRIMARY KEY (log_id)
);

CREATE TABLE admins (
    user_id VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id)
);

CREATE TABLE categories (
    category_id VARCHAR(255) NOT NULL,
    category_name VARCHAR(255),
    parent_id VARCHAR(255),
    slug VARCHAR(255),
    PRIMARY KEY (category_id)
);

CREATE TABLE reviews (
    review_id VARCHAR(255) NOT NULL,
    comment TEXT,
    rating INTEGER NOT NULL,
    product_id VARCHAR(255) NOT NULL,
    user_id VARCHAR(50) NOT NULL,
    PRIMARY KEY (review_id)
);

CREATE TABLE coupons (
    coupon_id VARCHAR(255) NOT NULL,
    code VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP,
    discount_type VARCHAR(255) NOT NULL,
    discount_value FLOAT NOT NULL,
    expired_at TIMESTAMP,
    PRIMARY KEY (coupon_id)
);

CREATE TABLE customer_favourite_brand (
    user_id VARCHAR(50),
    brand VARCHAR(100)
);

CREATE TABLE customer_favourite_sport (
    user_id VARCHAR(50),
    sport VARCHAR(100)
);

ALTER TABLE products ADD CONSTRAINT FK_products_category_id FOREIGN KEY (category_id) REFERENCES categories (category_id);
ALTER TABLE products ADD CONSTRAINT FK_products_brand_id FOREIGN KEY (brand_id) REFERENCES brands (brand_id);
ALTER TABLE cart_items ADD CONSTRAINT FK_cart_items_cart_id FOREIGN KEY (cart_id) REFERENCES carts (cart_id);
ALTER TABLE cart_items ADD CONSTRAINT FK_cart_items_variant_id FOREIGN KEY (variant_id) REFERENCES product_variants (variant_id);
ALTER TABLE customers ADD CONSTRAINT FK_customers_user_id FOREIGN KEY (user_id) REFERENCES users (user_id);
ALTER TABLE addresses ADD CONSTRAINT FK_addresses_user_id FOREIGN KEY (user_id) REFERENCES users (user_id);
ALTER TABLE product_variants ADD CONSTRAINT FK_product_variants_product_id FOREIGN KEY (product_id) REFERENCES products (product_id);
ALTER TABLE orders ADD CONSTRAINT FK_orders_user_id FOREIGN KEY (user_id) REFERENCES users (user_id);
ALTER TABLE orders ADD CONSTRAINT FK_orders_coupon_id FOREIGN KEY (coupon_id) REFERENCES coupons (coupon_id);
ALTER TABLE carts ADD CONSTRAINT FK_carts_user_id FOREIGN KEY (user_id) REFERENCES users (user_id);
ALTER TABLE product_images ADD CONSTRAINT FK_product_images_variant_id FOREIGN KEY (variant_id) REFERENCES product_variants (variant_id);
ALTER TABLE order_items ADD CONSTRAINT FK_order_items_order_id FOREIGN KEY (order_id) REFERENCES orders (order_id);
ALTER TABLE inventory_logs ADD CONSTRAINT FK_inventory_logs_admin_id FOREIGN KEY (admin_id) REFERENCES users (user_id);
ALTER TABLE admins ADD CONSTRAINT FK_admins_user_id FOREIGN KEY (user_id) REFERENCES users (user_id);
ALTER TABLE customer_favourite_brand ADD CONSTRAINT FK_customer_favourite_brand_user_id FOREIGN KEY (user_id) REFERENCES users (user_id);
ALTER TABLE customer_favourite_sport ADD CONSTRAINT FK_customer_favourite_sport_user_id FOREIGN KEY (user_id) REFERENCES users (user_id);

COMMIT;
