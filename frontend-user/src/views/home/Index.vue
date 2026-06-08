<template>
  <div class="home-page">
    <!-- Welcome Section -->
    <section class="welcome-section animate-fade-in-up">
      <div class="welcome-card">
        <div class="welcome-content">
          <h1 class="welcome-title">
            <span class="greeting">{{ greetingText }}，</span>
            <span class="text-gradient">{{ authStore.nickname || authStore.username }}</span>
          </h1>
          <p class="welcome-desc">今天也要加油学习英语哦！坚持就是胜利。</p>
        </div>
        <div class="welcome-illustration">
          <div class="float-icon icon-book">
            <el-icon :size="32"><Reading /></el-icon>
          </div>
          <div class="float-icon icon-headset">
            <el-icon :size="28"><Headset /></el-icon>
          </div>
          <div class="float-icon icon-star">
            <el-icon :size="24"><Star /></el-icon>
          </div>
        </div>
      </div>
    </section>

    <!-- Checkin Streak -->
    <section class="checkin-section animate-fade-in-up delay-2">
      <div class="checkin-card" v-loading="overviewLoading">
        <div class="checkin-main">
          <div class="checkin-icon-wrap" :class="{ 'checked': overview.checkedInToday }">
            <el-icon :size="32"><Calendar /></el-icon>
          </div>
          <div class="checkin-info">
            <div class="checkin-header">
              <h3>每日打卡</h3>
              <el-tag v-if="overview.checkedInToday" type="success" size="small">今日已打卡</el-tag>
              <el-tag v-else type="info" size="small">今日未打卡</el-tag>
            </div>
            <div class="checkin-streaks">
              <div class="streak-item">
                <span class="streak-value text-primary">{{ overview.currentStreak || 0 }}</span>
                <span class="streak-label">连续打卡</span>
              </div>
              <div class="streak-divider"></div>
              <div class="streak-item">
                <span class="streak-value text-accent">{{ overview.longestStreak || 0 }}</span>
                <span class="streak-label">历史最长</span>
              </div>
            </div>
            <p class="checkin-tip">完成阅读或听力训练即可自动打卡，坚持每天学习养成好习惯！</p>
          </div>
        </div>
        <div class="checkin-decoration">
          <div class="deco-dot dot-1"></div>
          <div class="deco-dot dot-2"></div>
          <div class="deco-dot dot-3"></div>
        </div>
      </div>
    </section>

    <!-- Learning Overview -->
    <section class="overview-section animate-fade-in-up delay-4">
      <h2 class="section-title">
        <el-icon :size="20"><DataAnalysis /></el-icon>
        学习概览
      </h2>
      <div class="overview-grid">
        <div class="stat-card stat-reading" v-loading="overviewLoading">
          <div class="stat-icon-wrap">
            <el-icon :size="24"><Reading /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ overview.readingCount || 0 }}</span>
            <span class="stat-label">已读文章</span>
          </div>
        </div>
        <div class="stat-card stat-listening" v-loading="overviewLoading">
          <div class="stat-icon-wrap">
            <el-icon :size="24"><Headset /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ overview.listeningCount || 0 }}</span>
            <span class="stat-label">已听材料</span>
          </div>
        </div>
        <div class="stat-card stat-words" v-loading="overviewLoading">
          <div class="stat-icon-wrap">
            <el-icon :size="24"><Collection /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ overview.favoriteCount || 0 }}</span>
            <span class="stat-label">收藏词汇</span>
          </div>
        </div>
        <div class="stat-card stat-tests" v-loading="overviewLoading">
          <div class="stat-icon-wrap">
            <el-icon :size="24"><Finished /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ overview.testCount || 0 }}</span>
            <span class="stat-label">完成测试</span>
          </div>
        </div>
      </div>
    </section>

    <!-- Recommended Reading -->
    <section class="recommend-section animate-fade-in-up delay-6">
      <div class="section-header">
        <h2 class="section-title">
          <el-icon :size="20"><Reading /></el-icon>
          推荐阅读
        </h2>
        <router-link to="/reading" class="view-all">
          查看全部 <el-icon :size="14"><ArrowRight /></el-icon>
        </router-link>
      </div>
      <div class="card-grid" v-loading="readingLoading">
        <div
          v-for="item in recommendedReading"
          :key="item.id"
          class="material-card"
          @click="router.push(`/reading/${item.id}`)"
        >
          <div class="card-badge reading-badge">
            <el-icon :size="14"><Reading /></el-icon>
            {{ item.levelName || '阅读' }}
          </div>
          <h3 class="card-title">{{ item.title }}</h3>
          <p class="card-desc">{{ item.summary || item.description || '暂无简介' }}</p>
          <div class="card-meta">
            <span class="meta-item">
              <el-icon :size="12"><View /></el-icon>
              {{ item.wordCount || 0 }} 词
            </span>
            <span class="meta-item" v-if="item.categoryName">
              <el-icon :size="12"><Folder /></el-icon>
              {{ item.categoryName }}
            </span>
          </div>
        </div>
        <el-empty v-if="!readingLoading && recommendedReading.length === 0" description="暂无推荐阅读" />
      </div>
    </section>

    <!-- Recommended Listening -->
    <section class="recommend-section animate-fade-in-up delay-8">
      <div class="section-header">
        <h2 class="section-title">
          <el-icon :size="20"><Headset /></el-icon>
          推荐听力
        </h2>
        <router-link to="/listening" class="view-all">
          查看全部 <el-icon :size="14"><ArrowRight /></el-icon>
        </router-link>
      </div>
      <div class="card-grid" v-loading="listeningLoading">
        <div
          v-for="item in recommendedListening"
          :key="item.id"
          class="material-card listening-card"
          @click="router.push(`/listening/${item.id}`)"
        >
          <div class="card-badge listening-badge">
            <el-icon :size="14"><Headset /></el-icon>
            {{ item.levelName || '听力' }}
          </div>
          <h3 class="card-title">{{ item.title }}</h3>
          <p class="card-desc">{{ item.summary || item.description || '暂无简介' }}</p>
          <div class="card-meta">
            <span class="meta-item">
              <el-icon :size="12"><Clock /></el-icon>
              {{ formatDuration(item.duration) }}
            </span>
            <span class="meta-item" v-if="item.categoryName">
              <el-icon :size="12"><Folder /></el-icon>
              {{ item.categoryName }}
            </span>
          </div>
        </div>
        <el-empty v-if="!listeningLoading && recommendedListening.length === 0" description="暂无推荐听力" />
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { getLearningOverview } from '@/api/learning'
import { getRecommendedReading } from '@/api/reading'
import { getRecommendedListening } from '@/api/listening'
import { Calendar } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()

