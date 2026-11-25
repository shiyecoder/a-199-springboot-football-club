<template>
  <div class="page-container">
    <el-card class="search-card" shadow="never">
      <div class="search-area">
        <el-input v-model="query.title" placeholder="训练主题" clearable style="width: 180px" @clear="loadData" />
        <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="query.title = ''; query.pageNum = 1; loadData()"><el-icon><Refresh /></el-icon>重置</el-button>
      </div>
    </el-card>

    <!-- 可报名训练列表 -->
    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="index" label="#" />
        <el-table-column prop="title" label="训练主题" show-overflow-tooltip />
        <el-table-column prop="coachName" label="教练" />
        <el-table-column label="训练日期">
          <template #default="{ row }">{{ formatDay(row.trainingDate) }}</template>
        </el-table-column>
        <el-table-column label="时间">
          <template #default="{ row }">{{ row.startTime }} - {{ row.endTime }}</template>
        </el-table-column>
        <el-table-column prop="location" label="地点" />
        <el-table-column prop="type" label="类型">
          <template #default="{ row }">
            <el-tag>{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="名额">
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.currentPlayers >= row.maxPlayers }">
              {{ row.currentPlayers }}/{{ row.maxPlayers }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="!isBooked(row.id) && row.currentPlayers < row.maxPlayers"
              type="primary"
              @click="handleBook(row.id)"
            >报名</el-button>
            <el-tag v-else-if="isBooked(row.id)" type="success">已报名</el-tag>
            <el-tag v-else type="info">已满</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 我的报名记录 -->
    <el-card shadow="never" class="table-card">
      <template #header><span style="font-weight: 600;">我的报名记录</span></template>
      <el-table :data="myRegistrations" stripe v-loading="regLoading">
        <el-table-column type="index" label="#" />
        <el-table-column prop="trainingTitle" label="训练主题" />
        <el-table-column label="训练日期">
          <template #default="{ row }">{{ formatDay(row.trainingDate) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : row.status === 1 ? '' : 'info'">
              {{ row.status === 0 ? '已报名' : row.status === 1 ? '已签到' : '已取消' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="报名时间">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="danger" link @click="handleCancel(row.id)">取消报名</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'
import { formatDate, formatDay } from '../../utils/format'

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const loading = ref(false)
const regLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const myRegistrations = ref([])
const bookedIds = ref(new Set())
const query = reactive({ pageNum: 1, pageSize: 10, title: '' })

const isBooked = (trainingId) => bookedIds.value.has(trainingId)

/** 加载可用训练列表（状态正常的） */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/training/page', { params: { ...query, status: 0 } })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally { loading.value = false }
}

/** 加载我的报名记录 */
const loadMyRegistrations = async () => {
  regLoading.value = true
  try {
    const res = await request.get('/training/registration/page', { params: { pageNum: 1, pageSize: 100, userId: userInfo.id } })
    myRegistrations.value = res.data.list
    bookedIds.value = new Set(res.data.list.filter(r => r.status === 0 || r.status === 1).map(r => r.trainingId))
  } finally { regLoading.value = false }
}

/** 报名训练 */
const handleBook = async (trainingId) => {
  try {
    await request.post('/training/registration/register', { trainingId, userId: userInfo.id })
    ElMessage.success('报名成功')
    loadData()
    loadMyRegistrations()
  } catch (e) {}
}

/** 取消报名 */
const handleCancel = (id) => {
  ElMessageBox.confirm('确定取消报名吗？', '提示', { type: 'warning' })
    .then(async () => {
      await request.put(`/training/registration/cancel/${id}`)
      ElMessage.success('已取消')
      loadData()
      loadMyRegistrations()
    })
    .catch(() => {})
}

onMounted(() => { loadData(); loadMyRegistrations() })
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
.search-card :deep(.el-card__body) { padding: 16px; }
.search-area { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; }
.table-card :deep(.el-card__body) { padding: 16px; }
.pagination-wrap { margin-top: 16px; display: flex; justify-content: flex-end; }
.text-danger { color: #f56c6c; font-weight: 600; }
</style>
