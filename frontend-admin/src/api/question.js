import request from './request'

/**
 * 分页查询测试题列表
 * @param {Object} params - { current, size, keyword, type, materialType, materialId, difficulty }
 */
export function getQuestionList(params) {
  return request.get('/admin/questions', { params })
}

/**
 * 获取测试题详情
 * @param {number} id
 */
export function getQuestionDetail(id) {
  return request.get(`/admin/questions/${id}`)
}

/**
 * 新增测试题
 * @param {Object} data - { content, type, options, answer, explanation, materialType, materialId, difficulty, score }
 */
export function createQuestion(data) {
  return request.post('/admin/questions', data)
}

/**
 * 更新测试题
 * @param {number} id
 * @param {Object} data
 */
export function updateQuestion(id, data) {
  return request.put(`/admin/questions/${id}`, data)
}

/**
 * 删除测试题
 * @param {number} id
 */
export function deleteQuestion(id) {
  return request.delete(`/admin/questions/${id}`)
}

/**
 * 批量删除测试题
 * @param {Object} data - { ids: [] }
 */
export function batchDeleteQuestions(data) {
  return request.delete('/admin/questions/batch', { data })
}

/**
 * 批量导入测试题
 * @param {FormData} formData
 */
export function importQuestions(formData) {
  return request.post('/admin/questions/import', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}
