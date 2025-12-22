import request from '@/utils/request'
import type { Reservation, PageResult, ApiResponse, Checkin } from '@/types'

export const getOrdersPage = (params: { current: number; size: number; orderNo?: string; vehiclePlate?: string; status?: string }) => {
  return request<ApiResponse<PageResult<Reservation>>>({
    url: '/reservations/page',
    method: 'get',
    params
  })
}

export const getOrder = (id: number) => {
  return request<ApiResponse<Reservation>>({
    url: `/reservations/${id}`,
    method: 'get'
  })
}

export const cancelOrder = (orderNo: string, reason: string) => {
  return request<ApiResponse<boolean>>({
    url: `/reservations/${orderNo}/cancel`,
    method: 'post',
    params: { reason }
  })
}

export const placeOrder = (data: any) => {
  return request<ApiResponse<Reservation>>({
    url: '/reservations/place-order',
    method: 'post',
    data
  })
}

export const deleteOrder = (id: number) => {
  return request<ApiResponse<boolean>>({
    url: `/reservations/${id}`,
    method: 'delete'
  })
}

export const verifyOrderQrCode = (qrCodeContent: string) => {
  return request<ApiResponse<Reservation>>({
    url: '/reservations/qrcode/verify',
    method: 'post',
    params: { qrCodeContent }
  })
}

export const entryByQrCode = (qrCodeContent: string, gateId?: number) => {
  return request<ApiResponse<Checkin>>({
    url: '/checkins/entry/qrcode',
    method: 'post',
    params: gateId != null ? { qrCodeContent, gateId } : { qrCodeContent }
  })
}
