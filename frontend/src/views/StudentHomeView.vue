<script setup>
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
</script>

<template>
  <div>
    <h2 class="page-title">我的选课</h2>
    <p class="welcome">欢迎，{{ auth.user?.name }}。</p>
    <el-alert
      type="success"
      :closable="false"
      show-icon
      title="学生端入口已就绪"
      description="选课与成绩查询将在后续工单接入。"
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
</style>
