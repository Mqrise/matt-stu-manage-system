<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'
import { ROLE_LABELS } from '../../auth/roles'
import { useAuthStore } from '../../stores/auth'

const auth = useAuthStore()

const roleOptions = Object.entries(ROLE_LABELS).map(([value, label]) => ({ value, label }))

const loading = ref(false)
const records = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '' })

const isSelf = (row) => row.username === auth.user?.username

async function loadUsers() {
  loading.value = true
  try {
    const { data } = await http.get('/users', {
      params: { page: query.page, size: query.size, keyword: query.keyword.trim() }
    })
    records.value = data.records
    total.value = data.total
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  loadUsers()
}

function resetSearch() {
  query.keyword = ''
  query.page = 1
  loadUsers()
}

function handlePageChange(page) {
  query.page = page
  loadUsers()
}

function handleSizeChange(size) {
  query.size = size
  query.page = 1
  loadUsers()
}

// 新增 / 编辑共用同一个表单对话框
const formVisible = ref(false)
const formMode = ref('create')
const editingId = ref(null)
const submitting = ref(false)
const formRef = ref()
const form = reactive({ username: '', password: '', name: '', role: 'TEACHER', enabled: true })

const formTitle = computed(() => (formMode.value === 'create' ? '新增用户' : '编辑用户'))

const nameRules = [
  { required: true, message: '请输入姓名', trigger: 'blur' },
  { max: 50, message: '姓名长度不能超过 50 个字符', trigger: 'blur' }
]

const roleRules = [{ required: true, message: '请选择角色', trigger: 'change' }]

const formRules = computed(() => {
  if (formMode.value === 'create') {
    return {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { max: 50, message: '用户名长度不能超过 50 个字符', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入初始密码', trigger: 'blur' },
        { min: 6, max: 32, message: '密码长度需为 6-32 位', trigger: 'blur' }
      ],
      name: nameRules,
      role: roleRules
    }
  }
  return { name: nameRules, role: roleRules }
})

function resetForm() {
  formRef.value?.clearValidate()
  form.username = ''
  form.password = ''
  form.name = ''
  form.role = 'TEACHER'
  form.enabled = true
  editingId.value = null
}

function openCreate() {
  formMode.value = 'create'
  resetForm()
  formVisible.value = true
}

function openEdit(row) {
  formMode.value = 'edit'
  resetForm()
  editingId.value = row.id
  form.username = row.username
  form.name = row.name
  form.role = row.role
  form.enabled = row.enabled
  formVisible.value = true
}

async function submitForm() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }

  submitting.value = true
  try {
    if (formMode.value === 'create') {
      await http.post('/users', {
        username: form.username.trim(),
        password: form.password,
        name: form.name.trim(),
        role: form.role
      })
      ElMessage.success('用户创建成功')
    } else {
      await http.put(`/users/${editingId.value}`, {
        name: form.name.trim(),
        role: form.role,
        enabled: form.enabled
      })
      ElMessage.success('用户信息已更新')
    }
    formVisible.value = false
    await loadUsers()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

async function toggleEnabled(row, value) {
  const previous = row.enabled
  row.enabled = value
  try {
    await http.put(`/users/${row.id}`, { name: row.name, role: row.role, enabled: value })
    ElMessage.success(value ? '账号已启用' : '账号已停用')
  } catch (error) {
    row.enabled = previous
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

async function removeUser(row) {
  try {
    await ElMessageBox.confirm(`确定删除用户「${row.username}」吗？`, '删除确认', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }

  try {
    await http.delete(`/users/${row.id}`)
    ElMessage.success('用户已删除')
    if (records.value.length === 1 && query.page > 1) {
      query.page -= 1
    }
    await loadUsers()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

// 重置密码对话框
const resetVisible = ref(false)
const resetSubmitting = ref(false)
const resetFormRef = ref()
const resetTarget = ref(null)
const resetPasswordForm = reactive({ newPassword: '', confirmPassword: '' })

function validateResetConfirm(rule, value, callback) {
  if (value !== resetPasswordForm.newPassword) {
    callback(new Error('两次输入的新密码不一致'))
    return
  }
  callback()
}

const resetRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需为 6-32 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateResetConfirm, trigger: 'blur' }
  ]
}

function openReset(row) {
  resetTarget.value = row
  resetPasswordForm.newPassword = ''
  resetPasswordForm.confirmPassword = ''
  resetVisible.value = true
}

function clearResetForm() {
  resetFormRef.value?.clearValidate()
  resetPasswordForm.newPassword = ''
  resetPasswordForm.confirmPassword = ''
  resetTarget.value = null
}

async function submitReset() {
  const valid = await resetFormRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }

  resetSubmitting.value = true
  try {
    await http.post(`/users/${resetTarget.value.id}/reset-password`, {
      newPassword: resetPasswordForm.newPassword
    })
    ElMessage.success('密码已重置')
    resetVisible.value = false
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    resetSubmitting.value = false
  }
}

onMounted(loadUsers)
</script>

<template>
  <div>
    <h2 class="page-title">用户账号</h2>

    <div class="toolbar">
      <el-input
        v-model="query.keyword"
        class="search"
        clearable
        placeholder="搜索用户名或姓名"
        @keyup.enter="search"
        @clear="resetSearch"
      />
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="resetSearch">重置</el-button>
      <el-button type="primary" plain class="create" @click="openCreate">新增用户</el-button>
    </div>

    <el-table v-loading="loading" :data="records" border stripe>
      <el-table-column prop="username" label="用户名" min-width="140" />
      <el-table-column prop="name" label="姓名" min-width="120" />
      <el-table-column label="角色" width="110">
        <template #default="{ row }">
          <el-tag :type="row.role === 'ADMIN' ? 'danger' : row.role === 'TEACHER' ? 'warning' : 'info'">
            {{ ROLE_LABELS[row.role] || row.role }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-switch
            :model-value="row.enabled"
            :disabled="isSelf(row)"
            inline-prompt
            active-text="启用"
            inactive-text="停用"
            @change="toggleEnabled(row, $event)"
          />
        </template>
      </el-table-column>
      <el-table-column label="学生档案" width="110">
        <template #default="{ row }">
          <el-tag v-if="row.role === 'STUDENT'" :type="row.boundStudent ? 'success' : 'info'">
            {{ row.boundStudent ? '已绑定' : '未绑定' }}
          </el-tag>
          <span v-else>—</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="primary" @click="openReset(row)">重置密码</el-button>
          <el-button link type="danger" :disabled="isSelf(row)" @click="removeUser(row)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty>
        <el-empty description="暂无用户账号" />
      </template>
    </el-table>

    <el-pagination
      class="pagination"
      background
      :current-page="query.page"
      :page-size="query.size"
      :page-sizes="[10, 20, 50]"
      :total="total"
      layout="total, sizes, prev, pager, next"
      @current-change="handlePageChange"
      @size-change="handleSizeChange"
    />

    <el-dialog
      v-model="formVisible"
      :title="formTitle"
      width="460px"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="88px" @submit.prevent="submitForm">
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="form.username"
            :disabled="formMode === 'edit'"
            placeholder="登录用户名，创建后不可修改"
          />
        </el-form-item>
        <el-form-item v-if="formMode === 'create'" label="初始密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="6-32 位" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="姓名" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" placeholder="请选择角色">
            <el-option
              v-for="option in roleOptions"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="formMode === 'edit'" label="启用状态">
          <el-switch v-model="form.enabled" active-text="启用" inactive-text="停用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="resetVisible"
      title="重置密码"
      width="420px"
      @closed="clearResetForm"
    >
      <p v-if="resetTarget" class="reset-tip">
        正在为「{{ resetTarget.username }}（{{ resetTarget.name }}）」重置密码
      </p>
      <el-form ref="resetFormRef" :model="resetPasswordForm" :rules="resetRules" label-width="96px">
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="resetPasswordForm.newPassword" type="password" show-password placeholder="6-32 位" />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input
            v-model="resetPasswordForm.confirmPassword"
            type="password"
            show-password
            placeholder="请再次输入新密码"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resetVisible = false">取消</el-button>
        <el-button type="primary" :loading="resetSubmitting" @click="submitReset">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-title {
  margin: 0 0 16px;
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.search {
  width: 260px;
}

.create {
  margin-left: auto;
}

.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}

.reset-tip {
  margin: 0 0 16px;
  color: var(--el-text-color-regular);
  font-size: 13px;
}
</style>
