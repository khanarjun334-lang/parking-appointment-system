-- V3: 创建平台账户和运营商账户相关表
-- Requirements: 4.1, 4.2, 4.3 - 平台统一收款与账户管理

-- ==========================================
-- 平台账户表
-- 用于存储平台统一收款的资金
-- ==========================================
CREATE TABLE IF NOT EXISTS platform_account (
    id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '平台账户余额',
    frozen_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '冻结金额（待分账）',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台账户表';

-- 初始化平台账户（只有一条记录）
INSERT INTO platform_account (id, balance, frozen_amount) VALUES (1, 0.00, 0.00)
ON DUPLICATE KEY UPDATE id = id;

-- ==========================================
-- 运营商账户表
-- 每个运营商一个账户，用于接收分账资金
-- ==========================================
CREATE TABLE IF NOT EXISTS operator_account (
    id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    operator_id BIGINT UNSIGNED NOT NULL UNIQUE COMMENT '运营商ID',
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '账户余额',
    frozen_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '冻结金额',
    settlement_ratio DECIMAL(4,2) NOT NULL DEFAULT 0.90 COMMENT '分账比例（运营商所得）',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_operator (operator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运营商账户表';

-- 为现有运营商初始化账户
INSERT INTO operator_account (operator_id, balance, frozen_amount, settlement_ratio)
SELECT id, 0.00, 0.00, 0.90 FROM operators
ON DUPLICATE KEY UPDATE operator_id = operator_id;

-- ==========================================
-- 账户交易流水表
-- 记录所有账户的资金变动
-- ==========================================
CREATE TABLE IF NOT EXISTS account_transactions (
    id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    account_type ENUM('platform', 'operator') NOT NULL COMMENT '账户类型',
    account_id BIGINT UNSIGNED NOT NULL COMMENT '账户ID',
    trans_type ENUM('user_payment', 'settlement_out', 'settlement_in', 'refund') NOT NULL COMMENT '交易类型',
    amount DECIMAL(10,2) NOT NULL COMMENT '交易金额',
    balance_after DECIMAL(12,2) NOT NULL COMMENT '交易后余额',
    order_no VARCHAR(64) COMMENT '关联订单号',
    settlement_id BIGINT UNSIGNED COMMENT '关联分账记录ID',
    remark VARCHAR(255) COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_account (account_type, account_id),
    KEY idx_order (order_no),
    KEY idx_settlement (settlement_id),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账户交易流水表';
