<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()

const offerings = ref([])
const loading = ref(false)
const page = reactive({ page: 1, size: 10, total: 0 })

async function loadOfferings() {
  loading.value = true
  try {
    const { data } = await http.get('/offerings', {
      params: { page: page.page, size: page.size }
    })
    offerings.value = data.records
    page.total = data.total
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
    <h2 class="page-title">我的开课</h2>
    <p class="welcome">欢迎，{{ auth.user?.name }}。以下是本人的授课安排。</p>

    <el-table v-loading="loading" :data="offerings" border>
      <el-table-column label="课程" min-width="200">
        <template #default="{ row }">{{ row.courseCode }} {{ row.courseName }}</template>
      </el-table-column>
      <el-table-column prop="credits" label="学分" width="90" />
      <el-table-column prop="termName" label="学期" min-width="160" />
      <el-table-column label="已选/容量" width="120">
        <template #default="{ row }">{{ row.enrolled }} / {{ row.capacity }}</template>
      </el-table-column>
      <el-table-column label="是否已满" width="110">
        <template #default="{ row }">
          <el-tag :type="row.full ? 'danger' : 'success'">{{ row.full ? '已满' : '未满' }}</el-tag>
        </template>
      </el-table-column>
      <template #empty>
        <el-empty description="暂无开课" />
      </template>
    </el-table>

    <el-pagination
      class="pager"
      :current-page="page.page"
      :page-size="page.size"
      :page-sizes="[10, 20, 50]"
      :total="page.total"
      layout="total, sizes, prev, pager, next"
      @current-change="changePage"
      @size-change="changeSize"
    />
  </div>
</template>

<style scoped>
.page-title {
  margin: 0 0 8px;
}

.welcome {
  color: var(--el-text-color-regular);
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
