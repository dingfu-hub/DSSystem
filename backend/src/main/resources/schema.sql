-- 数据库表结构初始化脚本 for H2
-- 这个脚本会在应用启动时自动执行

-- 删除已存在的表 (如果存在)
DROP TABLE IF EXISTS reviews CASCADE;
DROP TABLE IF EXISTS wishlists CASCADE;
DROP TABLE IF EXISTS order_items CASCADE;
DROP TABLE IF EXISTS orders CASCADE;
DROP TABLE IF EXISTS products CASCADE;
DROP TABLE IF EXISTS categories CASCADE;
DROP TABLE IF EXISTS brands CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- 创建用户表
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    username VARCHAR(100) UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    nickname VARCHAR(100),
    phone VARCHAR(50),
    avatar VARCHAR(500),
    gender VARCHAR(20),
    birth_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    user_type VARCHAR(20) DEFAULT 'INDIVIDUAL',
    last_login_at TIMESTAMP,
    last_login_ip VARCHAR(45),
    login_count INT DEFAULT 0,
    email_verified BOOLEAN DEFAULT FALSE,
    phone_verified BOOLEAN DEFAULT FALSE,
    two_factor_enabled BOOLEAN DEFAULT FALSE,
    remark VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建分类表
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(500),
    parent_id BIGINT,
    category_level INT DEFAULT 1,
    category_path VARCHAR(500),
    icon_url VARCHAR(1000),
    cover_image_url VARCHAR(1000),
    is_active BOOLEAN DEFAULT TRUE,
    is_featured BOOLEAN DEFAULT FALSE,
    is_leaf BOOLEAN DEFAULT TRUE,
    sort_order INT DEFAULT 0,
    product_count INT DEFAULT 0,
    children_count INT DEFAULT 0,
    view_count INT DEFAULT 0,
    category_tags VARCHAR(300),
    category_type VARCHAR(50),
    seo_title VARCHAR(200),
    seo_description VARCHAR(500),
    seo_keywords VARCHAR(300),
    name_en VARCHAR(100),
    description_en VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建品牌表
CREATE TABLE brands (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(500),
    logo_url VARCHAR(1000),
    cover_image_url VARCHAR(1000),
    website_url VARCHAR(200),
    country VARCHAR(100),
    founded_year VARCHAR(4),
    is_active BOOLEAN DEFAULT TRUE,
    is_featured BOOLEAN DEFAULT FALSE,
    is_verified BOOLEAN DEFAULT FALSE,
    sort_order INT DEFAULT 0,
    product_count INT DEFAULT 0,
    sales_count INT DEFAULT 0,
    view_count INT DEFAULT 0,
    seo_title VARCHAR(200),
    seo_description VARCHAR(500),
    seo_keywords VARCHAR(300),
    name_en VARCHAR(100),
    description_en VARCHAR(500),
    brand_story TEXT,
    brand_philosophy VARCHAR(500),
    brand_tags VARCHAR(300),
    contact_email VARCHAR(200),
    contact_phone VARCHAR(50),
    contact_address VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建产品表
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    short_description VARCHAR(500),
    price DECIMAL(10,2) NOT NULL,
    original_price DECIMAL(10,2),
    stock_quantity INT DEFAULT 0,
    sku VARCHAR(50) NOT NULL UNIQUE,
    category_id BIGINT,
    brand_id BIGINT,
    is_active BOOLEAN DEFAULT TRUE,
    main_image VARCHAR(1000),
    weight DECIMAL(8,3),
    dimensions VARCHAR(100),
    sales_count INT DEFAULT 0,
    view_count INT DEFAULT 0,
    review_count INT DEFAULT 0,
    average_rating DECIMAL(2,1) DEFAULT 0.0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id),
    FOREIGN KEY (brand_id) REFERENCES brands(id)
);

