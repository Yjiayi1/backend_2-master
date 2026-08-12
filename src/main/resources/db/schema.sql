-- ============================================================
-- 装修设计平台 MySQL建表脚本 (基于正式ER设计 v0.1)
-- ============================================================

-- ------------------------------------------------------------
-- 1. 用户模块
-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS users (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  phone         VARCHAR(20)  NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role          VARCHAR(20)  NOT NULL,
  nickname      VARCHAR(50)  DEFAULT NULL,
  avatar        VARCHAR(255) DEFAULT NULL,
  gender        VARCHAR(10)  DEFAULT 'unknown',
  region        VARCHAR(100) DEFAULT NULL,
  status        VARCHAR(20)  NOT NULL DEFAULT 'active',
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_users_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS designer_profiles (
  user_id  BIGINT NOT NULL PRIMARY KEY,
  bio      VARCHAR(500) DEFAULT NULL,
  skills   VARCHAR(255) DEFAULT NULL,
  rating   DECIMAL(3,2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS team_profiles (
  user_id       BIGINT NOT NULL PRIMARY KEY,
  company_name  VARCHAR(100) NOT NULL,
  description   VARCHAR(1000) DEFAULT NULL,
  slogan        VARCHAR(200) DEFAULT NULL,
  city          VARCHAR(50) DEFAULT NULL,
  team_size     INT DEFAULT NULL,
  case_count    INT DEFAULT 0,
  published     TINYINT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS team_tags (
  id      BIGINT AUTO_INCREMENT PRIMARY KEY,
  team_id BIGINT NOT NULL,
  tag     VARCHAR(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS team_cases (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  team_id     BIGINT NOT NULL,
  title       VARCHAR(100) NOT NULL,
  description VARCHAR(1000) DEFAULT NULL,
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS team_case_images (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  case_id    BIGINT NOT NULL,
  url        VARCHAR(255) NOT NULL,
  sort_order INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- 2. 作品 / 设计图模块
-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS works (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  designer_id     BIGINT NOT NULL,
  title           VARCHAR(100) NOT NULL,
  cover           VARCHAR(255) DEFAULT NULL,
  style           VARCHAR(50)  DEFAULT NULL,
  house_type      VARCHAR(50)  DEFAULT NULL,
  area            DECIMAL(10,2) DEFAULT NULL,
  description     VARCHAR(2000) DEFAULT NULL,
  status          VARCHAR(20) NOT NULL DEFAULT 'draft',
  review_status   VARCHAR(20) NOT NULL DEFAULT 'pending',
  reject_reason   VARCHAR(500) DEFAULT NULL,
  is_takedown     INT NOT NULL DEFAULT 0,
  takedown_reason VARCHAR(500) DEFAULT NULL,
  created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS work_images (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  work_id    BIGINT NOT NULL,
  url        VARCHAR(255) NOT NULL,
  sort_order INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS work_tags (
  id      BIGINT AUTO_INCREMENT PRIMARY KEY,
  work_id BIGINT NOT NULL,
  tag     VARCHAR(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS favorites (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id    BIGINT NOT NULL,
  work_id    BIGINT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_favorites_user_work (user_id, work_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- 3. 客户需求模块
-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS requirements (
  id                BIGINT AUTO_INCREMENT PRIMARY KEY,
  client_id         BIGINT NOT NULL,
  area              DECIMAL(10,2) NOT NULL,
  house_type        VARCHAR(50) NOT NULL,
  style             VARCHAR(50) NOT NULL,
  budget_min        DECIMAL(12,2) NOT NULL,
  budget_max        DECIMAL(12,2) NOT NULL,
  expected_duration INT NOT NULL,
  status            VARCHAR(20) NOT NULL DEFAULT 'open',
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS requirement_photos (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  requirement_id BIGINT NOT NULL,
  url            VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- 3.5 房屋资料模块
-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS house_profiles (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id     BIGINT NOT NULL,
  address     VARCHAR(500) DEFAULT NULL,
  area        DECIMAL(10,2) DEFAULT NULL,
  house_type  VARCHAR(50) DEFAULT NULL,
  floor       VARCHAR(20) DEFAULT NULL,
  has_elevator TINYINT DEFAULT NULL,
  decoration_status VARCHAR(50) DEFAULT NULL,
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_house_profiles_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- 4. 咨询与消息模块
-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS consultations (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  client_id      BIGINT NOT NULL,
  target_type    VARCHAR(20) NOT NULL,
  target_id      BIGINT NOT NULL,
  requirement_id BIGINT DEFAULT NULL,
  title          VARCHAR(200) DEFAULT NULL,
  status         VARCHAR(20) NOT NULL DEFAULT 'open',
  created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS messages (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  consultation_id BIGINT NOT NULL,
  sender_id       BIGINT NOT NULL,
  content         VARCHAR(2000) NOT NULL,
  type            VARCHAR(20) NOT NULL DEFAULT 'text',
  attachments     VARCHAR(2000) DEFAULT NULL,
  is_read         TINYINT NOT NULL DEFAULT 0,
  created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- 5. 设计方案模块
-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS plans (
  id               BIGINT AUTO_INCREMENT PRIMARY KEY,
  requirement_id   BIGINT NOT NULL,
  designer_id      BIGINT NOT NULL,
  title            VARCHAR(100) NOT NULL,
  description      VARCHAR(2000) DEFAULT NULL,
  price            DECIMAL(12,2) DEFAULT NULL,
  status           VARCHAR(20) NOT NULL DEFAULT 'submitted',
  final_version_id BIGINT DEFAULT NULL,
  created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS plan_versions (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  plan_id     BIGINT NOT NULL,
  version_no  INT NOT NULL,
  description VARCHAR(2000) DEFAULT NULL,
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS plan_version_images (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  plan_version_id BIGINT NOT NULL,
  url             VARCHAR(255) NOT NULL,
  type            VARCHAR(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS plan_comments (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  plan_version_id BIGINT NOT NULL,
  client_id       BIGINT NOT NULL,
  content         VARCHAR(1000) NOT NULL,
  created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- 6. 订单与施工监督模块
-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS orders (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  cooperation_id BIGINT NOT NULL,
  client_id      BIGINT NOT NULL,
  plan_id        BIGINT DEFAULT NULL,
  team_id        BIGINT NOT NULL,
  requirement_id BIGINT DEFAULT NULL,
  status         VARCHAR(30) NOT NULL DEFAULT 'pending_team',
  created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_orders_cooperation_id (cooperation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS construction_plans (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id     BIGINT NOT NULL,
  start_date   VARCHAR(20) NOT NULL,
  end_date     VARCHAR(20) NOT NULL,
  amount       DECIMAL(12,2) DEFAULT NULL,
  confirmed_at TIMESTAMP NULL DEFAULT NULL,
  created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS construction_milestones (
  id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
  construction_plan_id BIGINT NOT NULL,
  name                 VARCHAR(100) NOT NULL,
  planned_date         VARCHAR(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS construction_nodes (
  id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id           BIGINT NOT NULL,
  name               VARCHAR(100) NOT NULL,
  plan_date          VARCHAR(20) DEFAULT NULL,
  actual_date        VARCHAR(20) DEFAULT NULL,
  status             VARCHAR(20) NOT NULL DEFAULT 'pending',
  acceptance_result  VARCHAR(20) DEFAULT NULL,
  acceptance_comment VARCHAR(500) DEFAULT NULL,
  client_confirmed   INT NOT NULL DEFAULT 0,
  created_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS node_photos (
  id      BIGINT AUTO_INCREMENT PRIMARY KEY,
  node_id BIGINT NOT NULL,
  url     VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS issues (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id   BIGINT NOT NULL,
  client_id  BIGINT NOT NULL,
  content    VARCHAR(1000) NOT NULL,
  status     VARCHAR(20) NOT NULL DEFAULT 'processing',
  reply      VARCHAR(1000) DEFAULT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS issue_images (
  id       BIGINT AUTO_INCREMENT PRIMARY KEY,
  issue_id BIGINT NOT NULL,
  url      VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS order_messages (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id   BIGINT NOT NULL,
  sender_id  BIGINT NOT NULL,
  content    VARCHAR(2000) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- 7. 计费与抽成配置模块
-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS fee_rules (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  type       VARCHAR(20) NOT NULL,
  area_min   DECIMAL(10,2) NOT NULL,
  area_max   DECIMAL(10,2) NOT NULL,
  fee        DECIMAL(12,2) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS commission_rules (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  target_type VARCHAR(20) NOT NULL,
  area_min    DECIMAL(10,2) DEFAULT NULL,
  area_max    DECIMAL(10,2) DEFAULT NULL,
  rate        DECIMAL(5,4) NOT NULL,
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS order_fees (
  id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id              BIGINT NOT NULL,
  base_fee              DECIMAL(12,2) NOT NULL DEFAULT 0,
  supervision_fee       DECIMAL(12,2) NOT NULL DEFAULT 0,
  designer_commission   DECIMAL(12,2) NOT NULL DEFAULT 0,
  team_commission       DECIMAL(12,2) NOT NULL DEFAULT 0,
  total_fee             DECIMAL(12,2) NOT NULL DEFAULT 0,
  calculated_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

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

-- ------------------------------------------------------------
-- 8. 付款与保证金模块
-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS payment_plans (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id      BIGINT NOT NULL,
  node_id       BIGINT DEFAULT NULL,
  phase         VARCHAR(20) NOT NULL,
  amount        DECIMAL(12,2) NOT NULL,
  status        VARCHAR(20) NOT NULL DEFAULT 'pending',
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS payments (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  payment_plan_id BIGINT NOT NULL,
  order_id        BIGINT NOT NULL,
  payer_id        BIGINT NOT NULL,
  receiver_id     BIGINT NOT NULL,
  amount          DECIMAL(12,2) NOT NULL,
  status          VARCHAR(20) NOT NULL DEFAULT 'pending',
  confirmed_at    TIMESTAMP NULL DEFAULT NULL,
  created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS team_deposits (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  team_id    BIGINT NOT NULL,
  amount     DECIMAL(12,2) NOT NULL DEFAULT 0,
  status     VARCHAR(20) NOT NULL DEFAULT 'active',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_team_deposits_team (team_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS deposit_logs (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  team_id    BIGINT NOT NULL,
  type       VARCHAR(20) NOT NULL,
  amount     DECIMAL(12,2) NOT NULL,
  remark     VARCHAR(500) DEFAULT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS commission_bills (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  team_id    BIGINT NOT NULL,
  month      VARCHAR(10) NOT NULL,
  total      DECIMAL(12,2) NOT NULL DEFAULT 0,
  status     VARCHAR(20) NOT NULL DEFAULT 'pending',
  settled_at TIMESTAMP NULL DEFAULT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_commission_bills_team_month (team_id, month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- 增量字段补充（已有表新增列，重复执行会报错但 continue-on-error 会跳过）
-- ------------------------------------------------------------
ALTER TABLE plans ADD COLUMN final_version_id BIGINT DEFAULT NULL;
ALTER TABLE construction_nodes ADD COLUMN payment_percent DECIMAL(5,2) DEFAULT NULL;
