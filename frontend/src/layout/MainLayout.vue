<template>
  <div class="layout">
    <header class="header">
      <div class="header-inner">
        <router-link to="/" class="brand">校园二手集市</router-link>
        <nav class="nav">
          <router-link to="/" class="nav-link">首页</router-link>
          <router-link to="/publish" class="nav-link">发布闲置</router-link>
          <router-link v-if="isLogin" to="/my/items" class="nav-link">我的发布</router-link>
          <router-link v-if="isLogin" to="/my/orders" class="nav-link">我的订单</router-link>
          <router-link v-if="isAdmin" to="/admin" class="nav-link">管理后台</router-link>
        </nav>
        <div class="right">
          <el-dropdown v-if="isLogin" @command="onCommand">
            <span class="user-box">
              {{ state.user?.nickname }}
              <el-tag v-if="isAdmin" size="small" type="warning" effect="plain">管理员</el-tag>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>账号：{{ state.user?.username }}</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button v-else type="primary" size="small" @click="router.push('/login')">登录 / 注册</el-button>
        </div>
      </div>
    </header>

    <main class="main">
      <router-view />
    </main>

    <footer class="footer">软件工程实践三 · 校园二手交易平台（实训项目）</footer>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store/user'
import { logout as logoutApi } from '../api'

const router = useRouter()
const { state, isLogin, isAdmin, clearLogin } = useUserStore()

const onCommand = async (command) => {
  if (command !== 'logout') return
  try {
    await logoutApi()
  } catch (e) {
    // token 已失效时忽略后端返回，前端照常清理本地登录态
  }
  clearLogin()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  position: sticky;
  top: 0;
  z-index: 10;
  background: #fff;
  border-bottom: 1px solid var(--border);
}

.header-inner {
  max-width: 1140px;
  margin: 0 auto;
  padding: 0 16px;
  height: 60px;
  display: flex;
  align-items: center;
  gap: 24px;
}

.brand {
  font-size: 18px;
  font-weight: 700;
  color: var(--brand);
  white-space: nowrap;
}

.nav {
  display: flex;
  gap: 18px;
  flex: 1;
}

.nav-link {
  color: var(--text-sub);
  font-size: 14px;
  padding: 4px 0;
  border-bottom: 2px solid transparent;
}

.nav-link.router-link-exact-active {
  color: var(--brand);
  border-bottom-color: var(--brand);
}

.right {
  display: flex;
  align-items: center;
}

.user-box {
  cursor: pointer;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.main {
  flex: 1;
}

.footer {
  text-align: center;
  color: #9aa7bd;
  font-size: 12px;
  padding: 20px 0;
}
</style>
