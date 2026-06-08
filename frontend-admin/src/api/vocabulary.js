import request from './request'

/**
 * 分页查询词汇列表
 * @param {Object} params - { current, size, keyword, levelId, status }
 */
export function getVocabularyList(params) {
  return request.get('/admin/vocabulary', { params })
}

/**
 * 获取词汇详情
 * @param {number} id
 */
export function getVocabularyDetail(id) {
  return request.get(`/admin/vocabulary/${id}`)
}

/**
 * 新增词汇
 * @param {Object} data - { word, phonetic, translation, definition, exampleSentence, levelId, categoryId }
 */
export function createVocabulary(data) {
  return request.post('/admin/vocabulary', data)
}

/**
 * 更新词汇
 * @param {number} id
 * @param {Object} data
 */
export function updateVocabulary(id, data) {
  return request.put(`/admin/vocabulary/${id}`, data)
}

/**
 * 删除词汇
 * @param {number} id
 */
export function deleteVocabulary(id) {
  return request.delete(`/admin/vocabulary/${id}`)
}

/**
 * 批量审核词汇
 * @param {Object} data - { ids: [], status: 'APPROVED' | 'REJECTED' }
 */
export function batchAuditVocabulary(data) {
  return request.put('/admin/vocabulary/batch-audit', data)
}

/**
 * 导入词汇 (Excel/CSV)
 * @param {FormData} formData
 */
export function importVocabulary(formData) {
  return request.post('/admin/vocabulary/import', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}
