import request from '@/utils/request'
import type { ApiResponse, PageResult, User, FavoriteLot, UserVehicle } from '@/types'

export const logout = () => {
  return request<ApiResponse<void>>({
    url: '/users/logout',
    method: 'post',
    showSuccess: true,
    successMessage: '已退出登录'
  })
}

// Favorite Lots
export const getMyFavorites = () => {
  return request<ApiResponse<FavoriteLot[]>>({
    url: '/favorite-lots/my',
    method: 'get'
  })
}

// User Vehicles
export const getMyVehicles = () => {
  return request<ApiResponse<UserVehicle[]>>({
    url: '/user-vehicles/my',
    method: 'get'
  })
}

// Users page
export const getUsers = (params: { current: number; size: number; username?: string; mobile?: string; status?: number }) => {
  return request<ApiResponse<PageResult<User>>>({
    url: '/users/page',
    method: 'get',
    params
  })
}

export const getUsersList = () => {
  return request<ApiResponse<User[]>>({
    url: '/users/list',
    method: 'get'
  })
}

export const updateUser = (data: Partial<User>) => {
  return request<ApiResponse<boolean>>({
    url: '/users',
    method: 'put',
    data
  })
}

export const deleteUser = (id: number) => {
  return request<ApiResponse<boolean>>({
    url: `/users/${id}`,
    method: 'delete'
  })
}

export const getMe = () => {
  return request<ApiResponse<User>>({
    url: '/users/me',
    method: 'get'
  })
}

// Login
export const login = (data: { username: string; password: string }) => {
  return request<ApiResponse<string>>({
    url: '/users/login',
    method: 'post',
    data
  })
}

// Register
export const register = (data: { username: string; password: string; mobile?: string; registrationCode?: string }) => {
  return request<ApiResponse<User>>({
    url: '/users/register',
    method: 'post',
    data
  })
}
