<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../../api/http'

const TONES = ['indigo', 'orange', 'green', 'violet', 'teal']

const route = useRoute()

const offerings = ref([])
const offeringId = ref(null)
const rows = ref([])
const loading = ref(false)

const selectedOffering = computed(
  () => offerings.value.find((offering) => offering.id === offeringId.value) || null
)

const gradedCount = computed(() => rows.value.filter((row) => row.score != null).length)

const pendingCount = computed(() => rows.value.length - gradedCount.value)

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

function toneFor(index) {
  return `tone-${TONES[index % TONES.length]}`
}

function capacityPct(offering) {
  const capacity = offering?.capacity || 0
  return capacity ? Math.round(((offering.enrolled || 0) / capacity) * 100) : 0
}

function scoreBand(score) {
  if (score == null) {
    return 'none'
  }
  if (score >= 90) {
    return 'a'
  }
  if (score >= 80) {
    return 'b'
  }
  return score >= 60 ? 'c' : 'd'
}

async function loadOfferings() {
  loading.value = true
  try {
    const { data } = await http.get('/offerings', { params: { page: 1, size: 100 } })
    offerings.value = data.records
    const queryId = Number(route.query.offeringId)
    const matched = offerings.value.find((offering) => offering.id === queryId)
    if (matched) {
      offeringId.value = matched.id
    } else if (offerings.value.length > 0 && !offeringId.value) {
      offeringId.value = offerings.value[0].id
    }
    if (offeringId.value) {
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
    <div class="pg-head">
      <div>
        <h1>成绩管理</h1>
        <p>
          {{ selectedOffering ? offeringLabel(selectedOffering) : '按开课查看成绩 · 录入由授课教师完成' }}
        </p>
      </div>
      <div class="pg-actions">
        <span v-if="rows.length" class="pg-chip">录入进度 {{ gradedCount }} / {{ rows.length }}</span>
      </div>
    </div>

    <div v-loading="loading" class="grades">
      <section v-if="offerings.length === 0 && !loading" class="pg-panel">
        <div class="pg-empty">
          暂无开课 · 先在「课程与开课」中创建开课，学生选课后即可查看成绩
        </div>
      </section>

      <template v-else>
        <div class="offer-chips">
          <button
            v-for="(offering, index) in offerings"
            :key="offering.id"
            type="button"
            class="offer-chip"
            :class="[toneFor(index), { on: offering.id === offeringId }]"
            @click="offeringId = offering.id; loadGrades()"
          >
            <b>{{ offering.courseName }}</b>
            <span>{{ offering.termName.slice(0, 9) }}</span>
          </button>
        </div>

        <div class="pg-reads">
          <div class="pg-read">
            <span>平均分</span>
            <b>{{ average ?? '—' }}</b>
            <em>已出分 {{ gradedCount }} 人</em>
          </div>
          <div class="pg-read">
            <span>待录入</span>
            <b>{{ pendingCount }}</b>
            <em>共 {{ rows.length }} 人</em>
          </div>
          <div class="pg-read">
            <span>开课容量</span>
            <b>{{ selectedOffering?.capacity ?? '—' }}</b>
            <em>已选 {{ selectedOffering?.enrolled ?? 0 }} 人 · {{ capacityPct(selectedOffering) }}%</em>
          </div>
        </div>

        <div v-if="rows.length" class="progress">
          <div class="pg-meter">
            <i :style="{ width: `${progress}%` }"></i>
          </div>
          <span>{{ progress }}% 已录入</span>
        </div>

        <section class="pg-panel">
          <header>
            <h2>成绩单</h2>
            <span>成绩修改由授课教师在「录入成绩」中完成</span>
          </header>
          <el-table :data="rows" class="table">
            <el-table-column prop="studentNo" label="学号" width="150">
              <template #default="{ row }">
                <span class="mono">{{ row.studentNo }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="studentName" label="姓名" min-width="160" />
            <el-table-column label="成绩" width="140">
              <template #default="{ row }">
                <span class="pg-score" :class="scoreBand(row.score)">
                  {{ row.score == null ? '待录入' : row.score }}
                </span>
              </template>
            </el-table-column>
            <template #empty>
              <div class="pg-empty">该开课暂无选课学生</div>
            </template>
          </el-table>
        </section>
      </template>
    </div>
  </div>
</template>

<style scoped>
.grades {
  min-height: 200px;
}

.offer-chips {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.offer-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 34px;
  padding: 0 12px;
  border: 1px solid var(--pg-line);
  border-left: 4px solid var(--tone, var(--pg-indigo));
  border-radius: 3px;
  background: #fff;
  font: inherit;
  font-size: 12px;
  color: var(--pg-ink2);
  cursor: pointer;
}

.offer-chip:hover {
  border-color: var(--pg-line2);
  background: #fafbff;
}

.offer-chip.on {
  background: #eef2ff;
  border-color: var(--pg-indigo);
  color: var(--pg-ink);
}

.offer-chip b {
  font-weight: 600;
}

.offer-chip span {
  font: 11px var(--pg-mono);
  color: var(--pg-muted);
}

.progress {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 0 0 12px;
  font-size: 11.5px;
  color: var(--pg-muted);
}

.progress .pg-meter {
  flex: 1;
  margin-top: 0;
}

.mono {
  font-family: var(--pg-mono);
  font-size: 11.5px;
  color: var(--pg-muted);
}
</style>
