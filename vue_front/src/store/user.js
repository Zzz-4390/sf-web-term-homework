import { defineStore } from 'pinia'
import { login as loginApi, getCurrentUser } from '../api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null')
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    roles: (state) => state.userInfo?.roles || [],
    isAdmin: (state) => state.userInfo?.roles?.includes('ADMIN') || false,
    isOrdinary: (state) => state.userInfo?.roles?.includes('STUDENT') || false
  },

  actions: {
    async login(username, password) {
      const res = await loginApi({ username, password })
      const { token, userInfo } = res.data
      this.token = token
      this.userInfo = userInfo
      localStorage.setItem('token', token)
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
      return res
    },

    async getCurrentUser() {
      try {
        const res = await getCurrentUser()
        this.userInfo = res.data
        localStorage.setItem('userInfo', JSON.stringify(res.data))
        return res
      } catch (error) {
        this.logout()
        throw error
      }
    },

    async logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      // 跳转登录页
      const router = (await import('../router')).default
      router.push('/login')
    }
  }
})
