import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}')
  }),
  getters: {
    role: (state) => state.userInfo.role || '',
    isSupervisor: (state) => state.userInfo.role === '负责人' || state.userInfo.role === 'ROLE_负责人',
    isAdmin: (state) => state.userInfo.role === '管理员' || state.userInfo.role === '负责人' || state.userInfo.role === 'ROLE_管理员' || state.userInfo.role === 'ROLE_负责人'
  },
  actions: {
    setToken (token) {
      this.token = token
      localStorage.setItem('token', token)
    },
    setUserInfo (userInfo) {
      this.userInfo = userInfo
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
    },
    logout () {
      this.token = ''
      this.userInfo = {}
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    }
  }
})
