// pages/my-apply/my-apply.js
const request = require('../../utils/request');

Page({
  data: {
    list: [],
    status: '', // PENDING, APPROVED, REJECTED, PICKED_UP, RETURNED
    page: 0,
    size: 10,
    hasMore: true,
    loading: false,
    statusMap: {
      'PENDING': '待审核',
      'APPROVED': '已通过',
      'REJECTED': '已驳回',
      'PICKED_UP': '领用中',
      'RETURNED': '已归还',
      '待审核': '待审核',
      '已通过': '已通过',
      '已驳回': '已驳回',
      '已领用': '已领用',
      '已归还': '已归还'
    }
  },

  onLoad () {
    this.getList();
  },

  getList () {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });

    request.get('/applies/my/paged', {
      page: this.data.page,
      size: this.data.size,
      status: this.data.status || null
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

  switchTab (e) {
    const status = e.currentTarget.dataset.status;
    this.setData({
      status: status,
      page: 0,
      hasMore: true,
      list: []
    }, () => {
      this.getList();
    });
  },

  loadMore () {
    if (this.data.hasMore) {
      this.setData({ page: this.data.page + 1 }, () => {
        this.getList();
      });
    }
  },

  cancelApply (e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '提示',
      content: '确定要取消该申请吗？',
      success: (res) => {
        if (res.confirm) {
          request.delete(`/applies/${id}`).then(() => {
            wx.showToast({ title: '已取消' });
            this.setData({ page: 0, hasMore: true }, () => this.getList());
          });
        }
      }
    });
  }
});
