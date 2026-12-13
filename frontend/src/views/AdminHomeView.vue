<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()

const LOAD_LIMIT = 12
const TONES = ['indigo', 'orange', 'green', 'violet', 'teal']
const today = new Date().toISOString().slice(0, 10)

const loading = ref(true)
const studentTotal = ref(0)
const classTotal = ref(0)
const courseTotal = ref(0)
const courseRecords = ref([])
const terms = ref([])
const offerings = ref([])
const gradeRows = ref({})
const selectedOfferingId = ref(null)

const sortedTerms = computed(() =>
  [...terms.value].sort((a, b) => String(a.startDate || '').localeCompare(String(b.startDate || '')))
)

const currentTerm = computed(() => {
  const active = sortedTerms.value.find(
    (term) => term.startDate && term.endDate && term.startDate <= today && term.endDate >= today
  )
  return active || sortedTerms.value[sortedTerms.value.length - 1] || null
})

const matrixTerms = computed(() => sortedTerms.value.slice(-2))

const currentOfferings = computed(() =>
  currentTerm.value ? offerings.value.filter((item) => item.termId === currentTerm.value.id) : []
)

const capacityPct = computed(() => {
  const enrolled = currentOfferings.value.reduce((sum, item) => sum + (item.enrolled || 0), 0)
  const capacity = currentOfferings.value.reduce((sum, item) => sum + (item.capacity || 0), 0)
  return capacity ? Math.round((enrolled / capacity) * 100) : null
})

const hotOfferings = computed(
  () => currentOfferings.value.filter((item) => capacityPctOf(item) >= 85).length
)

const pendingTotal = computed(() =>
  currentOfferings.value.reduce((sum, item) => sum + (gradeStats(item)?.pending || 0), 0)
)

const pendingPartial = computed(() => currentOfferings.value.length > LOAD_LIMIT)

const selectedOffering = computed(
  () => offerings.value.find((item) => item.id === selectedOfferingId.value) || currentOfferings.value[0] || null
)

const selectedCourse = computed(
  () => courseRecords.value.find((course) => course.id === selectedOffering.value?.courseId) || null
)

function capacityPctOf(offering) {
  const capacity = offering?.capacity || 0
  return capacity ? Math.round(((offering.enrolled || 0) / capacity) * 100) : 0
}

function gradeStats(offering) {
  const rows = gradeRows.value[offering?.id]
  if (!rows) {
    return null
  }
  const scored = rows.filter((row) => row.score != null)
  const average = scored.length
    ? (scored.reduce((sum, row) => sum + row.score, 0) / scored.length).toFixed(1)
    : null
  return { total: rows.length, scored: scored.length, pending: rows.length - scored.length, avg: average }
}

function toneOf(course) {
  const index = courseRecords.value.findIndex((item) => item.id === course.id)
  return TONES[Math.max(0, index) % TONES.length]
}

function cellFor(course, term) {
  return offerings.value.find((item) => item.courseId === course.id && item.termId === term.id) || null
}

function selectOffering(offering) {
  selectedOfferingId.value = offering.id
}

function goto(path) {
  router.push(path)
}

function viewGrades() {
  if (selectedOffering.value) {
    router.push({ path: '/admin/grades', query: { offeringId: selectedOffering.value.id } })
  }
}

async function loadGrades() {
  const targets = currentOfferings.value.slice(0, LOAD_LIMIT)
  const results = await Promise.all(
    targets.map(async (offering) => {
      try {
        const { data } = await http.get(`/offerings/${offering.id}/grades`)
        return [offering.id, data]
      } catch {
        // 单个开课成绩读取失败不影响总览其他数据
        return [offering.id, null]
      }
    })
  )
  const map = {}
  for (const [id, rows] of results) {
    if (rows) {
      map[id] = rows
    }
  }
  gradeRows.value = map
}

