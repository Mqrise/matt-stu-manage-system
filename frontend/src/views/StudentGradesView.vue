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

const best = computed(() => {
  if (graded.value.length === 0) {
    return null
  }
  return Math.max(...graded.value.map((item) => item.score))
})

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

onMounted(loadGrades)
</script>

<template>
  <div>
    <div class="pg-head">
      <div>
        <h1>我的成绩</h1>
        <p>{{ auth.user?.name }}，只展示本人成绩 · 待录入表示教师尚未提交</p>
      </div>
      <div class="pg-actions">
        <span class="pg-chip">共 {{ items.length }} 门课程</span>
      </div>
    </div>

    <div v-loading="loading" class="grades">
      <section v-if="!loading && items.length === 0" class="pg-panel">
        <div class="pg-empty">暂无成绩 · 你还没有选课记录，或所选课程尚未出分</div>
      </section>

      <template v-else>
        <section class="hero">
          <div class="avg">
            <span>已出分平均</span>
            <b>{{ average ?? '—' }}</b>
            <em>共 {{ graded.length }} 门已出分 · 最高 {{ best ?? '—' }}</em>
          </div>
          <div class="band">
            <div v-for="item in items" :key="item.enrollmentId" class="band-row">
              <div class="band-main">
                <div class="band-head">
                  <span>{{ item.courseName }}</span>
                  <span>{{ item.termName }}</span>
                </div>
                <div class="pg-score-bar">
                  <i
                    :class="scoreBand(item.score)"
                    :style="{ width: `${item.score == null ? 0 : item.score}%` }"
                  ></i>
                </div>
              </div>
              <div class="sc">
                <span v-if="item.score == null" class="pg-pill warn">待录入</span>
                <span v-else class="pg-score" :class="scoreBand(item.score)">{{ item.score }}</span>
              </div>
            </div>
          </div>
        </section>

        <section class="pg-panel">
          <header>
            <h2>成绩明细</h2>
            <span>学分与授课教师来自开课记录</span>
          </header>
          <div class="pg-table-wrap">
            <table class="pg-table">
              <thead>
                <tr>
                  <th>课程</th>
                  <th style="width: 190px">学期</th>
                  <th style="width: 120px">教师</th>
                  <th style="width: 80px">学分</th>
                  <th style="width: 110px">成绩</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in items" :key="item.enrollmentId">
                  <td>
                    <span class="num">{{ item.courseCode }}</span>
                    <b class="course">{{ item.courseName }}</b>
                  </td>
                  <td class="num">{{ item.termName }}</td>
                  <td>{{ item.teacherName }}</td>
                  <td class="num">{{ item.credits }}</td>
                  <td>
                    <span v-if="item.score == null" class="pg-pill warn">待录入</span>
                    <span v-else class="pg-score" :class="scoreBand(item.score)">{{ item.score }}</span>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
      </template>
    </div>
  </div>
</template>

<style scoped>
.grades {
  min-height: 200px;
}

.hero {
  display: grid;
  grid-template-columns: 200px minmax(0, 1fr);
  gap: 26px;
  background: #fff;
  border: 1px solid var(--pg-line);
  border-radius: 4px;
  padding: 20px 24px;
  margin-bottom: 16px;
}

.avg span {
  display: block;
  font-size: 11.5px;
  color: var(--pg-muted);
}

.avg b {
  display: block;
  font: 700 54px/1.05 var(--pg-mono);
  letter-spacing: -0.02em;
}

.avg em {
  font-style: normal;
  font-size: 11.5px;
  color: var(--pg-muted);
}

.band {
  display: flex;
  flex-direction: column;
  gap: 10px;
  justify-content: center;
}

.band-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 64px;
  gap: 12px;
  align-items: center;
  font-size: 12px;
}

.band-head {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 5px;
}

.band-head span:first-child {
  color: var(--pg-ink2);
}

.band-head span:last-child {
  font: 10.5px var(--pg-mono);
  color: var(--pg-muted);
}

.sc {
  text-align: right;
}

.course {
  margin-left: 8px;
  font-weight: 500;
}

@media (max-width: 1120px) {
  .hero {
    grid-template-columns: 1fr;
  }
}
</style>
