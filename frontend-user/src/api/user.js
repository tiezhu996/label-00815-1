import request from './request'

/**
 * 获取当前用户信息
 */
export function getUserProfile() {
  return request.get('/student/profile')
}

/**
 * 更新用户资料
 * @param {Object} data - { nickname, email, vocabularyLevel, avatar }
 */
export function updateUserProfile(data) {
  return request.put('/student/profile', data)
}

/**
 * 修改密码
 * @param {Object} data - { oldPassword, newPassword }
 */
export function changePassword(data) {
  return request.put('/student/profile/password', data)
}
