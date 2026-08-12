-- 设计师付款流程数据库迁移
-- 执行前请备份数据库

-- 1. 扩展 payments 表：新增 type 和 plan_id 字段
ALTER TABLE payments ADD COLUMN type VARCHAR(20) DEFAULT 'construction' COMMENT '付款类型: design=设计费, construction=施工费';
ALTER TABLE payments ADD COLUMN plan_id BIGINT NULL COMMENT '设计方案ID（设计费付款关联）';
ALTER TABLE payments MODIFY COLUMN order_id BIGINT NULL COMMENT '订单ID（施工费付款关联，设计费为NULL）';

-- 2. 设计师佣金账单表
CREATE TABLE IF NOT EXISTS designer_commission_bills (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  designer_id BIGINT NOT NULL COMMENT '设计师用户ID',
  month VARCHAR(7) NOT NULL COMMENT '账单月份 yyyy-MM',
  total DOUBLE DEFAULT 0 COMMENT '当月提成总额',
  status VARCHAR(20) DEFAULT 'pending' COMMENT '状态: pending=待结算, settled=已结算',
  settled_at TIMESTAMP NULL COMMENT '结算时间',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_designer_month (designer_id, month)
) COMMENT='设计师月度佣金账单';

-- 3. 设计师保证金表
CREATE TABLE IF NOT EXISTS designer_deposits (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  designer_id BIGINT NOT NULL UNIQUE COMMENT '设计师用户ID',
  amount DOUBLE DEFAULT 0 COMMENT '保证金余额',
  status VARCHAR(20) DEFAULT 'active' COMMENT '状态',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='设计师保证金';

-- 4. 设计师保证金流水表
CREATE TABLE IF NOT EXISTS designer_deposit_logs (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  designer_id BIGINT NOT NULL COMMENT '设计师用户ID',
  type VARCHAR(20) NOT NULL COMMENT '类型: recharge=充值, deduct=扣除',
  amount DOUBLE NOT NULL COMMENT '变动金额（正为充值，负为扣除）',
  remark VARCHAR(255) COMMENT '备注',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) COMMENT='设计师保证金流水';

-- 5. 允许 commission_records 的 order_id 为 NULL（设计费佣金无关联订单）
ALTER TABLE commission_records MODIFY COLUMN order_id BIGINT NULL;
