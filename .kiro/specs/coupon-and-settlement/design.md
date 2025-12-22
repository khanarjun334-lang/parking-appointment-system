# Design Document: 优惠券业务逻辑与收费分账系统

## Overview

本设计文档描述了智能停车预约系统中优惠券多级发放、用户领取使用、以及平台统一收款与每日自动分账的技术实现方案。

系统需要支持：
1. 平台级优惠券（全平台通用）和运营商级优惠券（仅限特定停车场）
2. 用户端优惠券的浏览、领取、使用完整流程
3. 所有支付资金先进入平台账户，每日凌晨自动分账到运营商

## Architecture

```mermaid
flowchart TB
    subgraph Frontend["前端应用"]
        WX[微信小程序]
        VUE[Vue管理后台]
    end

    subgraph API["API层"]
        CC[CouponController]
        UCC[UserCouponController]
        SC[SettlementController]
    end

    subgraph Service["服务层"]
        CS[CouponService]
        UCS[UserCouponService]
        PS[PaymentService]
        SS[SettlementService]
    end

    subgraph Task["定时任务"]
        ST[SettlementTask]
        CT[CouponExpireTask]
    end

    subgraph Data["数据层"]
        DB[(MySQL)]
        Redis[(Redis)]
    end

    WX --> CC
    WX --> UCC
    VUE --> CC
    VUE --> SC

    CC --> CS
    UCC --> UCS
    SC --> SS

    CS --> DB
    UCS --> DB
    UCS --> Redis
    PS --> DB
    SS --> DB

    ST --> SS
    CT --> UCS
```

## Components and Interfaces

### 1. 优惠券实体扩展 (Coupon Entity)

需要扩展现有的 `coupons` 表，增加作用域相关字段：

```sql
ALTER TABLE coupons ADD COLUMN scope ENUM('platform', 'operator') NOT NULL DEFAULT 'platform' COMMENT '作用域：平台级/运营商级';
ALTER TABLE coupons ADD COLUMN operator_id BIGINT UNSIGNED NULL COMMENT '运营商ID（仅operator级别有效）';
ALTER TABLE coupons ADD COLUMN claimed_count INT NOT NULL DEFAULT 0 COMMENT '已领取数量';
```

### 2. 平台账户与分账相关表

```sql
-- 平台账户表
CREATE TABLE IF NOT EXISTS platform_account (
    id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '平台账户余额',
    frozen_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '冻结金额（待分账）',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台账户表';

-- 运营商账户表
CREATE TABLE IF NOT EXISTS operator_account (
    id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    operator_id BIGINT UNSIGNED NOT NULL UNIQUE COMMENT '运营商ID',
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '账户余额',
    frozen_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '冻结金额',
    settlement_ratio DECIMAL(4,2) NOT NULL DEFAULT 0.90 COMMENT '分账比例（运营商所得）',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_operator (operator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运营商账户表';

-- 交易流水表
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
    KEY idx_settlement (settlement_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账户交易流水表';

-- 分账记录表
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
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分账记录表';

-- 分账明细表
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
    KEY idx_order (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分账明细表';

-- 预约订单表增加分账状态字段
ALTER TABLE reservations ADD COLUMN settled TINYINT NOT NULL DEFAULT 0 COMMENT '是否已分账：0-未分账，1-已分账';
ALTER TABLE reservations ADD COLUMN settlement_id BIGINT UNSIGNED COMMENT '关联分账记录ID';
```

### 3. Service Interfaces

#### CouponService 扩展

```java
public interface CouponService extends IService<Coupon> {
    // 创建优惠券（区分平台级和运营商级）
    Coupon createCoupon(Long operatorId, Coupon coupon);
    
    // 获取用户可领取的优惠券列表
    List<Coupon> getClaimableCoupons(Long userId, Long lotId);
    
    // 获取用户可用于指定停车场的优惠券
    List<UserCouponVO> getApplicableCoupons(Long userId, Long lotId, BigDecimal orderAmount);
}
```

#### UserCouponService 扩展

