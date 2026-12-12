<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()

const loading = ref(false)
const activeTab = ref('enrolled')
const enrolled = ref([])
const available = ref([])
const history = ref([])
const actingOfferingId = ref(null)

const hasAny = computed(() => enrolled.value.length + available.value.length + history.value.length > 0)

async function loadEnrollments() {
  loading.value = true
  try {
    const { data } = await http.get('/me/enrollments')
    enrolled.value = data.enrolled
    available.value = data.available
    history.value = data.history
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加载选课信息失败')
  } finally {
    loading.value = false
  }
}

async function enroll(row) {
  const offering = row.offering
  try {
    await ElMessageBox.confirm(
      `确定选修「${offering.courseCode} ${offering.courseName}」吗？`,
      '选课确认',
      { type: 'info', confirmButtonText: '选课', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  actingOfferingId.value = offering.id
  try {
    await http.post(`/offerings/${offering.id}/enrollments`)
    ElMessage.success('选课成功')
    activeTab.value = 'enrolled'
    await loadEnrollments()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '选课失败')
  } finally {
    actingOfferingId.value = null
  }
}

async function drop(row) {
  const offering = row.offering
  try {
    await ElMessageBox.confirm(
      `确定退掉「${offering.courseCode} ${offering.courseName}」吗？`,
      '退课确认',
      { type: 'warning', confirmButtonText: '退课', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  actingOfferingId.value = offering.id
  try {
    await http.delete(`/enrollments/${row.enrollmentId}`)
    ElMessage.success('退课成功')
    await loadEnrollments()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '退课失败')
  } finally {
    actingOfferingId.value = null
  }
}

function formatTime(value) {
  return value ? value.replace('T', ' ').slice(0, 16) : '—'
}

onMounted(loadEnrollments)
</script>

<template>
  <div>
    <h2 class="page-title">我的选课</h2>
    <p class="welcome">欢迎，{{ auth.user?.name }}。以下是本人的选课情况。</p>

    <el-alert
      v-if="!loading && !hasAny"
      type="info"
      :closable="false"
      show-icon
      title="暂无可选开课"
      description="当前没有正在进行的学期开课，或尚未为你安排可选课程。"
      class="notice"
    />

    <el-tabs v-else v-model="activeTab" v-loading="loading">
      <el-tab-pane :label="`已选（${enrolled.length}）`" name="enrolled">
        <el-table :data="enrolled" border>
          <el-table-column label="课程" min-width="200">
            <template #default="{ row }">
              {{ row.offering.courseCode }} {{ row.offering.courseName }}
            </template>
          </el-table-column>
          <el-table-column label="学分" width="90">
            <template #default="{ row }">{{ row.offering.credits }}</template>
          </el-table-column>
          <el-table-column label="学期" min-width="160">
            <template #default="{ row }">{{ row.offering.termName }}</template>
          </el-table-column>
          <el-table-column label="教师" width="120">
            <template #default="{ row }">{{ row.offering.teacherName }}</template>
          </el-table-column>
          <el-table-column label="已选/容量" width="120">
            <template #default="{ row }">
              {{ row.offering.enrolled }} / {{ row.offering.capacity }}
            </template>
          </el-table-column>
          <el-table-column label="选课时间" width="170">
            <template #default="{ row }">{{ formatTime(row.enrolledAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button
                link
                type="danger"
                :loading="actingOfferingId === row.offering.id"
                @click="drop(row)"
              >
                退课
              </el-button>
            </template>
          </el-table-column>
          <template #empty>
            <el-empty description="还没有已选课程" />
          </template>
        </el-table>
      </el-tab-pane>

      <el-tab-pane :label="`可选（${available.length}）`" name="available">
        <el-table :data="available" border>
          <el-table-column label="课程" min-width="200">
            <template #default="{ row }">
              {{ row.offering.courseCode }} {{ row.offering.courseName }}
            </template>
          </el-table-column>
          <el-table-column label="学分" width="90">
            <template #default="{ row }">{{ row.offering.credits }}</template>
          </el-table-column>
          <el-table-column label="学期" min-width="160">
            <template #default="{ row }">{{ row.offering.termName }}</template>
          </el-table-column>
          <el-table-column label="教师" width="120">
            <template #default="{ row }">{{ row.offering.teacherName }}</template>
          </el-table-column>
          <el-table-column label="已选/容量" width="120">
            <template #default="{ row }">
              {{ row.offering.enrolled }} / {{ row.offering.capacity }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.offering.full ? 'danger' : 'success'">
                {{ row.offering.full ? '已满' : '可选' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button
                link
                type="primary"
                :disabled="row.offering.full"
                :loading="actingOfferingId === row.offering.id"
                @click="enroll(row)"
              >
                选课
              </el-button>
            </template>
          </el-table-column>
          <template #empty>
            <el-empty description="暂无可选开课" />
          </template>
        </el-table>
      </el-tab-pane>

      <el-tab-pane :label="`历史（${history.length}）`" name="history">
        <el-table :data="history" border>
          <el-table-column label="课程" min-width="200">
            <template #default="{ row }">
              {{ row.offering.courseCode }} {{ row.offering.courseName }}
            </template>
          </el-table-column>
          <el-table-column label="学分" width="90">
            <template #default="{ row }">{{ row.offering.credits }}</template>
          </el-table-column>
          <el-table-column label="学期" min-width="160">
            <template #default="{ row }">{{ row.offering.termName }}</template>
          </el-table-column>
          <el-table-column label="教师" width="120">
            <template #default="{ row }">{{ row.offering.teacherName }}</template>
          </el-table-column>
          <el-table-column label="容量" width="90">
            <template #default="{ row }">{{ row.offering.capacity }}</template>
          </el-table-column>
          <el-table-column label="选课时间" width="170">
            <template #default="{ row }">{{ formatTime(row.enrolledAt) }}</template>
          </el-table-column>
          <template #empty>
            <el-empty description="暂无历史选课" />
          </template>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.page-title {
  margin: 0 0 8px;
}

.welcome {
  color: var(--el-text-color-regular);
}

.notice {
  margin-top: 16px;
}
</style>
