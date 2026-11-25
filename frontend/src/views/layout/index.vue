<template>
  <!-- 主布局组件：左侧菜单 + 顶部导航 + 内容区域 -->
  <el-container class="layout-container">
    <!-- 左侧侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '210px'" class="layout-aside">
      <!-- 系统 Logo 和标题 -->
      <div class="aside-header">
        <el-icon :size="28" color="#1890ff"><Dish /></el-icon>
        <span v-show="!isCollapse" class="aside-title">外卖点餐系统</span>
      </div>

      <!-- 导航菜单 -->
      <el-scrollbar>
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :collapse-transition="false"
          unique-opened
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#1890ff"
          @select="handleMenuSelect"
        >
          <!-- 固定首页菜单项 -->
          <el-menu-item index="/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <template #title>首页</template>
          </el-menu-item>
          <!-- 递归渲染菜单项 -->
          <template v-for="menu in mergedMenus" :key="menu.id">
            <!-- 有多个子菜单的项，展开为 sub-menu -->
            <el-sub-menu v-if="menu.children && menu.children.length > 1" :index="menu.path || String(menu.id)">
              <template #title>
                <el-icon><component :is="menu.icon || 'Menu'" /></el-icon>
                <span>{{ menu.name }}</span>
              </template>
              <el-menu-item
                v-for="child in menu.children"
                :key="child.id"
                :index="child.path"
              >
                <el-icon><component :is="child.icon || 'Document'" /></el-icon>
                <span>{{ child.name }}</span>
              </el-menu-item>
            </el-sub-menu>

            <!-- 无子菜单或只有一个子菜单的项，扁平化为一级菜单 -->
            <el-menu-item v-else :index="menu.flatPath || menu.path">
              <el-icon><component :is="menu.icon || 'Document'" /></el-icon>
              <span>{{ menu.flatName || menu.name }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <!-- 右侧主区域 -->
    <el-container>
      <!-- 顶部导航栏 -->
      <el-header class="layout-header">
        <div class="header-left">
          <!-- 折叠/展开按钮 -->
          <el-icon class="collapse-btn" @click="toggleCollapse" :size="20">
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
          <!-- 面包屑导航 -->
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentRoute.meta.title && currentRoute.meta.title !== '仪表盘'">
              {{ currentRoute.meta.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <!-- 用户头像和信息下拉菜单 -->
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="avatarUrl" class="user-avatar">
                <el-icon :size="18"><UserFilled /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.nickname }}</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区域 -->
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox } from 'element-plus'
import {
  Dish, Expand, Fold, UserFilled, ArrowDown,
  User, SwitchButton, HomeFilled
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 侧边栏折叠状态
const isCollapse = ref(false)

// 当前激活的菜单（与路由同步）
const activeMenu = computed(() => route.path)

// 当前路由信息（用于面包屑）
const currentRoute = computed(() => route)

// 用户头像地址，从 store 获取以保持同步
const avatarUrl = computed(() => {
  if (userStore.avatar) {
    // 如果是相对路径，拼接后端地址
    if (userStore.avatar.startsWith('http')) {
      return userStore.avatar
    }
    return `http://localhost:8082${userStore.avatar}`
  }
  return ''
})

const hiddenMenuIds = new Set([19])
const hiddenPaths = new Set(['/dashboard', 'dashboard'])

const merchantHiddenPaths = new Set([
  '/merchant', '/merchant/list',
  '/user', '/user/list',
  '/system', '/system/role', '/system/menu',
  '/banner', '/marketing/banner'
])

/**
 * 合并规则：将多个只有单子项的父级按分组合并为一个 sub-menu
 * 例如：用户管理(用户列表) + 评价管理(评价列表) → "运营管理" 下两个子项
 */
const mergeGroups = [
  {
    groupName: '运营管理',
    groupIcon: 'DataAnalysis',
    parentPaths: new Set(['/order', '/user', '/review'])
  },
  {
    groupName: '营销推广',
    groupIcon: 'Promotion',
    parentPaths: new Set(['/marketing', '/notice'])
  }
]

const mergedMenus = computed(() => {
  if (!userStore.menus) return []

  const isMerchant = userStore.isMerchant
  const isHidden = (path) => {
    if (hiddenPaths.has(path)) return true
    if (isMerchant && merchantHiddenPaths.has(path)) return true
    return false
  }

  const filtered = userStore.menus
    .filter((menu) => !hiddenMenuIds.has(menu.id) && !isHidden(menu.path))
    .map((menu) => {
      const visibleChildren = (menu.children || [])
        .filter((c) => !hiddenMenuIds.has(c.id) && !isHidden(c.path))
      return { ...menu, children: visibleChildren }
    })
    .filter((menu) => menu.children.length > 0 || menu.component)

  const groupBuckets = mergeGroups.map(() => [])
  const result = []

  for (const menu of filtered) {
    let grouped = false
    for (let gi = 0; gi < mergeGroups.length; gi++) {
      if (mergeGroups[gi].parentPaths.has(menu.path)) {
        if (menu.children.length === 1) {
          groupBuckets[gi].push({
            id: menu.children[0].id,
            path: menu.children[0].path,
            name: menu.name,
            icon: menu.icon || menu.children[0].icon
          })
        } else if (menu.children.length > 1) {
          menu.children.forEach((c) => {
            groupBuckets[gi].push({ id: c.id, path: c.path, name: c.name, icon: c.icon })
          })
        } else {
          groupBuckets[gi].push({ id: menu.id, path: menu.path, name: menu.name, icon: menu.icon })
        }
        grouped = true
        break
      }
    }
    if (!grouped) {
      if (menu.children.length === 1) {
        result.push({
          ...menu,
          children: [],
          flatPath: menu.children[0].path,
          flatName: menu.children[0].name,
          icon: menu.icon || menu.children[0].icon
        })
      } else {
        result.push(menu)
      }
    }
  }

  for (let gi = 0; gi < mergeGroups.length; gi++) {
    if (groupBuckets[gi].length > 0) {
      result.push({
        id: `group-${gi}`,
        name: mergeGroups[gi].groupName,
        icon: mergeGroups[gi].groupIcon,
        path: '',
        children: groupBuckets[gi]
      })
    }
  }

  return result
})

/** 手动处理菜单选择导航 */
function handleMenuSelect(index) {
  if (index && index !== route.path) {
    router.push(index)
  }
}

/** 切换侧边栏折叠状态 */
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

/**
 * 处理下拉菜单命令
 * @param {string} command - 命令标识
 */
const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        userStore.logout()
      }).catch(() => {})
      break
  }
}
</script>

