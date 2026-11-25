<template>
  <div class="page-container">
    <el-card class="search-card" shadow="never">
      <div class="search-area">
        <el-input v-model="query.title" placeholder="赛事名称" clearable style="width: 180px" @clear="loadData" />
        <el-select v-model="query.matchType" placeholder="赛事类型" clearable style="width: 130px" @change="loadData">
          <el-option label="联赛" value="league" />
          <el-option label="杯赛" value="cup" />
          <el-option label="友谊赛" value="friendly" />
        </el-select>
        <el-select v-model="query.coachId" placeholder="负责教练" clearable style="width: 130px" @change="loadData">
          <el-option v-for="c in coachList" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px" @change="loadData">
          <el-option label="未开始" :value="0" />
          <el-option label="进行中" :value="1" />
          <el-option label="已结束" :value="2" />
          <el-option label="已取消" :value="3" />
        </el-select>
        <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
        <el-button type="success" @click="handleAdd"><el-icon><Plus /></el-icon>新增赛事</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="title" label="赛事名称" min-width="140" />
        <el-table-column label="赛事类型" width="90">
          <template #default="{ row }">
            <el-tag :type="typeTagColor(row.matchType)" size="small">{{ typeText(row.matchType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="比赛日期" width="110">
          <template #default="{ row }">{{ formatDay(row.matchDate) }}</template>
        </el-table-column>
        <el-table-column label="时间" width="120">
          <template #default="{ row }">{{ row.startTime }} - {{ row.endTime }}</template>
        </el-table-column>
        <el-table-column prop="location" label="场地" width="120" />
        <el-table-column label="对阵" min-width="180">
          <template #default="{ row }">
            <span class="team-vs">
              <span class="team-name">{{ row.homeTeam }}</span>
              <span class="vs-score" v-if="row.homeScore != null">{{ row.homeScore }} : {{ row.awayScore }}</span>
              <span class="vs-text" v-else>VS</span>
              <span class="team-name">{{ row.awayTeam }}</span>
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="coachName" label="负责教练" width="90" />
        <el-table-column prop="round" label="轮次" width="100" />
        <el-table-column label="状态" width="85">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="210">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status !== 2" type="success" link @click="handleScore(row)">比分</el-button>
            <el-button type="warning" link @click="handleSelectPlayers(row)">参赛球员</el-button>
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

    <!-- 新增/编辑赛事弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="660px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="赛事名称" prop="title"><el-input v-model="form.title" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="赛事类型" prop="matchType">
              <el-select v-model="form.matchType" style="width: 100%">
                <el-option label="联赛" value="league" />
                <el-option label="杯赛" value="cup" />
                <el-option label="友谊赛" value="friendly" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="比赛日期" prop="matchDate">
              <el-date-picker v-model="form.matchDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="开始时间"><el-time-select v-model="form.startTime" start="08:00" step="00:30" end="22:00" style="width:100%" @change="onMatchStartChange" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="结束时间"><el-time-select v-model="form.endTime" :start="form.startTime || '08:00'" step="00:30" end="23:00" style="width:100%" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="比赛场地">
              <el-select v-model="form.location" placeholder="请选择场地" style="width: 100%">
                <el-option v-for="loc in locationOptions" :key="loc" :label="loc" :value="loc" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="主队" prop="homeTeam"><el-input v-model="form.homeTeam" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="客队" prop="awayTeam"><el-input v-model="form.awayTeam" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="赛季"><el-input v-model="form.season" placeholder="如 2025-2026" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="轮次"><el-input v-model="form.round" placeholder="如 第1轮" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="负责教练">
              <el-select v-model="form.coachId" placeholder="请选择" style="width: 100%">
                <el-option v-for="c in coachList" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 200px">
            <el-option label="未开始" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已结束" :value="2" />
            <el-option label="已取消" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 比分录入弹窗 -->
    <el-dialog v-model="scoreVisible" title="录入比分" width="420px" destroy-on-close>
      <div class="score-form">
        <div class="score-team">
          <span class="score-team-name">{{ scoreForm.homeTeam }}</span>
          <el-input-number v-model="scoreForm.homeScore" :min="0" :max="99" controls-position="right" style="width: 100px" />
        </div>
        <div class="score-vs">:</div>
        <div class="score-team">
          <span class="score-team-name">{{ scoreForm.awayTeam }}</span>
          <el-input-number v-model="scoreForm.awayScore" :min="0" :max="99" controls-position="right" style="width: 100px" />
        </div>
      </div>
      <template #footer>
        <el-button @click="scoreVisible = false">取消</el-button>
        <el-button type="primary" @click="submitScore">保存比分</el-button>
      </template>
    </el-dialog>

    <!-- 选择参赛球员弹窗 -->
    <el-dialog v-model="playerDialogVisible" :title="'选择参赛球员 — ' + playerMatchTitle" width="700px" destroy-on-close>
      <div class="player-select-tip" style="margin-bottom: 12px; color: #909399; font-size: 13px;">
        <el-icon><InfoFilled /></el-icon> 勾选需要参赛的球员，保存后将自动通知球员
      </div>
      <el-table :data="playerList" stripe v-loading="playerLoading" @selection-change="onPlayerSelectionChange" ref="playerTableRef" max-height="400">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="name" label="球员姓名" />
        <el-table-column prop="jerseyNumber" label="球衣号码" width="90" />
        <el-table-column prop="position" label="位置" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.position }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : row.status === 1 ? 'danger' : 'info'" size="small">
              {{ row.status === 0 ? '在队' : row.status === 1 ? '受伤' : '离队' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <span style="float: left; line-height: 32px; color: #909399; font-size: 13px;">已选 {{ selectedPlayerIds.length }} 人</span>
        <el-button @click="playerDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="playerSaving" @click="savePlayerSelection">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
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
const scoreVisible = ref(false)
const playerDialogVisible = ref(false)
const playerMatchTitle = ref('')
const playerMatchId = ref(null)
const playerList = ref([])
const playerLoading = ref(false)
const playerSaving = ref(false)
const selectedPlayerIds = ref([])
const playerTableRef = ref(null)

const query = reactive({ pageNum: 1, pageSize: 10, title: '', matchType: null, coachId: null, status: null })
const form = reactive({
  id: null, title: '', matchDate: '', startTime: '', endTime: '', location: '',
  homeTeam: '星耀足球俱乐部', awayTeam: '', homeScore: null, awayScore: null,
  matchType: 'league', season: '2025-2026', round: '', coachId: null, description: '', status: 0
})
const scoreForm = reactive({ id: null, homeTeam: '', awayTeam: '', homeScore: 0, awayScore: 0 })
const rules = {
  title: [{ required: true, message: '请输入赛事名称', trigger: 'blur' }],
  matchType: [{ required: true, message: '请选择赛事类型', trigger: 'change' }],
  matchDate: [{ required: true, message: '请选择比赛日期', trigger: 'change' }],
  homeTeam: [{ required: true, message: '请输入主队名称', trigger: 'blur' }],
  awayTeam: [{ required: true, message: '请输入客队名称', trigger: 'blur' }]
}

const typeText = (t) => ({ league: '联赛', cup: '杯赛', friendly: '友谊赛' }[t] || t)
const typeTagColor = (t) => ({ league: 'primary', cup: 'danger', friendly: 'success' }[t] || 'info')
const statusText = (s) => ['未开始', '进行中', '已结束', '已取消'][s]
const statusType = (s) => ['info', 'primary', 'success', 'danger'][s]
const locationOptions = ['主足球场', '副足球场', '室内训练馆']

const onMatchStartChange = () => {
  if (form.endTime && form.startTime && form.endTime <= form.startTime) {
    form.endTime = ''
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/match/page', { params: query })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally { loading.value = false }
}

const loadCoaches = async () => {
  const res = await request.get('/coach/all')
  coachList.value = res.data
}

const resetQuery = () => {
  query.title = ''; query.matchType = null; query.coachId = null; query.status = null; query.pageNum = 1
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增赛事'
  Object.assign(form, {
    id: null, title: '', matchDate: '', startTime: '', endTime: '', location: '',
    homeTeam: '星耀足球俱乐部', awayTeam: '', homeScore: null, awayScore: null,
    matchType: 'league', season: '2025-2026', round: '', coachId: null, description: '', status: 0
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑赛事'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.id) await request.put('/match', form)
    else await request.post('/match', form)
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  })
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该赛事？', '提示', { type: 'warning' })
    .then(async () => { await request.delete(`/match/${id}`); ElMessage.success('删除成功'); loadData() })
    .catch(() => {})
}

const handleScore = (row) => {
  Object.assign(scoreForm, { id: row.id, homeTeam: row.homeTeam, awayTeam: row.awayTeam, homeScore: row.homeScore || 0, awayScore: row.awayScore || 0 })
  scoreVisible.value = true
}

const submitScore = async () => {
  await request.put('/match', { id: scoreForm.id, homeScore: scoreForm.homeScore, awayScore: scoreForm.awayScore, status: 2 })
  ElMessage.success('比分已保存')
  scoreVisible.value = false
  loadData()
}

const handleSelectPlayers = async (row) => {
  playerMatchTitle.value = row.title
  playerMatchId.value = row.id
  playerDialogVisible.value = true
  playerLoading.value = true
  selectedPlayerIds.value = []
  try {
    const [playerRes, regRes] = await Promise.all([
      request.get('/player/page', { params: { pageNum: 1, pageSize: 200, status: 0 } }),
      request.get('/match/registration/list', { params: { matchId: row.id } })
    ])
    playerList.value = playerRes.data.list || []
    const registeredUserIds = (regRes.data || []).filter(r => r.status !== 2).map(r => r.userId)
    await nextTick()
    if (playerTableRef.value) {
      playerList.value.forEach(player => {
        if (registeredUserIds.includes(player.userId)) {
          playerTableRef.value.toggleRowSelection(player, true)
        }
      })
    }
  } finally { playerLoading.value = false }
}

const onPlayerSelectionChange = (rows) => {
  selectedPlayerIds.value = rows.map(r => r.userId)
}

const savePlayerSelection = async () => {
  playerSaving.value = true
  try {
    await request.post('/match/registration/batch', {
      matchId: playerMatchId.value,
      userIds: selectedPlayerIds.value
    })
    ElMessage.success('参赛球员已保存')
    playerDialogVisible.value = false
  } finally { playerSaving.value = false }
}

onMounted(() => { loadData(); loadCoaches() })
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
.search-card :deep(.el-card__body) { padding: 16px; }
.search-area { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; }
.table-card :deep(.el-card__body) { padding: 16px; }
.pagination-wrap { margin-top: 16px; display: flex; justify-content: flex-end; }
.team-vs { display: inline-flex; align-items: center; gap: 6px; }
.team-name { font-weight: 500; }
.vs-score { color: #e6453c; font-weight: 700; font-size: 15px; }
.vs-text { color: #909399; font-size: 12px; }
.score-form { display: flex; align-items: center; justify-content: center; gap: 20px; padding: 20px 0; }
.score-team { display: flex; flex-direction: column; align-items: center; gap: 10px; }
.score-team-name { font-weight: 600; font-size: 15px; }
.score-vs { font-size: 28px; font-weight: 700; color: #333; }
</style>
