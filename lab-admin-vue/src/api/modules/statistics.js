import api from '../index'

export default {
  // 获取仪表盘概览统计
  getDashboard() {
    return api.get('/admin/statistics/dashboard')
  },
  
  // 获取设备统计（状态分布等）
  getDeviceStats() {
    return api.get('/admin/statistics/devices')
  },
  
  // 获取借用统计
  getBorrowStats() {
    return api.get('/admin/statistics/borrows')
  },
  
  // 获取报修统计
  getRepairStats() {
    return api.get('/admin/statistics/repairs')
  },
  
  // 获取月度统计
  getMonthlyStats(year) {
    return api.get('/admin/statistics/monthly', { params: { year } })
  },
  
  // 获取设备使用排行
  getDeviceUsageRanking() {
    return api.get('/admin/statistics/device-usage')
  },
  
  // 获取实验室使用统计
  getLabUsageStats() {
    return api.get('/admin/statistics/lab-usage')
  }
}
