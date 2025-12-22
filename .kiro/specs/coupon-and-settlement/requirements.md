# Requirements Document

## Introduction

本需求文档定义了智能停车预约系统中优惠券业务逻辑和收费分账功能的完整需求。主要包括：
1. 优惠券的多级发放机制（平台级 vs 运营商级）
2. 用户端优惠券领取与使用流程
3. 平台统一收款与每日自动分账机制

## Glossary

- **Platform_Admin**: 系统管理员，拥有平台最高权限，可发放全平台通用优惠券
- **Operator**: 停车场运营商，管理自己旗下的停车场，可发放仅限自己停车场使用的优惠券
- **User**: C端用户（车主），可领取和使用优惠券
- **Platform_Coupon**: 平台级优惠券，由系统管理员发放，所有停车场均可使用
- **Operator_Coupon**: 运营商级优惠券，由运营商发放，仅限该运营商旗下停车场使用
- **Platform_Account**: 平台账户，所有用户支付的资金首先进入此账户
- **Operator_Account**: 运营商账户，用于接收分账资金
- **Settlement**: 分账/结算，将平台账户资金按规则分配到运营商账户的过程
- **Settlement_Ratio**: 分账比例，平台与运营商之间的收入分成比例

## Requirements

### Requirement 1: 优惠券多级发放

**User Story:** As a Platform_Admin or Operator, I want to create and distribute coupons with appropriate scope restrictions, so that promotional activities can be managed at different levels.

#### Acceptance Criteria

1. WHEN a Platform_Admin creates a coupon, THE Coupon_Service SHALL mark it as platform-level (lot_id = NULL or scope = 'platform')
2. WHEN an Operator creates a coupon, THE Coupon_Service SHALL associate it with the operator's parking lots only (scope = 'operator', operator_id = current operator)
3. THE Coupon_Service SHALL validate that Operators can only create coupons for their own parking lots
4. WHEN displaying available coupons to a User, THE Coupon_Service SHALL show both platform-level coupons and operator-level coupons applicable to the selected parking lot

### Requirement 2: 用户领取优惠券

**User Story:** As a User, I want to browse and claim available coupons, so that I can save money on parking fees.

#### Acceptance Criteria

1. WHEN a User requests the coupon list, THE Coupon_Service SHALL return all claimable coupons (platform-level + operator-level for lots the user has used or favorited)
2. WHEN a User claims a coupon, THE Coupon_Service SHALL check if the coupon has remaining quota (total_count > claimed_count OR total_count = -1)
3. WHEN a User claims a coupon, THE Coupon_Service SHALL check if the user has already claimed this coupon
4. IF a User has already claimed the same coupon, THEN THE Coupon_Service SHALL reject the claim and return an error message
5. WHEN a coupon is successfully claimed, THE Coupon_Service SHALL create a user_coupon record with status 'unused'
6. WHEN a coupon is successfully claimed, THE Coupon_Service SHALL increment the coupon's claimed_count atomically

### Requirement 3: 用户使用优惠券

**User Story:** As a User, I want to apply coupons when paying for parking, so that I can get discounts on my parking fees.

#### Acceptance Criteria

1. WHEN a User creates a reservation for a parking lot, THE Coupon_Service SHALL return applicable unused coupons (platform-level OR operator-level matching the lot's operator)
2. WHEN a User selects a coupon for payment, THE Coupon_Service SHALL validate the coupon is within validity period (start_time <= now <= end_time)
3. WHEN a User selects a coupon for payment, THE Coupon_Service SHALL validate the order amount meets minimum spend requirement (total_amount >= min_spend)
4. IF the coupon type is 'amount', THEN THE Payment_Service SHALL subtract the coupon value from the total amount
5. IF the coupon type is 'percent', THEN THE Payment_Service SHALL apply the percentage discount to the total amount
6. WHEN a coupon is successfully used, THE Coupon_Service SHALL update user_coupon status to 'used', record used_at timestamp and order_no
7. THE Coupon_Service SHALL ensure a coupon can only be used once per user_coupon record

### Requirement 4: 平台统一收款

**User Story:** As a Platform_Admin, I want all user payments to be collected into the platform account first, so that financial management and settlement can be centralized.

#### Acceptance Criteria

1. WHEN a User completes payment for a reservation, THE Payment_Service SHALL record the full pay_amount to the platform account
2. THE Payment_Service SHALL create a transaction record with type 'user_payment', linking to the reservation order_no
3. THE Payment_Service SHALL record the associated lot_id and operator_id for later settlement calculation
4. WHEN payment is successful, THE Payment_Service SHALL update the reservation status to 'PAID'

### Requirement 5: 每日自动分账

**User Story:** As an Operator, I want to receive my share of parking revenue automatically each day, so that I don't need to manually request settlements.

#### Acceptance Criteria

1. THE Settlement_Service SHALL execute daily at 00:30 (configurable) to process previous day's completed orders
2. WHEN processing settlement, THE Settlement_Service SHALL calculate each operator's share based on their completed orders
3. THE Settlement_Service SHALL apply the configured settlement ratio (e.g., platform 10%, operator 90%)
4. WHEN settlement is calculated, THE Settlement_Service SHALL create settlement records for each operator with status 'pending'
5. THE Settlement_Service SHALL transfer funds from platform account to operator accounts and update settlement status to 'completed'
6. IF settlement fails for any operator, THEN THE Settlement_Service SHALL mark that settlement as 'failed' and log the error for manual review
7. THE Settlement_Service SHALL only process orders with status 'completed' that have not been settled yet

### Requirement 6: 分账记录与查询

**User Story:** As a Platform_Admin or Operator, I want to view settlement history and details, so that I can track financial transactions.

#### Acceptance Criteria

1. WHEN a Platform_Admin queries settlements, THE Settlement_Service SHALL return all settlement records with filtering options (date range, operator, status)
2. WHEN an Operator queries settlements, THE Settlement_Service SHALL return only their own settlement records
3. THE Settlement_Service SHALL provide settlement summary including total_amount, platform_fee, operator_amount for each settlement period
4. THE Settlement_Service SHALL support exporting settlement reports in standard formats

### Requirement 7: 优惠券过期处理

**User Story:** As a system, I want to automatically handle expired coupons, so that users cannot use invalid coupons.

#### Acceptance Criteria

1. THE Coupon_Service SHALL execute a scheduled task to mark expired user_coupons (end_time < now AND status = 'unused') as 'expired'
2. WHEN displaying user's coupons, THE Coupon_Service SHALL clearly indicate coupon status (unused/used/expired)
3. THE Coupon_Service SHALL prevent claiming coupons that have passed their end_time

