import { createRouter, createWebHistory } from 'vue-router'
import MainLayout from '../layout/MainLayout.vue'
import { useUserStore } from '../store/user'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    component: MainLayout,
    children: [
      { path: '', name: 'home', component: () => import('../views/Home.vue') },
      { path: 'item/:id', name: 'itemDetail', component: () => import('../views/ItemDetail.vue') },
      { path: 'publish', name: 'publish', component: () => import('../views/ItemEdit.vue'), meta: { auth: true } },
      { path: 'item/:id/edit', name: 'itemEdit', component: () => import('../views/ItemEdit.vue'), meta: { auth: true } },
      { path: 'my/items', name: 'myItems', component: () => import('../views/MyItems.vue'), meta: { auth: true } },
      { path: 'my/orders', name: 'myOrders', component: () => import('../views/MyOrders.vue'), meta: { auth: true } },
      { path: 'admin', name: 'admin', component: () => import('../views/Admin.vue'), meta: { auth: true, admin: true } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：需要登录的页面未登录就跳登录页；管理端还要求 ADMIN 角色
router.beforeEach((to) => {
  const { isLogin, isAdmin } = useUserStore()
  if (to.meta.auth && !isLogin.value) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.admin && !isAdmin.value) {
    return { path: '/' }
  }
  return true
})

export default router
