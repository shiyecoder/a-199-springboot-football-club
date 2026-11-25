<template>
  <div class="profile-page">
    <el-row :gutter="20">
      <!-- 左侧：头像+余额 -->
      <el-col :span="8">
        <el-card shadow="never" class="avatar-card">
          <div class="avatar-section">
            <el-upload
              action="/api/file/upload"
              :show-file-list="false"
              :on-success="handleAvatarUpload"
              accept="image/*"
              class="avatar-uploader"
            >
              <el-avatar :size="120" :src="avatarUrl || ''" icon="UserFilled" class="avatar-img" />
              <div class="avatar-overlay">
                <el-icon :size="24"><Camera /></el-icon>
                <span>更换头像</span>
              </div>
            </el-upload>
            <h3 class="user-name">{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</h3>
            <el-tag :type="userStore.userInfo?.isMember === 1 ? 'success' : 'info'" size="small">
              {{ userStore.userInfo?.isMember === 1 ? '会员用户' : '普通用户' }}
            </el-tag>
            <div class="user-meta">
              <p><el-icon><User /></el-icon> {{ userStore.userInfo?.username }}</p>
              <p><el-icon><Phone /></el-icon> {{ userStore.userInfo?.phone || '未设置' }}</p>
              <p><el-icon><Message /></el-icon> {{ userStore.userInfo?.email || '未设置' }}</p>
            </div>
          </div>
        </el-card>

        <!-- 余额卡片 -->
        <el-card shadow="never" class="balance-card" v-if="isUser">
          <div class="balance-section">
            <div class="balance-label">账户余额</div>
            <div class="balance-amount">&yen;{{ Number(balance).toFixed(2) }}</div>
            <el-button type="warning" round @click="rechargeVisible = true">
              <el-icon><Coin /></el-icon>充值
            </el-button>
          </div>
          <div class="pay-pwd-status">
            <el-icon><Lock /></el-icon>
            <span>支付密码：{{ hasPayPwd ? '已设置' : '未设置' }}</span>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：信息编辑 -->
      <el-col :span="16">
        <el-card shadow="never">
          <el-tabs v-model="activeTab">
            <!-- 基本信息 -->
            <el-tab-pane label="基本信息" name="info">
              <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="80px" style="max-width: 500px; margin-top: 16px;">
                <el-form-item label="用户名">
                  <el-input :value="userStore.userInfo?.username" disabled />
                </el-form-item>
                <el-form-item label="真实姓名" prop="realName">
                  <el-input v-model="infoForm.realName" />
                </el-form-item>
                <el-form-item label="性别">
                  <el-radio-group v-model="infoForm.gender">
                    <el-radio :label="1">男</el-radio>
                    <el-radio :label="2">女</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="infoForm.phone" />
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="infoForm.email" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleUpdateInfo">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- 修改密码 -->
            <el-tab-pane label="修改密码" name="password">
              <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px" style="max-width: 500px; margin-top: 16px;">
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input v-model="pwdForm.oldPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="pwdForm.newPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="确认新密码" prop="confirmPassword">
                  <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleUpdatePassword">修改密码</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- 支付密码（仅普通用户） -->
            <el-tab-pane v-if="isUser" :label="hasPayPwd ? '修改支付密码' : '设置支付密码'" name="payPassword">
              <el-form ref="payPwdFormRef" :model="payPwdForm" :rules="payPwdRules" label-width="120px" style="max-width: 500px; margin-top: 16px;">
                <el-form-item v-if="hasPayPwd" label="原支付密码" prop="oldPayPassword">
                  <el-input v-model="payPwdForm.oldPayPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="新支付密码" prop="newPayPassword">
                  <el-input v-model="payPwdForm.newPayPassword" type="password" show-password placeholder="至少6位" />
                </el-form-item>
                <el-form-item label="确认支付密码" prop="confirmPayPassword">
                  <el-input v-model="payPwdForm.confirmPayPassword" type="password" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleUpdatePayPassword">{{ hasPayPwd ? '修改支付密码' : '设置支付密码' }}</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>

    <!-- 充值弹窗 -->
    <el-dialog v-model="rechargeVisible" title="" width="500px" destroy-on-close :show-close="false" class="recharge-dialog-wrapper">
      <div class="recharge-dialog">
        <div class="recharge-header">
          <h3><el-icon><Coin /></el-icon> 账户充值</h3>
          <button class="recharge-close" @click="rechargeVisible = false; rechargeStep = 1"><el-icon><Close /></el-icon></button>
        </div>

        <!-- 步骤1：选择金额 -->
        <template v-if="rechargeStep === 1">
          <div class="recharge-balance-bar">
            <span>当前余额</span>
            <span class="rb-amount">&yen;{{ Number(balance).toFixed(2) }}</span>
          </div>
          <div class="recharge-section-title">选择充值金额</div>
          <div class="recharge-presets">
            <div
              v-for="amt in presetAmounts"
              :key="amt.value"
              class="preset-item"
              :class="{ active: rechargeAmount === amt.value }"
              @click="rechargeAmount = amt.value; customAmount = ''"
            >
              <div class="preset-amount">&yen;{{ amt.value }}</div>
              <div v-if="amt.bonus" class="preset-bonus">送&yen;{{ amt.bonus }}</div>
            </div>
          </div>
          <div class="recharge-custom">
            <span class="custom-label">自定义金额</span>
            <el-input
              v-model="customAmount"
              placeholder="输入金额"
              type="number"
              @input="rechargeAmount = null"
            >
              <template #prepend>&yen;</template>
            </el-input>
          </div>
          <div class="recharge-summary">
            <div class="rs-row"><span>充值金额</span><span class="rs-val">&yen;{{ finalRechargeAmount || 0 }}</span></div>
            <div class="rs-row"><span>充值后余额</span><span class="rs-val rs-after">&yen;{{ (Number(balance) + (finalRechargeAmount || 0)).toFixed(2) }}</span></div>
          </div>
        </template>

        <!-- 步骤2：扫码支付 -->
        <template v-if="rechargeStep === 2">
          <div class="qr-pay-section">
            <div class="qr-pay-amount">
              <span>支付金额</span>
              <span class="qr-amount-val">&yen;{{ finalRechargeAmount }}</span>
            </div>
            <div class="qr-pay-methods">
              <div class="qr-method" :class="{ active: payMethod === 'wechat' }" @click="payMethod = 'wechat'; generateQR()">
                <span style="color: #07c160; font-weight: 700; font-size: 16px;">微信支付</span>
              </div>
              <div class="qr-method" :class="{ active: payMethod === 'alipay' }" @click="payMethod = 'alipay'; generateQR()">
                <span style="color: #1677ff; font-weight: 700; font-size: 16px;">支付宝</span>
              </div>
            </div>
            <div class="qr-code-box">
              <img v-if="qrDataUrl" :src="qrDataUrl" class="qr-img" />
              <div v-else class="qr-loading">生成中...</div>
            </div>
            <div class="qr-scan-tip">
              <el-icon><Iphone /></el-icon>
              请使用{{ payMethod === 'wechat' ? '微信' : '支付宝' }}扫描二维码完成支付
            </div>
          </div>
        </template>
      </div>
      <template #footer>
        <div class="recharge-footer">
          <template v-if="rechargeStep === 1">
            <div class="rf-total">实付 <span>&yen;{{ finalRechargeAmount || 0 }}</span></div>
            <el-button type="warning" size="large" :disabled="!finalRechargeAmount || finalRechargeAmount <= 0" @click="goToPayStep" class="rf-btn">
              去支付
            </el-button>
          </template>
          <template v-else>
            <el-button @click="rechargeStep = 1">返回修改</el-button>
            <el-button type="success" size="large" :loading="recharging" @click="handleRecharge" class="rf-btn">
              <el-icon><CircleCheckFilled /></el-icon> 我已完成支付
            </el-button>
          </template>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import request from '../utils/request'
import QRCode from 'qrcode'

const userStore = useUserStore()
const activeTab = ref('info')
const infoFormRef = ref(null)
const pwdFormRef = ref(null)
const payPwdFormRef = ref(null)
const rechargeVisible = ref(false)
const recharging = ref(false)
const balance = ref(0)
const hasPayPwd = ref(false)
const rechargeAmount = ref(100)
const customAmount = ref('')
const rechargeStep = ref(1)
const qrDataUrl = ref('')
const payMethod = ref('wechat')
const presetAmounts = [
  { value: 50, bonus: 0 },
  { value: 100, bonus: 5 },
  { value: 200, bonus: 15 },
  { value: 500, bonus: 50 },
  { value: 1000, bonus: 120 },
  { value: 2000, bonus: 300 }
]

const isUser = computed(() => userStore.userInfo?.roleId === 3)

const avatarUrl = computed(() => {
  if (!userStore.userInfo?.avatar) return ''
  return 'http://localhost:8082/files/' + userStore.userInfo.avatar
})

const finalRechargeAmount = computed(() => {
  if (rechargeAmount.value) return rechargeAmount.value
  const v = parseFloat(customAmount.value)
  return isNaN(v) || v <= 0 ? 0 : v
})

const infoForm = reactive({ realName: '', gender: 1, phone: '', email: '' })
const infoRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) callback(new Error('两次密码输入不一致'))
  else callback()
}
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请再次输入新密码', trigger: 'blur' }, { validator: validateConfirm, trigger: 'blur' }]
}

