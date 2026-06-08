<template>
  <div class="reading-list-page">
    <!-- Page Header -->
    <div class="page-header animate-fade-in-up">
      <div class="header-content">
        <h1 class="page-title">
          <el-icon :size="28"><Reading /></el-icon>
          阅读训练
        </h1>
        <p class="page-desc">选择适合你水平的阅读材料，提升英语阅读能力</p>
      </div>
    </div>

    <!-- Filters -->
    <div class="filter-bar animate-fade-in-up delay-1">
      <el-input
        v-model="filters.keyword"
        placeholder="搜索文章标题或关键词..."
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

    <!-- Reading Cards Grid -->
    <div class="reading-grid" v-loading="loading">
      <div
        v-for="(item, index) in readingList"
        :key="item.id"
        class="reading-card animate-fade-in-up"
        :style="{ animationDelay: `${(index % 6) * 60}ms` }"
        @click="router.push(`/reading/${item.id}`)"
      >
        <div class="card-header">
          <span class="card-level" :class="getLevelClass(item.levelName)">
            {{ item.levelName || '未分级' }}
          </span>
          <span class="card-category" v-if="item.categoryName">
            <el-icon :size="12"><Folder /></el-icon>
            {{ item.categoryName }}
          </span>
        </div>
        <h3 class="card-title">{{ item.title }}</h3>
        <p class="card-summary">{{ item.summary || item.description || '暂无简介' }}</p>
        <div class="card-footer">
          <div class="card-stats">
            <span class="stat">
              <el-icon :size="13"><Document /></el-icon>
              {{ item.wordCount || 0 }} 词
            </span>
            <span class="stat" v-if="item.difficulty">
              <el-icon :size="13"><Opportunity /></el-icon>
              难度 {{ item.difficulty }}
            </span>
          </div>
          <el-button type="primary" text size="small" class="read-btn">
            开始阅读 <el-icon :size="14"><ArrowRight /></el-icon>
          </el-button>
        </div>
      </div>
    </div>

    <!-- Empty State -->
    <el-empty
      v-if="!loading && readingList.length === 0"
      description="暂无阅读材料"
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
import { getReadingList } from '@/api/reading'
import { getCategoryOptions } from '@/api/category'
import { Search } from '@element-plus/icons-vue'

const router = useRouter()

const loading = ref(false)
const readingList = ref([])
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

function handleSearch() {
  pagination.current = 1
  fetchList()
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getReadingList({
      current: pagination.current,
      size: pagination.size,
      keyword: filters.keyword || undefined,
      levelId: filters.levelId || undefined,
      categoryId: filters.categoryId || undefined,
    })
    const data = res.data || {}
    readingList.value = data.records || []
    total.value = data.total || 0
  } catch {
    readingList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function fetchCategories() {
  try {
    const res = await getCategoryOptions('READING')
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
.reading-list-page {
  display: flex;
  flex-direction: column;
  gap: var(--space-6);
}

.page-header {
  background: linear-gradient(135deg, #ECFDF5, #D1FAE5);
  border-radius: var(--radius-xl);
  padding: var(--space-8);
  border: 1px solid var(--color-primary-lightest);
}

.page-title {
  font-family: var(--font-heading);
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--color-primary-darker);
  display: flex;
  align-items: center;
  gap: var(--space-3);
  margin-bottom: var(--space-2);
}

.page-desc {
  font-size: var(--text-sm);
  color: var(--color-primary-dark);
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

/* Cards Grid */
.reading-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--space-4);
}

.reading-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  padding: var(--space-5);
  cursor: pointer;
  transition: all var(--transition-base);
  box-shadow: var(--shadow-sm);
  display: flex;
  flex-direction: column;
}

.reading-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-lg);
  border-color: var(--color-primary-lighter);
}

.card-header {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  margin-bottom: var(--space-3);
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

.card-category {
  font-size: var(--text-xs);
  color: var(--text-tertiary);
  display: flex;
  align-items: center;
  gap: 2px;
}

.card-title {
  font-family: var(--font-heading);
  font-size: var(--text-lg);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
  margin-bottom: var(--space-2);
  line-height: var(--leading-snug);
  display: -webkit-box;
  -webkit-line-clamp: 2;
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
  margin-bottom: var(--space-4);
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: var(--space-3);
  border-top: 1px solid var(--border-default);
}

.card-stats {
  display: flex;
  gap: var(--space-4);
}

.stat {
  display: flex;
  align-items: center;
  gap: var(--space-1);
  font-size: var(--text-xs);
  color: var(--text-tertiary);
}

.read-btn {
  font-size: var(--text-xs);
  font-weight: var(--font-semibold);
}

/* Pagination */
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

  .reading-grid {
    grid-template-columns: 1fr;
  }

  .page-header {
    padding: var(--space-5);
  }
}
</style>
