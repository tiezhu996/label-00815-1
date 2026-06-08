import request from './request'

/**
 * 分页查询用户列表
 * @param {Object} params - { current, size, keyword, status, role }
 */
export function getUserList(params) {
  return request.get('/admin/users', { params })
}

/**
 * 获取用户详情
 * @param {number} id
 */
export function getUserDetail(id) {
  return request.get(`/admin/users/${id}`)
}

/**
 * 新增用户
 * @param {Object} data - { username, password, nickname, email, role, status }
 */
export function createUser(data) {
  return request.post('/admin/users', data)
}

/**
 * 更新用户
 * @param {number} id
 * @param {Object} data
 */
export function updateUser(id, data) {
  return request.put(`/admin/users/${id}`, data)
}

/**
 * 删除用户
 * @param {number} id
 */
export function deleteUser(id) {
  return request.delete(`/admin/users/${id}`)
}

/**
 * 切换用户状态 (启用/禁用)
 * @param {number} id
 * @param {string} status - 'ACTIVE' | 'DISABLED'
 */
export function toggleUserStatus(id, status) {
  return request.put(`/admin/users/${id}/status`, { status })
}

/**
 * 重置用户密码
 * @param {number} id
 */
export function resetPassword(id) {
  return request.put(`/admin/users/${id}/reset-password`)
}
