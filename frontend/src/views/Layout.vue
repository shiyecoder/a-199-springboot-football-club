<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '72px' : '240px'" class="layout-aside">
      <div class="aside-header">
        <div class="club-badge">
          <el-icon :size="28" color="#22c55e"><Football /></el-icon>
        </div>
        <div v-show="!isCollapse" class="club-info">
          <span class="aside-title">足球俱乐部</span>
          <span class="aside-sub">管理控制台</span>
        </div>
      </div>
      <el-scrollbar>
        <el-menu
          :default-active="$route.path"
          :collapse="isCollapse"
          :collapse-transition="false"
          router
          background-color="#0f172a"
          text-color="#64748b"
          active-text-color="#22c55e"
        >
          <template v-for="menu in filteredMenus" :key="menu.id">
            <el-menu-item v-if="!menu.children || menu.children.length === 0" :index="menu.path">
              <el-icon><component :is="menu.icon || 'Document'" /></el-icon>
              <template #title>{{ menu.menuName }}</template>
            </el-menu-item>
            <el-sub-menu v-else :index="menu.path">
              <template #title>
                <el-icon><component :is="menu.icon || 'Folder'" /></el-icon>
                <span>{{ menu.menuName }}</span>
              </template>
              <el-menu-item v-for="child in menu.children" :key="child.id" :index="child.path">
                <el-icon><component :is="child.icon || 'Document'" /></el-icon>
                <template #title>{{ child.menuName }}</template>
              </el-menu-item>
            </el-sub-menu>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse" :size="20">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <div class="page-info">
            <span class="current-page">{{ $route.meta.title }}</span>
          </div>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userStore.avatar || ''" icon="UserFilled" />
              <span class="username">{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</span>
              <el-icon :size="12"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人信息
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const isCollapse = ref(false)

const filteredMenus = computed(() => {
  const menus = userStore.menuList || []
  return menus.map(menu => {
    if (menu.children) {
      return {
        ...menu,
        children: menu.children.filter(child => {
          if (child.path === '/system/menu') return false
          return child.visible !== 0
        })
      }
    }
    return menu
  }).filter(menu => menu.visible !== 0)
})

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
      .then(() => { userStore.logout(); router.push('/login') })
      .catch(() => {})
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
  background: #111827;
}

.layout-aside {
  background: #0f172a;
  transition: width 0.3s;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  border-right: 1px solid #1e293b;
}

.aside-header {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 0 16px;
  border-bottom: 1px solid #1e293b;
}

.club-badge {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: rgba(34, 197, 94, 0.1);
  border: 1px solid rgba(34, 197, 94, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.club-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.aside-title {
  font-size: 15px;
  font-weight: 700;
  color: #e2e8f0;
  white-space: nowrap;
}

.aside-sub {
  font-size: 11px;
  color: #475569;
  white-space: nowrap;
}

.layout-aside :deep(.el-menu) {
  border-right: none;
}

.layout-aside :deep(.el-scrollbar) {
  flex: 1;
  min-height: 0;
}

.layout-aside :deep(.el-menu-item) {
  margin: 2px 8px;
  border-radius: 6px;
}

.layout-aside :deep(.el-sub-menu .el-sub-menu__title) {
  margin: 2px 8px;
  border-radius: 6px;
}

.layout-aside :deep(.el-menu-item:hover),
.layout-aside :deep(.el-sub-menu__title:hover) {
  background-color: rgba(34, 197, 94, 0.06) !important;
  color: #e2e8f0 !important;
}

.layout-aside :deep(.el-menu-item.is-active) {
  background-color: rgba(34, 197, 94, 0.12) !important;
  color: #22c55e !important;
  font-weight: 600;
  position: relative;
}

.layout-aside :deep(.el-menu-item.is-active::before) {
  content: '';
  position: absolute;
  left: 0;
  top: 8px;
  bottom: 8px;
  width: 3px;
  background: #22c55e;
  border-radius: 0 2px 2px 0;
  box-shadow: 0 0 8px rgba(34, 197, 94, 0.4);
}

.layout-header {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  background: #1e293b;
  border-bottom: 1px solid #334155;
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  cursor: pointer;
  color: #64748b;
  transition: color 0.2s;
}

.collapse-btn:hover {
  color: #22c55e;
}

.current-page {
  font-size: 15px;
  font-weight: 600;
  color: #e2e8f0;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 10px;
  border-radius: 6px;
  transition: background 0.2s;
}

.user-info:hover {
  background: #334155;
}

.username {
  font-size: 13px;
  color: #94a3b8;
}

.layout-main {
  background: #111827;
  padding: 16px;
  overflow-y: auto;
}
</style>
