<template>
  <div class="page-container">
    <!-- 会员状态卡片（仅用户端） -->
    <el-card v-if="isUser" shadow="never" class="member-status-card">
      <div class="member-status">
        <div class="member-left">
          <el-icon :size="40" :color="isMember ? '#e6a23c' : '#c0c4cc'"><Trophy /></el-icon>
          <div>
            <div class="member-title">{{ isMember ? '尊享会员' : '普通用户' }}</div>
            <div v-if="isMember" class="member-expire">到期时间: {{ userInfo.memberExpireTime || '-' }}</div>
            <div v-else class="member-tip">开通会员享受专属折扣价</div>
          </div>
        </div>
        <el-button type="warning" round @click="openMemberDialog">
          {{ isMember ? '续费会员' : '开通会员' }}
        </el-button>
      </div>
    </el-card>

    <!-- 充值记录 -->
    <el-card shadow="never" class="table-card">
      <template #header>
        <span style="font-weight: 600;">{{ isUser ? '我的充值记录' : '充值记录' }}</span>
      </template>
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="index" label="#" />
        <el-table-column v-if="!isUser" prop="userName" label="用户" />
        <el-table-column prop="amount" label="充值金额(元)">
          <template #default="{ row }">&yen;{{ row.amount }}</template>
        </el-table-column>
        <el-table-column prop="duration" label="充值时长(月)" />
        <el-table-column prop="payStatus" label="支付状态">
          <template #default="{ row }">
            <el-tag :type="row.payStatus === 1 ? 'success' : 'info'">{{ row.payStatus === 1 ? '已支付' : '未支付' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="充值时间">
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

    <!-- 开通/续费会员弹窗 -->
    <el-dialog v-model="memberVisible" :title="isMember ? '续费会员' : '开通会员'" width="500px" destroy-on-close :close-on-click-modal="false">
      <div class="member-dialog">
        <!-- 套餐选择 -->
        <div class="plan-list">
          <div
            v-for="plan in memberPlans"
            :key="plan.duration"
            class="plan-item"
            :class="{ active: selectedPlan?.duration === plan.duration }"
            @click="selectedPlan = plan"
          >
            <div class="plan-duration">{{ plan.label }}</div>
            <div class="plan-price">&yen;{{ plan.price }}</div>
            <div v-if="plan.desc" class="plan-desc">{{ plan.desc }}</div>
          </div>
        </div>

        <!-- 余额信息 -->
        <div class="pay-balance" :class="{ insufficient: selectedPlan && currentBalance < selectedPlan.price }">
          <div class="balance-row">
            <span><el-icon><Wallet /></el-icon> 账户余额</span>
            <span class="balance-value">&yen;{{ Number(currentBalance).toFixed(2) }}</span>
          </div>
          <div v-if="selectedPlan && currentBalance < selectedPlan.price" class="balance-warn">
            <el-icon><WarningFilled /></el-icon> 余额不足，请先在个人中心充值
          </div>
        </div>

        <!-- 支付密码 -->
        <div class="pay-password-section">
          <div v-if="!hasPayPwd" class="no-pay-pwd">
            <el-icon><Lock /></el-icon>
            <span>您尚未设置支付密码，请先前往个人中心设置</span>
          </div>
          <div v-else class="pay-pwd-input">
            <label>支付密码</label>
            <el-input v-model="payPassword" type="password" placeholder="请输入支付密码" show-password />
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="memberVisible = false">取消</el-button>
        <el-button
          type="danger"
          :loading="paying"
          :disabled="!selectedPlan || !hasPayPwd || !payPassword || currentBalance < (selectedPlan?.price || 0)"
          @click="handleMemberPay"
        >
          确认支付 &yen;{{ selectedPlan?.price || 0 }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 支付成功 -->
    <el-dialog v-model="successVisible" title="开通成功" width="380px" :show-close="false">
      <div class="pay-success">
        <el-icon :size="64" color="#67c23a"><CircleCheckFilled /></el-icon>
        <h3>会员开通成功！</h3>
        <p>已为您延长 {{ selectedPlan?.label }} 会员时长</p>
      </div>
      <template #footer>
        <el-button type="primary" @click="successVisible = false">完成</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../../stores/user'
import request from '../../utils/request'
import { formatDate } from '../../utils/format'

const userStore = useUserStore()
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const isUser = computed(() => userInfo.roleId === 3)
const isMember = computed(() => userInfo.isMember === 1)

const loading = ref(false)
const paying = ref(false)
const tableData = ref([])
const total = ref(0)
const memberVisible = ref(false)
const successVisible = ref(false)
const payPassword = ref('')
const currentBalance = ref(0)
const hasPayPwd = ref(false)
const selectedPlan = ref(null)

const query = reactive({ pageNum: 1, pageSize: 10, userId: isUser.value ? userInfo.id : null })

const memberPlans = [
  { duration: 1, price: 39, label: '月度会员', desc: '' },
  { duration: 3, price: 99, label: '季度会员', desc: '低至¥33/月' },
  { duration: 6, price: 179, label: '半年会员', desc: '低至¥30/月' },
  { duration: 12, price: 299, label: '年度会员', desc: '低至¥25/月' },
]

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/member/recharge/page', { params: query })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const loadBalance = async () => {
  try {
    const res = await request.get(`/user/balance/${userInfo.id}`)
    currentBalance.value = res.data
    userStore.setBalance(res.data)
  } catch (e) { /* ignore */ }
}

const checkPayPassword = async () => {
  try {
    const res = await request.get(`/user/hasPayPassword/${userInfo.id}`)
    hasPayPwd.value = res.data
  } catch (e) { hasPayPwd.value = false }
}

const openMemberDialog = async () => {
  selectedPlan.value = memberPlans[1]
  payPassword.value = ''
  await Promise.all([loadBalance(), checkPayPassword()])
  memberVisible.value = true
}

const handleMemberPay = async () => {
  if (!selectedPlan.value || !payPassword.value) return
  paying.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 600))
    await request.post('/member/recharge', {
      userId: userInfo.id,
      amount: selectedPlan.value.price,
      duration: selectedPlan.value.duration,
      payPassword: payPassword.value
    })
    memberVisible.value = false
    successVisible.value = true

    const userRes = await request.get(`/user/${userInfo.id}`)
    if (userRes.data) {
      const updated = { ...userInfo, isMember: userRes.data.isMember, memberExpireTime: userRes.data.memberExpireTime }
      userStore.setUser(updated)
      localStorage.setItem('userInfo', JSON.stringify(updated))
    }
    await loadBalance()
    loadData()
  } finally {
    paying.value = false
  }
}

