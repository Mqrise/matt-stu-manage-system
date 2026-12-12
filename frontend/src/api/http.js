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
    const url = error.config?.url || ''
    // 登录与注销由页面自行处理失败，避免与退出流程互相跳转
    const isAuthLifecycleRequest = url.endsWith('/auth/login') || url.endsWith('/auth/logout')
    // 凭证过期或被判定无效时清空本地会话，回到登录页重新登录
    if (error.response?.status === 401 && !isAuthLifecycleRequest) {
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
