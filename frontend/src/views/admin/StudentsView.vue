<script setup>
import { nextTick, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'

const GENDER_LABELS = { MALE: '男', FEMALE: '女' }

const STATUS_OPTIONS = [
  { value: 'ACTIVE', label: '在读' },
  { value: 'SUSPENDED', label: '休学' },
  { value: 'WITHDRAWN', label: '退学' }
]

const STATUS_TAG_TYPES = { ACTIVE: 'success', SUSPENDED: 'warning', WITHDRAWN: 'info' }

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const students = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const classOptions = ref([])
const accountOptions = ref([])

const filters = reactive({ keyword: '', classId: null, status: '' })

const dialogVisible = ref(false)
const submitting = ref(false)
const editingId = ref(null)
const formRef = ref()
const form = reactive({
  studentNo: '',
  name: '',
  gender: 'MALE',
  classId: null,
  status: 'ACTIVE',
  phone: '',
  enrollmentDate: null,
  userAccountId: null,
  autoCreateAccount: true
})

const drawerVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

const rules = {
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  classId: [{ required: true, message: '请选择班级', trigger: 'change' }],
  status: [{ required: true, message: '请选择学籍状态', trigger: 'change' }]
}

function genderLabel(row) {
  return GENDER_LABELS[row.gender] || row.gender
}

function statusLabel(status) {
  const option = STATUS_OPTIONS.find((item) => item.value === status)
  return option ? option.label : status
}

async function loadStudents() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (filters.keyword.trim()) {
      params.keyword = filters.keyword.trim()
    }
    if (filters.classId) {
      params.classId = filters.classId
    }
    if (filters.status) {
      params.status = filters.status
    }
    const { data } = await http.get('/students', { params })
    students.value = data.records
    total.value = data.total
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加载学生列表失败')
  } finally {
    loading.value = false
  }
}

async function loadClassOptions() {
  try {
    const options = []
    let current = 1
    while (true) {
      const { data } = await http.get('/classes', { params: { page: current, size: 100 } })
      options.push(...data.records)
      if (options.length >= data.total || data.records.length === 0) {
        break
      }
      current += 1
    }
    classOptions.value = options
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加载班级列表失败')
  }
}

async function loadAccountOptions(current) {
  try {
    const { data } = await http.get('/users', {
      params: { role: 'STUDENT', unbound: true, size: 100 }
    })
    const options = data.records.map((item) => ({
      id: item.id,
      label: item.name ? `${item.username}（${item.name}）` : item.username
    }))
    // 编辑已绑定档案时，当前账号通常不在「未绑定」列表里，用响应里的 accountUsername 补一个选项
    if (current?.userAccountId && !options.some((item) => item.id === current.userAccountId)) {
      options.unshift({
        id: current.userAccountId,
        label: `${current.accountUsername || '已绑定账号'}（当前档案已绑定）`
      })
    }
    accountOptions.value = options
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加载登录账号列表失败')
  }
}

function applyRouteQuery() {
  const raw = route.query.classId
  filters.classId = raw ? Number(raw) : null
}

function search() {
  page.value = 1
  loadStudents()
}

function resetFilters() {
  filters.keyword = ''
  filters.classId = null
  filters.status = ''
  page.value = 1
  if (route.query.classId) {
    router.replace({ path: '/admin/students' })
  }
  loadStudents()
}

function openCreateDialog() {
  editingId.value = null
  Object.assign(form, {
    studentNo: '',
    name: '',
    gender: 'MALE',
    classId: filters.classId || null,
    status: 'ACTIVE',
    phone: '',
    enrollmentDate: null,
    userAccountId: null,
    autoCreateAccount: true
  })
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
  loadAccountOptions(null)
}

function openEditDialog(row) {
  editingId.value = row.id
  Object.assign(form, {
    studentNo: row.studentNo,
    name: row.name,
    gender: row.gender,
    classId: row.classId,
    status: row.status,
    phone: row.phone || '',
    enrollmentDate: row.enrollmentDate || null,
    userAccountId: row.userAccountId,
    autoCreateAccount: false
  })
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
  loadAccountOptions(row)
}

function handleAutoCreateChange(checked) {
  if (checked) {
    form.userAccountId = null
  }
}

