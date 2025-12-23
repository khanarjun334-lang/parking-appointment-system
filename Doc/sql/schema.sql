drop database parking_db;
-- ============================================
-- 停车预约系统 - 数据库建表脚本
-- 文件: schema.sql
-- 说明: 仅包含表结构定义，不含初始化数据
-- 使用: 首次部署时执行此脚本创建表结构
-- ============================================
-- ============================================
-- 停车预约系统 - 数据库建表脚本
-- 文件: schema.sql
-- 说明: 仅包含表结构定义，不含初始化数据
-- 使用: 首次部署时执行此脚本创建表结构
-- ============================================

SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS parking_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE parking_db;

-- ==========================================
-- 1. 用户与权限模块 (User & RBAC)
-- ==========================================

-- 用户表
CREATE TABLE IF NOT EXISTS users (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  username VARCHAR(64) UNIQUE COMMENT '用户名',
  password VARCHAR(128) COMMENT '密码(BCrypt加密)',
  openid VARCHAR(64) UNIQUE COMMENT '微信OpenID',
  mobile VARCHAR(20) UNIQUE COMMENT '手机号',
  nickname VARCHAR(64) COMMENT '昵称',
  avatar_url VARCHAR(255) COMMENT '头像URL',
  balance DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '钱包余额',
  score INT NOT NULL DEFAULT 100 COMMENT '信用分(默认100)',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
  operator_id BIGINT UNSIGNED NULL COMMENT '绑定的运营商ID(运营角色使用)',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_user_operator (operator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS roles (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(64) UNIQUE NOT NULL COMMENT '角色编码: admin/operator/user',
  name VARCHAR(64) NOT NULL COMMENT '角色名称',
  description VARCHAR(255) COMMENT '角色描述',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 权限表 (基于接口路径的权限控制)
CREATE TABLE IF NOT EXISTS permissions (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(128) UNIQUE NOT NULL COMMENT '权限编码(接口路径，如 /parking-lots)',
  name VARCHAR(64) NOT NULL COMMENT '权限名称',
  description VARCHAR(255) COMMENT '权限描述',
  module VARCHAR(64) COMMENT '所属模块',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_perm_module (module)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS user_roles (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT UNSIGNED NOT NULL,
  role_id BIGINT UNSIGNED NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_role (user_id, role_id),
  KEY idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS role_permissions (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  role_id BIGINT UNSIGNED NOT NULL,
  permission_id BIGINT UNSIGNED NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_role_perm (role_id, permission_id),
  KEY idx_perm_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- ==========================================
-- 2. 停车场核心业务模块 (Parking Core)
-- ==========================================

-- 运营商表
CREATE TABLE IF NOT EXISTS operators (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(64) NOT NULL COMMENT '运营商名称',
  contact_name VARCHAR(64) COMMENT '联系人',
  mobile VARCHAR(20) UNIQUE COMMENT '联系电话',
  email VARCHAR(128) COMMENT '邮箱',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车场运营商';

-- 运营商-停车场关联表(支持多运营商共管)
CREATE TABLE IF NOT EXISTS operator_parking_lots (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  operator_id BIGINT UNSIGNED NOT NULL,
  lot_id BIGINT UNSIGNED NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_op_lot (operator_id, lot_id),
  KEY idx_op_id (operator_id),
  KEY idx_lot_id (lot_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运营商停车场关联表';

-- 停车场主表
CREATE TABLE IF NOT EXISTS parking_lots (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  operator_id BIGINT UNSIGNED COMMENT '主运营商ID',
  name VARCHAR(128) NOT NULL COMMENT '停车场名称',
  address VARCHAR(255) COMMENT '详细地址',
  longitude DECIMAL(10,6) COMMENT '经度',
  latitude DECIMAL(10,6) COMMENT '纬度',
  total_spaces INT NOT NULL DEFAULT 0 COMMENT '总车位数',
  available_spaces INT NOT NULL DEFAULT 0 COMMENT '当前可用车位数',
  enabled TINYINT NOT NULL DEFAULT 1 COMMENT '是否营业: 0-停用, 1-营业',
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
  KEY idx_lot_op (operator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车场主表';

-- ==========================================
-- [暂未使用] 出入口闸机表 - 业务逻辑中未关联使用
-- ==========================================
-- CREATE TABLE IF NOT EXISTS lot_gates (
--   id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
--   lot_id BIGINT UNSIGNED NOT NULL,
--   code VARCHAR(32) NOT NULL COMMENT '闸机编号',
--   name VARCHAR(64) COMMENT '闸机名称(东门入口)',
--   type ENUM('entry','exit') NOT NULL COMMENT '类型: 入口/出口',
--   device_id VARCHAR(64) COMMENT '硬件设备ID',
--   status TINYINT NOT NULL DEFAULT 1 COMMENT '设备状态',
--   created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
--   UNIQUE KEY uk_gate (lot_id, code)
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出入口闸机';

-- 车位表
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
  UNIQUE KEY uk_space (lot_id, code),
  KEY idx_spaces_status (lot_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车位表';

-- ==========================================
-- 3. 计费与优惠模块 (Pricing & Marketing)
-- ==========================================

-- 计费规则主表
CREATE TABLE IF NOT EXISTS pricing_rules (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  lot_id BIGINT UNSIGNED NOT NULL,
  name VARCHAR(64) NOT NULL COMMENT '规则名称',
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

-- 计费规则明细表
CREATE TABLE IF NOT EXISTS pricing_rule_items (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  rule_id BIGINT UNSIGNED NOT NULL,
  day_type ENUM('all','workday','weekend','holiday') NOT NULL DEFAULT 'all' COMMENT '生效日期类型',
  start_hour TIME NOT NULL DEFAULT '00:00:00' COMMENT '生效开始时段',
  end_hour TIME NOT NULL DEFAULT '23:59:59' COMMENT '生效结束时段',
  price_multiplier DECIMAL(3,2) NOT NULL DEFAULT 1.00 COMMENT '价格倍率',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_item_rule (rule_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计费规则明细';

-- 优惠券模板表
CREATE TABLE IF NOT EXISTS coupons (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(64) NOT NULL COMMENT '优惠券名称',
  type ENUM('amount','percent') NOT NULL COMMENT '类型: 满减/折扣',
  value DECIMAL(10,2) NOT NULL COMMENT '减免金额或折扣率',
  min_spend DECIMAL(10,2) DEFAULT 0.00 COMMENT '最低消费门槛',
  start_time DATETIME NOT NULL COMMENT '有效期开始',
  end_time DATETIME NOT NULL COMMENT '有效期结束',
  total_count INT NOT NULL DEFAULT -1 COMMENT '发放总量(-1无限)',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-停用, 1-启用',
  scope ENUM('platform','operator') NOT NULL DEFAULT 'platform' COMMENT '作用域：平台级/运营商级',
  operator_id BIGINT UNSIGNED NULL COMMENT '运营商ID（仅operator级别有效）',
  claimed_count INT NOT NULL DEFAULT 0 COMMENT '已领取数量',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_coupon_scope (scope),
  KEY idx_coupon_operator (operator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券模板';

-- 用户优惠券实例表
CREATE TABLE IF NOT EXISTS user_coupons (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT UNSIGNED NOT NULL,
  coupon_id BIGINT UNSIGNED NOT NULL,
  status ENUM('unused','used','expired') NOT NULL DEFAULT 'unused',
  used_at DATETIME COMMENT '使用时间',
  order_no VARCHAR(64) COMMENT '关联订单号',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_uc_user (user_id, status),
  KEY idx_uc_coupon (coupon_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券实例';


-- ==========================================
-- 4. 订单与预约模块 (Orders & Reservations)
-- ==========================================

-- 预约订单表
CREATE TABLE IF NOT EXISTS reservations (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(64) NOT NULL UNIQUE COMMENT '订单号',
  user_id BIGINT UNSIGNED NOT NULL,
  lot_id BIGINT UNSIGNED NOT NULL,
  space_id BIGINT UNSIGNED COMMENT '指定车位ID(可选)',
  vehicle_plate VARCHAR(16) NOT NULL COMMENT '预约车牌号',
  start_time DATETIME NOT NULL COMMENT '预约开始时间',
  end_time DATETIME NOT NULL COMMENT '预约结束时间',
  status ENUM('PENDING','PAID','active','completed','cancelled','timeout') NOT NULL DEFAULT 'PENDING' COMMENT '状态',
  total_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '订单总金额',
  discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
  pay_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '实付金额',
  pay_channel ENUM('wechat','alipay','balance') COMMENT '支付渠道',
  pay_time DATETIME COMMENT '支付时间',
  cancel_reason VARCHAR(255) COMMENT '取消原因',
  settled TINYINT NOT NULL DEFAULT 0 COMMENT '是否已结算: 0-未结算, 1-已结算',
  settlement_id BIGINT UNSIGNED NULL COMMENT '结算单ID',
  actual_entry_time DATETIME COMMENT '实际入场时间',
  actual_exit_time DATETIME COMMENT '实际出场时间',
  refund_amount DECIMAL(10,2) COMMENT '退款金额(提前离场)',
  surcharge_amount DECIMAL(10,2) COMMENT '补缴金额(超时)',
  final_amount DECIMAL(10,2) COMMENT '最终结算金额',
  version INT NOT NULL DEFAULT 0 COMMENT '乐观锁',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_resv_user (user_id),
  KEY idx_resv_lot_time (lot_id, start_time),
  KEY idx_resv_space (space_id),
  KEY idx_resv_settled (settled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约订单表';

-- 车位占用时间片表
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

-- ==========================================
-- [暂未使用] 车辆出入场记录表 - 前端核销走的是verification接口
-- ==========================================
-- CREATE TABLE IF NOT EXISTS checkins (
--   id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
--   reservation_id BIGINT UNSIGNED COMMENT '关联预约单(可空,临时车)',
--   lot_id BIGINT UNSIGNED NOT NULL,
--   vehicle_plate VARCHAR(16) NOT NULL,
--   entry_gate_id BIGINT UNSIGNED,
--   entry_time DATETIME NOT NULL COMMENT '入场时间',
--   entry_image VARCHAR(255) COMMENT '入场抓拍',
--   exit_gate_id BIGINT UNSIGNED,
--   exit_time DATETIME COMMENT '出场时间',
--   exit_image VARCHAR(255) COMMENT '出场抓拍',
--   parking_fee DECIMAL(10,2) COMMENT '产生停车费',
--   status ENUM('parking','left') NOT NULL DEFAULT 'parking',
--   created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
--   KEY idx_checkin_plate (vehicle_plate),
--   KEY idx_checkin_lot (lot_id, status),
--   KEY idx_checkin_resv (reservation_id)
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆出入场记录';

-- 支付流水表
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
-- 5. 账户与结算模块 (Account & Settlement)
-- ==========================================

-- 平台账户表
CREATE TABLE IF NOT EXISTS platform_account (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  balance DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '平台账户余额',
  frozen_amount DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '冻结金额(待分账)',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台账户表';

-- 运营商账户表
CREATE TABLE IF NOT EXISTS operator_account (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  operator_id BIGINT UNSIGNED NOT NULL UNIQUE COMMENT '运营商ID',
  balance DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '账户余额',
  frozen_amount DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '冻结金额',
  settlement_ratio DECIMAL(3,2) NOT NULL DEFAULT 0.90 COMMENT '分账比例(运营商所得，默认90%)',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_oa_operator (operator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运营商账户表';

-- 账户交易流水表
CREATE TABLE IF NOT EXISTS account_transactions (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  account_type ENUM('platform','operator') NOT NULL COMMENT '账户类型',
  account_id BIGINT UNSIGNED NOT NULL COMMENT '账户ID',
  trans_type VARCHAR(32) NOT NULL COMMENT '交易类型: user_payment/settlement_out/settlement_in/refund',
  amount DECIMAL(10,2) NOT NULL COMMENT '交易金额',
  balance_after DECIMAL(14,2) NOT NULL COMMENT '交易后余额',
  order_no VARCHAR(64) COMMENT '关联订单号',
  settlement_id BIGINT UNSIGNED COMMENT '关联分账记录ID',
  remark VARCHAR(255) COMMENT '备注',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_at_account (account_type, account_id),
  KEY idx_at_order (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账户交易流水表';

-- 结算单表
CREATE TABLE IF NOT EXISTS settlements (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  settlement_no VARCHAR(64) NOT NULL UNIQUE COMMENT '结算单号',
  operator_id BIGINT UNSIGNED NOT NULL COMMENT '运营商ID',
  settle_date DATE NOT NULL COMMENT '结算日期',
  order_count INT NOT NULL DEFAULT 0 COMMENT '订单数量',
  total_amount DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '订单总金额',
  platform_fee DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '平台服务费',
  operator_amount DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '运营商所得',
  status ENUM('pending','completed','failed') NOT NULL DEFAULT 'pending' COMMENT '状态',
  fail_reason VARCHAR(255) COMMENT '失败原因',
  completed_at DATETIME COMMENT '完成时间',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_settle_op_date (operator_id, settle_date),
  KEY idx_settle_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='结算单表';

-- 结算明细表
CREATE TABLE IF NOT EXISTS settlement_items (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  settlement_id BIGINT UNSIGNED NOT NULL COMMENT '结算单ID',
  order_no VARCHAR(64) NOT NULL COMMENT '订单号',
  lot_id BIGINT UNSIGNED COMMENT '停车场ID',
  pay_amount DECIMAL(10,2) NOT NULL COMMENT '支付金额',
  platform_fee DECIMAL(10,2) NOT NULL COMMENT '平台服务费',
  operator_amount DECIMAL(10,2) NOT NULL COMMENT '运营商所得',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_si_settlement (settlement_id),
  KEY idx_si_order (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='结算明细表';

-- ==========================================
-- 6. 辅助功能模块 (Support & Extension)
-- ==========================================

-- ==========================================
-- [暂未使用] 用户车辆表 - 前端未实现车辆管理功能
-- ==========================================
-- CREATE TABLE IF NOT EXISTS user_vehicles (
--   id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
--   user_id BIGINT UNSIGNED NOT NULL,
--   plate_no VARCHAR(16) NOT NULL COMMENT '车牌号',
--   brand VARCHAR(64) COMMENT '品牌',
--   color VARCHAR(32) COMMENT '颜色',
--   is_ev TINYINT NOT NULL DEFAULT 0 COMMENT '是否新能源',
--   is_default TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认车辆',
--   created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
--   UNIQUE KEY uk_user_plate (user_id, plate_no)
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户车辆表';

-- 用户交易流水表
CREATE TABLE IF NOT EXISTS user_transactions (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT UNSIGNED NOT NULL,
  trans_type VARCHAR(32) NOT NULL COMMENT '交易类型: recharge/payment/refund/surcharge',
  amount DECIMAL(10,2) NOT NULL COMMENT '交易金额',
  balance_before DECIMAL(10,2) COMMENT '交易前余额',
  balance_after DECIMAL(10,2) NOT NULL COMMENT '交易后余额',
  order_no VARCHAR(64) COMMENT '关联订单号',
  channel VARCHAR(32) COMMENT '支付渠道: wechat/alipay',
  transaction_id VARCHAR(128) COMMENT '外部交易号',
  remark VARCHAR(255) COMMENT '备注',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_ut_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户交易流水表';

-- ==========================================
-- [暂未使用] 停车场评价表 - 前端未实现评价功能
-- ==========================================
-- CREATE TABLE IF NOT EXISTS lot_reviews (
--   id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
--   lot_id BIGINT UNSIGNED NOT NULL,
--   user_id BIGINT UNSIGNED NOT NULL,
--   order_no VARCHAR(64) COMMENT '关联订单',
--   score TINYINT NOT NULL COMMENT '评分(1-5)',
--   content TEXT COMMENT '评价内容',
--   images JSON COMMENT '评价图片数组',
--   reply TEXT COMMENT '商家回复',
--   is_anonymous TINYINT NOT NULL DEFAULT 0 COMMENT '是否匿名',
--   created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
--   KEY idx_review_lot (lot_id),
--   KEY idx_review_user (user_id)
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车场评价表';

-- ==========================================
-- [暂未使用] 用户收藏表 - 前端未实现收藏功能
-- ==========================================
-- CREATE TABLE IF NOT EXISTS favorite_lots (
--   id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
--   user_id BIGINT UNSIGNED NOT NULL,
--   lot_id BIGINT UNSIGNED NOT NULL,
--   created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
--   UNIQUE KEY uk_fav (user_id, lot_id)
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';

-- ==========================================
-- [暂未使用] 审计日志表 - 系统中没有写入审计日志的逻辑
-- ==========================================
-- CREATE TABLE IF NOT EXISTS audit_logs (
--   id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
--   operator_id BIGINT UNSIGNED COMMENT '操作人ID',
--   operator_type ENUM('user','admin','system') NOT NULL,
--   action VARCHAR(64) NOT NULL COMMENT '动作',
--   target VARCHAR(64) COMMENT '操作对象',
--   ip_address VARCHAR(45) COMMENT 'IP地址',
--   details JSON COMMENT '详情快照',
--   created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
--   KEY idx_audit_op (operator_id, operator_type)
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审计日志表';
