import api from '../../utils/request'

export default {
  // 分页获取申请列表
  getList (params) {
    return api.get('/admin/applies', { params })
  },

  // 根据状态获取申请列表
  getByStatus (status) {
    return api.get(`/admin/applies/status/${status}`)
  },

  // 通过审核
  approve (id, remark) {
    return api.post(`/admin/applies/${id}/approve`, null, { params: { remark } })
  },

  // 驳回审核
  reject (id, remark) {
    return api.post(`/admin/applies/${id}/reject`, null, { params: { remark } })
  },

  // 确认领用
  pickup (id) {
    return api.post(`/admin/applies/${id}/pickup`)
  },

  // 确认归还
  returnDevice (id) {
    return api.post(`/admin/applies/${id}/return`)
  }
}
