import api from '../../utils/request'

export default {
  // 获取设备列表
  getList(params) {
    return api.get('/admin/devices', { params })
  },
  
  // 获取设备详情
  getById(id) {
    return api.get(`/admin/devices/${id}`)
  },
  
  // 新增设备
  add(data) {
    return api.post('/admin/devices', data)
  },
  
  // 修改设备
  update(id, data) {
    return api.put(`/admin/devices/${id}`, data)
  },
  
  // 删除设备
  delete(id) {
    return api.delete(`/admin/devices/${id}`)
  },
  
  // 获取所有设备类型
  getTypes() {
    return api.get('/admin/device-types')
  },
  
  // 获取所有实验室
  getLabs() {
    return api.get('/admin/labs')
  },
  
  // 获取所有管理者
  getManagers() {
    return api.get('/admin/users/role/ROLE_MANAGER')
  },

  // 更新设备库存
  updateStock(deviceId, stock) {
    return api.put(`/admin/devices/${deviceId}/stock`, null, { params: { stock } })
  },

  // 检查设备编号是否存在
  checkDeviceCode(params) {
    return api.get('/admin/devices/check-device-code', { params })
  }
}
