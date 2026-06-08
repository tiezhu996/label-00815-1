import request from './request'

/**
 * 分页查询阅读材料列表
 * @param {Object} params - { current, size, keyword, levelId, categoryId, status }
 */
export function getReadingList(params) {
  return request.get('/admin/reading', { params })
}

/**
 * 获取阅读材料详情
 * @param {number} id
 */
export function getReadingDetail(id) {
  return request.get(`/admin/reading/${id}`)
}

/**
 * 新增阅读材料
 * @param {Object} data - { title, content, summary, levelId, categoryId, wordCount, difficulty }
 */
export function createReading(data) {
  return request.post('/admin/reading', data)
}

/**
 * 更新阅读材料
 * @param {number} id
 * @param {Object} data
 */
export function updateReading(id, data) {
  return request.put(`/admin/reading/${id}`, data)
}

/**
 * 删除阅读材料
 * @param {number} id
 */
export function deleteReading(id) {
  return request.delete(`/admin/reading/${id}`)
}

/**
 * 发布阅读材料
 * @param {number} id
 */
export function publishReading(id) {
  return request.put(`/admin/reading/${id}/publish`)
}

/**
 * 下架阅读材料
 * @param {number} id
 */
export function unpublishReading(id) {
  return request.put(`/admin/reading/${id}/unpublish`)
}
