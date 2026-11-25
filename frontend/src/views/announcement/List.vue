<template>
  <div class="page-container">
    <el-card class="search-card" shadow="never">
      <div class="search-area">
        <!-- 标题关键词 -->
        <el-input v-model="query.title" placeholder="公告标题" clearable style="width: 180px" @clear="loadData" />
        <!-- 类型筛选 -->
        <el-select v-model="query.type" placeholder="类型" clearable style="width: 180px" @change="loadData">
          <el-option label="赛事" value="match" />
          <el-option label="通知" value="notice" />
          <el-option label="新闻" value="news" />
        </el-select>
        <!-- 状态筛选 -->
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 180px" @change="loadData">
          <el-option label="草稿" :value="0" />
          <el-option label="待审核" :value="1" />
          <el-option label="已发布" :value="2" />
          <el-option label="已拒绝" :value="3" />
          <el-option label="已下架" :value="4" />
        </el-select>
        <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
        <el-button type="success" @click="handleAdd"><el-icon><Plus /></el-icon>新增</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="index" label="#" />
        <el-table-column prop="title" label="标题" show-overflow-tooltip />
        <el-table-column prop="type" label="类型">
          <template #default="{ row }">
            <el-tag :type="announcementTypeTag(row.type)">
              {{ announcementTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="authorName" label="发布人" />
        <el-table-column prop="viewCount" label="浏览量" />
        <el-table-column label="置顶" width="80" v-if="isAdmin">
          <template #default="{ row }">
            <el-switch :model-value="row.pinned === 1" @change="handleTogglePin(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="annStatusTagType(row.status)">{{ annStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" min-width="240">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button v-if="row.status === 0 || row.status === 3" type="warning" link @click="handleSubmitAudit(row.id)">提交审核</el-button>
            <el-button v-if="row.status === 1 && isAdmin" type="success" link @click="handleAudit(row.id, 2)">审核通过</el-button>
            <el-button v-if="row.status === 1 && isAdmin" type="warning" link @click="handleAudit(row.id, 3)">拒绝</el-button>
            <el-button v-if="row.status === 2" type="info" link @click="handleAudit(row.id, 4)">下架</el-button>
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type">
            <el-option label="赛事" value="match" />
            <el-option label="通知" value="notice" />
            <el-option label="新闻" value="news" />
          </el-select>
        </el-form-item>
        <!-- 封面上传：服务端返回相对路径 -->
        <el-form-item label="封面图片">
          <el-upload action="/api/file/upload" :show-file-list="false" :on-success="handleUploadSuccess">
            <el-image v-if="form.coverImage" :src="filePrefix + form.coverImage" class="cover-preview" />
            <el-button v-else type="primary" plain>上传封面</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="草稿" :value="0" />
            <el-option label="提交审核" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="8" />
        </el-form-item>
        <el-form-item label="指定用户">
          <el-select v-model="form.targetUserIds" multiple filterable placeholder="留空则所有人可见" style="width:100%">
            <el-option v-for="u in allUsers" :key="u.id" :label="u.name || u.username" :value="String(u.id)" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情弹窗 -->
    <el-dialog v-model="viewDialogVisible" :title="viewData.title" width="700px">
      <div class="view-content">
        <div class="view-meta">
          <span>发布人：{{ viewData.authorName }}</span>
          <span>浏览：{{ viewData.viewCount }}</span>
          <span>时间：{{ formatDate(viewData.createTime) }}</span>
        </div>
        <el-image v-if="viewData.coverImage" :src="filePrefix + viewData.coverImage" class="view-cover" />
        <div class="view-body">{{ viewData.content }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../../stores/user'
import request from '../../utils/request'
import { formatDate } from '../../utils/format'

/** 静态文件访问前缀（与后端配置一致） */
const filePrefix = 'http://localhost:8082/files/'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.userInfo?.roleId === 1)
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const viewDialogVisible = ref(false)
const viewData = ref({})

const query = reactive({ pageNum: 1, pageSize: 10, title: '', type: '', status: null })
const form = reactive({ id: null, title: '', content: '', type: 'notice', coverImage: '', authorId: null, status: 0, pinned: 0, targetUserIds: [] })
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

/** 公告类型展示文案 */
const announcementTypeText = (t) => (t === 'match' ? '赛事' : t === 'notice' ? '通知' : '新闻')
/** 标签类型：赛事 danger、通知 primary、新闻 success（避免橙/紫主色） */
const announcementTypeTag = (t) => (t === 'match' ? 'danger' : t === 'notice' ? 'primary' : 'success')

/** 公告状态文案：0草稿 1待审核 2已发布 3已拒绝 4已下架 */
const annStatusText = (s) => ({ 0: '草稿', 1: '待审核', 2: '已发布', 3: '已拒绝', 4: '已下架' }[s] || '未知')
const annStatusTagType = (s) => ({ 0: 'info', 1: 'warning', 2: 'success', 3: 'danger', 4: '' }[s] || 'info')

const allUsers = ref([])
const loadAllUsers = async () => {
  try {
    const res = await request.get('/user/page', { params: { pageNum: 1, pageSize: 1000 } })
    allUsers.value = res.data.list || []
  } catch (_) {}
}

/** 分页查询公告 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/announcement/page', { params: query })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

/** 重置查询 */
const resetQuery = () => {
  query.title = ''
  query.type = ''
  query.status = null
  query.pageNum = 1
  loadData()
}

/** 新增 */
const handleAdd = () => {
  dialogTitle.value = '新增公告'
  Object.assign(form, {
    id: null,
    title: '',
    content: '',
    type: 'notice',
    coverImage: '',
    authorId: userStore.userInfo?.id,
    status: 0,
    pinned: 0,
    targetUserIds: []
  })
  dialogVisible.value = true
}

/** 编辑 */
const handleEdit = (row) => {
  dialogTitle.value = '编辑公告'
  const targetIds = row.targetUserIds ? row.targetUserIds.split(',').filter(Boolean) : []
  Object.assign(form, { ...row, targetUserIds: targetIds })
  dialogVisible.value = true
}

/** 查看详情（拉取最新数据） */
const handleView = async (row) => {
  const res = await request.get(`/announcement/${row.id}`)
  viewData.value = res.data
  viewDialogVisible.value = true
}

/** 封面上传成功 */
const handleUploadSuccess = (res) => {
  if (res.code === 200) form.coverImage = res.data
  else ElMessage.error('上传失败')
}

/** 提交 */
const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (!form.authorId) form.authorId = userStore.userInfo?.id
    const submitData = { ...form, targetUserIds: Array.isArray(form.targetUserIds) ? form.targetUserIds.join(',') : '' }
    if (submitData.id) await request.put('/announcement', submitData)
    else await request.post('/announcement', submitData)
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  })
}

