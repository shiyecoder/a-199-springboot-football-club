<template>
  <div class="dashboard">
    <!-- 统计卡片区域 -->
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

    <!-- 图表第一行 -->
    <div class="chart-row">
      <div class="chart-card">
        <div class="chart-title">用户角色分布</div>
        <div ref="userRoleChart" class="chart-box"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">球员位置分布</div>
        <div ref="playerPositionChart" class="chart-box"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">订单状态统计</div>
        <div ref="orderStatusChart" class="chart-box"></div>
      </div>
    </div>

    <!-- 图表第二行 -->
    <div class="chart-row">
      <div class="chart-card">
        <div class="chart-title">月度新增用户</div>
        <div ref="userMonthChart" class="chart-box"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">月度销售额趋势</div>
        <div ref="salesMonthChart" class="chart-box"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">商品销量TOP10</div>
        <div ref="goodsTop10Chart" class="chart-box"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '../utils/request'

// 统计卡片数据
const statCards = reactive([
  { label: '用户总数', value: 0, icon: 'User', bg: 'linear-gradient(135deg, #1a4a6e, #2980b9)' },
  { label: '会员数量', value: 0, icon: 'Trophy', bg: 'linear-gradient(135deg, #2d6a4f, #52b788)' },
  { label: '球员数量', value: 0, icon: 'Football', bg: 'linear-gradient(135deg, #1b4332, #40916c)' },
  { label: '教练数量', value: 0, icon: 'Avatar', bg: 'linear-gradient(135deg, #0d253f, #1a4a6e)' }
])

// 图表DOM引用
const userRoleChart = ref(null)
const playerPositionChart = ref(null)
const orderStatusChart = ref(null)
const userMonthChart = ref(null)
const salesMonthChart = ref(null)
const goodsTop10Chart = ref(null)

// 图表实例
let charts = []

// 配色方案：蓝绿深色系
const colorPalette = ['#1a4a6e', '#2d6a4f', '#2980b9', '#52b788', '#0d253f', '#40916c', '#1b4332', '#3498db', '#27ae60', '#2c3e50']

/** 初始化饼图 */
const initPieChart = (el, data, title) => {
  const chart = echarts.init(el)
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    color: colorPalette,
    series: [{
      type: 'pie',
      radius: ['35%', '65%'],
      center: ['50%', '55%'],
      itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
      label: { fontSize: 11 },
      data: data
    }]
  })
  charts.push(chart)
}

/** 初始化柱状图 */
const initBarChart = (el, xData, yData) => {
  const chart = echarts.init(el)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: xData, axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 11 } },
    series: [{ type: 'bar', data: yData, itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#2980b9' }, { offset: 1, color: '#1a4a6e' }]), borderRadius: [4, 4, 0, 0] }, barWidth: '40%' }]
  })
  charts.push(chart)
}

/** 初始化折线图 */
const initLineChart = (el, xData, yData) => {
  const chart = echarts.init(el)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 60, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: xData, axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 11 } },
    series: [{ type: 'line', data: yData, smooth: true, areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(45,106,79,0.4)' }, { offset: 1, color: 'rgba(45,106,79,0.05)' }]) }, lineStyle: { color: '#2d6a4f', width: 2 }, itemStyle: { color: '#2d6a4f' } }]
  })
  charts.push(chart)
}

/** 初始化水平柱状图 */
const initHBarChart = (el, names, values) => {
  const chart = echarts.init(el)
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 100, right: 30, top: 10, bottom: 20 },
    xAxis: { type: 'value', axisLabel: { fontSize: 11 } },
    yAxis: { type: 'category', data: names.reverse(), axisLabel: { fontSize: 11 } },
    series: [{ type: 'bar', data: values.reverse(), itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [{ offset: 0, color: '#1a4a6e' }, { offset: 1, color: '#52b788' }]), borderRadius: [0, 4, 4, 0] }, barWidth: '50%' }]
  })
  charts.push(chart)
}

/** 加载统计数据 */
const loadStats = async () => {
  const res = await request.get('/dashboard/stats')
  const d = res.data
  statCards[0].value = d.userCount
  statCards[1].value = d.memberCount
  statCards[2].value = d.playerCount
  statCards[3].value = d.coachCount
}

/** 加载并渲染图表 */
const loadCharts = async () => {
  const res = await request.get('/dashboard/charts')
  const d = res.data

  await nextTick()

  // 用户角色分布饼图
  if (userRoleChart.value) initPieChart(userRoleChart.value, d.userByRole || [])

  // 球员位置分布饼图
  if (playerPositionChart.value) initPieChart(playerPositionChart.value, d.playerByPosition || [])

  // 订单状态饼图
  if (orderStatusChart.value) initPieChart(orderStatusChart.value, d.orderByStatus || [])

  // 月度新增用户柱状图
  const userMonth = d.userByMonth || []
  if (userMonthChart.value) initBarChart(userMonthChart.value, userMonth.map(i => i.month), userMonth.map(i => i.count))

  // 月度销售额折线图
  const salesMonth = d.salesByMonth || []
  if (salesMonthChart.value) initLineChart(salesMonthChart.value, salesMonth.map(i => i.month), salesMonth.map(i => i.amount))

  // 商品销量TOP10
  const top10 = d.goodsSalesTop10 || []
  if (goodsTop10Chart.value) initHBarChart(goodsTop10Chart.value, top10.map(i => i.name), top10.map(i => i.value))
}

/** 窗口resize时重绘图表 */
const handleResize = () => charts.forEach(c => c.resize())

onMounted(async () => {
  await loadStats()
  await loadCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c.dispose())
})
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 12px;
  height: calc(100vh - 88px);
}

.stat-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  flex-shrink: 0;
}

.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a2e;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 2px;
}

.chart-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  flex: 1;
  min-height: 0;
}

.chart-card {
  background: #fff;
  border-radius: 8px;
  padding: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
  display: flex;
  flex-direction: column;
}

.chart-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f2f5;
  flex-shrink: 0;
}

.chart-box {
  flex: 1;
  min-height: 0;
}
</style>
