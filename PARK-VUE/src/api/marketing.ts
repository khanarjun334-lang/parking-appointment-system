import request from '@/utils/request'
import type { UserCoupon, Coupon, PricingRule, PricingRuleItem, ApiResponse, PageResult, UserCouponVO, Settlement, SettlementSummaryVO } from '@/types'

// User Coupons
export const getUserCouponsPage = (params: { current: number; size: number }) => {
  return request<ApiResponse<PageResult<UserCoupon>>>({
    url: '/user-coupons/page',
    method: 'get',
    params
  })
}

export const claimCoupon = (couponId: number) => {
  return request<ApiResponse<UserCoupon>>({
    url: '/user-coupons/claim',
    method: 'post',
    params: { couponId }
  })
}

export const getMyCoupons = () => {
  return request<ApiResponse<UserCoupon[]>>({
    url: '/user-coupons/my',
    method: 'get'
  })
}

// 获取我的优惠券详情列表
export const getMyCouponsDetail = () => {
  return request<ApiResponse<UserCouponVO[]>>({
    url: '/user-coupons/my/detail',
    method: 'get'
  })
}

// 获取可用优惠券列表（用于下单时选择）
export const getApplicableCoupons = (lotId: number, orderAmount: number) => {
  return request<ApiResponse<UserCouponVO[]>>({
    url: '/user-coupons/applicable',
    method: 'get',
    params: { lotId, orderAmount }
  })
}

// Coupons
export const getCouponsPage = (params: { current: number; size: number; name?: string; type?: string; status?: number; scope?: string }) => {
  return request<ApiResponse<PageResult<Coupon>>>({
    url: '/coupons/page',
    method: 'get',
    params
  })
}

// 获取可领取优惠券列表
export const getClaimableCoupons = (lotId?: number) => {
  return request<ApiResponse<Coupon[]>>({
    url: '/coupons/claimable',
    method: 'get',
    params: lotId ? { lotId } : {}
  })
}

export const createCoupon = (data: Partial<Coupon>) => {
  return request<ApiResponse<boolean>>({
    url: '/coupons',
    method: 'post',
    data
  })
}

export const updateCoupon = (data: Partial<Coupon>) => {
  return request<ApiResponse<boolean>>({
    url: '/coupons',
    method: 'put',
    data
  })
}

export const deleteCoupon = (id: number) => {
  return request<ApiResponse<boolean>>({
    url: `/coupons/${id}`,
    method: 'delete'
  })
}

// Settlements 分账记录
export const getSettlementsPage = (params: { 
  current: number; 
  size: number; 
  operatorId?: number;
  startDate?: string;
  endDate?: string;
  status?: string;
}) => {
  return request<ApiResponse<PageResult<Settlement>>>({
    url: '/settlements/page',
    method: 'get',
    params
  })
}

export const getSettlementSummary = (params: {
  operatorId?: number;
  startDate?: string;
  endDate?: string;
}) => {
  return request<ApiResponse<SettlementSummaryVO>>({
    url: '/settlements/summary',
    method: 'get',
    params
  })
}

// Pricing Rules (Parent)
export const getPricingRulesPage = (params: { current: number; size: number }) => {
  return request<ApiResponse<PageResult<PricingRule>>>({
    url: '/pricing-rules/page',
    method: 'get',
    params
  })
}

export const createPricingRule = (data: Partial<PricingRule>) => {
  return request<ApiResponse<boolean>>({
    url: '/pricing-rules',
    method: 'post',
    data
  })
}

export const updatePricingRule = (data: Partial<PricingRule>) => {
  return request<ApiResponse<boolean>>({
    url: '/pricing-rules',
    method: 'put',
    data
  })
}

export const deletePricingRule = (id: number) => {
  return request<ApiResponse<boolean>>({
    url: `/pricing-rules/${id}`,
    method: 'delete'
  })
}

// Pricing Rule Items (Child)
export const getPricingRuleItemsPage = (params: { current: number; size: number; ruleId?: number; dayType?: string }) => {
  return request<ApiResponse<PageResult<PricingRuleItem>>>({
    url: '/pricing-rule-items/page',
    method: 'get',
    params
  })
}

export const createPricingRuleItem = (data: Partial<PricingRuleItem>) => {
  return request<ApiResponse<boolean>>({
    url: '/pricing-rule-items',
    method: 'post',
    data
  })
}

export const updatePricingRuleItem = (data: Partial<PricingRuleItem>) => {
  return request<ApiResponse<boolean>>({
    url: '/pricing-rule-items',
    method: 'put',
    data
  })
}

export const deletePricingRuleItem = (id: number) => {
  return request<ApiResponse<boolean>>({
    url: `/pricing-rule-items/${id}`,
    method: 'delete'
  })
}
