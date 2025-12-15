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
export const getPermissionsPage = (params: { current: number; size: number; code?: string; name?: string }) => {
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

export const getPermissionsList = () => {
  return request<ApiResponse<Permission[]>>({
    url: '/permissions/list',
    method: 'get'
  })
}

export const batchDelete = (basePath: string, ids: number[]) => {
  return request<ApiResponse<boolean>>({
    url: `${basePath}/batch`,
    method: 'delete',
    data: ids,
    showSuccess: true,
    successMessage: '批量删除成功'
  })
}

export const batchSave = (basePath: string, list: any[]) => {
  return request<ApiResponse<boolean>>({
    url: `${basePath}/batch`,
    method: 'post',
    data: list,
    showSuccess: true,
    successMessage: '批量导入成功'
  })
}

export const batchUpdateStatus = (basePath: string, ids: number[], field: string, value: any) => {
  return request<ApiResponse<boolean>>({
    url: `${basePath}/status`,
    method: 'put',
    data: { ids, field, value },
    showSuccess: true,
    successMessage: '批量更新成功'
  })
}

export const getRolePermissionIds = (roleId: number) => {
  return request<ApiResponse<number[]>>({
    url: `/role-permissions/by-role/${roleId}`,
    method: 'get'
  })
}

export const assignPermissionsToRole = (roleId: number, permissionIds: number[]) => {
  return request<ApiResponse<boolean>>({
    url: `/role-permissions/by-role/${roleId}`,
    method: 'put',
    data: permissionIds,
    showSuccess: true,
    successMessage: '权限已更新'
  })
}

// User Roles
export const assignRoleToUser = (userId: number, roleId: number) => {
  return request<ApiResponse<UserRole>>({
    url: `/users/${userId}/roles/${roleId}`,
    method: 'post'
  })
}

export const getUserRoleIds = (userId: number) => {
  return request<ApiResponse<number[]>>({
    url: `/user-roles/by-user/${userId}`,
    method: 'get'
  })
}

export const assignRolesToUser = (userId: number, roleIds: number[]) => {
  return request<ApiResponse<boolean>>({
    url: `/user-roles/by-user/${userId}`,
    method: 'put',
    data: roleIds,
    showSuccess: true,
    successMessage: '角色已更新'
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

// User-Operator Binding
export const assignOperatorToUser = (userId: number, operatorId: number) => {
  return request<ApiResponse<void>>({
    url: `/users/${userId}/operator/${operatorId}`,
    method: 'put',
    showSuccess: true,
    successMessage: '绑定运营商成功'
  })
}

export const unbindOperatorFromUser = (userId: number) => {
  return request<ApiResponse<void>>({
    url: `/users/${userId}/operator`,
    method: 'delete',
    showSuccess: true,
    successMessage: '已解绑运营商'
  })
}

// Audit Logs
export const getAuditLogsPage = (params: { current: number; size: number; operatorId?: number; action?: string; target?: string; ipAddress?: string }) => {
  return request<ApiResponse<PageResult<AuditLog>>>({
    url: '/audit-logs/page',
    method: 'get',
    params
  })
}

export const deleteAuditLog = (id: number) => {
  return request<ApiResponse<boolean>>({
    url: `/audit-logs/${id}`,
    method: 'delete'
  })
}
