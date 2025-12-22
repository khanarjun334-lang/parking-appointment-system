export interface ApiResponse<T = any> {
  code: number;
  message: string;
  data: T;
}

export interface PageResult<T> {
  size: number;
  total: number;
  pages: number;
  records: T[];
  current: number;
}

// 1. User & RBAC
export interface User {
  id: number;
  username: string;
  password?: string; // usually not returned, but for creating
  mobile?: string;
  nickname?: string;
  avatarUrl?: string;
  balance: number;
  score: number;
  status: number; // 1: normal, 0: disabled
  openid?: string;
  registrationCode?: string;
  operatorId?: number;
  createdAt: string;
  updatedAt?: string;
  roles?: Role[];
}

export interface Role {
  id: number;
  code: string;
  name: string;
  description?: string;
  createdAt: string;
  permissionGroups?: string[];
}

export interface Permission {
  id: number;
  code: string;
  name: string;
  description?: string;
  createdAt: string;
}

export interface UserRole {
  id: number;
  userId: number;
  roleId: number;
  createdAt: string;
}

export interface RolePermission {
  id: number;
  roleId: number;
  permissionId: number;
  createdAt: string;
}

export interface LoginResponse {
  tokenValue: string;
  tokenName: string;
  [key: string]: any;
}

// 2. Parking Core
export interface Operator {
  id: number;
  name: string;
  contactName?: string;
  mobile?: string;
  email?: string;
  status: number;
  createdAt: string;
}

export interface ParkingLot {
  id: number;
  operatorId?: number;
  name: string;
  address: string;
  longitude?: number;
  latitude?: number;
  totalSpaces: number;
  availableSpaces: number;
  enabled: number; // 1: enabled, 0: disabled
  bizHours?: string;
  rating: number;
  reviewCount: number;
  tags?: string;
  priceDesc?: string;
  imageUrl?: string;
  images?: string;
  qualificationUrl?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface LotGate {
  id: number;
  lotId: number;
  code: string;
  name?: string;
  type: 'entry' | 'exit';
  deviceId?: string;
  status: number;
  createdAt: string;
}

export interface ParkingSpace {
  id: number;
  lotId: number;
  code: string;
  zone?: string;
  floor?: string;
  status: 'available' | 'reserved' | 'occupied' | 'offline';
  type: 'normal' | 'disabled' | 'ev' | 'vip';
  hasCharger: number;
  createdAt?: string;
  updatedAt?: string;
}

// 3. Pricing & Marketing
export interface PricingRule {
  id: number;
  lotId: number;
  name: string;
  priority: number;
  ruleType: 'hourly' | 'tiered' | 'flat';
  basePrice: number;
  baseMinutes: number;
  unitPrice: number;
  unitMinutes: number;
  dailyCap?: number;
  isDefault: number;
  createdAt: string;
  updatedAt?: string;
}

export interface PricingRuleItem {
  id: number;
  ruleId: number;
  dayType: 'all' | 'workday' | 'weekend' | 'holiday';
  startHour: string | { hour: number; minute: number; second: number };
  endHour: string | { hour: number; minute: number; second: number };
  priceMultiplier: number;
  createdAt: string;
}

export interface Coupon {
  id: number;
  name: string;
  type: 'amount' | 'percent';
  value: number;
  minSpend: number;
  startTime: string;
  endTime: string;
  totalCount: number;
  status: number;
  scope: 'platform' | 'operator';
  operatorId?: number;
  claimedCount: number;
  createdAt: string;
}

export interface UserCoupon {
  id: number;
  userId: number;
  couponId: number;
  status: 'unused' | 'used' | 'expired';
  usedAt?: string;
  orderNo?: string;
  createdAt: string;
}

// 用户优惠券详情 VO
export interface UserCouponVO {
  id: number;
  couponId: number;
  name: string;
  type: 'amount' | 'percent';
  value: number;
  minSpend: number;
  startTime: string;
  endTime: string;
  status: 'unused' | 'used' | 'expired';
  scope: 'platform' | 'operator';
  operatorId?: number;
  operatorName?: string;
  applicable: boolean;
  notApplicableReason?: string;
}

// 分账记录
export interface Settlement {
  id: number;
  settlementNo: string;
  operatorId: number;
  settleDate: string;
  orderCount: number;
  totalAmount: number;
  platformFee: number;
  operatorAmount: number;
  status: 'pending' | 'completed' | 'failed';
  failReason?: string;
  createdAt: string;
  completedAt?: string;
}

// 分账明细
export interface SettlementItem {
  id: number;
  settlementId: number;
  orderNo: string;
  lotId: number;
  payAmount: number;
  platformFee: number;
  operatorAmount: number;
  createdAt: string;
}

// 分账汇总
export interface SettlementSummaryVO {
  totalAmount: number;
  totalPlatformFee: number;
  totalOperatorAmount: number;
  orderCount: number;
  settlementCount: number;
}

// 平台账户
export interface PlatformAccount {
  id: number;
  balance: number;
  frozenAmount: number;
  updatedAt: string;
}

// 运营商账户
export interface OperatorAccount {
  id: number;
  operatorId: number;
  balance: number;
  frozenAmount: number;
  settlementRatio: number;
  updatedAt: string;
}

// 4. Orders & Reservations
export interface Reservation {
  id: number;
  orderNo: string;
  userId: number;
  lotId: number;
  spaceId?: number;
  vehiclePlate: string;
  startTime: string;
  endTime: string;
  status: 'PENDING' | 'PAID' | 'active' | 'completed' | 'cancelled' | 'timeout';
  totalAmount: number;
  discountAmount: number;
  payAmount: number;
  payChannel?: 'wechat' | 'alipay' | 'balance';
  payTime?: string;
  cancelReason?: string;
  version: number;
  createdAt: string;
  updatedAt?: string;
}

export interface ReservationSlot {
  id: number;
  reservationId: number;
  spaceId: number;
  slotStart: string;
  slotEnd: string;
  createdAt: string;
}

export interface Checkin {
  id: number;
  reservationId?: number;
  lotId: number;
  vehiclePlate: string;
  entryGateId?: number;
  entryTime: string;
  entryImage?: string;
  exitGateId?: number;
  exitTime?: string;
  exitImage?: string;
  parkingFee?: number;
  status: 'parking' | 'left';
  createdAt: string;
}

export interface Payment {
  id: number;
  orderNo: string;
  transId?: string;
  channel: 'wechat' | 'alipay' | 'balance';
  amount: number;
  status: 'INIT' | 'SUCCESS' | 'FAILED' | 'REFUNDED';
  paidAt?: string;
  callbackJson?: string;
  createdAt: string;
}

// 5. Support & Extension
export interface UserVehicle {
  id: number;
  userId: number;
  plateNo: string;
  brand?: string;
  color?: string;
  isEv: number;
  isDefault: number;
  createdAt: string;
}

export interface LotReview {
  id: number;
  lotId: number;
  userId: number;
  orderNo?: string;
  score: number;
  content?: string;
  images?: string;
  reply?: string;
  isAnonymous: number;
  createdAt: string;
}

export interface FavoriteLot {
  id: number;
  userId: number;
  lotId: number;
  createdAt: string;
}

export interface AuditLog {
  id: number;
  operatorId?: number;
  operatorType?: 'user' | 'admin' | 'system';
  action: string;
  target?: string;
  ipAddress?: string;
  details?: string;
  createdAt: string;
}
