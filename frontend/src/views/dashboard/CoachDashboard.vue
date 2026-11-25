<template>
  <div class="coach-dashboard">
    <!-- 统计卡片 -->
    <div class="stat-cards">
      <div class="stat-card" v-for="(item, index) in statCards" :key="index">
        <div class="stat-icon" :style="{ background: item.bg }">
          <el-icon :size="28"><component :is="item.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ item.value }}</div>
          <div class="stat-label">{{ item.label }}</div>
        </div>
      </div>
    </div>

    <!-- 图表行 -->
    <div class="chart-row">
      <div class="chart-card">
        <div class="chart-title">球员位置分布</div>
        <div ref="positionChart" class="chart-box"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">球员状态统计</div>
        <div ref="statusChart" class="chart-box"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">训练类型分布</div>
        <div ref="trainingTypeChart" class="chart-box"></div>
      </div>
    </div>

    <div class="bottom-row">
      <!-- 近期训练计划 -->
      <div class="content-card">
        <div class="card-header">
          <span>近期训练计划</span>
          <el-button type="primary" link @click="$router.push('/training/plan')">查看全部</el-button>
        </div>
        <el-table :data="trainings" stripe size="small" v-loading="loadingTraining">
          <el-table-column prop="title" label="训练主题" show-overflow-tooltip />
          <el-table-column label="日期" width="100">
            <template #default="{ row }">{{ formatDay(row.trainingDate) }}</template>
          </el-table-column>
          <el-table-column label="时间" width="110">
            <template #default="{ row }">{{ row.startTime }}-{{ row.endTime }}</template>
          </el-table-column>
          <el-table-column prop="location" label="地点" width="100" />
          <el-table-column label="名额" width="80">
            <template #default="{ row }">{{ row.currentPlayers }}/{{ row.maxPlayers }}</template>
          </el-table-column>
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="planStatusType(row.status)" size="small">{{ planStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 月度训练统计 -->
      <div class="chart-card tall">
        <div class="chart-title">月度训练场次</div>
        <div ref="trainingMonthChart" class="chart-box"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '../../utils/request'
import { formatDay } from '../../utils/format'

const statCards = reactive([
  { label: '球员总数', value: 0, icon: 'Football', bg: 'linear-gradient(135deg, #1a4a6e, #2980b9)' },
  { label: '训练计划', value: 0, icon: 'Calendar', bg: 'linear-gradient(135deg, #2d6a4f, #52b788)' },
  { label: '在队球员', value: 0, icon: 'User', bg: 'linear-gradient(135deg, #b45309, #e6a23c)' },
  { label: '受伤球员', value: 0, icon: 'FirstAidKit', bg: 'linear-gradient(135deg, #dc2626, #f87171)' },
])

const positionChart = ref(null)
const statusChart = ref(null)
const trainingTypeChart = ref(null)
const trainingMonthChart = ref(null)
const trainings = ref([])
const loadingTraining = ref(false)
let charts = []

const colorPalette = ['#1a4a6e', '#2d6a4f', '#2980b9', '#52b788', '#0d253f', '#40916c', '#b45309', '#e6a23c']

const planStatusText = (s) => ['待开始', '进行中', '已完成', '已取消'][s] || ''
const planStatusType = (s) => ['info', 'primary', 'success', 'danger'][s] || 'info'

const initPieChart = (el, data) => {
  const chart = echarts.init(el)
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    color: colorPalette,
    series: [{
      type: 'pie', radius: ['35%', '65%'], center: ['50%', '55%'],
      itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
      label: { fontSize: 11 }, data
    }]
  })
  charts.push(chart)
}

const initBarChart = (el, xData, yData) => {
  const chart = echarts.init(el)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: xData, axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 11 } },
    series: [{
      type: 'bar', data: yData, barWidth: '40%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#2d6a4f' }, { offset: 1, color: '#52b788' }
        ]),
        borderRadius: [4, 4, 0, 0]
      }
    }]
  })
  charts.push(chart)
}

const loadCoachData = async () => {
  try {
    const res = await request.get('/dashboard/coach')
    const d = res.data
    statCards[0].value = d.playerCount || 0
    statCards[1].value = d.trainingCount || 0

    const byStatus = d.playerByStatus || []
    const inTeam = byStatus.find(i => i.name === '在队')
    const injured = byStatus.find(i => i.name === '受伤')
    statCards[2].value = inTeam ? inTeam.value : 0
    statCards[3].value = injured ? injured.value : 0

    await nextTick()

    if (positionChart.value) initPieChart(positionChart.value, d.playerByPosition || [])
    if (statusChart.value) initPieChart(statusChart.value, d.playerByStatus || [])
    if (trainingTypeChart.value) initPieChart(trainingTypeChart.value, d.trainingByType || [])

    const byMonth = d.trainingByMonth || []
    if (trainingMonthChart.value) initBarChart(trainingMonthChart.value, byMonth.map(i => i.month), byMonth.map(i => i.count))
  } catch (e) { /* ignore */ }
}

const loadTrainings = async () => {
  loadingTraining.value = true
  try {
    const res = await request.get('/training/page', { params: { pageNum: 1, pageSize: 8 } })
    trainings.value = res.data.list || []
  } finally { loadingTraining.value = false }
}

const handleResize = () => charts.forEach(c => c.resize())

onMounted(async () => {
  await loadCoachData()
  loadTrainings()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c.dispose())
})
</script>

<style scoped>
.coach-dashboard { display: flex; flex-direction: column; gap: 12px; }

.stat-cards { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; }
.stat-card {
  background: #fff; border-radius: 8px; padding: 16px 20px;
  display: flex; align-items: center; gap: 16px; box-shadow: 0 1px 3px rgba(0,0,0,0.06);
}
.stat-icon {
  width: 52px; height: 52px; border-radius: 12px;
  display: flex; align-items: center; justify-content: center; color: #fff; flex-shrink: 0;
}
.stat-value { font-size: 24px; font-weight: 700; color: #1a1a2e; }
.stat-label { font-size: 13px; color: #909399; margin-top: 2px; }

.chart-row { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; }
.chart-card {
  background: #fff; border-radius: 8px; padding: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06); display: flex; flex-direction: column;
}
.chart-title {
  font-size: 14px; font-weight: 600; color: #333;
  padding-bottom: 8px; border-bottom: 1px solid #f0f2f5; flex-shrink: 0;
}
.chart-box { flex: 1; min-height: 220px; }

.bottom-row { display: grid; grid-template-columns: 3fr 2fr; gap: 12px; }
.content-card {
  background: #fff; border-radius: 8px; padding: 16px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
}
.card-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 12px; font-size: 15px; font-weight: 600; color: #333;
}
.chart-card.tall .chart-box { min-height: 280px; }
</style>
