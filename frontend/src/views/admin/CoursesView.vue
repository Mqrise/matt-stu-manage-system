<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'

const activeTab = ref('course')

// ---------------- 课程 ----------------
const courses = ref([])
const courseLoading = ref(false)
const courseKeyword = ref('')
const coursePage = reactive({ page: 1, size: 10, total: 0 })

const courseDialogVisible = ref(false)
const courseSubmitting = ref(false)
const courseFormRef = ref()
const courseForm = reactive({ id: null, code: '', name: '', credits: 1 })
const courseDialogTitle = computed(() => (courseForm.id ? '编辑课程' : '新增课程'))

const courseRules = {
  code: [{ required: true, message: '请输入课程编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  credits: [{ required: true, message: '请输入学分', trigger: 'change' }]
}

async function loadCourses() {
  courseLoading.value = true
  try {
    const { data } = await http.get('/courses', {
      params: {
        page: coursePage.page,
        size: coursePage.size,
        keyword: courseKeyword.value.trim() || undefined
      }
    })
    courses.value = data.records
    coursePage.total = data.total
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    courseLoading.value = false
  }
}

function searchCourses() {
  coursePage.page = 1
  loadCourses()
}

function changeCoursePage(page) {
  coursePage.page = page
  loadCourses()
}

function changeCourseSize(size) {
  coursePage.size = size
  coursePage.page = 1
  loadCourses()
}

function openCourseDialog(row) {
  courseForm.id = row?.id ?? null
  courseForm.code = row?.code ?? ''
  courseForm.name = row?.name ?? ''
  courseForm.credits = row ? Number(row.credits) : 1
  courseDialogVisible.value = true
  nextTick(() => courseFormRef.value?.clearValidate())
}

async function submitCourse() {
  const valid = await courseFormRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }

  courseSubmitting.value = true
  try {
    const payload = {
      code: courseForm.code.trim(),
      name: courseForm.name.trim(),
      credits: courseForm.credits
    }
    if (courseForm.id) {
      await http.put(`/courses/${courseForm.id}`, payload)
      ElMessage.success('课程已更新')
    } else {
      await http.post('/courses', payload)
      ElMessage.success('课程已创建')
    }
    courseDialogVisible.value = false
    await loadCourses()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    courseSubmitting.value = false
  }
}

async function removeCourse(row) {
  const confirmed = await ElMessageBox.confirm(`确定删除课程「${row.name}」吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  }).catch(() => false)
  if (!confirmed) {
    return
  }

  try {
    await http.delete(`/courses/${row.id}`)
    ElMessage.success('课程已删除')
    if (courses.value.length === 1 && coursePage.page > 1) {
      coursePage.page -= 1
    }
    await loadCourses()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

// ---------------- 学期 ----------------
const terms = ref([])
const termLoading = ref(false)
const termKeyword = ref('')
const termPage = reactive({ page: 1, size: 10, total: 0 })

const termDialogVisible = ref(false)
const termSubmitting = ref(false)
const termFormRef = ref()
const termForm = reactive({ id: null, name: '', startDate: '', endDate: '' })
const termDialogTitle = computed(() => (termForm.id ? '编辑学期' : '新增学期'))

const termRules = {
  name: [{ required: true, message: '请输入学期名称', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }]
}

async function loadTerms() {
  termLoading.value = true
  try {
    const { data } = await http.get('/terms', {
      params: {
        page: termPage.page,
        size: termPage.size,
        keyword: termKeyword.value.trim() || undefined
      }
    })
    terms.value = data.records
    termPage.total = data.total
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    termLoading.value = false
  }
}

function searchTerms() {
  termPage.page = 1
  loadTerms()
}

function changeTermPage(page) {
  termPage.page = page
  loadTerms()
}

function changeTermSize(size) {
  termPage.size = size
  termPage.page = 1
  loadTerms()
}

function openTermDialog(row) {
  termForm.id = row?.id ?? null
  termForm.name = row?.name ?? ''
  termForm.startDate = row?.startDate ?? ''
  termForm.endDate = row?.endDate ?? ''
  termDialogVisible.value = true
  nextTick(() => termFormRef.value?.clearValidate())
}

async function submitTerm() {
  const valid = await termFormRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }

  termSubmitting.value = true
  try {
    const payload = {
      name: termForm.name.trim(),
      startDate: termForm.startDate,
      endDate: termForm.endDate
    }
    if (termForm.id) {
      await http.put(`/terms/${termForm.id}`, payload)
      ElMessage.success('学期已更新')
    } else {
      await http.post('/terms', payload)
      ElMessage.success('学期已创建')
    }
    termDialogVisible.value = false
    await loadTerms()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    termSubmitting.value = false
  }
}

async function removeTerm(row) {
  const confirmed = await ElMessageBox.confirm(`确定删除学期「${row.name}」吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  }).catch(() => false)
  if (!confirmed) {
    return
  }

  try {
    await http.delete(`/terms/${row.id}`)
    ElMessage.success('学期已删除')
    if (terms.value.length === 1 && termPage.page > 1) {
      termPage.page -= 1
    }
    await loadTerms()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

// ---------------- 开课 ----------------
const offerings = ref([])
const offeringLoading = ref(false)
const offeringPage = reactive({ page: 1, size: 10, total: 0 })

const courseOptions = ref([])
const termOptions = ref([])
const teacherOptions = ref([])

const offeringDialogVisible = ref(false)
const offeringSubmitting = ref(false)
const offeringFormRef = ref()
const offeringForm = reactive({ id: null, courseId: null, termId: null, teacherId: null, capacity: 30 })
const offeringDialogTitle = computed(() => (offeringForm.id ? '编辑开课' : '新增开课'))

const offeringRules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  termId: [{ required: true, message: '请选择学期', trigger: 'change' }],
  teacherId: [{ required: true, message: '请选择授课教师', trigger: 'change' }],
  capacity: [{ required: true, message: '请输入容量', trigger: 'change' }]
}

async function loadOfferings() {
  offeringLoading.value = true
  try {
    const { data } = await http.get('/offerings', {
      params: { page: offeringPage.page, size: offeringPage.size }
    })
    offerings.value = data.records
    offeringPage.total = data.total
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    offeringLoading.value = false
  }
}

async function loadOfferingOptions() {
  try {
    const [courseResult, termResult, teacherResult] = await Promise.all([
      http.get('/courses', { params: { page: 1, size: 100 } }),
      http.get('/terms', { params: { page: 1, size: 100 } }),
      http.get('/users', { params: { page: 1, size: 100, role: 'TEACHER' } })
    ])
    courseOptions.value = courseResult.data.records
    termOptions.value = termResult.data.records
    teacherOptions.value = teacherResult.data.records
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加载下拉选项失败')
  }
}

function changeOfferingPage(page) {
  offeringPage.page = page
  loadOfferings()
}

function changeOfferingSize(size) {
  offeringPage.size = size
  offeringPage.page = 1
  loadOfferings()
}

function openOfferingDialog(row) {
  offeringForm.id = row?.id ?? null
  offeringForm.courseId = row?.courseId ?? null
  offeringForm.termId = row?.termId ?? null
  offeringForm.teacherId = row?.teacherId ?? null
  offeringForm.capacity = row?.capacity ?? 30
  offeringDialogVisible.value = true
  nextTick(() => offeringFormRef.value?.clearValidate())
}

async function submitOffering() {
  const valid = await offeringFormRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }

  offeringSubmitting.value = true
  try {
    const payload = {
      courseId: offeringForm.courseId,
      termId: offeringForm.termId,
      teacherId: offeringForm.teacherId,
      capacity: offeringForm.capacity
    }
    if (offeringForm.id) {
      await http.put(`/offerings/${offeringForm.id}`, payload)
      ElMessage.success('开课已更新')
    } else {
      await http.post('/offerings', payload)
      ElMessage.success('开课已创建')
    }
    offeringDialogVisible.value = false
    await loadOfferings()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    offeringSubmitting.value = false
  }
}

