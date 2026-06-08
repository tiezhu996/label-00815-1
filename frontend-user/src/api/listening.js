import request from './request'

/**
 * 获取听力材料列表（分页）
 * @param {Object} params - { current, size, keyword, levelId, categoryId }
 */
export function getListeningList(params) {
  return request.get('/student/listening', { params })
}

/**
 * 获取听力材料详情
 * @param {number|string} id
 */
export function getListeningDetail(id) {
  return request.get(`/student/listening/${id}`)
}

/**
 * 获取推荐听力材料
 */
export function getRecommendedListening() {
  return request.get('/student/listening/recommended')
}
