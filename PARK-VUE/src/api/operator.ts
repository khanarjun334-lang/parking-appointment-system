import request from '@/utils/request'
import type { ApiResponse } from '@/types'

export const getOperatorSummary = (operatorId?: number) => {
  return request<ApiResponse<Record<string, any>>>({
    url: '/operator-dashboard/summary',
    method: 'get',
    params: operatorId ? { operatorId } : undefined
  })
}

