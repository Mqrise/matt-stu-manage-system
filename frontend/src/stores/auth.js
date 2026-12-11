import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import http from '../api/http'
import { clearToken, getToken, saveToken } from '../auth/session'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(getToken())
  const user = ref(null)

  const isAuthenticated = computed(() => Boolean(token.value))

  async function login(username, password) {
    const { data } = await http.post('/auth/login', { username, password })
    token.value = data.token
    saveToken(data.token)
    return loadCurrentUser()
  }

  async function loadCurrentUser() {
    const { data } = await http.get('/me')
    user.value = data
    return data
  }

  function signOut() {
    token.value = ''
    user.value = null
    clearToken()
  }

  return { token, user, isAuthenticated, login, loadCurrentUser, signOut }
})
