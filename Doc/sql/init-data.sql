-- ============================================
-- 停车预约系统 - 数据初始化脚本
-- 文件: init-data.sql
-- 说明: 包含角色、权限、测试用户等初始化数据
-- 使用: 执行 schema.sql 后执行此脚本
-- ============================================

USE parking_db;

-- ==========================================
-- 1. 角色初始化
-- ==========================================

INSERT INTO roles (code, name, description) VALUES
('admin',    '超级管理员',   '系统最高权限，可管理所有功能'),
('operator', '运营商管理员', '管理自己旗下停车场、订单、核销、结算'),
('user',     '普通用户',     'C端用户，预约停车、支付等');

-- ==========================================
-- 2. 权限初始化 (基于接口路径，按模块分组)
-- ==========================================

-- ========== 用户管理 ==========
INSERT INTO permissions (code, name, description, module) VALUES
('/users',                                  '用户列表',       '查询用户列表',             '用户管理'),
('/users/page',                             '用户分页',       '分页查询用户',             '用户管理'),
('/users/{userId}/roles/{roleId}',          '分配角色',       '为用户分配角色',           '用户管理'),
('/users/{userId}/operator/{operatorId}',   '绑定运营商',     '将用户绑定到运营商',       '用户管理');

-- ========== 权限管理 ==========
INSERT INTO permissions (code, name, description, module) VALUES
('/roles',              '角色列表',       '查询角色列表',             '权限管理'),
('/roles/page',         '角色分页',       '分页查询角色',             '权限管理'),
('/permissions',        '权限列表',       '查询权限列表',             '权限管理'),
('/permissions/page',   '权限分页',       '分页查询权限',             '权限管理'),
('/role-permissions',   '角色权限',       '角色权限绑定',             '权限管理'),
('/user-roles',         '用户角色',       '用户角色绑定',             '权限管理');

-- ========== 运营商管理 ==========
INSERT INTO permissions (code, name, description, module) VALUES
('/operators',          '运营商列表',     '查询运营商列表',           '运营商管理'),
('/operators/page',     '运营商分页',     '分页查询运营商',           '运营商管理'),
('/operator-dashboard', '运营商仪表盘',   '运营商数据统计',           '运营商管理');

-- ========== 停车场管理 ==========
INSERT INTO permissions (code, name, description, module) VALUES
('/parking-lots',       '停车场管理',     '停车场增删改查',           '停车场管理'),
('/parking-lots/page',  '停车场分页',     '分页查询停车场',           '停车场管理'),
('/parking-lots/list',  '停车场列表',     '查询停车场列表',           '停车场管理'),
('/parking-lots/nearby','附近停车场',     '查询附近停车场',           '停车场管理'),
('/parking-spaces',     '车位管理',       '车位增删改查',             '停车场管理'),
('/parking-spaces/page','车位分页',       '分页查询车位',             '停车场管理');
-- [暂未使用] 闸机相关权限 - 业务逻辑中未关联使用
-- ('/lot-gates',          '闸机管理',       '闸机增删改查',             '停车场管理'),
-- ('/lot-gates/page',     '闸机分页',       '分页查询闸机',             '停车场管理');

-- ========== 计费规则 ==========
INSERT INTO permissions (code, name, description, module) VALUES
('/pricing-rules',      '计费规则',       '计费规则增删改查',         '计费规则'),
('/pricing-rules/page', '计费规则分页',   '分页查询计费规则',         '计费规则'),
('/pricing-rule-items', '计费明细',       '计费规则明细管理',         '计费规则');

-- ========== 订单管理 ==========
INSERT INTO permissions (code, name, description, module) VALUES
('/reservations',             '预约管理',       '预约订单管理',             '订单管理'),
('/reservations/page',        '预约分页',       '分页查询预约',             '订单管理'),
('/reservations/place-order', '创建预约',       '用户创建预约',             '订单管理'),
('/reservations/my',          '我的预约',       '查询我的预约',             '订单管理'),
('/reservations/cleanup-expired', '清理超时',   '清理超时订单',             '订单管理');