/** 置顶切换（仅管理员） */
const handleTogglePin = async (row) => {
  const newPinned = row.pinned === 1 ? 0 : 1
  await request.put('/announcement', { id: row.id, pinned: newPinned })
  ElMessage.success(newPinned ? '已置顶' : '已取消置顶')
  loadData()
}

/** 提交审核（将草稿/被拒绝的公告改为待审核） */
const handleSubmitAudit = async (id) => {
  await request.put('/announcement', { id, status: 1 })
  ElMessage.success('已提交审核')
  loadData()
}

/** 管理员审核公告（通过/拒绝/下架） */
const handleAudit = (id, status) => {
  const textMap = { 2: '通过', 3: '拒绝', 4: '下架' }
  ElMessageBox.confirm(`确定${textMap[status]}该公告吗？`, '审核确认', { type: 'warning' })
    .then(async () => {
      await request.put('/announcement', { id, status })
      ElMessage.success(`已${textMap[status]}`)
      loadData()
    })
    .catch(() => {})
}

/** 删除 */
const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
    .then(async () => {
      await request.delete(`/announcement/${id}`)
      ElMessage.success('删除成功')
      loadData()
    })
    .catch(() => {})
}

onMounted(() => {
  loadData()
  loadAllUsers()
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
.view-meta {
  display: flex;
  gap: 20px;
  color: #909399;
  font-size: 13px;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}
.cover-preview {
  width: 120px;
  height: 80px;
  object-fit: cover;
}
.view-cover {
  max-width: 100%;
  margin: 16px 0;
}
.view-body {
  white-space: pre-wrap;
  line-height: 1.8;
}
</style>
