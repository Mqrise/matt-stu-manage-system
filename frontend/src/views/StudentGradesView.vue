<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()

const items = ref([])
const loading = ref(false)

const graded = computed(() => items.value.filter((item) => item.score != null))
const average = computed(() => {
  if (graded.value.length === 0) {
    return null
  }
  const total = graded.value.reduce((sum, item) => sum + item.score, 0)
  return (total / graded.value.length).toFixed(1)
})

async function loadGrades() {
  loading.value = true
  try {
    const { data } = await http.get('/me/grades')
    items.value = data
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加载成绩失败')
  } finally {
    loading.value = false
  }
}

function scoreTagType(score) {
  if (score >= 90) {
    return 'success'
  }
  return score >= 60 ? 'primary' : 'danger'
}

onMounted(loadGrades)
</script>

<template>
  <div>
    <h2 class="page-title">我的成绩</h2>
    <p class="welcome">欢迎，{{ auth.user?.name }}。以下是本人已选课程的成绩。</p>

    <el-alert
      v-if="!loading && items.length === 0"
      type="info"
      :closable="false"
      show-icon
      title="暂无成绩"
      description="你还没有选课记录，或所选课程尚未出分。"
      class="notice"
    />

    <template v-else>
      <div class="stats">
        <div class="stat">
          <span class="stat-label">已选课程</span>
          <span class="stat-value">{{ items.length }}</span>
        </div>
        <div class="stat">
          <span class="stat-label">已出分</span>
          <span class="stat-value">{{ graded.length }}</span>
        </div>
        <div class="stat">
          <span class="stat-label">已出分平均分</span>
          <span class="stat-value">{{ average === null ? '—' : average }}</span>
        </div>
      </div>

      <el-table v-loading="loading" :data="items" border>
        <el-table-column label="课程" min-width="200">
          <template #default="{ row }">{{ row.courseCode }} {{ row.courseName }}</template>
        </el-table-column>
        <el-table-column prop="credits" label="学分" width="90" />
        <el-table-column prop="termName" label="学期" min-width="160" />
        <el-table-column prop="teacherName" label="教师" width="120" />
        <el-table-column label="成绩" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.score == null" type="info">待录入</el-tag>
            <el-tag v-else :type="scoreTagType(row.score)">{{ row.score }}</el-tag>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无成绩" />
        </template>
      </el-table>
    </template>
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

.stats {
  display: flex;
  gap: 48px;
  margin: 16px 0;
}

.stat {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-label {
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.stat-value {
  font-size: 22px;
  font-weight: 600;
}
</style>
