import request from './request'

/**
 * 管理员登录
 * @param {Object} data - { username, password }
 * @returns {Promise} { token, userId, username, nickname, role }
 */
export function login(data) {
  return request.post('/auth/login', data)
}

/**
 * 管理员注册
 * @param {Object} data - { username, password, nickname, email }
 */
export function register(data) {
  return request.post('/auth/register', data)
}

/**
 * 获取当前用户信息
 */
export function getUserInfo() {
  return request.get('/auth/info')
}

/**
 * 退出登录
 */
export function logout() {
  return request.post('/auth/logout')
}

/**
 * 修改密码
 * @param {Object} data - { oldPassword, newPassword }
 */
export function changePassword(data) {
  return request.put('/auth/password', data)
}
