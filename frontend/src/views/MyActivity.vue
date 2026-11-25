<template>
  <div class="page-container">
    <el-tabs v-model="activeTab" type="border-card">
      <!-- 我的课程 -->
      <el-tab-pane label="我的课程" name="courses">
        <el-table :data="courses" stripe v-loading="loadingCourses" empty-text="暂无选修课程">
          <el-table-column type="index" label="#" width="50" />
          <el-table-column prop="courseName" label="课程名称" />
          <el-table-column prop="category" label="分类" />
          <el-table-column prop="weekDay" label="上课时间" />
          <el-table-column prop="status" label="状态">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'danger' : 'info'">
                {{ row.status === 0 ? '待确认' : row.status === 1 ? '已确认' : '已退课' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="报名时间">
            <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button v-if="row.status !== 2" type="danger" link size="small" @click="dropCourse(row)">退课</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 我的训练 -->
      <el-tab-pane label="我的训练" name="training">
        <el-table :data="trainings" stripe v-loading="loadingTraining" empty-text="暂无训练报名">
          <el-table-column type="index" label="#" width="50" />
          <el-table-column prop="trainingTitle" label="训练名称" />
          <el-table-column prop="trainingDate" label="训练日期">
            <template #default="{ row }">{{ formatDay(row.trainingDate) }}</template>
          </el-table-column>
          <el-table-column prop="status" label="状态">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'danger' : 'info'">
                {{ row.status === 0 ? '已报名' : row.status === 1 ? '已签到' : '已取消' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="报名时间">
            <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button v-if="row.status === 0" type="danger" link size="small" @click="cancelTraining(row)">取消</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 我的赛事 -->
      <el-tab-pane label="我的赛事" name="matches">
        <el-table :data="matchRegs" stripe v-loading="loadingMatch" empty-text="暂无赛事报名">
          <el-table-column type="index" label="#" width="50" />
          <el-table-column prop="matchTitle" label="赛事名称" />
          <el-table-column prop="status" label="状态">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'danger' : 'info'">
                {{ row.status === 0 ? '已报名' : row.status === 1 ? '已确认' : '已取消' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="报名时间">
            <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button v-if="row.status === 0" type="danger" link size="small" @click="cancelMatch(row)">取消</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'
import { formatDate, formatDay } from '../utils/format'

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const activeTab = ref('courses')
const courses = ref([])
const trainings = ref([])
const matchRegs = ref([])
const loadingCourses = ref(false)
const loadingTraining = ref(false)
const loadingMatch = ref(false)

const loadCourses = async () => {
  loadingCourses.value = true
  try {
    const res = await request.get('/course/enrollment/page', { params: { userId: userInfo.id, pageNum: 1, pageSize: 100 } })
    courses.value = res.data.list || []
  } finally { loadingCourses.value = false }
}

const loadTrainings = async () => {
  loadingTraining.value = true
  try {
    const res = await request.get('/training/registration/page', { params: { userId: userInfo.id, pageNum: 1, pageSize: 100 } })
    trainings.value = res.data.list || []
  } finally { loadingTraining.value = false }
}

const loadMatches = async () => {
  loadingMatch.value = true
  try {
    const res = await request.get('/match/registration/list', { params: { userId: userInfo.id } })
    matchRegs.value = res.data || []
  } finally { loadingMatch.value = false }
}

const dropCourse = (row) => {
  ElMessageBox.confirm('确定退出该课程？', '提示', { type: 'warning' })
    .then(async () => {
      await request.put(`/course/enrollment/drop/${row.id}`)
      ElMessage.success('已退课')
      loadCourses()
    })
    .catch(() => {})
}

const cancelTraining = (row) => {
  ElMessageBox.confirm('确定取消训练报名？', '提示', { type: 'warning' })
    .then(async () => {
      await request.put(`/training/registration/cancel/${row.id}`)
      ElMessage.success('已取消')
      loadTrainings()
    })
    .catch(() => {})
}

const cancelMatch = (row) => {
  ElMessageBox.confirm('确定取消赛事报名？', '提示', { type: 'warning' })
    .then(async () => {
      await request.post(`/match/registration/cancel/${row.id}`)
      ElMessage.success('已取消')
      loadMatches()
    })
    .catch(() => {})
}

onMounted(() => {
  loadCourses()
  loadTrainings()
  loadMatches()
})
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
</style>
