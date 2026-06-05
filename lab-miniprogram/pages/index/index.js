// pages/index/index.js
const request = require('../../utils/request');

Page({
  data: {
    categories: [
      { id: 'instrument', name: '仪器仪表', icon: '/images/cat-elec.png' },
      { id: 'fixed', name: '固定设备', icon: '/images/cat-measure.png' },
      { id: 'state', name: '国资设备', icon: '/images/cat-mech.png' },
      { id: 'consumables', name: '易耗品', icon: '/images/cat-tools.png' }
    ]
  },

  onLoad () {
    this.checkLogin();
  },

  checkLogin () {
    const token = wx.getStorageSync('token');
    if (!token) {
      wx.reLaunch({
        url: '/pages/login/login'
      });
    }
  },

  goSearch () {
    wx.navigateTo({
      url: '/pages/devices/devices?focus=true'
    });
  },

  goBorrow() {
    wx.switchTab({
      url: '/pages/borrow/borrow'
    });
  },

  goDevices(e) {
    const { cid, status } = e.currentTarget.dataset;
    getApp().globalData.deviceFilter = { category: cid, status: status };
    wx.switchTab({ url: `/pages/devices/devices?category=${cid}` });
  },
  goRepair() {
    wx.navigateTo({
      url: '/pages/repair/repair'
    });
  },

  goMyApply () {
    wx.navigateTo({
      url: '/pages/my-apply/my-apply'
    });
  },

  goLabs () {
    wx.showToast({
      title: '正在建设中',
      icon: 'none'
    });
  }
});