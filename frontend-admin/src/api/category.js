import request from './request'

/**
 * 获取分类列表（树形结构）
 * @param {Object} params - { keyword, type }
 */
export function getCategoryList(params) {
  return request.get('/admin/categories', { params })
}

/**
 * 获取分类详情
 * @param {number} id
 */
export function getCategoryDetail(id) {
  return request.get(`/admin/categories/${id}`)
}

/**
 * 新增分类
 * @param {Object} data - { name, type, parentId, sort, description }
 */
export function createCategory(data) {
  return request.post('/admin/categories', data)
}

/**
 * 更新分类
 * @param {number} id
 * @param {Object} data
 */
export function updateCategory(id, data) {
  return request.put(`/admin/categories/${id}`, data)
}

/**
 * 删除分类
 * @param {number} id
 */
export function deleteCategory(id) {
  return request.delete(`/admin/categories/${id}`)
}

/**
 * 获取分类选项（下拉使用）
 * @param {string} type - 'VOCABULARY' | 'READING' | 'LISTENING'
 */
export function getCategoryOptions(type) {
  return request.get('/admin/categories/options', { params: { type } })
}
