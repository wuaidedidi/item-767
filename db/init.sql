-- Pharmacy Inventory Management System - Database Initialization
-- Encoding: UTF-8

SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- Create tables
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `real_name` VARCHAR(50),
    `phone` VARCHAR(20),
    `email` VARCHAR(100),
    `role` INT DEFAULT 0 COMMENT '0-Employee, 1-Admin',
    `status` INT DEFAULT 1 COMMENT '0-Disabled, 1-Enabled',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `category` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL,
    `description` VARCHAR(500),
    `status` INT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `medicine` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `code` VARCHAR(50) NOT NULL UNIQUE,
    `name` VARCHAR(200) NOT NULL,
    `category_id` BIGINT,
    `specification` VARCHAR(100),
    `unit` VARCHAR(20),
    `manufacturer` VARCHAR(200),
    `purchase_price` DECIMAL(10,2),
    `sale_price` DECIMAL(10,2),
    `warning_stock` INT DEFAULT 10,
    `status` INT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `supplier` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(200) NOT NULL,
    `contact_person` VARCHAR(50),
    `phone` VARCHAR(20),
    `address` VARCHAR(500),
    `status` INT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `purchase` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `order_no` VARCHAR(50) NOT NULL UNIQUE,
    `supplier_id` BIGINT,
    `operator_id` BIGINT,
    `total_amount` DECIMAL(12,2),
    `status` INT DEFAULT 0 COMMENT '0-Pending, 1-Confirmed, 2-Cancelled',
    `remark` VARCHAR(500),
    `purchase_time` DATETIME,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `purchase_detail` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `purchase_id` BIGINT NOT NULL,
    `medicine_id` BIGINT NOT NULL,
    `quantity` INT NOT NULL,
    `unit_price` DECIMAL(10,2),
    `subtotal` DECIMAL(12,2),
    `batch_no` VARCHAR(50),
    `production_date` DATE,
    `expiry_date` DATE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sale` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `order_no` VARCHAR(50) NOT NULL UNIQUE,
    `operator_id` BIGINT,
    `total_amount` DECIMAL(12,2),
    `status` INT DEFAULT 0 COMMENT '0-Pending, 1-Confirmed, 2-Cancelled',
    `remark` VARCHAR(500),
    `sale_time` DATETIME,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sale_detail` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `sale_id` BIGINT NOT NULL,
    `medicine_id` BIGINT NOT NULL,
    `quantity` INT NOT NULL,
    `unit_price` DECIMAL(10,2),
    `subtotal` DECIMAL(12,2)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `inventory` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `medicine_id` BIGINT NOT NULL UNIQUE,
    `quantity` INT DEFAULT 0,
    `last_update` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert initial data
-- Password: 123456 (SHA-256 encoded)
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `phone`, `email`, `role`, `status`) VALUES
('admin', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '系统管理员', '13800138000', 'admin@pharmacy.com', 1, 1),
('user1', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '张伟', '13800138001', 'zhangwei@pharmacy.com', 0, 1),
('user2', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '李明', '13800138002', 'liming@pharmacy.com', 0, 1);

-- Insert categories
INSERT INTO `category` (`name`, `description`, `status`) VALUES
('解热镇痛药', '退烧止痛类药物', 1),
('抗生素', '抗感染类药物', 1),
('心血管药', '心脏与血管类药物', 1),
('消化系统药', '胃肠道药物', 1),
('维生素补充剂', '营养补充剂', 1),
('感冒药', '感冒流感类药物', 1),
('皮肤科药', '皮肤护理类药物', 1),
('呼吸系统药', '呼吸道药物', 1);

-- Insert suppliers
INSERT INTO `supplier` (`name`, `contact_person`, `phone`, `address`, `status`) VALUES
('北京康恩贝医药有限公司', '王强', '010-88886666', '北京市海淀区', 1),
('上海医药集团股份有限公司', '陈丽', '021-66665555', '上海市浦东新区', 1),
('广州医药集团有限公司', '刘伟', '020-33334444', '广州市天河区', 1),
('山东鲁抗医药集团股份有限公司', '张华', '0531-88887777', '山东省济南市', 1),
('江苏恒瑞医药股份有限公司', '赵明', '0517-88889999', '江苏省连云港市', 1);