-- ========== 核销管理 ==========
INSERT INTO permissions (code, name, description, module) VALUES
-- [暂未使用] checkins相关权限 - 前端核销走的是verification接口
-- ('/checkins',           '核销记录',       '出入场记录管理',           '核销管理'),
-- ('/checkins/page',      '核销分页',       '分页查询核销记录',         '核销管理'),
('/verification',       '核销操作',       '入场/出场核销',            '核销管理');

-- ========== 支付管理 ==========
INSERT INTO permissions (code, name, description, module) VALUES
('/payments',           '支付记录',       '支付记录查询',             '支付管理'),
('/payments/page',      '支付分页',       '分页查询支付记录',         '支付管理'),
('/account',            '账户操作',       '用户账户充值余额',         '支付管理');

-- ========== 优惠券管理 ==========
INSERT INTO permissions (code, name, description, module) VALUES
('/coupons',            '优惠券管理',     '优惠券增删改查',           '优惠券管理'),
('/coupons/page',       '优惠券分页',     '分页查询优惠券',           '优惠券管理'),
('/user-coupons',       '用户优惠券',     '用户优惠券管理',           '优惠券管理'),
('/user-coupons/my',    '我的优惠券',     '查询我的优惠券',           '优惠券管理');

-- ========== 财务结算 ==========
INSERT INTO permissions (code, name, description, module) VALUES
('/settlements',        '结算管理',       '结算单查询确认',           '财务结算'),
('/settlements/page',   '结算分页',       '分页查询结算单',           '财务结算'),
('/settlements/summary','结算汇总',       '结算数据统计',             '财务结算');

-- ========== 系统管理 ==========
INSERT INTO permissions (code, name, description, module) VALUES
-- [暂未使用] 审计日志权限 - 系统中没有写入审计日志的逻辑
-- ('/audit-logs',         '审计日志',       '系统审计日志',             '系统管理'),
-- ('/audit-logs/page',    '审计日志分页',   '分页查询审计日志',         '系统管理'),
('/files',              '文件上传',       '文件上传下载',             '系统管理');

-- ========== [暂未使用] 以下权限对应的功能模块前端暂未实现 ==========
-- INSERT INTO permissions (code, name, description, module) VALUES
-- ('/lot-reviews',        '评价管理',       '停车场评价(暂未使用)',     '暂未使用'),
-- ('/lot-reviews/page',   '评价分页',       '分页查询评价(暂未使用)',   '暂未使用'),
-- ('/favorite-lots',      '收藏管理',       '用户收藏(暂未使用)',       '暂未使用'),
-- ('/user-vehicles',      '车辆管理',       '用户车辆(暂未使用)',       '暂未使用');


-- ==========================================
-- 3. 角色权限分配
-- ==========================================

-- admin 角色拥有所有权限（除了"暂未使用"模块）
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.code = 'admin' AND p.module != '暂未使用';

-- operator 角色权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.code = 'operator' AND p.module IN (
  '停车场管理', '计费规则', '订单管理', '核销管理', 
  '优惠券管理', '财务结算', '运营商管理'
);

-- user 角色权限 (C端用户基础功能)
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.code = 'user' AND p.code IN (
  '/parking-lots/nearby',
  '/parking-lots/list',
  '/reservations/place-order',
  '/reservations/my',
  '/user-coupons/my',
  '/account',
  '/files'
);

-- ==========================================
-- 4. 测试用户初始化
-- ==========================================

-- 管理员账号 (密码: admin123，BCrypt加密)
-- 注意: 实际部署时请修改密码
INSERT INTO users (username, password, mobile, nickname, balance, score, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '19900000001', '系统管理员', 0, 100, 1);

