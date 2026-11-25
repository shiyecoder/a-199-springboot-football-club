<template>
  <div class="page">
    <div class="left-panel" :style="{ backgroundImage: `url(${bgUrl})` }">
      <div class="brand-area">
        <div class="brand-badge">FC</div>
        <h1>足球俱乐部管理系统</h1>
        <p>Football Club Management System</p>
      </div>
    </div>
    <div class="right-panel">
      <!-- 注册成功页面 -->
      <div v-if="registerSuccess" class="form-wrapper success-page">
        <div class="success-icon-wrap">
          <el-icon :size="56" color="#67c23a"><CircleCheckFilled /></el-icon>
        </div>
        <h2>注册成功！</h2>
        <p class="desc">您的账号已提交，请等待管理员审核通过后登录</p>
        <div class="success-info">
          <div class="si-row"><span>用户名</span><span>{{ form.username }}</span></div>
          <div class="si-row"><span>姓名</span><span>{{ form.realName }}</span></div>
          <div class="si-row"><span>手机号</span><span>{{ form.phone }}</span></div>
        </div>
        <el-button type="primary" size="large" class="submit-btn" @click="$router.push('/login')">返回登录</el-button>
      </div>
      <!-- 注册表单 -->
      <div v-else class="form-wrapper">
        <h2>创建账号</h2>
        <p class="desc">填写以下信息完成注册</p>
        <el-form ref="formRef" :model="form" :rules="rules" class="auth-form" @submit.prevent>
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名（至少3位）" size="large" prefix-icon="User" />
          </el-form-item>
          <div class="form-row">
            <el-form-item prop="password" class="row-item">
              <el-input v-model="form.password" type="password" placeholder="密码" size="large" prefix-icon="Lock" show-password />
            </el-form-item>
            <el-form-item prop="confirmPassword" class="row-item">
              <el-input v-model="form.confirmPassword" type="password" placeholder="确认密码" size="large" prefix-icon="Lock" show-password />
            </el-form-item>
          </div>
          <!-- 密码强度指示 -->
          <div v-if="form.password" class="password-strength">
            <span class="ps-label">密码强度：</span>
            <div class="ps-bars">
              <div class="ps-bar" :style="{ background: passwordStrength.level >= 1 ? passwordStrength.color : '#e4e7ed' }"></div>
              <div class="ps-bar" :style="{ background: passwordStrength.level >= 2 ? passwordStrength.color : '#e4e7ed' }"></div>
              <div class="ps-bar" :style="{ background: passwordStrength.level >= 3 ? passwordStrength.color : '#e4e7ed' }"></div>
            </div>
            <span class="ps-text" :style="{ color: passwordStrength.color }">{{ passwordStrength.text }}</span>
          </div>
          <el-form-item prop="realName">
            <el-input v-model="form.realName" placeholder="真实姓名" size="large" prefix-icon="UserFilled" />
          </el-form-item>
          <el-form-item prop="phone">
            <el-input v-model="form.phone" placeholder="手机号（11位）" size="large" prefix-icon="Phone" maxlength="11" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" :loading="loading" class="submit-btn" @click="handleRegister">注 册</el-button>
          </el-form-item>
        </el-form>
        <div class="switch-link">
          <span>已有账号？</span>
          <el-link type="primary" :underline="false" @click="$router.push('/login')">返回登录</el-link>
        </div>
      </div>
      <div class="footer-text">© 2026 Football Club Management System</div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import bgUrl from '../assets/login-bg.jpg'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', password: '', confirmPassword: '', realName: '', phone: '' })

/** 密码强度检测 */
const passwordStrength = computed(() => {
  const pwd = form.password
  if (!pwd) return { level: 0, text: '', color: '' }
  let score = 0
  if (pwd.length >= 6) score++
  if (pwd.length >= 10) score++
  if (/[a-z]/.test(pwd) && /[A-Z]/.test(pwd)) score++
  if (/\d/.test(pwd)) score++
  if (/[^a-zA-Z0-9]/.test(pwd)) score++
  if (score <= 1) return { level: 1, text: '弱', color: '#f56c6c' }
  if (score <= 3) return { level: 2, text: '中', color: '#e6a23c' }
  return { level: 3, text: '强', color: '#67c23a' }
})

