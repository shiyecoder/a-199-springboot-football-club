<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <div class="search-area">
        <el-input v-model="query.name" placeholder="课程名称" clearable style="width: 180px" @clear="loadData" />
        <el-select v-model="query.category" placeholder="课程分类" clearable style="width: 150px" @change="loadData">
          <el-option label="基础" value="基础" />
          <el-option label="进阶" value="进阶" />
          <el-option label="精英" value="精英" />
          <el-option label="守门员专项" value="守门员专项" />
        </el-select>
        <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="query.name = ''; query.category = null; query.pageNum = 1; loadData()"><el-icon><Refresh /></el-icon>重置</el-button>
      </div>
    </el-card>

    <!-- 课程卡片列表 -->
    <div class="course-grid">
      <el-card v-for="course in tableData" :key="course.id" shadow="hover" class="course-card">
        <div class="course-header">
          <el-tag size="small">{{ course.category }}</el-tag>
          <el-tag v-if="course.price > 0" type="danger" size="small">&yen;{{ course.price }}</el-tag>
          <el-tag v-else type="success" size="small">免费</el-tag>
        </div>
        <h3 class="course-name">{{ course.name }}</h3>
        <div class="course-info">
          <div class="info-row"><el-icon><User /></el-icon><span>教练：{{ course.coachName }}</span></div>
          <div class="info-row"><el-icon><Clock /></el-icon><span>{{ course.weekDay }} {{ course.startTime }}-{{ course.endTime }}</span></div>
          <div class="info-row"><el-icon><Location /></el-icon><span>{{ course.location }}</span></div>
          <div class="info-row"><el-icon><UserFilled /></el-icon><span>{{ course.currentStudents }}/{{ course.maxStudents }} 人</span></div>
        </div>
        <p class="course-desc">{{ course.description }}</p>
        <div class="course-footer">
          <el-tag :type="statusType(course.status)" size="small">{{ statusText(course.status) }}</el-tag>
          <div class="cf-actions">
            <el-button type="info" size="small" plain @click="openDetail(course)">详情</el-button>
            <el-button
              v-if="myEnrollMap[course.id]"
              type="info" size="small" plain
              @click="handleDrop(myEnrollMap[course.id])"
            >退课</el-button>
            <el-button
              v-else
              type="primary" size="small"
              :disabled="course.status !== 1"
              @click="handleEnroll(course.id)"
            >{{ course.status === 1 ? '选课' : (course.status === 2 ? '已满' : '停课') }}</el-button>
          </div>
        </div>
      </el-card>
    </div>

    <div class="pagination-wrap" v-if="total > query.pageSize">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :page-sizes="[12, 24]"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadData"
      />
    </div>

    <!-- 课程详情弹窗 -->
    <el-dialog v-model="detailVisible" :title="detailData.name" width="680px" destroy-on-close>
      <div class="course-detail">
        <div class="cd-header">
          <el-tag size="large">{{ detailData.category }}</el-tag>
          <el-tag v-if="detailData.price > 0" type="danger" size="large">&yen;{{ detailData.price }}</el-tag>
          <el-tag v-else type="success" size="large">免费</el-tag>
          <el-tag :type="statusType(detailData.status)">{{ statusText(detailData.status) }}</el-tag>
        </div>
        <el-divider />
        <el-descriptions :column="2" border>
          <el-descriptions-item label="课程名称">{{ detailData.name }}</el-descriptions-item>
          <el-descriptions-item label="课程分类">{{ detailData.category }}</el-descriptions-item>
          <el-descriptions-item label="授课教练">{{ detailData.coachName }}</el-descriptions-item>
          <el-descriptions-item label="上课地点">{{ detailData.location }}</el-descriptions-item>
          <el-descriptions-item label="上课时间">{{ detailData.weekDay }} {{ detailData.startTime }}-{{ detailData.endTime }}</el-descriptions-item>
          <el-descriptions-item label="学员人数">{{ detailData.currentStudents }}/{{ detailData.maxStudents }} 人</el-descriptions-item>
          <el-descriptions-item label="课程费用">
            <span v-if="detailData.price > 0" class="price-text">&yen;{{ detailData.price }}</span>
            <span v-else style="color: #67c23a; font-weight: 600;">免费</span>
          </el-descriptions-item>
          <el-descriptions-item label="课程状态">
            <el-tag :type="statusType(detailData.status)">{{ statusText(detailData.status) }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>
        <!-- 教练信息 -->
        <div class="cd-coach-section" v-if="coachDetail">
          <h4><el-icon><User /></el-icon> 教练简介</h4>
          <div class="cd-coach-card">
            <el-avatar :size="64" :src="coachDetail.avatar ? 'http://localhost:8082/files/' + coachDetail.avatar : ''" icon="UserFilled" />
            <div class="cd-coach-info">
              <div class="cd-coach-name">{{ coachDetail.name }}</div>
              <div class="cd-coach-meta">
                <span v-if="coachDetail.speciality"><el-icon><Star /></el-icon> {{ coachDetail.speciality }}</span>
                <span v-if="coachDetail.level"><el-icon><Medal /></el-icon> {{ coachDetail.level }}</span>
                <span v-if="coachDetail.experience"><el-icon><Timer /></el-icon> {{ coachDetail.experience }}年经验</span>
              </div>
              <div class="cd-coach-desc" v-if="coachDetail.description">{{ coachDetail.description }}</div>
            </div>
          </div>
        </div>
        <!-- 课程描述 -->
        <div class="cd-desc-section" v-if="detailData.description">
          <h4><el-icon><Document /></el-icon> 课程详情</h4>
          <div class="cd-desc-content">{{ detailData.description }}</div>
        </div>
      </div>
      <template #footer>
        <el-button v-if="myEnrollMap[detailData.id]" type="info" @click="handleDrop(myEnrollMap[detailData.id])">退课</el-button>
        <el-button v-else type="primary" :disabled="detailData.status !== 1" @click="handleEnroll(detailData.id); detailVisible = false">
          {{ detailData.status === 1 ? '立即选课' : (detailData.status === 2 ? '已满' : '停课') }}
        </el-button>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const tableData = ref([])
const total = ref(0)
const myEnrollMap = ref({})
const detailVisible = ref(false)
const detailData = ref({})
const coachDetail = ref(null)
const query = reactive({ pageNum: 1, pageSize: 12, name: '', category: null })

const statusText = (s) => ['已停课', '招生中', '已满员'][s]
const statusType = (s) => ['info', 'success', 'danger'][s]

const loadData = async () => {
  const res = await request.get('/course/page', { params: { ...query, status: undefined } })
  tableData.value = res.data.list
  total.value = res.data.total
}

const loadMyEnrollments = async () => {
  const res = await request.get('/course/enrollment/page', { params: { userId: userInfo.id, pageNum: 1, pageSize: 200 } })
  const map = {}
  res.data.list.forEach(e => { if (e.status !== 2) map[e.courseId] = e.id })
  myEnrollMap.value = map
}

const handleEnroll = (courseId) => {
  ElMessageBox.confirm('确定选修此课程？', '选课确认', { type: 'info' })
    .then(async () => {
      const res = await request.post('/course/enrollment/enroll', { courseId, userId: userInfo.id })
      ElMessage.success('选课成功')
      loadData()
      loadMyEnrollments()
    })
    .catch(() => {})
}

const handleDrop = (enrollmentId) => {
  ElMessageBox.confirm('确定退出此课程？', '退课确认', { type: 'warning' })
    .then(async () => {
      await request.put(`/course/enrollment/drop/${enrollmentId}`)
      ElMessage.success('已退课')
      loadData()
      loadMyEnrollments()
    })
    .catch(() => {})
}

const openDetail = async (course) => {
  detailData.value = { ...course }
  coachDetail.value = null
  detailVisible.value = true
  if (course.coachId) {
    try {
      const res = await request.get(`/coach/${course.coachId}`)
      coachDetail.value = res.data
    } catch (e) { /* ignore */ }
  }
}

onMounted(() => { loadData(); loadMyEnrollments() })
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
.search-card :deep(.el-card__body) { padding: 16px; }
.search-area { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; }

.course-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 16px; }
.course-card :deep(.el-card__body) { padding: 20px; display: flex; flex-direction: column; gap: 10px; }
.course-header { display: flex; gap: 8px; }
.course-name { margin: 0; font-size: 17px; font-weight: 600; color: #e2e8f0; }
.course-info { display: flex; flex-direction: column; gap: 6px; }
.info-row { display: flex; align-items: center; gap: 6px; font-size: 13px; color: #cbd5e1; }
.info-row .el-icon { color: #94a3b8; }
.course-desc { font-size: 13px; color: #94a3b8; margin: 0; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; line-height: 1.6; }
.course-footer { display: flex; justify-content: space-between; align-items: center; margin-top: auto; padding-top: 10px; border-top: 1px solid #f5f5f5; }
.cf-actions { display: flex; gap: 6px; }
.pagination-wrap { display: flex; justify-content: center; }

/* 课程详情弹窗 */
.course-detail { padding: 0 4px; }
.cd-header { display: flex; gap: 10px; align-items: center; }
.price-text { color: #e6453c; font-weight: 700; font-size: 16px; }
.cd-coach-section { margin-top: 20px; }
.cd-coach-section h4 { display: flex; align-items: center; gap: 6px; font-size: 15px; color: #333; margin: 0 0 12px; }
.cd-coach-card { display: flex; gap: 16px; padding: 16px; background: #f5f7fa; border-radius: 10px; }
.cd-coach-info { flex: 1; }
.cd-coach-name { font-size: 18px; font-weight: 600; color: #333; margin-bottom: 6px; }
.cd-coach-meta { display: flex; flex-wrap: wrap; gap: 12px; font-size: 13px; color: #666; margin-bottom: 8px; }
.cd-coach-meta span { display: flex; align-items: center; gap: 4px; }
.cd-coach-desc { font-size: 13px; color: #909399; line-height: 1.6; }
.cd-desc-section { margin-top: 20px; }
.cd-desc-section h4 { display: flex; align-items: center; gap: 6px; font-size: 15px; color: #333; margin: 0 0 12px; }
.cd-desc-content { font-size: 14px; color: #666; line-height: 1.8; padding: 12px 16px; background: #fafafa; border-radius: 8px; white-space: pre-wrap; }
</style>
