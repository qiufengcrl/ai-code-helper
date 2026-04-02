import { createRouter, createWebHistory } from 'vue-router'
import { getCurrentUser } from '../api/authApi.js'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../App.vue'),  // 主应用组件
    meta: { requiresAuth: true }  // 需要登录才能访问
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../components/AuthPage.vue'),  // 登录页组件
    meta: { requiresGuest: true }  // 只有未登录用户才能访问
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * 全局前置路由守卫
 * 实现登录管控和单点登录验证
 */
router.beforeEach(async (to, from, next) => {
  const token = localStorage.getItem('token')
  
  console.log('🔒 路由守卫 - 目标路径:', to.path, '是否有 Token:', !!token)
  
  // 1. 检查是否需要登录认证
  if (to.meta.requiresAuth) {
    if (!token) {
      console.warn('⚠️ 未登录，跳转到登录页')
      next('/login')
      return
    }
    
    // 2. 验证 Token 是否有效（调用后端接口）
    try {
      const result = await getCurrentUser()
      
      if (result.success && result.data) {
        console.log('✅ Token 验证成功，允许访问')
        next()
      } else {
        console.warn('⚠️ Token 验证失败，跳转到登录页')
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        next('/login')
      }
    } catch (error) {
      console.error('❌ Token 验证失败:', error.message)
      // 网络错误或其他错误，也清除登录状态
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      next('/login')
    }
  }
  // 3. 检查是否只允许访客访问（已登录用户访问 /login 会跳转到首页）
  else if (to.meta.requiresGuest) {
    if (token) {
      console.log('ℹ️ 已登录，无需再次登录，跳转到首页')
      next('/')
      return
    }
    next()
  }
  // 4. 其他情况直接放行
  else {
    next()
  }
})

/**
 * 全局后置路由守卫
 * 可以在这里添加埋点统计等功能
 */
router.afterEach((to, from) => {
  console.log('📊 路由变化:', from.path, '->', to.path)
})

export default router
