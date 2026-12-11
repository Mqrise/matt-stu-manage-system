import axios from 'axios'
import { clearToken, getToken } from '../auth/session'

const http = axios.create({
  baseURL: '/api',
  timeout: 10000
})

http.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => response,
  (error) => {
    const isLoginRequest = error.config?.url?.endsWith('/auth/login')
    // 凭证过期或被判定无效时清空本地会话，回到登录页重新登录
    if (error.response?.status === 401 && !isLoginRequest) {
      clearToken()
      if (window.location.pathname !== '/login') {
        const current = window.location.pathname + window.location.search
        window.location.replace(`/login?redirect=${encodeURIComponent(current)}`)
      }
    }
    return Promise.reject(error)
  }
)

export default http
