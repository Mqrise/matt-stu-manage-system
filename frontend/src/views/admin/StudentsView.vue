<script setup>
import { computed, nextTick, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'

const GENDER_LABELS = { MALE: '男', FEMALE: '女' }

const STATUS_OPTIONS = [
  { value: 'ACTIVE', label: '在读' },
  { value: 'SUSPENDED', label: '休学' },
  { value: 'WITHDRAWN', label: '退学' }
]

const STATUS_PILLS = { ACTIVE: 'ok', SUSPENDED: 'warn', WITHDRAWN: 'off' }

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

const detailLoading = ref(false)
const detail = ref(null)

const detailAverage = computed(() => {
  const rows = (detail.value?.enrollments || []).filter((row) => row.score != null)
  if (rows.length === 0) {
    return null
  }
  return (rows.reduce((sum, row) => sum + row.score, 0) / rows.length).toFixed(1)
})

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

function statusPillClass(status) {
  return STATUS_PILLS[status] || 'off'
}

function initial(name) {
  return name ? name.trim().charAt(0) : '·'
}

function scoreBand(score) {
  if (score == null) {
    return 'none'
  }
  if (score >= 90) {
    return 'a'
  }
  if (score >= 80) {
    return 'b'
  }
  return score >= 60 ? 'c' : 'd'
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
    if (!detail.value && students.value.length > 0) {
      openDetail(students.value[0])
    }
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
  const rawClassId = route.query.classId
  filters.classId = rawClassId ? Number(rawClassId) : null
  filters.keyword = typeof route.query.keyword === 'string' ? route.query.keyword : ''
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
  if (route.query.classId || route.query.keyword) {
    router.replace({ path: '/admin/students' })
  }
  loadStudents()
}

function handlePageChange(current) {
  page.value = current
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
      if (detail.value?.id === editingId.value) {
        openDetail(detail.value)
      }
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
    if (detail.value?.id === row.id) {
      detail.value = null
    }
    if (students.value.length === 1 && page.value > 1) {
      page.value -= 1
    }
    await Promise.all([loadStudents(), loadClassOptions()])
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

async function openDetail(row) {
  detail.value = row
  detailLoading.value = true
  try {
    const { data } = await http.get(`/students/${row.id}`)
    detail.value = data
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加载学生详情失败')
  } finally {
    detailLoading.value = false
  }
}

watch(
  () => route.query,
  (query) => {
    const classId = query.classId ? Number(query.classId) : null
    const keyword = typeof query.keyword === 'string' ? query.keyword : ''
    if (filters.classId === classId && filters.keyword === keyword) {
      return
    }
    filters.classId = classId
    filters.keyword = keyword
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
    <div class="pg-head">
      <div>
        <h1>学生档案</h1>
        <p>左侧选人，右侧查看档案与选课成绩 · 共 {{ total }} 份档案</p>
      </div>
      <div class="pg-actions">
        <el-select v-model="filters.classId" placeholder="全部班级" clearable style="width: 170px" @change="search">
          <el-option v-for="item in classOptions" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
        <el-select v-model="filters.status" placeholder="全部状态" clearable style="width: 130px" @change="search">
          <el-option v-for="item in STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <button class="pg-btn pri" type="button" @click="openCreateDialog">新增学生</button>
      </div>
    </div>

    <div class="split">
      <section class="pg-panel list-panel">
        <div class="list-search">
          <el-input
            v-model="filters.keyword"
            placeholder="搜索姓名或学号"
            clearable
            @keyup.enter="search"
            @clear="search"
          />
          <button class="pg-btn sm" type="button" @click="search">查询</button>
        </div>
        <div v-loading="loading" class="list-items">
          <button
            v-for="row in students"
            :key="row.id"
            type="button"
            class="person"
            :class="{ on: detail?.id === row.id }"
            @click="openDetail(row)"
          >
            <span class="pg-avatar">{{ initial(row.name) }}</span>
            <span class="who">
              <span class="nm">{{ row.name }}</span>
              <span class="sub">{{ row.studentNo }} · {{ row.className || '未分班' }}</span>
            </span>
            <span class="pg-pill" :class="statusPillClass(row.status)">{{ statusLabel(row.status) }}</span>
          </button>
          <div v-if="!loading && students.length === 0" class="pg-empty">没有匹配的学生</div>
        </div>
        <div class="list-foot">
          <el-pagination
            size="small"
            layout="prev, pager, next"
            :total="total"
            :page-size="size"
            :current-page="page"
            @current-change="handlePageChange"
          />
          <button v-if="route.query.keyword || route.query.classId" class="pg-btn sm" type="button" @click="resetFilters">
            清除筛选
          </button>
        </div>
      </section>

      <section v-loading="detailLoading" class="pg-panel detail">
        <template v-if="detail">
          <div class="detail-head">
            <span class="pg-avatar lg">{{ initial(detail.name) }}</span>
            <div class="identity">
              <h2>{{ detail.name }}</h2>
              <p>{{ detail.studentNo }} · {{ detail.className || '未分班' }} · {{ statusLabel(detail.status) }}</p>
            </div>
            <div class="pg-actions">
              <button class="pg-btn sm" type="button" @click="openEditDialog(detail)">编辑档案</button>
              <button class="pg-btn sm danger" type="button" @click="removeStudent(detail)">删除</button>
            </div>
          </div>

          <div class="info-grid">
            <div><span>性别</span><b>{{ GENDER_LABELS[detail.gender] || detail.gender }}</b></div>
            <div><span>班级</span><b>{{ detail.className || '未分配' }}</b></div>
            <div><span>联系电话</span><b class="num">{{ detail.phone || '未填写' }}</b></div>
            <div><span>入学日期</span><b class="num">{{ detail.enrollmentDate || '未填写' }}</b></div>
            <div><span>学籍状态</span><b>{{ statusLabel(detail.status) }}</b></div>
            <div><span>登录账号</span><b class="num">{{ detail.accountUsername || '未绑定' }}</b></div>
          </div>

          <div class="section-head">
            <h3>选课与成绩 <span>共 {{ detail.enrollments?.length || 0 }} 门</span></h3>
            <span class="avg">已出分平均 <b>{{ detailAverage ?? '—' }}</b></span>
          </div>

          <div class="table-wrap">
            <table v-if="detail.enrollments?.length" class="pg-table">
              <thead>
                <tr>
                  <th>课程</th>
                  <th>学期</th>
                  <th style="width: 100px">成绩</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in detail.enrollments" :key="item.courseCode + item.termName">
                  <td>
                    <span class="num">{{ item.courseCode }}</span>
                    <b class="course-name">{{ item.courseName }}</b>
                  </td>
                  <td class="num">{{ item.termName }}</td>
                  <td>
                    <span class="pg-score" :class="scoreBand(item.score)">
                      {{ item.score == null ? '待录入' : item.score }}
                    </span>
                  </td>
                </tr>
              </tbody>
            </table>
            <div v-else-if="!detailLoading" class="pg-empty">暂无选课记录</div>
          </div>
        </template>
        <div v-else class="pg-empty">从左侧选择一名学生查看档案</div>
      </section>
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑学生' : '新增学生'" width="520px">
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
            <el-option v-for="item in classOptions" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学籍状态" prop="status">
          <el-select v-model="form.status" style="width: 100%">
            <el-option v-for="item in STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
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
            <el-option v-for="item in accountOptions" :key="item.id" :label="item.label" :value="item.id" />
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
  </div>
</template>

<style scoped>
.split {
  display: grid;
  grid-template-columns: 320px minmax(0, 1fr);
  gap: 16px;
  align-items: start;
}

.list-panel {
  overflow: hidden;
  position: sticky;
  top: 80px;
}

.list-search {
  padding: 10px;
  border-bottom: 1px solid var(--pg-line);
  display: flex;
  gap: 6px;
}

.list-search :deep(.el-input) {
  flex: 1;
}

.list-items {
  max-height: calc(100vh - 250px);
  overflow: auto;
  min-height: 160px;
}

.person {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  text-align: left;
  padding: 10px 12px;
  border: 0;
  border-bottom: 1px solid #eef1f6;
  background: none;
  font: inherit;
  color: inherit;
  cursor: pointer;
}

.person:last-child {
  border-bottom: 0;
}

.person:hover {
  background: #f8faff;
}

.person.on {
  background: #eef2ff;
  box-shadow: inset 3px 0 0 var(--pg-indigo);
}

.person .who {
  min-width: 0;
}

.person .nm {
  display: block;
  font-size: 13px;
  font-weight: 500;
}

.person .sub {
  display: block;
  font-size: 10.5px;
  color: var(--pg-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.person .pg-pill {
  margin-left: auto;
}

.list-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding: 8px 10px;
  border-top: 1px solid var(--pg-line);
}

.detail {
  padding: 22px 24px;
  min-height: 420px;
}

.detail-head {
  display: flex;
  align-items: center;
  gap: 14px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--pg-line);
}

.detail-head .identity {
  min-width: 0;
}

.detail-head h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 700;
  letter-spacing: -0.01em;
}

.detail-head p {
  margin: 3px 0 0;
  font-size: 12px;
  color: var(--pg-muted);
}

.detail-head .pg-actions {
  margin-left: auto;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
  padding: 16px 0;
  border-bottom: 1px solid var(--pg-line);
}

.info-grid span {
  display: block;
  font-size: 11px;
  color: var(--pg-muted);
}

.info-grid b {
  display: block;
  margin-top: 4px;
  font-size: 13px;
  font-weight: 500;
}

.info-grid .num {
  font-family: var(--pg-mono);
  font-size: 12.5px;
  color: var(--pg-ink2);
}

.section-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin: 16px 0 8px;
  flex-wrap: wrap;
}

.section-head h3 {
  margin: 0;
  font-size: 13.5px;
  font-weight: 600;
}

.section-head h3 span {
  font-size: 11px;
  font-weight: 400;
  color: var(--pg-muted);
}

.section-head .avg {
  font-size: 12px;
  color: var(--pg-muted);
}

.section-head .avg b {
  font-family: var(--pg-mono);
  color: var(--pg-ink);
}

.course-name {
  margin-left: 8px;
  font-weight: 500;
}

.form-tip {
  color: var(--pg-muted);
  font-size: 12px;
  line-height: 18px;
}

@media (max-width: 1120px) {
  .split {
    grid-template-columns: 1fr;
  }

  .list-panel {
    position: static;
  }

  .list-items {
    max-height: 300px;
  }

  .info-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 720px) {
  .detail {
    padding: 16px;
  }

  .detail-head {
    flex-wrap: wrap;
  }

  .detail-head .pg-actions {
    margin-left: 0;
  }
}
</style>
