import request from './request'

/**
 * 精确搜索词汇
 * @param {string} word
 */
export function searchVocabulary(word) {
  return request.get('/student/vocabulary/search', { params: { word } })
}

/**
 * 模糊搜索词汇
 * @param {string} keyword
 * @param {number} limit
 */
export function fuzzySearchVocabulary(keyword, limit = 10) {
  return request.get('/student/vocabulary/fuzzy', { params: { keyword, limit } })
}
