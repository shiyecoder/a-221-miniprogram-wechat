/**
 * 用户状态管理（Pinia Store）
 * 管理用户登录状态、token、用户信息、菜单和头像
 */
import { defineStore } from 'pinia'
import { login as loginApi, getUserInfo, getUserMenus } from '@/api/auth'
import { getShopInfo } from '@/api/merchant'
import router, { resetDynamicRoutes } from '@/router'

/**
 * 组件路径映射表
 * 将后端返回的 component 字符串映射为实际的组件导入
 */
const componentMap = {
  'dashboard/index': () => import('@/views/dashboard/index.vue'),
  'merchant/list': () => import('@/views/merchant/list.vue'),
  'merchant/shop': () => import('@/views/merchant/shop.vue'),
  'food/category': () => import('@/views/food/category.vue'),
  'food/list': () => import('@/views/food/list.vue'),
  'order/list': () => import('@/views/order/list.vue'),
  'user/list': () => import('@/views/user/list.vue'),
  'review/list': () => import('@/views/review/list.vue'),
  'marketing/coupon': () => import('@/views/marketing/coupon.vue'),
  'marketing/banner': () => import('@/views/marketing/banner.vue'),
  'notice/list': () => import('@/views/notice/list.vue'),
  'system/menu': () => import('@/views/system/menu.vue'),
  'system/role': () => import('@/views/system/role.vue'),
  'profile/index': () => import('@/views/profile/index.vue')
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}'),
    menus: JSON.parse(localStorage.getItem('menus') || '[]'),
    avatar: localStorage.getItem('avatar') || '',
    merchantId: localStorage.getItem('merchantId') ? Number(localStorage.getItem('merchantId')) : null,
    routesGenerated: false
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    username: (state) => state.userInfo.username || '',
    nickname: (state) => state.userInfo.nickname || state.userInfo.username || '',
    isAdmin: (state) => state.userInfo?.roleId === 1,
    isMerchant: (state) => state.userInfo?.roleId === 2
  },

  actions: {
    /**
     * 用户登录
     * @param {Object} loginForm - 包含 username 和 password
     */
    async login(loginForm) {
      const res = await loginApi(loginForm)
      const { token, userInfo, menus } = res.data
      // 保存 token 和用户信息到状态和本地存储
      this.token = token
      this.userInfo = userInfo
      this.menus = menus || []
      this.avatar = userInfo.avatar || ''
      localStorage.setItem('token', token)
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
      localStorage.setItem('menus', JSON.stringify(menus || []))
      localStorage.setItem('avatar', userInfo.avatar || '')
      // 商家角色：获取关联的 merchantId
      if (userInfo.roleId === 2) {
        try {
          const shopRes = await getShopInfo()
          this.merchantId = shopRes.data?.id || null
          if (this.merchantId) {
            localStorage.setItem('merchantId', String(this.merchantId))
          }
        } catch { /* 未关联商家时忽略 */ }
      }
      // 生成动态路由
      this.generateRoutes()
    },

    /**
     * 根据菜单数据动态生成路由
     * 将后端返回的菜单树转换为 Vue Router 路由配置
     */
    generateRoutes() {
      if (this.routesGenerated) return
      const routes = []
      // 递归解析菜单树
      const parseMenus = (menuList) => {
        menuList.forEach((menu) => {
          if (menu.component && componentMap[menu.component]) {
            routes.push({
              path: menu.path,
              name: menu.path,
              component: componentMap[menu.component],
              meta: { title: menu.name, icon: menu.icon }
            })
          }
          if (menu.children && menu.children.length > 0) {
            parseMenus(menu.children)
          }
        })
      }
      parseMenus(this.menus)
      // 将解析出的路由添加到 Layout 路由下
      routes.forEach((route) => {
        router.addRoute('Layout', route)
      })
      this.routesGenerated = true
    },

    /**
     * 更新头像
     * @param {string} avatarUrl - 新的头像地址
     */
    setAvatar(avatarUrl) {
      this.avatar = avatarUrl
      this.userInfo.avatar = avatarUrl
      localStorage.setItem('avatar', avatarUrl)
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
    },

    /**
     * 更新用户信息
     * @param {Object} info - 新的用户信息
     */
    setUserInfo(info) {
      this.userInfo = { ...this.userInfo, ...info }
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
    },

    /**
     * 退出登录
     * 清除所有状态和本地存储，跳转到登录页
     */
    logout() {
      this.token = ''
      this.userInfo = {}
      this.menus = []
      this.avatar = ''
      this.merchantId = null
      this.routesGenerated = false
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('menus')
      localStorage.removeItem('avatar')
      localStorage.removeItem('merchantId')
      resetDynamicRoutes() // 重置动态路由标记
      router.push('/login')
    }
  }
})
