/**
 * Vue Router 路由配置
 * 定义静态路由和导航守卫
 * 动态路由由 Pinia Store 根据后端菜单数据生成
 */
import { createRouter, createWebHistory } from 'vue-router'

// 静态路由配置
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/views/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      // 仪表盘（默认首页）
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '仪表盘', icon: 'Odometer' }
      },
      // 个人中心
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心' }
      }
    ]
  },
  // 404 兜底
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  routes
})

/** 标记是否已经初始化过动态路由 */
let dynamicRoutesAdded = false

/**
 * 全局前置导航守卫
 * 检查用户登录状态，未登录跳转登录页
 */
router.beforeEach(async (to, from, next) => {
  const token = localStorage.getItem('token')
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 外卖点餐系统管理后台` : '外卖点餐系统管理后台'

  if (to.path === '/login' || to.path === '/register') {
    // 登录和注册页无需验证
    next()
  } else if (!token) {
    // 未登录，跳转登录页
    next('/login')
  } else {
    // 已登录，需要确保动态路由已加载
    if (!dynamicRoutesAdded) {
      // 延迟导入 Pinia Store，避免循环依赖
      const { useUserStore } = await import('@/store/user')
      const userStore = useUserStore()
      if (userStore.menus.length > 0) {
        userStore.generateRoutes()
      }
      dynamicRoutesAdded = true
      next({ ...to, replace: true }) // 重新导航以匹配新增路由
    } else {
      next()
    }
  }
})

/**
 * 重置动态路由标记（在退出登录时调用）
 */
export function resetDynamicRoutes() {
  dynamicRoutesAdded = false
}

export default router
