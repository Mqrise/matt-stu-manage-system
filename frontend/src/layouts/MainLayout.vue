<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ROLE_LABELS, menusForRole } from '../auth/roles'
import PasswordChangeDialog from '../components/PasswordChangeDialog.vue'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const roleLabel = computed(() => ROLE_LABELS[auth.user?.role] || '')
const menus = computed(() => menusForRole(auth.user?.role))
const passwordDialogVisible = ref(false)

async function signOut() {
  await auth.signOut()
  router.replace({ name: 'login' })
}
</script>

<template>
  <el-container class="layout">
    <el-aside width="220px" class="sidebar">
      <div class="brand">学生管理系统</div>
      <el-menu :default-active="route.path" router>
        <el-menu-item v-for="menu in menus" :key="menu.path" :index="menu.path">
          {{ menu.label }}
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span class="account">{{ roleLabel }} · {{ auth.user?.name }}</span>
        <div>
          <el-button link type="primary" @click="passwordDialogVisible = true">修改密码</el-button>
          <el-button link type="primary" @click="signOut">退出登录</el-button>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
  <PasswordChangeDialog v-model="passwordDialogVisible" />
</template>

<style scoped>
.layout {
  min-height: 100vh;
}

.sidebar {
  background: #fff;
  border-right: 1px solid var(--el-border-color-light);
}

.brand {
  padding: 20px 16px;
  font-size: 18px;
  font-weight: 600;
  color: var(--el-color-primary);
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid var(--el-border-color-light);
}

.account {
  color: var(--el-text-color-regular);
}
</style>
