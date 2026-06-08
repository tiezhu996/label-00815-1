<template>
  <div class="listening-detail-page" v-loading="loading">
    <!-- Breadcrumb -->
    <div class="breadcrumb-bar animate-fade-in-up">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/listening' }">听力训练</el-breadcrumb-item>
        <el-breadcrumb-item>{{ detail.title || '听力详情' }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="detail-layout" v-if="detail.id">
      <!-- Main Content -->
      <div class="detail-main animate-fade-in-up delay-1">
        <!-- Header -->
        <div class="detail-header">
          <div class="header-badges">
            <span class="badge badge-level" v-if="detail.levelName">{{ detail.levelName }}</span>
            <span class="badge badge-category" v-if="detail.categoryName">{{ detail.categoryName }}</span>
          </div>
          <h1 class="detail-title">{{ detail.title }}</h1>
          <p class="detail-summary" v-if="detail.summary">{{ detail.summary }}</p>
        </div>

        <!-- Audio Player -->
        <div class="player-section">
          <AudioPlayer
            :src="audioSrc"
            @ended="handleAudioEnd"
            @timeupdate="handleTimeUpdate"
          />
        </div>

        <!-- Transcript -->
        <div class="transcript-section" v-if="detail.content || detail.transcript">
          <div class="transcript-header">
            <h2 class="section-title">
              <el-icon :size="18"><Document /></el-icon>
              原文文本
            </h2>
            <el-switch
              v-model="showTranscript"
              active-text="显示"
              inactive-text="隐藏"
              size="small"
            />
          </div>
          <transition name="el-fade-in">
            <div class="transcript-body" v-show="showTranscript">
              <div v-html="formattedTranscript" class="transcript-content" @mouseup="handleTextSelect"></div>
            </div>
          </transition>
        </div>

        <!-- Actions -->
        <div class="detail-actions">
          <el-button
            :type="completed ? 'default' : 'primary'"
            size="large"
            @click="markComplete"
            :loading="completing"
          >
            <el-icon><Finished /></el-icon>
            {{ completed ? '取消完成' : '标记为已完成' }}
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
      </div>

      <!-- Sidebar -->
      <aside class="detail-sidebar animate-fade-in-up delay-3">
        <div class="sidebar-card">
          <h3 class="sidebar-title">
            <el-icon :size="16"><InfoFilled /></el-icon>
            材料信息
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
              <span class="info-label">时长</span>
              <span class="info-value">{{ formatDuration(detail.duration) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">听力进度</span>
              <el-progress :percentage="progress" :stroke-width="8" :color="'var(--color-secondary)'" />
            </div>
          </div>
        </div>

        <div class="sidebar-card tips-card">
          <h3 class="sidebar-title">
            <el-icon :size="16"><MagicStick /></el-icon>
            听力技巧
          </h3>
          <ul class="tips-list">
            <li>先听整体大意，不要纠结每个单词</li>
            <li>注意关键词和语调变化</li>
            <li>可以先隐藏原文，多听几遍后再对照</li>
            <li>选中不认识的单词可以查词</li>
          </ul>
        </div>

        <div class="sidebar-card tips-card">
          <h3 class="sidebar-title">
            <el-icon :size="16"><Star /></el-icon>
            收藏词汇
          </h3>
          <ul class="tips-list">
            <li>用鼠标<strong>选中</strong>原文中的英文单词</li>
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
import { getListeningDetail } from '@/api/listening'
import { submitLearningRecord, getLearningStatus, cancelLearningRecord } from '@/api/learning'
import { getTestStatus } from '@/api/test'
import { ElMessage, ElMessageBox } from 'element-plus'
import AudioPlayer from '@/components/ui/AudioPlayer.vue'
import WordPopover from '@/components/ui/WordPopover.vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const detail = ref({})
const progress = ref(0)
const completed = ref(false)
const completing = ref(false)
const testCompleted = ref(false)
const showTranscript = ref(false)
const startTime = ref(Date.now())

// Word popover
const showPopover = ref(false)
const selectedWord = ref('')
const popoverPosition = ref({ x: 0, y: 0 })

const audioSrc = computed(() => {
  if (!detail.value.audioUrl) return ''
  if (detail.value.audioUrl.startsWith('http')) return detail.value.audioUrl
  return detail.value.audioUrl.startsWith('/') ? detail.value.audioUrl : `/uploads/audio/${detail.value.audioUrl}`
})

const formattedTranscript = computed(() => {
  const text = detail.value.content || detail.value.transcript || ''
  return text
    .split('\n')
    .filter(p => p.trim())
    .map(p => `<p>${p}</p>`)
    .join('')
})

function formatDuration(seconds) {
  if (!seconds) return '未知'
  const min = Math.floor(seconds / 60)
  const sec = seconds % 60
  return `${min}:${String(sec).padStart(2, '0')}`
}

function handleTimeUpdate(data) {
  if (data.duration > 0) {
    const pct = Math.round((data.currentTime / data.duration) * 100)
    if (pct > progress.value) {
      progress.value = pct
    }
  }
}

function handleAudioEnd() {
  progress.value = 100
}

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
      await ElMessageBox.confirm('确定取消已完成状态吗？', '取消完成', {
        confirmButtonText: '确定取消',
        cancelButtonText: '保留',
        type: 'warning',
      })
      await cancelLearningRecord('LISTENING', detail.value.id)
      completed.value = false
      progress.value = 0
      ElMessage.success('已取消完成状态')
    } catch {
      // user cancelled or api error
    }
    return
  }
  completing.value = true
  try {
    const duration = Math.floor((Date.now() - startTime.value) / 1000)
    await submitLearningRecord({
      materialType: 'LISTENING',
      materialId: detail.value.id,
      progress: 100,
      duration,
    })
    completed.value = true
    progress.value = 100
    ElMessage.success('已标记为完成听力！')
  } catch {
    // handled by interceptor
  } finally {
    completing.value = false
  }
}

