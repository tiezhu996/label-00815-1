import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi } from '@/api/auth'
import { ElMessage } from 'element-plus'
import router from '@/router'

export const useAuthStore = defineStore('auth', () => {
  const token = ref('')
  const user = ref(null)

  const isLoggedIn = computed(() => !!token.value)
  const username = computed(() => user.value?.username || '')
  const nickname = computed(() => user.value?.nickname || '')
  const userId = computed(() => user.value?.userId || null)

  function initFromStorage() {
    const savedToken = localStorage.getItem('token')
    const savedUser = localStorage.getItem('user')
    if (savedToken) {
      token.value = savedToken
    }
    if (savedUser) {
      try {
        user.value = JSON.parse(savedUser)
      } catch {
        user.value = null
      }
    }
  }

  async function login(credentials) {
    const res = await loginApi(credentials)
    const data = res.data
    token.value = data.token
    user.value = {
      userId: data.userId,
      username: data.username,
      nickname: data.nickname,
      role: data.role,
    }
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify(user.value))
    ElMessage.success(`欢迎回来，${data.nickname || data.username}！`)
    return data
  }

  async function register(formData) {
    const res = await registerApi(formData)
    ElMessage.success('注册成功，请登录')
    return res
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    ElMessage.success('已安全退出')
    router.push({ name: 'Login' })
  }

  function updateUser(info) {
    if (user.value) {
      user.value = { ...user.value, ...info }
      localStorage.setItem('user', JSON.stringify(user.value))
    }
  }

  return {
    token,
    user,
    isLoggedIn,
    username,
    nickname,
    userId,
    initFromStorage,
    login,
    register,
    logout,
    updateUser,
  }
})
