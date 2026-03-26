// pages/profile/profile.js
const request = require('../../utils/request');

Page({
  data: {
    userInfo: null,
    stats: {
      borrowCount: 0,
      repairCount: 0
    }
  },

  onShow() {
    this.setData({
      userInfo: getApp().globalData.userInfo
    });
    this.getStats();
  },

  getStats() {
    // 获取个人统计数据
    request.get('/user/stats').then(data => {
      this.setData({ stats: data });
    });
  },

  goMyApply() {
    wx.navigateTo({
      url: '/pages/my-apply/my-apply'
    });
  },

  goRepairList() {
    wx.navigateTo({
      url: '/pages/repair-list/repair-list'
    });
  },

  goAbout() {
    wx.showModal({
      title: '关于系统',
      content: '实验室设备管理系统 v1.0.0\n仅供校内师生使用。',
      showCancel: false
    });
  },

  handleLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          wx.clearStorageSync();
          getApp().globalData.isLoggedIn = false;
          getApp().globalData.userInfo = null;
          wx.reLaunch({
            url: '/pages/login/login'
          });
        }
      }
    });
  }
});
