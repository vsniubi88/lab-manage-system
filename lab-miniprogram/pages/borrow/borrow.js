// pages/borrow/borrow.js
const request = require('../../utils/request');

Page({
  data: {
    deviceId: null,
    deviceName: '',
    userInfo: null,
    borrowDate: '',
    returnDate: '',
    reason: '',
    minDate: '',
    submitting: false
  },

  onLoad (options) {
    const now = new Date();
    const today = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;

    const updateData = {
      userInfo: getApp().globalData.userInfo,
      minDate: today
    };

    if (options.id) updateData.deviceId = options.id;
    if (options.name) updateData.deviceName = options.name;

    this.setData(updateData);
  },

  onDateChange (e) {
    const { type } = e.currentTarget.dataset;
    if (type === 'borrow') {
      this.setData({ borrowDate: e.detail.value });
    } else {
      this.setData({ returnDate: e.detail.value });
    }
  },

  selectDevice () {
    console.log('selectDevice clicked');
    wx.navigateTo({
      url: '/pages/devices/devices?mode=select',
      fail: (err) => {
        console.error('Navigation failed:', err);
      }
    });
  },

  onReasonInput (e) {
    this.setData({ reason: e.detail.value });
  },

  submitApply () {
    const { deviceId, deviceName, borrowDate, returnDate, reason } = this.data;

    if (!deviceName || !borrowDate || !returnDate || !reason) {
      return wx.showToast({ title: '请填写完整信息', icon: 'none' });
    }

    this.setData({ submitting: true });

    request.post('/applies', {
      device: { deviceId: deviceId },
      borrowTime: borrowDate,
      returnTime: returnDate,
      purpose: reason
    }).then(() => {
      wx.showToast({ title: '申请已提交' });
      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
    }).catch(() => {
      this.setData({ submitting: false });
    });
  }
});
