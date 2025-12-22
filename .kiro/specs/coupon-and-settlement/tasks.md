# Implementation Plan: 优惠券业务逻辑与收费分账系统

## Overview

本实现计划将优惠券多级发放、用户领取使用、以及平台统一收款与每日自动分账功能分解为可执行的开发任务。采用增量开发方式，确保每个步骤都能独立验证。

## Tasks

- [x] 1. 数据库表结构扩展
  - [x] 1.1 扩展 coupons 表，增加 scope、operator_id、claimed_count 字段
    - 执行 ALTER TABLE 语句
    - 更新 Coupon 实体类
    - _Requirements: 1.1, 1.2_
  - [x] 1.2 创建平台账户和运营商账户相关表
    - 创建 platform_account 表
    - 创建 operator_account 表
    - 创建 account_transactions 表
    - _Requirements: 4.1, 4.2, 4.3_
  - [x] 1.3 创建分账相关表
    - 创建 settlements 表
    - 创建 settlement_items 表
    - 扩展 reservations 表增加 settled、settlement_id 字段
    - _Requirements: 5.4, 5.5_

- [x] 2. 账户实体与基础服务
  - [x] 2.1 创建账户相关实体类
    - 创建 PlatformAccount、OperatorAccount、AccountTransaction 实体
    - 创建对应的 Mapper 接口
    - _Requirements: 4.1, 4.2_
  - [x] 2.2 创建分账相关实体类
    - 创建 Settlement、SettlementItem 实体
    - 创建对应的 Mapper 接口
    - _Requirements: 5.4_
  - [x] 2.3 创建 DTO/VO 类
    - 创建 UserCouponVO、SettlementQueryRequest、SettlementSummaryVO
    - _Requirements: 3.1, 6.3_

- [x] 3. 优惠券服务增强
  - [x] 3.1 扩展 CouponService 接口和实现
    - 实现 createCoupon 方法（区分平台级和运营商级）
    - 实现权限校验逻辑
    - _Requirements: 1.1, 1.2, 1.3_
  - [x] 3.2 编写优惠券作用域正确性属性测试
    - **Property 1: 优惠券作用域正确性**
    - **Validates: Requirements 1.1, 1.2**
  - [x] 3.3 实现可领取优惠券列表查询
    - 实现 getClaimableCoupons 方法
    - 过滤平台级 + 匹配运营商级优惠券
    - _Requirements: 1.4, 2.1_
  - [x] 3.4 实现可用优惠券列表查询
    - 实现 getApplicableCoupons 方法
    - 校验有效期、最低消费、作用域
    - _Requirements: 3.1, 3.2, 3.3_
  - [x] 3.5 编写可领取优惠券过滤属性测试
    - **Property 3: 可领取优惠券过滤正确性**
    - **Validates: Requirements 1.4, 2.1**

- [x] 4. 用户优惠券服务增强
  - [x] 4.1 增强 claim 方法
    - 增加库存校验（total_count vs claimed_count）
    - 使用 Redis 分布式锁防止超领
    - 原子递增 claimed_count
    - _Requirements: 2.2, 2.3, 2.4, 2.5, 2.6_
  - [x] 4.2 编写优惠券领取幂等性属性测试
    - **Property 4: 优惠券领取幂等性**
    - **Validates: Requirements 2.3, 2.4**
  - [x] 4.3 编写优惠券库存原子性属性测试
    - **Property 5: 优惠券库存原子性**
    - **Validates: Requirements 2.2, 2.6**
  - [x] 4.4 实现优惠券使用方法
    - 实现 useCoupon 方法
    - 校验有效期、最低消费、状态
    - 计算折扣金额
    - 更新 user_coupon 状态
    - _Requirements: 3.2, 3.3, 3.4, 3.5, 3.6, 3.7_
  - [x] 4.5 编写折扣计算正确性属性测试
    - **Property 7: 折扣计算正确性**
    - **Validates: Requirements 3.4, 3.5**
  - [x] 4.6 实现优惠券过期标记方法
    - 实现 markExpiredCoupons 方法
    - _Requirements: 7.1, 7.3_

