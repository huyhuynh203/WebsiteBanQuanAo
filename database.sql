-- Khởi tạo Database cho Website Bán Quần Áo
CREATE DATABASE IF NOT EXISTS clothing_store CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE clothing_store;

-- 1. Bảng Thương Hiệu (Brands)
CREATE TABLE IF NOT EXISTS brands (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Bảng Danh Mục (Categories)
CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Bảng Người Dùng (Users)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL, -- Sẽ lưu mật khẩu dạng hash SHA-256
    email VARCHAR(100) NOT NULL UNIQUE,
    fullname VARCHAR(100) NOT NULL,
    phone VARCHAR(15),
    address TEXT,
    avatar VARCHAR(255) DEFAULT NULL,
    role VARCHAR(20) DEFAULT 'CUSTOMER', -- 'ADMIN', 'CUSTOMER'
    status VARCHAR(20) DEFAULT 'ACTIVE', -- 'ACTIVE', 'LOCKED'
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 4. Bảng Sản Phẩm (Products)
CREATE TABLE IF NOT EXISTS products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    price DECIMAL(12, 2) NOT NULL,
    discount_price DECIMAL(12, 2) DEFAULT NULL,
    brand_id INT,
    category_id INT,
    is_new BOOLEAN DEFAULT TRUE,
    is_best_seller BOOLEAN DEFAULT FALSE,
    status VARCHAR(20) DEFAULT 'ACTIVE', -- 'ACTIVE', 'INACTIVE'
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (brand_id) REFERENCES brands(id) ON DELETE SET NULL,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

-- 5. Bảng Chi Tiết Biến Thể Sản Phẩm (Product Details - Size, Color, Stock)
CREATE TABLE IF NOT EXISTS product_details (
    id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    color VARCHAR(50) NOT NULL,
    size VARCHAR(20) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    UNIQUE KEY unique_product_variant (product_id, color, size)
);

-- 6. Bảng Hình Ảnh Sản Phẩm (Product Images)
CREATE TABLE IF NOT EXISTS product_images (
    id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    image_url VARCHAR(255) NOT NULL,
    is_primary BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- 7. Bảng Chi Tiết Giỏ Hàng (Cart Items)
CREATE TABLE IF NOT EXISTS cart_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    product_detail_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (product_detail_id) REFERENCES product_details(id) ON DELETE CASCADE
);

-- 8. Bảng Mã Giảm Giá (Discount Codes)
CREATE TABLE IF NOT EXISTS discount_codes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    description TEXT,
    discount_value DECIMAL(12, 2) NOT NULL,
    discount_type VARCHAR(20) DEFAULT 'FIXED', -- 'PERCENTAGE', 'FIXED'
    max_uses INT DEFAULT 100,
    uses_count INT DEFAULT 0,
    start_date DATE,
    end_date DATE,
    status VARCHAR(20) DEFAULT 'ACTIVE', -- 'ACTIVE', 'INACTIVE'
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 9. Bảng Đơn Hàng (Orders)
CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    fullname VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    address TEXT NOT NULL,
    note TEXT,
    total_price DECIMAL(12, 2) NOT NULL,
    payment_method VARCHAR(20) DEFAULT 'COD', -- 'COD', 'ONLINE'
    payment_status VARCHAR(20) DEFAULT 'UNPAID', -- 'UNPAID', 'PAID'
    order_status VARCHAR(20) DEFAULT 'PENDING', -- 'PENDING', 'CONFIRMED', 'SHIPPING', 'DELIVERED', 'CANCELLED'
    discount_code VARCHAR(50) DEFAULT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 10. Bảng Chi Tiết Đơn Hàng (Order Details)
CREATE TABLE IF NOT EXISTS order_details (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_detail_id INT NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    color VARCHAR(50) NOT NULL,
    size VARCHAR(20) NOT NULL,
    price DECIMAL(12, 2) NOT NULL,
    quantity INT NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_detail_id) REFERENCES product_details(id) ON DELETE RESTRICT
);

