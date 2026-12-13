<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const TONES = ['indigo', 'orange', 'green', 'violet', 'teal']

const auth = useAuthStore()
const router = useRouter()

const offerings = ref([])
const gradeRows = ref({})
const loading = ref(false)
const page = reactive({ page: 1, size: 10, total: 0 })

const enrolledTotal = computed(() => offerings.value.reduce((sum, item) => sum + (item.enrolled || 0), 0))

const pendingTotal = computed(() =>
  offerings.value.reduce((sum, item) => sum + (gradeStats(item)?.pending || 0), 0)
)

function toneFor(index) {
  return `tone-${TONES[index % TONES.length]}`
}

function capacityPct(offering) {
  const capacity = offering.capacity || 0
  return capacity ? Math.round(((offering.enrolled || 0) / capacity) * 100) : 0
}

function gradeStats(offering) {
  const rows = gradeRows.value[offering?.id]
  if (!rows) {
    return null
  }
  const scored = rows.filter((row) => row.score != null)
  return { total: rows.length, scored: scored.length, pending: rows.length - scored.length }
}

function goGrades(offering) {
  router.push({ path: '/teacher/grades', query: { offeringId: offering.id } })
}

async function loadGradeStats() {
  const entries = await Promise.all(
    offerings.value.map(async (offering) => {
      try {
        const { data } = await http.get(`/offerings/${offering.id}/grades`)
        return [offering.id, data]
      } catch {
        return [offering.id, null]
      }
    })
  )
  const map = {}
  for (const [id, rows] of entries) {
    if (rows) {
      map[id] = rows
    }
  }
  gradeRows.value = map
}

async function loadOfferings() {
  loading.value = true
  try {
    const { data } = await http.get('/offerings', {
      params: { page: page.page, size: page.size }
    })
    offerings.value = data.records
    page.total = data.total
    await loadGradeStats()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    loading.value = false
  }
}

function changePage(current) {
  page.page = current
  loadOfferings()
}

function changeSize(size) {
  page.size = size
  page.page = 1
  loadOfferings()
}

onMounted(loadOfferings)
</script>

<template>
  <div>
    <div class="pg-head">
      <div>
        <h1>我的开课</h1>
        <p>{{ auth.user?.name }}，点击「录入成绩」进入评分卡 · 仅显示本人开课</p>
      </div>
      <div class="pg-actions">
        <span class="pg-chip">教师工作区</span>
      </div>
    </div>

    <div class="pg-reads">
      <div class="pg-read">
        <span>我的开课</span>
        <b>{{ page.total }}</b>
        <em>跨学期</em>
      </div>
      <div class="pg-read">
        <span>选课人次</span>
        <b>{{ enrolledTotal }}</b>
        <em>当前页统计</em>
      </div>
      <div class="pg-read">
        <span>待录入</span>
        <b>{{ pendingTotal }}</b>
        <em>条成绩 · 当前页</em>
      </div>
    </div>

    <div v-loading="loading" class="strips">
      <div v-for="(row, index) in offerings" :key="row.id" class="pg-strip" :class="toneFor(index)">
        <div>
          <span class="code">{{ row.courseCode }}</span>
          <span class="name">{{ row.courseName }}</span>
        </div>
        <div class="sub">
          {{ row.termName }}
          <span class="sub-line">{{ row.credits }} 学分</span>
        </div>
        <div>
          <div class="pg-meter">
            <i :class="{ hot: capacityPct(row) >= 85 }" :style="{ width: `${Math.min(100, capacityPct(row))}%` }"></i>
          </div>
          <div class="sub">
            {{ row.enrolled }} / {{ row.capacity }} 人 · 待录 {{ gradeStats(row)?.pending ?? '—' }}
          </div>
        </div>
        <div class="right">
          <button class="pg-btn pri sm" type="button" @click="goGrades(row)">录入成绩</button>
        </div>
      </div>
      <div v-if="!loading && offerings.length === 0" class="pg-empty">暂无开课</div>
    </div>

    <el-pagination
      class="pager"
      layout="total, sizes, prev, pager, next"
      :page-sizes="[10, 20, 50]"
      :current-page="page.page"
      :page-size="page.size"
      :total="page.total"
      @current-change="changePage"
      @size-change="changeSize"
    />
  </div>
</template>

<style scoped>
.strips {
  min-height: 120px;
}

.sub-line {
  display: block;
  margin-top: 2px;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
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