```java
public interface UserCouponService extends IService<UserCoupon> {
    // 领取优惠券（带库存校验）
    UserCoupon claim(Long userId, Long couponId);
    
    // 获取用户优惠券列表
    List<UserCouponVO> my(Long userId);
    
    // 使用优惠券（在下单时调用）
    BigDecimal useCoupon(Long userId, Long userCouponId, BigDecimal orderAmount, String orderNo);
    
    // 标记过期优惠券
    int markExpiredCoupons();
}
```

#### SettlementService

```java
public interface SettlementService {
    // 执行每日分账
    void executeDailySettlement(LocalDate settleDate);
    
    // 查询分账记录（管理员）
    IPage<Settlement> querySettlements(SettlementQueryRequest req);
    
    // 查询分账记录（运营商）
    IPage<Settlement> queryOperatorSettlements(Long operatorId, SettlementQueryRequest req);
    
    // 获取分账汇总
    SettlementSummaryVO getSettlementSummary(Long operatorId, LocalDate startDate, LocalDate endDate);
}
```

## Data Models

### DTO/VO 定义

```java
// 用户优惠券视图对象
@Data
public class UserCouponVO {
    private Long id;              // user_coupon.id
    private Long couponId;        // 优惠券模板ID
    private String name;          // 优惠券名称
    private String type;          // amount/percent
    private BigDecimal value;     // 面值/折扣率
    private BigDecimal minSpend;  // 最低消费
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;        // unused/used/expired
    private String scope;         // platform/operator
    private Long operatorId;      // 运营商ID（operator级别）
    private String operatorName;  // 运营商名称
    private Boolean applicable;   // 是否可用于当前订单
    private String notApplicableReason; // 不可用原因
}

// 分账查询请求
@Data
public class SettlementQueryRequest {
    private Long operatorId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private Integer current = 1;
    private Integer size = 10;
}

// 分账汇总视图
@Data
public class SettlementSummaryVO {
    private BigDecimal totalAmount;      // 总金额
    private BigDecimal totalPlatformFee; // 平台服务费总计
    private BigDecimal totalOperatorAmount; // 运营商所得总计
    private Integer orderCount;          // 订单总数
    private Integer settlementCount;     // 分账记录数
}
```

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: 优惠券作用域正确性

*For any* coupon created by a Platform_Admin, the scope field should be 'platform' and operator_id should be NULL; *For any* coupon created by an Operator, the scope field should be 'operator' and operator_id should equal the creator's operator_id.

**Validates: Requirements 1.1, 1.2**

### Property 2: 运营商优惠券权限隔离

*For any* Operator attempting to create a coupon, if the operator_id in the request does not match their own operator_id, the system should reject the request.

**Validates: Requirements 1.3**

### Property 3: 可领取优惠券过滤正确性

*For any* parking lot and user, the list of claimable coupons should include all platform-level coupons plus operator-level coupons where the operator owns the parking lot.

**Validates: Requirements 1.4, 2.1**

### Property 4: 优惠券领取幂等性

*For any* user and coupon, attempting to claim the same coupon twice should result in exactly one user_coupon record, with the second attempt being rejected.

**Validates: Requirements 2.3, 2.4**

### Property 5: 优惠券库存原子性

*For any* coupon with total_count > 0, the claimed_count should never exceed total_count, even under concurrent claiming attempts.

**Validates: Requirements 2.2, 2.6**

### Property 6: 优惠券使用条件校验

*For any* coupon usage attempt, if the current time is outside [start_time, end_time] OR the order amount is less than min_spend, the usage should be rejected.

**Validates: Requirements 3.2, 3.3**

### Property 7: 折扣计算正确性

*For any* coupon of type 'amount', the discount should equal min(coupon.value, orderAmount); *For any* coupon of type 'percent', the discount should equal orderAmount * (1 - coupon.value/100).

**Validates: Requirements 3.4, 3.5**

### Property 8: 优惠券使用唯一性

*For any* user_coupon record, once status is set to 'used', any subsequent usage attempt should be rejected.

**Validates: Requirements 3.6, 3.7**

### Property 9: 支付记录完整性

*For any* successful payment, there should exist exactly one account_transaction record with type 'user_payment', and the platform_account balance should increase by the pay_amount.

