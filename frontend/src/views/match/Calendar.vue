<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <el-card class="search-card" shadow="never">
      <div class="search-area">
        <el-select v-model="query.matchType" placeholder="赛事类型" clearable style="width: 130px" @change="loadData">
          <el-option label="联赛" value="league" />
          <el-option label="杯赛" value="cup" />
          <el-option label="友谊赛" value="friendly" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px" @change="loadData">
          <el-option label="未开始" :value="0" />
          <el-option label="已结束" :value="2" />
        </el-select>
        <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="query.matchType = null; query.status = null; loadData()"><el-icon><Refresh /></el-icon>重置</el-button>
      </div>
    </el-card>

    <!-- 赛事卡片列表 -->
    <div class="match-list">
      <el-card v-for="m in matchList" :key="m.id" shadow="hover" class="match-card" :class="'status-' + m.status">
        <div class="match-meta">
          <el-tag :type="typeTagColor(m.matchType)" size="small">{{ typeText(m.matchType) }}</el-tag>
          <span v-if="m.round" class="match-round">{{ m.round }}</span>
          <el-tag :type="statusType(m.status)" size="small" class="match-status-tag">{{ statusText(m.status) }}</el-tag>
        </div>
        <h3 class="match-title">{{ m.title }}</h3>
        <div class="match-versus">
          <div class="team home-team">
            <span class="team-label">主</span>
            <span class="team-name">{{ m.homeTeam }}</span>
          </div>
          <div class="score-block">
            <template v-if="m.homeScore != null">
              <span class="score">{{ m.homeScore }}</span>
              <span class="score-sep">:</span>
              <span class="score">{{ m.awayScore }}</span>
            </template>
            <span v-else class="vs-label">VS</span>
          </div>
          <div class="team away-team">
            <span class="team-label">客</span>
            <span class="team-name">{{ m.awayTeam }}</span>
          </div>
        </div>
        <div class="match-info">
          <div class="info-item"><el-icon><Calendar /></el-icon>{{ formatDay(m.matchDate) }} {{ m.startTime }}-{{ m.endTime }}</div>
          <div class="info-item"><el-icon><Location /></el-icon>{{ m.location }}</div>
          <div class="info-item" v-if="m.coachName"><el-icon><User /></el-icon>{{ m.coachName }}</div>
        </div>
        <p v-if="m.description" class="match-desc">{{ m.description }}</p>
        <div class="match-actions" v-if="isUser && m.status === 0">
          <el-tag v-if="isRegistered(m.id)" type="success" size="small">已入选参赛</el-tag>
          <el-tag v-else type="info" size="small">由教练选择参赛</el-tag>
        </div>
      </el-card>
    </div>

    <el-empty v-if="matchList.length === 0 && !loading" description="暂无赛事安排" />

    <div class="pagination-wrap" v-if="total > query.pageSize">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'
import { formatDay } from '../../utils/format'

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const isUser = computed(() => userInfo.roleId === 3)
const loading = ref(false)
const matchList = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 20, matchType: null, status: null })
const myRegistrations = ref([])

const typeText = (t) => ({ league: '联赛', cup: '杯赛', friendly: '友谊赛' }[t] || t)
const typeTagColor = (t) => ({ league: 'primary', cup: 'danger', friendly: 'success' }[t] || 'info')
const statusText = (s) => ['未开始', '进行中', '已结束', '已取消'][s]
const statusType = (s) => ['info', 'primary', 'success', 'danger'][s]

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/match/page', { params: query })
    matchList.value = res.data.list
    total.value = res.data.total
  } finally { loading.value = false }
}

const loadMyRegistrations = async () => {
  if (!isUser.value) return
  const res = await request.get('/match/registration/list', { params: { userId: userInfo.id } })
  myRegistrations.value = res.data || []
}

const isRegistered = (matchId) => {
  return myRegistrations.value.some(r => r.matchId === matchId && r.status !== 2)
}

onMounted(() => {
  loadData()
  loadMyRegistrations()
})
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
.search-card :deep(.el-card__body) { padding: 16px; }
.search-area { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; }

.match-list { display: flex; flex-direction: column; gap: 14px; }
.match-card :deep(.el-card__body) { padding: 20px; }
.match-card.status-2 { opacity: 0.85; }

.match-meta { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.match-round { font-size: 13px; color: #cbd5e1; }
.match-status-tag { margin-left: auto; }
.match-title { margin: 0 0 14px 0; font-size: 17px; font-weight: 600; color: #e2e8f0; }

.match-versus { display: flex; align-items: center; justify-content: center; gap: 24px; padding: 16px 0; background: #0f172a; border-radius: 8px; margin-bottom: 14px; }
.team { display: flex; align-items: center; gap: 8px; min-width: 140px; }
.home-team { justify-content: flex-end; }
.away-team { justify-content: flex-start; }
.team-label { display: inline-block; width: 20px; height: 20px; line-height: 20px; text-align: center; border-radius: 4px; font-size: 11px; font-weight: 600; color: #fff; }
.home-team .team-label { background: #409eff; }
.away-team .team-label { background: #e6453c; }
.team-name { font-size: 16px; font-weight: 600; color: #e2e8f0; }
.score-block { display: flex; align-items: center; gap: 6px; }
.score { font-size: 28px; font-weight: 700; color: #e2e8f0; min-width: 30px; text-align: center; }
.score-sep { font-size: 24px; font-weight: 700; color: #cbd5e1; }
.vs-label { font-size: 18px; font-weight: 700; color: #94a3b8; }

.match-info { display: flex; flex-wrap: wrap; gap: 16px; margin-bottom: 6px; }
.info-item { display: flex; align-items: center; gap: 4px; font-size: 13px; color: #cbd5e1; }
.info-item .el-icon { color: #94a3b8; }
.match-desc { margin: 8px 0 0; font-size: 13px; color: #cbd5e1; line-height: 1.6; }
.match-actions { margin-top: 12px; padding-top: 12px; border-top: 1px solid #f0f2f5; display: flex; justify-content: flex-end; }
.pagination-wrap { display: flex; justify-content: center; }
</style>