-- 运营商管理员账号
INSERT INTO users (username, password, mobile, nickname, balance, score, status) VALUES
('wanda_admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '19900000002', '万达运营管理员', 0, 100, 1),
('heju_admin',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '19900000003', '和居运营管理员', 0, 100, 1);

-- 普通用户账号
INSERT INTO users (username, password, openid, mobile, nickname, avatar_url, balance, score, status) VALUES
('driver1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'o_test001', '17700000001', '测试用户1', NULL, 100.00, 100, 1),
('driver2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'o_test002', '17700000002', '测试用户2', NULL, 50.00, 95, 1),
('driver3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'o_test003', '17700000003', '测试用户3', NULL, 0.00, 80, 1);

-- 分配角色
INSERT INTO user_roles (user_id, role_id) 
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'admin' AND r.code = 'admin';

INSERT INTO user_roles (user_id, role_id) 
SELECT u.id, r.id FROM users u, roles r WHERE u.username IN ('wanda_admin', 'heju_admin') AND r.code = 'operator';

INSERT INTO user_roles (user_id, role_id) 
SELECT u.id, r.id FROM users u, roles r WHERE u.username LIKE 'driver%' AND r.code = 'user';

-- ==========================================
-- 5. 运营商初始化
-- ==========================================

INSERT INTO operators (name, contact_name, mobile, email, status) VALUES
('北海万达广场物业管理有限公司', '张经理', '13900000001', 'wanda@example.com', 1),
('北海和居地产物业服务有限公司', '刘总监', '13900000002', 'heju@example.com', 1),
('北海银滩旅游区管理委员会',     '王主任', '13900000003', 'yintan@example.com', 1),
('北海市城市停车管理有限公司',   '陈主管', '13900000004', 'parking@example.com', 1);

-- 绑定运营商管理员到运营商
UPDATE users SET operator_id = (SELECT id FROM operators WHERE name LIKE '%万达%' LIMIT 1) WHERE username = 'wanda_admin';
UPDATE users SET operator_id = (SELECT id FROM operators WHERE name LIKE '%和居%' LIMIT 1) WHERE username = 'heju_admin';

-- 初始化运营商账户
INSERT INTO operator_account (operator_id, balance, frozen_amount, settlement_ratio)
SELECT id, 0.00, 0.00, 0.90 FROM operators;

-- ==========================================
-- 6. 停车场示例数据
-- ==========================================

INSERT INTO parking_lots (
  operator_id, name, address, longitude, latitude, total_spaces, available_spaces,
  enabled, biz_hours, rating, review_count, tags, price_desc, image_url
) VALUES
((SELECT id FROM operators WHERE name LIKE '%万达%'), 
 '北海万达广场地下停车场', '广西北海市海城区茶亭路北海万达广场B1-B3', 
 109.118225, 21.481356, 1100, 156, 1, '07:00-23:30', 4.7, 1008, 
 '["室内","充电桩","24小时保安","洗车"]', '首小时6元，之后5元/小时，封顶50元', NULL),

((SELECT id FROM operators WHERE name LIKE '%和居%'), 
 '和居·一号商业广场停车场', '广西北海市海城区云南路与四川路交汇处', 
 109.111890, 21.486720, 680, 89, 1, '00:00-24:00', 4.5, 632, 
 '["室内","充电桩","大型商场"]', '8元/小时，封顶60元', NULL),

((SELECT id FROM operators WHERE name LIKE '%银滩%'), 
 '北海银滩国家旅游度假区停车场', '广西北海市银海区银滩大道银滩公园东门', 
 109.556800, 21.410150, 2000, 678, 1, '06:00-22:00', 4.3, 1890, 
 '["室外","超大","海景","旅游大巴"]', '旅游旺季10元/小时，淡季首2小时免费', NULL),

((SELECT id FROM operators WHERE name LIKE '%万达%'), 
 '北海老街旅游区停车场', '广西北海市海城区中山路与珠海路交汇处', 
 109.113500, 21.478900, 350, 23, 1, '07:00-23:00', 4.4, 456, 
 '["室外","老街","步行街"]', '6元/小时，无封顶', NULL),

((SELECT id FROM operators WHERE name LIKE '%和居%'), 
 '北部湾广场地下停车场', '广西北海市海城区北京路北部湾广场地下一层', 
 109.121560, 21.482340, 520, 198, 1, '07:30-22:30', 4.6, 312, 
 '["室内","商场","电影院"]', '首小时免费，之后6元/小时', NULL);

-- 运营商-停车场关联
INSERT INTO operator_parking_lots (operator_id, lot_id)
SELECT operator_id, id FROM parking_lots WHERE operator_id IS NOT NULL;

-- ==========================================
-- 7. 计费规则示例数据
-- ==========================================

-- 万达广场计费规则
INSERT INTO pricing_rules (lot_id, name, priority, rule_type, base_price, base_minutes, unit_price, unit_minutes, daily_cap, is_default) 
SELECT id, '平日标准计费', 10, 'hourly', 6.00, 60, 5.00, 60, 50.00, 1 
FROM parking_lots WHERE name LIKE '%万达广场%' LIMIT 1;

INSERT INTO pricing_rules (lot_id, name, priority, rule_type, base_price, base_minutes, unit_price, unit_minutes, daily_cap, is_default) 
SELECT id, '周末及节假日计费', 20, 'hourly', 8.00, 60, 6.00, 60, 60.00, 0 
FROM parking_lots WHERE name LIKE '%万达广场%' LIMIT 1;

-- 银滩停车场计费规则
INSERT INTO pricing_rules (lot_id, name, priority, rule_type, base_price, base_minutes, unit_price, unit_minutes, daily_cap, is_default) 
SELECT id, '淡季计费', 5, 'hourly', 0.00, 120, 5.00, 60, 30.00, 0 
FROM parking_lots WHERE name LIKE '%银滩%' LIMIT 1;

INSERT INTO pricing_rules (lot_id, name, priority, rule_type, base_price, base_minutes, unit_price, unit_minutes, daily_cap, is_default) 
SELECT id, '旺季计费', 50, 'hourly', 10.00, 60, 8.00, 60, 80.00, 1 
FROM parking_lots WHERE name LIKE '%银滩%' LIMIT 1;

-- ==========================================
-- 8. 优惠券示例数据
-- ==========================================

INSERT INTO coupons (name, type, value, min_spend, start_time, end_time, total_count, status, scope, operator_id, claimed_count) VALUES
('新用户5元无门槛券', 'amount', 5.00, 0.00, '2025-01-01 00:00:00', '2025-12-31 23:59:59', 10000, 1, 'platform', NULL, 0),
('满30减8元券', 'amount', 8.00, 30.00, '2025-01-01 00:00:00', '2025-12-31 23:59:59', 5000, 1, 'platform', NULL, 0),
('9折优惠券', 'percent', 0.90, 20.00, '2025-01-01 00:00:00', '2025-12-31 23:59:59', -1, 1, 'platform', NULL, 0);

-- ==========================================
-- 9. 平台账户初始化
-- ==========================================

INSERT INTO platform_account (balance, frozen_amount) VALUES
(0.00, 0.00);

-- ==========================================
-- 10. 车位示例数据 (万达广场)
-- ==========================================

INSERT INTO parking_spaces (lot_id, code, zone, floor, status, type, has_charger)
SELECT id, 'A-001', 'A区', 'B1', 'available', 'vip', 1 FROM parking_lots WHERE name LIKE '%万达广场%' LIMIT 1;

INSERT INTO parking_spaces (lot_id, code, zone, floor, status, type, has_charger)
SELECT id, 'A-002', 'A区', 'B1', 'available', 'normal', 0 FROM parking_lots WHERE name LIKE '%万达广场%' LIMIT 1;

INSERT INTO parking_spaces (lot_id, code, zone, floor, status, type, has_charger)
SELECT id, 'B-001', 'B区', 'B2', 'available', 'ev', 1 FROM parking_lots WHERE name LIKE '%万达广场%' LIMIT 1;

INSERT INTO parking_spaces (lot_id, code, zone, floor, status, type, has_charger)
SELECT id, 'C-001', 'C区', 'B3', 'available', 'disabled', 0 FROM parking_lots WHERE name LIKE '%万达广场%' LIMIT 1;

-- ==========================================
-- [暂未使用] 11. 闸机示例数据 - 业务逻辑中未关联使用
-- ==========================================

-- INSERT INTO lot_gates (lot_id, code, name, type, device_id, status)
-- SELECT id, 'A01', 'A区入口', 'entry', 'DEV-ENT-001', 1 FROM parking_lots WHERE name LIKE '%万达广场%' LIMIT 1;

-- INSERT INTO lot_gates (lot_id, code, name, type, device_id, status)
-- SELECT id, 'A02', 'A区出口', 'exit', 'DEV-EXT-001', 1 FROM parking_lots WHERE name LIKE '%万达广场%' LIMIT 1;
