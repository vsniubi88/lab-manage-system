// pages/repair/repair.js
const request = require('../../utils/request');

Page({
  data: {
    deviceId: null,
    deviceName: '',
    description: '',
    submitting: false
  },

  onLoad (options) {
    this.setData({
      deviceId: options.id,
      deviceName: options.name
    });
  },

  onDescInput (e) {
    this.setData({ description: e.detail.value });
  },

  submitRepair () {
    const { deviceId, description } = this.data;
    if (!description) {
      return wx.showToast({ title: '请输入故障描述', icon: 'none' });
    }

    this.setData({ submitting: true });
    request.post('/repairs', {
      device: { deviceId: deviceId },
      description: description
    }).then(() => {
      wx.showToast({ title: '已提交报修' });
      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
    }).catch(() => {
      this.setData({ submitting: false });
    });
  }
});
