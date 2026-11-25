<template>
  <div class="page-container">
    <el-card class="search-card" shadow="never">
      <div class="search-area">
        <!-- 按训练计划筛选 -->
        <el-select v-model="query.trainingId" placeholder="训练计划" clearable style="width: 180px" @change="loadData">
          <el-option v-for="t in trainingList" :key="t.id" :label="t.title" :value="t.id" />
        </el-select>
        <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="resetSearch"><el-icon><Refresh /></el-icon>重置</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="index" label="#" />
        <el-table-column prop="trainingTitle" label="训练主题" />
        <el-table-column prop="userName" label="报名用户" />
        <el-table-column label="训练日期">
          <template #default="{ row }">{{ formatDay(row.trainingDate) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="registrationTagType(row.status)">
              {{ registrationStatusText(row.status) }}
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'
import { formatDate, formatDay } from '../../utils/format'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const trainingList = ref([])

const query = reactive({ pageNum: 1, pageSize: 10, trainingId: null, userId: null })

/** 报名状态文案 */
const registrationStatusText = (s) => (s === 0 ? '已报名' : s === 1 ? '已签到' : '已取消')
/** 标签类型（避免橙色系 warning） */
const registrationTagType = (s) => (s === 0 ? 'primary' : s === 1 ? 'success' : 'info')

/** 分页加载报名记录 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/training/registration/page', { params: query })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

/** 训练计划下拉数据 */
const loadTrainings = async () => {
  const res = await request.get('/training/page', { params: { pageNum: 1, pageSize: 100 } })
  trainingList.value = res.data.list
}

/** 重置筛选 */
const resetSearch = () => {
  query.trainingId = null
  query.pageNum = 1
  loadData()
}

/** 管理员取消报名 */
const handleCancel = (id) => {
  ElMessageBox.confirm('确定取消报名？', '提示', { type: 'warning' })
    .then(async () => {
      await request.put(`/training/registration/cancel/${id}`)
      ElMessage.success('已取消')
      loadData()
    })
    .catch(() => {})
}

onMounted(() => {
  loadData()
  loadTrainings()
})
</script>

<style scoped>
.page-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.search-card :deep(.el-card__body) {
  padding: 16px;
}
.search-area {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}
.table-card :deep(.el-card__body) {
  padding: 16px;
}
.pagination-wrap {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
