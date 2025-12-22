-- V2: 扩展 coupons 表，增加 scope、operator_id、claimed_count 字段
-- Requirements: 1.1, 1.2 - 支持平台级和运营商级优惠券

-- 添加作用域字段：platform(平台级) 或 operator(运营商级)
ALTER TABLE coupons ADD COLUMN scope ENUM('platform', 'operator') NOT NULL DEFAULT 'platform' COMMENT '作用域：平台级/运营商级';

-- 添加运营商ID字段：仅当 scope='operator' 时有效
ALTER TABLE coupons ADD COLUMN operator_id BIGINT UNSIGNED NULL COMMENT '运营商ID（仅operator级别有效）';

-- 添加已领取数量字段：用于库存控制
ALTER TABLE coupons ADD COLUMN claimed_count INT NOT NULL DEFAULT 0 COMMENT '已领取数量';

-- 添加索引以优化查询
ALTER TABLE coupons ADD INDEX idx_coupon_scope (scope);
ALTER TABLE coupons ADD INDEX idx_coupon_operator (operator_id);
