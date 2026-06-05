import api from '../../utils/request'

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
  
  // 获取指定日期范围的借用统计
  getBorrowStatsByDateRange(startDate, endDate) {
    return api.get('/admin/statistics/borrows/by-date-range', { params: { startDate, endDate } })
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
  },
  
  // 清空缓存
  clearCache() {
    return api.post('/admin/statistics/clear-cache')
  }
}
