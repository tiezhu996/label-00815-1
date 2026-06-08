<template>
  <teleport to="body">
    <div
      class="word-popover"
      :style="popoverStyle"
      v-show="visible"
      ref="popoverRef"
    >
      <div class="popover-arrow"></div>

      <!-- Loading State -->
      <div v-if="loading" class="popover-loading">
        <el-icon class="is-loading" :size="18"><Loading /></el-icon>
        <span>查询中...</span>
      </div>

      <!-- Result -->
      <div v-else-if="wordData" class="popover-content">
        <div class="word-header">
          <h4 class="word-text">{{ wordData.word }}</h4>
          <span class="word-phonetic" v-if="wordData.phonetic">/{{ wordData.phonetic }}/</span>
        </div>
        <p class="word-meaning">{{ wordData.meaning || '暂无释义' }}</p>
        <p class="word-example" v-if="wordData.exampleSentence">
          {{ wordData.exampleSentence }}
        </p>
        <div class="popover-actions">
          <el-button
            type="primary"
            size="small"
            :loading="favoriting"
            @click="handleFavorite"
          >
            <el-icon><Star /></el-icon>
            收藏
          </el-button>
          <el-button size="small" @click="emit('close')">
            关闭
          </el-button>
        </div>
      </div>

      <!-- Not Found -->
      <div v-else class="popover-empty">
        <p class="empty-word">{{ word }}</p>
        <p class="empty-text">未找到该词汇</p>
        <el-button size="small" @click="emit('close')">关闭</el-button>
      </div>
    </div>
  </teleport>
</template>

<script setup>
import { ref, computed, watch, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { searchVocabulary } from '@/api/vocabulary'
import { addFavorite } from '@/api/favorite'
import { ElMessage } from 'element-plus'

const props = defineProps({
  word: { type: String, required: true },
  position: { type: Object, required: true }, // { x, y }
})

const emit = defineEmits(['close'])

const popoverRef = ref(null)
const visible = ref(false)
const loading = ref(false)
const favoriting = ref(false)
const wordData = ref(null)

const popoverStyle = computed(() => {
  const x = props.position.x
  const y = props.position.y
  return {
    position: 'fixed',
    left: `${x}px`,
    top: `${y - 10}px`,
    transform: 'translate(-50%, -100%)',
    zIndex: 'var(--z-popover)',
  }
})

async function lookupWord() {
  if (!props.word) return
  loading.value = true
  visible.value = true
  wordData.value = null
  try {
    const res = await searchVocabulary(props.word)
    wordData.value = res.data || null
  } catch {
    wordData.value = null
  } finally {
    loading.value = false
  }
}

async function handleFavorite() {
  if (!wordData.value?.id) {
    ElMessage.warning('无法收藏，词汇信息不完整')
    return
  }
  favoriting.value = true
  try {
    await addFavorite({ vocabularyId: wordData.value.id, note: '' })
    ElMessage.success(`已收藏 "${wordData.value.word}"`)
    emit('close')
  } catch {
    // handled by interceptor
  } finally {
    favoriting.value = false
  }
}

watch(() => props.word, (newWord) => {
  if (newWord) {
    lookupWord()
  }
}, { immediate: true })

onMounted(() => {
  nextTick(() => {
    visible.value = true
  })
})
</script>

<style scoped>
.word-popover {
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-xl);
  padding: var(--space-4);
  min-width: 260px;
  max-width: 360px;
  animation: popoverIn 200ms cubic-bezier(0.34, 1.56, 0.64, 1);
}

@keyframes popoverIn {
  from {
    opacity: 0;
    transform: translate(-50%, -100%) scale(0.9) translateY(8px);
  }
  to {
    opacity: 1;
    transform: translate(-50%, -100%) scale(1) translateY(0);
  }
}

.popover-arrow {
  position: absolute;
  bottom: -6px;
  left: 50%;
  transform: translateX(-50%) rotate(45deg);
  width: 12px;
  height: 12px;
  background: var(--bg-surface);
  border-right: 1px solid var(--border-default);
  border-bottom: 1px solid var(--border-default);
}

/* Loading */
.popover-loading {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-2);
  color: var(--text-tertiary);
  font-size: var(--text-sm);
}

/* Content */
.popover-content {
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.word-header {
  display: flex;
  align-items: baseline;
  gap: var(--space-2);
}

.word-text {
  font-family: var(--font-heading);
  font-size: var(--text-lg);
  font-weight: var(--font-bold);
  color: var(--text-primary);
}

.word-phonetic {
  font-size: var(--text-sm);
  color: var(--text-tertiary);
  font-style: italic;
}

.word-meaning {
  font-size: var(--text-sm);
  color: var(--text-secondary);
  line-height: var(--leading-relaxed);
}

.word-example {
  font-size: var(--text-xs);
  color: var(--text-tertiary);
  line-height: var(--leading-relaxed);
  background: var(--color-neutral-50);
  padding: var(--space-2) var(--space-3);
  border-radius: var(--radius-sm);
  font-style: italic;
}

.popover-actions {
  display: flex;
  gap: var(--space-2);
  padding-top: var(--space-2);
  border-top: 1px solid var(--border-default);
}

/* Empty */
.popover-empty {
  text-align: center;
  padding: var(--space-2);
}

.empty-word {
  font-family: var(--font-heading);
  font-size: var(--text-lg);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  margin-bottom: var(--space-1);
}

.empty-text {
  font-size: var(--text-sm);
  color: var(--text-tertiary);
  margin-bottom: var(--space-3);
}
</style>
