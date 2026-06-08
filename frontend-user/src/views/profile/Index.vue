<template>
  <div class="profile-page">
    <!-- Profile Header -->
    <div class="profile-header animate-fade-in-up">
      <div class="profile-card">
        <div class="avatar-section">
          <div class="avatar-large">
            <el-icon :size="40"><User /></el-icon>
          </div>
          <div class="user-info">
            <h1 class="user-name">{{ userProfile.nickname || authStore.nickname }}</h1>
            <p class="user-id">@{{ userProfile.username || authStore.username }}</p>
          </div>
        </div>
        <el-button type="primary" plain @click="showEditDialog = true">
          <el-icon><Edit /></el-icon>
          编辑资料
        </el-button>
      </div>
    </div>

    <!-- Stats Cards -->
    <div class="stats-grid animate-fade-in-up delay-2">
      <div class="stat-item" v-loading="overviewLoading">
        <div class="stat-icon-wrap reading-icon">
          <el-icon :size="22"><Reading /></el-icon>
        </div>
        <span class="stat-number">{{ overview.readingCount || 0 }}</span>
        <span class="stat-label">阅读篇数</span>
      </div>
      <div class="stat-item" v-loading="overviewLoading">
        <div class="stat-icon-wrap listening-icon">
          <el-icon :size="22"><Headset /></el-icon>
        </div>
        <span class="stat-number">{{ overview.listeningCount || 0 }}</span>
        <span class="stat-label">听力篇数</span>
      </div>
      <div class="stat-item" v-loading="overviewLoading">
        <div class="stat-icon-wrap vocab-icon">
          <el-icon :size="22"><Collection /></el-icon>
        </div>
        <span class="stat-number">{{ overview.favoriteCount || 0 }}</span>
        <span class="stat-label">收藏词汇</span>
      </div>
      <div class="stat-item" v-loading="overviewLoading">
        <div class="stat-icon-wrap test-icon">
          <el-icon :size="22"><Finished /></el-icon>
        </div>
        <span class="stat-number">{{ overview.averageScore || 0 }}</span>
        <span class="stat-label">平均分数</span>
      </div>
    </div>

    <div class="content-grid">
      <!-- Recent Learning -->
      <div class="content-section animate-fade-in-up delay-3">
        <div class="section-header">
          <h2 class="section-title">
            <el-icon :size="18"><Clock /></el-icon>
            最近学习
          </h2>
          <router-link to="/favorites" class="view-all-link">
            收藏词汇 <el-icon :size="12"><ArrowRight /></el-icon>
          </router-link>
        </div>
        <div class="record-list" v-loading="learningLoading">
          <div v-for="record in recentLearning" :key="record.id" class="record-item">
            <div class="record-icon" :class="record.materialType === 'READING' ? 'icon-reading' : 'icon-listening'">
              <el-icon :size="16">
                <Reading v-if="record.materialType === 'READING'" />
                <Headset v-else />
              </el-icon>
            </div>
            <div class="record-info">
              <span class="record-title">{{ record.materialTitle || '未知材料' }}</span>
              <span class="record-meta">
                {{ record.materialType === 'READING' ? '阅读' : '听力' }}
                · 进度 {{ record.progress || 0 }}%
              </span>
            </div>
            <span class="record-time">{{ formatDate(record.createdAt || record.updateTime) }}</span>
          </div>
          <el-empty v-if="!learningLoading && recentLearning.length === 0" description="暂无学习记录" :image-size="60" />
        </div>
      </div>

      <!-- Recent Tests -->
      <div class="content-section animate-fade-in-up delay-4">
        <h2 class="section-title">
          <el-icon :size="18"><DataLine /></el-icon>
          最近测试
        </h2>
        <div class="record-list" v-loading="testLoading">
          <div v-for="record in recentTests" :key="record.id" class="record-item">
            <div class="record-icon icon-test">
              <el-icon :size="16"><EditPen /></el-icon>
            </div>
            <div class="record-info">
              <span class="record-title">{{ record.materialTitle || '测试' }}</span>
              <span class="record-meta">
                得分 {{ record.score || 0 }}分 · {{ record.materialType === 'READING' ? '阅读' : '听力' }}
              </span>
            </div>
            <span class="record-time">{{ formatDate(record.createdAt || record.submitTime) }}</span>
          </div>
          <el-empty v-if="!testLoading && recentTests.length === 0" description="暂无测试记录" :image-size="60" />
        </div>
      </div>
    </div>

    <!-- Edit Profile Dialog -->
    <el-dialog
      v-model="showEditDialog"
      title="编辑个人资料"
      width="480px"
      :close-on-click-modal="false"
      class="edit-dialog"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-position="top"
        size="large"
      >
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="editForm.nickname" placeholder="输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" placeholder="输入邮箱" />
        </el-form-item>
        <el-form-item label="词汇等级" prop="vocabularyLevel">
          <el-select v-model="editForm.vocabularyLevel" placeholder="选择词汇等级" style="width: 100%">
            <el-option label="A1 初级" value="A1" />
            <el-option label="A2 初中级" value="A2" />
            <el-option label="B1 中级" value="B1" />
            <el-option label="B2 中高级" value="B2" />
            <el-option label="C1 高级" value="C1" />
            <el-option label="C2 精通" value="C2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { getUserProfile, updateUserProfile } from '@/api/user'
import { getLearningOverview, getRecentLearning } from '@/api/learning'
import { getTestRecords } from '@/api/test'
import { ElMessage } from 'element-plus'

const authStore = useAuthStore()

const userProfile = ref({})
const overview = ref({})
const overviewLoading = ref(false)
const recentLearning = ref([])
const learningLoading = ref(false)
const recentTests = ref([])
const testLoading = ref(false)

