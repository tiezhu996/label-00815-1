import request from './request'

/**
 * 获取分类选项（下拉筛选使用）
 * @param {string} type - 'READING' | 'LISTENING' | 'VOCABULARY'
 */
export function getCategoryOptions(type) {
  return request.get('/student/categories/options', { params: { type } })
}
