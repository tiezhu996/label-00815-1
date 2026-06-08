import request from './request'

/**
 * 用户登录
 * @param {Object} data - { username, password }
 * @returns {Promise} { token, userId, username, nickname, role }
 */
export function login(data) {
  return request.post('/auth/login', data)
}

/**
 * 用户注册
 * @param {Object} data - { username, password, nickname, email, vocabularyLevel }
 * @returns {Promise}
 */
export function register(data) {
  return request.post('/auth/register', data)
}
