<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const TONES = ['indigo', 'orange', 'green', 'violet', 'teal']

const auth = useAuthStore()
const route = useRoute()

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

function toneFor(index) {
  return `tone-${TONES[index % TONES.length]}`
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
    <div class="pg-head">
      <div>
        <h1>录入成绩</h1>
        <p>
          {{ auth.user?.name }} ·
          {{ selectedOffering ? `${selectedOffering.courseName} · ${selectedOffering.termName} · ${rows.length} 人` : '选择本人的开课，为选课学生录入 0 到 100 的整数成绩' }}
        </p>
      </div>
      <div class="pg-actions">
        <span v-if="rows.length" class="pg-chip">已填 {{ gradedCount }} / {{ rows.length }}</span>
      </div>
    </div>

    <div v-loading="loading" class="grades">
      <section v-if="offerings.length === 0 && !loading" class="pg-panel">
        <div class="pg-empty">暂无可录入成绩的开课 · 你当前没有授课安排，或开课尚未创建</div>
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
            {{ offeringLabel(offering) }}
          </button>
        </div>

        <div class="pg-reads">
          <div class="pg-read">
            <span>本次已填</span>
            <b>{{ gradedCount }}</b>
            <em>共 {{ rows.length }} 人</em>
          </div>
          <div class="pg-read">
            <span>开课容量</span>
            <b>{{ selectedOffering?.capacity ?? '—' }}</b>
            <em>已选 {{ selectedOffering?.enrolled ?? 0 }} 人</em>
          </div>
          <div class="pg-read">
            <span>学分</span>
            <b>{{ selectedOffering?.credits ?? '—' }}</b>
            <em>{{ selectedOffering?.termName || '—' }}</em>
          </div>
        </div>

        <div v-if="rows.length" class="roster">
          <label
            v-for="row in rows"
            :key="row.studentId"
            class="score-card"
            :class="{ 'has-score': String(scores[row.studentId] ?? '') !== '' }"
          >
            <span class="nm">{{ row.studentName }}</span>
            <span class="sub">
              {{ row.studentNo }}
              <span class="current">{{ row.score == null ? '待录入' : `原成绩 ${row.score}` }}</span>
            </span>
            <input
              v-model="scores[row.studentId]"
              inputmode="numeric"
              maxlength="3"
              placeholder="未录入"
            />
          </label>
        </div>
        <div v-else class="pg-panel">
          <div class="pg-empty">该开课暂无选课学生</div>
        </div>

        <div class="save-bar">
          <span>分数留空表示不提交 · 已有成绩可直接覆盖修改 · 仅保存 0 到 100 的整数</span>
          <el-button type="primary" :loading="saving" :disabled="rows.length === 0" @click="save">
            保存成绩
          </el-button>
        </div>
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

.roster {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(152px, 1fr));
  gap: 10px;
}

.score-card {
  border: 1px solid var(--pg-line);
  border-bottom: 3px solid var(--pg-line2);
  border-radius: 3px;
  padding: 10px 12px 8px;
  background: #fff;
  cursor: text;
}

.score-card.has-score {
  border-bottom-color: var(--pg-indigo);
}

.score-card .nm {
  font-size: 13px;
  font-weight: 500;
  display: block;
}

.score-card .sub {
  font-size: 10.5px;
  color: var(--pg-muted);
  display: block;
}

.score-card .current {
  margin-left: 4px;
}

.score-card input {
  width: 100%;
  height: 34px;
  border: 0;
  border-bottom: 1px dashed var(--pg-line2);
  background: transparent;
  font: 600 18px var(--pg-mono);
  text-align: right;
  outline: none;
  margin-top: 6px;
  padding: 0;
  color: var(--pg-ink);
}

.score-card input:focus {
  border-bottom: 2px solid var(--pg-indigo);
}

.score-card input::placeholder {
  color: #b7c0ce;
  font-size: 11px;
  font-weight: 400;
  text-align: left;
}

.save-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding: 12px 16px;
  margin-top: 14px;
  background: #fff;
  border: 1px solid var(--pg-line);
  border-radius: 4px;
  font-size: 12px;
  color: var(--pg-muted);
  flex-wrap: wrap;
}
</style>
