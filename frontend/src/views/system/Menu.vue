<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-area" style="margin-bottom: 16px">
        <el-button type="success" @click="handleAdd(0)"><el-icon><Plus /></el-icon>新增顶级菜单</el-button>
      </div>
      <!-- 树形表格：分页仅作用于顶级菜单行，子级随父节点展开 -->
      <el-table :data="pagedRootMenus" row-key="id" stripe default-expand-all v-loading="loading">
        <el-table-column prop="menuName" label="菜单名称" />
        <el-table-column prop="icon" label="图标">
          <template #default="{ row }">
            <el-icon v-if="row.icon && iconComponent(row.icon)"><component :is="iconComponent(row.icon)" /></el-icon>
            <span v-else-if="row.icon">{{ row.icon }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" />
        <el-table-column prop="component" label="组件路径" />
        <el-table-column prop="orderNum" label="排序" />
        <el-table-column prop="visible" label="可见">
          <template #default="{ row }">
            <el-tag :type="row.visible === 1 ? 'success' : 'info'">{{ row.visible === 1 ? '显示' : '隐藏' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleAdd(row.id)">新增子菜单</el-button>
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
          :total="rootTotal"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="onPageSizeChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" />
        </el-form-item>
        <el-form-item label="父级菜单">
          <el-select v-model="form.parentId" class="form-select-wide" placeholder="父级">
            <el-option label="顶级菜单" :value="0" />
            <el-option v-for="m in parentMenus" :key="m.id" :label="m.menuName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="路由路径"><el-input v-model="form.path" /></el-form-item>
        <el-form-item label="组件路径"><el-input v-model="form.component" /></el-form-item>
        <el-form-item label="图标"><el-input v-model="form.icon" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.orderNum" :min="0" /></el-form-item>
        <el-form-item label="可见">
          <el-switch v-model="form.visible" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import request from '../../utils/request'

const menuTree = ref([])
const allMenus = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)

/** 仅对顶级菜单分页 */
const query = reactive({ pageNum: 1, pageSize: 10 })

const form = reactive({
  id: null,
  menuName: '',
  parentId: 0,
  path: '',
  component: '',
  icon: '',
  orderNum: 0,
  visible: 1,
  status: 1
})
const rules = { menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }] }

const parentMenus = computed(() => allMenus.value.filter((m) => m.parentId === 0))

const rootTotal = computed(() => menuTree.value.length)

const pagedRootMenus = computed(() => {
  const list = menuTree.value
  const start = (query.pageNum - 1) * query.pageSize
  return list.slice(start, start + query.pageSize)
})

/** 根据名称解析 Element Plus 图标组件（后端存字符串时表格可显示） */
const iconComponent = (name) => ElementPlusIconsVue[name] || null

const onPageSizeChange = () => {
  query.pageNum = 1
}

/** 加载树与全部菜单（父级下拉） */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/menu/tree')
    menuTree.value = res.data
    const allRes = await request.get('/menu/all')
    allMenus.value = allRes.data
    const maxPage = Math.max(1, Math.ceil(rootTotal.value / query.pageSize) || 1)
    if (query.pageNum > maxPage) query.pageNum = maxPage
  } finally {
    loading.value = false
  }
}

const handleAdd = (parentId) => {
  dialogTitle.value = '新增菜单'
  Object.assign(form, {
    id: null,
    menuName: '',
    parentId,
    path: '',
    component: '',
    icon: '',
    orderNum: 0,
    visible: 1,
    status: 1
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑菜单'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.id) await request.put('/menu', form)
    else await request.post('/menu', form)
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  })
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
    .then(async () => {
      await request.delete(`/menu/${id}`)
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
.search-area {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}
.pagination-wrap {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
.form-select-wide {
  width: 100%;
}
</style>
