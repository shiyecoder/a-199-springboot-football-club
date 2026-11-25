<template>
  <div class="page">
    <div class="bg-effects"></div>
    <div class="login-card">
      <div class="card-top">
        <div class="club-badge">
          <el-icon :size="32" color="#22c55e"><Football /></el-icon>
        </div>
        <h1>足球俱乐部管理系统</h1>
        <p>Football Club Management System</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" class="auth-form" @submit.prevent>
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" size="large" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" size="large" prefix-icon="Lock" show-password @keyup.enter="handleLogin" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" class="submit-btn" @click="handleLogin">登 录</el-button>
        </el-form-item>
      </el-form>

      <div class="switch-link">
        <span>还没有账号？</span>
        <el-link type="primary" :underline="false" @click="$router.push('/register')">立即注册</el-link>
      </div>
    </div>
    <div class="footer-text">© 2026 Football Club Management System</div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import request from '../utils/request'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await request.post('/user/login', form)
      userStore.setUser(res.data)
      const menuRes = await request.get(`/menu/role/${res.data.roleId}`)
      userStore.setMenuList(menuRes.data)
      ElMessage.success('登录成功')
      router.push('/')
    } catch (e) {
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #0a0e1a;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.bg-effects {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(ellipse at 30% 40%, rgba(34, 197, 94, 0.06) 0%, transparent 50%),
    radial-gradient(ellipse at 70% 60%, rgba(15, 23, 42, 0.8) 0%, transparent 50%),
    radial-gradient(ellipse at 50% 90%, rgba(34, 197, 94, 0.04) 0%, transparent 40%);
}

.login-card {
  position: relative;
  width: 420px;
  background: rgba(15, 23, 42, 0.9);
  backdrop-filter: blur(20px);
  border: 1px solid #1e293b;
  border-radius: 16px;
  padding: 48px 40px 36px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
}

.card-top {
  text-align: center;
  margin-bottom: 36px;
}

.club-badge {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  background: rgba(34, 197, 94, 0.1);
  border: 1px solid rgba(34, 197, 94, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
}

.card-top h1 {
  font-size: 20px;
  font-weight: 700;
  color: #e2e8f0;
  margin: 0 0 6px;
  letter-spacing: 2px;
}

.card-top p {
  font-size: 11px;
  color: #475569;
  letter-spacing: 2px;
}

.auth-form :deep(.el-form-item) {
  margin-bottom: 22px;
}

.auth-form :deep(.el-input__wrapper) {
  background: rgba(30, 41, 59, 0.6);
  border-radius: 8px;
  box-shadow: 0 0 0 1px #334155 inset;
  padding: 4px 12px;
  transition: all 0.2s;
}

.auth-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #475569 inset;
}

.auth-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #22c55e inset;
  background: rgba(30, 41, 59, 0.8);
}

.auth-form :deep(.el-input__inner) {
  color: #e2e8f0;
}

.auth-form :deep(.el-input__inner::placeholder) {
  color: #475569;
}

.auth-form :deep(.el-input__prefix .el-icon) {
  color: #475569;
}

.submit-btn {
  width: 100%;
  border-radius: 8px;
  font-size: 15px;
  height: 44px;
  letter-spacing: 6px;
  background: #22c55e;
  border-color: #22c55e;
}

.submit-btn:hover,
.submit-btn:focus {
  background: #16a34a;
  border-color: #16a34a;
  box-shadow: 0 4px 20px rgba(34, 197, 94, 0.3);
}

.switch-link {
  text-align: center;
  margin-top: 24px;
  font-size: 13px;
  color: #475569;
}

.switch-link .el-link {
  font-size: 13px;
  color: #22c55e;
}

.footer-text {
  position: absolute;
  bottom: 24px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.12);
}
</style>