**Validates: Requirements 4.1, 4.2, 4.3, 4.4**

### Property 10: 分账计算正确性

*For any* settlement, the operator_amount should equal total_amount * settlement_ratio, and platform_fee should equal total_amount * (1 - settlement_ratio).

**Validates: Requirements 5.2, 5.3**

### Property 11: 分账幂等性

*For any* completed order, it should be included in exactly one settlement record (settled = 1 and settlement_id is set).

**Validates: Requirements 5.7**

### Property 12: 分账权限隔离

*For any* Operator querying settlements, the result should only contain records where operator_id matches their own.

**Validates: Requirements 6.2**

### Property 13: 过期优惠券标记正确性

*For any* user_coupon where the associated coupon's end_time < now AND status = 'unused', after the expiration task runs, the status should be 'expired'.

**Validates: Requirements 7.1, 7.3**

## Error Handling

### 优惠券相关错误

| 错误码 | 错误信息 | 触发条件 |
|--------|----------|----------|
| COUPON_NOT_FOUND | 优惠券不存在 | couponId 无效 |
| COUPON_NOT_STARTED | 优惠券未开始 | now < startTime |
| COUPON_EXPIRED | 优惠券已过期 | now > endTime |
| COUPON_ALREADY_CLAIMED | 已领取过该优惠券 | 重复领取 |
| COUPON_QUOTA_EXHAUSTED | 优惠券已领完 | claimed_count >= total_count |
| COUPON_NOT_APPLICABLE | 优惠券不适用于该停车场 | scope/operator 不匹配 |
| COUPON_MIN_SPEND_NOT_MET | 不满足最低消费 | orderAmount < minSpend |
| COUPON_ALREADY_USED | 优惠券已使用 | status != 'unused' |

### 分账相关错误

| 错误码 | 错误信息 | 触发条件 |
|--------|----------|----------|
| SETTLEMENT_NOT_FOUND | 分账记录不存在 | settlementId 无效 |
| SETTLEMENT_ALREADY_COMPLETED | 分账已完成 | 重复处理 |
| OPERATOR_ACCOUNT_NOT_FOUND | 运营商账户不存在 | 运营商未初始化账户 |
| INSUFFICIENT_PLATFORM_BALANCE | 平台账户余额不足 | 异常情况 |

## Testing Strategy

### 单元测试

1. **CouponService 测试**
   - 测试平台级优惠券创建
   - 测试运营商级优惠券创建
   - 测试权限校验（运营商只能创建自己的优惠券）
   - 测试可领取优惠券过滤逻辑

2. **UserCouponService 测试**
   - 测试领取成功场景
   - 测试重复领取拒绝
   - 测试库存不足拒绝
   - 测试过期优惠券标记

3. **SettlementService 测试**
   - 测试分账计算逻辑
   - 测试分账记录创建
   - 测试分账状态流转

### 属性测试 (Property-Based Testing)

使用 JUnit 5 + jqwik 进行属性测试，每个属性测试至少运行 100 次迭代。

```java
// 示例：折扣计算正确性测试
@Property(tries = 100)
void discountCalculationProperty(
    @ForAll @BigRange(min = "0.01", max = "1000.00") BigDecimal orderAmount,
    @ForAll @BigRange(min = "0.01", max = "100.00") BigDecimal couponValue,
    @ForAll("couponType") String type
) {
    // Feature: coupon-and-settlement, Property 7: 折扣计算正确性
    BigDecimal discount = couponService.calculateDiscount(type, couponValue, orderAmount);
    
    if ("amount".equals(type)) {
        assertThat(discount).isEqualTo(couponValue.min(orderAmount));
    } else {
        BigDecimal expected = orderAmount.multiply(
            BigDecimal.ONE.subtract(couponValue.divide(BigDecimal.valueOf(100)))
        );
        assertThat(discount).isCloseTo(expected, within(BigDecimal.valueOf(0.01)));
    }
}
```

### 集成测试

1. 完整的优惠券领取→使用→订单支付流程
2. 每日分账定时任务执行
3. 并发领取优惠券场景

