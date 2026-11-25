<template>
  <div class="page-container">
    <!-- 搜索：名称、分类、状态 -->
    <el-card class="search-card" shadow="never">
      <div class="search-area">
        <el-input v-model="query.name" placeholder="商品名称" clearable class="search-input" @clear="loadData" />
        <el-select v-model="query.categoryId" class="search-select" placeholder="分类" clearable @change="loadData">
          <el-option v-for="c in categoryList" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-select v-model="query.status" class="search-select" placeholder="状态" clearable @change="loadData">
          <el-option label="上架" :value="1" />
          <el-option label="下架" :value="0" />
        </el-select>
        <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
        <el-button type="success" @click="handleAdd"><el-icon><Plus /></el-icon>新增</el-button>
      </div>
    </el-card>
    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="index" label="#" />
        <el-table-column prop="name" label="商品名称" show-overflow-tooltip />
        <el-table-column label="图片">
          <template #default="{ row }">
            <el-image
              v-if="row.image"
              :src="FILE_URL_PREFIX + row.image"
              class="goods-thumb"
              :preview-src-list="[FILE_URL_PREFIX + row.image]"
            />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类" />
        <el-table-column prop="price" label="价格(元)" />
        <el-table-column prop="memberPrice" label="会员价(元)" />
        <el-table-column prop="stock" label="库存" />
        <el-table-column prop="sales" label="销量" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '上架' : '下架' }}</el-tag>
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="商品名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" class="form-select-wide" placeholder="请选择分类">
            <el-option v-for="c in categoryList" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="价格" prop="price"><el-input-number v-model="form.price" :precision="2" :min="0" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="会员价"><el-input-number v-model="form.memberPrice" :precision="2" :min="0" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="库存" prop="stock"><el-input-number v-model="form.stock" :min="0" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="上架" inactive-text="下架" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="商品图片">
          <div class="goods-upload-row">
            <el-upload class="goods-uploader" :show-file-list="false" accept="image/*" :http-request="handleImageUpload">
              <el-image v-if="form.image" :src="FILE_URL_PREFIX + form.image" class="goods-preview" />
              <el-button v-else type="primary" plain>上传图片</el-button>
            </el-upload>
            <span class="upload-tip">支持 jpg/png，点击上传</span>
          </div>
        </el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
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
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import request from '../../utils/request'
import { formatDate } from '../../utils/format'

/** 静态资源访问前缀（与后端文件服务一致） */
const FILE_URL_PREFIX = 'http://localhost:8082/files/'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const categoryList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const query = reactive({ pageNum: 1, pageSize: 10, name: '', categoryId: null, status: null })
const form = reactive({
  id: null,
  name: '',
  categoryId: null,
  price: 0,
  memberPrice: 0,
  stock: 0,
  image: '',
  description: '',
  status: 1
})
const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

/** 分页加载商品 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/goods/page', { params: query })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

/** 加载全部分类（下拉） */
const loadCategories = async () => {
  const res = await request.get('/goods/category/all')
  categoryList.value = res.data
}

const resetQuery = () => {
  query.name = ''
  query.categoryId = null
  query.status = null
  query.pageNum = 1
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增商品'
  Object.assign(form, {
    id: null,
    name: '',
    categoryId: null,
    price: 0,
    memberPrice: 0,
    stock: 0,
    sales: 0,
    image: '',
    description: '',
    status: 1
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑商品'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

/** 商品图上传：走统一 request，与系统用户头像一致 */
const handleImageUpload = async (options) => {
  const fd = new FormData()
  fd.append('file', options.file)
  try {
    const res = await request.post('/file/upload', fd, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    const path = typeof res.data === 'string' ? res.data : res.data?.path || res.data?.url || ''
    form.image = path || form.image
    ElMessage.success('上传成功')
    options.onSuccess(res)
  } catch (e) {
    options.onError(e)
  }
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.id) await request.put('/goods', form)
    else await request.post('/goods', form)
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  })
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
    .then(async () => {
      await request.delete(`/goods/${id}`)
      ElMessage.success('删除成功')
      loadData()
    })
    .catch(() => {})
}

onMounted(() => {
  loadData()
  loadCategories()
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
.search-input {
  width: 180px;
}
.search-select {
  width: 180px;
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
.goods-thumb {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: 4px;
}
.goods-upload-row {
  display: flex;
  align-items: center;
  gap: 12px;
}
.goods-uploader :deep(.el-upload) {
  display: inline-block;
}
.goods-preview {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 6px;
}
.upload-tip {
  font-size: 12px;
  color: #606266;
}
</style>