const overview = ref({})
const overviewLoading = ref(false)
const recommendedReading = ref([])
const readingLoading = ref(false)
const recommendedListening = ref([])
const listeningLoading = ref(false)

const greetingText = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 12) return '早上好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

function formatDuration(seconds) {
  if (!seconds) return '未知'
  const min = Math.floor(seconds / 60)
  const sec = seconds % 60
  return `${min}:${String(sec).padStart(2, '0')}`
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

async function fetchRecommendedReading() {
  readingLoading.value = true
  try {
    const res = await getRecommendedReading()
    recommendedReading.value = Array.isArray(res.data) ? res.data.slice(0, 4) : []
  } catch {
    recommendedReading.value = []
  } finally {
    readingLoading.value = false
  }
}

async function fetchRecommendedListening() {
  listeningLoading.value = true
  try {
    const res = await getRecommendedListening()
    recommendedListening.value = Array.isArray(res.data) ? res.data.slice(0, 4) : []
  } catch {
    recommendedListening.value = []
  } finally {
    listeningLoading.value = false
  }
}

onMounted(() => {
  fetchOverview()
  fetchRecommendedReading()
  fetchRecommendedListening()
})
</script>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  gap: var(--space-8);
}

/* Welcome */
.welcome-card {
  background: linear-gradient(135deg, var(--color-primary), var(--color-secondary));
  border-radius: var(--radius-2xl);
  padding: var(--space-8) var(--space-10);
  color: white;
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: relative;
  overflow: hidden;
}

.welcome-card::before {
  content: '';
  position: absolute;
  inset: 0;
  background:
    url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='%23ffffff' fill-opacity='0.05'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/svg%3E");
}

.welcome-content {
  position: relative;
  z-index: 1;
}

.welcome-title {
  font-family: var(--font-heading);
  font-size: var(--text-3xl);
  font-weight: var(--font-bold);
  margin-bottom: var(--space-2);
}

.welcome-title .greeting {
  opacity: 0.9;
}

.welcome-title .text-gradient {
  -webkit-text-fill-color: white;
  background: none;
}

.welcome-desc {
  font-size: var(--text-base);
  opacity: 0.85;
}

.welcome-illustration {
  position: relative;
  width: 160px;
  height: 120px;
  flex-shrink: 0;
}

.float-icon {
  position: absolute;
  width: 56px;
  height: 56px;
  border-radius: var(--radius-xl);
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  animation: floatBounce 3s ease-in-out infinite;
}

.icon-book { top: 0; left: 0; }
.icon-headset { top: 10px; right: 10px; animation-delay: 0.5s; }
.icon-star { bottom: 0; left: 40px; animation-delay: 1s; width: 48px; height: 48px; }

@keyframes floatBounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

