import api from '../../utils/request'

export default {
  // 获取实验室列表
  getList() {
    return api.get('/admin/labs')
  },
  
  // 新增实验室
  add(data) {
    return api.post('/admin/labs', data)
  },
  
  // 修改实验室
  update(id, data) {
    return api.put(`/admin/labs/${id}`, data)
  },
  
  // 删除实验室
  delete(id) {
    return api.delete(`/admin/labs/${id}`)
  }
}
