import axios from 'axios'
import { ElMessage } from 'element-plus'
import nprogress from 'nprogress'
import 'nprogress/nprogress.css'

// 开发环境配置
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    nprogress.start()
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    nprogress.done()
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    nprogress.done()
    const { code, data, msg } = response.data
    if (code === 200) {
      return response.data
    } else {
      ElMessage.error(msg || '请求失败')
      return Promise.reject(new Error(msg || '请求失败'))
    }
  },
  error => {
    nprogress.done()
    let message = '网络错误'
    if (error.response) {
      if (error.response.status === 401 || error.response.status === 403) {
        message = '登录状态过期，请重新登录'
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        window.location.href = '/login'
      } else {
        message = error.response.data.msg || '服务器内部错误'
      }
    }
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default request
