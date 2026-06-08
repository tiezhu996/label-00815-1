import request from './request'

/**
 * 获取仪表盘统计概览
 * @returns {Promise} { totalUsers, totalVocabulary, totalReading, totalListening }
 */
export function getStatistics() {
  return request.get('/admin/dashboard/statistics')
}

/**
 * 获取每日活跃用户数据 (折线图)
 * @param {Object} params - { days: 30 }
 */
export function getDailyActiveUsers(params) {
  return request.get('/admin/dashboard/daily-active', { params })
}

/**
 * 获取各等级学习完成率 (饼图)
 */
export function getLevelCompletion() {
  return request.get('/admin/dashboard/level-completion')
}

/**
 * 获取测试成绩分布 (柱状图)
 */
export function getScoreDistribution() {
  return request.get('/admin/dashboard/score-distribution')
}

/**
 * 获取最近活动日志
 * @param {Object} params - { size: 10 }
 */
export function getRecentActivities(params) {
  return request.get('/admin/dashboard/activities', { params })
}

export function getTodayCheckinCount() {
  return request.get('/admin/dashboard/checkin-today')
}
