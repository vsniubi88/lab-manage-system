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
    if (this.data.device.image) {
      wx.previewImage({
        urls: [this.data.device.image]
      });
    }
  },

  goBorrow() {
    wx.navigateTo({
      url: `/pages/borrow/borrow?id=${this.data.device.deviceId}&name=${this.data.device.deviceName}`
    });
  },

  goRepair() {
    wx.navigateTo({
      url: `/pages/repair/repair?id=${this.data.device.deviceId}&name=${this.data.device.deviceName}`
    });
  }
});