onMounted(() => {
  loadData()
  if (isUser.value) {
    loadBalance()
    checkPayPassword()
  }
})
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
.member-status-card :deep(.el-card__body) { padding: 20px 24px; }
.member-status { display: flex; align-items: center; justify-content: space-between; }
.member-left { display: flex; align-items: center; gap: 16px; }
.member-title { font-size: 18px; font-weight: 600; color: #333; }
.member-expire { font-size: 13px; color: #909399; margin-top: 4px; }
.member-tip { font-size: 13px; color: #e6a23c; margin-top: 4px; }
.table-card :deep(.el-card__body) { padding: 16px; }
.pagination-wrap { margin-top: 16px; display: flex; justify-content: flex-end; }

.member-dialog { display: flex; flex-direction: column; gap: 16px; }
.plan-list { display: grid; grid-template-columns: repeat(2, 1fr); gap: 10px; }
.plan-item { text-align: center; padding: 16px 12px; border: 2px solid #e4e7ed; border-radius: 10px; cursor: pointer; transition: all 0.2s; }
.plan-item:hover { border-color: #e6a23c; }
.plan-item.active { border-color: #e6a23c; background: #fdf6ec; }
.plan-duration { font-size: 15px; font-weight: 600; color: #333; }
.plan-price { font-size: 22px; font-weight: 700; color: #e6a23c; margin: 6px 0; }
.plan-desc { font-size: 12px; color: #909399; }

.pay-balance { background: #f0f9eb; border: 1px solid #e1f3d8; border-radius: 8px; padding: 14px 16px; }
.pay-balance.insufficient { background: #fef0f0; border-color: #fde2e2; }
.balance-row { display: flex; justify-content: space-between; align-items: center; }
.balance-row span { display: flex; align-items: center; gap: 6px; font-size: 14px; }
.balance-value { font-size: 18px; font-weight: 600; color: #67c23a; }
.pay-balance.insufficient .balance-value { color: #f56c6c; }
.balance-warn { margin-top: 8px; font-size: 13px; color: #f56c6c; display: flex; align-items: center; gap: 4px; }

.pay-password-section { border-top: 1px solid #f0f0f0; padding-top: 14px; }
.no-pay-pwd { display: flex; align-items: center; gap: 8px; color: #e6a23c; font-size: 14px; }
.pay-pwd-input label { display: block; font-size: 14px; color: #333; margin-bottom: 8px; font-weight: 500; }

.pay-success { text-align: center; padding: 20px 0; }
.pay-success h3 { margin: 16px 0 8px; color: #333; }
.pay-success p { color: #666; font-size: 14px; }
</style>
