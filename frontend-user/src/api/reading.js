import request from './request'

/**
 * 获取阅读材料列表（分页）
 * @param {Object} params - { current, size, keyword, levelId, categoryId }
 */
export function getReadingList(params) {
  return request.get('/student/reading', { params })
}

/**
 * 获取阅读材料详情
 * @param {number|string} id
 */
export function getReadingDetail(id) {
  return request.get(`/student/reading/${id}`)
}

/**
 * 获取推荐阅读材料
 */
export function getRecommendedReading() {
  return request.get('/student/reading/recommended')
}
