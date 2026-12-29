import { reactive, computed } from 'vue'

const TOKEN_KEY = 'ct_token'
const USER_KEY = 'ct_user'

// 轻量全局登录态：token 存 localStorage，刷新页面后仍保持登录
const state = reactive({
  token: localStorage.getItem(TOKEN_KEY) || '',
  user: JSON.parse(localStorage.getItem(USER_KEY) || 'null')
})

export function useUserStore() {
  const setLogin = (data) => {
    state.token = data.token
    state.user = data.user
    localStorage.setItem(TOKEN_KEY, data.token)
    localStorage.setItem(USER_KEY, JSON.stringify(data.user))
  }

  const setUser = (user) => {
    state.user = user
    localStorage.setItem(USER_KEY, JSON.stringify(user))
  }

  const clearLogin = () => {
    state.token = ''
    state.user = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }

  return {
    state,
    setLogin,
    setUser,
    clearLogin,
    isLogin: computed(() => !!state.token),
    isAdmin: computed(() => state.user?.role === 'ADMIN')
  }
}
