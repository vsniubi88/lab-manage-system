// utils/api.js

const BASE_URL = 'http://localhost:8080/api'

class Api {
  constructor() {
    this.baseUrl = BASE_URL
  }

  request(options) {
    return new Promise((resolve, reject) => {
      const token = wx.getStorageSync('token')
      wx.request({
        url: this.baseUrl + options.url,
        method: options.method || 'GET',
        data: options.data,
        header: {
          'Content-Type': 'application/json',
          'Authorization': token ? `Bearer ${token}` : ''
        },
        success: (res) => {
          if (res.statusCode === 200) {
            resolve(res.data)
          } else if (res.statusCode === 401) {
            // 未授权，跳转到登录页
            wx.removeStorageSync('token')
            wx.redirectTo({
              url: '/pages/login/login'
            })
            reject(new Error('未授权'))
          } else {
            reject(new Error(res.data.message || '请求失败'))
          }
        },
        fail: (err) => {
          wx.showToast({
            title: '网络错误',
            icon: 'none'
          })
          reject(err)
        }
      })
    })
  }

  // 登录
  login(data) {
    return this.request({
      url: '/login',
      method: 'POST',
      data
    })
  }

  // 获取用户信息
  getUserInfo() {
    return this.request({
      url: '/user/info'
    })
  }

  // 获取设备列表
  getDevices(params) {
    return this.request({
      url: '/devices',
      data: params
    })
  }

  // 借用设备
  borrowDevice(data) {
    return this.request({
      url: '/borrow',
      method: 'POST',
      data
    })
  }

  // 获取我的借用记录
  getMyBorrows(params) {
    return this.request({
      url: '/borrow/my',
      data: params
    })
  }

  // 归还设备
  returnDevice(id) {
    return this.request({
      url: `/borrow/${id}/return`,
      method: 'PUT'
    })
  }
}

export default new Api()