<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { homeForRole } from '../auth/roles'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()

const formRef = ref()
const loading = ref(false)
const errorMessage = ref('')
const isDev = import.meta.env.DEV
const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const TONES = ['indigo', 'orange', 'green', 'violet', 'teal']
const courseCells = ['CS101', 'CS102', 'CS103', 'CS104', 'CS105']

const decoCells = courseCells.map((code, index) => ({ code, tone: TONES[index % TONES.length], blank: false }))
for (let i = decoCells.length; i < 12; i += 1) {
  decoCells.push({ code: i % 3 === 0 ? '空闲' : '', tone: '', blank: true })
}

const demoAccounts = [
  { label: '管理员', username: 'admin' },
  { label: '教师', username: 'teacher01' },
  { label: '学生', username: 'student01' }
]

function fillDemo(account) {
  form.username = account.username
  form.password = '123456'
  errorMessage.value = ''
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }

  loading.value = true
  errorMessage.value = ''
  try {
    const user = await auth.login(form.username.trim(), form.password)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
    await router.replace(redirect || homeForRole(user.role))
  } catch (error) {
    errorMessage.value = error.response?.data?.message || '登录失败，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login">
    <section class="left">
      <div class="brand">
        <span class="logo"><i></i><i></i><i></i><i></i></span>
        学生管理系统 · 教务台
      </div>

      <h1>一张课表，<br />装下整个学期。</h1>
      <p class="lead">管理员排课、教师录分、学生选课，在同一条时间线上完成。容量、成绩与账号状态一眼可见。</p>

      <div class="facts">
        <div><span>统一入口</span><em>管理员 / 教师 / 学生</em></div>
        <div><span>角色分流</span><em>登录后自动进入工作区</em></div>
        <div><span>实时数据</span><em>容量与成绩即时更新</em></div>
      </div>

      <div class="deco" aria-hidden="true">
        <span
          v-for="(cell, index) in decoCells"
          :key="index"
          class="deco-cell"
          :class="cell.blank ? 'blank' : `tone-${cell.tone}`"
        >
          {{ cell.code }}
        </span>
      </div>
    </section>

    <section class="right">
      <el-form ref="formRef" :model="form" :rules="rules" class="form" @submit.prevent>
        <h2>登录教务台</h2>
        <p class="muted">按账号自动进入对应角色的工作区。</p>

        <el-alert
          v-if="errorMessage"
          :title="errorMessage"
          type="error"
          show-icon
          :closable="false"
          class="form-error"
        />

        <div class="field">
          <span>用户名</span>
          <el-form-item prop="username">
            <el-input v-model="form.username" autocomplete="username" placeholder="请输入用户名" />
          </el-form-item>
        </div>

        <div class="field">
          <span>密码</span>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              show-password
              autocomplete="current-password"
              placeholder="请输入密码"
              @keyup.enter="submit"
            />
          </el-form-item>
        </div>

        <el-button type="primary" class="submit" :loading="loading" @click="submit">进入系统</el-button>

        <template v-if="isDev">
          <p class="hint">开发环境演示账号：admin / teacher01 / student01，密码均为 123456</p>
          <div class="quick">
            <span>快速填充</span>
            <div class="seg">
              <button
                v-for="account in demoAccounts"
                :key="account.username"
                type="button"
                @click="fillDemo(account)"
              >
                {{ account.label }}
              </button>
            </div>
          </div>
        </template>
      </el-form>
    </section>
  </div>
</template>

<style scoped>
.login {
  display: grid;
  grid-template-columns: 1.08fr 0.92fr;
  min-height: 100vh;
  background: var(--pg-bg);
}

.left {
  position: relative;
  padding: 42px clamp(30px, 5vw, 70px) 38px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border-right: 1px solid var(--pg-line);
  background: var(--pg-bg);
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12.5px;
  color: var(--pg-ink2);
  letter-spacing: 0.04em;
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

.left h1 {
  margin: 44px 0 0;
  font-size: clamp(34px, 4.2vw, 54px);
  line-height: 1.16;
  font-weight: 700;
  letter-spacing: -0.015em;
  max-width: 12em;
}

.lead {
  margin: 18px 0 0;
  max-width: 30em;
  color: var(--pg-ink2);
  font-size: 14px;
}

.facts {
  display: flex;
  gap: 26px;
  margin-top: 24px;
  flex-wrap: wrap;
}

.facts span {
  display: block;
  font-size: 11px;
  color: var(--pg-muted);
}

.facts em {
  display: block;
  margin-top: 4px;
  font-style: normal;
  font-size: 12.5px;
  color: var(--pg-ink);
}

.deco {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
  margin-top: auto;
  padding-top: 40px;
}

.deco-cell {
  height: 52px;
  border-radius: 3px;
  display: flex;
  align-items: flex-end;
  padding: 6px 8px;
  font: 10px var(--pg-mono);
  color: #fff;
  background: var(--tone, var(--pg-indigo));
  opacity: 0.92;
  letter-spacing: 0.03em;
}

.deco-cell.blank {
  background: transparent;
  border: 1px dashed var(--pg-line2);
  color: var(--pg-muted);
  opacity: 1;
}

.right {
  display: grid;
  place-items: center;
  padding: 40px;
  background: var(--pg-surface);
}

.form {
  width: min(360px, 100%);
  display: flex;
  flex-direction: column;
}

.form h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  letter-spacing: -0.01em;
}

.muted {
  margin: 6px 0 20px;
  font-size: 12.5px;
  color: var(--pg-muted);
}

.form-error {
  margin-bottom: 14px;
}

.field {
  margin-bottom: 4px;
}

.field > span {
  display: block;
  font-size: 12px;
  color: var(--pg-ink2);
  margin-bottom: 6px;
}

.field :deep(.el-form-item) {
  margin-bottom: 14px;
}

.field :deep(.el-input) {
  --el-input-height: 44px;
}

.field :deep(.el-input__wrapper) {
  padding: 0 12px;
}

.submit {
  width: 100%;
  height: 44px;
  font-size: 14px;
  margin-top: 4px;
}

.hint {
  margin: 14px 0 0;
  font-size: 11.5px;
  color: var(--pg-muted);
}

.quick {
  border-top: 1px solid var(--pg-line);
  padding-top: 13px;
  margin-top: 10px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.quick > span {
  font-size: 11.5px;
  color: var(--pg-muted);
}

.seg {
  display: flex;
  border: 1px solid var(--pg-line);
  border-radius: 3px;
  overflow: hidden;
}

.seg button {
  flex: 1;
  height: 32px;
  font: inherit;
  font-size: 12px;
  color: var(--pg-ink2);
  background: #fff;
  border: 0;
  border-left: 1px solid var(--pg-line);
  cursor: pointer;
}

.seg button:first-child {
  border-left: 0;
}

.seg button:hover {
  background: #f7f9fc;
}

@media (max-width: 1120px) {
  .login {
    grid-template-columns: 1fr;
  }

  .left {
    border-right: 0;
    border-bottom: 1px solid var(--pg-line);
    padding-bottom: 30px;
  }

  .deco {
    padding-top: 26px;
  }

  .right {
    padding: 34px 24px 44px;
  }
}
</style>
