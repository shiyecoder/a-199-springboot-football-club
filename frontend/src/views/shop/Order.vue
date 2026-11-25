<template>
  <div class="page-container">
    <!-- 搜索 -->
    <el-card class="search-card" shadow="never">
      <div class="search-area">
        <el-input v-model="query.orderNo" placeholder="订单编号" clearable class="search-input" @clear="loadData" />
        <el-select v-model="query.status" class="search-select" placeholder="订单状态" clearable @change="loadData">
          <el-option label="已付款" :value="1" />
          <el-option label="已发货" :value="2" />
          <el-option label="已完成" :value="3" />
          <el-option label="已取消" :value="4" />
        </el-select>
        <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="query.orderNo = ''; query.status = null; query.pageNum = 1; loadData()"><el-icon><Refresh /></el-icon>重置</el-button>
      </div>
    </el-card>
    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="index" label="#" />
        <el-table-column prop="orderNo" label="订单编号" show-overflow-tooltip />
        <el-table-column v-if="!isUser" prop="userName" label="用户" />
        <el-table-column prop="totalAmount" label="金额(元)">
          <template #default="{ row }">&yen;{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column v-if="!isUser" prop="receiver" label="收货人" />
        <el-table-column v-if="!isUser" prop="phone" label="电话" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="orderStatusType(row.status)">{{ orderStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="payMethod" label="支付方式" v-if="!isUser">
          <template #default="{ row }">{{ row.payMethod === 'balance' ? '余额支付' : (row.payMethod || '-') }}</template>
        </el-table-column>
        <el-table-column label="创建时间">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" :width="isUser ? 160 : 220">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <template v-if="isUser">
              <el-button v-if="row.status === 1" type="danger" link @click="handleCancel(row)">取消订单</el-button>
            </template>
            <template v-else>
              <el-button v-if="row.status === 1" type="primary" link @click="openShipDialog(row)">发货</el-button>
              <el-button v-if="row.status === 2" type="success" link @click="handleUpdateStatus(row.id, 3)">完成</el-button>
              <el-button v-if="row.status === 1 || row.status === 2" type="danger" link @click="handleCancel(row)">取消退款</el-button>
              <el-button v-if="row.status === 3 || row.status === 4" type="danger" link @click="handleDelete(row.id)">删除</el-button>
            </template>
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

    <!-- 订单详情 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="650px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ detail.userName }}</el-descriptions-item>
        <el-descriptions-item label="总金额">&yen;{{ detail.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="orderStatusType(detail.status)">{{ orderStatusText(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ detail.payMethod === 'balance' ? '余额支付' : '-' }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ detail.payTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ detail.receiver }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ detail.phone }}</el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ detail.address }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="物流单号" :span="2">{{ detail.trackingNo || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="detail.items || []" stripe style="margin-top: 16px;">
        <el-table-column prop="goodsName" label="商品名称" />
        <el-table-column label="单价(元)">
          <template #default="{ row }">&yen;{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" />
        <el-table-column label="小计(元)">
          <template #default="{ row }">&yen;{{ row.subtotal }}</template>
        </el-table-column>
      </el-table>
      <div v-if="detail.status === 4" class="refund-notice">
        <el-icon><InfoFilled /></el-icon> 该订单已取消，&yen;{{ detail.totalAmount }} 已退回账户余额
      </div>
    </el-dialog>

    <!-- 发货弹窗 -->
    <el-dialog v-model="shipVisible" title="确认发货" width="420px">
      <el-form label-width="80px">
        <el-form-item label="物流单号">
          <el-input v-model="shipTrackingNo" placeholder="请输入物流单号（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmShip">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../../stores/user'
import request from '../../utils/request'
import { formatDate } from '../../utils/format'

const userStore = useUserStore()
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const isUser = computed(() => userInfo.roleId === 3)

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const detailVisible = ref(false)
const detail = ref({})
const query = reactive({ pageNum: 1, pageSize: 10, orderNo: '', userId: null, status: null })
const shipVisible = ref(false)
const shipTrackingNo = ref('')
const shipOrderId = ref(null)

if (isUser.value) {
  query.userId = userInfo.id
}

const orderStatusText = (s) => ['待付款', '已付款', '已发货', '已完成', '已取消/已退款'][s] || ''
const orderStatusType = (s) => ['info', 'primary', '', 'success', 'danger'][s] || 'info'

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/orders/page', { params: query })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleView = async (row) => {
  const res = await request.get(`/orders/${row.id}`)
  detail.value = res.data
  detailVisible.value = true
}

const handleUpdateStatus = (id, status) => {
  const text = { 3: '确认完成' }[status] || '确认操作'
  ElMessageBox.confirm(`${text}？`, '提示', { type: 'warning' })
    .then(async () => {
      await request.put('/orders/status', null, { params: { id, status } })
      ElMessage.success('操作成功')
      loadData()
    })
    .catch(() => {})
}

const openShipDialog = (row) => {
  shipOrderId.value = row.id
  shipTrackingNo.value = ''
  shipVisible.value = true
}

const confirmShip = async () => {
  const params = { id: shipOrderId.value, status: 2 }
  if (shipTrackingNo.value.trim()) params.trackingNo = shipTrackingNo.value.trim()
  await request.put('/orders/status', null, { params })
  ElMessage.success('发货成功')
  shipVisible.value = false
  loadData()
}

const handleCancel = (row) => {
  const msg = isUser.value
    ? `确定取消该订单？¥${row.totalAmount} 将退回您的账户余额`
    : `确定取消该订单并退款？¥${row.totalAmount} 将退回用户余额`
  ElMessageBox.confirm(msg, '取消订单', { type: 'warning', confirmButtonText: '确认取消' })
    .then(async () => {
      await request.post(`/orders/cancel/${row.id}`)
      ElMessage.success('订单已取消，余额已退回')
      loadData()
      if (isUser.value) {
        const balRes = await request.get(`/user/balance/${userInfo.id}`)
        userStore.setBalance(balRes.data)
      }
    })
    .catch(() => {})
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
    .then(async () => {
      await request.delete(`/orders/${id}`)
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
.search-input { width: 180px; }
.search-select { width: 180px; }
.table-card :deep(.el-card__body) { padding: 16px; }
.pagination-wrap { margin-top: 16px; display: flex; justify-content: flex-end; }
.refund-notice { margin-top: 16px; padding: 12px 16px; background: #fef0f0; border-radius: 6px; color: #f56c6c; font-size: 14px; display: flex; align-items: center; gap: 6px; }
</style>