<style scoped>
/* 整体布局容器 */
.layout-container {
  height: 100vh;
  width: 100%;
}

/* 左侧侧边栏 */
.layout-aside {
  background-color: #304156;
  transition: width 0.3s;
  overflow: hidden;
}

/* 侧边栏头部 Logo */
.aside-header {
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  background-color: #263445;
  color: #ffffff;
  white-space: nowrap;
  overflow: hidden;
}

.aside-title {
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
}

/* 菜单样式覆盖 */
.layout-aside :deep(.el-menu) {
  border-right: none;
}

.layout-aside :deep(.el-menu-item.is-active) {
  background-color: #1890ff !important;
  color: #ffffff !important;
}

.layout-aside :deep(.el-menu-item:hover) {
  background-color: #263445 !important;
}

.layout-aside :deep(.el-sub-menu__title:hover) {
  background-color: #263445 !important;
}

/* 顶部导航栏 */
.layout-header {
  height: 50px;
  background: #ffffff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

/* 折叠按钮 */
.collapse-btn {
  cursor: pointer;
  color: #606266;
  transition: color 0.2s;
}

.collapse-btn:hover {
  color: #1890ff;
}

/* 右侧用户信息 */
.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 8px;
}

.user-avatar {
  background: #1890ff;
}

.username {
  font-size: 14px;
  color: #303133;
}

.dropdown-icon {
  font-size: 12px;
  color: #909399;
}

/* 主内容区域 */
.layout-main {
  background-color: #f0f2f5;
  padding: 16px;
  overflow-y: auto;
}

</style>
