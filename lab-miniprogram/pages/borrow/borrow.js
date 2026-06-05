// pages/borrow/borrow.js
const request = require('../../utils/request');

Page({
  data: {
    deviceId: null,
    deviceName: '',
    deviceTypeCategory: '',
    userInfo: null,
    borrowDate: '',
    returnDate: '',
    borrowDateISO: '',
    returnDateISO: '',
    reason: '',
    minDate: '',
    submitting: false
  },

  onLoad (options) {
    const now = new Date();
    // 格式化当前时间为 ISO 格式（YYYY-MM-DDTHH:MM:SS）
    const formatISODateTime = (date) => {
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}T${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}:00`;
    };
    
    const currentISODateTime = formatISODateTime(now);

    const app = getApp();
    const updateData = {
      userInfo: app.globalData.userInfo,
      minDate: currentISODateTime
    };

    if (options.id) updateData.deviceId = options.id;
    if (options.name) updateData.deviceName = options.name;
    if (options.category) updateData.deviceTypeCategory = options.category;

    this.setData(updateData);
  },

  onShow () {
    // 检查全局变量中是否有选择的设备信息
    const app = getApp();
    if (app.globalData.selectedDevice) {
      this.setData({
        deviceId: app.globalData.selectedDevice.deviceId,
        deviceName: app.globalData.selectedDevice.deviceName,
        deviceTypeCategory: app.globalData.selectedDevice.deviceTypeCategory
      });
      // 重置全局变量
      app.globalData.selectedDevice = null;
    }
  },

  onDateChange (e) {
    const { type } = e.currentTarget.dataset;
    const dateStr = e.detail.value;
    // 转换为显示格式（YYYY-MM-DD）
    const displayDate = dateStr;
    // 转换为 ISO 格式用于后续提交（添加默认时间）
    const isoDateTime = `${dateStr}T00:00:00`;
    
    if (type === 'borrow') {
      this.setData({ 
        borrowDate: displayDate,
        borrowDateISO: isoDateTime
      });
    } else {
      this.setData({ 
        returnDate: displayDate,
        returnDateISO: isoDateTime
      });
    }
  },

  selectDevice () {
    console.log('selectDevice clicked');
    // 存储选择模式到全局变量
    getApp().globalData.deviceSelectMode = true;
    wx.switchTab({
      url: '/pages/devices/devices',
      fail: (err) => {
        console.error('Navigation failed:', err);
      }
    });
  },

  onReasonInput (e) {
    this.setData({ reason: e.detail.value });
  },

  submitApply () {
    // 防止重复提交
    if (this.data.submitting) {
      return;
    }

    const { deviceId, deviceName, deviceTypeCategory, borrowDate, returnDate, borrowDateISO, returnDateISO, reason } = this.data;

    // 根据设备类型验证必填信息
    if (!deviceName || !borrowDate || !reason) {
      return wx.showToast({ title: '请填写完整信息', icon: 'none' });
    }

    // 非易耗品需要填写归还时间
    if (deviceTypeCategory !== 'consumables' && !returnDate) {
      return wx.showToast({ title: '请填写归还时间', icon: 'none' });
    }

    this.setData({ submitting: true });

    // 使用存储的 ISO 格式日期时间
    const borrowTime = borrowDateISO || borrowDate;
    const returnTime = returnDateISO || returnDate;

    const applyData = {
      device: { deviceId: deviceId },
      borrowTime: borrowTime,
      purpose: reason
    };

    // 非易耗品添加归还时间
    if (deviceTypeCategory !== 'consumables') {
      applyData.returnTime = returnTime;
    }

    request.post('/applies', applyData).then(() => {
      this.setData({ submitting: false });
      const successMessage = deviceTypeCategory === 'consumables' ? '领用成功' : '申请已提交';
      wx.showToast({ title: successMessage });
      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
    }).catch((error) => {
      this.setData({ submitting: false });
      wx.showToast({ title: error.message || '操作失败', icon: 'none' });
    });
  }
});