-- 创建订单表
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    order_status VARCHAR(20) DEFAULT 'PENDING',
    payment_status VARCHAR(20) DEFAULT 'PENDING',
    total_amount DECIMAL(12,2) NOT NULL,
    discount_amount DECIMAL(12,2) DEFAULT 0,
    shipping_fee DECIMAL(12,2) DEFAULT 0,
    shipping_name VARCHAR(100),
    shipping_phone VARCHAR(50),
    shipping_address VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 创建订单项表
CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(200),
    product_sku VARCHAR(50),
    unit_price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- 创建库存日志表
CREATE TABLE inventory_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    operation_type VARCHAR(20) NOT NULL,
    business_type VARCHAR(20) NOT NULL,
    business_no VARCHAR(100),
    quantity_before INT DEFAULT 0,
    quantity_change INT NOT NULL,
    quantity_after INT DEFAULT 0,
    unit_price DECIMAL(12,2),
    amount DECIMAL(12,2),
    operator_id BIGINT,
    operator_name VARCHAR(50),
    remark VARCHAR(500),
    is_successful BOOLEAN DEFAULT TRUE,
    failure_reason VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- 创建库存预占表
CREATE TABLE inventory_reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    reserved_quantity INT NOT NULL,
    business_no VARCHAR(100) NOT NULL UNIQUE,
    business_type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    user_id BIGINT,
    user_name VARCHAR(100),
    expired_at TIMESTAMP,
    confirmed_at TIMESTAMP,
    released_at TIMESTAMP,
    remark VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- 创建收藏表
CREATE TABLE wishlists (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    target_type VARCHAR(20) NOT NULL,
    target_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    UNIQUE(user_id, target_type, target_id)
);

-- 创建支付表
CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    external_transaction_id VARCHAR(100),
    gateway_transaction_id VARCHAR(100),
    gateway_response TEXT,
    paid_at TIMESTAMP,
    expired_at TIMESTAMP,
    payment_note VARCHAR(500),
    fee DECIMAL(12,2),
    is_refundable BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id)
);

-- 创建支付交易表
CREATE TABLE payment_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_id BIGINT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL,
    gateway_transaction_id VARCHAR(100),
    gateway_response TEXT,
    transaction_note VARCHAR(500),
    failure_reason VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (payment_id) REFERENCES payments(id)
);

-- 创建优惠券表
CREATE TABLE coupons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(500),
    coupon_type VARCHAR(20) NOT NULL,
    discount_type VARCHAR(20) NOT NULL,
    discount_value DECIMAL(10,2) NOT NULL,
    min_order_amount DECIMAL(12,2),
    max_discount_amount DECIMAL(12,2),
    valid_from TIMESTAMP NOT NULL,
    valid_to TIMESTAMP NOT NULL,
    total_quantity INT NOT NULL,
    used_quantity INT DEFAULT 0,
    remaining_quantity INT,
    usage_limit_per_user INT DEFAULT 1,
    is_active BOOLEAN DEFAULT TRUE,
    is_stackable BOOLEAN DEFAULT FALSE,
    auto_apply BOOLEAN DEFAULT FALSE,
    applicable_scope VARCHAR(20) DEFAULT 'ALL',
    applicable_product_ids TEXT,
    applicable_category_ids TEXT,
    applicable_brand_ids TEXT,
    excluded_product_ids TEXT,
    user_restriction VARCHAR(20) DEFAULT 'ALL',
    restricted_user_ids TEXT,
    min_user_level INT,
    first_order_only BOOLEAN DEFAULT FALSE,
    new_user_only BOOLEAN DEFAULT FALSE,
    birthday_special BOOLEAN DEFAULT FALSE,
    view_count INT DEFAULT 0,
    claim_count INT DEFAULT 0,
    success_usage_count INT DEFAULT 0,
    marketing_text VARCHAR(200),
    image_url VARCHAR(1000),
    color_code VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建优惠券使用记录表
