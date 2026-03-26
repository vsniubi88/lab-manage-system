/**
 * 封装微信小程序请求工具类
 */
const BASE_URL = 'http://localhost:8081'; // 实际开发时替换为合法域名
const API_PREFIX = '/api/mini';

const request = (options) => {
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('token');

    // 修复后的路径拼接逻辑
    const url = options.url.startsWith('/auth')
      ? `${BASE_URL}/api${options.url}`
      : options.url.startsWith('/api')
        ? `${BASE_URL}${options.url}`
        : `${BASE_URL}${API_PREFIX}${options.url}`;

    // 清理 data 中的 null 或 undefined
    if (options.data) {
      Object.keys(options.data).forEach(key => {
        if (options.data[key] === null || options.data[key] === undefined || options.data[key] === 'null') {
          delete options.data[key];
        }
      });
    }

    wx.request({
      url: url,
      method: options.method || 'GET',
      data: options.data,
      header: {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : '',
        ...options.header
      },
      success: (res) => {
        const { statusCode, data } = res;
        if (statusCode >= 200 && statusCode < 300) {
          if (data.code === 200) {
            resolve(data.data);
          } else {
            wx.showToast({
              title: data.msg || '请求失败',
              icon: 'none'
            });
            reject(data);
          }
        } else if (statusCode === 401) {
          wx.removeStorageSync('token');
          wx.removeStorageSync('userInfo');
          wx.navigateTo({
            url: '/pages/login/login'
          });
          reject(res);
        } else {
          wx.showToast({
            title: '系统错误',
            icon: 'none'
          });
          reject(res);
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '网络异常',
          icon: 'none'
        });
        reject(err);
      }
    });
  });
};

module.exports = {
  get: (url, data, header) => request({ url, method: 'GET', data, header }),
  post: (url, data, header) => request({ url, method: 'POST', data, header }),
  put: (url, data, header) => request({ url, method: 'PUT', data, header }),
  delete: (url, data, header) => request({ url, method: 'DELETE', data, header }),
  BASE_URL
};