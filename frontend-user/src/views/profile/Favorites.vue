<template>
  <div class="favorites-page">
    <!-- Page Header -->
    <div class="page-header animate-fade-in-up">
      <div class="header-content">
        <h1 class="page-title">
          <el-icon :size="28"><Star /></el-icon>
          收藏词汇
        </h1>
        <p class="page-desc">管理你收藏的词汇，标记掌握状态</p>
      </div>
      <div class="header-actions">
        <el-radio-group v-model="filterMastered" @change="fetchFavorites">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button value="false">未掌握</el-radio-button>
          <el-radio-button value="true">已掌握</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- Vocabulary List -->
    <div class="vocab-grid" v-loading="loading">
      <div
        v-for="(item, index) in favoriteList"
        :key="item.id"
        class="vocab-card animate-fade-in-up"
        :style="{ animationDelay: `${(index % 8) * 50}ms` }"
        :class="{ mastered: item.mastered }"
      >
        <div class="vocab-header">
          <div class="vocab-word-group">
            <h3 class="vocab-word">{{ item.word || item.vocabulary?.word }}</h3>
            <span class="vocab-phonetic" v-if="item.phonetic || item.vocabulary?.phonetic">
              /{{ item.phonetic || item.vocabulary?.phonetic }}/
            </span>
          </div>
          <div class="vocab-actions">
            <el-tooltip :content="item.mastered ? '标记为未掌握' : '标记为已掌握'" placement="top">
              <el-button
                :type="item.mastered ? 'success' : 'default'"
                circle
                size="small"
                @click="handleToggleMastered(item)"
                :loading="item._toggling"
              >
                <el-icon><Select v-if="item.mastered" /><Close v-else /></el-icon>
              </el-button>
            </el-tooltip>
            <el-tooltip content="取消收藏" placement="top">
              <el-button
                type="danger"
                circle
                size="small"
                plain
                @click="handleRemove(item)"
                :loading="item._removing"
              >
                <el-icon><Delete /></el-icon>
              </el-button>
            </el-tooltip>
          </div>
        </div>

        <p class="vocab-meaning">{{ item.meaning || item.vocabulary?.meaning || '暂无释义' }}</p>

        <p class="vocab-example" v-if="item.exampleSentence || item.vocabulary?.exampleSentence">
          <el-icon :size="12"><ChatDotRound /></el-icon>
          {{ item.exampleSentence || item.vocabulary?.exampleSentence }}
        </p>

        <div class="vocab-footer" v-if="item.note">
          <span class="vocab-note">
            <el-icon :size="12"><Memo /></el-icon>
            {{ item.note }}
          </span>
        </div>

        <div class="mastered-badge" v-if="item.mastered">
          <el-icon :size="12"><Select /></el-icon>
          已掌握
        </div>
      </div>
    </div>

    <el-empty
      v-if="!loading && favoriteList.length === 0"
      description="暂无收藏词汇，在阅读或听力中选中单词即可收藏"
      :image-size="120"
    />

    <!-- Pagination -->
    <div class="pagination-wrap" v-if="total > 0">
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="total"
        :page-sizes="[12, 24, 48]"
        layout="total, sizes, prev, pager, next"
        @current-change="fetchFavorites"
        @size-change="fetchFavorites"
        background
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getFavoriteList, removeFavorite, toggleMastered } from '@/api/favorite'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const favoriteList = ref([])
const total = ref(0)
const filterMastered = ref('')

const pagination = reactive({
  current: 1,
  size: 12,
})

async function fetchFavorites() {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
    }
    if (filterMastered.value !== '') {
      params.mastered = filterMastered.value
    }
    const res = await getFavoriteList(params)
    const data = res.data || {}
    favoriteList.value = (data.records || []).map(item => ({
      ...item,
      _toggling: false,
      _removing: false,
    }))
    total.value = data.total || 0
  } catch {
    favoriteList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function handleToggleMastered(item) {
  item._toggling = true
  try {
    await toggleMastered(item.id, !item.mastered)
    item.mastered = !item.mastered
    ElMessage.success(item.mastered ? '已标记为掌握' : '已标记为未掌握')
  } catch {
    // handled by interceptor
  } finally {
    item._toggling = false
  }
}

async function handleRemove(item) {
  try {
    await ElMessageBox.confirm(
      `确定取消收藏 "${item.word || item.vocabulary?.word}" 吗？`,
      '取消收藏',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
  } catch {
    return
  }

  item._removing = true
  try {
    await removeFavorite(item.id)
    ElMessage.success('已取消收藏')
    fetchFavorites()
  } catch {
    // handled by interceptor
  } finally {
    item._removing = false
  }
}

onMounted(() => {
  fetchFavorites()
})
</script>

<style scoped>
.favorites-page {
  display: flex;
  flex-direction: column;
  gap: var(--space-6);
}

.page-header {
  background: linear-gradient(135deg, #FFFBEB, #FEF3C7);
  border-radius: var(--radius-xl);
  padding: var(--space-6) var(--space-8);
  border: 1px solid #FDE68A;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: var(--space-4);
}

.page-title {
  font-family: var(--font-heading);
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--color-accent-darker);
  display: flex;
  align-items: center;
  gap: var(--space-3);
  margin-bottom: var(--space-1);
}

.page-desc {
  font-size: var(--text-sm);
  color: var(--color-accent-dark);
  opacity: 0.8;
}

/* Vocab Grid */
.vocab-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--space-4);
}

.vocab-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  padding: var(--space-5);
  transition: all var(--transition-base);
  box-shadow: var(--shadow-sm);
  position: relative;
  overflow: hidden;
}

.vocab-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
  border-color: var(--color-accent-lighter);
}

.vocab-card.mastered {
  border-color: var(--color-primary-lighter);
  background: linear-gradient(180deg, #ECFDF5 0%, var(--bg-surface) 30%);
}

.vocab-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: var(--space-3);
}

.vocab-word {
  font-family: var(--font-heading);
  font-size: var(--text-xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
}

.vocab-phonetic {
  font-size: var(--text-sm);
  color: var(--text-tertiary);
  font-style: italic;
}

.vocab-actions {
  display: flex;
  gap: var(--space-1);
  flex-shrink: 0;
}

.vocab-meaning {
  font-size: var(--text-sm);
  color: var(--text-secondary);
  line-height: var(--leading-relaxed);
  margin-bottom: var(--space-3);
}

.vocab-example {
  font-size: var(--text-xs);
  color: var(--text-tertiary);
  line-height: var(--leading-relaxed);
  background: var(--color-neutral-50);
  padding: var(--space-2) var(--space-3);
  border-radius: var(--radius-md);
  display: flex;
  align-items: flex-start;
  gap: var(--space-1);
  font-style: italic;
}

.vocab-footer {
  margin-top: var(--space-3);
  padding-top: var(--space-2);
  border-top: 1px solid var(--border-default);
}

.vocab-note {
  font-size: var(--text-xs);
  color: var(--text-tertiary);
  display: flex;
  align-items: center;
  gap: var(--space-1);
}

.mastered-badge {
  position: absolute;
  top: var(--space-3);
  right: -24px;
  background: var(--color-primary);
  color: white;
  font-size: 10px;
  font-weight: var(--font-semibold);
  padding: 2px var(--space-6);
  transform: rotate(45deg);
  display: flex;
  align-items: center;
  gap: 2px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: var(--space-4) 0;
}

@media (max-width: 1024px) {
  .vocab-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .page-header {
    padding: var(--space-5);
    flex-direction: column;
    align-items: flex-start;
  }

  .vocab-grid {
    grid-template-columns: 1fr;
  }
}
</style>
