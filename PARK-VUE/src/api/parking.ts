import request from '@/utils/request'
import type { ParkingLot, ParkingSpace, LotGate, LotReview, ApiResponse, PageResult } from '@/types'

// Gates
export const getGatesList = (lotId: number) => {
  return request<ApiResponse<LotGate[]>>({
    url: '/lot-gates/list',
    method: 'get',
    params: { lotId } // Assuming backend supports filtering by lotId or we fetch all and filter
  })
}

export const createGate = (data: Partial<LotGate>) => {
  return request<ApiResponse<boolean>>({
    url: '/lot-gates',
    method: 'post',
    data
  })
}

export const updateGate = (data: Partial<LotGate>) => {
  return request<ApiResponse<boolean>>({
    url: '/lot-gates',
    method: 'put',
    data
  })
}

export const deleteGate = (id: number) => {
  return request<ApiResponse<boolean>>({
    url: `/lot-gates/${id}`,
    method: 'delete'
  })
}

// Reviews
export const getReviewsPage = (params: { current: number; size: number }) => {
  return request<ApiResponse<PageResult<LotReview>>>({
    url: '/lot-reviews/page',
    method: 'get',
    params
  })
}

export const replyReview = (id: number, reply: string) => {
  return request<ApiResponse<boolean>>({
    url: '/lot-reviews',
    method: 'put',
    data: { id, reply }
  })
}

export const getParkingLotsPage = (params: { current: number; size: number; name?: string; address?: string; enabled?: number }) => {
  return request<ApiResponse<PageResult<ParkingLot>>>({
    url: '/parking-lots/page',
    method: 'get',
    params
  })
}

export const getParkingLotsList = () => {
  return request<ApiResponse<ParkingLot[]>>({
    url: '/parking-lots/list',
    method: 'get'
  })
}

export const getParkingLot = (id: number) => {
  return request<ApiResponse<ParkingLot>>({
    url: `/parking-lots/${id}`,
    method: 'get'
  })
}

export const createParkingLot = (data: Partial<ParkingLot>) => {
  return request<ApiResponse<boolean>>({
    url: '/parking-lots',
    method: 'post',
    data
  })
}

export const updateParkingLot = (data: Partial<ParkingLot>) => {
  return request<ApiResponse<boolean>>({
    url: '/parking-lots',
    method: 'put',
    data
  })
}

export const deleteParkingLot = (id: number) => {
  return request<ApiResponse<boolean>>({
    url: `/parking-lots/${id}`,
    method: 'delete'
  })
}

export const getParkingSpacesPage = (params: { current: number; size: number }) => {
  return request<ApiResponse<PageResult<ParkingSpace>>>({
    url: '/parking-spaces/page',
    method: 'get',
    params
  })
}

export const createParkingSpace = (data: Partial<ParkingSpace>) => {
  return request<ApiResponse<boolean>>({
    url: '/parking-spaces',
    method: 'post',
    data
  })
}

export const getShareCode = (lotId: number) => {
  return request<ApiResponse<string>>({
    url: `/parking-lots/${lotId}/share-code`,
    method: 'get'
  })
}

export const joinByShareCode = (code: string) => {
  return request<ApiResponse<boolean>>({
    url: '/parking-lots/join',
    method: 'post',
    params: { code },
    showSuccess: true,
    successMessage: '已加入共同管理'
  })
}

export const updateParkingSpace = (data: Partial<ParkingSpace>) => {
  return request<ApiResponse<boolean>>({
    url: '/parking-spaces',
    method: 'put',
    data
  })
}

export const deleteParkingSpace = (id: number) => {
  return request<ApiResponse<boolean>>({
    url: `/parking-spaces/${id}`,
    method: 'delete'
  })
}
