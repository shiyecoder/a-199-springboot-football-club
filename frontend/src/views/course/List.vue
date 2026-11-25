<template>
  <div class="page-container">
    <el-card class="search-card" shadow="never">
      <div class="search-area">
        <el-input v-model="query.name" placeholder="课程名称" clearable style="width: 180px" @clear="loadData" />
        <el-select v-model="query.category" placeholder="课程分类" clearable style="width: 150px" @change="loadData">
          <el-option label="基础" value="基础" />
          <el-option label="进阶" value="进阶" />
          <el-option label="精英" value="精英" />
          <el-option label="守门员专项" value="守门员专项" />
        </el-select>
        <el-select v-model="query.coachId" placeholder="授课教练" clearable style="width: 150px" @change="loadData">
          <el-option v-for="c in coachList" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px" @change="loadData">
          <el-option label="招生中" :value="1" />
          <el-option label="已满员" :value="2" />
          <el-option label="已停课" :value="0" />
        </el-select>
        <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
        <el-button type="success" @click="handleAdd"><el-icon><Plus /></el-icon>新增课程</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="name" label="课程名称" min-width="140" />
        <el-table-column prop="coachName" label="授课教练" width="100" />
        <el-table-column prop="category" label="分类" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="上课时间" width="180">
          <template #default="{ row }">{{ row.weekDay }} {{ row.startTime }}-{{ row.endTime }}</template>
        </el-table-column>
        <el-table-column prop="location" label="地点" width="120" />
        <el-table-column label="学员" width="90">
          <template #default="{ row }">{{ row.currentStudents }}/{{ row.maxStudents }}</template>
        </el-table-column>
        <el-table-column label="费用" width="90">
          <template #default="{ row }">
            <span v-if="row.price > 0" class="price-text">&yen;{{ row.price }}</span>
            <el-tag v-else type="success" size="small">免费</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="info" link @click="viewStudents(row)">学员</el-button>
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

    <!-- 新增/编辑课程弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="640px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="课程名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="授课教练" prop="coachId">
              <el-select v-model="form.coachId" placeholder="请选择" style="width: 100%">
                <el-option v-for="c in coachList" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="课程分类" prop="category">
              <el-select v-model="form.category" placeholder="请选择" style="width: 100%">
                <el-option label="基础" value="基础" />
                <el-option label="进阶" value="进阶" />
                <el-option label="精英" value="精英" />
                <el-option label="守门员专项" value="守门员专项" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="上课日">
              <el-select v-model="form.weekDay" style="width: 100%">
                <el-option v-for="d in weekDays" :key="d" :label="d" :value="d" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="开始时间"><el-time-select v-model="form.startTime" start="06:00" step="00:30" end="22:00" style="width:100%" @change="onCourseStartChange" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="结束时间"><el-time-select v-model="form.endTime" :start="form.startTime || '06:00'" step="00:30" end="23:00" style="width:100%" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="上课地点">
            <el-select v-model="form.location" placeholder="请选择场地" style="width: 100%">
              <el-option v-for="loc in locationOptions" :key="loc" :label="loc" :value="loc" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="最大学员"><el-input-number v-model="form.maxStudents" :min="1" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="课程费用"><el-input-number v-model="form.price" :min="0" :precision="2" style="width:100%" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="招生中" :value="1" />
                <el-option label="已满员" :value="2" />
                <el-option label="已停课" :value="0" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="课程描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 学员列表弹窗 -->
    <el-dialog v-model="studentVisible" :title="'学员列表 - ' + currentCourseName" width="750px" destroy-on-close>
      <el-table :data="studentList" stripe v-loading="studentLoading">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column label="头像" width="60">
          <template #default="{ row }">
            <el-avatar v-if="row.userAvatar" :src="'http://localhost:8082/files/' + row.userAvatar" :size="32" />
            <el-avatar v-else :size="32" icon="UserFilled" />
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="姓名" width="100" />
        <el-table-column label="性别" width="60">
          <template #default="{ row }">{{ row.userGender === 1 ? '男' : row.userGender === 2 ? '女' : '-' }}</template>
        </el-table-column>
        <el-table-column prop="userPhone" label="手机号" width="120" />
        <el-table-column prop="userEmail" label="邮箱" show-overflow-tooltip />
        <el-table-column label="会员" width="70">
          <template #default="{ row }">
            <el-tag v-if="row.userIsMember === 1" type="success" size="small">会员</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="enrollStatusType(row.status)">{{ enrollStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="选课时间" width="160">
          <template #default="{ row }">{{ row.createTime }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const coachList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const studentVisible = ref(false)
const studentList = ref([])
const studentLoading = ref(false)
const currentCourseName = ref('')

const weekDays = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
const locationOptions = ['主足球场', '副足球场', '室内训练馆', '体能训练房', '战术分析室', '游泳馆']
const query = reactive({ pageNum: 1, pageSize: 10, name: '', coachId: null, category: null, status: null })
const form = reactive({
  id: null, name: '', coachId: null, category: '', coverImage: '',
  weekDay: '周六', startTime: '', endTime: '', location: '',
  maxStudents: 20, currentStudents: 0, price: 0, description: '', status: 1
})
const rules = {
  name: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  coachId: [{ required: true, message: '请选择授课教练', trigger: 'change' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

const statusText = (s) => ['已停课', '招生中', '已满员'][s]
const statusType = (s) => ['info', 'success', 'danger'][s]
const enrollStatusText = (s) => ['已选课', '学习中', '已退课'][s]
const enrollStatusType = (s) => ['primary', 'success', 'info'][s]

const onCourseStartChange = () => {
  if (form.endTime && form.startTime && form.endTime <= form.startTime) {
    form.endTime = ''
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/course/page', { params: query })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally { loading.value = false }
}

const loadCoaches = async () => {
  const res = await request.get('/coach/all')
  coachList.value = res.data
}

const resetQuery = () => {
  query.name = ''; query.coachId = null; query.category = null; query.status = null; query.pageNum = 1
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增课程'
  Object.assign(form, { id: null, name: '', coachId: null, category: '', coverImage: '', weekDay: '周六', startTime: '', endTime: '', location: '', maxStudents: 20, currentStudents: 0, price: 0, description: '', status: 1 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑课程'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.id) await request.put('/course', form)
    else await request.post('/course', form)
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  })
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该课程？', '提示', { type: 'warning' })
    .then(async () => { await request.delete(`/course/${id}`); ElMessage.success('删除成功'); loadData() })
    .catch(() => {})
}

const viewStudents = async (row) => {
  currentCourseName.value = row.name
  studentVisible.value = true
  studentLoading.value = true
  try {
    const res = await request.get('/course/enrollment/page', { params: { courseId: row.id, pageNum: 1, pageSize: 100 } })
    studentList.value = res.data.list
  } finally { studentLoading.value = false }
}

onMounted(() => { loadData(); loadCoaches() })
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
.search-card :deep(.el-card__body) { padding: 16px; }
.search-area { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; }
.table-card :deep(.el-card__body) { padding: 16px; }
.pagination-wrap { margin-top: 16px; display: flex; justify-content: flex-end; }
.price-text { color: #e6453c; font-weight: 600; }
</style>
