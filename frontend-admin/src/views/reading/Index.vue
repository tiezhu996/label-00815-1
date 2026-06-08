<template>
  <div class="reading-page">
    <div class="page-header">
      <div>
        <h2 class="page-title">阅读管理</h2>
        <p class="page-desc">管理阅读训练材料，支持发布/下架控制</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增阅读材料</el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar card">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="搜索标题/内容"
            clearable
            :prefix-icon="Search"
            @keyup.enter="loadData"
          />
        </el-form-item>
        <el-form-item label="等级">
          <el-select v-model="levelIdSelect" placeholder="全部等级" clearable>
            <el-option
              v-for="item in levelOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="statusSelect" placeholder="全部状态" clearable>
            <el-option label="草稿" value="DRAFT" />
            <el-option label="已发布" value="PUBLISHED" />
            <el-option label="已下架" value="UNPUBLISHED" />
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
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="title-cell">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="levelName" label="等级" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small">{{ row.levelName || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类" width="120" align="center" />
        <el-table-column prop="wordCount" label="字数" width="80" align="center" />
        <el-table-column prop="difficulty" label="难度" width="100" align="center">
          <template #default="{ row }">
            <el-rate v-model="row.difficulty" disabled :max="5" size="small" />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag
              size="small"
              :type="row.status === 1 ? 'success' : row.status === 0 ? 'warning' : 'info'"
            >
              {{ statusToLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="240" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" :icon="Edit" @click="openDialog(row)">
              编辑
            </el-button>
            <el-button
              v-if="row.status !== 1"
              type="success"
              link
              size="small"
              :icon="Upload"
              @click="handlePublish(row.id)"
            >
              发布
            </el-button>
            <el-button
              v-if="row.status === 1"
              type="warning"
              link
              size="small"
              :icon="Download"
              @click="handleUnpublish(row.id)"
            >
              下架
            </el-button>
            <el-popconfirm
              title="确定要删除此阅读材料吗？"
              @confirm="handleDelete(row.id)"
            >
              <template #reference>
                <el-button type="danger" link size="small" :icon="Delete">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="query.current"
          v-model:page-size="query.size"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑阅读材料' : '新增阅读材料'"
      width="760px"
      :close-on-click-modal="false"
      destroy-on-close
      top="5vh"
      append-to-body
    >
      <el-form
        ref="dialogFormRef"
        :model="dialogForm"
        :rules="dialogRules"
        label-width="100px"
        label-position="right"
      >
        <el-form-item label="标题" prop="title">
          <el-input v-model="dialogForm.title" placeholder="请输入阅读材料标题" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="等级" prop="levelId">
              <el-select
                v-model="dialogForm.levelId"
                placeholder="请选择等级"
                class="w-full"
                teleported
                popper-class="admin-dialog-select-popper"
                :popper-options="{ strategy: 'fixed' }"
              >
                <el-option
                  v-for="item in levelOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select
                v-model="dialogForm.categoryId"
                placeholder="请选择分类"
                clearable
                class="w-full"
                teleported
                popper-class="admin-dialog-select-popper"
                :popper-options="{ strategy: 'fixed' }"
              >
                <el-option
                  v-for="item in categoryOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="字数">
              <el-input-number v-model="dialogForm.wordCount" :min="0" :step="50" class="w-full" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="难度">
              <el-rate v-model="dialogForm.difficulty" :max="5" show-score />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="摘要" prop="summary">
          <el-input
            v-model="dialogForm.summary"
            type="textarea"
            :rows="3"
            placeholder="请输入材料摘要"
          />
        </el-form-item>
        <el-form-item label="正文内容" prop="content">
          <el-input
            v-model="dialogForm.content"
            type="textarea"
            :rows="10"
            placeholder="请输入阅读材料正文"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          {{ editingId ? '保存修改' : '确认新增' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import {
  getReadingList, createReading, updateReading,
  deleteReading, publishReading, unpublishReading,
} from '@/api/reading'
import { getCategoryOptions } from '@/api/category'
import { formatDateTime } from '@/utils/format'
import {
  Plus, Search, Refresh, Edit, Delete, Upload, Download,
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const query = reactive({ current: 1, size: 10, keyword: '', levelId: '', status: '' })
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const levelIdSelect = ref('')
const statusSelect = ref('')
watch(() => query.levelId, (v) => { levelIdSelect.value = v == null ? '' : String(v) }, { immediate: true })
watch(() => query.status, (v) => { statusSelect.value = v == null ? '' : String(v) }, { immediate: true })
watch(levelIdSelect, (v) => { query.levelId = v == null ? '' : v }, { deep: true })
watch(statusSelect, (v) => { query.status = v == null ? '' : v }, { deep: true })

const levelOptions = [
  { label: 'A1 入门', value: '1' },
  { label: 'A2 初级', value: '2' },
  { label: 'B1 中级', value: '3' },
  { label: 'B2 中高级', value: '4' },
  { label: 'C1 高级', value: '5' },
  { label: 'C2 精通', value: '6' },
]

const categoryOptions = ref([])

const dialogVisible = ref(false)
const dialogFormRef = ref(null)
const editingId = ref(null)
const submitLoading = ref(false)

const dialogForm = reactive({
  title: '',
  content: '',
  summary: '',
  levelId: '',
  categoryId: '',
  wordCount: 0,
  difficulty: 3,
})

const dialogRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入正文内容', trigger: 'blur' }],
  levelId: [{ required: true, message: '请选择等级', trigger: 'change' }],
}

function statusToNumber(s) {
  if (s === 'PUBLISHED') return 1
  if (s === 'DRAFT') return 0
  if (s === 'UNPUBLISHED') return 2
  return undefined
}
function statusToLabel(n) {
  if (n === 1) return '已发布'
  if (n === 0) return '草稿'
  if (n === 2) return '已下架'
  return '-'
}

async function loadData() {
  loading.value = true
  try {
    const params = { ...query }
    if (params.levelId !== '' && params.levelId != null) params.levelId = Number(params.levelId)
    else delete params.levelId
    const statusNum = statusToNumber(params.status)
    if (statusNum !== undefined) params.status = statusNum
    else delete params.status
    const res = await getReadingList(params)
    const data = res.data || {}
    tableData.value = data.records || []
    total.value = data.total || 0
  } catch {
    tableData.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  Object.assign(query, { keyword: '', levelId: '', status: '', current: 1 })
  loadData()
}

function openDialog(row) {
  dialogVisible.value = true
  if (row) {
    editingId.value = row.id
    Object.assign(dialogForm, {
      title: row.title || '',
      content: row.content || '',
      summary: row.summary || '',
      levelId: row.levelId != null ? String(row.levelId) : '',
      categoryId: row.categoryId != null ? Number(row.categoryId) : null,
      wordCount: row.wordCount || 0,
      difficulty: row.difficulty || 3,
    })
  } else {
    editingId.value = null
    Object.assign(dialogForm, {
      title: '', content: '', summary: '',
      levelId: '', categoryId: null, wordCount: 0, difficulty: 3,
    })
  }
}

async function handleSubmit() {
  const valid = await dialogFormRef.value?.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (editingId.value) {
      await updateReading(editingId.value, dialogForm)
      ElMessage.success('更新成功')
    } else {
      await createReading(dialogForm)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(id) {
  try {
    await deleteReading(id)
    ElMessage.success('删除成功')
    loadData()
  } catch { /* handled */ }
}

async function handlePublish(id) {
  try {
    await publishReading(id)
    ElMessage.success('发布成功')
    loadData()
  } catch { /* handled */ }
}

async function handleUnpublish(id) {
  try {
    await unpublishReading(id)
    ElMessage.success('已下架')
    loadData()
  } catch { /* handled */ }
}

async function loadCategoryOptions() {
  try {
    const res = await getCategoryOptions('READING')
    categoryOptions.value = (res.data || []).map((item) => ({ label: item.name, value: item.id != null ? Number(item.id) : null }))
  } catch {
    categoryOptions.value = []
  }
}

onMounted(() => {
  loadData()
  loadCategoryOptions()
})
</script>

<style scoped>
.reading-page {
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
.title-cell {
  font-weight: var(--font-semibold);
  color: var(--color-neutral-800);
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding-top: var(--spacing-4);
}
.w-full { width: 100%; }
</style>