-- 11. Bảng Đánh Giá Sản Phẩm (Reviews)
CREATE TABLE IF NOT EXISTS reviews (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    product_id INT NOT NULL,
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- 12. Bảng Sản Phẩm Yêu Thích (Favorites)
CREATE TABLE IF NOT EXISTS favorites (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    product_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_favorite (user_id, product_id)
);

-- 13. Bảng Banner Quảng Cáo (Banners)
CREATE TABLE IF NOT EXISTS banners (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150),
    image_url VARCHAR(255) NOT NULL,
    link VARCHAR(255),
    status VARCHAR(20) DEFAULT 'ACTIVE', -- 'ACTIVE', 'INACTIVE'
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- DỮ LIỆU MẪU (SEED DATA)
-- Xóa sạch dữ liệu cũ trước khi chèn để tránh lỗi Duplicate Entry khi chạy lại script
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE order_details;
TRUNCATE TABLE orders;
TRUNCATE TABLE cart_items;
TRUNCATE TABLE product_images;
TRUNCATE TABLE product_details;
TRUNCATE TABLE products;
TRUNCATE TABLE categories;
TRUNCATE TABLE brands;
TRUNCATE TABLE users;
TRUNCATE TABLE discount_codes;
TRUNCATE TABLE reviews;
TRUNCATE TABLE favorites;
TRUNCATE TABLE banners;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Thêm Thương Hiệu
INSERT INTO brands (name, description) VALUES
('Nike', 'Thương hiệu thể thao hàng đầu thế giới'),
('Adidas', 'Thương hiệu thể thao đến từ Đức'),
('Uniqlo', 'Thương hiệu thời trang tối giản của Nhật Bản'),
('Zara', 'Thương hiệu thời trang nhanh Tây Ban Nha'),
('Gucci', 'Thương hiệu thời trang xa xỉ Ý');

-- 2. Thêm Danh Mục
INSERT INTO categories (name, description) VALUES
('Áo Nam', 'Các loại áo dành cho nam giới'),
('Quần Nam', 'Các loại quần dành cho nam giới'),
('Áo Nữ', 'Các loại áo dành cho nữ giới'),
('Quần Nữ', 'Các loại quần dành cho nữ giới'),
('Phụ Kiện', 'Giày, dép, thắt lưng, túi xách');

-- 3. Thêm Người Dùng (Mật khẩu mặc định là SHA-256 của 'admin' và '123456')
-- Mật khẩu 'admin' -> SHA-256: 8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918
-- Mật khẩu '123456' -> SHA-256: 8d969ee56701d299b84a5f80710ad7000af9243ae30875597ea68e1940722516
INSERT INTO users (username, password, email, fullname, phone, address, role, status) VALUES
('admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'admin@clothingstore.com', 'Quản Trị Viên', '0987654321', 'Hà Nội, Việt Nam', 'ADMIN', 'ACTIVE'),
('customer', '8d969ee56701d299b84a5f80710ad7000af9243ae30875597ea68e1940722516', 'customer@gmail.com', 'Nguyễn Văn A', '0912345678', 'Hồ Chí Minh, Việt Nam', 'CUSTOMER', 'ACTIVE'),
('customer2', '8d969ee56701d299b84a5f80710ad7000af9243ae30875597ea68e1940722516', 'customer2@gmail.com', 'Trần Thị B', '0909090909', 'Đà Nẵng, Việt Nam', 'CUSTOMER', 'ACTIVE');

-- 4. Thêm Sản Phẩm
INSERT INTO products (name, description, price, discount_price, brand_id, category_id, is_new, is_best_seller, status) VALUES
('Áo thun Nike Dri-FIT', 'Áo thun thể thao thoáng khí cực mát', 450000.00, 390000.00, 1, 1, TRUE, TRUE, 'ACTIVE'),
('Áo Khoác Adidas Windbreaker', 'Áo khoác gió chống nước nhẹ', 1200000.00, NULL, 2, 1, TRUE, FALSE, 'ACTIVE'),
('Quần Jean Nam Zara Slim Fit', 'Quần jean ôm dáng thời trang chất bò tốt', 850000.00, 750000.00, 4, 2, FALSE, TRUE, 'ACTIVE'),
('Áo sơ mi Uniqlo Oxford', 'Áo sơ mi vải oxford mềm mịn thanh lịch', 550000.00, 490000.00, 3, 1, TRUE, FALSE, 'ACTIVE'),
('Váy hoa Zara Floral Dress', 'Váy hoa nhí điệu đà cho nữ', 950000.00, NULL, 4, 3, TRUE, TRUE, 'ACTIVE'),
('Quần Short Thể Thao Nike', 'Quần short thể thao co giãn tốt thoải mái vận động', 350000.00, 290000.00, 1, 2, FALSE, FALSE, 'ACTIVE');

-- 5. Chi tiết biến thể (Màu sắc, Kích cỡ, Tồn kho)
INSERT INTO product_details (product_id, color, size, stock) VALUES
(1, 'Đen', 'M', 50),
(1, 'Đen', 'L', 40),
(1, 'Trắng', 'M', 30),
(1, 'Trắng', 'L', 25),
(2, 'Xanh Dương', 'L', 15),
(2, 'Xanh Dương', 'XL', 10),
(3, 'Xanh Sẫm', '30', 20),
(3, 'Xanh Sẫm', '31', 20),
(3, 'Xanh Nhạt', '30', 15),
(4, 'Trắng', 'M', 35),
(4, 'Trắng', 'L', 45),
(4, 'Xanh Nhạt', 'M', 20),
(5, 'Đỏ Hoa', 'S', 12),
(5, 'Đỏ Hoa', 'M', 18),
(6, 'Đen', 'M', 60),
(6, 'Đen', 'L', 50);

-- 6. Thêm Hình Ảnh Sản Phẩm (Sử dụng URL ảnh mặc định)
INSERT INTO product_images (product_id, image_url, is_primary) VALUES
(1, 'assets/images/nike-drifit-black.svg', TRUE),
(1, 'assets/images/nike-drifit-white.svg', FALSE),
(2, 'assets/images/adidas-windbreaker.svg', TRUE),
(3, 'assets/images/zara-jean-dark.svg', TRUE),
(4, 'assets/images/uniqlo-oxford-white.svg', TRUE),
(4, 'assets/images/uniqlo-oxford-blue.svg', FALSE),
(5, 'assets/images/zara-floral-dress.svg', TRUE),
(6, 'assets/images/nike-short-black.svg', TRUE);

-- 7. Thêm Mã Giảm Giá
INSERT INTO discount_codes (code, description, discount_value, discount_type, max_uses, uses_count, start_date, end_date, status) VALUES
('WELCOME10', 'Giảm 10% cho đơn hàng đầu tiên', 10.00, 'PERCENTAGE', 100, 0, '2026-01-01', '2027-12-31', 'ACTIVE'),
('KM50K', 'Giảm trực tiếp 50,000đ', 50000.00, 'FIXED', 200, 0, '2026-01-01', '2027-12-31', 'ACTIVE');

-- 8. Thêm Banners quảng cáo
INSERT INTO banners (title, image_url, link, status) VALUES
('Bộ Sưu Tập Mùa Hè 2026', 'assets/images/banner1.svg', 'products?category=1', 'ACTIVE'),
('Siêu Khuyến Mãi Giảm Giá Lên Đến 50%', 'assets/images/banner2.svg', 'products?discount=true', 'ACTIVE');
