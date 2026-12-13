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
const isAdmin = computed(() => auth.user?.role === 'ADMIN')
const passwordDialogVisible = ref(false)
const keyword = ref('')

const initial = computed(() => {
  const name = auth.user?.name || auth.user?.username || ''
  return name ? name.trim().charAt(0).toUpperCase() : '·'
})

function isActive(menu) {
  return route.path === menu.path
}

function globalSearch() {
  const value = keyword.value.trim()
  router.push({ path: '/admin/students', query: value ? { keyword: value } : {} })
}

async function signOut() {
  await auth.signOut()
  router.replace({ name: 'login' })
}
</script>

<template>
  <div class="shell">
    <header class="top">
      <div class="brand">
        <span class="logo"><i></i><i></i><i></i><i></i></span>
        <b>学生管理系统</b>
        <em>教务台</em>
      </div>

      <nav class="nav" aria-label="主导航">
        <router-link
          v-for="menu in menus"
          :key="menu.path"
          :to="menu.path"
          class="nav-item"
          :class="{ on: isActive(menu) }"
        >
          {{ menu.label }}
        </router-link>
      </nav>

      <div class="top-right">
        <form v-if="isAdmin" class="search" @submit.prevent="globalSearch">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round">
            <circle cx="11" cy="11" r="6" />
            <path d="m16 16 4 4" />
          </svg>
          <input v-model="keyword" placeholder="搜索姓名或学号" aria-label="搜索学生" />
        </form>
        <span class="role-chip">{{ roleLabel }}</span>
        <span class="avatar" :title="`${roleLabel} · ${auth.user?.name || ''}`">{{ initial }}</span>
        <button class="pg-btn sm" type="button" @click="passwordDialogVisible = true">修改密码</button>
        <button class="pg-btn sm" type="button" @click="signOut">退出</button>
      </div>
    </header>

    <main class="body">
      <router-view />
    </main>

    <PasswordChangeDialog v-model="passwordDialogVisible" />
  </div>
</template>

<style scoped>
.shell {
  min-height: 100vh;
  background: var(--pg-bg);
}

.top {
  position: sticky;
  top: 0;
  z-index: 30;
  display: flex;
  align-items: center;
  gap: 20px;
  height: 64px;
  padding: 0 26px;
  background: #fff;
  border-bottom: 1px solid var(--pg-line);
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: none;
}

.logo {
  display: grid;
  grid-template-columns: repeat(2, 8px);
  grid-template-rows: repeat(2, 8px);
  gap: 2px;
  flex: none;
}

.logo i {
  display: block;
  background: var(--pg-indigo);
  border-radius: 1px;
}

.logo i:nth-child(2) {
  background: var(--pg-orange);
}

.logo i:nth-child(3) {
  background: var(--pg-green);
}

.logo i:nth-child(4) {
  background: var(--pg-violet);
}

.brand b {
  font-size: 14.5px;
  font-weight: 600;
  letter-spacing: 0.01em;
  white-space: nowrap;
}

.brand em {
  font-style: normal;
  font-size: 11px;
  color: var(--pg-muted);
  border-left: 1px solid var(--pg-line);
  padding-left: 9px;
  margin-left: 2px;
}

.nav {
  display: flex;
  gap: 2px;
  overflow-x: auto;
  min-width: 0;
  scrollbar-width: none;
}

.nav::-webkit-scrollbar {
  display: none;
}

.nav-item {
  display: inline-flex;
  align-items: center;
  height: 32px;
  padding: 0 12px;
  border-radius: 999px;
  font-size: 12.5px;
  color: var(--pg-ink2);
  white-space: nowrap;
}

.nav-item:hover {
  background: #f2f4f9;
}

.nav-item.on {
  background: var(--pg-ink);
  color: #fff;
}

.top-right {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 10px;
  flex: none;
}

.search {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 34px;
  padding: 0 12px;
  border: 1px solid var(--pg-line);
  border-radius: 999px;
  background: #f8fafc;
  color: var(--pg-muted);
}

.search svg {
  width: 16px;
  height: 16px;
  flex: none;
}

.search input {
  border: 0;
  background: none;
  outline: none;
  font: inherit;
  font-size: 12.5px;
  width: 160px;
  color: var(--pg-ink);
}

.search input::placeholder {
  color: #9aa5b5;
}

.role-chip {
  display: inline-flex;
  align-items: center;
  height: 24px;
  padding: 0 9px;
  border-radius: 999px;
  background: #f2f4f9;
  color: var(--pg-ink2);
  font-size: 11.5px;
  white-space: nowrap;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  font-size: 12px;
  background: #eef2ff;
  color: var(--pg-indigo);
  font-weight: 600;
  flex: none;
}

.body {
  padding: 22px 26px 96px;
  max-width: 1440px;
  width: 100%;
  margin: 0 auto;
}

@media (max-width: 820px) {
  .top {
    height: auto;
    padding: 10px 14px;
    flex-wrap: wrap;
    gap: 8px;
  }

  .nav {
    order: 3;
    width: 100%;
  }

  .search {
    display: none;
  }

  .body {
    padding: 16px 14px 80px;
  }
}
</style>
