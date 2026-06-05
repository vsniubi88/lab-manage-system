import api from '../../utils/request'

export default {
  // 获取用户列表
  getList(params) {
    return api.get('/admin/users', { params })
  },
  
  // 新增用户
  add(data) {
    return api.post('/admin/users', data)
  },
  
  // 修改用户
  update(id, data) {
    return api.put(`/admin/users/${id}`, data)
  },
  
  // 删除用户
  delete(id) {
    return api.delete(`/admin/users/${id}`)
  },
  
  // 重置密码
  resetPassword(id, newPassword) {
    return api.put(`/admin/users/${id}/reset-password`, null, { params: { newPassword } })
  },
  
  // 更新状态
  updateStatus(id, status) {
    return api.put(`/admin/users/${id}/status`, null, { params: { status } })
  }
}
