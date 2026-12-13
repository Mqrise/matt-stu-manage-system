<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const TONES = ['indigo', 'orange', 'green', 'violet', 'teal']

const auth = useAuthStore()

const loading = ref(false)
const activeTab = ref('enrolled')
const enrolled = ref([])
const available = ref([])
const history = ref([])
const actingOfferingId = ref(null)
const pendingDropId = ref(null)

const hasAny = computed(() => enrolled.value.length + available.value.length + history.value.length > 0)

const enrolledCredits = computed(() =>
  enrolled.value.reduce((sum, row) => sum + Number(row.offering.credits || 0), 0)
)

const termName = computed(
  () => enrolled.value[0]?.offering.termName || available.value[0]?.offering.termName || ''
)

function toneFor(index) {
  return `tone-${TONES[index % TONES.length]}`
}

function capacityPct(offering) {
  const capacity = offering.capacity || 0
  return capacity ? Math.round(((offering.enrolled || 0) / capacity) * 100) : 0
}

async function loadEnrollments() {
  loading.value = true
  try {
    const { data } = await http.get('/me/enrollments')
    enrolled.value = data.enrolled
    available.value = data.available
    history.value = data.history
    pendingDropId.value = null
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

function askDrop(row) {
  pendingDropId.value = row.offering.id
}

async function drop(row) {
  const offering = row.offering
  actingOfferingId.value = offering.id
  try {
    await http.delete(`/enrollments/${row.enrollmentId}`)
    ElMessage.success('退课成功')
    await loadEnrollments()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '退课失败')
    pendingDropId.value = null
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
    <div class="pg-head">
      <div>
        <h1>我的选课</h1>
        <p>{{ auth.user?.name }}，本学期开课可选可退 · 退课需二次确认</p>
      </div>
      <div class="pg-actions">
        <span v-if="termName" class="pg-chip">{{ termName }}</span>
      </div>
    </div>

    <section v-if="!loading && !hasAny" class="pg-panel">
      <div class="pg-empty">
        暂无可选开课 · 当前没有正在进行的学期开课，或尚未为你安排可选课程
      </div>
    </section>

    <div v-else v-loading="loading" class="content">
      <div class="pg-reads">
        <div class="pg-read">
          <span>已选课程</span>
          <b>{{ enrolled.length }}</b>
          <em>{{ enrolledCredits }} 学分</em>
        </div>
        <div class="pg-read">
          <span>可选开课</span>
          <b>{{ available.length }}</b>
          <em>剩余容量实时更新</em>
        </div>
        <div class="pg-read">
          <span>历史选课</span>
          <b>{{ history.length }}</b>
          <em>已结课</em>
        </div>
      </div>

      <section class="pg-group">
        <div class="pg-group-head">
          <h2>本学期已选</h2>
          <span>{{ enrolled.length }} 门 · {{ enrolledCredits }} 学分</span>
        </div>
        <div
          v-for="(row, index) in enrolled"
          :key="row.enrollmentId"
          class="pg-strip"
          :class="toneFor(index)"
        >
          <div>
            <span class="code">{{ row.offering.courseCode }}</span>
            <span class="name">{{ row.offering.courseName }}</span>
          </div>
          <div class="sub">
            {{ row.offering.teacherName }}
            <span class="sub-line">{{ row.offering.credits }} 学分</span>
          </div>
          <div>
            <div class="pg-meter">
              <i
                :class="{ hot: capacityPct(row.offering) >= 85 }"
                :style="{ width: `${Math.min(100, capacityPct(row.offering))}%` }"
              ></i>
            </div>
            <div class="sub">{{ row.offering.enrolled }} / {{ row.offering.capacity }} 人</div>
          </div>
          <div class="right">
            <button
              v-if="pendingDropId === row.offering.id"
              class="pg-btn danger sm"
              type="button"
              :disabled="actingOfferingId === row.offering.id"
              @click="drop(row)"
            >
              确认退课
            </button>
            <button
              v-else
              class="pg-btn sm"
              type="button"
              @click="askDrop(row)"
            >
              退课
            </button>
          </div>
        </div>
        <div v-if="enrolled.length === 0" class="pg-empty">本学期还没有选课</div>
      </section>

      <section class="pg-group">
        <div class="pg-group-head">
          <h2>可选开课</h2>
          <span>剩余容量实时更新</span>
        </div>
        <div
          v-for="(row, index) in available"
          :key="row.offering.id"
          class="pg-strip"
          :class="toneFor(index)"
        >
          <div>
            <span class="code">{{ row.offering.courseCode }}</span>
            <span class="name">{{ row.offering.courseName }}</span>
          </div>
          <div class="sub">
            {{ row.offering.teacherName }}
            <span class="sub-line">{{ row.offering.credits }} 学分</span>
          </div>
          <div>
            <div class="pg-meter">
              <i
                :class="{ hot: capacityPct(row.offering) >= 85 }"
                :style="{ width: `${Math.min(100, capacityPct(row.offering))}%` }"
              ></i>
            </div>
            <div class="sub">{{ row.offering.enrolled }} / {{ row.offering.capacity }} 人</div>
          </div>
          <div class="right">
            <span v-if="row.offering.full" class="pg-pill danger">已满</span>
            <button
              v-else
              class="pg-btn pri sm"
              type="button"
              :disabled="actingOfferingId === row.offering.id"
              @click="enroll(row)"
            >
              选课
            </button>
          </div>
        </div>
        <div v-if="available.length === 0" class="pg-empty">暂无可选开课</div>
      </section>

      <section class="pg-group">
        <div class="pg-group-head">
          <h2>历史选课</h2>
          <span>已结课</span>
        </div>
        <div class="pg-panel">
          <div class="pg-table-wrap">
            <table class="pg-table">
              <thead>
                <tr>
                  <th>课程</th>
                  <th style="width: 190px">学期</th>
                  <th style="width: 120px">教师</th>
                  <th style="width: 80px">学分</th>
                  <th style="width: 170px">选课时间</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="row in history" :key="row.enrollmentId">
                  <td><b class="course">{{ row.offering.courseName }}</b></td>
                  <td class="num">{{ row.offering.termName }}</td>
                  <td>{{ row.offering.teacherName }}</td>
                  <td class="num">{{ row.offering.credits }}</td>
                  <td class="num">{{ formatTime(row.enrolledAt) }}</td>
                </tr>
                <tr v-if="history.length === 0">
                  <td colspan="5"><div class="pg-empty">暂无历史选课</div></td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.content {
  min-height: 200px;
}

.sub-line {
  display: block;
  margin-top: 2px;
}

.course {
  font-weight: 500;
}

@media (max-width: 980px) {
  .pg-strip {
    grid-template-columns: 1fr;
    gap: 6px;
  }

  .pg-strip .right {
    text-align: left;
  }
}
</style>
