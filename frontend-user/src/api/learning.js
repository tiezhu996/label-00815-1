import request from './request'

/**
 * 提交学习记录
 * @param {Object} data - { materialType, materialId, progress, duration }
 */
export function submitLearningRecord(data) {
  return request.post('/student/learning/record', data)
}

/**
 * 获取单篇材料的学习状态
 * @param {string} materialType - 'READING' | 'LISTENING'
 * @param {number|string} materialId
 */
export function getLearningStatus(materialType, materialId) {
  return request.get('/student/learning/status', { params: { materialType, materialId } })
}

/**
 * 取消已读/已听（重置进度）
 */
export function cancelLearningRecord(materialType, materialId) {
  return request.delete('/student/learning/record', { params: { materialType, materialId } })
}

/**
 * 获取学习概览统计
 */
export function getLearningOverview() {
  return request.get('/student/learning/overview')
}

/**
 * 获取最近学习记录
 * @param {Object} params - { current, size }
 */
export function getRecentLearning(params) {
  return request.get('/student/learning/recent', { params })
}

/**
 * 获取打卡统计
 */
export function getCheckinStats() {
  return request.get('/student/checkin/stats')
}
