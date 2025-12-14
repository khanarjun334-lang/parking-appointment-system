import axios, { type AxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const service = axios.create({
  baseURL: import.meta.env.VITE_API_URL || '/api', // Adjust base URL as needed
  timeout: 5000
})

type AppAxiosRequestConfig = AxiosRequestConfig & {
  showSuccess?: boolean
  successMessage?: string
  showError?: boolean
}

// Request interceptor
service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['satoken'] = token
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// Response interceptor
service.interceptors.response.use(
  (response) => {
    const res = response.data
    const cfg = response.config as AppAxiosRequestConfig
    if (res && typeof res === 'object' && 'code' in res) {
      if (res.code !== 200) {
        if (res.code === 401) {
          ElMessage.error(res.message || '未授权，请重新登录')
          localStorage.removeItem('token')
          router.push('/login')
          return Promise.reject(new Error(res.message || '未授权'))
        }
        if (res.code === 403) {
          ElMessage.error(res.message || '禁止访问，您没有权限')
          return Promise.reject(new Error(res.message || '禁止访问'))
        }
        if (cfg.showError !== false) {
          ElMessage.error(res.message || '操作失败')
        }
        return Promise.reject(new Error(res.message || '操作失败'))
      }
      if (cfg.showSuccess) {
        ElMessage.success(cfg.successMessage || '操作成功')
      }
    }
    return res
  },
  (error) => {
    if (error.response) {
      switch (error.response.status) {
        case 401:
          ElMessage.error('未授权，请重新登录')
          localStorage.removeItem('token')
          router.push('/login')
          break
        case 403:
          ElMessage.error('禁止访问，您没有权限')
          break
        case 404:
          ElMessage.error('资源未找到')
          break
        case 500:
          ElMessage.error('服务器错误')
          break
        default:
          ElMessage.error(error.message || '未知错误')
      }
    } else {
      ElMessage.error('网络错误')
    }
    return Promise.reject(error)
  }
)

function request<T>(config: AppAxiosRequestConfig) {
  return service.request<any, T>(config as AxiosRequestConfig)
}

export default request
