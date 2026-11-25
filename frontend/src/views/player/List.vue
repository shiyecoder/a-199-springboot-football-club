<template>
  <div class="page-container">
    <el-card class="search-card" shadow="never">
      <div class="search-area">
        <!-- 球员姓名模糊查询 -->
        <el-input v-model="query.name" placeholder="球员姓名" clearable style="width: 180px" @clear="loadData" />
        <!-- 场上位置筛选 -->
        <el-select v-model="query.position" placeholder="场上位置" clearable style="width: 180px" @change="loadData">
          <el-option label="前锋" value="前锋" />
          <el-option label="中场" value="中场" />
          <el-option label="后卫" value="后卫" />
          <el-option label="守门员" value="守门员" />
        </el-select>
        <!-- 在队状态筛选 -->
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 180px" @change="loadData">
          <el-option label="在队" :value="1" />
          <el-option label="离队" :value="0" />
          <el-option label="受伤" :value="2" />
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
            <el-avatar v-if="row.photo" :src="filePrefix + row.photo" :size="40" shape="square" />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="jerseyNumber" label="球衣号" />
        <el-table-column prop="position" label="位置" />
        <el-table-column prop="age" label="年龄" />
        <el-table-column prop="height" label="身高(cm)" />
        <el-table-column prop="weight" label="体重(kg)" />
        <el-table-column prop="nationality" label="国籍" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'warning' : 'info'">
              {{ row.status === 1 ? '在队' : row.status === 2 ? '受伤' : '离队' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="加入日期">
          <template #default="{ row }">{{ formatDay(row.joinDate) }}</template>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="650px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="球衣号码"><el-input-number v-model="form.jerseyNumber" :min="1" :max="99" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="位置" prop="position">
              <el-select v-model="form.position" placeholder="请选择">
                <el-option label="前锋" value="前锋" />
                <el-option label="中场" value="中场" />
                <el-option label="后卫" value="后卫" />
                <el-option label="守门员" value="守门员" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="年龄"><el-input-number v-model="form.age" :min="10" :max="50" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="身高(cm)"><el-input-number v-model="form.height" :precision="2" :min="100" :max="220" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="体重(kg)"><el-input-number v-model="form.weight" :precision="2" :min="40" :max="130" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="国籍"><el-input v-model="form.nationality" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-select v-model="form.status">
                <el-option label="在队" :value="1" />
                <el-option label="离队" :value="0" />
                <el-option label="受伤" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="加入日期"><el-date-picker v-model="form.joinDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="合同到期"><el-date-picker v-model="form.contractEndDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item>
          </el-col>
        </el-row>
        <!-- 照片上传：服务端返回相对路径，列表与表单展示时拼接静态资源前缀 -->
        <el-form-item label="球员照片">
          <el-upload action="/api/file/upload" :show-file-list="false" :on-success="handleUploadSuccess">
            <el-avatar v-if="form.photo" :src="filePrefix + form.photo" :size="80" shape="square" />
            <el-button v-else type="primary" plain>上传照片</el-button>
          </el-upload>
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
import { formatDate, formatDay } from '../../utils/format'

/** 静态文件访问前缀（与后端配置一致） */
const filePrefix = 'http://localhost:8082/files/'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)

const query = reactive({ pageNum: 1, pageSize: 10, name: '', position: '', status: null })
const form = reactive({
  id: null,
  name: '',
  jerseyNumber: null,
  position: '',
  age: null,
  height: null,
  weight: null,
  nationality: '中国',
  photo: '',
  status: 1,
  joinDate: '',
  contractEndDate: '',
  description: ''
})
const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  position: [{ required: true, message: '请选择位置', trigger: 'change' }]
}

/** 分页查询球员列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/player/page', { params: query })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

/** 重置查询条件并重新加载 */
const resetQuery = () => {
  query.name = ''
  query.position = ''
  query.status = null
  query.pageNum = 1
  loadData()
}

/** 打开新增弹窗 */
const handleAdd = () => {
  dialogTitle.value = '新增球员'
  Object.assign(form, {
    id: null,
    name: '',
    jerseyNumber: null,
    position: '',
    age: null,
    height: null,
    weight: null,
    nationality: '中国',
    photo: '',
    status: 1,
    joinDate: '',
    contractEndDate: '',
    description: ''
  })
  dialogVisible.value = true
}

/** 打开编辑弹窗 */
const handleEdit = (row) => {
  dialogTitle.value = '编辑球员'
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
    if (form.id) await request.put('/player', form)
    else await request.post('/player', form)
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  })
}

/** 删除球员 */
const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
    .then(async () => {
      await request.delete(`/player/${id}`)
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
