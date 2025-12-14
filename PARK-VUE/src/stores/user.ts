import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, logout as logoutApi } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)

  const isLoggedIn = computed(() => !!token.value)

  function setToken(newToken: string) {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  function clearToken() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }

  async function login(loginForm: any) {
    try {
      const res = await loginApi(loginForm)
      if (res.code === 200) {
        // Assuming data is the token string based on doc
        const tokenValue = res.data
        setToken(tokenValue)
        return true
      }
      return false
    } catch (error) {
      console.error(error)
      throw error
    }
  }
  
  async function logout() {
    try {
      await logoutApi()
    } catch (_) {
    } finally {
      clearToken()
    }
  }

return { token, userInfo, isLoggedIn, setToken, clearToken, login, logout }
})
