import { defineStore } from 'pinia'
import { login, logout, getCurrentUser, guestLogin as guestLoginApi } from '@/api/auth'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') || null,
    user: null,
    rememberMe: localStorage.getItem('rememberMe') === 'true',
    userType: localStorage.getItem('userType') || null // 'USER' or 'GUEST'
  }),

  getters: {
    isAuthenticated: (state) => !!state.token,
    isAdmin: (state) => state.user?.role === 'FAMILY',
    isGuest: (state) => state.userType === 'GUEST',
    expiresIn: (state) => state.expiresIn
  },

  actions: {
    async login(username, password, rememberMe = false) {
      const res = await login({ username, password, rememberMe })
      this.token = res.data.token
      this.user = {
        id: res.data.id,
        username: res.data.username,
        nickname: res.data.nickname,
        role: res.data.role
      }
      this.userType = res.data.userType || 'USER'
      this.rememberMe = rememberMe

      localStorage.setItem('token', res.data.token)
      localStorage.setItem('userType', this.userType)
      if (rememberMe) {
        localStorage.setItem('rememberMe', 'true')
      } else {
        localStorage.removeItem('rememberMe')
      }
      return res
    },

    async guestLogin(guestCode) {
      const res = await guestLoginApi(guestCode)
      this.token = res.data.token
      this.userType = 'GUEST'
      this.user = {
        role: 'GUEST'
      }

      localStorage.setItem('token', res.data.token)
      localStorage.setItem('userType', 'GUEST')
      return res
    },

    async logout() {
      try {
        await logout()
      } catch (e) {
        // ignore
      }
      this.token = null
      this.user = null
      this.userType = null
      localStorage.removeItem('token')
      localStorage.removeItem('userType')
      localStorage.removeItem('rememberMe')
    },

    async fetchCurrentUser() {
      if (!this.token) return null
      try {
        const res = await getCurrentUser()
        this.user = res.data
        return res.data
      } catch (e) {
        this.logout()
        return null
      }
    }
  }
})
