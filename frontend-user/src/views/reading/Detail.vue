<template>
  <div class="reading-detail-page" v-loading="loading">
    <!-- Breadcrumb -->
    <div class="breadcrumb-bar animate-fade-in-up">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/reading' }">阅读训练</el-breadcrumb-item>
        <el-breadcrumb-item>{{ detail.title || '文章详情' }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="detail-layout" v-if="detail.id">
      <!-- Main Content -->
      <article class="article-main animate-fade-in-up delay-1">
        <!-- Article Header -->
        <div class="article-header">
          <div class="article-badges">
            <span class="badge badge-level" v-if="detail.levelName">{{ detail.levelName }}</span>
            <span class="badge badge-category" v-if="detail.categoryName">{{ detail.categoryName }}</span>
          </div>
          <h1 class="article-title">{{ detail.title }}</h1>
          <div class="article-meta">
            <span class="meta-item">
              <el-icon :size="14"><Document /></el-icon>
              {{ detail.wordCount || 0 }} 词
            </span>
            <span class="meta-item" v-if="detail.difficulty">
              <el-icon :size="14"><Opportunity /></el-icon>
              难度 {{ detail.difficulty }}
            </span>
            <span class="meta-item">
              <el-icon :size="14"><Clock /></el-icon>
              预计 {{ Math.ceil((detail.wordCount || 200) / 150) }} 分钟
            </span>
          </div>
        </div>

        <!-- Article Body -->
        <div class="article-body" ref="articleBodyRef" @mouseup="handleTextSelect">
          <div v-html="formattedContent" class="article-content"></div>
        </div>

        <!-- Actions -->
        <div class="article-actions">
          <el-button
            :type="completed ? 'default' : 'primary'"
            size="large"
            @click="markComplete"
            :loading="completing"
          >
            <el-icon><Finished /></el-icon>
            {{ completed ? '取消已读' : '标记为已读' }}
          </el-button>
          <el-button
            :type="testCompleted ? 'default' : 'success'"
            size="large"
            @click="goToTest"
            :disabled="!completed"
          >
            <el-icon><EditPen /></el-icon>
            {{ testCompleted ? '重新测试' : '开始测试' }}
          </el-button>
          <el-tag v-if="testCompleted" type="success" size="large" style="margin-left: 4px;">
            <el-icon><CircleCheck /></el-icon> 已完成测试
          </el-tag>
        </div>
      </article>

      <!-- Sidebar -->
      <aside class="article-sidebar animate-fade-in-up delay-3">
        <div class="sidebar-card">
          <h3 class="sidebar-title">
            <el-icon :size="16"><InfoFilled /></el-icon>
            文章信息
          </h3>
          <div class="info-list">
            <div class="info-item">
              <span class="info-label">等级</span>
              <span class="info-value">{{ detail.levelName || '未分级' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">分类</span>
              <span class="info-value">{{ detail.categoryName || '未分类' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">词数</span>
              <span class="info-value">{{ detail.wordCount || 0 }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">阅读进度</span>
              <el-progress :percentage="progress" :stroke-width="8" :color="'var(--color-primary)'" />
            </div>
          </div>
        </div>

        <div class="sidebar-card" v-if="detail.summary">
          <h3 class="sidebar-title">
            <el-icon :size="16"><Document /></el-icon>
            文章摘要
          </h3>
          <p class="summary-text">{{ detail.summary }}</p>
        </div>

        <div class="sidebar-card tips-card">
          <h3 class="sidebar-title">
            <el-icon :size="16"><Star /></el-icon>
            收藏词汇
          </h3>
          <ul class="tips-list">
            <li>用鼠标<strong>选中</strong>文章中的英文单词</li>
            <li>弹出卡片后可查看释义和例句</li>
            <li>点击「<strong>收藏</strong>」按钮即可保存到生词本</li>
            <li>在「个人中心 → 收藏词汇」中管理生词本</li>
          </ul>
        </div>
      </aside>
    </div>

    <!-- Word Popover -->
    <WordPopover
      v-if="showPopover"
      :word="selectedWord"
      :position="popoverPosition"
      @close="showPopover = false"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getReadingDetail } from '@/api/reading'
import { submitLearningRecord, getLearningStatus, cancelLearningRecord } from '@/api/learning'
import { getTestStatus } from '@/api/test'
import { ElMessage, ElMessageBox } from 'element-plus'
import WordPopover from '@/components/ui/WordPopover.vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const detail = ref({})
const progress = ref(0)
const completed = ref(false)
const completing = ref(false)
const testCompleted = ref(false)
const startTime = ref(Date.now())

// Word selection
const showPopover = ref(false)
const selectedWord = ref('')
const popoverPosition = ref({ x: 0, y: 0 })
const articleBodyRef = ref(null)

const formattedContent = computed(() => {
  if (!detail.value.content) return ''
  return detail.value.content
    .split('\n')
    .filter(p => p.trim())
    .map(p => `<p>${p}</p>`)
    .join('')
})

let _popoverJustShown = false

function handleTextSelect(e) {
  const selection = window.getSelection()
  const text = selection.toString().trim()

  if (text && /^[a-zA-Z'-]+$/.test(text) && text.length > 1) {
    const range = selection.getRangeAt(0)
    const rect = range.getBoundingClientRect()
    selectedWord.value = text.toLowerCase()
    popoverPosition.value = {
      x: rect.left + rect.width / 2,
      y: rect.top,
    }
    showPopover.value = true
    _popoverJustShown = true
    e.stopPropagation()
  } else if (!e.target.closest('.word-popover')) {
    showPopover.value = false
  }
}

function handleDocClick(e) {
  if (_popoverJustShown) {
    _popoverJustShown = false
    return
  }
  if (showPopover.value) {
    const popoverEl = document.querySelector('.word-popover')
    if (popoverEl && !popoverEl.contains(e.target)) {
      showPopover.value = false
    }
  }
}

async function markComplete() {
  if (completed.value) {
    try {
      await ElMessageBox.confirm('确定取消已读状态吗？', '取消已读', {
        confirmButtonText: '确定取消',
        cancelButtonText: '保留',
        type: 'warning',
      })
      await cancelLearningRecord('READING', detail.value.id)
      completed.value = false
      progress.value = 0
      ElMessage.success('已取消已读状态')
    } catch {
      // user cancelled or api error
    }
    return
  }
  completing.value = true
  try {
    const duration = Math.floor((Date.now() - startTime.value) / 1000)
    await submitLearningRecord({
      materialType: 'READING',
      materialId: detail.value.id,
      progress: 100,
      duration,
    })
    completed.value = true
    progress.value = 100
    ElMessage.success('已标记为完成阅读！')
  } catch {
    // handled by interceptor
  } finally {
    completing.value = false
  }
}

function goToTest() {
  router.push({
    name: 'Test',
    query: { materialType: 'READING', materialId: detail.value.id },
  })
}

// Track scroll progress
function handleScroll() {
  if (!articleBodyRef.value || completed.value) return
  const el = articleBodyRef.value
  const rect = el.getBoundingClientRect()
  const windowHeight = window.innerHeight
  const totalHeight = el.scrollHeight
  const scrolled = Math.max(0, -rect.top + windowHeight)
  const pct = Math.min(100, Math.round((scrolled / totalHeight) * 100))
  if (pct > progress.value) {
    progress.value = pct
  }
}

async function fetchDetail() {
  loading.value = true
  try {
    const res = await getReadingDetail(route.params.id)
    detail.value = res.data || {}
    // 加载已读状态和测试状态
    try {
      const statusRes = await getLearningStatus('READING', detail.value.id)
      const record = statusRes.data
      if (record && record.completed) {
        completed.value = true
        progress.value = record.progress || 100
      }
    } catch { /* ignore */ }
    try {
      const testRes = await getTestStatus('READING', detail.value.id)
      testCompleted.value = testRes.data === true
    } catch { /* ignore */ }
  } catch {
    detail.value = {}
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchDetail()
  startTime.value = Date.now()
  window.addEventListener('scroll', handleScroll, { passive: true })
  document.addEventListener('click', handleDocClick)
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', handleScroll)
  document.removeEventListener('click', handleDocClick)
})
</script>

<style scoped>
.reading-detail-page {
  display: flex;
  flex-direction: column;
  gap: var(--space-5);
}

.breadcrumb-bar {
  margin-bottom: var(--space-2);
}

.detail-layout {
  display: grid;
  grid-template-columns: 1fr 280px;
  gap: var(--space-6);
  align-items: start;
}

/* Article Main */
.article-main {
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-sm);
  overflow: hidden;
}

.article-header {
  padding: var(--space-8);
  border-bottom: 1px solid var(--border-default);
  background: linear-gradient(180deg, #F8FAF9 0%, transparent 100%);
}

.article-badges {
  display: flex;
  gap: var(--space-2);
  margin-bottom: var(--space-4);
}

.badge {
  font-size: var(--text-xs);
  font-weight: var(--font-semibold);
  padding: var(--space-1) var(--space-3);
  border-radius: var(--radius-full);
}

.badge-level {
  background: #ECFDF5;
  color: var(--color-primary-dark);
}

.badge-category {
  background: #EFF6FF;
  color: var(--color-secondary-dark);
}

.article-title {
  font-family: var(--font-heading);
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  line-height: var(--leading-tight);
  margin-bottom: var(--space-4);
}

.article-meta {
  display: flex;
  gap: var(--space-5);
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: var(--space-1);
  font-size: var(--text-sm);
  color: var(--text-tertiary);
}

/* Article Body */
.article-body {
  padding: var(--space-8);
}

.article-content :deep(p) {
  font-size: var(--text-base);
  line-height: 1.9;
  color: var(--text-primary);
  margin-bottom: var(--space-5);
  text-align: justify;
}

.article-content :deep(p)::selection {
  background: var(--color-primary-lightest);
  color: var(--color-primary-darker);
}

/* Actions */
.article-actions {
  padding: var(--space-6) var(--space-8);
  border-top: 1px solid var(--border-default);
  display: flex;
  gap: var(--space-3);
  background: var(--color-neutral-50);
}

/* Sidebar */
.article-sidebar {
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
  position: sticky;
  top: 80px;
}

.sidebar-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  padding: var(--space-5);
  box-shadow: var(--shadow-sm);
}

.sidebar-title {
  font-family: var(--font-heading);
  font-size: var(--text-sm);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: var(--space-2);
  margin-bottom: var(--space-4);
  padding-bottom: var(--space-3);
  border-bottom: 1px solid var(--border-default);
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.info-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.info-label {
  font-size: var(--text-sm);
  color: var(--text-tertiary);
}

.info-value {
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
  color: var(--text-primary);
}

.summary-text {
  font-size: var(--text-sm);
  color: var(--text-secondary);
  line-height: var(--leading-relaxed);
}

@media (max-width: 1024px) {
  .detail-layout {
    grid-template-columns: 1fr;
  }

  .article-sidebar {
    position: static;
  }
}

@media (max-width: 768px) {
  .article-header {
    padding: var(--space-5);
  }

  .article-body {
    padding: var(--space-5);
  }

  .article-actions {
    padding: var(--space-4) var(--space-5);
    flex-direction: column;
  }
}
.tips-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.tips-list li {
  font-size: var(--text-xs);
  color: var(--text-secondary);
  line-height: var(--leading-relaxed);
  padding-left: var(--space-4);
  position: relative;
}

.tips-list li::before {
  content: '•';
  position: absolute;
  left: var(--space-1);
  color: var(--color-primary);
  font-weight: bold;
}
</style>
