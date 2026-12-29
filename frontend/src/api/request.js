import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'
import { useUserStore } from '../store/user'

// 统一 axios 实例：自动带 token、自动按 {code,msg,data} 解包
const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use((config) => {
  const { state } = useUserStore()
  if (state.token) {
    config.headers.Authorization = state.token
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    }
    if (res.code === 401) {
      const { clearLogin } = useUserStore()
      clearLogin()
      if (router.currentRoute.value.path !== '/login') {
        router.push({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
      }
    }
    ElMessage.error(res.msg || '请求失败')
    return Promise.reject(new Error(res.msg || '请求失败'))
  },
  (error) => {
    ElMessage.error('网络异常，请确认后端已启动（http://localhost:8081）')
    return Promise.reject(error)
  }
)

export default request
