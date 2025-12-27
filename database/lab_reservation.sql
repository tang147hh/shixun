-- 实验室设备预约系统（MySQL 8.x）建表 + 初始化数据
-- 执行顺序：直接整段执行即可

DROP DATABASE IF EXISTS lab_reservation;
CREATE DATABASE lab_reservation DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE lab_reservation;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 1) 用户表
DROP TABLE IF EXISTS user;
CREATE TABLE user (
  id INT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(64) NOT NULL,
  role VARCHAR(20) NOT NULL, -- USER / ADMIN
  real_name VARCHAR(50),
  phone VARCHAR(20),
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE / DISABLED
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2) 设备表
DROP TABLE IF EXISTS device;
CREATE TABLE device (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  category VARCHAR(50) NOT NULL,
  model VARCHAR(50),
  location VARCHAR(100),
  status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE', -- AVAILABLE / RESERVED / IN_USE / MAINTENANCE / SCRAPPED
  description VARCHAR(500)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3) 预约表
DROP TABLE IF EXISTS reservation;
CREATE TABLE reservation (
  id INT PRIMARY KEY AUTO_INCREMENT,
  user_id INT NOT NULL,
  device_id INT NOT NULL,
  start_time DATETIME NOT NULL,
  end_time DATETIME NOT NULL,
  purpose VARCHAR(500),
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING/APPROVED/REJECTED/CANCELED/IN_USE/FINISHED
  apply_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_reservation_user FOREIGN KEY (user_id) REFERENCES user(id),
  CONSTRAINT fk_reservation_device FOREIGN KEY (device_id) REFERENCES device(id),
  INDEX idx_reservation_device_time (device_id, start_time, end_time),
  INDEX idx_reservation_user (user_id),
  INDEX idx_reservation_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4) 审批表
DROP TABLE IF EXISTS approval;
CREATE TABLE approval (
  id INT PRIMARY KEY AUTO_INCREMENT,
  reservation_id INT NOT NULL,
  admin_id INT NOT NULL,
  result VARCHAR(20) NOT NULL, -- APPROVED / REJECTED
  comment VARCHAR(500),
  approve_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_approval_reservation FOREIGN KEY (reservation_id) REFERENCES reservation(id),
  CONSTRAINT fk_approval_admin FOREIGN KEY (admin_id) REFERENCES user(id),
  INDEX idx_approval_reservation (reservation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5) 使用记录表
DROP TABLE IF EXISTS usage_record;
CREATE TABLE usage_record (
  id INT PRIMARY KEY AUTO_INCREMENT,
  reservation_id INT NOT NULL UNIQUE,
  checkin_time DATETIME,
  checkout_time DATETIME,
  condition_note VARCHAR(500),
  CONSTRAINT fk_usage_reservation FOREIGN KEY (reservation_id) REFERENCES reservation(id),
  INDEX idx_usage_checkout (checkout_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SET FOREIGN_KEY_CHECKS = 1;

-- 初始化数据：1 管理员 + 2 普通用户
-- 说明：密码这里用明文（实训演示），建议你后续加盐哈希
INSERT INTO user(username, password, role, real_name, phone, status) VALUES
('admin', 'admin123', 'ADMIN', '系统管理员', '13800000000', 'ACTIVE'),
('alice', '123456', 'USER', 'Alice', '13900000001', 'ACTIVE'),
('bob', '123456', 'USER', 'Bob', '13900000002', 'ACTIVE');

-- 5 台设备
INSERT INTO device(name, category, model, location, status, description) VALUES
('示波器', '电子测量', 'DSO-X 1102G', 'A楼-实验室101', 'AVAILABLE', '基础示波器，适合电路波形观测'),
('3D打印机', '制造加工', 'Ender-3 V2', 'A楼-实验室102', 'AVAILABLE', 'PLA/ABS材料，请提前准备模型文件'),
('离心机', '生物化学', 'L500', 'B楼-实验室201', 'MAINTENANCE', '维护中，暂不可预约'),
('显微镜', '生物化学', 'XSP-35', 'B楼-实验室202', 'AVAILABLE', '光学显微镜，需轻拿轻放'),
('激光切割机', '制造加工', 'LC-60W', 'C楼-实验室301', 'AVAILABLE', '使用需佩戴护目镜，遵守安全规范');

-- 演示预约（时间以当前日期为准可自行调整）
-- 预约1：alice 申请示波器（待审批）
INSERT INTO reservation(user_id, device_id, start_time, end_time, purpose, status, apply_time)
VALUES (2, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL 2 HOUR,
        '课程实验：RC电路测试', 'PENDING', NOW());

-- 预约2：bob 申请显微镜（已审批通过）
INSERT INTO reservation(user_id, device_id, start_time, end_time, purpose, status, apply_time)
VALUES (3, 4, DATE_ADD(CURDATE(), INTERVAL 2 DAY), DATE_ADD(CURDATE(), INTERVAL 2 DAY) + INTERVAL 1 HOUR,
        '样本观察', 'APPROVED', NOW());

INSERT INTO approval(reservation_id, admin_id, result, comment, approve_time)
VALUES (2, 1, 'APPROVED', '按时归还，注意清洁。', NOW());

