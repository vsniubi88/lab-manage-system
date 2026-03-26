import request from '../../utils/request'

export function login (data) {
  return request({
    url: '/../auth/login', // 修正 baseURL 是 /api/admin，所以这里需要回退到 /api/auth
    method: 'post',
    data
  })
}

export function logout () {
  return request({
    url: '/../auth/logout',
    method: 'post'
  })
}