const payPwdForm = reactive({ oldPayPassword: '', newPayPassword: '', confirmPayPassword: '' })
const validatePayConfirm = (rule, value, callback) => {
  if (value !== payPwdForm.newPayPassword) callback(new Error('两次密码输入不一致'))
  else callback()
}
const payPwdRules = computed(() => {
  const rules = {
    newPayPassword: [{ required: true, message: '请输入支付密码', trigger: 'blur' }, { min: 6, message: '至少6位', trigger: 'blur' }],
    confirmPayPassword: [{ required: true, message: '请再次输入', trigger: 'blur' }, { validator: validatePayConfirm, trigger: 'blur' }]
  }
  if (hasPayPwd.value) {
    rules.oldPayPassword = [{ required: true, message: '请输入原支付密码', trigger: 'blur' }]
  }
  return rules
})

const loadBalance = async () => {
  if (userStore.userInfo?.id) {
    try {
      const res = await request.get(`/user/balance/${userStore.userInfo.id}`)
      balance.value = res.data
      userStore.setBalance(res.data)
    } catch (e) { /* ignore */ }
  }
}

const checkPayPassword = async () => {
  if (userStore.userInfo?.id) {
    try {
      const res = await request.get(`/user/hasPayPassword/${userStore.userInfo.id}`)
      hasPayPwd.value = res.data
    } catch (e) { hasPayPwd.value = false }
  }
}

