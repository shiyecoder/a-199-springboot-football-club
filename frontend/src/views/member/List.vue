<template>
  <div class="page-container">
    <!-- 会员用户列表（角色固定为会员） -->
    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="index" label="#" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="isMember" label="会员状态">
          <template #default="{ row }">
            <el-tag :type="row.isMember === 1 ? 'success' : 'info'">{{ row.isMember === 1 ? '会员' : '非会员' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="会员到期时间">
          <template #default="{ row }">{{ row.memberExpireTime ? formatDate(row.memberExpireTime) : '-' }}</template>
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
const query = reactive({ pageNum: 1, pageSize: 10, roleId: 3 })

/** 分页查询会员角色用户 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/user/page', { params: query })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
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
