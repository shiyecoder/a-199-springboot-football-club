<template>
  <div class="page-container">
    <el-card class="search-card" shadow="never">
      <div class="search-area">
        <el-input v-model="query.username" placeholder="操作用户" clearable style="width: 160px" @clear="loadData" />
        <el-input v-model="query.operation" placeholder="操作描述" clearable style="width: 160px" @clear="loadData" />
        <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="query.username = ''; query.operation = ''; query.pageNum = 1; loadData()"><el-icon><Refresh /></el-icon>重置</el-button>
        <el-button type="danger" :disabled="!selectedIds.length" @click="handleBatchDelete"><el-icon><Delete /></el-icon>批量删除</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" stripe v-loading="loading" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column type="index" label="#" width="60" />
        <el-table-column prop="username" label="操作用户" width="120" />
        <el-table-column prop="operation" label="操作描述" show-overflow-tooltip />
        <el-table-column prop="method" label="请求方法" show-overflow-tooltip />
        <el-table-column prop="params" label="请求信息" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column label="操作时间" width="180">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :page-sizes="[10, 20, 50, 100]"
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
import { formatDate } from '../../utils/format'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const selectedIds = ref([])
const query = reactive({ pageNum: 1, pageSize: 20, username: '', operation: '' })

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/log/page', { params: query })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleSelectionChange = (rows) => {
  selectedIds.value = rows.map(r => r.id)
}

const handleBatchDelete = () => {
  ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 条日志？`, '提示', { type: 'warning' })
    .then(async () => {
      await request.delete('/log', { data: selectedIds.value })
      ElMessage.success('删除成功')
      loadData()
    })
    .catch(() => {})
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
.search-card :deep(.el-card__body) { padding: 16px; }
.search-area { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; }
.table-card :deep(.el-card__body) { padding: 16px; }
.pagination-wrap { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
