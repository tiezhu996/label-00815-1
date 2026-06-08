<template>
  <div class="student-page">
    <div class="page-header">
      <div>
        <h2 class="page-title">学员管理</h2>
        <p class="page-desc">管理系统注册学员，支持状态切换和学习详情查看</p>
      </div>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar card">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="搜索用户名/昵称/邮箱"
            clearable
            :prefix-icon="Search"
            @keyup.enter="loadData"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="statusSelect" placeholder="全部状态" clearable>
            <el-option label="正常" value="ACTIVE" />
            <el-option label="已禁用" value="DISABLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">搜索</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 数据表格 -->
    <div class="table-wrapper card">
      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="username" label="用户名" width="140">
          <template #default="{ row }">
            <span class="username-cell">{{ row.username }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="昵称" width="140" />
        <el-table-column prop="email" label="邮箱" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              active-text="正常"
              inactive-text="禁用"
              inline-prompt
              :loading="row._switching"
              @change="(val) => handleToggleStatus(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column prop="lastLoginAt" label="最近登录" width="170" />
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" :icon="View" @click="openDetail(row)">
              详情
            </el-button>
            <el-popconfirm
              title="确定要重置此学员的密码吗？"
              @confirm="handleResetPassword(row.id)"
            >
              <template #reference>
                <el-button type="warning" link size="small" :icon="Key">重置密码</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="query.current"
          v-model:page-size="query.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>

    <!-- 学员详情抽屉 -->
    <el-drawer v-model="detailVisible" title="学员详情" size="480px" destroy-on-close append-to-body>
      <div v-if="detailData" class="detail-content">
        <div class="detail-avatar-section">
          <el-avatar :size="64" class="detail-avatar">
            {{ detailData.nickname?.charAt(0) || 'U' }}
          </el-avatar>
          <div class="detail-name">
            <h3>{{ detailData.nickname || detailData.username }}</h3>
            <p>@{{ detailData.username }}</p>
          </div>
        </div>

        <el-descriptions :column="1" border class="detail-descriptions">
          <el-descriptions-item label="用户ID">{{ detailData.id }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ detailData.username }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ detailData.nickname || '-' }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ detailData.email || '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="detailData.status === 1 ? 'success' : 'danger'" size="small">
              {{ detailData.status === 1 ? '正常' : '已禁用' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ formatDateTime(detailData.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="最近登录">{{ detailData.lastLoginAt || '-' }}</el-descriptions-item>
        </el-descriptions>

        <div v-if="detailData.learningStats" class="learning-stats">
          <h4 class="stats-title">学习统计</h4>
          <div class="stats-grid">
            <div class="stats-item">
              <span class="stats-value">{{ detailData.learningStats.vocabularyLearned || 0 }}</span>
              <span class="stats-label">已学词汇</span>
            </div>
            <div class="stats-item">
              <span class="stats-value">{{ detailData.learningStats.readingCompleted || 0 }}</span>
              <span class="stats-label">完成阅读</span>
            </div>
            <div class="stats-item">
              <span class="stats-value">{{ detailData.learningStats.listeningCompleted || 0 }}</span>
              <span class="stats-label">完成听力</span>
            </div>
            <div class="stats-item">
              <span class="stats-value">{{ detailData.learningStats.testScore || 0 }}</span>
              <span class="stats-label">平均分</span>
            </div>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { formatDateTime } from '@/utils/format'
import { getUserList, getUserDetail, toggleUserStatus, resetPassword } from '@/api/user'
import { Search, Refresh, View, Key } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const query = reactive({ current: 1, size: 10, keyword: '', status: '', role: 'STUDENT' })
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const statusSelect = ref('')
watch(() => query.status, (v) => { statusSelect.value = v == null ? '' : String(v) }, { immediate: true })
watch(statusSelect, (v) => { query.status = v == null ? '' : v }, { deep: true })

const detailVisible = ref(false)
const detailData = ref(null)

async function loadData() {
  loading.value = true
  try {
    const params = { ...query }
    if (params.status === 'ACTIVE') params.status = 1
    else if (params.status === 'DISABLED') params.status = 0
    else delete params.status
    const res = await getUserList(params)
    const data = res.data || {}
    tableData.value = (data.records || []).map((r) => ({ ...r, _switching: false }))
    total.value = data.total || 0
  } catch {
    tableData.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  Object.assign(query, { keyword: '', status: '', current: 1 })
  loadData()
}

async function handleToggleStatus(row, active) {
  const newStatus = active ? 'ACTIVE' : 'DISABLED'
  row._switching = true
  try {
    await toggleUserStatus(row.id, newStatus)
    row.status = active ? 1 : 0
    ElMessage.success(active ? '已启用' : '已禁用')
  } catch {
    // 恢复原状
  } finally {
    row._switching = false
  }
}

async function handleResetPassword(id) {
  try {
    await resetPassword(id)
    ElMessage.success('密码已重置')
  } catch { /* handled */ }
}

async function openDetail(row) {
  detailVisible.value = true
  try {
    const res = await getUserDetail(row.id)
    detailData.value = res.data || row
  } catch {
    detailData.value = row
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.student-page {
  animation: pageEnter 0.5s var(--ease-out) both;
}
@keyframes pageEnter {
  from { opacity: 0; transform: translateY(16px); }
  to { opacity: 1; transform: translateY(0); }
}
.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: var(--spacing-6);
}
.page-title {
  font-family: var(--font-heading);
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--color-neutral-900);
  margin-bottom: var(--spacing-1);
}
.page-desc {
  font-size: var(--text-sm);
  color: var(--color-neutral-500);
}
.search-bar {
  padding: var(--spacing-4) var(--spacing-6);
  margin-bottom: var(--spacing-4);
}
.search-bar .el-select {
  min-width: 160px;
}
.table-wrapper {
  padding: var(--spacing-4);
}
.username-cell {
  font-weight: var(--font-semibold);
  color: var(--color-primary);
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding-top: var(--spacing-4);
}

/* ---- 详情抽屉 ---- */
.detail-content {
  padding: var(--spacing-4);
}
.detail-avatar-section {
  display: flex;
  align-items: center;
  gap: var(--spacing-4);
  margin-bottom: var(--spacing-6);
}
.detail-avatar {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-secondary) 100%);
  color: #fff;
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
}
.detail-name h3 {
  font-size: var(--text-lg);
  font-weight: var(--font-semibold);
  color: var(--color-neutral-900);
}
.detail-name p {
  font-size: var(--text-sm);
  color: var(--color-neutral-500);
}
.detail-descriptions {
  margin-bottom: var(--spacing-6);
}

/* ---- 学习统计 ---- */
.stats-title {
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  color: var(--color-neutral-800);
  margin-bottom: var(--spacing-4);
}
.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--spacing-4);
}
.stats-item {
  background: var(--color-neutral-50);
  border-radius: var(--radius-lg);
  padding: var(--spacing-4);
  text-align: center;
  border: 1px solid var(--color-neutral-200);
}
.stats-value {
  display: block;
  font-family: var(--font-heading);
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--color-primary);
  margin-bottom: var(--spacing-1);
}
.stats-label {
  font-size: var(--text-xs);
  color: var(--color-neutral-500);
}
</style>
