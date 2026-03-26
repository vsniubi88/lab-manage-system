// pages/devices/devices.js
const request = require('../../utils/request');

Page({
  data: {
    devices: [],
    deviceTypes: [],
    typeId: 0,
    keyword: '',
    page: 0,
    size: 10,
    hasMore: true,
    loading: false,
    refreshing: false,
    searchFocus: false,
    mode: 'view' // view or select
  },

  onLoad (options) {
    if (options.typeId) this.setData({ typeId: options.typeId });
    if (options.focus) this.setData({ searchFocus: true });
    if (options.mode) this.setData({ mode: options.mode });

    this.getDeviceTypes();
    this.onRefresh();
  },

  getDeviceTypes () {
    request.get('/device-types').then(data => {
      this.setData({ deviceTypes: data });
    });
  },

  getDeviceList () {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });

    const params = {
      page: this.data.page,
      size: this.data.size,
      deviceName: this.data.keyword
    };
    if (this.data.typeId != 0) {
      params.typeId = this.data.typeId;
    }

    request.get('/devices', params).then(res => {
      const list = res.content;
      this.setData({
        devices: this.data.page === 0 ? list : [...this.data.devices, ...list],
        hasMore: !res.last,
        loading: false,
        refreshing: false
      });
    }).catch(() => {
      this.setData({ loading: false, refreshing: false });
    });
  },

  onSearch (e) {
    this.setData({
      keyword: e.detail.value,
      page: 0,
      hasMore: true
    }, () => {
      this.getDeviceList();
    });
  },

  filterType (e) {
    const id = e.currentTarget.dataset.id;
    this.setData({
      typeId: id,
      page: 0,
      hasMore: true
    }, () => {
      this.getDeviceList();
    });
  },

  loadMore () {
    if (this.data.hasMore) {
      this.setData({ page: this.data.page + 1 }, () => {
        this.getDeviceList();
      });
    }
  },

  onRefresh () {
    this.setData({
      page: 0,
      hasMore: true,
      refreshing: true
    }, () => {
      this.getDeviceList();
    });
  },

  goDetail (e) {
    const { id, name, status } = e.currentTarget.dataset;

    if (this.data.mode === 'select') {
      if (status !== '正常') {
        return wx.showToast({ title: '该设备当前不可借用', icon: 'none' });
      }
      const pages = getCurrentPages();
      const prevPage = pages[pages.length - 2];
      prevPage.setData({
        deviceId: id,
        deviceName: name
      });
      wx.navigateBack();
    } else {
      wx.navigateTo({
        url: `/pages/device-detail/device-detail?id=${id}`
      });
    }
  }
});
