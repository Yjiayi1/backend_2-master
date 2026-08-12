-- 数据库迁移脚本：修复缺失的表和列
-- 请在 Aiven Cloud MySQL 控制台手动执行此脚本（如重启后端仍报错）

-- 1. 确保 order_messages 表存在
CREATE TABLE IF NOT EXISTS order_messages (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id   BIGINT NOT NULL,
  sender_id  BIGINT NOT NULL,
  content    VARCHAR(2000) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. construction_plans 添加 amount 列（忽略已存在的情况）
SET @col_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'construction_plans' AND COLUMN_NAME = 'amount');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE construction_plans ADD COLUMN amount DECIMAL(12,2) DEFAULT NULL', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. plans 添加 price 列
SET @col_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'plans' AND COLUMN_NAME = 'price');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE plans ADD COLUMN price DECIMAL(12,2) DEFAULT NULL', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 4. orders 表 plan_id 改为可空
ALTER TABLE orders MODIFY COLUMN plan_id BIGINT DEFAULT NULL;

-- 5. 创建 commission_records 表
CREATE TABLE IF NOT EXISTS commission_records (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id     BIGINT NOT NULL,
  target_id    BIGINT NOT NULL,
  target_type  VARCHAR(20) NOT NULL,
  target_name  VARCHAR(100) DEFAULT NULL,
  order_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  rate         DECIMAL(5,4) NOT NULL,
  commission   DECIMAL(12,2) NOT NULL DEFAULT 0,
  status       VARCHAR(20) NOT NULL DEFAULT 'pending',
  confirmed_at TIMESTAMP NULL DEFAULT NULL,
  created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. plans 添加 final_version_id 列
SET @col_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'plans' AND COLUMN_NAME = 'final_version_id');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE plans ADD COLUMN final_version_id BIGINT DEFAULT NULL', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ------------------------------------------------------------
-- 7. 合作与订单一对一改造
-- ------------------------------------------------------------

-- 7.1 cooperations 表添加 client_id / team_id 列（改造方向字段）
SET @col_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'cooperations' AND COLUMN_NAME = 'client_id');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE cooperations ADD COLUMN client_id BIGINT DEFAULT NULL', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'cooperations' AND COLUMN_NAME = 'team_id');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE cooperations ADD COLUMN team_id BIGINT DEFAULT NULL', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 7.2 回填 cooperations.client_id / team_id
--     发起方角色是 client → initiator 为客户；否则 target 为客户
--     另一侧记为团队/设计师（team_id 现兼容“乙方 id”）
UPDATE cooperations
SET client_id = CASE WHEN initiator_role = 'client' THEN initiator_id ELSE target_id END,
    team_id   = CASE WHEN initiator_role = 'client' THEN target_id ELSE initiator_id END
WHERE client_id IS NULL OR team_id IS NULL;

-- 7.3 orders 表添加 cooperation_id / requirement_id 列
SET @col_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'orders' AND COLUMN_NAME = 'cooperation_id');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE orders ADD COLUMN cooperation_id BIGINT DEFAULT NULL', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'orders' AND COLUMN_NAME = 'requirement_id');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE orders ADD COLUMN requirement_id BIGINT DEFAULT NULL', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 7.4 【历史脏数据清理 —— 需在 DBA 确认后手动执行】
-- 步骤：
--   a) 找出同一 cooperation 下的重复订单：
--      SELECT cooperation_id, COUNT(*) c
--      FROM orders WHERE cooperation_id IS NOT NULL
--      GROUP BY cooperation_id HAVING c > 1;
--   b) 保留有关联施工方案、付款、节点、消息的那条订单：
--      SELECT o.id,
--             (SELECT COUNT(*) FROM construction_plans WHERE order_id = o.id) cp,
--             (SELECT COUNT(*) FROM construction_nodes  WHERE order_id = o.id) cn,
--             (SELECT COUNT(*) FROM payments            WHERE order_id = o.id) pm,
--             (SELECT COUNT(*) FROM order_messages      WHERE order_id = o.id) om
--      FROM orders o WHERE o.cooperation_id = ?;
--   c) 将另一条订单的相关子表数据 UPDATE ... SET order_id = <保留id>；
--   d) DELETE FROM orders WHERE id = <被删除id>；
--   e) 清理完成后再执行下面的 NOT NULL / UNIQUE 索引变更。

-- 7.5 orders.cooperation_id 添加唯一索引（幂等）
SET @idx_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'orders' AND INDEX_NAME = 'uk_orders_cooperation_id');
SET @sql = IF(@idx_exists = 0, 'CREATE UNIQUE INDEX uk_orders_cooperation_id ON orders (cooperation_id)', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 7.6 orders.cooperation_id 改为 NOT NULL（要求历史数据已全部回填 & 无 NULL）
-- ALTER TABLE orders MODIFY COLUMN cooperation_id BIGINT NOT NULL;
-- 提示：若还存在 cooperation_id IS NULL 的历史订单，请先补齐或删除再执行以上语句。