CREATE TABLE coupon_usages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    coupon_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    order_number VARCHAR(50) NOT NULL,
    original_amount DECIMAL(12,2) NOT NULL,
    discount_amount DECIMAL(12,2) NOT NULL,
    final_amount DECIMAL(12,2) NOT NULL,
    used_at TIMESTAMP NOT NULL,
    usage_notes VARCHAR(200),
    client_ip VARCHAR(100),
    user_agent VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (coupon_id) REFERENCES coupons(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 创建评价表
CREATE TABLE reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    order_id BIGINT,
    order_item_id BIGINT,
    rating DECIMAL(2,1) NOT NULL CHECK (rating >= 1.0 AND rating <= 5.0),
    title VARCHAR(200),
    content VARCHAR(2000),
    images TEXT,
    videos TEXT,
    review_status VARCHAR(20) DEFAULT 'PENDING',
    quality_rating DECIMAL(2,1),
    shipping_rating DECIMAL(2,1),
    service_rating DECIMAL(2,1),
    purchased_specs VARCHAR(200),
    purchased_price DECIMAL(10,2),
    helpful_count INT DEFAULT 0,
    unhelpful_count INT DEFAULT 0,
    reply_count INT DEFAULT 0,
    parent_id BIGINT,
    is_merchant_reply BOOLEAN DEFAULT FALSE,
    merchant_reply_time TIMESTAMP,
    audit_time TIMESTAMP,
    audit_user_id BIGINT,
    audit_notes VARCHAR(500),
    is_anonymous BOOLEAN DEFAULT FALSE,
    is_featured BOOLEAN DEFAULT FALSE,
    source VARCHAR(50) DEFAULT 'web',
    user_nickname VARCHAR(200),
    product_name VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (parent_id) REFERENCES reviews(id)
);

-- 创建索引
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_products_sku ON products(sku);
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_products_brand ON products(brand_id);
CREATE INDEX idx_products_status ON products(is_active);
CREATE INDEX idx_orders_user ON orders(user_id);
CREATE INDEX idx_orders_status ON orders(order_status);
CREATE INDEX idx_order_items_order ON order_items(order_id);
CREATE INDEX idx_order_items_product ON order_items(product_id);
CREATE INDEX idx_wishlists_user ON wishlists(user_id);
CREATE INDEX idx_reviews_product ON reviews(product_id);
CREATE INDEX idx_reviews_user ON reviews(user_id);
CREATE INDEX idx_reviews_order ON reviews(order_id);
CREATE INDEX idx_reviews_rating ON reviews(rating);
CREATE INDEX idx_reviews_status ON reviews(review_status);
CREATE INDEX idx_reviews_parent ON reviews(parent_id);
CREATE INDEX idx_inventory_logs_product ON inventory_logs(product_id);
CREATE INDEX idx_inventory_logs_business ON inventory_logs(business_no);
CREATE INDEX idx_inventory_logs_type ON inventory_logs(operation_type);
CREATE INDEX idx_inventory_reservations_product ON inventory_reservations(product_id);
CREATE INDEX idx_inventory_reservations_business ON inventory_reservations(business_no);
CREATE INDEX idx_inventory_reservations_status ON inventory_reservations(status);
CREATE INDEX idx_inventory_reservations_user ON inventory_reservations(user_id);
CREATE INDEX idx_payments_order ON payments(order_id);
CREATE INDEX idx_payments_status ON payments(status);
CREATE INDEX idx_payments_method ON payments(payment_method);
CREATE INDEX idx_payment_transactions_payment ON payment_transactions(payment_id);
CREATE INDEX idx_payment_transactions_type ON payment_transactions(transaction_type);
CREATE INDEX idx_payment_transactions_status ON payment_transactions(status);
CREATE INDEX idx_coupons_code ON coupons(code);
CREATE INDEX idx_coupons_type ON coupons(coupon_type);
CREATE INDEX idx_coupons_status ON coupons(is_active);
CREATE INDEX idx_coupons_valid ON coupons(valid_from, valid_to);
CREATE INDEX idx_coupon_usages_coupon ON coupon_usages(coupon_id);
CREATE INDEX idx_coupon_usages_user ON coupon_usages(user_id);
CREATE INDEX idx_coupon_usages_order ON coupon_usages(order_number);
CREATE INDEX idx_coupon_usages_used_at ON coupon_usages(used_at);