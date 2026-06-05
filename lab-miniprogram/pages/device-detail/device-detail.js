// pages/device-detail/device-detail.js
const request = require('../../utils/request');

Page({
  data: {
    device: null
  },

  onLoad(options) {
    const id = options.id;
    if (id) {
      this.getDetail(id);
    }
  },

  getDetail(id) {
    wx.showLoading({ title: '加载中' });
    request.get(`/devices/${id}`).then(data => {
      this.setData({ device: data });
      wx.hideLoading();
    }).catch(() => {
      wx.hideLoading();
    });
  },

  previewImage() {
    if (this.data.device.imageUrl) {
      wx.previewImage({
        urls: [this.data.device.imageUrl]
      });
    }
  },

  goBorrow() {
    if (!this.data.device) {
      return wx.showToast({ title: '设备信息加载失败', icon: 'none' });
    }
    if (this.data.device.status !== '正常') {
      return wx.showToast({ title: '设备当前不可借用', icon: 'none' });
    }
    if (this.data.device.deviceTypeCategory === 'fixed') {
      return wx.showToast({ title: '固定设备不可外借', icon: 'none' });
    }
    // 使用全局变量存储选择的设备信息
    const app = getApp();
    app.globalData.selectedDevice = {
      deviceId: this.data.device.deviceId,
      deviceName: this.data.device.deviceName,
      deviceTypeCategory: this.data.device.deviceTypeCategory
    };
    // 使用switchTab跳转到tabBar页面
    wx.switchTab({
      url: '/pages/borrow/borrow',
      fail: (err) => {
        console.error('跳转失败:', err);
        wx.showToast({ title: '跳转失败，请重试', icon: 'none' });
      }
    });
  },

  goRepair() {
    wx.navigateTo({
      url: `/pages/repair/repair?id=${this.data.device.deviceId}&name=${this.data.device.deviceName}`
    });
  }
});
