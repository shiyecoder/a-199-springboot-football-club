<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <div class="search-area">
        <el-input v-model="query.realName" placeholder="学员姓名" clearable style="width: 180px" @clear="loadData" />
        <el-input v-model="query.phone" placeholder="手机号" clearable style="width: 180px" @clear="loadData" />
        <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
      </div>
    </el-card>

    <!-- 学员列表 -->
    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="index" label="#" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column label="头像">
          <template #default="{ row }">
            <el-avatar v-if="row.avatar" :src="'http://localhost:8082/files/' + row.avatar" :size="36" />
            <el-avatar v-else :size="36"><el-icon><UserFilled /></el-icon></el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="gender" label="性别">
          <template #default="{ row }">{{ row.gender === 1 ? '男' : row.gender === 2 ? '女' : '未知' }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="isMember" label="会员">
          <template #default="{ row }">
            <el-tag v-if="row.isMember === 1" type="success">会员</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="注册时间">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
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
import request from '../../utils/request'
import { formatDate } from '../../utils/format'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, realName: '', phone: '' })

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/user/page', { params: { ...query, roleId: 3, status: 1 } })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally { loading.value = false }
}

const resetQuery = () => {
  query.realName = ''
  query.phone = ''
  query.pageNum = 1
  loadData()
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