// Edit dialog
const showEditDialog = ref(false)
const editFormRef = ref(null)
const saving = ref(false)
const editForm = reactive({
  nickname: '',
  email: '',
  vocabularyLevel: '',
})

const editRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 20, message: '昵称长度为 2-20 个字符', trigger: 'blur' },
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱', trigger: 'blur' },
  ],
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  const now = new Date()
  const diff = Math.floor((now - d) / 1000)
  if (diff < 60) return '刚刚'
  if (diff < 3600) return `${Math.floor(diff / 60)} 分钟前`
  if (diff < 86400) return `${Math.floor(diff / 3600)} 小时前`
  if (diff < 604800) return `${Math.floor(diff / 86400)} 天前`
  return `${d.getMonth() + 1}/${d.getDate()}`
}

async function fetchProfile() {
  try {
    const res = await getUserProfile()
    userProfile.value = res.data || {}
    editForm.nickname = userProfile.value.nickname || ''
    editForm.email = userProfile.value.email || ''
    editForm.vocabularyLevel = userProfile.value.vocabularyLevel || ''
  } catch {
    userProfile.value = {}
  }
}

async function fetchOverview() {
  overviewLoading.value = true
  try {
    const res = await getLearningOverview()
    overview.value = res.data || {}
  } catch {
    overview.value = {}
  } finally {
    overviewLoading.value = false
  }
}

async function fetchRecentLearning() {
  learningLoading.value = true
  try {
    const res = await getRecentLearning({ current: 1, size: 5 })
    const data = res.data || {}
    recentLearning.value = data.records || (Array.isArray(res.data) ? res.data.slice(0, 5) : [])
  } catch {
    recentLearning.value = []
  } finally {
    learningLoading.value = false
  }
}

async function fetchRecentTests() {
  testLoading.value = true
  try {
    const res = await getTestRecords({ current: 1, size: 5 })
    const data = res.data || {}
    recentTests.value = data.records || (Array.isArray(res.data) ? res.data.slice(0, 5) : [])
  } catch {
    recentTests.value = []
  } finally {
    testLoading.value = false
  }
}

async function handleSave() {
  if (!editFormRef.value) return
  const valid = await editFormRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    await updateUserProfile({
      nickname: editForm.nickname,
      email: editForm.email,
      vocabularyLevel: editForm.vocabularyLevel,
    })
    ElMessage.success('资料更新成功')
    authStore.updateUser({ nickname: editForm.nickname })
    showEditDialog.value = false
    fetchProfile()
  } catch {
    // handled by interceptor
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  fetchProfile()
  fetchOverview()
  fetchRecentLearning()
  fetchRecentTests()
})
</script>

<style scoped>
.profile-page {
  display: flex;
  flex-direction: column;
  gap: var(--space-6);
}

/* Profile Header */
.profile-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-xl);
  padding: var(--space-6) var(--space-8);
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: var(--shadow-sm);
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: var(--space-5);
}

.avatar-large {
  width: 72px;
  height: 72px;
  border-radius: var(--radius-full);
  background: linear-gradient(135deg, var(--color-primary-lighter), var(--color-secondary-lighter));
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: var(--shadow-md);
}

.user-name {
  font-family: var(--font-heading);
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  margin-bottom: var(--space-1);
}

.user-id {
  font-size: var(--text-sm);
  color: var(--text-tertiary);
}

/* Stats */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--space-4);
}

.stat-item {
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  padding: var(--space-5);
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2);
  transition: all var(--transition-base);
  box-shadow: var(--shadow-sm);
}

.stat-item:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.stat-icon-wrap {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
}

.reading-icon { background: #ECFDF5; color: var(--color-primary); }
.listening-icon { background: #EFF6FF; color: var(--color-secondary); }
.vocab-icon { background: #FFFBEB; color: var(--color-accent); }
.test-icon { background: #F0FDF4; color: #22C55E; }

.stat-number {
  font-family: var(--font-heading);
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
}

.stat-label {
  font-size: var(--text-xs);
  color: var(--text-tertiary);
}

/* Content Grid */
.content-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--space-6);
}

.content-section {
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  padding: var(--space-5);
  box-shadow: var(--shadow-sm);
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-4);
}

.section-title {
  font-family: var(--font-heading);
  font-size: var(--text-lg);
  font-weight: var(--font-semibold);
  display: flex;
  align-items: center;
  gap: var(--space-2);
  margin-bottom: var(--space-4);
}

.section-header .section-title {
  margin-bottom: 0;
}

.view-all-link {
  font-size: var(--text-xs);
  color: var(--color-primary);
  display: flex;
  align-items: center;
  gap: 2px;
}

/* Record List */
.record-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.record-item {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-3);
  border-radius: var(--radius-md);
  transition: background var(--transition-fast);
}

.record-item:hover {
  background: var(--color-neutral-50);
}

.record-icon {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.icon-reading { background: #ECFDF5; color: var(--color-primary); }
.icon-listening { background: #EFF6FF; color: var(--color-secondary); }
.icon-test { background: #FFFBEB; color: var(--color-accent); }

.record-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.record-title {
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.record-meta {
  font-size: var(--text-xs);
  color: var(--text-tertiary);
}

.record-time {
  font-size: var(--text-xs);
  color: var(--text-tertiary);
  flex-shrink: 0;
}

@media (max-width: 1024px) {
  .content-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .profile-card {
    flex-direction: column;
    gap: var(--space-4);
    text-align: center;
    padding: var(--space-5);
  }

  .avatar-section {
    flex-direction: column;
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
