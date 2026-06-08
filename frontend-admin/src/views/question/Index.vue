<template>
  <div class="question-page">
    <div class="page-header">
      <div>
        <h2 class="page-title">测试题管理</h2>
        <p class="page-desc">管理阅读和听力练习的测试题目</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增测试题</el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar card">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="搜索题目内容"
            clearable
            :prefix-icon="Search"
            @keyup.enter="loadData"
          />
        </el-form-item>
        <el-form-item label="题型">
          <el-select v-model="typeSelect" placeholder="全部题型" clearable>
            <el-option label="单选题" value="SINGLE_CHOICE" />
            <el-option label="多选题" value="MULTIPLE_CHOICE" />
            <el-option label="判断题" value="TRUE_FALSE" />
            <el-option label="填空题" value="FILL_BLANK" />
          </el-select>
        </el-form-item>
        <el-form-item label="材料类型">
          <el-select v-model="materialTypeSelect" placeholder="全部" clearable>
            <el-option label="阅读材料" value="READING" />
            <el-option label="听力材料" value="LISTENING" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="difficultySelect" placeholder="全部难度" clearable>
            <el-option label="简单" value="EASY" />
            <el-option label="中等" value="MEDIUM" />
            <el-option label="困难" value="HARD" />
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
        <el-table-column prop="questionText" label="题目内容" min-width="300" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="question-content">{{ row.questionText || row.content }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="questionType" label="题型" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="getTypeColor(row.questionType || row.type)">
              {{ getTypeLabel(row.questionType || row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="materialType" label="关联类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" effect="plain">
              {{ row.materialType === 'READING' ? '阅读' : '听力' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="难度/分值" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="(row.score || 0) <= 5 ? 'success' : (row.score || 0) <= 10 ? 'warning' : 'danger'">
              {{ row.score != null ? row.score + '分' : '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="分值" width="80" align="center" />
        <el-table-column prop="createdAt" label="创建时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" :icon="Edit" @click="openDialog(row)">
              编辑
            </el-button>
            <el-popconfirm
              title="确定要删除此测试题吗？"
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
      :title="editingId ? '编辑测试题' : '新增测试题'"
      width="720px"
      append-to-body
      :close-on-click-modal="false"
      destroy-on-close
      top="5vh"
    >
      <el-form
        ref="dialogFormRef"
        :model="dialogForm"
        :rules="dialogRules"
        label-width="100px"
        label-position="right"
      >
        <el-form-item label="题目内容" prop="content">
          <el-input
            v-model="dialogForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入题目内容"
          />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="题型" prop="type">
              <el-select v-model="dialogForm.type" placeholder="请选择题型" class="w-full">
                <el-option label="单选题" value="SINGLE_CHOICE" />
                <el-option label="多选题" value="MULTIPLE_CHOICE" />
                <el-option label="判断题" value="TRUE_FALSE" />
                <el-option label="填空题" value="FILL_BLANK" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="难度" prop="difficulty">
              <el-select v-model="dialogForm.difficulty" placeholder="请选择难度" class="w-full">
                <el-option label="简单" value="EASY" />
                <el-option label="中等" value="MEDIUM" />
                <el-option label="困难" value="HARD" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="关联类型" prop="materialType">
              <el-select v-model="dialogForm.materialType" placeholder="请选择" class="w-full">
                <el-option label="阅读材料" value="READING" />
                <el-option label="听力材料" value="LISTENING" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="材料ID" prop="materialId">
              <el-input-number v-model="dialogForm.materialId" :min="1" class="w-full" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 选项区 (选择题) -->
        <el-form-item
          v-if="dialogForm.type === 'SINGLE_CHOICE' || dialogForm.type === 'MULTIPLE_CHOICE'"
          label="选项"
          prop="options"
        >
          <div class="options-editor">
            <div
              v-for="(opt, idx) in dialogForm.options"
              :key="idx"
              class="option-row"
            >
              <el-tag size="small" type="info" class="option-label">{{ String.fromCharCode(65 + idx) }}</el-tag>
              <el-input
                v-model="dialogForm.options[idx]"
                :placeholder="`选项 ${String.fromCharCode(65 + idx)}`"
                class="option-input"
              />
              <el-button
                v-if="dialogForm.options.length > 2"
                type="danger"
                link
                :icon="Delete"
                @click="removeOption(idx)"
              />
            </div>
            <el-button
              v-if="dialogForm.options.length < 6"
              type="primary"
              link
              :icon="Plus"
              @click="addOption"
            >
              添加选项
            </el-button>
          </div>
        </el-form-item>

        <el-form-item label="正确答案" prop="answer">
          <el-input v-model="dialogForm.answer" placeholder="如 A 或 A,B 或 TRUE/FALSE 或填空内容" />
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="分值" prop="score">
              <el-input-number v-model="dialogForm.score" :min="1" :max="100" class="w-full" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="解析" prop="explanation">
          <el-input
            v-model="dialogForm.explanation"
            type="textarea"
            :rows="3"
            placeholder="请输入答案解析"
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
import { formatDateTime } from '@/utils/format'
import {
  getQuestionList, createQuestion, updateQuestion, deleteQuestion,
} from '@/api/question'
import {
  Plus, Search, Refresh, Edit, Delete,
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const query = reactive({
  current: 1, size: 10, keyword: '', type: '', materialType: '', difficulty: '',
})
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const typeSelect = ref('')
const materialTypeSelect = ref('')
const difficultySelect = ref('')
watch(() => query.type, (v) => { typeSelect.value = v == null ? '' : String(v) }, { immediate: true })
watch(() => query.materialType, (v) => { materialTypeSelect.value = v == null ? '' : String(v) }, { immediate: true })
watch(() => query.difficulty, (v) => { difficultySelect.value = v == null ? '' : String(v) }, { immediate: true })
watch(typeSelect, (v) => { query.type = v == null ? '' : v }, { deep: true })
watch(materialTypeSelect, (v) => { query.materialType = v == null ? '' : v }, { deep: true })
watch(difficultySelect, (v) => { query.difficulty = v == null ? '' : v }, { deep: true })

const dialogVisible = ref(false)
const dialogFormRef = ref(null)
const editingId = ref(null)
const submitLoading = ref(false)

const dialogForm = reactive({
  content: '',
  type: 'SINGLE_CHOICE',
  options: ['', '', '', ''],
  answer: '',
  explanation: '',
  materialType: 'READING',
  materialId: null,
  difficulty: 'MEDIUM',
  score: 10,
})

const dialogRules = {
  content: [{ required: true, message: '请输入题目内容', trigger: 'blur' }],
  type: [{ required: true, message: '请选择题型', trigger: 'change' }],
  answer: [{ required: true, message: '请输入正确答案', trigger: 'blur' }],
  materialType: [{ required: true, message: '请选择关联类型', trigger: 'change' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }],
}

function getTypeColor(type) {
  const map = { SINGLE_CHOICE: '', MULTIPLE_CHOICE: 'success', TRUE_FALSE: 'warning', FILL_BLANK: 'info' }
  return map[type] || ''
}

function getTypeLabel(type) {
  const map = { SINGLE_CHOICE: '单选', MULTIPLE_CHOICE: '多选', TRUE_FALSE: '判断', FILL_BLANK: '填空' }
  return map[type] || type
}

function addOption() {
  if (dialogForm.options.length < 6) {
    dialogForm.options.push('')
  }
}

function removeOption(idx) {
  dialogForm.options.splice(idx, 1)
}

async function loadData() {
  loading.value = true
  try {
    const res = await getQuestionList(query)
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
  Object.assign(query, { keyword: '', type: '', materialType: '', difficulty: '', current: 1 })
  loadData()
}

function openDialog(row) {
  dialogVisible.value = true
  if (row) {
    editingId.value = row.id
    let options = row.options
    if (typeof options === 'string') {
      try { options = JSON.parse(options) } catch { options = ['', '', '', ''] }
    }
    const normalizedOptions = Array.isArray(options)
      ? options.map((o) => (typeof o === 'object' && o !== null ? (o.value || '') : String(o || '')))
      : ['', '', '', '']
    Object.assign(dialogForm, {
      content: row.questionText || row.content || '',
      type: row.questionType || row.type || 'SINGLE_CHOICE',
      options: normalizedOptions,
      answer: row.correctAnswer || row.answer || '',
      explanation: row.explanation || '',
      materialType: row.materialType || 'READING',
      materialId: row.materialId || null,
      difficulty: row.difficulty || 'MEDIUM',
      score: row.score || 10,
    })
  } else {
    editingId.value = null
    Object.assign(dialogForm, {
      content: '', type: 'SINGLE_CHOICE',
      options: ['', '', '', ''], answer: '', explanation: '',
      materialType: 'READING', materialId: null, difficulty: 'MEDIUM', score: 10,
    })
  }
}

async function handleSubmit() {
  const valid = await dialogFormRef.value?.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    const payload = { ...dialogForm }
    payload.questionText = payload.content
    payload.questionType = payload.type
    payload.correctAnswer = payload.answer
    if (payload.questionType === 'SINGLE_CHOICE' || payload.questionType === 'MULTIPLE_CHOICE') {
      const opts = payload.options.filter((o) => (o && String(o).trim()) !== '')
      payload.options = JSON.stringify(opts.map((text, i) => ({ key: String.fromCharCode(65 + i), value: text })))
    } else {
      payload.options = '[]'
    }
    if (editingId.value) {
      await updateQuestion(editingId.value, payload)
      ElMessage.success('更新成功')
    } else {
      await createQuestion(payload)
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
    await deleteQuestion(id)
    ElMessage.success('删除成功')
    loadData()
  } catch { /* handled */ }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.question-page {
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
.question-content {
  font-weight: var(--font-medium);
  color: var(--color-neutral-800);
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding-top: var(--spacing-4);
}

/* ---- 选项编辑 ---- */
.options-editor {
  width: 100%;
}
.option-row {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
  margin-bottom: var(--spacing-2);
}
.option-label {
  flex-shrink: 0;
  width: 28px;
  text-align: center;
}
.option-input {
  flex: 1;
}
.w-full { width: 100%; }
</style>
