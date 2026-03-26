// pages/repair-list/repair-list.js
const request = require('../../utils/request');

Page({
  data: {
    list: [],
    page: 0,
    size: 10,
    hasMore: true,
    loading: false,
    statusMap: {
      '待处理': '待处理',
      '维修中': '维修中',
      '已修复': '已修复',
      '报废': '报废'
    }
  },

  onLoad () {
    this.getList();
  },

  getList () {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });

    request.get('/repairs/my/paged', {
      page: this.data.page,
      size: this.data.size
    }).then(res => {
      this.setData({
        list: this.data.page === 0 ? res.content : [...this.data.list, ...res.content],
        hasMore: !res.last,
        loading: false
      });
    }).catch(() => {
      this.setData({ loading: false });
    });
  },

  loadMore () {
    if (this.data.hasMore) {
      this.setData({ page: this.data.page + 1 }, () => {
        this.getList();
      });
    }
  }
});
