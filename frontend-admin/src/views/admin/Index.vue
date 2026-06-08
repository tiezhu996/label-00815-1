<template>
  <div class="admin-page">
    <div class="page-header">
      <div>
        <h2 class="page-title">管理员管理</h2>
        <p class="page-desc">管理系统管理员账号，支持新增、编辑和状态控制</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增管理员</el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar card">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="搜索用户名/昵称"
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
        <el-table-column prop="username" label="用户名" width="150">
          <template #default="{ row }">
            <span class="username-cell">{{ row.username }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="昵称" width="150" />
        <el-table-column prop="email" label="邮箱" min-width="200" show-overflow-tooltip />
        <el-table-column prop="role" label="角色" width="160" align="center" class-name="role-cell">
          <template #default="{ row }">
            <span class="role-tag-inline">
              <el-icon class="role-tag-icon"><UserFilled /></el-icon>
              {{ row.role === 'SUPER_ADMIN' ? '超级管理员' : '管理员' }}
            </span>
          </template>
        </el-table-column>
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
        <el-table-column prop="createdAt" label="创建时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" :icon="Edit" @click="openDialog(row)">
              编辑
            </el-button>
            <el-popconfirm
              title="确定要重置此管理员的密码吗？"
              @confirm="handleResetPassword(row.id)"
            >
              <template #reference>
                <el-button type="warning" link size="small" :icon="Key">重置密码</el-button>
              </template>
            </el-popconfirm>
            <el-popconfirm
              title="确定要删除此管理员吗？"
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
      :title="editingId ? '编辑管理员' : '新增管理员'"
      width="520px"
      append-to-body
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="dialogFormRef"
        :model="dialogForm"
        :rules="dialogRules"
        label-width="100px"
        label-position="right"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="dialogForm.username"
            placeholder="请输入用户名"
            :disabled="!!editingId"
          />
        </el-form-item>
        <el-form-item v-if="!editingId" label="密码" prop="password">
          <el-input
            v-model="dialogForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
            autocomplete="new-password"
          />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="dialogForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="dialogForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="dialogForm.role" placeholder="请选择角色" class="w-full">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="超级管理员" value="SUPER_ADMIN" />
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
import { getUserList, createUser, updateUser, deleteUser, toggleUserStatus, resetPassword } from '@/api/user'
import {
  Plus, Search, Refresh, Edit, Delete, Key, UserFilled,
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const query = reactive({ current: 1, size: 10, keyword: '', status: '', role: 'ADMIN' })
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const statusSelect = ref('')
watch(() => query.status, (v) => { statusSelect.value = v == null ? '' : String(v) }, { immediate: true })
watch(statusSelect, (v) => { query.status = v == null ? '' : v }, { deep: true })

const dialogVisible = ref(false)
const dialogFormRef = ref(null)
const editingId = ref(null)
const submitLoading = ref(false)

const dialogForm = reactive({
  username: '',
  password: '',
  nickname: '',
  email: '',
  role: 'ADMIN',
})

const dialogRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 30, message: '长度为 3-30 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 50, message: '长度为 6-50 个字符', trigger: 'blur' },
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
  ],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
}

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

function openDialog(row) {
  dialogVisible.value = true
  if (row) {
    editingId.value = row.id
    Object.assign(dialogForm, {
      username: row.username || '',
      password: '',
      nickname: row.nickname || '',
      email: row.email || '',
      role: row.role || 'ADMIN',
    })
  } else {
    editingId.value = null
    Object.assign(dialogForm, {
      username: '', password: '', nickname: '', email: '', role: 'ADMIN',
    })
  }
}

async function handleSubmit() {
  const valid = await dialogFormRef.value?.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (editingId.value) {
      const payload = { ...dialogForm }
      delete payload.password
      await updateUser(editingId.value, payload)
      ElMessage.success('更新成功')
    } else {
      await createUser(dialogForm)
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
    await deleteUser(id)
    ElMessage.success('删除成功')
    loadData()
  } catch { /* handled */ }
}

async function handleToggleStatus(row, active) {
  const newStatus = active ? 'ACTIVE' : 'DISABLED'
  row._switching = true
  try {
    await toggleUserStatus(row.id, newStatus)
    row.status = active ? 1 : 0
    ElMessage.success(active ? '已启用' : '已禁用')
  } catch { /* handled */ }
  finally {
    row._switching = false
  }
}

async function handleResetPassword(id) {
  try {
    await resetPassword(id)
    ElMessage.success('密码已重置')
  } catch { /* handled */ }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.admin-page {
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
.role-tag-inline {
  display: inline-flex;
  align-items: center;
  white-space: nowrap;
  gap: 5px;
  padding: 2px 10px;
  border-radius: 4px;
  background: var(--el-color-warning-light-9);
  color: var(--el-color-warning-dark-2);
  font-size: 12px;
}
.role-tag-icon {
  flex-shrink: 0;
  font-size: 14px;
}
.w-full { width: 100%; }
</style>
