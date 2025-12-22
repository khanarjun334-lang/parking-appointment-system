-- V4: 创建分账相关表
-- Requirements: 5.4, 5.5 - 每日自动分账功能

-- ==========================================
-- 分账记录表
-- 记录每日分账的汇总信息
-- ==========================================
CREATE TABLE IF NOT EXISTS settlements (
    id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    settlement_no VARCHAR(64) NOT NULL UNIQUE COMMENT '分账单号',
    operator_id BIGINT UNSIGNED NOT NULL COMMENT '运营商ID',
    settle_date DATE NOT NULL COMMENT '结算日期',
    order_count INT NOT NULL DEFAULT 0 COMMENT '订单数量',
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '订单总金额',
    platform_fee DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '平台服务费',
    operator_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '运营商所得',
    status ENUM('pending', 'completed', 'failed') NOT NULL DEFAULT 'pending' COMMENT '状态',
    fail_reason VARCHAR(255) COMMENT '失败原因',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at DATETIME COMMENT '完成时间',
    KEY idx_operator_date (operator_id, settle_date),
    KEY idx_status (status),
    KEY idx_settle_date (settle_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分账记录表';

-- ==========================================
-- 分账明细表
-- 记录每笔分账对应的订单明细
-- ==========================================
CREATE TABLE IF NOT EXISTS settlement_items (
    id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    settlement_id BIGINT UNSIGNED NOT NULL COMMENT '分账记录ID',
    order_no VARCHAR(64) NOT NULL COMMENT '订单号',
    lot_id BIGINT UNSIGNED NOT NULL COMMENT '停车场ID',
    pay_amount DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    platform_fee DECIMAL(10,2) NOT NULL COMMENT '平台服务费',
    operator_amount DECIMAL(10,2) NOT NULL COMMENT '运营商所得',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_settlement (settlement_id),
    KEY idx_order (order_no),
    KEY idx_lot (lot_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分账明细表';

-- ==========================================
-- 扩展预约订单表
-- 增加分账状态字段
-- ==========================================
ALTER TABLE reservations ADD COLUMN settled TINYINT NOT NULL DEFAULT 0 COMMENT '是否已分账：0-未分账，1-已分账';
ALTER TABLE reservations ADD COLUMN settlement_id BIGINT UNSIGNED COMMENT '关联分账记录ID';

-- 添加索引以优化分账查询
ALTER TABLE reservations ADD INDEX idx_settled (settled);
ALTER TABLE reservations ADD INDEX idx_settlement_id (settlement_id);
