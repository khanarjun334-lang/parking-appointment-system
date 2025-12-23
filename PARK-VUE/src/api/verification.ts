import request from '@/utils/request'
import type { ApiResponse } from '@/types'

// 核销结果VO
export interface VerificationResultVO {
  orderNo: string
  verificationType: 'entry' | 'exit'
  status: 'success' | 'failed'
  message: string
  verifyTime: string
  originalAmount?: number
  refundAmount?: number
  surchargeAmount?: number
  finalAmount?: number
  balanceSufficient?: boolean
  userBalance?: number
  rechargeRequired?: number
  vehiclePlate?: string
  lotName?: string
  spaceCode?: string
  reservedStartTime?: string
  reservedEndTime?: string
  actualEntryTime?: string
  actualExitTime?: string
}

// 出场费用预览VO
export interface ExitFeePreviewVO {
  orderNo: string
  reservedStartTime: string
  reservedEndTime: string
  actualEntryTime: string
  currentTime: string
  reservedMinutes: number
  actualMinutes: number
  diffMinutes: number
  originalAmount: number
  adjustAmount: number
  finalAmount: number
  userBalance: number
  needRecharge: boolean
  rechargeAmount: number
  vehiclePlate?: string
  lotName?: string
  spaceCode?: string
  refundAmount?: number
  surchargeAmount?: number
}

// 入场核销
export const verifyEntry = (orderNo: string) => {
  return request<ApiResponse<VerificationResultVO>>({
    url: '/verification/entry',
    method: 'post',
    params: { orderNo }
  })
}

// 出场核销
export const verifyExit = (orderNo: string) => {
  return request<ApiResponse<VerificationResultVO>>({
    url: '/verification/exit',
    method: 'post',
    params: { orderNo }
  })
}

// 预览出场费用
export const previewExitFee = (orderNo: string) => {
  return request<ApiResponse<ExitFeePreviewVO>>({
    url: '/verification/exit/preview',
    method: 'get',
    params: { orderNo }
  })
}
