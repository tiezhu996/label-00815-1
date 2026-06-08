import request from './request'

/**
 * 收藏词汇
 * @param {Object} params - { vocabularyId, note }
 */
export function addFavorite(params) {
  return request.post('/student/favorites', null, { params })
}

/**
 * 取消收藏
 * @param {number|string} id - 收藏记录 ID
 */
export function removeFavorite(id) {
  return request.delete(`/student/favorites/${id}`)
}

/**
 * 获取收藏词汇列表
 * @param {Object} params - { current, size, mastered }
 */
export function getFavoriteList(params) {
  return request.get('/student/favorites', { params })
}

/**
 * 标记词汇掌握状态
 * @param {number|string} id - 收藏记录 ID
 * @param {boolean} mastered
 */
export function toggleMastered(id, mastered) {
  return request.put(`/student/favorites/${id}/mastered`, null, { params: { mastered } })
}
