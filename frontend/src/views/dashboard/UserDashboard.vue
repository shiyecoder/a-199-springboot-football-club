<template>
  <div class="user-dashboard">
    <!-- 公告栏 -->
    <div class="notice-bar" v-if="announcements.length > 0">
      <div class="notice-icon">
        <el-icon :size="20" color="#e6a23c"><Bell /></el-icon>
        <span class="notice-label">公告</span>
      </div>
      <div class="notice-scroll">
        <el-carousel height="36px" direction="vertical" :autoplay="true" :interval="4000" indicator-position="none" :pause-on-hover="true">
          <el-carousel-item v-for="ann in announcements" :key="ann.id">
            <div class="notice-item" @click="$router.push('/u/announcements')">
              <el-tag :type="ann.type === 'match' ? 'danger' : ann.type === 'notice' ? 'warning' : 'success'" size="small" style="margin-right: 8px;">
                {{ ann.type === 'match' ? '赛事' : ann.type === 'notice' ? '通知' : '新闻' }}
              </el-tag>
              <span class="notice-text">{{ ann.title }}</span>
              <span class="notice-time">{{ formatDay(ann.createTime) }}</span>
            </div>
          </el-carousel-item>
        </el-carousel>
      </div>
      <div class="notice-more" @click="$router.push('/u/announcements')">
        更多 <el-icon><ArrowRight /></el-icon>
      </div>
    </div>

    <!-- 欢迎区 -->
    <div class="welcome-section">
      <div class="welcome-left">
        <h2 class="welcome-title">{{ greetingText }}，{{ dashData.realName || userInfo.username }}</h2>
        <p class="welcome-desc">欢迎回到足球俱乐部，祝你今天心情愉快！</p>
        <div class="quick-stats">
          <div class="quick-stat-item">
            <span class="qs-value">{{ dashData.myOrderCount || 0 }}</span>
            <span class="qs-label">我的订单</span>
          </div>
          <div class="quick-stat-item">
            <span class="qs-value">{{ dashData.myTrainingCount || 0 }}</span>
            <span class="qs-label">训练报名</span>
          </div>
          <div class="quick-stat-item">
            <el-tag :type="dashData.isMember === 1 ? 'success' : 'info'" size="large">
              {{ dashData.isMember === 1 ? '尊享会员' : '普通用户' }}
            </el-tag>
            <span class="qs-label">会员状态</span>
          </div>
        </div>
      </div>
      <div class="welcome-right">
        <div class="balance-card-mini">
          <div class="bcm-label">账户余额</div>
          <div class="bcm-amount">&yen;{{ Number(dashData.balance || 0).toFixed(2) }}</div>
          <el-button type="warning" size="small" round @click="$router.push('/u/profile')">充值</el-button>
        </div>
      </div>
    </div>

    <!-- 快捷入口 -->
    <div class="shortcut-section">
      <div class="shortcut-item" v-for="item in shortcuts" :key="item.path" @click="$router.push(item.path)">
        <div class="sc-icon" :style="{ background: item.bg }">
          <el-icon :size="24"><component :is="item.icon" /></el-icon>
        </div>
        <el-badge :is-dot="item.dot" class="sc-badge">
          <span class="sc-label">{{ item.label }}</span>
        </el-badge>
      </div>
    </div>

    <div class="content-row">
      <!-- 最近训练 -->
      <div class="content-card">
        <div class="card-header">
          <span>近期可报名训练</span>
          <el-button type="primary" link @click="$router.push('/u/training')">查看全部</el-button>
        </div>
        <div class="training-list" v-loading="loadingTraining">
          <div v-if="trainings.length === 0" class="empty-tip">暂无可报名训练</div>
          <div v-for="t in trainings" :key="t.id" class="training-item">
            <div class="ti-left">
              <div class="ti-date">
                <span class="ti-day">{{ t.trainingDate?.substring(8, 10) }}</span>
                <span class="ti-month">{{ t.trainingDate?.substring(5, 7) }}月</span>
              </div>
            </div>
            <div class="ti-info">
              <div class="ti-title">{{ t.title }}</div>
              <div class="ti-meta">
                <span><el-icon><Clock /></el-icon>{{ t.startTime }}-{{ t.endTime }}</span>
                <span><el-icon><Location /></el-icon>{{ t.location }}</span>
                <span><el-icon><User /></el-icon>{{ t.coachName }}</span>
              </div>
            </div>
            <div class="ti-right">
              <el-tag :type="t.currentPlayers >= t.maxPlayers ? 'info' : 'success'" size="small">
                {{ t.currentPlayers }}/{{ t.maxPlayers }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>

      <!-- 最新公告 -->
      <div class="content-card">
        <div class="card-header">
          <span>最新公告</span>
          <el-button type="primary" link @click="$router.push('/u/announcements')">查看全部</el-button>
        </div>
        <div class="ann-list" v-loading="loadingAnn">
          <div v-if="announcements.length === 0" class="empty-tip">暂无公告</div>
          <div v-for="ann in announcements" :key="ann.id" class="ann-item" @click="$router.push('/u/announcements')">
            <div class="ann-type">
              <el-tag :type="ann.type === 'match' ? 'danger' : ann.type === 'notice' ? 'primary' : 'success'" size="small">
                {{ ann.type === 'match' ? '赛事' : ann.type === 'notice' ? '通知' : '新闻' }}
              </el-tag>
            </div>
            <div class="ann-title">{{ ann.title }}</div>
            <div class="ann-time">{{ formatDay(ann.createTime) }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 最近订单 -->
    <div class="content-card full-width">
      <div class="card-header">
        <span>最近订单</span>
        <el-button type="primary" link @click="$router.push('/u/orders')">查看全部</el-button>
      </div>
      <el-table :data="orders" stripe v-loading="loadingOrders" size="small">
        <el-table-column prop="orderNo" label="订单编号" show-overflow-tooltip />
        <el-table-column label="金额">
          <template #default="{ row }">&yen;{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时间">
          <template #default="{ row }">{{ formatDay(row.createTime) }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import request from '../../utils/request'
import { formatDate, formatDay } from '../../utils/format'

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const dashData = ref({})
const trainings = ref([])
const announcements = ref([])
const orders = ref([])
const loadingTraining = ref(false)
const loadingAnn = ref(false)
const loadingOrders = ref(false)
const hasUpcomingTraining = ref(false)

const greetingText = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 12) return '上午好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const shortcuts = [
  { path: '/u/training', label: '训练预约', icon: 'Timer', bg: 'linear-gradient(135deg, #1a4a6e, #2980b9)', get dot() { return hasUpcomingTraining.value } },
  { path: '/u/shop', label: '俱乐部商城', icon: 'ShoppingBag', bg: 'linear-gradient(135deg, #2d6a4f, #52b788)', dot: false },
  { path: '/u/orders', label: '我的订单', icon: 'Tickets', bg: 'linear-gradient(135deg, #b45309, #e6a23c)', dot: false },
  { path: '/u/membership', label: '会员中心', icon: 'Trophy', bg: 'linear-gradient(135deg, #7c3aed, #a78bfa)', dot: false },
  { path: '/u/announcements', label: '公告', icon: 'Bell', bg: 'linear-gradient(135deg, #dc2626, #f87171)', dot: false },
  { path: '/u/profile', label: '个人中心', icon: 'User', bg: 'linear-gradient(135deg, #0d253f, #1a4a6e)', dot: false },
]

