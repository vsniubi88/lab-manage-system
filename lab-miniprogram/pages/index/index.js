// pages/index/index.js
const request = require('../../utils/request');

Page({
  data: {
    categories: [
      { id: 1, name: '电子仪器', icon: '/images/cat-elec.png' },
      { id: 2, name: '测量工具', icon: '/images/cat-measure.png' },
      { id: 3, name: '机械设备', icon: '/images/cat-mech.png' },
      { id: 4, name: '实验耗材', icon: '/images/cat-tools.png' }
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

  // index.js 修改
  goDevices(e) {
    const { cid, status } = e.currentTarget.dataset;
    getApp().globalData.deviceFilter = { typeId: cid, status: status };
    wx.switchTab({ url: '/pages/devices/devices' });
  }, // <-- 这里现在已经有了正确的逗号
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