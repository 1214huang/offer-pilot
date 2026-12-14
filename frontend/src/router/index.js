import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Layout from '../views/Layout.vue'
import Match from '../views/Match.vue'
import Resume from '../views/Resume.vue'
import Apply from '../views/Apply.vue'
import Dashboard from '../views/Dashboard.vue'

// 路由表：/login 是登录页，其余页面都放在 Layout 里面
const router = createRouter({
  // BASE_URL 会跟着 Vite 的 base 走：本地是 /，GitHub Pages 是 /offer-pilot/
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/login', component: Login },
    {
      path: '/',
      component: Layout,
      redirect: '/match',
      children: [
        { path: 'match', component: Match },
        { path: 'resume', component: Resume },
        { path: 'apply', component: Apply },
        { path: 'dashboard', component: Dashboard }
      ]
    }
  ]
})

// 路由守卫：没 token 只能去登录页；已登录就别再回登录页
router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) return '/login'
  if (to.path === '/login' && token) return '/match'
  return true
})

export default router
