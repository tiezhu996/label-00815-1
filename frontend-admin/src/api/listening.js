import request from './request'

/**
 * 分页查询听力材料列表
 * @param {Object} params - { current, size, keyword, levelId, categoryId, status }
 */
export function getListeningList(params) {
  return request.get('/admin/listening', { params })
}

/**
 * 获取听力材料详情
 * @param {number} id
 */
export function getListeningDetail(id) {
  return request.get(`/admin/listening/${id}`)
}

/**
 * 新增听力材料
 * @param {Object} data - { title, description, transcript, levelId, categoryId, duration }
 */
export function createListening(data) {
  return request.post('/admin/listening', data)
}

/**
 * 更新听力材料
 * @param {number} id
 * @param {Object} data
 */
export function updateListening(id, data) {
  return request.put(`/admin/listening/${id}`, data)
}

/**
 * 删除听力材料
 * @param {number} id
 */
export function deleteListening(id) {
  return request.delete(`/admin/listening/${id}`)
}

/**
 * 上传音频文件
 * @param {FormData} formData — 含 file 字段
 */
export function uploadAudio(formData) {
  return request.post('/admin/listening/upload-audio', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 120000,
  })
}

/**
 * 发布听力材料
 * @param {number} id
 */
export function publishListening(id) {
  return request.put(`/admin/listening/${id}/publish`)
}

/**
 * 下架听力材料
 * @param {number} id
 */
export function unpublishListening(id) {
  return request.put(`/admin/listening/${id}/unpublish`)
}
