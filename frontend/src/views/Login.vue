<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-head">
        <h2>校园二手交易平台</h2>
        <p class="text-sub">毕业季闲置流转，比微信群更方便</p>
      </div>

      <el-tabs v-model="activeTab" stretch>
        <el-tab-pane label="登录" name="login">
          <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" label-position="top" @submit.prevent>
            <el-form-item label="账号" prop="username">
              <el-input v-model="loginForm.username" placeholder="请输入账号" clearable />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" show-password @keyup.enter="onLogin" />
            </el-form-item>
            <el-button type="primary" class="submit-btn" :loading="loading" @click="onLogin">登录</el-button>
            <p class="text-sub tip">测试账号：admin / 123456（管理员）、lixiaoming / 123456（普通用户）</p>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="注册" name="register">
          <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" label-position="top" @submit.prevent>
            <el-form-item label="账号" prop="username">
              <el-input v-model="registerForm.username" placeholder="4-20 位字母、数字或下划线" clearable />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input v-model="registerForm.password" type="password" placeholder="6-20 位" show-password />
            </el-form-item>
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="registerForm.nickname" placeholder="交易时展示的昵称" clearable />
            </el-form-item>
            <el-form-item label="学号" prop="studentNo">
              <el-input v-model="registerForm.studentNo" placeholder="选填" clearable />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="registerForm.phone" placeholder="选填，11 位手机号" clearable />
            </el-form-item>
            <el-form-item label="院系" prop="college">
              <el-input v-model="registerForm.college" placeholder="选填" clearable />
            </el-form-item>
            <el-button type="primary" class="submit-btn" :loading="loading" @click="onRegister">注册并登录</el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, register } from '../api'
import { useUserStore } from '../store/user'

const route = useRoute()
const router = useRouter()
const { setLogin } = useUserStore()

const activeTab = ref('login')
const loading = ref(false)
const loginFormRef = ref()
const registerFormRef = ref()

const loginForm = reactive({ username: '', password: '' })
const registerForm = reactive({ username: '', password: '', nickname: '', studentNo: '', phone: '', college: '' })

const loginRules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const registerRules = {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]{4,20}$/, message: '4-20 位字母、数字或下划线', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为 6-20 位', trigger: 'blur' }
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ pattern: /^$|^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }]
}

const goAfterLogin = () => {
  const redirect = route.query.redirect
  router.push(typeof redirect === 'string' ? redirect : '/')
}

const onLogin = async () => {
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const data = await login(loginForm)
    setLogin(data)
    ElMessage.success(`欢迎回来，${data.user.nickname}`)
    goAfterLogin()
  } finally {
    loading.value = false
  }
}

const onRegister = async () => {
  const valid = await registerFormRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await register(registerForm)
    const data = await login({ username: registerForm.username, password: registerForm.password })
    setLogin(data)
    ElMessage.success('注册成功，已自动登录')
    goAfterLogin()
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #e8eefc 0%, #f7f9ff 60%, #eef4ff 100%);
  padding: 24px;
}

.login-card {
  width: 420px;
  background: #fff;
  border-radius: 16px;
  padding: 28px 32px 32px;
  box-shadow: 0 18px 48px rgba(47, 111, 237, 0.12);
}

.login-head {
  text-align: center;
  margin-bottom: 8px;
}

.login-head h2 {
  margin: 0 0 6px;
  font-size: 22px;
  color: var(--brand);
}

.submit-btn {
  width: 100%;
  margin-top: 6px;
}

.tip {
  margin: 12px 0 0;
  line-height: 1.6;
}
</style>
