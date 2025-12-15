import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, logout as logoutApi, getMe } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref<any>(null)
  const roles = ref<string[]>([])
  const operatorId = ref<number | null>(null)

  const isLoggedIn = computed(() => !!token.value)

  function setToken(newToken: string) {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  function clearToken() {
    token.value = ''
    userInfo.value = null
    roles.value = []
    localStorage.removeItem('token')
  }

  async function login(loginForm: any) {
    try {
      const res = await loginApi(loginForm)
      if (res.code === 200) {
        // Assuming data is the token string based on doc
        const tokenValue = res.data
        setToken(tokenValue)
        await loadUserInfo()
        return true
      }
      return false
    } catch (error) {
      console.error(error)
      throw error
    }
  }
  
  async function loadUserInfo() {
    if (!token.value) return
    const res = await getMe()
    if (res.code === 200) {
      userInfo.value = res.data
      roles.value = Array.isArray(res.data?.roles) ? res.data.roles.map((r: any) => r.code) : []
      operatorId.value = res.data?.operatorId ?? null
    }
  }
  
  function hasRole(role: string) {
    return roles.value.includes(role)
  }
  
  async function logout() {
    try {
      await logoutApi()
    } catch (_) {
    } finally {
      clearToken()
    }
  }

return { token, userInfo, roles, operatorId, isLoggedIn, setToken, clearToken, login, logout, loadUserInfo, hasRole }
})