const statusText = (s) => ['待付款', '已付款', '已发货', '已完成', '已取消'][s] || ''
const statusType = (s) => ['info', 'primary', '', 'success', 'danger'][s] || 'info'

const loadDashData = async () => {
  try {
    const res = await request.get(`/dashboard/user/${userInfo.id}`)
    dashData.value = res.data
  } catch (e) { /* ignore */ }
}

const loadTrainings = async () => {
  loadingTraining.value = true
  try {
    const res = await request.get('/training/page', { params: { pageNum: 1, pageSize: 5, status: 0 } })
    trainings.value = res.data.list || []
    // 检查最近3天内是否有可报名训练 — 红点提示
    const now = new Date()
    const threeDaysLater = new Date(now.getTime() + 3 * 24 * 60 * 60 * 1000)
    hasUpcomingTraining.value = trainings.value.some(t => {
      const d = new Date(t.trainingDate)
      return d >= now && d <= threeDaysLater && t.currentPlayers < t.maxPlayers
    })
  } finally { loadingTraining.value = false }
}

const loadAnnouncements = async () => {
  loadingAnn.value = true
  try {
    const res = await request.get('/announcement/page', { params: { pageNum: 1, pageSize: 5, status: 2 } })
    announcements.value = res.data.list || []
  } finally { loadingAnn.value = false }
}

const loadOrders = async () => {
  loadingOrders.value = true
  try {
    const res = await request.get('/orders/page', { params: { pageNum: 1, pageSize: 5, userId: userInfo.id } })
    orders.value = res.data.list || []
  } finally { loadingOrders.value = false }
}

onMounted(() => {
  loadDashData()
  loadTrainings()
  loadAnnouncements()
  loadOrders()
})
</script>

