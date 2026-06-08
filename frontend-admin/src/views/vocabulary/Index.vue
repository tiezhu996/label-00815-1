<template>
  <div class="vocab-page">
    <div class="page-header">
      <div>
        <h2 class="page-title">词汇管理</h2>
        <p class="page-desc">管理系统中的英语词汇库，支持搜索、新增、编辑和批量审核</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="openDialog()">新增词汇</el-button>
        <el-button
          :icon="Checked"
          :disabled="!selectedIds.length"
          @click="handleBatchAudit('APPROVED')"
        >
          批量通过
        </el-button>
        <el-button
          :icon="Close"
          :disabled="!selectedIds.length"
          @click="handleBatchAudit('REJECTED')"
        >
          批量拒绝
        </el-button>
      </div>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar card">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="搜索单词/释义"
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
            <el-option label="待审核" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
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
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" :selectable="isPendingRow" />
        <el-table-column prop="word" label="单词" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="word-cell">{{ row.word }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="phonetic" label="音标" width="140" show-overflow-tooltip />
        <el-table-column prop="meaning" label="中文释义" min-width="160" show-overflow-tooltip />
        <el-table-column prop="levelName" label="等级" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="getLevelType(row.levelId)">
              {{ row.levelName || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="getStatusType(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" :icon="Edit" @click="openDialog(row)">
              编辑
            </el-button>
            <el-popconfirm
              title="确定要删除此词汇吗？"
              confirm-button-text="确定"
              cancel-button-text="取消"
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
          :page-sizes="[10, 20, 50, 100]"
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
      :title="editingId ? '编辑词汇' : '新增词汇'"
      width="600px"
      :close-on-click-modal="false"
      destroy-on-close
      append-to-body
    >
      <el-form
        ref="dialogFormRef"
        :model="dialogForm"
        :rules="dialogRules"
        label-width="100px"
        label-position="right"
      >
        <el-form-item label="单词" prop="word">
          <el-input v-model="dialogForm.word" placeholder="请输入英语单词" />
        </el-form-item>
        <el-form-item label="音标" prop="phonetic">
          <el-input v-model="dialogForm.phonetic" placeholder="请输入音标，如 /həˈləʊ/" />
        </el-form-item>
        <el-form-item label="中文释义" prop="translation">
          <el-input v-model="dialogForm.translation" placeholder="请输入中文翻译" />
        </el-form-item>
        <el-form-item label="英文定义" prop="definition">
          <el-input
            v-model="dialogForm.definition"
            type="textarea"
            :rows="3"
            placeholder="请输入英文定义"
          />
        </el-form-item>
        <el-form-item label="例句" prop="exampleSentence">
          <el-input
            v-model="dialogForm.exampleSentence"
            type="textarea"
            :rows="3"
            placeholder="请输入包含该单词的例句"
          />
        </el-form-item>
        <el-form-item label="等级" prop="levelId">
          <el-select
            v-model="dialogForm.levelId"
            placeholder="请选择等级"
            class="w-full"
            teleported
            popper-class="vocab-dialog-select-popper"
          >
            <el-option
              v-for="item in levelOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select
            v-model="categoryIdSelect"
            placeholder="请选择分类"
            clearable
            class="w-full"
            teleported
            popper-class="vocab-dialog-select-popper"
          >
            <el-option
              v-for="item in categoryOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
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
import { formatDateTime } from '@/utils/format'
import {
  getVocabularyList, createVocabulary, updateVocabulary,
  deleteVocabulary, batchAuditVocabulary,
} from '@/api/vocabulary'
import { getCategoryOptions } from '@/api/category'
import {
  Plus, Search, Refresh, Edit, Delete, Checked, Close,
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// ---- 查询参数 ----
const query = reactive({
  current: 1,
  size: 10,
  keyword: '',
  levelId: '',
  status: '',
})

// 筛选项用 ref，与 query 双向同步，确保 el-select 能正确展示选中
const levelIdSelect = ref('')
const statusSelect = ref('')
watch(() => query.levelId, (v) => { levelIdSelect.value = v == null ? '' : String(v) }, { immediate: true })
watch(() => query.status, (v) => { statusSelect.value = v == null ? '' : String(v) }, { immediate: true })
watch(levelIdSelect, (v) => { query.levelId = v == null ? '' : v }, { deep: true })
watch(statusSelect, (v) => { query.status = v == null ? '' : v }, { deep: true })

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const selectedIds = ref([])

// ---- 等级/分类选项 ----
const levelOptions = [
  { label: 'A1 入门', value: '1' },
  { label: 'A2 初级', value: '2' },
  { label: 'B1 中级', value: '3' },
  { label: 'B2 中高级', value: '4' },
  { label: 'C1 高级', value: '5' },
  { label: 'C2 精通', value: '6' },
]

const categoryOptions = ref([])
// 分类下拉与 dialogForm.categoryId 同步，统一用字符串以便 el-select 正确展示
const categoryIdSelect = ref('')
watch(() => dialogForm.categoryId, (v) => { categoryIdSelect.value = v == null || v === '' ? '' : String(v) }, { immediate: true })
watch(categoryIdSelect, (v) => { dialogForm.categoryId = v == null || v === '' ? '' : v }, { deep: true })

// ---- 弹窗 ----
const dialogVisible = ref(false)
const dialogFormRef = ref(null)
const editingId = ref(null)
const submitLoading = ref(false)

const dialogForm = reactive({
  word: '',
  phonetic: '',
  translation: '',
  definition: '',
  exampleSentence: '',
  levelId: '',
  categoryId: '',
})

const dialogRules = {
  word: [{ required: true, message: '请输入英语单词', trigger: 'blur' }],
  translation: [{ required: true, message: '请输入中文释义', trigger: 'blur' }],
  levelId: [{ required: true, message: '请选择等级', trigger: 'change' }],
}

// ---- 方法 ----
function vocabStatusToNumber(s) {
  if (s === 'PENDING') return 0
  if (s === 'APPROVED') return 1
  if (s === 'REJECTED') return 2
  return undefined
}

async function loadData() {
  loading.value = true
  try {
    const params = { ...query }
    if (params.levelId !== '' && params.levelId != null) params.levelId = Number(params.levelId)
    else delete params.levelId
    const statusNum = vocabStatusToNumber(params.status)
    if (statusNum !== undefined) params.status = statusNum
    else delete params.status
    const res = await getVocabularyList(params)
    const data = res.data || {}
    tableData.value = data.records || []
    total.value = data.total || 0
    selectedIds.value = []
  } catch {
    tableData.value = []
    total.value = 0
    selectedIds.value = []
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.keyword = ''
  query.levelId = ''
  query.status = ''
  query.current = 1
  loadData()
}

function handleSelectionChange(rows) {
  selectedIds.value = rows.map((r) => r.id)
}

function isPendingRow(row) {
  return Number(row?.status) === 0
}

async function openDialog(row) {
  if (categoryOptions.value.length === 0) await loadCategoryOptions()
  dialogVisible.value = true
  if (row) {
    editingId.value = row.id
    const catValue = (categoryOptions.value.find((o) => o.label === (row.category || ''))?.value) ?? ''
    Object.assign(dialogForm, {
      word: row.word || '',
      phonetic: row.phonetic || '',
      translation: row.meaning || '',
      definition: row.definition || '',
      exampleSentence: row.exampleSentence || '',
      levelId: row.levelId != null && row.levelId !== '' ? String(row.levelId) : '',
      categoryId: catValue,
    })
  } else {
    editingId.value = null
    Object.assign(dialogForm, {
      word: '',
      phonetic: '',
      translation: '',
      definition: '',
      exampleSentence: '',
      levelId: '',
      categoryId: '',
    })
  }
}

async function handleSubmit() {
  const valid = await dialogFormRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const payload = { ...dialogForm, meaning: dialogForm.translation }
    delete payload.translation
    payload.levelId = payload.levelId !== '' && payload.levelId != null ? Number(payload.levelId) : null
    const selectedCat = categoryOptions.value.find((o) => o.value === categoryIdSelect.value)
    payload.category = selectedCat ? selectedCat.label : null
    delete payload.categoryId
    if (editingId.value) {
      await updateVocabulary(editingId.value, payload)
      ElMessage.success('词汇更新成功')
    } else {
      await createVocabulary(payload)
      ElMessage.success('词汇新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch {
    // 错误已在拦截器中处理
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(id) {
  try {
    await deleteVocabulary(id)
    ElMessage.success('删除成功')
    loadData()
  } catch {
    // 错误已在拦截器中处理
  }
}

async function handleBatchAudit(status) {
  const label = status === 'APPROVED' ? '通过' : '拒绝'
  try {
    await ElMessageBox.confirm(
      `确定将选中的 ${selectedIds.value.length} 条词汇标记为"${label}"吗？`,
      '批量审核',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await batchAuditVocabulary({ ids: selectedIds.value, status })
    ElMessage.success(`批量${label}成功`)
    loadData()
  } catch {
    // 取消或失败
  }
}

async function loadCategoryOptions() {
  try {
    const res = await getCategoryOptions('VOCABULARY')
    categoryOptions.value = (res.data || []).map((item) => ({
      label: item.name || '',
      value: String(item.id),
    }))
  } catch {
    categoryOptions.value = []
  }
}

function getLevelType(levelId) {
  const map = { 1: '', 2: 'success', 3: 'warning', 4: 'danger', 5: 'info', 6: 'info' }
  return map[levelId] || ''
}

function getStatusType(status) {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] ?? 'info'
}

function getStatusLabel(status) {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝' }
  return map[status] ?? status
}

onMounted(() => {
  loadData()
  loadCategoryOptions()
})
</script>

<style scoped>
.vocab-page {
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

.header-actions {
  display: flex;
  gap: var(--spacing-2);
  flex-shrink: 0;
}

/* ---- 搜索栏 ---- */
.search-bar {
  padding: var(--spacing-4) var(--spacing-6);
  margin-bottom: var(--spacing-4);
}
.search-bar .el-select {
  min-width: 160px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 0;
}

/* ---- 表格 ---- */
.table-wrapper {
  padding: var(--spacing-4);
}

.word-cell {
  font-family: var(--font-heading);
  font-weight: var(--font-semibold);
  color: var(--color-primary);
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding-top: var(--spacing-4);
}

.w-full {
  width: 100%;
}
</style>
