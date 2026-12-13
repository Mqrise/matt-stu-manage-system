<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()

const offerings = ref([])
const offeringId = ref(null)
const rows = ref([])
const scores = ref({})
const loading = ref(false)
const saving = ref(false)

const selectedOffering = computed(
  () => offerings.value.find((offering) => offering.id === offeringId.value) || null
)

const gradedCount = computed(
  () => rows.value.filter((row) => String(scores.value[row.studentId] ?? '').trim() !== '').length
)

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
    scores.value = {}
    return
  }
  loading.value = true
  try {
    const { data } = await http.get(`/offerings/${offeringId.value}/grades`)
    applyRows(data)
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加载成绩失败')
  } finally {
    loading.value = false
  }
}

function applyRows(data) {
  rows.value = data
  const next = {}
  for (const row of data) {
    next[row.studentId] = row.score === null || row.score === undefined ? '' : String(row.score)
  }
  scores.value = next
}

function offeringLabel(offering) {
  return `${offering.courseCode} ${offering.courseName} · ${offering.termName}`
}

async function save() {
  const grades = []
  for (const row of rows.value) {
    const raw = String(scores.value[row.studentId] ?? '').trim()
    if (raw === '') {
      continue
    }
    if (!/^\d{1,3}$/.test(raw) || Number(raw) > 100) {
      ElMessage.error(`「${row.studentName}」的成绩必须是 0 到 100 的整数`)
      return
    }
    grades.push({ studentId: row.studentId, score: Number(raw) })
  }
  if (grades.length === 0) {
    ElMessage.warning('请先录入至少一条成绩')
    return
  }

  saving.value = true
  try {
    const { data } = await http.put(`/offerings/${offeringId.value}/grades`, { grades })
    applyRows(data)
    ElMessage.success(`已保存 ${grades.length} 条成绩`)
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '保存成绩失败')
  } finally {
    saving.value = false
  }
}

onMounted(loadOfferings)
</script>

<template>
  <div>
    <h2 class="page-title">录入成绩</h2>
    <p class="welcome">欢迎，{{ auth.user?.name }}。选择本人的开课，为选课学生录入 0 到 100 的整数成绩。</p>

    <el-alert
      v-if="!loading && offerings.length === 0"
      type="info"
      :closable="false"
      show-icon
      title="暂无可录入成绩的开课"
      description="你当前没有授课安排，或开课尚未创建。"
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
        <el-button type="primary" :loading="saving" :disabled="rows.length === 0" @click="save">
          保存成绩
        </el-button>
      </div>

      <p v-if="selectedOffering" class="summary">
        学期 {{ selectedOffering.termName }} · 选课 {{ selectedOffering.enrolled }} / 容量
        {{ selectedOffering.capacity }} · 本次已填 {{ gradedCount }} 人
      </p>

      <el-table v-loading="loading" :data="rows" border>
        <el-table-column prop="studentNo" label="学号" width="140" />
        <el-table-column prop="studentName" label="姓名" min-width="140" />
        <el-table-column label="当前成绩" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.score == null" type="info">待录入</el-tag>
            <span v-else>{{ row.score }}</span>
          </template>
        </el-table-column>
        <el-table-column label="录入成绩" width="160">
          <template #default="{ row }">
            <el-input
              v-model="scores[row.studentId]"
              placeholder="待录入"
              maxlength="3"
              style="width: 110px"
            />
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="该开课暂无选课学生" />
        </template>
      </el-table>

      <p class="hint">留空的成绩不提交，已有成绩可直接覆盖修改；0 到 100 之外的数值不会被保存。</p>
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

.toolbar {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.offering-select {
  width: 360px;
}

.summary {
  color: var(--el-text-color-regular);
}

.hint {
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>
