<template>
  <div class="register-page">
    <div class="register-container animate-fade-in-up">
      <!-- Left Illustration -->
      <div class="register-hero">
        <div class="hero-content">
          <div class="hero-badge">
            <el-icon :size="40"><Promotion /></el-icon>
          </div>
          <h2 class="hero-title">开启学习之旅</h2>
          <p class="hero-desc">创建你的专属账号，开始英语学习的新篇章</p>
          <div class="hero-stats">
            <div class="stat-item">
              <span class="stat-number">1000+</span>
              <span class="stat-label">阅读材料</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">500+</span>
              <span class="stat-label">听力资源</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">5000+</span>
              <span class="stat-label">核心词汇</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Right Form -->
      <div class="register-form-section">
        <div class="form-header">
          <h1 class="form-title">创建账号</h1>
          <p class="form-subtitle">填写以下信息完成注册</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          size="large"
          label-position="top"
          @submit.prevent="handleRegister"
          class="register-form"
        >
          <div class="form-row">
            <el-form-item label="用户名" prop="username" class="form-col">
              <el-input
                v-model="form.username"
                placeholder="3-20个字符"
                :prefix-icon="User"
                clearable
              />
            </el-form-item>
            <el-form-item label="昵称" prop="nickname" class="form-col">
              <el-input
                v-model="form.nickname"
                placeholder="您的昵称"
                :prefix-icon="Avatar"
                clearable
              />
            </el-form-item>
          </div>

          <el-form-item label="邮箱" prop="email">
            <el-input
              v-model="form.email"
              placeholder="your@email.com"
              :prefix-icon="Message"
              clearable
            />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="至少6个字符"
              :prefix-icon="Lock"
              show-password
              autocomplete="new-password"
            />
          </el-form-item>

          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="再次输入密码"
              :prefix-icon="Lock"
              show-password
              autocomplete="new-password"
            />
          </el-form-item>

          <el-form-item label="当前词汇等级" prop="vocabularyLevel">
            <el-select v-model="form.vocabularyLevel" placeholder="选择您的词汇水平" style="width: 100%">
              <el-option label="初级 (A1 - 约1000词)" value="A1" />
              <el-option label="初中级 (A2 - 约2000词)" value="A2" />
              <el-option label="中级 (B1 - 约4000词)" value="B1" />
              <el-option label="中高级 (B2 - 约6000词)" value="B2" />
              <el-option label="高级 (C1 - 约8000词)" value="C1" />
              <el-option label="精通 (C2 - 10000+词)" value="C2" />
            </el-select>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              :loading="loading"
              :disabled="loading"
              class="register-btn"
              @click="handleRegister"
            >
              {{ loading ? '注册中...' : '注 册' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          <span class="footer-text">已有账号？</span>
          <router-link to="/login" class="footer-link">返回登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { User, Lock, Message, Avatar } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  nickname: '',
  email: '',
  password: '',
  confirmPassword: '',
  vocabularyLevel: '',
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为 3-20 个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' },
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 20, message: '昵称长度为 2-20 个字符', trigger: 'blur' },
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 30, message: '密码长度为 6-30 个字符', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' },
  ],
  vocabularyLevel: [
    { required: true, message: '请选择词汇等级', trigger: 'change' },
  ],
}

async function handleRegister() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await authStore.register({
      username: form.username,
      password: form.password,
      nickname: form.nickname,
      email: form.email,
      vocabularyLevel: form.vocabularyLevel,
    })
    router.push('/login')
  } catch (error) {
    // Error already handled in interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--space-6);
  background:
    radial-gradient(ellipse at 70% 20%, rgba(59, 130, 246, 0.1) 0%, transparent 50%),
    radial-gradient(ellipse at 30% 80%, rgba(16, 185, 129, 0.08) 0%, transparent 50%),
    var(--bg-base);
}

.register-container {
  display: flex;
  width: 100%;
  max-width: 960px;
  background: var(--bg-surface);
  border-radius: var(--radius-2xl);
  box-shadow: var(--shadow-xl);
  border: 1px solid var(--border-default);
  overflow: hidden;
}

/* Hero */
.register-hero {
  width: 320px;
  flex-shrink: 0;
  background: linear-gradient(150deg, var(--color-secondary) 0%, var(--color-primary) 100%);
  padding: var(--space-10) var(--space-6);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.register-hero::before {
  content: '';
  position: absolute;
  inset: 0;
  background:
    url("data:image/svg+xml,%3Csvg width='20' height='20' viewBox='0 0 20 20' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='%23ffffff' fill-opacity='0.05'%3E%3Ccircle cx='3' cy='3' r='2'/%3E%3C/g%3E%3C/svg%3E");
}

.hero-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: white;
}

.hero-badge {
  width: 80px;
  height: 80px;
  margin: 0 auto var(--space-6);
  border-radius: var(--radius-2xl);
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  animation: floatBounce 3s ease-in-out infinite;
}

@keyframes floatBounce {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-8px) rotate(3deg); }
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
  line-height: var(--leading-relaxed);
  margin-bottom: var(--space-8);
}

.hero-stats {
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-number {
  font-family: var(--font-heading);
  font-size: var(--text-xl);
  font-weight: var(--font-bold);
}

.stat-label {
  font-size: var(--text-xs);
  opacity: 0.75;
}

/* Form */
.register-form-section {
  flex: 1;
  padding: var(--space-8) var(--space-10);
  display: flex;
  flex-direction: column;
  justify-content: center;
  overflow-y: auto;
  max-height: 90vh;
}

.form-header {
  margin-bottom: var(--space-6);
}

.form-title {
  font-family: var(--font-heading);
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  margin-bottom: var(--space-1);
}

.form-subtitle {
  color: var(--text-tertiary);
  font-size: var(--text-sm);
}

.register-form :deep(.el-form-item__label) {
  font-weight: var(--font-medium);
  color: var(--text-secondary);
  font-size: var(--text-sm);
  padding-bottom: 4px;
}

.register-form :deep(.el-form-item) {
  margin-bottom: var(--space-4);
}

.form-row {
  display: flex;
  gap: var(--space-4);
}

.form-col {
  flex: 1;
}

.register-btn {
  width: 100%;
  height: 48px;
  font-size: var(--text-base);
  border-radius: var(--radius-lg) !important;
  background: linear-gradient(135deg, var(--color-primary), var(--color-secondary));
  border: none;
  margin-top: var(--space-2);
}

.register-btn:hover {
  background: linear-gradient(135deg, var(--color-primary-light), var(--color-secondary-light));
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(16, 185, 129, 0.3);
}

.form-footer {
  text-align: center;
  margin-top: var(--space-4);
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

@media (max-width: 768px) {
  .register-container {
    flex-direction: column;
    max-width: 440px;
  }

  .register-hero {
    width: 100%;
    padding: var(--space-6);
  }

  .hero-stats {
    flex-direction: row;
    justify-content: center;
  }

  .register-form-section {
    padding: var(--space-6);
    max-height: none;
  }

  .form-row {
    flex-direction: column;
    gap: 0;
  }
}
</style>