function goToTest() {
  router.push({
    name: 'Test',
    query: { materialType: 'LISTENING', materialId: detail.value.id },
  })
}

async function fetchDetail() {
  loading.value = true
  try {
    const res = await getListeningDetail(route.params.id)
    detail.value = res.data || {}
    try {
      const statusRes = await getLearningStatus('LISTENING', detail.value.id)
      const record = statusRes.data
      if (record && record.completed) {
        completed.value = true
        progress.value = record.progress || 100
      }
    } catch { /* ignore */ }
    try {
      const testRes = await getTestStatus('LISTENING', detail.value.id)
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
  document.addEventListener('click', handleDocClick)
})

onBeforeUnmount(() => {
  document.removeEventListener('click', handleDocClick)
})
</script>

<style scoped>
.listening-detail-page {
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

/* Main */
.detail-main {
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-sm);
  overflow: hidden;
}

.detail-header {
  padding: var(--space-8);
  background: linear-gradient(180deg, #EFF6FF 0%, transparent 100%);
  border-bottom: 1px solid var(--border-default);
}

.header-badges {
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
  background: #EFF6FF;
  color: var(--color-secondary-dark);
}

.badge-category {
  background: #ECFDF5;
  color: var(--color-primary-dark);
}

.detail-title {
  font-family: var(--font-heading);
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  margin-bottom: var(--space-3);
}

.detail-summary {
  font-size: var(--text-sm);
  color: var(--text-secondary);
  line-height: var(--leading-relaxed);
}

/* Player Section */
.player-section {
  padding: var(--space-6) var(--space-8);
  border-bottom: 1px solid var(--border-default);
  background: var(--color-neutral-50);
}

/* Transcript */
.transcript-section {
  padding: var(--space-6) var(--space-8);
}

.transcript-header {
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
}

.transcript-body {
  background: var(--color-neutral-50);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  padding: var(--space-6);
}

.transcript-content :deep(p) {
  font-size: var(--text-base);
  line-height: 1.9;
  color: var(--text-primary);
  margin-bottom: var(--space-4);
}

/* Actions */
.detail-actions {
  padding: var(--space-6) var(--space-8);
  border-top: 1px solid var(--border-default);
  display: flex;
  gap: var(--space-3);
  background: var(--color-neutral-50);
}

/* Sidebar */
.detail-sidebar {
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

.tips-list {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.tips-list li {
  font-size: var(--text-sm);
  color: var(--text-secondary);
  line-height: var(--leading-relaxed);
  padding-left: var(--space-4);
  position: relative;
}

.tips-list li::before {
  content: '';
  position: absolute;
  left: 0;
  top: 8px;
  width: 6px;
  height: 6px;
  border-radius: var(--radius-full);
  background: var(--color-secondary);
}

@media (max-width: 1024px) {
  .detail-layout {
    grid-template-columns: 1fr;
  }

  .detail-sidebar {
    position: static;
  }
}

@media (max-width: 768px) {
  .detail-header {
    padding: var(--space-5);
  }

  .player-section {
    padding: var(--space-4);
  }

  .transcript-section {
    padding: var(--space-5);
  }

  .detail-actions {
    padding: var(--space-4) var(--space-5);
    flex-direction: column;
  }
}
</style>
