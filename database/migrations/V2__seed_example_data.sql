-- V2: du lieu demo (toan bo la du lieu gia lap)
-- Tai khoan demo: admin / admin123 (ADMIN), staff / staff123 (STAFF)

INSERT INTO roles (role_id, role_name, description) VALUES
 (1, 'ADMIN', 'Quan tri he thong'),
 (2, 'STAFF', 'Nhan vien kho');

INSERT INTO users (user_id, role_id, username, password_hash, full_name, phone) VALUES
 (1, 1, 'admin', '$2a$10$GdvxzL76Sk5ZG.45qeY3V.LpntC6QkcSKZCVZ5MHf66ma8hAC.JZi', 'Quản trị viên', '0900000001'),
 (2, 2, 'staff', '$2a$10$zstQt8yS0e1Zt7iAw7gE.OMUD0XvsonuFDjLxZ546XVx59DCIo2tO', 'Nguyễn Văn Kho', '0900000002');

INSERT INTO categories (category_id, category_name, description) VALUES
 (1, 'Thực phẩm', 'Lương thực, thực phẩm khô'),
 (2, 'Đồ uống', 'Nước giải khát'),
 (3, 'Văn phòng phẩm', 'Bút, giấy, dụng cụ văn phòng'),
 (4, 'Gia dụng', 'Hàng tiêu dùng gia đình');

INSERT INTO products (product_id, category_id, sku, product_name, unit, barcode, default_price, min_stock) VALUES
 (1, 1, 'SP001', 'Gạo ST25', 'kg', '8930000000011', 18000, 100),
 (2, 1, 'SP002', 'Mì gói Hảo Hảo', 'thùng', '8930000000028', 95000, 50),
 (3, 2, 'SP003', 'Nước suối 500ml', 'thùng', '8930000000035', 55000, 30),
 (4, 3, 'SP004', 'Bút bi Thiên Long', 'hộp', NULL, 45000, 20),
 (5, 3, 'SP005', 'Giấy A4 Double A', 'ream', '8930000000059', 70000, 40),
 (6, 4, 'SP006', 'Bột giặt OMO 3kg', 'túi', NULL, 85000, 25);

INSERT INTO suppliers (supplier_id, supplier_code, supplier_name, phone, email, address) VALUES
 (1, 'NCC01', 'Công ty Lương thực Miền Nam', '0281111111', 'sales@luongthuc.example', '12 Nguyễn Huệ, TP.HCM'),
 (2, 'NCC02', 'Công ty Văn phòng phẩm Hồng Hà', '0242222222', 'info@hongha.example', '34 Láng Hạ, Hà Nội'),
 (3, 'NCC03', 'Công ty Phân phối Tiêu dùng Việt', '0283333333', 'contact@tieudung.example', '56 Lê Lợi, TP.HCM');

INSERT INTO warehouses (warehouse_id, warehouse_code, warehouse_name, address) VALUES
 (1, 'KHO01', 'Kho Hà Nội', 'KCN Quang Minh, Hà Nội'),
 (2, 'KHO02', 'Kho TP.HCM', 'KCN Tân Bình, TP.HCM');

-- Phieu mau
INSERT INTO stock_transactions
 (transaction_id, transaction_code, transaction_type, transaction_date, warehouse_id, supplier_id, recipient_name, status, note, created_by, created_at, confirmed_at) VALUES
 (1, 'PN20261201-0001', 'IN',     '2026-12-01 09:00:00', 1, 1, NULL, 'CONFIRMED', 'Nhập hàng đầu tháng', 1, '2026-12-01 09:00:00', '2026-12-01 09:05:00'),
 (2, 'PN20261202-0001', 'IN',     '2026-12-02 10:00:00', 1, 2, NULL, 'CONFIRMED', NULL, 2, '2026-12-02 10:00:00', '2026-12-02 10:05:00'),
 (3, 'PN20261203-0001', 'IN',     '2026-12-03 08:30:00', 2, 3, NULL, 'CONFIRMED', NULL, 2, '2026-12-03 08:30:00', '2026-12-03 08:35:00'),
 (4, 'PX20261210-0001', 'OUT',    '2026-12-10 14:00:00', 1, NULL, 'Cửa hàng An Phát', 'CONFIRMED', NULL, 2, '2026-12-10 14:00:00', '2026-12-10 14:05:00'),
 (5, 'PX20261212-0001', 'OUT',    '2026-12-12 15:00:00', 2, NULL, 'Siêu thị Minh Khai', 'CONFIRMED', NULL, 2, '2026-12-12 15:00:00', '2026-12-12 15:05:00'),
 (6, 'DC20261220-0001', 'ADJUST', '2026-12-20 16:00:00', 1, NULL, NULL, 'CONFIRMED', 'Kiểm kê: hư hỏng', 1, '2026-12-20 16:00:00', '2026-12-20 16:05:00'),
 (7, 'PN20261225-0001', 'IN',     '2026-12-25 09:00:00', 1, 3, NULL, 'DRAFT', 'Phiếu nháp, chưa ảnh hưởng tồn', 1, '2026-12-25 09:00:00', NULL);

INSERT INTO stock_transaction_details (transaction_id, product_id, quantity, unit_price, line_note) VALUES
 (1, 1, 500, 18000, NULL),
 (1, 2, 200, 95000, NULL),
 (2, 4, 100, 45000, NULL),
 (2, 5, 150, 70000, NULL),
 (3, 3, 120, 55000, NULL),
 (3, 6, 60, 85000, NULL),
 (3, 1, 300, 18000, NULL),
 (4, 1, 120, 18000, NULL),
 (4, 2, 60, 95000, NULL),
 (5, 3, 100, 55000, NULL),
 (5, 1, 50, 18000, NULL),
 (6, 5, -10, 0, 'Giấy ẩm, hư hỏng'),
 (7, 6, 40, 85000, NULL);

-- Ton kho khop voi cac phieu da xac nhan o tren
INSERT INTO stock_balances (warehouse_id, product_id, quantity_on_hand) VALUES
 (1, 1, 380),
 (1, 2, 140),
 (1, 4, 100),
 (1, 5, 140),
 (2, 1, 250),
 (2, 3, 20),
 (2, 6, 60);
