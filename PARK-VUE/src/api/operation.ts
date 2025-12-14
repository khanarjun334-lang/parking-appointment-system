import request from '@/utils/request'
import type { Checkin, Payment, ApiResponse, PageResult } from '@/types'

// Checkins
export const getCheckinsPage = (params: { current: number; size: number }) => {
  return request<ApiResponse<PageResult<Checkin>>>({
    url: '/checkins/page',
    method: 'get',
    params
  })
}

// Payments
export const getPaymentsPage = (params: { current: number; size: number }) => {
  return request<ApiResponse<PageResult<Payment>>>({
    url: '/payments/page',
    method: 'get',
    params
  })
}