- [x] 5. Checkpoint - 优惠券功能验证
  - 确保所有优惠券相关测试通过
  - 手动测试优惠券领取和使用流程
  - 如有问题请与用户确认

- [x] 6. 支付服务增强
  - [x] 6.1 创建 AccountService 服务
    - 实现平台账户入账方法
    - 实现交易流水记录方法
    - _Requirements: 4.1, 4.2, 4.3_
  - [x] 6.2 修改 PaymentService 集成账户服务
    - 支付成功后调用平台账户入账
    - 记录交易流水
    - _Requirements: 4.1, 4.4_
  - [x] 6.3 编写支付记录完整性属性测试
    - **Property 9: 支付记录完整性**
    - **Validates: Requirements 4.1, 4.2, 4.3, 4.4**

- [x] 7. 分账服务实现
  - [x] 7.1 创建 SettlementService 接口和实现
    - 实现 executeDailySettlement 方法
    - 查询待分账订单（status=completed, settled=0）
    - 按运营商分组计算分账金额
    - 创建分账记录和明细
    - _Requirements: 5.2, 5.3, 5.4, 5.7_
  - [x] 7.2 编写分账计算正确性属性测试
    - **Property 10: 分账计算正确性**
    - **Validates: Requirements 5.2, 5.3**
  - [x] 7.3 实现分账执行逻辑
    - 从平台账户扣款
    - 向运营商账户入账
    - 更新分账状态
    - 更新订单 settled 标记
    - _Requirements: 5.5, 5.6_
  - [x] 7.4 编写分账幂等性属性测试
    - **Property 11: 分账幂等性**
    - **Validates: Requirements 5.7**
  - [x] 7.5 实现分账查询方法
    - 实现 querySettlements（管理员）
    - 实现 queryOperatorSettlements（运营商）
    - 实现 getSettlementSummary
    - _Requirements: 6.1, 6.2, 6.3_
  - [x] 7.6 编写分账权限隔离属性测试
    - **Property 12: 分账权限隔离**
    - **Validates: Requirements 6.2**

- [x] 8. 定时任务实现
  - [x] 8.1 创建分账定时任务
    - 创建 SettlementTask 类
    - 配置每日 00:30 执行
    - 调用 SettlementService.executeDailySettlement
    - _Requirements: 5.1_
  - [x] 8.2 创建优惠券过期定时任务
    - 创建 CouponExpireTask 类
    - 配置每小时执行一次
    - 调用 UserCouponService.markExpiredCoupons
    - _Requirements: 7.1_
  - [x] 8.3 编写过期优惠券标记属性测试
    - **Property 13: 过期优惠券标记正确性**
    - **Validates: Requirements 7.1, 7.3**

- [x] 9. Checkpoint - 分账功能验证
  - 确保所有分账相关测试通过
  - 手动触发分账任务验证
  - 如有问题请与用户确认

- [x] 10. API 接口实现
  - [x] 10.1 扩展 CouponController
    - 增加创建优惠券接口（区分角色）
    - 增加可领取优惠券列表接口
    - _Requirements: 1.1, 1.2, 2.1_
  - [x] 10.2 扩展 UserCouponController
    - 增加可用优惠券列表接口（传入 lotId 和 orderAmount）
    - 优化我的优惠券接口返回 VO
    - _Requirements: 3.1_
  - [x] 10.3 创建 SettlementController
    - 实现分账记录分页查询接口
    - 实现分账汇总查询接口
    - 添加权限控制（管理员/运营商）
    - _Requirements: 6.1, 6.2, 6.3_

- [x] 11. 运营商账户初始化
  - [x] 11.1 创建运营商账户初始化逻辑
    - 新增运营商时自动创建 operator_account 记录
    - 为现有运营商补充账户记录
    - _Requirements: 5.5_

- [x] 12. Final Checkpoint - 完整功能验证
  - 确保所有测试通过
  - 验证完整业务流程：创建优惠券 → 用户领取 → 下单使用 → 支付 → 分账
  - 如有问题请与用户确认

## Notes

- All tasks are required for complete implementation
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties
- Unit tests validate specific examples and edge cases
- 建议先完成核心功能（1-6），再实现分账功能（7-9），最后完善 API（10-12）

