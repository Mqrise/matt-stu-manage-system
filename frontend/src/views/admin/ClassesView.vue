<script setup>
import { nextTick, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'

const router = useRouter()

const TONES = ['indigo', 'orange', 'green', 'violet', 'teal']

const loading = ref(false)
const classes = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)

const dialogVisible = ref(false)
const submitting = ref(false)
const editingId = ref(null)
const formRef = ref()
const form = reactive({ name: '', grade: '', headTeacher: '' })

const rules = {
  name: [
    { required: true, message: '请输入班级名称', trigger: 'blur' },
    { max: 50, message: '班级名称不能超过 50 个字符', trigger: 'blur' }
  ],
  grade: [{ max: 20, message: '年级不能超过 20 个字符', trigger: 'blur' }],
  headTeacher: [{ max: 50, message: '班主任不能超过 50 个字符', trigger: 'blur' }]
}

function toneOf(index) {
  return `tone-${TONES[index % TONES.length]}`
}

async function loadClasses() {
  loading.value = true
  try {
    const { data } = await http.get('/classes', { params: { page: page.value, size: size.value } })
    classes.value = data.records
    total.value = data.total
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加载班级列表失败')
  } finally {
    loading.value = false
  }
}

function openCreateDialog() {
  editingId.value = null
  form.name = ''
  form.grade = ''
  form.headTeacher = ''
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function openEditDialog(row) {
  editingId.value = row.id
  form.name = row.name
  form.grade = row.grade || ''
  form.headTeacher = row.headTeacher || ''
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

async function submit() {
  if (!formRef.value) {
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  submitting.value = true
  try {
    const payload = {
      name: form.name,
      grade: form.grade,
      headTeacher: form.headTeacher
    }
    if (editingId.value) {
      await http.put(`/classes/${editingId.value}`, payload)
      ElMessage.success('班级已更新')
    } else {
      await http.post('/classes', payload)
      ElMessage.success('班级已创建')
    }
    dialogVisible.value = false
    await loadClasses()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

async function removeClass(row) {
  try {
    await ElMessageBox.confirm(`确定删除班级「${row.name}」吗？`, '删除确认', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }
  try {
    await http.delete(`/classes/${row.id}`)
    ElMessage.success('班级已删除')
    if (classes.value.length === 1 && page.value > 1) {
      page.value -= 1
    }
    await loadClasses()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

function viewStudents(row) {
  router.push({ path: '/admin/students', query: { classId: row.id } })
}

function handlePageChange(current) {
  page.value = current
  loadClasses()
}

onMounted(loadClasses)
</script>

<template>
  <div>
    <div class="pg-head">
      <div>
        <h1>班级管理</h1>
        <p>共 {{ total }} 个班级 · 点击「名册」直接查看该班学生档案</p>
      </div>
      <div class="pg-actions">
        <button class="pg-btn pri" type="button" @click="openCreateDialog">新增班级</button>
      </div>
    </div>

    <div v-loading="loading" class="plates">
      <article v-for="(row, index) in classes" :key="row.id" class="plate" :class="toneOf(index)">
        <span class="grade-wm">{{ row.grade || '—' }}</span>
        <h3>{{ row.name }}</h3>
        <div class="meta">
          <span>班主任 {{ row.headTeacher || '未指定' }}</span>
          <span>学生 {{ row.studentCount ?? 0 }} 人</span>
        </div>
        <div class="foot">
          <button class="pg-btn sm" type="button" @click="viewStudents(row)">名册</button>
          <el-button link type="primary" @click="openEditDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="removeClass(row)">删除</el-button>
        </div>
      </article>
      <div v-if="!loading && classes.length === 0" class="pg-empty">暂无班级</div>
    </div>

    <el-pagination
      class="pager"
      background
      layout="total, prev, pager, next"
      :total="total"
      :page-size="size"
      :current-page="page"
      @current-change="handlePageChange"
    />

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑班级' : '新增班级'" width="420px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" @submit.prevent>
        <el-form-item label="班级名称" prop="name">
          <el-input v-model="form.name" maxlength="50" placeholder="例如：软件 2401" />
        </el-form-item>
        <el-form-item label="年级" prop="grade">
          <el-input v-model="form.grade" maxlength="20" placeholder="例如：2024 级" />
        </el-form-item>
        <el-form-item label="班主任" prop="headTeacher">
          <el-input v-model="form.headTeacher" maxlength="50" placeholder="例如：陈老师" />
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
.plates {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
  min-height: 140px;
}

.plate {
  position: relative;
  overflow: hidden;
  background: #fff;
  border: 1px solid var(--pg-line);
  border-top: 4px solid var(--tone, var(--pg-indigo));
  border-radius: 4px;
  padding: 17px 20px 16px;
}

.grade-wm {
  position: absolute;
  right: 12px;
  bottom: -10px;
  font: 700 58px var(--pg-mono);
  color: #f1f4fa;
  pointer-events: none;
  letter-spacing: -0.02em;
}

.plate h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  position: relative;
  z-index: 1;
}

.meta {
  display: flex;
  gap: 14px;
  margin-top: 5px;
  font-size: 11.5px;
  color: var(--pg-muted);
  position: relative;
  z-index: 1;
  flex-wrap: wrap;
}

.foot {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 14px;
  position: relative;
  z-index: 1;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}

@media (max-width: 820px) {
  .plates {
    grid-template-columns: 1fr;
  }
}
</style>
