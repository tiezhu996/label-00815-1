import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const service = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// 请求拦截器 — 自动添加 JWT Token
service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器 — 统一错误处理
service.interceptors.response.use(
  (response) => {
    const res = response.data
    // 后端统一响应格式 { code, message, data }
    if (res.code === 200) {
      return res
    }
    // 业务错误
    ElMessage.error(res.message || '请求失败')
    // 401 未授权 → 清除 token 跳转登录
    if (res.code === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push({ name: 'Login' })
    }
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    // HTTP 错误
    const status = error.response?.status
    const messages = {
      400: '请求参数错误',
      401: '登录已过期，请重新登录',
      403: '无权限访问',
      404: '请求资源不存在',
      500: '服务器内部错误',
    }
    const msg = messages[status] || error.message || '网络连接异常'
    ElMessage.error(msg)
    if (status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push({ name: 'Login' })
    }
    return Promise.reject(error)
  }
)

export default service
