<template>
  <div class="page-container">
    <el-card class="search-card" shadow="never">
      <div class="search-area">
        <!-- 训练主题关键词 -->
        <el-input v-model="query.title" placeholder="训练主题" clearable style="width: 180px" @clear="loadData" />
        <!-- 教练筛选 -->
        <el-select v-model="query.coachId" placeholder="教练" clearable style="width: 180px" @change="loadData">
          <el-option v-for="c in coachList" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <!-- 状态筛选 -->
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 180px" @change="loadData">
          <el-option label="待开始" :value="0" />
          <el-option label="进行中" :value="1" />
          <el-option label="已完成" :value="2" />
          <el-option label="已取消" :value="3" />
        </el-select>
        <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
        <el-button type="success" @click="handleAdd"><el-icon><Plus /></el-icon>新增</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="index" label="#" />
        <el-table-column prop="title" label="训练主题" />
        <el-table-column prop="coachName" label="教练" />
        <el-table-column label="训练日期">
          <template #default="{ row }">{{ formatDay(row.trainingDate) }}</template>
        </el-table-column>
        <el-table-column label="时间">
          <template #default="{ row }">{{ row.startTime }} - {{ row.endTime }}</template>
        </el-table-column>
        <el-table-column prop="location" label="地点" />
        <el-table-column prop="type" label="类型" />
        <el-table-column label="人数">
          <template #default="{ row }">{{ row.currentPlayers }}/{{ row.maxPlayers }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="info" link @click="viewRegistrations(row)">报名({{ row.currentPlayers }})</el-button>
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
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="训练主题" prop="title"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="教练" prop="coachId">
          <el-select v-model="form.coachId" placeholder="请选择教练">
            <el-option v-for="c in coachList" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="训练日期" prop="trainingDate">
              <el-date-picker v-model="form.trainingDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="地点" prop="location">
              <el-select v-model="form.location" placeholder="请选择场地" style="width: 100%">
                <el-option v-for="loc in locationOptions" :key="loc" :label="loc" :value="loc" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime"><el-time-select v-model="form.startTime" start="06:00" step="00:30" end="22:00" style="width: 100%" @change="onStartTimeChange" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime"><el-time-select v-model="form.endTime" :start="form.startTime || '06:00'" step="00:30" end="23:00" style="width: 100%" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="类型"><el-input v-model="form.type" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最大人数"><el-input-number v-model="form.maxPlayers" :min="1" /></el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="待开始" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已取消" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="训练内容"><el-input v-model="form.content" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 报名人员弹窗 -->
    <el-dialog v-model="regVisible" :title="'报名人员 - ' + currentTrainingTitle" width="600px" destroy-on-close>
      <el-table :data="regList" stripe v-loading="regLoading" empty-text="暂无报名">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="userName" label="学员姓名" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'info' : row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 0 ? '已报名' : row.status === 1 ? '已签到' : '已取消' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="报名时间">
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
import { formatDay } from '../../utils/format'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const coachList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const regVisible = ref(false)
const regList = ref([])
const regLoading = ref(false)
const currentTrainingTitle = ref('')

const query = reactive({ pageNum: 1, pageSize: 10, title: '', coachId: null, status: null })
const form = reactive({
  id: null,
  title: '',
  coachId: null,
  trainingDate: '',
  startTime: '',
  endTime: '',
  location: '',
  type: '',
  content: '',
  status: 0,
  maxPlayers: 20,
  currentPlayers: 0
})
const rules = {
  title: [{ required: true, message: '请输入训练主题', trigger: 'blur' }],
  coachId: [{ required: true, message: '请选择教练', trigger: 'change' }],
  trainingDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  location: [{ required: true, message: '请选择场地', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

/** 场地选项 */
const locationOptions = ['主足球场', '副足球场', '室内训练馆', '体能训练房', '战术分析室', '游泳馆']

/** 开始时间改变时，检查结束时间 */
const onStartTimeChange = () => {
  if (form.endTime && form.startTime && form.endTime <= form.startTime) {
    form.endTime = ''
  }
}

/** 状态文案 */
const statusText = (s) => ['待开始', '进行中', '已完成', '已取消'][s]
/** 标签类型（避免使用 warning 等偏橙色系） */
const statusType = (s) => ['info', 'primary', 'success', 'danger'][s]

/** 分页加载训练计划 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/training/page', { params: query })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

/** 加载全部教练（下拉） */
const loadCoaches = async () => {
  const res = await request.get('/coach/all')
  coachList.value = res.data
}

/** 重置查询并刷新 */
const resetQuery = () => {
  query.title = ''
  query.coachId = null
  query.status = null
  query.pageNum = 1
  loadData()
}

/** 打开新增 */
const handleAdd = () => {
  dialogTitle.value = '新增训练计划'
  Object.assign(form, {
    id: null,
    title: '',
    coachId: null,
    trainingDate: '',
    startTime: '',
    endTime: '',
    location: '',
    type: '',
    content: '',
    status: 0,
    maxPlayers: 20,
    currentPlayers: 0
  })
  dialogVisible.value = true
}

/** 打开编辑 */
const handleEdit = (row) => {
  dialogTitle.value = '编辑训练计划'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

/** 提交表单 */
const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    // 校验结束时间大于开始时间
    if (form.startTime && form.endTime && form.endTime <= form.startTime) {
      ElMessage.warning('结束时间必须晚于开始时间')
      return
    }
    // 校验同一天同一地点时间不能重复
    if (form.trainingDate && form.location && form.startTime && form.endTime) {
      const conflict = tableData.value.find(t =>
        t.id !== form.id &&
        t.location === form.location &&
        formatDay(t.trainingDate) === form.trainingDate &&
        t.startTime < form.endTime && t.endTime > form.startTime
      )
      if (conflict) {
        ElMessage.warning(`该场地在此时间段已有训练安排"${conflict.title}"，请更换时间或场地`)
        return
      }
    }
    if (form.id) await request.put('/training', form)
    else await request.post('/training', form)
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  })
}

/** 删除 */
const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
    .then(async () => {
      await request.delete(`/training/${id}`)
      ElMessage.success('删除成功')
      loadData()
    })
    .catch(() => {})
}

/** 查看报名人员 */
const viewRegistrations = async (row) => {
  currentTrainingTitle.value = row.title
  regVisible.value = true
  regLoading.value = true
  try {
    const res = await request.get('/training/registration/page', { params: { trainingId: row.id, pageNum: 1, pageSize: 100 } })
    regList.value = res.data.list || []
  } finally { regLoading.value = false }
}

onMounted(() => {
  loadData()
  loadCoaches()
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
</style>
