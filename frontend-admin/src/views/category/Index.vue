<template>
  <div class="category-page">
    <div class="page-header">
      <div>
        <h2 class="page-title">分类管理</h2>
        <p class="page-desc">管理词汇、阅读、听力材料的分类体系</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增分类</el-button>
    </div>

    <!-- 分类类型筛选 -->
    <div class="filter-bar card">
      <el-radio-group v-model="query.type" @change="loadData">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="VOCABULARY">词汇分类</el-radio-button>
        <el-radio-button label="READING">阅读分类</el-radio-button>
        <el-radio-button label="LISTENING">听力分类</el-radio-button>
      </el-radio-group>
      <el-input
        v-model="query.keyword"
        placeholder="搜索分类名称"
        clearable
        :prefix-icon="Search"
        style="width: 240px;"
        @keyup.enter="loadData"
      />
    </div>

    <!-- 分类表格 -->
    <div class="table-wrapper card">
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        row-key="id"
        :tree-props="{ children: 'children' }"
        default-expand-all
      >
        <el-table-column prop="name" label="分类名称" min-width="200">
          <template #default="{ row }">
            <span class="category-name">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="getTypeColor(row.type)">
              {{ getTypeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column prop="createdAt" label="创建时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" :icon="Edit" @click="openDialog(row)">
              编辑
            </el-button>
            <el-popconfirm
              title="删除分类后，关联的材料分类将被置空，确定删除吗？"
              @confirm="handleDelete(row.id)"
            >
              <template #reference>
                <el-button type="danger" link size="small" :icon="Delete">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑分类' : '新增分类'"
      width="520px"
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
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="dialogForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="分类类型" prop="type">
          <el-select
            v-model="dialogForm.type"
            placeholder="请选择类型"
            class="w-full"
            teleported
            popper-class="admin-dialog-select-popper"
            :popper-options="{ strategy: 'fixed' }"
          >
            <el-option label="词汇分类" value="VOCABULARY" />
            <el-option label="阅读分类" value="READING" />
            <el-option label="听力分类" value="LISTENING" />
          </el-select>
        </el-form-item>
        <el-form-item label="上级分类" prop="parentId">
          <el-select
            v-model="dialogForm.parentId"
            placeholder="无（顶级分类）"
            clearable
            class="w-full"
            teleported
            popper-class="admin-dialog-select-popper"
            :popper-options="{ strategy: 'fixed' }"
          >
            <el-option
              v-for="item in parentOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="dialogForm.sortOrder" :min="0" :max="9999" class="w-full" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="dialogForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入分类描述"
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
import { ref, reactive, computed, onMounted } from 'vue'
import { formatDateTime } from '@/utils/format'
import {
  getCategoryList, createCategory, updateCategory, deleteCategory,
} from '@/api/category'
import {
  Plus, Search, Edit, Delete,
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const query = reactive({ keyword: '', type: '' })
const loading = ref(false)
const tableData = ref([])

const dialogVisible = ref(false)
const dialogFormRef = ref(null)
const editingId = ref(null)
const submitLoading = ref(false)

const dialogForm = reactive({
  name: '',
  type: 'VOCABULARY',
  parentId: null,
  sortOrder: 0,
  description: '',
})

const dialogRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
}

const parentOptions = computed(() => {
  return tableData.value.filter((item) => !item.parentId)
})

function getTypeColor(type) {
  const map = { VOCABULARY: '', READING: 'success', LISTENING: 'warning' }
  return map[type] || 'info'
}

function getTypeLabel(type) {
  const map = { VOCABULARY: '词汇', READING: '阅读', LISTENING: '听力' }
  return map[type] || type
}

async function loadData() {
  loading.value = true
  try {
    const res = await getCategoryList(query)
    tableData.value = res.data || []
  } catch {
    tableData.value = []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  dialogVisible.value = true
  if (row) {
    editingId.value = row.id
    Object.assign(dialogForm, {
      name: row.name || '',
      type: row.type || 'VOCABULARY',
      parentId: row.parentId ?? null,
      sortOrder: row.sortOrder ?? 0,
      description: row.description || '',
    })
  } else {
    editingId.value = null
    Object.assign(dialogForm, {
      name: '', type: 'VOCABULARY', parentId: null, sortOrder: 0, description: '',
    })
  }
}

async function handleSubmit() {
  const valid = await dialogFormRef.value?.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (editingId.value) {
      await updateCategory(editingId.value, dialogForm)
      ElMessage.success('更新成功')
    } else {
      await createCategory(dialogForm)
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
    await deleteCategory(id)
    ElMessage.success('删除成功')
    loadData()
  } catch { /* handled */ }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.category-page {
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
.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--spacing-4) var(--spacing-6);
  margin-bottom: var(--spacing-4);
}
.table-wrapper {
  padding: var(--spacing-4);
}
.category-name {
  font-weight: var(--font-semibold);
  color: var(--color-neutral-800);
}
.w-full { width: 100%; }
</style>
