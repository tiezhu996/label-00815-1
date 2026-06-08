<template>
  <div class="listening-list-page">
    <!-- Page Header -->
    <div class="page-header animate-fade-in-up">
      <div class="header-content">
        <h1 class="page-title">
          <el-icon :size="28"><Headset /></el-icon>
          听力训练
        </h1>
        <p class="page-desc">提升英语听力理解能力，从耳朵开始的语言之旅</p>
      </div>
    </div>

    <!-- Filters -->
    <div class="filter-bar animate-fade-in-up delay-1">
      <el-input
        v-model="filters.keyword"
        placeholder="搜索听力标题..."
        :prefix-icon="Search"
        clearable
        class="search-input"
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="filters.levelId" placeholder="等级筛选" clearable @change="handleSearch" class="filter-select">
        <el-option label="全部等级" value="" />
        <el-option v-for="level in levels" :key="level.id" :label="level.name" :value="level.id" />
      </el-select>
      <el-select v-model="filters.categoryId" placeholder="分类筛选" clearable @change="handleSearch" class="filter-select">
        <el-option label="全部分类" value="" />
        <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
    </div>

    <!-- Listening Cards -->
    <div class="listening-grid" v-loading="loading">
      <div
        v-for="(item, index) in listeningList"
        :key="item.id"
        class="listening-card animate-fade-in-up"
        :style="{ animationDelay: `${(index % 6) * 60}ms` }"
        @click="router.push(`/listening/${item.id}`)"
      >
        <div class="card-visual">
          <div class="sound-wave">
            <span class="wave-bar" v-for="n in 5" :key="n" :style="{ animationDelay: `${n * 100}ms` }"></span>
          </div>
        </div>
        <div class="card-body">
          <div class="card-header">
            <span class="card-level" :class="getLevelClass(item.levelName)">
              {{ item.levelName || '未分级' }}
            </span>
            <span class="card-duration">
              <el-icon :size="12"><Clock /></el-icon>
              {{ formatDuration(item.duration) }}
            </span>
          </div>
          <h3 class="card-title">{{ item.title }}</h3>
          <p class="card-summary">{{ item.summary || item.description || '暂无简介' }}</p>
          <div class="card-footer">
            <span class="card-category" v-if="item.categoryName">
              <el-icon :size="12"><Folder /></el-icon>
              {{ item.categoryName }}
            </span>
            <el-button type="primary" text size="small" class="play-btn">
              <el-icon :size="14"><VideoPlay /></el-icon>
              开始听力
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <el-empty
      v-if="!loading && listeningList.length === 0"
      description="暂无听力材料"
      :image-size="120"
    />

    <!-- Pagination -->
    <div class="pagination-wrap" v-if="total > 0">
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="total"
        :page-sizes="[10, 20, 30]"
        layout="total, sizes, prev, pager, next"
        @current-change="fetchList"
        @size-change="fetchList"
        background
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getListeningList } from '@/api/listening'
import { getCategoryOptions } from '@/api/category'
import { Search } from '@element-plus/icons-vue'

const router = useRouter()

const loading = ref(false)
const listeningList = ref([])
const total = ref(0)
const levels = ref([
  { id: 1, name: 'A1 入门' },
  { id: 2, name: 'A2 初级' },
  { id: 3, name: 'B1 中级' },
  { id: 4, name: 'B2 中高级' },
  { id: 5, name: 'C1 高级' },
  { id: 6, name: 'C2 精通' },
])
const categories = ref([])

const filters = reactive({
  keyword: '',
  levelId: '',
  categoryId: '',
})

const pagination = reactive({
  current: 1,
  size: 10,
})

function getLevelClass(levelName) {
  if (!levelName) return ''
  if (levelName.includes('A1') || levelName.includes('初级')) return 'level-a1'
  if (levelName.includes('A2')) return 'level-a2'
  if (levelName.includes('B1') || levelName.includes('中级')) return 'level-b1'
  if (levelName.includes('B2')) return 'level-b2'
  if (levelName.includes('C1') || levelName.includes('高级')) return 'level-c1'
  if (levelName.includes('C2')) return 'level-c2'
  return ''
}

function formatDuration(seconds) {
  if (!seconds) return '--:--'
  const min = Math.floor(seconds / 60)
  const sec = seconds % 60
  return `${min}:${String(sec).padStart(2, '0')}`
}

