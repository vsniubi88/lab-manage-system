// pages/devices/devices.js
const request = require('../../utils/request');

Page({
  data: {
    devices: [],
    labs: [],
    selectedLabId: 0,
    typeId: 0,
    category: '',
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
    this.handleFilter();
    
    if (options.typeId) this.setData({ typeId: options.typeId });
    if (options.focus) {
      this.setData({ searchFocus: true });
      // 确保输入框获得焦点，使用nextTick确保页面渲染完成
      wx.nextTick(() => {
        wx.createSelectorQuery().select('#searchInput').context(function(res) {
          if (res && res.context) {
            res.context.focus();
          }
        }).exec();
      });
    }
    if (options.mode) this.setData({ mode: options.mode });

    this.getLabs();
    this.onRefresh();
  },

  onShow () {
    // 每次显示页面时都检查过滤器
    this.handleFilter();
  },

  handleFilter () {
    // 检查全局变量中的选择模式
    const app = getApp();
    if (app.globalData.deviceSelectMode) {
      this.setData({ mode: 'select' });
      // 重置全局变量
      app.globalData.deviceSelectMode = false;
    }

    // 检查全局变量中的设备过滤器
    if (app.globalData.deviceFilter) {
      const filter = app.globalData.deviceFilter;
      if (filter.category) this.setData({ category: filter.category });
      if (filter.status) this.setData({ status: filter.status });
      // 重置全局变量
      app.globalData.deviceFilter = null;
      // 重新加载数据
      this.onRefresh();
    }
  },

  getLabs () {
    request.get('/devices/labs').then(res => {
      console.log('获取实验室列表成功:', res);
      this.setData({ labs: res });
    }).catch((error) => {
      console.error('获取实验室列表失败:', error);
    });
  },

  getDeviceList () {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });

    const params = {
      page: this.data.page,
      size: this.data.size
    };
    // 只在有搜索关键词时才传递 deviceName 参数
    if (this.data.keyword && this.data.keyword.trim()) {
      params.deviceName = this.data.keyword.trim();
    }
    if (this.data.category) {
      params.deviceTypeCategory = this.data.category;
    }
    if (this.data.selectedLabId && this.data.selectedLabId !== 0) {
      params.labId = this.data.selectedLabId;
    }

    request.get('/devices', params).then(res => {
      console.log('获取设备列表成功:', res);
      
      try {
        // 检查响应结构
        if (res && typeof res === 'object') {
          // 处理不同的响应结构
          if (res.content) {
            // 标准 Page 结构
            const list = res.content || [];
            this.setData({
              devices: this.data.page === 0 ? list : [...this.data.devices, ...list],
              hasMore: !res.last,
              loading: false,
              refreshing: false
            });
          } else if (Array.isArray(res)) {
            // 直接返回数组的情况
            this.setData({
              devices: this.data.page === 0 ? res : [...this.data.devices, ...res],
              hasMore: false, // 数组没有分页信息
              loading: false,
              refreshing: false
            });
          } else {
            // 其他异常情况
            console.error('响应数据结构异常:', res);
            this.setData({
              devices: [],
              hasMore: false,
              loading: false,
              refreshing: false
            });
          }
        } else {
          console.error('响应数据类型异常:', typeof res);
          this.setData({
            devices: [],
            hasMore: false,
            loading: false,
            refreshing: false
          });
        }
      } catch (error) {
        console.error('处理响应时出错:', error);
        this.setData({
          devices: [],
          hasMore: false,
          loading: false,
          refreshing: false
        });
      }
    }).catch((error) => {
      console.error('获取设备列表失败:', error);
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

  onInput (e) {
    this.setData({
      keyword: e.detail.value
    });
  },

  clearSearch () {
    this.setData({
      keyword: '',
      page: 0,
      hasMore: true
    }, () => {
      this.getDeviceList();
    });
  },

  onInputFocus () {
    // 确保输入框获得焦点
    this.setData({ searchFocus: true });
  },

  onSearchBoxTap () {
    // 点击搜索框时，让输入框获得焦点
    wx.createSelectorQuery().select('#searchInput').context(function(res) {
      if (res && res.context) {
        res.context.focus();
      }
    }).exec();
  },

  filterCategory (e) {
    const category = e.currentTarget.dataset.category;
    this.setData({
      category: category,
      page: 0,
      hasMore: true
    }, () => {
      this.getDeviceList();
    });
  },



  // 实验室筛选方法
  filterLab (e) {
    const labId = e.currentTarget.dataset.labId;
    this.setData({
      selectedLabId: parseInt(labId),
      page: 0,
      hasMore: true
    }, () => {
      this.getDeviceList();
    });
  },

  getCategoryLabel (category) {
    const map = {
      'fixed': '固定设备',
      'state': '国资设备',
      'instrument': '仪器仪表',
      'consumables': '易耗品'
    };
    return map[category] || '未知';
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
    const { id, name, status, category } = e.currentTarget.dataset;

    if (this.data.mode === 'select') {
      if (status !== '正常') {
        return wx.showToast({ title: '该设备当前不可借用', icon: 'none' });
      }
      if (category === 'fixed') {
        return wx.showToast({ title: '固定设备不可外借', icon: 'none' });
      }
      // 使用全局变量存储选择的设备信息
      const app = getApp();
      app.globalData.selectedDevice = {
        deviceId: id,
        deviceName: name,
        deviceTypeCategory: category
      };
      wx.switchTab({
        url: '/pages/borrow/borrow'
      });
    } else {
      wx.navigateTo({
        url: `/pages/device-detail/device-detail?id=${id}`
      });
    }
  }
});