async function removeOffering(row) {
  const confirmed = await ElMessageBox.confirm(
    `确定删除「${row.courseName} / ${row.termName} / ${row.teacherName}」这次开课吗？`,
    '删除确认',
    {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    }
  ).catch(() => false)
  if (!confirmed) {
    return
  }

  try {
    await http.delete(`/offerings/${row.id}`)
    ElMessage.success('开课已删除')
    if (offerings.value.length === 1 && offeringPage.page > 1) {
      offeringPage.page -= 1
    }
    await loadOfferings()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

onMounted(() => {
  loadCourses()
  loadTerms()
  loadOfferings()
  loadOfferingOptions()
})
</script>

<template>
  <div>
    <h2 class="page-title">课程与开课</h2>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="课程" name="course">
        <div class="toolbar">
          <el-input
            v-model="courseKeyword"
            class="search"
            placeholder="搜索课程编号或名称"
            clearable
            @keyup.enter="searchCourses"
            @clear="searchCourses"
          />
          <el-button type="primary" @click="searchCourses">查询</el-button>
          <el-button type="primary" @click="openCourseDialog()">新增课程</el-button>
        </div>

        <el-table v-loading="courseLoading" :data="courses" border>
          <el-table-column prop="code" label="课程编号" min-width="120" />
          <el-table-column prop="name" label="课程名称" min-width="180" />
          <el-table-column prop="credits" label="学分" width="100" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openCourseDialog(row)">编辑</el-button>
              <el-button link type="danger" @click="removeCourse(row)">删除</el-button>
            </template>
          </el-table-column>
          <template #empty>
            <el-empty description="暂无课程" />
          </template>
        </el-table>

        <el-pagination
          class="pager"
          :current-page="coursePage.page"
          :page-size="coursePage.size"
          :page-sizes="[10, 20, 50]"
          :total="coursePage.total"
          layout="total, sizes, prev, pager, next"
          @current-change="changeCoursePage"
          @size-change="changeCourseSize"
        />
      </el-tab-pane>

      <el-tab-pane label="学期" name="term">
        <div class="toolbar">
          <el-input
            v-model="termKeyword"
            class="search"
            placeholder="搜索学期名称"
            clearable
            @keyup.enter="searchTerms"
            @clear="searchTerms"
          />
          <el-button type="primary" @click="searchTerms">查询</el-button>
          <el-button type="primary" @click="openTermDialog()">新增学期</el-button>
        </div>

        <el-table v-loading="termLoading" :data="terms" border>
          <el-table-column prop="name" label="学期名称" min-width="180" />
          <el-table-column prop="startDate" label="开始日期" width="140" />
          <el-table-column prop="endDate" label="结束日期" width="140" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openTermDialog(row)">编辑</el-button>
              <el-button link type="danger" @click="removeTerm(row)">删除</el-button>
            </template>
          </el-table-column>
          <template #empty>
            <el-empty description="暂无学期" />
          </template>
        </el-table>

        <el-pagination
          class="pager"
          :current-page="termPage.page"
          :page-size="termPage.size"
          :page-sizes="[10, 20, 50]"
          :total="termPage.total"
          layout="total, sizes, prev, pager, next"
          @current-change="changeTermPage"
          @size-change="changeTermSize"
        />
      </el-tab-pane>

      <el-tab-pane label="开课" name="offering">
        <div class="toolbar">
          <el-button type="primary" @click="openOfferingDialog()">新增开课</el-button>
        </div>

        <el-table v-loading="offeringLoading" :data="offerings" border>
          <el-table-column label="课程" min-width="200">
            <template #default="{ row }">{{ row.courseCode }} {{ row.courseName }}</template>
          </el-table-column>
          <el-table-column prop="termName" label="学期" min-width="160" />
          <el-table-column prop="teacherName" label="授课教师" min-width="120" />
          <el-table-column label="已选/容量" width="120">
            <template #default="{ row }">{{ row.enrolled }} / {{ row.capacity }}</template>
          </el-table-column>
          <el-table-column label="是否已满" width="110">
            <template #default="{ row }">
              <el-tag :type="row.full ? 'danger' : 'success'">{{ row.full ? '已满' : '未满' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openOfferingDialog(row)">编辑</el-button>
              <el-button link type="danger" @click="removeOffering(row)">删除</el-button>
            </template>
          </el-table-column>
          <template #empty>
            <el-empty description="暂无开课" />
          </template>
        </el-table>

        <el-pagination
          class="pager"
          :current-page="offeringPage.page"
          :page-size="offeringPage.size"
          :page-sizes="[10, 20, 50]"
          :total="offeringPage.total"
          layout="total, sizes, prev, pager, next"
          @current-change="changeOfferingPage"
          @size-change="changeOfferingSize"
        />
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="courseDialogVisible" :title="courseDialogTitle" width="420px">
      <el-form ref="courseFormRef" :model="courseForm" :rules="courseRules" label-width="90px">
        <el-form-item label="课程编号" prop="code">
          <el-input v-model="courseForm.code" placeholder="如 CS101" maxlength="30" />
        </el-form-item>
        <el-form-item label="课程名称" prop="name">
          <el-input v-model="courseForm.name" placeholder="请输入课程名称" maxlength="100" />
        </el-form-item>
        <el-form-item label="学分" prop="credits">
          <el-input-number v-model="courseForm.credits" :min="0.5" :max="20" :step="0.5" :precision="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="courseDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="courseSubmitting" @click="submitCourse">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="termDialogVisible" :title="termDialogTitle" width="420px">
      <el-form ref="termFormRef" :model="termForm" :rules="termRules" label-width="90px">
        <el-form-item label="学期名称" prop="name">
          <el-input v-model="termForm.name" placeholder="如 2026 秋季学期" maxlength="50" />
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker
            v-model="termForm.startDate"
            type="date"
            placeholder="选择开始日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker
            v-model="termForm.endDate"
            type="date"
            placeholder="选择结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="termDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="termSubmitting" @click="submitTerm">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="offeringDialogVisible" :title="offeringDialogTitle" width="460px">
      <el-form ref="offeringFormRef" :model="offeringForm" :rules="offeringRules" label-width="90px">
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="offeringForm.courseId" placeholder="请选择课程" filterable style="width: 100%">
            <el-option
              v-for="course in courseOptions"
              :key="course.id"
              :label="`${course.code} ${course.name}`"
              :value="course.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="学期" prop="termId">
          <el-select v-model="offeringForm.termId" placeholder="请选择学期" style="width: 100%">
            <el-option v-for="term in termOptions" :key="term.id" :label="term.name" :value="term.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="授课教师" prop="teacherId">
          <el-select v-model="offeringForm.teacherId" placeholder="请选择教师" filterable style="width: 100%">
            <el-option
              v-for="teacher in teacherOptions"
              :key="teacher.id"
              :label="teacher.name"
              :value="teacher.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="容量" prop="capacity">
          <el-input-number v-model="offeringForm.capacity" :min="1" :max="500" :step="5" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="offeringDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="offeringSubmitting" @click="submitOffering">保存</el-button>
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
  gap: 8px;
  margin-bottom: 16px;
}

.search {
  width: 240px;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
