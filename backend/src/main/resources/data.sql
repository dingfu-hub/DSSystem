-- H2数据库测试数据初始化脚本
-- 插入测试分类数据
INSERT INTO categories (id, name, code, description, is_active, category_level, is_leaf, sort_order, product_count, children_count, view_count, created_at, updated_at) VALUES 
(1, '运动鞋', 'SPORTS_SHOES', '各种运动鞋类', true, 1, true, 1, 0, 0, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, '休闲鞋', 'CASUAL_SHOES', '日常休闲鞋类', true, 1, true, 2, 0, 0, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, '正装鞋', 'FORMAL_SHOES', '商务正装鞋类', true, 1, true, 3, 0, 0, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 插入测试品牌数据  
INSERT INTO brands (id, name, code, description, logo_url, cover_image_url, website_url, country, founded_year, is_active, is_featured, is_verified, sort_order, product_count, sales_count, view_count, seo_title, seo_description, seo_keywords, name_en, description_en, brand_story, brand_philosophy, brand_tags, contact_email, contact_phone, contact_address, created_at, updated_at) VALUES
(1, 'Nike', 'NIKE', '全球知名运动品牌', 'https://example.com/nike-logo.png', 'https://example.com/nike-cover.jpg', 'https://www.nike.com', '美国', '1964', true, true, true, 1, 0, 0, 0, 'Nike官方旗舰店', 'Nike运动鞋服装官方商店', 'Nike,运动鞋,篮球鞋', 'Nike', 'Global sports brand', 'Just Do It - Nike品牌故事', '激发每个人内在的运动潜能', '运动,时尚,科技', 'info@nike.com', '+1-800-806-6453', '美国俄勒冈州比弗顿', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Adidas', 'ADIDAS', '德国运动品牌', 'https://example.com/adidas-logo.png', 'https://example.com/adidas-cover.jpg', 'https://www.adidas.com', '德国', '1949', true, true, true, 2, 0, 0, 0, 'Adidas官方旗舰店', 'Adidas运动鞋服装官方商店', 'Adidas,运动鞋,足球鞋', 'Adidas', 'German sports brand', 'Impossible is Nothing - Adidas品牌故事', '通过运动改变生活', '运动,经典,创新', 'info@adidas.com', '+49-9132-84-0', '德国黑措根奥拉赫', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Puma', 'PUMA', '国际运动品牌', 'https://example.com/puma-logo.png', 'https://example.com/puma-cover.jpg', 'https://www.puma.com', '德国', '1948', true, false, true, 3, 0, 0, 0, 'Puma官方旗舰店', 'Puma运动鞋服装官方商店', 'Puma,运动鞋,足球鞋', 'Puma', 'International sports brand', 'Forever Faster - Puma品牌故事', '成为最快的运动品牌', '运动,速度,年轻', 'info@puma.com', '+49-9132-81-0', '德国黑措根奥拉赫', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 插入测试产品数据
INSERT INTO products (id, name, description, short_description, price, original_price, stock_quantity, sku, category_id, brand_id, is_active, main_image, weight, dimensions, sales_count, view_count, review_count, average_rating, created_at, updated_at) VALUES
(1, 'Nike Air Max 270', 'Nike Air Max 270 运动鞋，采用先进的气垫技术，提供极佳的舒适性和支撑性。', '舒适透气的日常运动鞋', 899.00, 1299.00, 50, 'NIKE-AIR-MAX-270', 1, 1, true, 'https://example.com/nike-air-max-270.jpg', 0.8, '30x20x12cm', 15, 230, 8, 4.5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Adidas Ultraboost 22', 'Adidas Ultraboost 22 跑步鞋，Boost中底技术提供能量回弹。', '专业跑步鞋', 1299.00, 1499.00, 30, 'ADIDAS-UB-22', 1, 2, true, 'https://example.com/adidas-ultraboost-22.jpg', 0.9, '31x21x13cm', 8, 156, 5, 4.8, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Puma RS-X', 'Puma RS-X 复古运动鞋，融合经典设计与现代科技。', '时尚复古运动鞋', 699.00, 899.00, 80, 'PUMA-RSX-001', 1, 3, true, 'https://example.com/puma-rs-x.jpg', 0.7, '29x19x11cm', 22, 89, 12, 4.2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Nike Air Force 1', 'Nike Air Force 1 经典篮球鞋，永不过时的街头时尚。', '经典篮球鞋', 799.00, 999.00, 60, 'NIKE-AF1-WHITE', 2, 1, true, 'https://example.com/nike-air-force-1.jpg', 0.85, '30x20x12cm', 35, 445, 18, 4.6, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'Adidas Stan Smith', 'Adidas Stan Smith 网球鞋，简约经典的设计风格。', '经典网球鞋', 599.00, 699.00, 40, 'ADIDAS-STAN-SMITH', 2, 2, true, 'https://example.com/adidas-stan-smith.jpg', 0.6, '28x18x10cm', 28, 312, 15, 4.4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 插入测试用户数据
INSERT INTO users (id, email, username, password, full_name, nickname, phone, avatar, gender, status, user_type, email_verified, login_count, created_at, updated_at) VALUES
(1, 'test@test.com', 'testuser', '$2a$10$rJZOhBgsROPF.XjGZy2c8eV6l2R1bm3zD4A4XhKGZWqklL6lKYrtu', '测试用户', '测试小白', '13800138000', 'https://example.com/avatar1.jpg', 'MALE', 'ACTIVE', 'INDIVIDUAL', true, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'admin@test.com', 'admin', '$2a$10$rJZOhBgsROPF.XjGZy2c8eV6l2R1bm3zD4A4XhKGZWqklL6lKYrtu', '管理员', '系统管理员', '13900139000', 'https://example.com/avatar2.jpg', 'FEMALE', 'ACTIVE', 'INDIVIDUAL', true, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 插入测试订单数据
INSERT INTO orders (id, order_number, user_id, order_status, payment_status, total_amount, discount_amount, shipping_fee, shipping_name, shipping_phone, shipping_address, created_at, updated_at) VALUES
(1, 'ORD20240911001', 1, 'COMPLETED', 'PAID', 899.00, 0, 10.00, '测试用户', '13800138000', '北京市朝阳区某某街道某某小区', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'ORD20240911002', 1, 'COMPLETED', 'PAID', 1299.00, 0, 10.00, '测试用户', '13800138000', '北京市朝阳区某某街道某某小区', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 插入测试订单项数据
INSERT INTO order_items (id, order_id, product_id, product_name, product_sku, unit_price, quantity, subtotal, created_at, updated_at) VALUES
(1, 1, 1, 'Nike Air Max 270', 'NIKE-AIR-MAX-270', 899.00, 1, 899.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 2, 2, 'Adidas Ultraboost 22', 'ADIDAS-UB-22', 1299.00, 1, 1299.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 重置自增序列，避免ID冲突
ALTER TABLE categories ALTER COLUMN id RESTART WITH 10;
ALTER TABLE brands ALTER COLUMN id RESTART WITH 10;
ALTER TABLE products ALTER COLUMN id RESTART WITH 10;
ALTER TABLE users ALTER COLUMN id RESTART WITH 10;
ALTER TABLE orders ALTER COLUMN id RESTART WITH 10;
ALTER TABLE order_items ALTER COLUMN id RESTART WITH 10;