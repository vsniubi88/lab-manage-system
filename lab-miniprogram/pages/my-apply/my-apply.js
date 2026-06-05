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

  // 格式化时间
  formatTime (timeStr) {
    if (!timeStr) return '';
    const date = new Date(timeStr);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    return `${year}-${month}-${day} ${hours}:${minutes}`;
  },

  // 格式化日期
  formatDate (dateStr) {
    if (!dateStr) return '';
    const date = new Date(dateStr);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  },

  getList () {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });

    request.get('/applies/my/paged', {
      page: this.data.page,
      size: this.data.size,
      status: this.data.status || null
    }).then(res => {
      // 格式化时间字段
      const formattedList = res.content.map(item => {
        return {
          ...item,
          createTime: this.formatTime(item.createTime),
          approveTime: this.formatTime(item.approveTime),
          firstApproveTime: this.formatTime(item.firstApproveTime),
          secondApproveTime: this.formatTime(item.secondApproveTime),
          borrowTime: this.formatDate(item.borrowTime),
          returnTime: this.formatDate(item.returnTime)
        };
      });
      this.setData({
        list: this.data.page === 0 ? formattedList : [...this.data.list, ...formattedList],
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
