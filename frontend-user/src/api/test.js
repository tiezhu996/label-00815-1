import request from './request'

/**
 * 获取测试题目
 * @param {Object} params - { materialType, materialId }
 */
export function getTestQuestions(params) {
  return request.get('/student/test/questions', { params })
}

/**
 * 提交测试答案
 * @param {Object} data - { materialType, materialId, answers: [{ questionId, answer }], timeSpent }
 */
export function submitTest(data) {
  return request.post('/student/test/submit', data)
}

/**
 * 查询是否已完成某材料的测试
 * @param {string} materialType
 * @param {number|string} materialId
 */
export function getTestStatus(materialType, materialId) {
  return request.get('/student/test/status', { params: { materialType, materialId } })
}

/**
 * 保存测试记录（mock 测试用）
 * @param {Object} data - { materialType, materialId, totalScore, earnedScore, totalQuestions, correctCount, answers, timeSpent }
 */
export function saveTestRecord(data) {
  return request.post('/student/test/record', data)
}

/**
 * 获取最近测试记录
 * @param {Object} params - { current, size }
 */
export function getTestRecords(params) {
  return request.get('/student/test/records', { params })
}
