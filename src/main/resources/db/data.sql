-- 初始管理员账号 (密码: admin123，MD5加盐)
INSERT IGNORE INTO users (phone, password_hash, role, nickname, status) VALUES
('13800000000', '60b36eb867231abd5fde458867d2ae65', 'admin', '系统管理员', 'active');

-- 初始计费配置（基础费用按面积阶梯）
INSERT IGNORE INTO fee_rules (type, area_min, area_max, fee) VALUES
('base', 0, 60, 500),
('base', 60, 100, 800),
('base', 100, 150, 1200),
('base', 150, 9999, 1500);

-- 监督费用阶梯
INSERT IGNORE INTO fee_rules (type, area_min, area_max, fee) VALUES
('supervision', 0, 60, 300),
('supervision', 60, 100, 500),
('supervision', 100, 150, 800),
('supervision', 150, 9999, 1000);

-- 抽成配置
INSERT IGNORE INTO commission_rules (target_type, rate) VALUES
('designer', 0.1000),
('team', 0.0800);
