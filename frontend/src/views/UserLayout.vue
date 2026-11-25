<template>
  <div class="user-layout">
    <header class="user-header">
      <div class="header-inner">
        <div class="header-brand" @click="$router.push('/u/dashboard')">
          <el-icon :size="26" color="#22c55e"><Football /></el-icon>
          <span class="brand-text">足球俱乐部</span>
        </div>

        <nav class="header-nav">
          <router-link
            v-for="item in navItems"
            :key="item.path"
            :to="item.path"
            class="nav-item"
            :class="{ active: $route.path === item.path }"
          >
            <el-icon :size="16"><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
          </router-link>
        </nav>

        <div class="header-right">
          <div class="balance-display" @click="$router.push('/u/profile')">
            <el-icon><Wallet /></el-icon>
            <span>¥{{ balanceText }}</span>
          </div>
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userStore.avatar || ''" icon="UserFilled" />
              <span class="username">{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</span>
              <el-icon :size="12"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <main class="user-main">
      <div class="main-inner">
        <router-view />
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '../stores/user'
import request from '../utils/request'

const router = useRouter()
const userStore = useUserStore()
const balance = ref(0)

const navItems = [
  { path: '/u/dashboard', label: '首页', icon: 'House' },
  { path: '/u/training', label: '训练预约', icon: 'Timer' },
  { path: '/u/courses', label: '课程选修', icon: 'Reading' },
  { path: '/u/matches', label: '赛事日程', icon: 'Trophy' },
  { path: '/u/announcements', label: '公告', icon: 'Bell' },
  { path: '/u/shop', label: '俱乐部商城', icon: 'ShoppingBag' },
  { path: '/u/orders', label: '我的订单', icon: 'Tickets' },
  { path: '/u/my-activity', label: '我的报名', icon: 'List' },
  { path: '/u/membership', label: '会员中心', icon: 'Trophy' },
  { path: '/u/profile', label: '个人中心', icon: 'User' },
]

const balanceText = computed(() => Number(balance.value || 0).toFixed(2))

const loadBalance = async () => {
  if (userStore.userInfo?.id) {
    try {
      const res = await request.get(`/user/balance/${userStore.userInfo.id}`)
      balance.value = res.data
      userStore.setBalance(res.data)
    } catch (e) {}
  }
}

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/u/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
      .then(() => { userStore.logout(); router.push('/login') })
      .catch(() => {})
  }
}

onMounted(() => loadBalance())
</script>

<style scoped>
.user-layout {
  min-height: 100vh;
  background: #111827;
}

.user-header {
  background: #0f172a;
  border-bottom: 1px solid #1e293b;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-inner {
  max-width: 1400px;
  margin: 0 auto;
  height: 60px;
  display: flex;
  align-items: center;
  padding: 0 24px;
  gap: 32px;
}

.header-brand {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  flex-shrink: 0;
}

.brand-text {
  font-size: 18px;
  font-weight: 700;
  color: #e2e8f0;
  white-space: nowrap;
}

.header-nav {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
  overflow-x: auto;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 14px;
  border-radius: 6px;
  font-size: 13px;
  color: #64748b;
  text-decoration: none;
  white-space: nowrap;
  transition: all 0.2s;
}

.nav-item:hover {
  color: #e2e8f0;
  background: #1e293b;
}

.nav-item.active {
  color: #22c55e;
  background: rgba(34, 197, 94, 0.1);
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-shrink: 0;
}

.balance-display {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 14px;
  background: rgba(34, 197, 94, 0.1);
  border: 1px solid rgba(34, 197, 94, 0.2);
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  color: #22c55e;
  cursor: pointer;
  transition: all 0.25s;
}

.balance-display:hover {
  background: rgba(34, 197, 94, 0.15);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: background 0.2s;
}

.user-info:hover {
  background: #1e293b;
}

.username {
  font-size: 13px;
  color: #94a3b8;
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-main {
  padding: 20px 0;
  min-height: calc(100vh - 60px);
}

.main-inner {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}
</style>