function handleSearch() {
  pagination.current = 1
  fetchList()
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getListeningList({
      current: pagination.current,
      size: pagination.size,
      keyword: filters.keyword || undefined,
      levelId: filters.levelId || undefined,
      categoryId: filters.categoryId || undefined,
    })
    const data = res.data || {}
    listeningList.value = data.records || []
    total.value = data.total || 0
  } catch {
    listeningList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function fetchCategories() {
  try {
    const res = await getCategoryOptions('LISTENING')
    categories.value = (res.data || []).map(item => ({ id: item.id, name: item.name }))
  } catch {
    categories.value = []
  }
}

onMounted(() => {
  fetchCategories()
  fetchList()
})
</script>

<style scoped>
.listening-list-page {
  display: flex;
  flex-direction: column;
  gap: var(--space-6);
}

.page-header {
  background: linear-gradient(135deg, #EFF6FF, #DBEAFE);
  border-radius: var(--radius-xl);
  padding: var(--space-8);
  border: 1px solid var(--color-secondary-lightest);
}

.page-title {
  font-family: var(--font-heading);
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--color-secondary-darker);
  display: flex;
  align-items: center;
  gap: var(--space-3);
  margin-bottom: var(--space-2);
}

.page-desc {
  font-size: var(--text-sm);
  color: var(--color-secondary-dark);
  opacity: 0.8;
  padding-left: calc(28px + var(--space-3));
}

/* Filter Bar */
.filter-bar {
  display: flex;
  gap: var(--space-3);
  flex-wrap: wrap;
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  padding: var(--space-4);
  box-shadow: var(--shadow-sm);
}

.search-input {
  flex: 1;
  min-width: 200px;
}

.filter-select {
  width: 160px;
}

/* Listening Cards */
.listening-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--space-4);
}

.listening-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  display: flex;
  overflow: hidden;
  cursor: pointer;
  transition: all var(--transition-base);
  box-shadow: var(--shadow-sm);
}

.listening-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-lg);
  border-color: var(--color-secondary-lighter);
}

.listening-card:hover .wave-bar {
  animation-play-state: running;
}

.card-visual {
  width: 80px;
  flex-shrink: 0;
  background: linear-gradient(135deg, var(--color-secondary), var(--color-secondary-dark));
  display: flex;
  align-items: center;
  justify-content: center;
}

.sound-wave {
  display: flex;
  align-items: center;
  gap: 3px;
  height: 40px;
}

.wave-bar {
  width: 4px;
  height: 100%;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 2px;
  animation: waveAnim 1.2s ease-in-out infinite;
  animation-play-state: paused;
}

@keyframes waveAnim {
  0%, 100% { transform: scaleY(0.3); }
  50% { transform: scaleY(1); }
}

.card-body {
  flex: 1;
  padding: var(--space-4) var(--space-5);
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-2);
}

.card-level {
  font-size: var(--text-xs);
  font-weight: var(--font-semibold);
  padding: 2px var(--space-2);
  border-radius: var(--radius-sm);
  background: var(--color-neutral-100);
  color: var(--text-secondary);
}

.level-a1 { background: #ECFDF5; color: #047857; }
.level-a2 { background: #F0FDF4; color: #15803D; }
.level-b1 { background: #EFF6FF; color: #1D4ED8; }
.level-b2 { background: #FEF3C7; color: #B45309; }
.level-c1 { background: #FEE2E2; color: #B91C1C; }
.level-c2 { background: #F3E8FF; color: #7C3AED; }

.card-duration {
  font-size: var(--text-xs);
  color: var(--text-tertiary);
  display: flex;
  align-items: center;
  gap: 2px;
}

.card-title {
  font-family: var(--font-heading);
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
  margin-bottom: var(--space-2);
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-summary {
  font-size: var(--text-sm);
  color: var(--text-tertiary);
  line-height: var(--leading-relaxed);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  flex: 1;
  margin-bottom: var(--space-3);
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-category {
  font-size: var(--text-xs);
  color: var(--text-tertiary);
  display: flex;
  align-items: center;
  gap: 2px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: var(--space-4) 0;
}

@media (max-width: 768px) {
  .filter-bar {
    flex-direction: column;
  }

  .filter-select {
    width: 100%;
  }

  .listening-grid {
    grid-template-columns: 1fr;
  }

  .page-header {
    padding: var(--space-5);
  }
}
</style>
