import request from '@/utils/request'
import type { UserCoupon, Coupon, PricingRule, PricingRuleItem, ApiResponse, PageResult } from '@/types'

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

// Coupons
export const getCouponsPage = (params: { current: number; size: number; name?: string; type?: string; status?: number }) => {
  return request<ApiResponse<PageResult<Coupon>>>({
    url: '/coupons/page',
    method: 'get',
    params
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