async function submit() {
  if (!formRef.value) {
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  const payload = {
    studentNo: form.studentNo.trim(),
    name: form.name.trim(),
    gender: form.gender,
    classId: form.classId,
    status: form.status,
    phone: form.phone ? form.phone.trim() : null,
    enrollmentDate: form.enrollmentDate || null,
    userAccountId: form.userAccountId
  }
  submitting.value = true
  try {
    if (editingId.value) {
      await http.put(`/students/${editingId.value}`, payload)
      ElMessage.success('学生档案已更新')
      dialogVisible.value = false
      await Promise.all([loadStudents(), loadClassOptions()])
    } else {
      const { data } = await http.post('/students', {
        ...payload,
        userAccountId: form.autoCreateAccount ? null : form.userAccountId,
        autoCreateAccount: form.autoCreateAccount
      })
      dialogVisible.value = false
      await Promise.all([loadStudents(), loadClassOptions()])
      if (data.initialPassword) {
        await ElMessageBox.alert(
          `用户名（学号）：${data.accountUsername || data.studentNo}；初始密码：${data.initialPassword}。请提醒学生首次登录后立即修改密码。`,
          '登录账号已创建',
          { confirmButtonText: '我知道了' }
        ).catch(() => {})
      } else {
        ElMessage.success('学生档案已创建')
      }
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

async function removeStudent(row) {
  try {
    await ElMessageBox.confirm(`确定删除学生「${row.name}」吗？删除后该生登录账号将被停用。`, '删除确认', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }
  try {
    await http.delete(`/students/${row.id}`)
    ElMessage.success('学生档案已删除')
    if (students.value.length === 1 && page.value > 1) {
      page.value -= 1
    }
    await Promise.all([loadStudents(), loadClassOptions()])
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

async function openDetail(row) {
  drawerVisible.value = true
  detailLoading.value = true
  detail.value = row
  try {
    const { data } = await http.get(`/students/${row.id}`)
    detail.value = data
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加载学生详情失败')
  } finally {
    detailLoading.value = false
  }
}

function handleSizeChange() {
  page.value = 1
  loadStudents()
}

watch(
  () => route.query.classId,
  (value) => {
    const classId = value ? Number(value) : null
    if (filters.classId === classId) {
      return
    }
    filters.classId = classId
    page.value = 1
    loadStudents()
  }
)

onMounted(() => {
  applyRouteQuery()
  loadClassOptions()
  loadStudents()
})
</script>

<template>
  <div>
    <div class="toolbar">
      <h2 class="page-title">学生管理</h2>
      <el-button type="primary" @click="openCreateDialog">新增学生</el-button>
    </div>

    <el-form class="filters" inline @submit.prevent>
      <el-form-item label="姓名或学号">
        <el-input
          v-model="filters.keyword"
          placeholder="请输入姓名或学号"
          clearable
          style="width: 200px"
          @keyup.enter="search"
          @clear="search"
        />
      </el-form-item>
      <el-form-item label="班级">
        <el-select v-model="filters.classId" placeholder="全部班级" clearable style="width: 180px">
          <el-option
            v-for="item in classOptions"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="学籍状态">
        <el-select v-model="filters.status" placeholder="全部状态" clearable style="width: 140px">
          <el-option
            v-for="item in STATUS_OPTIONS"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table
      v-loading="loading"
      :data="students"
      border
      stripe
      class="table"
      @row-click="openDetail"
    >
      <el-table-column prop="studentNo" label="学号" width="140" />
      <el-table-column prop="name" label="姓名" width="120" />
      <el-table-column label="性别" width="80">
        <template #default="{ row }">{{ genderLabel(row) }}</template>
      </el-table-column>
      <el-table-column prop="className" label="班级" min-width="150" />
      <el-table-column label="学籍状态" width="110">
        <template #default="{ row }">
          <el-tag :type="STATUS_TAG_TYPES[row.status] || 'info'">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" width="140" />
      <el-table-column label="登录账号" min-width="160">
        <template #default="{ row }">
          <span v-if="row.accountUsername">{{ row.accountUsername }}</span>
          <el-tag v-else type="info" size="small">未绑定</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button link type="primary" @click.stop="openDetail(row)">详情</el-button>
          <el-button link type="primary" @click.stop="openEditDialog(row)">编辑</el-button>
          <el-button link type="danger" @click.stop="removeStudent(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="page"
      v-model:page-size="size"
      class="pagination"
      background
      layout="total, sizes, prev, pager, next"
      :page-sizes="[10, 20, 50]"
      :total="total"
      @current-change="loadStudents"
      @size-change="handleSizeChange"
    />

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑学生' : '新增学生'"
      width="520px"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" @submit.prevent>
        <el-form-item label="学号" prop="studentNo">
          <el-input v-model="form.studentNo" maxlength="30" placeholder="例如：2024001" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" maxlength="50" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio value="MALE">男</el-radio>
            <el-radio value="FEMALE">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="班级" prop="classId">
          <el-select v-model="form.classId" placeholder="请选择班级" filterable style="width: 100%">
            <el-option
              v-for="item in classOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="学籍状态" prop="status">
          <el-select v-model="form.status" style="width: 100%">
            <el-option
              v-for="item in STATUS_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" maxlength="20" placeholder="选填" />
        </el-form-item>
        <el-form-item label="入学日期">
          <el-date-picker
            v-model="form.enrollmentDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选填"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item v-if="!editingId" label="建档开号">
          <el-checkbox v-model="form.autoCreateAccount" @change="handleAutoCreateChange">
            同时创建登录账号（用户名=学号）
          </el-checkbox>
          <div class="form-tip">
            默认勾选：保存后自动开通学生账号，初始密码由保存结果弹窗展示，请转交学生并提醒首次登录后修改。
          </div>
        </el-form-item>
        <el-form-item label="登录账号">
          <el-select
            v-model="form.userAccountId"
            :disabled="!editingId && form.autoCreateAccount"
            :placeholder="!editingId && form.autoCreateAccount ? '将自动创建，用户名即学号' : '不绑定登录账号'"
            clearable
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="item in accountOptions"
              :key="item.id"
              :label="item.label"
              :value="item.id"
            />
          </el-select>
          <div class="form-tip">
            {{ !editingId && form.autoCreateAccount
              ? '已勾选「同时创建登录账号」，无需再选已有账号；取消勾选后可改为关联未绑定的学生账号。'
              : '只列未绑定的学生账号；清空表示不绑定或解除当前绑定' }}
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="drawerVisible" title="学生详情" size="560px">
      <div v-loading="detailLoading">
        <el-descriptions v-if="detail" :column="1" border>
          <el-descriptions-item label="学号">{{ detail.studentNo }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ detail.name }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ GENDER_LABELS[detail.gender] || detail.gender }}</el-descriptions-item>
          <el-descriptions-item label="班级">{{ detail.className || '未分配' }}</el-descriptions-item>
          <el-descriptions-item label="学籍状态">{{ statusLabel(detail.status) }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ detail.phone || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="入学日期">{{ detail.enrollmentDate || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="登录账号">
            {{ detail.accountUsername || '未绑定' }}
          </el-descriptions-item>
        </el-descriptions>

        <h4 class="detail-section-title">选课与成绩</h4>
        <el-table v-if="detail?.enrollments?.length" :data="detail.enrollments" border size="small">
          <el-table-column prop="courseCode" label="课程编号" width="100" />
          <el-table-column prop="courseName" label="课程名称" min-width="120" />
          <el-table-column prop="termName" label="学期" min-width="140" />
          <el-table-column label="成绩" width="90">
            <template #default="{ row }">
              <el-tag v-if="row.score !== null" type="success">{{ row.score }}</el-tag>
              <el-tag v-else type="info">待录入</el-tag>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else-if="!detailLoading" description="暂无选课记录" :image-size="60" />
      </div>
    </el-drawer>
  </div>
</template>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.page-title {
  margin: 0;
}

.filters {
  margin-bottom: 8px;
}

.table :deep(.el-table__row) {
  cursor: pointer;
}

.pagination {
  margin-top: 16px;
}

.detail-section-title {
  margin: 20px 0 12px;
}

.form-tip {
  color: var(--el-text-color-secondary);
  font-size: 12px;
  line-height: 18px;
}
</style>
