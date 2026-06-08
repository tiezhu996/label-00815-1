<template>
  <div class="login-page">
    <div class="login-container animate-fade-in-up">
      <!-- Left Illustration -->
      <div class="login-hero">
        <div class="hero-content">
          <div class="hero-icon-group">
            <div class="hero-circle circle-1">
              <el-icon :size="32"><Reading /></el-icon>
            </div>
            <div class="hero-circle circle-2">
              <el-icon :size="28"><Headset /></el-icon>
            </div>
            <div class="hero-circle circle-3">
              <el-icon :size="24"><TrendCharts /></el-icon>
            </div>
          </div>
          <h2 class="hero-title">英语阅读听力训练</h2>
          <p class="hero-desc">每天进步一点点，让英语成为你的超能力</p>
          <div class="hero-features">
            <div class="feature-item">
              <el-icon :size="16"><Check /></el-icon>
              <span>分级阅读材料</span>
            </div>
            <div class="feature-item">
              <el-icon :size="16"><Check /></el-icon>
              <span>沉浸式听力训练</span>
            </div>
            <div class="feature-item">
              <el-icon :size="16"><Check /></el-icon>
              <span>智能词汇收藏</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Right Form -->
      <div class="login-form-section">
        <div class="form-header">
          <h1 class="form-title">欢迎回来</h1>
          <p class="form-subtitle">登录你的学习账号，继续英语之旅</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          size="large"
          @submit.prevent="handleLogin"
          class="login-form"
        >
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
              clearable
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
              autocomplete="new-password"
              @keyup.enter="handleLogin"
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              :loading="loading"
              :disabled="loading"
              class="login-btn"
              @click="handleLogin"
            >
              <el-icon v-if="!loading" :size="18"><Right /></el-icon>
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          <span class="footer-text">还没有账号？</span>
          <router-link to="/register" class="footer-link">立即注册</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, shallowRef } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { User, Lock, Right } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为 3-20 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 30, message: '密码长度为 6-30 个字符', trigger: 'blur' },
  ],
}

async function handleLogin() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await authStore.login({
      username: form.username,
      password: form.password,
    })
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch (error) {
    // Error already handled in interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--space-6);
  background:
    radial-gradient(ellipse at 30% 20%, rgba(16, 185, 129, 0.1) 0%, transparent 50%),
    radial-gradient(ellipse at 70% 80%, rgba(59, 130, 246, 0.08) 0%, transparent 50%),
    radial-gradient(circle at 90% 10%, rgba(245, 158, 11, 0.05) 0%, transparent 30%),
    var(--bg-base);
}

.login-container {
  display: flex;
  width: 100%;
  max-width: 900px;
  min-height: 520px;
  background: var(--bg-surface);
  border-radius: var(--radius-2xl);
  box-shadow: var(--shadow-xl);
  border: 1px solid var(--border-default);
  overflow: hidden;
}

/* Hero Section */
.login-hero {
  flex: 1;
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-secondary) 100%);
  padding: var(--space-10);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.login-hero::before {
  content: '';
  position: absolute;
  inset: 0;
  background:
    url("data:image/svg+xml,%3Csvg width='40' height='40' viewBox='0 0 40 40' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='%23ffffff' fill-opacity='0.06'%3E%3Cpath d='M20 20.5V18H0v-2h20v-2.5a.5.5 0 0 1 1 0V18h20v2H21v.5a.5.5 0 0 1-1 0z'/%3E%3C/g%3E%3C/svg%3E");
}

.hero-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: white;
}

.hero-icon-group {
  display: flex;
  justify-content: center;
  gap: var(--space-4);
  margin-bottom: var(--space-8);
}

.hero-circle {
  width: 64px;
  height: 64px;
  border-radius: var(--radius-full);
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  animation: floatBounce 3s ease-in-out infinite;
}

.circle-2 {
  animation-delay: 0.5s;
  width: 56px;
  height: 56px;
}

.circle-3 {
  animation-delay: 1s;
  width: 52px;
  height: 52px;
}

@keyframes floatBounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}

.hero-title {
  font-family: var(--font-heading);
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  margin-bottom: var(--space-3);
}

.hero-desc {
  font-size: var(--text-sm);
  opacity: 0.85;
  margin-bottom: var(--space-8);
  line-height: var(--leading-relaxed);
}

.hero-features {
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
  align-items: flex-start;
  max-width: 200px;
  margin: 0 auto;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  font-size: var(--text-sm);
  opacity: 0.9;
}

/* Form Section */
.login-form-section {
  flex: 1;
  padding: var(--space-10);
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.form-header {
  margin-bottom: var(--space-8);
}

.form-title {
  font-family: var(--font-heading);
  font-size: var(--text-3xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  margin-bottom: var(--space-2);
}

.form-subtitle {
  color: var(--text-tertiary);
  font-size: var(--text-sm);
}

.login-form {
  margin-bottom: var(--space-6);
}

.login-form :deep(.el-form-item) {
  margin-bottom: var(--space-5);
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: var(--text-base);
  border-radius: var(--radius-lg) !important;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-2);
}

.login-btn:hover {
  background: linear-gradient(135deg, var(--color-primary-light), var(--color-primary));
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(16, 185, 129, 0.3);
}

.login-btn:active {
  transform: translateY(0);
}

.form-footer {
  text-align: center;
}

.footer-text {
  font-size: var(--text-sm);
  color: var(--text-tertiary);
}

.footer-link {
  font-size: var(--text-sm);
  font-weight: var(--font-semibold);
  color: var(--color-primary);
  margin-left: var(--space-1);
}

.footer-link:hover {
  color: var(--color-primary-dark);
}

/* Responsive */
@media (max-width: 768px) {
  .login-container {
    flex-direction: column;
    max-width: 420px;
    min-height: auto;
  }

  .login-hero {
    padding: var(--space-8) var(--space-6);
  }

  .hero-icon-group {
    margin-bottom: var(--space-4);
  }

  .hero-features {
    display: none;
  }

  .login-form-section {
    padding: var(--space-8) var(--space-6);
  }
}
</style>
