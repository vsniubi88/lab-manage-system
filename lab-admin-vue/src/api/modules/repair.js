import api from '../../utils/request'

export default {
  // 获取报修列表
  getList(params) {
    return api.get('/admin/repairs', { params })
  },
  
  // 受理报修
  handle(id) {
    return api.post(`/admin/repairs/${id}/handle`)
  },
  
  // 完成报修
  complete(id) {
    return api.post(`/admin/repairs/${id}/complete`)
  },
  
  // 报废设备 (无法修复)
  scrap(id) {
    return api.post(`/admin/repairs/${id}/cannot-fix`)
  },
  
  // 删除报修记录
  delete(id) {
    return api.delete(`/admin/repairs/${id}`)
  }
}