<style scoped>
.user-dashboard { display: flex; flex-direction: column; gap: 16px; }

/* 公告栏 */
.notice-bar {
  display: flex; align-items: center; background: #fff;
  border-radius: 10px; padding: 10px 20px; gap: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
  border-left: 4px solid #e6a23c;
}
.notice-icon { display: flex; align-items: center; gap: 6px; flex-shrink: 0; }
.notice-label { font-size: 14px; font-weight: 700; color: #e6a23c; }
.notice-scroll { flex: 1; overflow: hidden; }
.notice-scroll :deep(.el-carousel__item) { display: flex; align-items: center; }
.notice-item { display: flex; align-items: center; height: 36px; cursor: pointer; }
.notice-text { flex: 1; font-size: 14px; color: #333; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font-weight: 500; }
.notice-time { font-size: 12px; color: #c0c4cc; flex-shrink: 0; margin-left: 12px; }
.notice-more { flex-shrink: 0; font-size: 13px; color: #909399; cursor: pointer; display: flex; align-items: center; gap: 2px; }
.notice-more:hover { color: #409eff; }

.sc-badge { display: flex; flex-direction: column; align-items: center; }

.welcome-section {
  display: flex; justify-content: space-between; align-items: center;
  background: linear-gradient(135deg, #1a4a6e 0%, #2d6a4f 100%);
  border-radius: 12px; padding: 28px 32px; color: #fff;
}
.welcome-title { margin: 0 0 6px; font-size: 22px; font-weight: 700; }
.welcome-desc { margin: 0 0 18px; opacity: 0.8; font-size: 14px; }
.quick-stats { display: flex; gap: 32px; }
.quick-stat-item { display: flex; flex-direction: column; align-items: center; gap: 4px; }
.qs-value { font-size: 24px; font-weight: 700; }
.qs-label { font-size: 12px; opacity: 0.7; }

.balance-card-mini {
  background: rgba(255,255,255,0.15); backdrop-filter: blur(10px);
  border-radius: 12px; padding: 20px 28px; text-align: center;
  border: 1px solid rgba(255,255,255,0.2);
}
.bcm-label { font-size: 13px; opacity: 0.8; margin-bottom: 4px; }
.bcm-amount { font-size: 28px; font-weight: 700; margin-bottom: 12px; }

.shortcut-section { display: grid; grid-template-columns: repeat(6, 1fr); gap: 12px; }
.shortcut-item {
  background: #fff; border-radius: 10px; padding: 18px 12px;
  display: flex; flex-direction: column; align-items: center; gap: 10px;
  cursor: pointer; transition: all 0.25s; box-shadow: 0 1px 3px rgba(0,0,0,0.06);
}
.shortcut-item:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
.sc-icon { width: 48px; height: 48px; border-radius: 12px; display: flex; align-items: center; justify-content: center; color: #fff; }
.sc-label { font-size: 14px; color: #1a1a2e; font-weight: 600; }

.content-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.content-card {
  background: #fff; border-radius: 10px; padding: 20px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
}
.content-card.full-width { grid-column: 1 / -1; }
.card-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 16px; font-size: 18px; font-weight: 700; color: #1a1a2e;
}

.training-list { display: flex; flex-direction: column; gap: 10px; }
.training-item {
  display: flex; align-items: center; gap: 14px;
  padding: 10px 12px; border-radius: 8px; background: #fafafa; transition: background 0.2s;
}
.training-item:hover { background: #f0f9ff; }
.ti-date { text-align: center; width: 48px; }
.ti-day { display: block; font-size: 22px; font-weight: 700; color: #1a4a6e; line-height: 1; }
.ti-month { font-size: 12px; color: #909399; }
.ti-info { flex: 1; }
.ti-title { font-size: 15px; font-weight: 700; color: #1a1a2e; margin-bottom: 4px; }
.ti-meta { display: flex; gap: 12px; font-size: 12px; color: #909399; }
.ti-meta span { display: flex; align-items: center; gap: 2px; }

.ann-list { display: flex; flex-direction: column; gap: 8px; }
.ann-item {
  display: flex; align-items: center; gap: 10px;
  padding: 10px 12px; border-radius: 8px; cursor: pointer; transition: background 0.2s;
}
.ann-item:hover { background: #fafafa; }
.ann-title { flex: 1; font-size: 15px; font-weight: 600; color: #1a1a2e; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.ann-time { font-size: 12px; color: #c0c4cc; flex-shrink: 0; }

.empty-tip { text-align: center; padding: 24px; color: #c0c4cc; font-size: 14px; }
</style>