async function load() {
  loading.value = true
  try {
    const [studentsRes, classesRes, coursesRes, termsRes, offeringsRes] = await Promise.all([
      http.get('/students', { params: { page: 1, size: 1 } }),
      http.get('/classes', { params: { page: 1, size: 100 } }),
      http.get('/courses', { params: { page: 1, size: 100 } }),
      http.get('/terms', { params: { page: 1, size: 100 } }),
      http.get('/offerings', { params: { page: 1, size: 100 } })
    ])
    studentTotal.value = studentsRes.data.total
    classTotal.value = classesRes.data.total
    courseRecords.value = coursesRes.data.records
    courseTotal.value = coursesRes.data.total
    terms.value = termsRes.data.records
    offerings.value = offeringsRes.data.records
    selectedOfferingId.value = selectedOffering.value?.id ?? null
    await loadGrades()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加载总览数据失败')
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <div v-loading="loading" class="home">
    <div class="pg-head">
      <div>
        <h1>教务总览</h1>
        <p>{{ auth.user?.name }}，今天 {{ today }} · 课程、容量与成绩在一次扫视内完成</p>
      </div>
      <div class="pg-actions">
        <span v-if="currentTerm" class="pg-chip">{{ currentTerm.name }}</span>
        <router-link class="pg-btn" to="/admin/courses">管理开课</router-link>
      </div>
    </div>

    <div class="pg-reads">
      <div class="pg-read">
        <span>学生档案</span>
        <b>{{ studentTotal }}</b>
        <em>在册总数</em>
      </div>
      <div class="pg-read">
        <span>班级</span>
        <b>{{ classTotal }}</b>
        <em>个班级</em>
      </div>
      <div class="pg-read">
        <span>本学期开课</span>
        <b>{{ currentOfferings.length }}</b>
        <em>{{ currentTerm?.name || '暂无学期' }}</em>
      </div>
      <div class="pg-read">
        <span>平均容量使用</span>
        <b>{{ capacityPct === null ? '—' : `${capacityPct}%` }}</b>
        <em :class="{ up: capacityPct !== null && capacityPct < 85 }">
          {{ capacityPct !== null && capacityPct >= 85 ? '接近上限' : '容量健康' }}
        </em>
      </div>
    </div>

    <div class="home-grid">
      <section class="pg-panel">
        <header>
          <h2>开课矩阵</h2>
          <span>课程 × 学期 · 点击色块查看开课</span>
        </header>
        <div class="matrix-wrap">
          <table v-if="matrixTerms.length && courseRecords.length" class="matrix">
            <thead>
              <tr>
                <th>课程</th>
                <th v-for="term in matrixTerms" :key="term.id">{{ term.name }}</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="course in courseRecords" :key="course.id">
                <td class="course-cell">
                  <b>{{ course.name }}</b>
                  <span>{{ course.code }} · {{ course.credits }} 学分</span>
                </td>
                <td v-for="term in matrixTerms" :key="term.id">
                  <button
                    v-if="cellFor(course, term)"
                    type="button"
                    class="cell"
                    :class="[`tone-${toneOf(course)}`, { on: selectedOffering?.id === cellFor(course, term).id }]"
                    @click="selectOffering(cellFor(course, term))"
                  >
                    <span class="t">{{ cellFor(course, term).teacherName }}</span>
                    <span class="n">
                      {{ cellFor(course, term).enrolled }} / {{ cellFor(course, term).capacity }} 人 ·
                      {{ capacityPctOf(cellFor(course, term)) }}%
                    </span>
                  </button>
                  <div v-else class="cell empty">本学期未开</div>
                </td>
              </tr>
            </tbody>
          </table>
          <div v-else class="pg-empty">暂无课程或学期数据</div>
        </div>
      </section>

      <aside class="side">
        <section class="pg-panel">
          <header>
            <h2>今日待办</h2>
            <span>实时统计</span>
          </header>
          <div class="task">
            <button type="button" @click="goto('/admin/grades')">
              <i style="--tone: #f0733d"></i>
              <span>待录入成绩</span>
              <b>{{ pendingTotal }}</b>
            </button>
            <button type="button" @click="goto('/admin/courses')">
              <i style="--tone: #4455e8"></i>
              <span>容量已达 85%</span>
              <b>{{ hotOfferings }}</b>
            </button>
            <button type="button" @click="goto('/admin/courses')">
              <i style="--tone: #0f9f6e"></i>
              <span>课程模板</span>
              <b>{{ courseTotal }}</b>
            </button>
          </div>
          <p v-if="pendingPartial" class="task-note">待录入仅统计前 {{ LOAD_LIMIT }} 次开课</p>
        </section>

        <section class="pg-panel">
          <header>
            <h2>选中的开课</h2>
            <span>{{ selectedOffering?.termName || '—' }}</span>
          </header>
          <div v-if="selectedOffering" class="selected">
            <h3>{{ selectedOffering.courseName }}</h3>
            <span class="meta">
              {{ selectedOffering.courseCode }} · {{ selectedCourse?.credits ?? selectedOffering.credits }} 学分 ·
              {{ selectedOffering.teacherName }}
            </span>
            <div class="pg-meter">
              <i
                :class="{ hot: capacityPctOf(selectedOffering) >= 85 }"
                :style="{ width: `${Math.min(100, capacityPctOf(selectedOffering))}%` }"
              ></i>
            </div>
            <div class="kv">
              <span>已选 / 容量</span>
              <b>{{ selectedOffering.enrolled }} / {{ selectedOffering.capacity }}</b>
            </div>
            <div class="kv">
              <span>平均分</span>
              <b>{{ gradeStats(selectedOffering)?.avg ?? '—' }}</b>
            </div>
            <div class="kv">
              <span>待录入</span>
              <b>{{ gradeStats(selectedOffering)?.pending ?? '—' }}</b>
            </div>
            <button class="pg-btn pri sm" type="button" @click="viewGrades">查看成绩</button>
          </div>
          <div v-else class="pg-empty">暂无开课</div>
        </section>
      </aside>
    </div>
  </div>
</template>

<style scoped>
.home {
  min-height: 320px;
}

.home-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.6fr) minmax(300px, 0.82fr);
  gap: 16px;
  align-items: start;
}

