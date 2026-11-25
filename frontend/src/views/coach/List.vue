<template>
  <div class="page-container">
    <el-card class="search-card" shadow="never">
      <div class="search-area">
        <!-- 教练姓名模糊查询 -->
        <el-input v-model="query.name" placeholder="教练姓名" clearable style="width: 180px" @clear="loadData" />
        <!-- 在职状态筛选 -->
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 180px" @change="loadData">
          <el-option label="在职" :value="1" />
          <el-option label="离职" :value="0" />
        </el-select>
        <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
        <el-button type="success" @click="handleAdd"><el-icon><Plus /></el-icon>新增</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="index" label="#" />
        <el-table-column prop="name" label="姓名" />
        <el-table-column label="照片">
          <template #default="{ row }">
            <el-avatar v-if="row.photo" :src="filePrefix + row.photo" :size="40" />
            <el-avatar v-else icon="Avatar" :size="40" />
          </template>
        </el-table-column>
        <el-table-column prop="speciality" label="擅长领域" />
        <el-table-column prop="certificate" label="资质证书" />
        <el-table-column prop="experience" label="执教年限" />
        <el-table-column prop="phone" label="联系电话" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '在职' : '离职' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" fixed="right">
          <template #default="{ row }">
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="550px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="擅长领域"><el-input v-model="form.speciality" /></el-form-item>
        <el-form-item label="资质证书"><el-input v-model="form.certificate" /></el-form-item>
        <el-form-item label="执教年限"><el-input-number v-model="form.experience" :min="0" :max="50" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.phone" /></el-form-item>
        <!-- 照片上传：服务端返回相对路径 -->
        <el-form-item label="照片">
          <el-upload action="/api/file/upload" :show-file-list="false" :on-success="handleUploadSuccess">
            <el-avatar v-if="form.photo" :src="filePrefix + form.photo" :size="80" />
            <el-button v-else type="primary" plain>上传照片</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="在职" :value="1" />
            <el-option label="离职" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="简介"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'
import { formatDate } from '../../utils/format'

/** 静态文件访问前缀（与后端配置一致） */
const filePrefix = 'http://localhost:8082/files/'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)

const query = reactive({ pageNum: 1, pageSize: 10, name: '', status: null })
const form = reactive({
  id: null,
  name: '',
  speciality: '',
  certificate: '',
  experience: null,
  photo: '',
  phone: '',
  status: 1,
  description: ''
})
const rules = { name: [{ required: true, message: '请输入姓名', trigger: 'blur' }] }

/** 分页查询教练列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/coach/page', { params: query })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

/** 重置查询条件并重新加载 */
const resetQuery = () => {
  query.name = ''
  query.status = null
  query.pageNum = 1
  loadData()
}

/** 打开新增弹窗 */
const handleAdd = () => {
  dialogTitle.value = '新增教练'
  Object.assign(form, {
    id: null,
    name: '',
    speciality: '',
    certificate: '',
    experience: null,
    photo: '',
    phone: '',
    status: 1,
    description: ''
  })
  dialogVisible.value = true
}

/** 打开编辑弹窗 */
const handleEdit = (row) => {
  dialogTitle.value = '编辑教练'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

/** 上传成功：写入照片相对路径 */
const handleUploadSuccess = (res) => {
  if (res.code === 200) form.photo = res.data
  else ElMessage.error('上传失败')
}

/** 提交新增或编辑 */
const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.id) await request.put('/coach', form)
    else await request.post('/coach', form)
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  })
}

/** 删除教练 */
const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
    .then(async () => {
      await request.delete(`/coach/${id}`)
      ElMessage.success('删除成功')
      loadData()
    })
    .catch(() => {})
}

onMounted(() => loadData())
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
</style>