const handleAvatarUpload = async (res) => {
  if (res.code === 200) {
    const avatarPath = res.data
    await request.put('/user/avatar', { id: userStore.userInfo.id, avatar: avatarPath })
    userStore.updateAvatar(avatarPath)
    ElMessage.success('头像更新成功')
  } else {
    ElMessage.error('上传失败')
  }
}

const handleUpdateInfo = () => {
  infoFormRef.value.validate(async (valid) => {
    if (!valid) return
    await request.put('/user', { id: userStore.userInfo.id, ...infoForm })
    const updatedUser = { ...userStore.userInfo, ...infoForm }
    userStore.setUser(updatedUser)
    ElMessage.success('信息更新成功')
  })
}

const handleUpdatePassword = () => {
  pwdFormRef.value.validate(async (valid) => {
    if (!valid) return
    await request.put('/user/password', {
      id: String(userStore.userInfo.id),
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
  })
}

const handleUpdatePayPassword = () => {
  payPwdFormRef.value.validate(async (valid) => {
    if (!valid) return
    if (hasPayPwd.value) {
      await request.put('/user/payPassword', {
        id: String(userStore.userInfo.id),
        oldPayPassword: payPwdForm.oldPayPassword,
        newPayPassword: payPwdForm.newPayPassword
      })
    } else {
      await request.post('/user/payPassword', {
        id: String(userStore.userInfo.id),
        payPassword: payPwdForm.newPayPassword
      })
    }
    ElMessage.success(hasPayPwd.value ? '支付密码修改成功' : '支付密码设置成功')
    hasPayPwd.value = true
    payPwdForm.oldPayPassword = ''
    payPwdForm.newPayPassword = ''
    payPwdForm.confirmPayPassword = ''
  })
}

const handleRecharge = async () => {
  const amount = finalRechargeAmount.value
  if (!amount || amount <= 0) return
  const bonus = rechargeAmount.value ? (presetAmounts.find(a => a.value === rechargeAmount.value)?.bonus || 0) : 0
  const totalAmount = amount + bonus
  recharging.value = true
  try {
    await request.post('/user/rechargeBalance', {
      id: String(userStore.userInfo.id),
      amount: String(totalAmount)
    })
    ElMessage.success(`充值成功！¥${totalAmount} 已到账${bonus > 0 ? '（含赠送¥' + bonus + '）' : ''}`)
    rechargeVisible.value = false
    rechargeStep.value = 1
    await loadBalance()
  } finally {
    recharging.value = false
  }
}

const generateQR = async () => {
  const text = `${payMethod.value === 'wechat' ? 'wxp' : 'https://qr.alipay.com'}://pay?amount=${finalRechargeAmount.value}&t=${Date.now()}`
  try {
    qrDataUrl.value = await QRCode.toDataURL(text, {
      width: 200,
      margin: 2,
      color: { dark: '#333333', light: '#ffffff' }
    })
  } catch (e) { /* ignore */ }
}

const goToPayStep = () => {
  rechargeStep.value = 2
  generateQR()
}

onMounted(() => {
  if (userStore.userInfo) {
    infoForm.realName = userStore.userInfo.realName || ''
    infoForm.gender = userStore.userInfo.gender || 1
    infoForm.phone = userStore.userInfo.phone || ''
    infoForm.email = userStore.userInfo.email || ''
  }
  if (isUser.value) {
    loadBalance()
    checkPayPassword()
  }
})
</script>

<style scoped>
.profile-page { max-width: 1000px; }
.avatar-card :deep(.el-card__body) { padding: 30px; }
.avatar-section { display: flex; flex-direction: column; align-items: center; gap: 12px; }
.avatar-uploader { position: relative; cursor: pointer; }
.avatar-img { border: 3px solid #e4e7ed; }
.avatar-overlay { position: absolute; top: 0; left: 0; width: 120px; height: 120px; border-radius: 50%; background: rgba(0,0,0,0.5); display: flex; flex-direction: column; align-items: center; justify-content: center; color: #fff; font-size: 12px; opacity: 0; transition: opacity 0.3s; gap: 4px; }
.avatar-uploader:hover .avatar-overlay { opacity: 1; }
.user-name { font-size: 18px; color: #1a1a2e; margin: 0; }
.user-meta { width: 100%; margin-top: 12px; padding-top: 12px; border-top: 1px solid #f0f2f5; }
.user-meta p { display: flex; align-items: center; gap: 8px; font-size: 13px; color: #666; margin: 8px 0; }

.balance-card { margin-top: 16px; }
.balance-card :deep(.el-card__body) { padding: 24px; }
.balance-section { text-align: center; }
.balance-label { font-size: 14px; color: #909399; margin-bottom: 4px; }
.balance-amount { font-size: 32px; font-weight: 700; color: #e6a23c; margin-bottom: 16px; }
.pay-pwd-status { display: flex; align-items: center; gap: 6px; justify-content: center; margin-top: 16px; padding-top: 12px; border-top: 1px solid #f0f2f5; font-size: 13px; color: #909399; }

.recharge-dialog-wrapper :deep(.el-dialog__header) { display: none; }
.recharge-dialog-wrapper :deep(.el-dialog__body) { padding: 0; }
.recharge-dialog-wrapper :deep(.el-dialog__footer) { padding: 0; }
.recharge-dialog-wrapper :deep(.el-dialog) { border-radius: 12px; overflow: hidden; }
.recharge-dialog { padding: 0; }
.recharge-header { display: flex; justify-content: space-between; align-items: center; padding: 18px 24px; background: linear-gradient(135deg, #e6a23c, #f0c040); color: #fff; }
.recharge-header h3 { margin: 0; font-size: 18px; display: flex; align-items: center; gap: 8px; }
.recharge-close { background: none; border: none; color: rgba(255,255,255,0.7); cursor: pointer; padding: 4px; border-radius: 50%; }
.recharge-close:hover { color: #fff; background: rgba(255,255,255,0.15); }
.recharge-balance-bar { display: flex; justify-content: space-between; align-items: center; padding: 14px 24px; background: #fffbf0; border-bottom: 1px solid #f5ecd5; }
.recharge-balance-bar span { font-size: 14px; color: #666; }
.rb-amount { font-size: 22px !important; font-weight: 700; color: #e6a23c !important; }
.recharge-section-title { padding: 16px 24px 8px; font-size: 14px; font-weight: 600; color: #333; }
.recharge-presets { display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px; padding: 0 24px; }
.preset-item { text-align: center; padding: 14px 8px; border: 2px solid #e4e7ed; border-radius: 10px; cursor: pointer; transition: all 0.2s; position: relative; }
.preset-item:hover { border-color: #e6a23c; }
.preset-item.active { border-color: #e6a23c; background: #fdf6ec; }
.preset-amount { font-size: 18px; font-weight: 700; color: #333; }
.preset-item.active .preset-amount { color: #e6a23c; }
.preset-bonus { font-size: 11px; color: #f56c6c; margin-top: 4px; font-weight: 500; }
.recharge-custom { padding: 12px 24px; }
.custom-label { font-size: 13px; color: #909399; margin-bottom: 6px; display: block; }
.recharge-summary { padding: 12px 24px 16px; }
.rs-row { display: flex; justify-content: space-between; padding: 6px 0; font-size: 14px; color: #666; }
.rs-val { font-weight: 600; color: #333; }
.rs-after { color: #67c23a; }
.recharge-footer { display: flex; justify-content: space-between; align-items: center; padding: 14px 24px; background: #fafafa; border-top: 1px solid #f0f0f0; }
.rf-total { font-size: 14px; color: #666; }
.rf-total span { font-size: 22px; font-weight: 700; color: #e6a23c; }
.rf-btn { min-width: 140px; border-radius: 8px; }

/* QR code payment styles */
.qr-pay-section { padding: 16px 24px; text-align: center; }
.qr-pay-amount { display: flex; justify-content: center; align-items: baseline; gap: 8px; margin-bottom: 16px; }
.qr-pay-amount span:first-child { font-size: 14px; color: #666; }
.qr-amount-val { font-size: 32px; font-weight: 700; color: #e6a23c; }
.qr-pay-methods { display: flex; justify-content: center; gap: 16px; margin-bottom: 20px; }
.qr-method { padding: 8px 24px; border: 2px solid #e4e7ed; border-radius: 8px; cursor: pointer; transition: all 0.2s; }
.qr-method:hover { border-color: #c0c4cc; }
.qr-method.active { border-color: #409eff; background: #f0f9ff; }
.qr-code-box { display: flex; justify-content: center; margin-bottom: 16px; }
.qr-img { width: 200px; height: 200px; border: 1px solid #e4e7ed; border-radius: 8px; padding: 8px; }
.qr-loading { width: 200px; height: 200px; display: flex; align-items: center; justify-content: center; border: 1px dashed #c0c4cc; border-radius: 8px; color: #909399; }
.qr-scan-tip { display: flex; align-items: center; justify-content: center; gap: 6px; font-size: 14px; color: #666; padding: 8px 0; }
</style>
