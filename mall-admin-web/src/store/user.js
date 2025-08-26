import { defineStore } from 'pinia'

const TOKEN_KEY = 'mall_admin_token'

/**
 * 登录态。token 同步到 localStorage，刷新页面后仍然保持登录。
 */
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    username: localStorage.getItem('mall_admin_username') || '',
  }),
  getters: {
    isLogin: (state) => !!state.token,
  },
  actions: {
    setLogin(token, username) {
      this.token = token
      this.username = username
      localStorage.setItem(TOKEN_KEY, token)
      localStorage.setItem('mall_admin_username', username || '')
    },
    logout() {
      this.token = ''
      this.username = ''
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem('mall_admin_username')
    },
  },
})