.matrix-wrap {
  overflow: auto;
  max-height: 560px;
  padding: 4px 10px 12px;
}

.matrix {
  width: 100%;
  border-collapse: collapse;
  min-width: 620px;
}

.matrix th {
  text-align: left;
  font-size: 11px;
  font-weight: 500;
  color: var(--pg-muted);
  padding: 9px 8px;
  border-bottom: 1px solid var(--pg-line);
  white-space: nowrap;
}

.matrix td {
  padding: 5px 8px;
  border-bottom: 1px solid #eef1f6;
  vertical-align: top;
}

.matrix tr:last-child td {
  border-bottom: 0;
}

.matrix .course-cell {
  padding: 10px 8px;
  min-width: 140px;
}

.matrix .course-cell b {
  display: block;
  font-size: 12.5px;
  font-weight: 600;
}

.matrix .course-cell span {
  font: 10.5px var(--pg-mono);
  color: var(--pg-muted);
}

.cell {
  display: block;
  width: 100%;
  text-align: left;
  padding: 9px 11px;
  min-height: 62px;
  border: 1px solid var(--pg-line);
  border-left: 4px solid var(--tone, var(--pg-indigo));
  border-radius: 3px;
  background: #fff;
  font: inherit;
  color: inherit;
  cursor: pointer;
}

.cell:hover {
  background: #fafbff;
  border-color: var(--pg-line2);
}

.cell.on {
  background: #eef2ff;
  border-color: var(--pg-indigo);
}

.cell .t {
  display: block;
  font-size: 11.5px;
  color: var(--pg-ink2);
}

.cell .n {
  display: block;
  font: 10.5px var(--pg-mono);
  color: var(--pg-muted);
  margin-top: 3px;
}

.cell.empty {
  border-style: dashed;
  border-left-color: #e4e9f2;
  background: #fafbfe;
  color: #b0bac9;
  font-size: 11px;
  cursor: default;
}

.task {
  display: flex;
  flex-direction: column;
  padding: 2px 16px 6px;
}

.task button {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 0;
  border: 0;
  border-bottom: 1px solid #eef1f6;
  background: none;
  text-align: left;
  font: inherit;
  font-size: 12.5px;
  color: var(--pg-ink2);
  cursor: pointer;
}

.task button:last-child {
  border-bottom: 0;
}

.task button:hover {
  color: var(--pg-ink);
}

.task i {
  width: 3px;
  height: 26px;
  border-radius: 2px;
  background: var(--tone, var(--pg-indigo));
  flex: none;
}

.task b {
  margin-left: auto;
  font: 600 15px var(--pg-mono);
  color: var(--pg-ink);
}

.task-note {
  padding: 0 16px 10px;
  font-size: 11px;
  color: var(--pg-muted);
}

.selected {
  padding: 14px 16px 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.selected h3 {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
}

.selected .meta {
  font-size: 11.5px;
  color: var(--pg-muted);
}

.kv {
  display: flex;
  justify-content: space-between;
  font-size: 11.5px;
  color: var(--pg-muted);
}

.kv b {
  font-family: var(--pg-mono);
  color: var(--pg-ink);
  font-weight: 500;
}

@media (max-width: 1120px) {
  .home-grid {
    grid-template-columns: 1fr;
  }
}
</style>
