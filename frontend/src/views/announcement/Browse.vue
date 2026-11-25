<template>
  <div class="page-container">
    <el-card class="search-card" shadow="never">
      <div class="search-area">
        <el-input v-model="query.title" placeholder="搜索公告" clearable style="width: 200px" @clear="loadData" />
        <el-select v-model="query.type" placeholder="类型" clearable style="width: 140px" @change="loadData">
          <el-option label="赛事" value="match" />
          <el-option label="通知" value="notice" />
          <el-option label="新闻" value="news" />
        </el-select>
        <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
      </div>
    </el-card>

    <!-- 公告列表卡片 -->
    <div class="ann-list">
      <el-card v-for="ann in tableData" :key="ann.id" shadow="hover" class="ann-card" @click="handleView(ann)">
        <div class="ann-card-inner">
          <el-image v-if="ann.coverImage" :src="'http://localhost:8082/files/' + ann.coverImage" class="ann-cover" fit="cover" />
          <div class="ann-info">
            <div class="ann-title">
              <el-tag v-if="ann.pinned === 1" type="danger" size="small">置顶</el-tag>
              <el-tag :type="ann.type === 'match' ? 'danger' : ann.type === 'notice' ? 'primary' : 'success'" size="small">
                {{ ann.type === 'match' ? '赛事' : ann.type === 'notice' ? '通知' : '新闻' }}
              </el-tag>
              <span>{{ ann.title }}</span>
            </div>
            <div class="ann-meta">
              <span>{{ ann.authorName }}</span>
              <span>{{ formatDate(ann.createTime) }}</span>
              <span>浏览 {{ ann.viewCount }}</span>
            </div>
            <div class="ann-summary">{{ (ann.content || '').substring(0, 100) }}{{ (ann.content || '').length > 100 ? '...' : '' }}</div>
          </div>
        </div>
      </el-card>
    </div>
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

    <!-- 公告详情弹窗 -->
    <el-dialog v-model="viewVisible" :title="viewData.title" width="700px">
      <div class="view-content">
        <div class="view-meta-bar">
          <span>发布人：{{ viewData.authorName }}</span>
          <span>浏览：{{ viewData.viewCount }}</span>
          <span>时间：{{ formatDate(viewData.createTime) }}</span>
        </div>
        <el-image v-if="viewData.coverImage" :src="'http://localhost:8082/files/' + viewData.coverImage" class="view-cover" />
        <div class="view-body">{{ viewData.content }}</div>
      </div>
      <!-- 评论区 -->
      <el-divider />
      <div class="comment-section">
        <h4>评论区 ({{ comments.length }})</h4>
        <div class="comment-input">
          <el-input v-model="commentText" type="textarea" :rows="2" placeholder="发表评论..." />
          <el-button type="primary" style="margin-top:8px" @click="submitComment" :disabled="!commentText.trim()">发表评论</el-button>
        </div>
        <div class="comment-list">
          <div v-for="c in comments" :key="c.id" class="comment-item">
            <div class="comment-header">
              <el-avatar :size="28" :src="c.userAvatar ? 'http://localhost:8082/files/' + c.userAvatar : ''" />
              <span class="comment-user">{{ c.userName }}</span>
              <span class="comment-time">{{ formatDate(c.createTime) }}</span>
              <el-button v-if="c.userId === userStore.userInfo?.id" type="danger" link size="small" @click="deleteComment(c.id)">删除</el-button>
            </div>
            <div class="comment-body">{{ c.content }}</div>
          </div>
          <el-empty v-if="comments.length === 0" description="暂无评论" :image-size="60" />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'
import { formatDate } from '../../utils/format'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()
const tableData = ref([])
const total = ref(0)
const viewVisible = ref(false)
const viewData = ref({})
const query = reactive({ pageNum: 1, pageSize: 10, title: '', type: '' })
const comments = ref([])
const commentText = ref('')

const loadData = async () => {
  const res = await request.get('/announcement/page', { params: { ...query, status: 2 } })
  tableData.value = res.data.list
  total.value = res.data.total
}

const handleView = async (ann) => {
  const res = await request.get(`/announcement/${ann.id}`)
  viewData.value = res.data
  viewVisible.value = true
  commentText.value = ''
  loadComments(ann.id)
}

const loadComments = async (announcementId) => {
  const res = await request.get(`/announcement/comments/${announcementId}`)
  comments.value = res.data || []
}

const submitComment = async () => {
  if (!commentText.value.trim()) return
  await request.post('/announcement/comment', {
    announcementId: viewData.value.id,
    userId: userStore.userInfo?.id,
    content: commentText.value.trim()
  })
  ElMessage.success('评论成功')
  commentText.value = ''
  loadComments(viewData.value.id)
}

const deleteComment = async (id) => {
  await request.delete(`/announcement/comment/${id}`)
  ElMessage.success('已删除')
  loadComments(viewData.value.id)
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
.search-card :deep(.el-card__body) { padding: 16px; }
.search-area { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; }
.ann-list { display: flex; flex-direction: column; gap: 12px; }
.ann-card { cursor: pointer; }
.ann-card:hover { border-color: #1a4a6e; }
.ann-card-inner { display: flex; gap: 16px; }
.ann-cover { width: 160px; height: 100px; border-radius: 4px; flex-shrink: 0; }
.ann-info { flex: 1; display: flex; flex-direction: column; gap: 6px; }
.ann-title { font-size: 16px; font-weight: 600; color: #e2e8f0; display: flex; align-items: center; gap: 8px; }
.ann-meta { font-size: 12px; color: #94a3b8; display: flex; gap: 16px; }
.ann-summary { font-size: 13px; color: #cbd5e1; line-height: 1.6; }
.pagination-wrap { margin-top: 12px; display: flex; justify-content: flex-end; }
.view-meta-bar { display: flex; gap: 20px; color: #909399; font-size: 13px; padding-bottom: 12px; border-bottom: 1px solid #ebeef5; }
.view-cover { max-width: 100%; margin: 16px 0; }
.view-body { white-space: pre-wrap; line-height: 1.8; }
.comment-section h4 { margin: 0 0 12px; color: #333; }
.comment-input { margin-bottom: 16px; }
.comment-list { display: flex; flex-direction: column; gap: 12px; }
.comment-item { padding: 10px; background: #f9f9f9; border-radius: 6px; }
.comment-header { display: flex; align-items: center; gap: 8px; margin-bottom: 6px; }
.comment-user { font-weight: 600; font-size: 13px; color: #333; }
.comment-time { font-size: 12px; color: #999; margin-left: auto; }
.comment-body { font-size: 14px; color: #555; line-height: 1.6; padding-left: 36px; }
</style>