/* Checkin Card */
.checkin-card {
  background: linear-gradient(135deg, #FFF7ED, #FFEDD5);
  border: 1px solid #FED7AA;
  border-radius: var(--radius-2xl);
  padding: var(--space-6) var(--space-8);
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: relative;
  overflow: hidden;
  box-shadow: var(--shadow-sm);
}

.checkin-main {
  display: flex;
  align-items: center;
  gap: var(--space-6);
  position: relative;
  z-index: 1;
}

.checkin-icon-wrap {
  width: 72px;
  height: 72px;
  border-radius: var(--radius-xl);
  background: linear-gradient(135deg, #F97316, #FB923C);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
  box-shadow: 0 8px 24px rgba(249, 115, 22, 0.3);
  transition: all var(--transition-base);
}

.checkin-icon-wrap.checked {
  background: linear-gradient(135deg, #10B981, #34D399);
  box-shadow: 0 8px 24px rgba(16, 185, 129, 0.3);
}

.checkin-info {
  flex: 1;
}

.checkin-header {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  margin-bottom: var(--space-3);
}

.checkin-header h3 {
  font-family: var(--font-heading);
  font-size: var(--text-lg);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  margin: 0;
}

.checkin-streaks {
  display: flex;
  align-items: center;
  gap: var(--space-6);
  margin-bottom: var(--space-2);
}

.streak-item {
  display: flex;
  flex-direction: column;
}

.streak-value {
  font-family: var(--font-heading);
  font-size: var(--text-3xl);
  font-weight: var(--font-bold);
  line-height: 1;
}

.streak-value.text-primary {
  color: var(--color-primary);
}

.streak-value.text-accent {
  color: var(--color-accent);
}

.streak-label {
  font-size: var(--text-xs);
  color: var(--text-tertiary);
  margin-top: 4px;
}

.streak-divider {
  width: 1px;
  height: 40px;
  background: #FED7AA;
}

.checkin-tip {
  font-size: var(--text-sm);
  color: var(--text-secondary);
  margin: 0;
}

.checkin-decoration {
  position: absolute;
  right: 0;
  top: 0;
  bottom: 0;
  width: 120px;
  pointer-events: none;
}

.deco-dot {
  position: absolute;
  border-radius: 50%;
  background: rgba(249, 115, 22, 0.15);
}

.dot-1 {
  width: 80px;
  height: 80px;
  right: -20px;
  top: -20px;
}

.dot-2 {
  width: 48px;
  height: 48px;
  right: 40px;
  bottom: 20px;
}

.dot-3 {
  width: 24px;
  height: 24px;
  right: 80px;
  top: 30px;
  background: rgba(249, 115, 22, 0.2);
}

/* Section titles */
.section-title {
  font-family: var(--font-heading);
  font-size: var(--text-xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: var(--space-2);
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-4);
}

.view-all {
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
  color: var(--color-primary);
  display: flex;
  align-items: center;
  gap: var(--space-1);
  transition: color var(--transition-fast);
}

.view-all:hover {
  color: var(--color-primary-dark);
}

/* Overview Stats */
.overview-section .section-title {
  margin-bottom: var(--space-4);
}

.overview-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--space-4);
}

.stat-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  padding: var(--space-5);
  display: flex;
  align-items: center;
  gap: var(--space-4);
  transition: all var(--transition-base);
  box-shadow: var(--shadow-sm);
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.stat-icon-wrap {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-reading .stat-icon-wrap { background: #ECFDF5; color: var(--color-primary); }
.stat-listening .stat-icon-wrap { background: #EFF6FF; color: var(--color-secondary); }
.stat-words .stat-icon-wrap { background: #FFFBEB; color: var(--color-accent); }
.stat-tests .stat-icon-wrap { background: #F0FDF4; color: #22C55E; }

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-family: var(--font-heading);
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  line-height: 1.2;
}

.stat-label {
  font-size: var(--text-xs);
  color: var(--text-tertiary);
  margin-top: 2px;
}

/* Material Cards */
.card-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--space-4);
}

.material-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  padding: var(--space-5);
  cursor: pointer;
  transition: all var(--transition-base);
  box-shadow: var(--shadow-sm);
  position: relative;
}

.material-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-lg);
  border-color: var(--color-primary-lighter);
}

.listening-card:hover {
  border-color: var(--color-secondary-lighter);
}

.card-badge {
  display: inline-flex;
  align-items: center;
  gap: var(--space-1);
  font-size: var(--text-xs);
  font-weight: var(--font-semibold);
  padding: 2px var(--space-2);
  border-radius: var(--radius-sm);
  margin-bottom: var(--space-3);
}

.reading-badge {
  background: #ECFDF5;
  color: var(--color-primary-dark);
}

.listening-badge {
  background: #EFF6FF;
  color: var(--color-secondary-dark);
}

.card-title {
  font-family: var(--font-heading);
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
  margin-bottom: var(--space-2);
  line-height: var(--leading-snug);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-desc {
  font-size: var(--text-sm);
  color: var(--text-tertiary);
  line-height: var(--leading-relaxed);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: var(--space-3);
}

.card-meta {
  display: flex;
  gap: var(--space-4);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: var(--space-1);
  font-size: var(--text-xs);
  color: var(--text-tertiary);
}

/* Responsive */
@media (max-width: 1024px) {
  .overview-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .welcome-card {
    padding: var(--space-6);
    flex-direction: column;
    text-align: center;
  }

  .welcome-title {
    font-size: var(--text-2xl);
  }

  .welcome-illustration {
    display: none;
  }

  .overview-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .card-grid {
    grid-template-columns: 1fr;
  }
}
</style>
