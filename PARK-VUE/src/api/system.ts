import request from '@/utils/request'
import type { Role, Permission, UserRole, Operator, AuditLog, PageResult, ApiResponse } from '@/types'

// Roles
export const getRolesPage = (params: { current: number; size: number }) => {
  return request<ApiResponse<PageResult<Role>>>({
    url: '/roles/page',
    method: 'get',
    params
  })
}

export const getRolesList = () => {
  return request<ApiResponse<Role[]>>({
    url: '/roles/list',
    method: 'get'
  })
}

export const createRole = (data: Partial<Role>) => {
  return request<ApiResponse<boolean>>({
    url: '/roles',
    method: 'post',
    data
  })
}

export const updateRole = (data: Partial<Role>) => {
  return request<ApiResponse<boolean>>({
    url: '/roles',
    method: 'put',
    data
  })
}

export const deleteRole = (id: number) => {
  return request<ApiResponse<boolean>>({
    url: `/roles/${id}`,
    method: 'delete'
  })
}

// Permissions
export const getPermissionsPage = (params: { current: number; size: number }) => {
  return request<ApiResponse<PageResult<Permission>>>({
    url: '/permissions/page',
    method: 'get',
    params
  })
}

export const createPermission = (data: Partial<Permission>) => {
  return request<ApiResponse<boolean>>({
    url: '/permissions',
    method: 'post',
    data
  })
}

export const updatePermission = (data: Partial<Permission>) => {
  return request<ApiResponse<boolean>>({
    url: '/permissions',
    method: 'put',
    data
  })
}

export const deletePermission = (id: number) => {
  return request<ApiResponse<boolean>>({
    url: `/permissions/${id}`,
    method: 'delete'
  })
}

// User Roles
export const assignRoleToUser = (userId: number, roleId: number) => {
  return request<ApiResponse<UserRole>>({
    url: `/users/${userId}/roles/${roleId}`,
    method: 'post'
  })
}

// Operators
export const getOperatorsPage = (params: { current: number; size: number; name?: string; mobile?: string; status?: number }) => {
  return request<ApiResponse<PageResult<Operator>>>({
    url: '/operators/page',
    method: 'get',
    params
  })
}

export const getOperatorsList = () => {
  return request<ApiResponse<Operator[]>>({
    url: '/operators/list',
    method: 'get'
  })
}

export const createOperator = (data: Partial<Operator>) => {
  return request<ApiResponse<boolean>>({
    url: '/operators',
    method: 'post',
    data
  })
}

export const updateOperator = (data: Partial<Operator>) => {
  return request<ApiResponse<boolean>>({
    url: '/operators',
    method: 'put',
    data
  })
}

export const deleteOperator = (id: number) => {
  return request<ApiResponse<boolean>>({
    url: `/operators/${id}`,
    method: 'delete'
  })
}

// Audit Logs
export const getAuditLogsPage = (params: { current: number; size: number }) => {
  return request<ApiResponse<PageResult<AuditLog>>>({
    url: '/audit-logs/page',
    method: 'get',
    params
  })
}
