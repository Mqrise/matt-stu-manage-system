<script setup>
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
</script>

<template>
  <div>
    <h2 class="page-title">管理工作台</h2>
    <p class="welcome">欢迎，{{ auth.user?.name }}。</p>
    <el-alert
      type="success"
      :closable="false"
      show-icon
      title="登录与角色路由已就绪"
      description="学生、班级、课程与开课等管理入口将在后续工单接入。"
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
