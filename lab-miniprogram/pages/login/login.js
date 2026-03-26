// pages/login/login.js
const request = require('../../utils/request');

Page({
  data: {
    isDebug: true // 测试模式，显示快捷登录按钮
  },

  handleLogin () {
    wx.getUserProfile({
      desc: '用于完善会员资料',
      success: (res) => {
        const userInfo = res.userInfo;
        this.performLogin(userInfo);
      },
      fail: () => {
        wx.showToast({
          title: '授权失败',
          icon: 'none'
        });
      }
    });
  },

  performLogin (userInfo) {
    wx.login({
      success: (res) => {
        if (res.code) {
          // 发送 res.code 到后台换取 token
          request.post('/api/auth/wx-login', {
            code: res.code,
            userInfo: userInfo
          }).then(data => {
            wx.setStorageSync('token', data.token);
            wx.setStorageSync('userInfo', data.userInfo);
            getApp().globalData.userInfo = data.userInfo;
            getApp().globalData.isLoggedIn = true;

            wx.switchTab({
              url: '/pages/index/index'
            });
          }).catch(err => {
            console.error('Login failed:', err);
          });
        }
      }
    });
  },

  // 针对没有微信环境的测试
  testLogin () {
    // 调用后端注册/登录接口
    request.post('/api/auth/login', {
      username: 'user', // 后端默认普通用户账号
      password: 'user123'
    }).then(data => {
      wx.setStorageSync('token', data.token);
      wx.setStorageSync('userInfo', data);
      getApp().globalData.userInfo = data;
      getApp().globalData.isLoggedIn = true;

      wx.switchTab({
        url: '/pages/index/index'
      });
    }).catch(err => {
      console.error('Test login failed:', err);
    });
  }
});