const validatePhone = (rule, value, callback) => {
  if (!value) return callback(new Error('请输入手机号'))
  if (!/^1[3-9]\d{9}$/.test(value)) return callback(new Error('请输入正确的11位手机号'))
  callback()
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) callback(new Error('两次密码输入不一致'))
  else callback()
}

const validatePasswordStrength = (rule, value, callback) => {
  if (!value) return callback(new Error('请输入密码'))
  if (value.length < 6) return callback(new Error('密码至少6位'))
  if (passwordStrength.value.level < 2) return callback(new Error('密码强度太弱，建议包含大小写字母和数字'))
  callback()
}

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }, { min: 3, message: '用户名至少3位', trigger: 'blur' }],
  password: [{ required: true, validator: validatePasswordStrength, trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请再次输入密码', trigger: 'blur' }, { validator: validateConfirmPassword, trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [{ required: true, validator: validatePhone, trigger: 'blur' }]
}

const registerSuccess = ref(false)

const handleRegister = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await request.post('/user/register', form)
      registerSuccess.value = true
    } catch (e) {} finally { loading.value = false }
  })
}
</script>

<style scoped>
.page {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.left-panel {
  flex: 1;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  position: relative;
  display: flex;
  align-items: flex-end;
  padding: 60px;
}

.left-panel::after {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(0,0,0,.55) 0%, rgba(0,0,0,.15) 50%, rgba(0,0,0,.25) 100%);
}

.brand-area {
  position: relative;
  z-index: 1;
  color: #fff;
}

.brand-badge {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  background: rgba(255,255,255,.15);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,.25);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  font-weight: 800;
  letter-spacing: 1px;
  margin-bottom: 20px;
}

.brand-area h1 {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 8px;
  line-height: 1.3;
}

.brand-area p {
  font-size: 14px;
  opacity: .65;
  margin: 0;
  letter-spacing: .5px;
}

.right-panel {
  width: 520px;
  flex-shrink: 0;
  background: #fff;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 50px 60px;
  position: relative;
}

.form-wrapper {
  width: 100%;
  max-width: 400px;
}

.form-wrapper h2 {
  font-size: 26px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 8px;
}

.form-wrapper .desc {
  font-size: 14px;
  color: #888;
  margin: 0 0 32px;
}

.form-row {
  display: flex;
  gap: 12px;
}

.form-row .row-item {
  flex: 1;
}

.auth-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.auth-form :deep(.el-input__wrapper) {
  border-radius: 6px;
  box-shadow: 0 0 0 1px #dcdfe6 inset;
  padding: 4px 12px;
}

.auth-form :deep(.el-input__wrapper:hover),
.auth-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #1a4a6e inset;
}

.submit-btn {
  width: 100%;
  border-radius: 6px;
  font-size: 15px;
  height: 44px;
  background: #1a4a6e;
  border-color: #1a4a6e;
}

.submit-btn:hover,
.submit-btn:focus {
  background: #245d85;
  border-color: #245d85;
}

.switch-link {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #888;
}

.switch-link .el-link {
  font-size: 14px;
  margin-left: 4px;
  color: #1a4a6e;
}

.footer-text {
  position: absolute;
  bottom: 30px;
  font-size: 12px;
  color: #c0c0c0;
}

.password-strength {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: -12px 0 12px 0;
  padding-left: 2px;
}
.ps-label { font-size: 12px; color: #888; white-space: nowrap; }
.ps-bars { display: flex; gap: 4px; }
.ps-bar { width: 40px; height: 4px; border-radius: 2px; transition: background 0.3s; }
.ps-text { font-size: 12px; font-weight: 600; }

.success-page { text-align: center; }
.success-icon-wrap { margin-bottom: 16px; }
.success-page h2 { color: #333; margin: 0 0 8px; }
.success-info { background: #f5f7fa; border-radius: 8px; padding: 16px 20px; margin: 20px 0; text-align: left; }
.si-row { display: flex; justify-content: space-between; padding: 8px 0; font-size: 14px; color: #666; }
.si-row + .si-row { border-top: 1px solid #ebeef5; }
.si-row span:last-child { color: #333; font-weight: 500; }
</style>
