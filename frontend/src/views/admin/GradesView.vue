<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'

const offerings = ref([])
const offeringId = ref(null)
const rows = ref([])
const loading = ref(false)

const selectedOffering = computed(
  () => offerings.value.find((offering) => offering.id === offeringId.value) || null
)

const gradedCount = computed(() => rows.value.filter((row) => row.score != null).length)

const progress = computed(() => {
  if (rows.value.length === 0) {
    return 0
  }
  return Math.round((gradedCount.value / rows.value.length) * 100)
})

const average = computed(() => {
  const scores = rows.value.filter((row) => row.score != null).map((row) => row.score)
  if (scores.length === 0) {
    return null
  }
  return (scores.reduce((sum, score) => sum + score, 0) / scores.length).toFixed(1)
})

async function loadOfferings() {
  loading.value = true
  try {
    const { data } = await http.get('/offerings', { params: { page: 1, size: 100 } })
    offerings.value = data.records
    if (offerings.value.length > 0 && !offeringId.value) {
      offeringId.value = offerings.value[0].id
      await loadGrades()
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加载开课失败')
  } finally {
    loading.value = false
  }
}

async function loadGrades() {
  if (!offeringId.value) {
    rows.value = []
    return
  }
  loading.value = true
  try {
    const { data } = await http.get(`/offerings/${offeringId.value}/grades`)
    rows.value = data
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加载成绩失败')
  } finally {
    loading.value = false
  }
}

function offeringLabel(offering) {
  return `${offering.courseCode} ${offering.courseName} · ${offering.termName} · ${offering.teacherName}`
}

onMounted(loadOfferings)
</script>

<template>
  <div>
    <h2 class="page-title">成绩管理</h2>

    <el-alert
      v-if="!loading && offerings.length === 0"
      type="info"
      :closable="false"
      show-icon
      title="暂无开课"
      description="先在「课程与开课」中创建开课，学生选课后即可查看与录入成绩。"
      class="notice"
    />

    <template v-else>
      <div class="toolbar">
        <el-select
          v-model="offeringId"
          class="offering-select"
          placeholder="请选择开课"
          filterable
          @change="loadGrades"
        >
          <el-option
            v-for="offering in offerings"
            :key="offering.id"
            :label="offeringLabel(offering)"
            :value="offering.id"
          />
        </el-select>
      </div>

      <p v-if="selectedOffering" class="summary">
        学期 {{ selectedOffering.termName }} · 教师 {{ selectedOffering.teacherName }} · 选课
        {{ selectedOffering.enrolled }} / 容量 {{ selectedOffering.capacity }}
      </p>

      <div v-if="rows.length > 0" class="progress">
        <span class="progress-label">
          录入进度 {{ gradedCount }} / {{ rows.length }}{{ average === null ? '' : ` · 平均分 ${average}` }}
        </span>
        <el-progress :percentage="progress" :stroke-width="12" />
      </div>

      <el-table v-loading="loading" :data="rows" border>
        <el-table-column prop="studentNo" label="学号" width="140" />
        <el-table-column prop="studentName" label="姓名" min-width="140" />
        <el-table-column label="成绩" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.score == null" type="info">待录入</el-tag>
            <span v-else>{{ row.score }}</span>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="该开课暂无选课学生" />
        </template>
      </el-table>
    </template>
  </div>
</template>

<style scoped>
.page-title {
  margin: 0 0 16px;
}

.notice {
  margin-top: 16px;
}

.toolbar {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.offering-select {
  width: 420px;
}

.summary {
  color: var(--el-text-color-regular);
}

.progress {
  margin: 16px 0;
}

.progress-label {
  display: block;
  margin-bottom: 6px;
  color: var(--el-text-color-regular);
  font-size: 13px;
}
</style>
