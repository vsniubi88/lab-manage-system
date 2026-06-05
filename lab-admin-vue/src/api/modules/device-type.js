import api from '../../utils/request'

export default {
  // 获取设备类型列表
  getList() {
    return api.get('/admin/device-types')
  },
  
  // 新增设备类型
  add(data) {
    return api.post('/admin/device-types', data)
  },
  
  // 修改设备类型
  update(id, data) {
    return api.put(`/admin/device-types/${id}`, data)
  },
  
  // 删除设备类型
  delete(id) {
    return api.delete(`/admin/device-types/${id}`)
  }
}
