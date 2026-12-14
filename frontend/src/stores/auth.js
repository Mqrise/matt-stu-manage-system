import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import http from '../api/http'
import { clearToken, getToken, saveToken } from '../auth/session'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(getToken())
  const user = ref(null)

  const isAuthenticated = computed(() => Boolean(token.value))

  async function login(username, password, role) {
    const { data } = await http.post('/auth/login', { username, password, role })
    token.value = data.token
    saveToken(data.token)
    return loadCurrentUser()
  }

  async function loadCurrentUser() {
    const { data } = await http.get('/me')
    user.value = data
    return data
  }

  async function signOut() {
    try {
      await http.post('/auth/logout')
    } catch {
      // 注销接口失败（凭证已失效或网络异常）也要清空本地会话，不阻塞退出
    } finally {
      token.value = ''
      user.value = null
      clearToken()
    }
  }

  return { token, user, isAuthenticated, login, loadCurrentUser, signOut }
})
