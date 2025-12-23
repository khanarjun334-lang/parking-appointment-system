drop DATABASE parking_db;

SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS parking_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE parking_db;

-- ==========================================
-- 1. 用户与权限模块 (User & RBAC)
-- ==========================================

CREATE TABLE IF NOT EXISTS users (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  username VARCHAR(64) UNIQUE COMMENT '用户名',
  password VARCHAR(128) COMMENT '密码(加密)',
  openid VARCHAR(64) UNIQUE COMMENT '微信OpenID',
  mobile VARCHAR(20) UNIQUE COMMENT '手机号',
  nickname VARCHAR(64) COMMENT '昵称',
  avatar_url VARCHAR(255) COMMENT '头像URL',
  balance DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '钱包余额',
  score INT NOT NULL DEFAULT 100 COMMENT '信用分(默认100)',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
  operator_id BIGINT UNSIGNED NULL COMMENT '所属运营商(可空)',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='C端用户表';

CREATE TABLE IF NOT EXISTS roles (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(64) UNIQUE COMMENT '角色编码 (admin, operator, user)',
  name VARCHAR(64) COMMENT '角色名称',
  description VARCHAR(255),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

CREATE TABLE IF NOT EXISTS permissions (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(64) UNIQUE COMMENT '权限编码 (lot:view, lot:edit)',
  name VARCHAR(64),
  description VARCHAR(255),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

CREATE TABLE IF NOT EXISTS user_roles (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT UNSIGNED NOT NULL,
  role_id BIGINT UNSIGNED NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_role (user_id, role_id),
  KEY idx_role_id (role_id) -- 补充索引：查询某角色的所有用户
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

CREATE TABLE IF NOT EXISTS role_permissions (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  role_id BIGINT UNSIGNED NOT NULL,
  permission_id BIGINT UNSIGNED NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_role_perm (role_id, permission_id),
  KEY idx_perm_id (permission_id) -- 补充索引：查询拥有某权限的角色
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- ==========================================
-- 2. 停车场核心业务模块 (Parking Core)
-- ==========================================

CREATE TABLE IF NOT EXISTS operators (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(64) NOT NULL COMMENT '运营商名称',
  contact_name VARCHAR(64) COMMENT '联系人',
  mobile VARCHAR(20) UNIQUE COMMENT '联系电话',
  email VARCHAR(128),
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车场运营商/租户';

CREATE TABLE IF NOT EXISTS parking_lots (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  operator_id BIGINT UNSIGNED COMMENT '所属运营商',
  name VARCHAR(128) NOT NULL COMMENT '停车场名称',
  address VARCHAR(255) COMMENT '详细地址',
  longitude DECIMAL(10,6) COMMENT '经度',
  latitude DECIMAL(10,6) COMMENT '纬度',
  total_spaces INT NOT NULL DEFAULT 0 COMMENT '总车位数',
  available_spaces INT NOT NULL DEFAULT 0 COMMENT '当前可用车位数',
  enabled TINYINT NOT NULL DEFAULT 1 COMMENT '是否营业',
  biz_hours VARCHAR(64) COMMENT '营业时间描述',
  rating DECIMAL(2,1) NOT NULL DEFAULT 5.0 COMMENT '综合评分',
  review_count INT NOT NULL DEFAULT 0 COMMENT '评价总数',
  tags JSON COMMENT '标签(室内,充电桩,24小时)',
  price_desc VARCHAR(255) COMMENT '价格简述',
  image_url VARCHAR(255) COMMENT '封面图',
  images JSON COMMENT '环境图片组',
  qualification_url VARCHAR(255) COMMENT '运营资质图片',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_lots_geo (latitude, longitude),
  KEY idx_lots_status (enabled),
  KEY idx_lot_op (operator_id) -- 补充索引
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车场主表';

CREATE TABLE IF NOT EXISTS operator_parking_lots (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  operator_id BIGINT UNSIGNED NOT NULL,
  lot_id BIGINT UNSIGNED NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_op_lot (operator_id, lot_id),
  KEY idx_op_id (operator_id),
  KEY idx_lot_id (lot_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运营商与停车场关联表(支持多对多)';


CREATE TABLE IF NOT EXISTS lot_gates (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  lot_id BIGINT UNSIGNED NOT NULL,
  code VARCHAR(32) NOT NULL COMMENT '闸机编号',
  name VARCHAR(64) COMMENT '闸机名称(东门入口)',
  type ENUM('entry','exit') NOT NULL COMMENT '类型: 入口/出口',
  device_id VARCHAR(64) COMMENT '硬件设备ID',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '设备状态',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_gate (lot_id, code) -- 包含 lot_id 索引
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出入口闸机';

CREATE TABLE IF NOT EXISTS parking_spaces (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  lot_id BIGINT UNSIGNED NOT NULL,
  code VARCHAR(32) NOT NULL COMMENT '车位编号(A-101)',
  zone VARCHAR(64) COMMENT '区域(A区)',
  floor VARCHAR(32) COMMENT '楼层(B1)',
  status ENUM('available','reserved','occupied','offline') NOT NULL DEFAULT 'available',
  type ENUM('normal','disabled','ev','vip') NOT NULL DEFAULT 'normal' COMMENT '车位类型',
  has_charger TINYINT NOT NULL DEFAULT 0 COMMENT '是否有充电桩',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_space (lot_id, code), -- 包含 lot_id 索引
  KEY idx_spaces_status (lot_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车位表';

-- ==========================================
-- 3. 计费与优惠模块 (Pricing & Marketing)
-- ==========================================

CREATE TABLE IF NOT EXISTS pricing_rules (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  lot_id BIGINT UNSIGNED NOT NULL,
  name VARCHAR(64) NOT NULL COMMENT '规则名称(标准计费, 周末特惠)',
  priority INT NOT NULL DEFAULT 0 COMMENT '优先级(数字越大越优先)',
  rule_type ENUM('hourly','tiered','flat') NOT NULL COMMENT '类型: 时长/阶梯/一口价',
  base_price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '起步价',
  base_minutes INT NOT NULL DEFAULT 60 COMMENT '起步时长(分)',
  unit_price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '单位价格',
  unit_minutes INT NOT NULL DEFAULT 60 COMMENT '单位时长(分)',
  daily_cap DECIMAL(10,2) COMMENT '每日封顶价',
  is_default TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认规则',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_rule_lot (lot_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计费规则主表';

CREATE TABLE IF NOT EXISTS pricing_rule_items (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  rule_id BIGINT UNSIGNED NOT NULL,
  day_type ENUM('all','workday','weekend','holiday') NOT NULL DEFAULT 'all' COMMENT '生效日期类型',
  start_hour TIME NOT NULL DEFAULT '00:00:00' COMMENT '生效开始时段',
  end_hour TIME NOT NULL DEFAULT '23:59:59' COMMENT '生效结束时段',
  price_multiplier DECIMAL(3,2) NOT NULL DEFAULT 1.00 COMMENT '价格倍率',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_item_rule (rule_id) -- 补充索引
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计费规则明细(支持分时段/日期)';

CREATE TABLE IF NOT EXISTS coupons (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(64) NOT NULL COMMENT '优惠券名称',
  type ENUM('amount','percent') NOT NULL COMMENT '类型: 满减/折扣',
  value DECIMAL(10,2) NOT NULL COMMENT '减免金额或折扣率',
  min_spend DECIMAL(10,2) DEFAULT 0.00 COMMENT '最低消费门槛',
  start_time DATETIME NOT NULL COMMENT '有效期开始',
  end_time DATETIME NOT NULL COMMENT '有效期结束',
  total_count INT NOT NULL DEFAULT -1 COMMENT '发放总量(-1无限)',
  status TINYINT NOT NULL DEFAULT 1,
  scope ENUM('platform','operator') NOT NULL DEFAULT 'platform' COMMENT '作用域：平台级/运营商级',
  operator_id BIGINT UNSIGNED NULL COMMENT '运营商ID（仅operator级别有效）',
  claimed_count INT NOT NULL DEFAULT 0 COMMENT '已领取数量',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_coupon_scope (scope),
  KEY idx_coupon_operator (operator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券模板';

CREATE TABLE IF NOT EXISTS user_coupons (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT UNSIGNED NOT NULL,
  coupon_id BIGINT UNSIGNED NOT NULL,
  status ENUM('unused','used','expired') NOT NULL DEFAULT 'unused',
  used_at DATETIME COMMENT '使用时间',
  order_no VARCHAR(64) COMMENT '关联订单号',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_uc_user (user_id, status),
  KEY idx_uc_coupon (coupon_id) -- 补充索引
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券实例';

-- ==========================================
-- 4. 订单与预约模块 (Orders & Reservations)
-- ==========================================

CREATE TABLE IF NOT EXISTS reservations (
  -- 基础信息
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(64) NOT NULL UNIQUE COMMENT '订单号',
  user_id BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  lot_id BIGINT UNSIGNED NOT NULL COMMENT '停车场ID',
  space_id BIGINT UNSIGNED COMMENT '指定车位ID(可选)',
  vehicle_plate VARCHAR(20) NOT NULL COMMENT '预约车牌号',
  -- 预约时间信息
  start_time DATETIME NOT NULL COMMENT '预约开始时间',
  end_time DATETIME NOT NULL COMMENT '预约结束时间',
  -- 实际出入场时间（核销相关）
  actual_entry_time DATETIME NULL COMMENT '实际入场时间',
  actual_exit_time DATETIME NULL COMMENT '实际出场时间',
  -- 订单状态
  status ENUM('PENDING','PAID','active','completed','cancelled','timeout') NOT NULL DEFAULT 'PENDING' COMMENT '状态',
  cancel_reason VARCHAR(255) COMMENT '取消原因',
  -- 金额信息
  total_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '订单总金额',
  discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
  pay_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '实付金额',
  refund_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额（提前离场）',
  surcharge_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '补缴金额（超时）',
  final_amount DECIMAL(10,2) NULL COMMENT '最终结算金额',
  -- 支付信息
  pay_channel ENUM('wechat','alipay','balance') COMMENT '支付渠道',
  pay_time DATETIME COMMENT '支付时间',
  -- 分账信息
  settled TINYINT NOT NULL DEFAULT 0 COMMENT '是否已分账：0-未分账，1-已分账',
  settlement_id BIGINT UNSIGNED COMMENT '关联分账记录ID',
  -- 系统字段
  version INT NOT NULL DEFAULT 0 COMMENT '乐观锁',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  -- 索引
  KEY idx_resv_user (user_id),
  KEY idx_resv_lot_time (lot_id, start_time),
  KEY idx_resv_space (space_id),
  KEY idx_resv_actual_entry (actual_entry_time),
  KEY idx_resv_actual_exit (actual_exit_time),
  KEY idx_settled (settled),
  KEY idx_settlement_id (settlement_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约订单表';


-- ==========================================
-- 用户交易记录表
-- ==========================================

CREATE TABLE IF NOT EXISTS user_transactions (
    id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    trans_type ENUM('recharge', 'payment', 'refund', 'surcharge') NOT NULL COMMENT '交易类型: 充值/支付/退款/补缴',
    amount DECIMAL(10,2) NOT NULL COMMENT '交易金额',
    balance_before DECIMAL(10,2) NOT NULL COMMENT '交易前余额',
    balance_after DECIMAL(10,2) NOT NULL COMMENT '交易后余额',
    order_no VARCHAR(64) NULL COMMENT '关联订单号（可选）',
    channel VARCHAR(32) NULL COMMENT '支付渠道（充值时）',
    transaction_id VARCHAR(128) NULL COMMENT '外部交易号',
    remark VARCHAR(255) NULL COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_user_trans (user_id, trans_type),
    KEY idx_order_no (order_no),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户交易记录表';


-- 用于解决高并发下的车位时段冲突
CREATE TABLE IF NOT EXISTS reservation_slots (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  reservation_id BIGINT UNSIGNED NOT NULL,
  space_id BIGINT UNSIGNED NOT NULL,
  slot_start DATETIME NOT NULL,
  slot_end DATETIME NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_space_slot (space_id, slot_start),
  KEY idx_slot_resv (reservation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车位占用时间片';

CREATE TABLE IF NOT EXISTS checkins (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  reservation_id BIGINT UNSIGNED COMMENT '关联预约单(可空,临时车)',
  lot_id BIGINT UNSIGNED NOT NULL,
  vehicle_plate VARCHAR(16) NOT NULL,
  entry_gate_id BIGINT UNSIGNED,
  entry_time DATETIME NOT NULL COMMENT '入场时间',
  entry_image VARCHAR(255) COMMENT '入场抓拍',
  exit_gate_id BIGINT UNSIGNED,
  exit_time DATETIME COMMENT '出场时间',
  exit_image VARCHAR(255) COMMENT '出场抓拍',
  parking_fee DECIMAL(10,2) COMMENT '产生停车费',
  status ENUM('parking','left') NOT NULL DEFAULT 'parking',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_checkin_plate (vehicle_plate),
  KEY idx_checkin_lot (lot_id, status),
  KEY idx_checkin_resv (reservation_id) -- 补充索引
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆出入场记录';

CREATE TABLE IF NOT EXISTS payments (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(64) NOT NULL UNIQUE COMMENT '业务订单号',
  trans_id VARCHAR(128) UNIQUE COMMENT '第三方交易流水号',
  channel ENUM('wechat','alipay','balance') NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  status ENUM('INIT','SUCCESS','FAILED','REFUNDED') NOT NULL DEFAULT 'INIT',
  paid_at DATETIME NULL,
  callback_json JSON COMMENT '支付回调原始数据',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付流水表';

-- ==========================================
-- 4.5 平台账户与分账模块 (Platform Account & Settlement)
-- Requirements: 4.1, 4.2, 4.3
-- ==========================================

-- 平台账户表：用于存储平台统一收款的资金
CREATE TABLE IF NOT EXISTS platform_account (
    id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '平台账户余额',
    frozen_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '冻结金额（待分账）',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台账户表';

-- 运营商账户表：每个运营商一个账户，用于接收分账资金
CREATE TABLE IF NOT EXISTS operator_account (
    id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    operator_id BIGINT UNSIGNED NOT NULL UNIQUE COMMENT '运营商ID',
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '账户余额',
    frozen_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '冻结金额',
    settlement_ratio DECIMAL(4,2) NOT NULL DEFAULT 0.90 COMMENT '分账比例（运营商所得）',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_operator (operator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运营商账户表';

-- 账户交易流水表：记录所有账户的资金变动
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

-- 分账记录表：记录每日分账的汇总信息
-- Requirements: 5.4, 5.5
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

-- 分账明细表：记录每笔分账对应的订单明细
-- Requirements: 5.4, 5.5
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
-- 5. 辅助功能模块 (Support & Extension)
-- ==========================================

CREATE TABLE IF NOT EXISTS user_vehicles (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT UNSIGNED NOT NULL,
  plate_no VARCHAR(16) NOT NULL COMMENT '车牌号',
  brand VARCHAR(64) COMMENT '品牌',
  color VARCHAR(32) COMMENT '颜色',
  is_ev TINYINT NOT NULL DEFAULT 0 COMMENT '是否新能源',
  is_default TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认车辆',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_plate (user_id, plate_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户车辆表';

CREATE TABLE IF NOT EXISTS lot_reviews (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  lot_id BIGINT UNSIGNED NOT NULL,
  user_id BIGINT UNSIGNED NOT NULL,
  order_no VARCHAR(64) COMMENT '关联订单',
  score TINYINT NOT NULL COMMENT '评分(1-5)',
  content TEXT COMMENT '评价内容',
  images JSON COMMENT '评价图片数组',
  reply TEXT COMMENT '商家回复',
  is_anonymous TINYINT NOT NULL DEFAULT 0 COMMENT '是否匿名',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_review_lot (lot_id),
  KEY idx_review_user (user_id) -- 补充索引
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车场评价表';

CREATE TABLE IF NOT EXISTS favorite_lots (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT UNSIGNED NOT NULL,
  lot_id BIGINT UNSIGNED NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_fav (user_id, lot_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';

CREATE TABLE IF NOT EXISTS audit_logs (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  operator_id BIGINT UNSIGNED COMMENT '操作人ID',
  operator_type ENUM('user','admin','system') NOT NULL,
  action VARCHAR(64) NOT NULL COMMENT '动作',
  target VARCHAR(64) COMMENT '操作对象',
  ip_address VARCHAR(45) COMMENT 'IP地址',
  details JSON COMMENT '详情快照',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_audit_op (operator_id, operator_type) -- 补充索引
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审计日志表';

-- ==========================================
-- 1. 用户与权限
-- ==========================================

INSERT INTO roles (code, name, description) VALUES
('admin',     '超级管理员',   '系统最高权限'),
('operator',  '运营商管理员', '管理自己旗下停车场'),
('user',      '普通用户',     'C端用户');

INSERT INTO permissions (code, name, description) VALUES
('lot:manage',      '停车场管理',    '增删改查停车场'),
('lot:view',    '查看停车场',    '查看所有停车场信息'),
('order:manage','订单管理',      '处理订单退款等'),
('user:manage', '用户管理',      '封禁用户等'),
('finance:view','财务报表',      '查看收入报表');

-- 角色权限分配
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.code = 'admin';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.code = 'operator' AND p.code IN ('lot:manage','lot:view','order:manage');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.code = 'user' AND p.code = 'lot:view';

-- 用户
INSERT INTO users (username, password, openid, mobile, nickname, avatar_url, balance, score, status) VALUES
('driver1', '$2a$10$wS2/o2.2.2.2.2.2.2.2.2.2', 'o_bh001', '17707790001', '北海老司机',   'https://avatar.com/bh1.jpg', 89.50, 100, 1),
('driver2', '$2a$10$wS2/o2.2.2.2.2.2.2.2.2.2', 'o_bh002', '17707790002', '小美',         'https://avatar.com/bh2.jpg', 12.00,  98, 1),
('driver3', '$2a$10$wS2/o2.2.2.2.2.2.2.2.2.2', 'o_bh003', '17707790003', '阿强',         NULL,                        0.00,   85, 1),
('driver4', '$2a$10$wS2/o2.2.2.2.2.2.2.2.2.2', 'o_bh004', '17707790004', '银滩常客',     'https://avatar.com/bh4.jpg', 320.00, 100, 1),
('driver5', '$2a$10$wS2/o2.2.2.2.2.2.2.2.2.2', 'o_bh005', '17707790005',  '信用分低用户', NULL,                        0.00,   62, 1);

-- 后台管理员
INSERT INTO users (username, password, openid, mobile, nickname, balance, score, status) VALUES
('admin',   '$2a$10$wS2/o2.2.2.2.2.2.2.2.2.2', NULL, '19907790001', '系统超级管理员', 0, 100, 1),
('wanda',   '$2a$10$wS2/o2.2.2.2.2.2.2.2.2.2', NULL, '19907790002', '万达广场管理员',   0, 100, 1),
('heju',    '$2a$10$wS2/o2.2.2.2.2.2.2.2.2.2', NULL, '19907790003', '和居物业小李',     0, 100, 1);

-- 分配角色
INSERT INTO user_roles (user_id, role_id) 
SELECT u.id, r.id FROM users u, roles r WHERE u.mobile = '19907790001' AND r.code='admin';

INSERT INTO user_roles (user_id, role_id) 
SELECT u.id, r.id FROM users u, roles r WHERE u.mobile LIKE '1990779000%' AND u.mobile <> '19907790001' AND r.code='operator';

INSERT INTO user_roles (user_id, role_id) 
SELECT u.id, r.id FROM users u, roles r WHERE u.mobile LIKE '177%' AND r.code='user';

-- ==========================================
-- 2. 北海本地运营商与停车场
-- ==========================================

INSERT INTO operators (name, contact_name, mobile, email, status) VALUES
('北海万达广场物业管理有限公司', '张经理', '13907790001', 'zhang@wanda-bh.com', 1),
('北海和居地产物业服务有限公司', '刘总监', '13907790002', 'liu@heju.com', 1),
('北海银滩旅游区管理委员会',     '王主任', '13907790003', 'wang@yintan.gov', 1),
('北海市城市停车管理有限公司',   '陈主管', '13907790004', 'chen@parking-bh.com', 1);

-- 真实北海停车场（坐标已核实）
INSERT INTO parking_lots (
  operator_id, name, address, longitude, latitude, total_spaces, available_spaces,
  enabled, biz_hours, rating, review_count, tags, price_desc, image_url
) VALUES
(1, '北海万达广场地下停车场', '广西北海市海城区茶亭路北海万达广场B1-B3', 109.118225, 21.481356, 1100, 156, 1, 
 '07:00-23:30', 4.7, 1008, '["室内","充电桩","24小时保安","洗车"]', '首小时6元，之后5元/小时，封顶50元', 'https://img.com/wanda_beihai.jpg'),

(2, '和居·一号商业广场停车场', '广西北海市海城区云南路与四川路交汇处', 109.111890, 21.486720, 680, 89, 1,
 '00:00-24:00', 4.5, 632, '["室内","充电桩","大型商场"]', '8元/小时，封顶60元', 'https://img.com/heju.jpg'),

(3, '北海银滩国家旅游度假区停车场', '广西北海市银海区银滩大道银滩公园东门', 109.556800, 21.410150, 2000, 678, 1,
 '06:00-22:00', 4.3, 1890, '["室外","超大","海景","旅游大巴"]', '旅游旺季10元/小时，淡季首2小时免费', 'https://img.com/yintan.jpg'),

(4, '北海老街旅游区停车场', '广西北海市海城区中山路与珠海路交汇处', 109.113500, 21.478900, 350, 23, 1,
 '07:00-23:00', 4.4, 456, '["室外","老街","步行街"]', '6元/小时，无封顶', 'https://img.com/laojie.jpg'),

(2, '北部湾广场地下停车场', '广西北海市海城区北京路北部湾广场地下一层', 109.121560, 21.482340, 520, 198, 1,
 '07:30-22:30', 4.6, 312, '["室内","商场","电影院"]', '首小时免费，之后6元/小时', 'https://img.com/beibuwan.jpg');

-- 闸机（以万达广场为例）
INSERT INTO lot_gates (lot_id, code, name, type, device_id, status) VALUES
(1, 'A01', 'A区入口', 'entry', 'BH-WD-ENT01', 1),
(1, 'A02', 'A区出口', 'exit',  'BH-WD-EXT01', 1),
(1, 'B01', 'B区入口', 'entry', 'BH-WD-ENT02', 1),
(1, 'B02', 'B区出口', 'exit',  'BH-WD-EXT02', 1),
(1, 'C01', 'C区VIP入口', 'entry', 'BH-WD-VIP01', 1);

-- 车位（部分代表性车位）
INSERT INTO parking_spaces (lot_id, code, zone, floor, status, type, has_charger) VALUES
(1, 'A-001', 'A区', 'B1', 'available', 'vip', 1),
(1, 'A-156', 'A区', 'B1', 'occupied',  'normal', 0),
(1, 'B-312', 'B区', 'B2', 'available', 'ev', 1),
(1, 'C-089', 'C区', 'B3', 'reserved',  'disabled', 0),
(3, 'P-1201','东区', '地面', 'available','normal', 0);

-- ==========================================
-- 3. 计费规则 & 优惠券（北海本地化）
-- ==========================================

-- 万达广场计费
INSERT INTO pricing_rules (lot_id, name, priority, rule_type, base_price, base_minutes, unit_price, unit_minutes, daily_cap, is_default) VALUES
(1, '平日标准计费', 10, 'hourly', 6.00, 60, 5.00, 60, 50.00, 1),
(1, '周末及节假日计费', 20, 'hourly', 8.00, 60, 6.00, 60, 60.00, 0);

INSERT INTO pricing_rule_items (rule_id, day_type, start_hour, end_hour, price_multiplier) VALUES
(1, 'workday', '00:00:00', '23:59:59', 1.00),
(2, 'weekend', '00:00:00', '23:59:59', 1.00),
(2, 'holiday', '00:00:00', '23:59:59', 1.00);

-- 银滩停车场（淡旺季明显）
INSERT INTO pricing_rules (lot_id, name, priority, rule_type, base_price, base_minutes, unit_price, unit_minutes, daily_cap, is_default) VALUES
(3, '淡季计费（11月-次年4月）', 5, 'hourly', 0.00, 120, 5.00, 60, 30.00, 0),
(3, '旺季计费（5月-10月）', 50, 'hourly', 10.00, 60, 8.00, 60, 80.00, 1);

-- 优惠券（北海本地活动）
INSERT INTO coupons (name, type, value, min_spend, start_time, end_time, total_count, status, scope, operator_id, claimed_count) VALUES
('北海新用户5元无门槛', 'amount', 5.00, 0.00, '2025-01-01 00:00:00', '2025-12-31 23:59:59', 20000, 1, 'platform', NULL, 3),
('银滩满30减8元券',     'amount', 8.00, 30.00, '2025-06-01 00:00:00', '2025-10-31 23:59:59', 10000, 1, 'operator', 3, 1),
('万达9折券（每周五）',   'percent', 9.00, 20.00, '2025-12-01 00:00:00', '2026-03-31 23:59:59', -1, 1, 'operator', 1, 1);

INSERT INTO user_coupons (user_id, coupon_id, status) VALUES
(1,1,'unused'),
(1,2,'unused'),
(2,1,'used'),
(3,3,'unused'),
(4,1,'unused');

-- ==========================================
-- 4. 订单、支付、入场记录（桂D车牌）
-- ==========================================

INSERT INTO reservations (
  order_no, user_id, lot_id, space_id, vehicle_plate, start_time, end_time, status,
  total_amount, discount_amount, pay_amount, pay_channel, pay_time, version
) VALUES
('RES202512090001', 1,1,1,'桂D88888','2025-12-09 15:00:00','2025-12-09 20:00:00','active',    25.00,5.00,20.00,'wechat','2025-12-09 14:45:00',1),
('RES202512100002',2,3,NULL,'桂D66666','2025-12-10 09:00:00','2025-12-10 18:00:00','PAID',     72.00,8.00,64.00,'balance','2025-12-10 08:20:00',0),
('RES202512080003',3,1,NULL,'桂D12345','2025-12-08 10:30:00','2025-12-08 16:00:00','completed',55.00,0.00,55.00,'alipay','2025-12-08 10:15:00',0),
('RES202512070004',1,5,NULL,'桂D88888','2025-12-07 19:00:00','2025-12-07 21:30:00','cancelled',15.00,0.00,0.00,NULL,NULL,0);

INSERT INTO reservation_slots (reservation_id, space_id, slot_start, slot_end) VALUES
(1,1,'2025-12-09 15:00:00','2025-12-09 20:00:00');

INSERT INTO checkins (
  reservation_id, lot_id, vehicle_plate, entry_gate_id, entry_time, entry_image,
  exit_gate_id, exit_time, parking_fee, status
) VALUES
(1,1,'桂D88888',1,'2025-12-09 14:58:00','https://img.com/bh_entry1.jpg',NULL,NULL,NULL,'parking'),
(NULL,3,'桂A99999',NULL,'2025-12-09 11:20:00','https://img.com/yintan1.jpg',NULL,'2025-12-09 17:45:00',48.00,'left'),
(3,1,'桂D12345',2,'2025-12-08 10:28:00','https://img.com/bh_entry3.jpg',3,'2025-12-08 16:05:00',55.00,'left');

INSERT INTO payments (order_no, trans_id, channel, amount, status, paid_at) VALUES
('RES202512090001','20251209456789012345','wechat',20.00,'SUCCESS','2025-12-09 14:46:00'),
('RES202512100002',NULL,'balance',64.00,'SUCCESS','2025-12-10 08:21:00'),
('RES202512080003','2025120812345678','alipay',55.00,'SUCCESS','2025-12-08 10:16:00');

-- ==========================================
-- 4.5 平台账户与运营商账户初始化
-- Requirements: 4.1, 4.2, 4.3
-- ==========================================

-- 初始化平台账户（只有一条记录）
INSERT INTO platform_account (id, balance, frozen_amount) VALUES (1, 0.00, 0.00);

-- 为现有运营商初始化账户（默认分账比例90%给运营商）
INSERT INTO operator_account (operator_id, balance, frozen_amount, settlement_ratio) VALUES
(1, 0.00, 0.00, 0.90),
(2, 0.00, 0.00, 0.90),
(3, 0.00, 0.00, 0.90),
(4, 0.00, 0.00, 0.90);

-- ==========================================
-- 5. 辅助表
-- ==========================================

INSERT INTO user_vehicles (user_id, plate_no, brand, color, is_ev, is_default) VALUES
(1,'桂D88888','特斯拉Model Y','白色',1,1),
(1,'桂D5201314','比亚迪汉','蓝色',1,0),
(2,'桂D66666','丰田凯美瑞','黑色',0,1),
(3,'桂D12345','大众帕萨特','银色',0,1);

INSERT INTO lot_reviews (lot_id, user_id, order_no, score, content, images, is_anonymous) VALUES
(1,1,'RES202512080003',5,'万达停车场很大，找车位很快，信号也好！','["https://img.com/r1.jpg"]',0),
(3,2,NULL,4,'银滩停车场太大，旺季要早点来，不然停远了走半天',NULL,0),
(1,4,NULL,5,'充电桩很多，充满只要40多分钟，赞！',NULL,0);

INSERT INTO favorite_lots (user_id, lot_id) VALUES
(1,1),(1,3),(2,1),(2,5),(4,1);

INSERT INTO audit_logs (operator_id, operator_type, action, target, ip_address, details) VALUES
(6,'admin','login','后台系统','113.12.34.56','{"user":"系统超级管理员"}'),
(7,'admin','update_pricing','pricing_rules.id=1','202.101.23.45','{"before":{"unit_price":4},"after":{"unit_price":5}}');
