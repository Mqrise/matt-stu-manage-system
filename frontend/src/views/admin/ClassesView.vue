<script setup>
import { nextTick, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'

const router = useRouter()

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

function handleSizeChange() {
  page.value = 1
  loadClasses()
}

onMounted(loadClasses)
</script>

<template>
  <div>
    <div class="toolbar">
      <h2 class="page-title">班级管理</h2>
      <el-button type="primary" @click="openCreateDialog">新增班级</el-button>
    </div>

    <el-table v-loading="loading" :data="classes" border stripe>
      <el-table-column prop="name" label="班级名称" min-width="200" />
      <el-table-column prop="grade" label="年级" width="140" />
      <el-table-column prop="headTeacher" label="班主任" width="140" />
      <el-table-column prop="studentCount" label="学生数" width="120" />
      <el-table-column label="操作" width="240">
        <template #default="{ row }">
          <el-button link type="primary" @click="viewStudents(row)">查看学生</el-button>
          <el-button link type="primary" @click="openEditDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="removeClass(row)">删除</el-button>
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
      @current-change="loadClasses"
      @size-change="handleSizeChange"
    />

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑班级' : '新增班级'"
      width="420px"
    >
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
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.page-title {
  margin: 0;
}

.pagination {
  margin-top: 16px;
}
</style>
