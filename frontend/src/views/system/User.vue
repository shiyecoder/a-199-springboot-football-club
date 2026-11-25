<template>
  <div class="page-container">
    <!-- 搜索区域：用户名、姓名、角色、状态筛选 -->
    <el-card class="search-card" shadow="never">
      <div class="search-area">
        <el-input v-model="query.username" placeholder="用户名" clearable style="width: 180px" @clear="loadData" />
        <el-input v-model="query.realName" placeholder="真实姓名" clearable style="width: 180px" @clear="loadData" />
        <el-select v-model="query.roleId" class="search-select" placeholder="角色" clearable @change="loadData">
          <el-option v-for="r in roleList" :key="r.id" :label="r.roleName" :value="r.id" />
        </el-select>
        <el-select v-model="query.status" class="search-select" placeholder="状态" clearable @change="loadData">
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="0" />
          <el-option label="待审核" :value="2" />
          <el-option label="已拒绝" :value="3" />
        </el-select>
        <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
        <el-button type="success" @click="handleAdd"><el-icon><Plus /></el-icon>新增</el-button>
      </div>
    </el-card>

    <!-- 用户列表表格（分页） -->
    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="index" label="#" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column label="头像">
          <template #default="{ row }">
            <el-avatar v-if="row.avatar" :src="FILE_URL_PREFIX + row.avatar" :size="36" />
            <el-avatar v-else :size="36"><el-icon><UserFilled /></el-icon></el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="gender" label="性别">
          <template #default="{ row }">{{ row.gender === 1 ? '男' : row.gender === 2 ? '女' : '未知' }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="roleName" label="角色" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isMember" label="会员">
          <template #default="{ row }">
            <el-tag v-if="row.isMember === 1" type="success">会员</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" min-width="200">
          <template #default="{ row }">
            <el-button v-if="row.status === 2" type="success" link @click="handleAudit(row.id, 1)">通过</el-button>
            <el-button v-if="row.status === 2" type="warning" link @click="handleAudit(row.id, 3)">拒绝</el-button>
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="550px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="头像">
          <!-- 使用上传组件，禁止手动输入 URL -->
          <div class="avatar-upload-row">
            <el-upload
              class="avatar-uploader"
              :show-file-list="false"
              accept="image/*"
              :http-request="handleAvatarUpload"
            >
              <el-avatar v-if="form.avatar" :src="FILE_URL_PREFIX + form.avatar" :size="72" />
              <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
            </el-upload>
            <span class="upload-tip">支持 jpg/png，点击上传</span>
          </div>
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" class="form-select-wide" placeholder="请选择角色">
            <el-option v-for="r in roleList" :key="r.id" :label="r.roleName" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, UserFilled } from '@element-plus/icons-vue'
import request from '../../utils/request'
import { formatDate } from '../../utils/format'

/** 静态资源访问前缀（与后端文件服务一致） */
const FILE_URL_PREFIX = 'http://localhost:8082/files/'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const roleList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)

const query = reactive({ pageNum: 1, pageSize: 10, username: '', realName: '', roleId: null, status: null })
const form = reactive({
  id: null,
  username: '',
  password: '',
  realName: '',
  gender: 1,
  phone: '',
  email: '',
  roleId: null,
  status: 1,
  avatar: ''
})

/** 编辑时密码非必填 */
const rules = computed(() => ({
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: form.id ? [] : [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}))

/** 分页查询用户 */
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

/** 下拉：全部角色 */
const loadRoles = async () => {
  const res = await request.get('/role/all')
  roleList.value = res.data
}

const resetQuery = () => {
  query.username = ''
  query.realName = ''
  query.roleId = null
  query.status = null
  query.pageNum = 1
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增用户'
  Object.assign(form, {
    id: null,
    username: '',
    password: '',
    realName: '',
    gender: 1,
    phone: '',
    email: '',
    roleId: null,
    status: 1,
    avatar: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑用户'
  Object.assign(form, { ...row, password: '' })
  dialogVisible.value = true
}

/** 头像上传：走统一 request，路径为 /api/file/upload */
const handleAvatarUpload = async (options) => {
  const fd = new FormData()
  fd.append('file', options.file)
  try {
    const res = await request.post('/file/upload', fd, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    const path = typeof res.data === 'string' ? res.data : res.data?.path || res.data?.url || ''
    form.avatar = path || form.avatar
    ElMessage.success('上传成功')
    options.onSuccess(res)
  } catch (e) {
    options.onError(e)
  }
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.id) {
      await request.put('/user', form)
    } else {
      await request.post('/user', form)
    }
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  })
}

/** 用户状态文本 */
const statusText = (s) => {
  const map = { 0: '禁用', 1: '正常', 2: '待审核', 3: '已拒绝' }
  return map[s] || '未知'
}
const statusTagType = (s) => {
  const map = { 0: 'danger', 1: 'success', 2: 'warning', 3: 'info' }
  return map[s] || 'info'
}

/** 审核用户 */
const handleAudit = (id, status) => {
  const text = status === 1 ? '通过' : '拒绝'
  ElMessageBox.confirm(`确定${text}该用户的注册申请吗？`, '审核确认', { type: 'warning' })
    .then(async () => {
      await request.put('/user/audit', { id, status })
      ElMessage.success(`已${text}`)
      loadData()
    })
    .catch(() => {})
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该用户吗？', '提示', { type: 'warning' })
    .then(async () => {
      await request.delete(`/user/${id}`)
      ElMessage.success('删除成功')
      loadData()
    })
    .catch(() => {})
}

onMounted(() => {
  loadData()
  loadRoles()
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
/* 搜索区下拉宽度，避免过窄 */
.search-select {
  width: 160px;
}
.table-card :deep(.el-card__body) {
  padding: 16px;
}
.pagination-wrap {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
.form-select-wide {
  width: 100%;
}
.avatar-upload-row {
  display: flex;
  align-items: center;
  gap: 12px;
}
.avatar-uploader :deep(.el-upload) {
  border: 1px dashed var(--el-color-primary-light-5);
  border-radius: 8px;
  cursor: pointer;
  overflow: hidden;
  background: #f5fafb;
}
.avatar-uploader-icon {
  font-size: 28px;
  color: var(--el-color-primary);
  width: 72px;
  height: 72px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.upload-tip {
  font-size: 12px;
  color: #606266;
}
</style>
