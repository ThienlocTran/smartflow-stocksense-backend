-- =============================================================
-- StockSense — Demo Seed Data
-- =============================================================

TRUNCATE ai.drift_log,
         ai.forecast_results,
         ai.model_metadata,
         ai.sku_clusters,
         app.reorder_alerts,
         app.inventory_transactions,
         app.inventory,
         app.products,
         app.warehouses
CASCADE;

ALTER SEQUENCE app.warehouses_id_seq RESTART WITH 1;
ALTER SEQUENCE app.products_id_seq   RESTART WITH 1;

-- Warehouses
INSERT INTO app.warehouses (name, location, capacity) VALUES
  ('Kho Hà Nội',  'Hoàng Mai, Hà Nội',   5000),
  ('Kho TP.HCM',  'Bình Dương, TP.HCM',  8000),
  ('Kho Đà Nẵng', 'Liên Chiểu, Đà Nẵng', 3000);

-- Products (ID 1-10 khớp với item_1..item_10 trong CSV)
INSERT INTO app.products (sku, name, unit, category, min_stock_threshold) VALUES
  ('SKU-001', 'Áo thun nam cổ tròn',   'cái', 'Thời trang nam', 50),
  ('SKU-002', 'Quần jeans nữ skinny',   'cái', 'Thời trang nữ',  40),
  ('SKU-003', 'Giày sneaker unisex',    'đôi', 'Giày dép',       30),
  ('SKU-004', 'Túi xách da nữ',         'cái', 'Phụ kiện',       20),
  ('SKU-005', 'Áo khoác bomber nam',    'cái', 'Thời trang nam', 25),
  ('SKU-006', 'Váy maxi hoa nhí',       'cái', 'Thời trang nữ',  30),
  ('SKU-007', 'Dép sandal nữ đế bệt',  'đôi', 'Giày dép',       40),
  ('SKU-008', 'Mũ bucket unisex',       'cái', 'Phụ kiện',       60),
  ('SKU-009', 'Áo sơ mi nam kẻ sọc',   'cái', 'Thời trang nam', 35),
  ('SKU-010', 'Quần short nữ lưng cao', 'cái', 'Thời trang nữ',  45);

-- Inventory
INSERT INTO app.inventory (product_id, warehouse_id, quantity) VALUES
  (1,  1, 320),
  (2,  1, 185),
  (3,  1,  90),
  (4,  1,  45),
  (5,  1, 210),
  (6,  2, 150),
  (7,  2, 275),
  (8,  2, 480),
  (9,  2,  28),
  (10, 2,  62),
  (1,  2, 140),
  (3,  3, 110);

-- Inventory Transactions (30 ngày gần đây)
INSERT INTO app.inventory_transactions (product_id, warehouse_id, transaction_type, quantity, note, created_at) VALUES
  (1, 1, 'IN',  500, 'Nhập hàng đầu tháng',       NOW() - INTERVAL '28 days'),
  (2, 1, 'IN',  300, 'Nhập hàng đầu tháng',       NOW() - INTERVAL '28 days'),
  (3, 1, 'IN',  200, 'Nhập hàng từ nhà cung cấp', NOW() - INTERVAL '25 days'),
  (1, 1, 'OUT', 120, 'Xuất bán lẻ tuần 1',        NOW() - INTERVAL '21 days'),
  (2, 1, 'OUT',  80, 'Xuất bán lẻ tuần 1',        NOW() - INTERVAL '21 days'),
  (4, 1, 'IN',  100, 'Nhập hàng mới',             NOW() - INTERVAL '20 days'),
  (5, 1, 'IN',  250, 'Nhập hàng mùa đông',        NOW() - INTERVAL '18 days'),
  (1, 1, 'OUT',  60, 'Xuất bán lẻ tuần 2',        NOW() - INTERVAL '14 days'),
  (3, 1, 'OUT',  45, 'Xuất bán lẻ tuần 2',        NOW() - INTERVAL '14 days'),
  (6, 2, 'IN',  200, 'Nhập kho miền Nam',         NOW() - INTERVAL '12 days'),
  (7, 2, 'IN',  350, 'Nhập kho miền Nam',         NOW() - INTERVAL '12 days'),
  (8, 2, 'IN',  600, 'Nhập hàng loạt',            NOW() - INTERVAL '10 days'),
  (2, 1, 'OUT',  35, 'Xuất bán lẻ tuần 3',        NOW() - INTERVAL '7 days'),
  (9, 2, 'OUT',  72, 'Xuất đơn online',           NOW() - INTERVAL '7 days'),
  (1, 2, 'IN',  200, 'Chuyển kho Bắc Nam',        NOW() - INTERVAL '5 days'),
  (4, 1, 'OUT',  55, 'Xuất bán lẻ tuần 4',        NOW() - INTERVAL '5 days'),
  (5, 1, 'OUT',  40, 'Xuất bán lẻ tuần 4',        NOW() - INTERVAL '3 days'),
  (7, 2, 'OUT',  75, 'Xuất đơn online',           NOW() - INTERVAL '3 days'),
  (10,2, 'IN',  150, 'Nhập hàng mới',             NOW() - INTERVAL '2 days'),
  (3, 3, 'IN',  150, 'Nhập kho Đà Nẵng',          NOW() - INTERVAL '1 day'),
  (9, 2, 'OUT',  20, 'Xuất bán lẻ hôm nay',       NOW()),
  (6, 2, 'OUT',  50, 'Xuất đơn online hôm nay',   NOW());

-- Reorder Alerts
INSERT INTO app.reorder_alerts (product_id, warehouse_id, alert_date, forecasted_stock, threshold, status, created_at) VALUES
  (9, 2, CURRENT_DATE,                      18.0, 35, 'OPEN',     NOW() - INTERVAL '2 days'),
  (4, 1, CURRENT_DATE,                      45.0, 20, 'OPEN',     NOW() - INTERVAL '1 day'),
  (3, 1, CURRENT_DATE,                      90.0, 30, 'OPEN',     NOW() - INTERVAL '6 hours'),
  (8, 2, CURRENT_DATE,                     480.0, 60, 'OPEN',     NOW() - INTERVAL '3 hours'),
  (2, 1, CURRENT_DATE - INTERVAL '5 days',  38.0, 40, 'RESOLVED', NOW() - INTERVAL '5 days');