-- Insert medicines
INSERT INTO `medicine` (`code`, `name`, `category_id`, `specification`, `unit`, `manufacturer`, `purchase_price`, `sale_price`, `warning_stock`, `status`) VALUES
('MED001', '布洛芬片', 1, '0.2g*24片', '盒', '北京康恩贝制药', 8.50, 12.00, 20, 1),
('MED002', '阿司匹林肠溶片', 1, '100mg*30片', '盒', '拜耳医药', 15.00, 22.00, 15, 1),
('MED003', '阿莫西林胶囊', 2, '0.25g*24粒', '盒', '上海医药集团', 12.00, 18.00, 25, 1),
('MED004', '头孢氨苄胶囊', 2, '0.25g*24粒', '盒', '山东鲁抗医药', 18.00, 25.00, 20, 1),
('MED005', '硬苯地平片', 3, '10mg*30片', '盒', '江苏恒瑞医药', 22.00, 32.00, 15, 1),
('MED006', '阿乐他汀铙片', 3, '10mg*14片', '盒', '辉瑞制药', 45.00, 65.00, 10, 1),
('MED007', '奥美拉唑胶囊', 4, '20mg*14粒', '盒', '阿斯利康制药', 28.00, 42.00, 20, 1),
('MED008', '双歧杆菌活菌胶囊', 4, '0.5g*30粒', '盒', '江中制药', 35.00, 52.00, 18, 1),
('MED009', '维生素C片', 5, '100mg*100片', '瓶', '华北制药', 8.00, 15.00, 30, 1),
('MED010', '铙尔奇D片', 5, '600mg*60片', '瓶', '惠氏制药', 38.00, 58.00, 20, 1),
('MED011', '感冒灵颗粒', 6, '10g*9袋', '盒', '三九医药', 12.00, 18.00, 25, 1),
('MED012', '复方氨酋烷氧那敏片', 6, '10片', '盒', '上海医药集团', 6.50, 10.00, 30, 1),
('MED013', '氢化可的松乳膏', 7, '10g/支', '支', '天津金耀药业', 8.00, 12.00, 20, 1),
('MED014', '红霉素软膏', 7, '10g/支', '支', '广州白云山制药', 5.50, 8.00, 25, 1),
('MED015', '川贝枕薅糖浆', 8, '120ml/瓶', '瓶', '贵州百灵制药', 18.00, 28.00, 15, 1);

-- Initialize inventory with stock
INSERT INTO `inventory` (`medicine_id`, `quantity`, `last_update`) VALUES
(1, 150, NOW()),
(2, 80, NOW()),
(3, 200, NOW()),
(4, 120, NOW()),
(5, 60, NOW()),
(6, 45, NOW()),
(7, 100, NOW()),
(8, 75, NOW()),
(9, 300, NOW()),
(10, 90, NOW()),
(11, 180, NOW()),
(12, 250, NOW()),
(13, 85, NOW()),
(14, 160, NOW()),
(15, 70, NOW());

-- Insert sample purchase orders
INSERT INTO `purchase` (`order_no`, `supplier_id`, `operator_id`, `total_amount`, `status`, `remark`, `purchase_time`, `create_time`) VALUES
('PO20240115001', 1, 1, 2550.00, 1, '月度补货', DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY)),
('PO20240118001', 2, 1, 1800.00, 1, '紧急订单', DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY)),
('PO20240120001', 3, 2, 3200.00, 1, '大批量采购', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY));

INSERT INTO `purchase_detail` (`purchase_id`, `medicine_id`, `quantity`, `unit_price`, `subtotal`, `batch_no`, `production_date`, `expiry_date`) VALUES
(1, 1, 100, 8.50, 850.00, 'B20240101', '2024-01-01', '2026-01-01'),
(1, 3, 100, 12.00, 1200.00, 'B20240102', '2024-01-02', '2026-01-02'),
(1, 9, 50, 8.00, 400.00, 'B20240103', '2024-01-03', '2026-01-03'),
(2, 5, 50, 22.00, 1100.00, 'B20240110', '2024-01-10', '2026-01-10'),
(2, 7, 25, 28.00, 700.00, 'B20240111', '2024-01-11', '2025-07-11'),
(3, 2, 80, 15.00, 1200.00, 'B20240115', '2024-01-15', '2026-01-15'),
(3, 6, 30, 45.00, 1350.00, 'B20240116', '2024-01-16', '2025-01-16'),
(3, 10, 20, 32.50, 650.00, 'B20240117', '2024-01-17', '2025-07-17');

-- Insert sample sales orders
INSERT INTO `sale` (`order_no`, `operator_id`, `total_amount`, `status`, `remark`, `sale_time`, `create_time`) VALUES
('SO20240116001', 2, 156.00, 1, '散客购买', DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY)),
('SO20240117001', 2, 284.00, 1, '会员购买', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY)),
('SO20240119001', 1, 420.00, 1, '批量购买', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
('SO20240121001', 2, 180.00, 1, '早班销售', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO `sale_detail` (`sale_id`, `medicine_id`, `quantity`, `unit_price`, `subtotal`) VALUES
(1, 1, 3, 12.00, 36.00),
(1, 11, 5, 18.00, 90.00),
(1, 12, 3, 10.00, 30.00),
(2, 5, 2, 32.00, 64.00),
(2, 7, 3, 42.00, 126.00),
(2, 9, 4, 15.00, 60.00),
(2, 14, 4, 8.50, 34.00),
(3, 6, 4, 65.00, 260.00),
(3, 8, 2, 52.00, 104.00),
(3, 15, 2, 28.00, 56.00),
(4, 3, 5, 18.00, 90.00),
(4, 4, 2, 25.00, 50.00),
(4, 13, 4, 10.00, 40.00);
