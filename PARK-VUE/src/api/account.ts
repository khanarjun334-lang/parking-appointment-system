import request from '@/utils/request'
import type { ApiResponse, PageResult } from '@/types'

// 账户概览
export interface AccountOverview {
  platformBalance: number
  platformFrozenAmount: number
  totalOperatorBalance: number
  operatorCount: number
  totalUserRecharge: number
  rechargeCount: number
}

// 用户交易记录
export interface UserTransaction {
  id: number
  userId: number
  transType: string
  amount: number
  balanceBefore: number
  balanceAfter: number
  channel?: string
  transactionId?: string
  orderNo?: string
  remark?: string
  createdAt: string
}

// 平台账户
export interface PlatformAccount {
  id: number
  balance: number
  frozenAmount: number
  updatedAt: string
}

// 账户交易流水
export interface AccountTransaction {
  id: number
  accountType: string
  accountId: number
  transType: string
  amount: number
  balanceAfter: number
  orderNo?: string
  settlementId?: number
  remark?: string
  createdAt: string
}

// 运营商账户
export interface OperatorAccount {
  id: number
  operatorId: number
  operatorName: string
  balance: number
  frozenAmount: number
  settlementRatio: number
  updatedAt: string
}

// 获取账户概览
export const getAccountOverview = () => {
  return request<ApiResponse<AccountOverview>>({
    url: '/admin/accounts/overview',
    method: 'get'
  })
}

// 获取用户交易记录
export const getUserTransactions = (params: {
  current: number
  size: number
  type?: string
  userId?: number
}) => {
  return request<ApiResponse<PageResult<UserTransaction>>>({
    url: '/admin/accounts/user-transactions',
    method: 'get',
    params
  })
}

// 获取平台账户
export const getPlatformAccount = () => {
  return request<ApiResponse<PlatformAccount>>({
    url: '/admin/accounts/platform',
    method: 'get'
  })
}

// 获取平台账户流水
export const getPlatformTransactions = (params: {
  current: number
  size: number
  transType?: string
}) => {
  return request<ApiResponse<PageResult<AccountTransaction>>>({
    url: '/admin/accounts/platform/transactions',
    method: 'get',
    params
  })
}

// 获取运营商账户列表
export const getOperatorAccounts = (params: { current: number; size: number }) => {
  return request<ApiResponse<PageResult<OperatorAccount>>>({
    url: '/admin/accounts/operators',
    method: 'get',
    params
  })
}

// 获取运营商账户流水
export const getOperatorTransactions = (operatorId: number, params: {
  current: number
  size: number
}) => {
  return request<ApiResponse<PageResult<AccountTransaction>>>({
    url: `/admin/accounts/operators/${operatorId}/transactions`,
    method: 'get',
    params
  })
}
