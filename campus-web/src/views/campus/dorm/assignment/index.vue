<script setup>
import { ref } from 'vue'
import { Plus, Search, Refresh, Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { executeDormAssignment, exportDormAssignmentBatch, pageDormAssignmentBatch, precheckDormAssignment } from '@/api/campus/dorm'

const searchForm = ref({ batchName: '', pageNo: 1, pageSize: 10 })
const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref(null)
const precheck = ref(null)
const form = ref({})

const rules = {
  batchName: [{ required: true, message: '请输入批次名称', trigger: 'blur' }],
  grade: [{ required: true, message: '请输入年级', trigger: 'blur' }],
  studentIdsText: [{ required: true, message: '请输入待分配学生ID', trigger: 'blur' }],
  bedIdsText: [{ required: true, message: '请输入候选床位ID', trigger: 'blur' }]
}

const parseIds = (text) => {
  if (!text) return []
  return text.split(',').map(item => Number(item.trim())).filter(Boolean)
}

const buildPayload = () => ({
  batchName: form.value.batchName,
  grade: form.value.grade,
  majorIds: parseIds(form.value.majorIdsText),
  studentIds: parseIds(form.value.studentIdsText),
  bedIds: parseIds(form.value.bedIdsText),
  strategy: form.value.strategy,
  allowCrossMajorFill: form.value.allowCrossMajorFill,
  reason: form.value.reason
})

const loadList = async () => {
  loading.value = true
  try {
    const res = await pageDormAssignmentBatch(searchForm.value)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const openCreate = () => {
  precheck.value = null
  form.value = {
    batchName: '',
    grade: '',
    majorIdsText: '',
    studentIdsText: '',
    bedIdsText: '',
    strategy: 'GENDER_MAJOR',
    allowCrossMajorFill: true,
    reason: ''
  }
  dialogVisible.value = true
}

const handlePrecheck = () => {
  formRef.value?.validate(async (valid) => {
    if (!valid) return
    const res = await precheckDormAssignment(buildPayload())
    precheck.value = res.data
  })
}

const handleExecute = () => {
  formRef.value?.validate(async (valid) => {
    if (!valid) return
    if (!precheck.value?.canSubmit) {
      ElMessage.error('请先通过预检')
      return
    }
    await executeDormAssignment(buildPayload())
    dialogVisible.value = false
    loadList()
  })
}

const handleExport = async (row = null) => {
  const response = await exportDormAssignmentBatch(row ? { batchNo: row.batchNo } : {})
  const blob = new Blob([response.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = row ? `${row.batchNo}.xlsx` : '宿舍分配批次记录.xlsx'
  document.body.appendChild(link)
  link.click()
  window.URL.revokeObjectURL(url)
  document.body.removeChild(link)
}

const handleSearch = () => {
  searchForm.value.pageNo = 1
  loadList()
}

const handleReset = () => {
  searchForm.value = { batchName: '', pageNo: 1, pageSize: 10 }
  loadList()
}

loadList()
</script>

<template>
  <div class="page-container">
    <div class="content-wrapper">
      <div class="toolbar">
        <el-input v-model="searchForm.batchName" placeholder="批次名称" clearable />
        <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
        <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        <el-button type="primary" :icon="Plus" @click="openCreate">新建分配</el-button>
        <el-button type="warning" :icon="Download" @click="handleExport()">导出全部</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData">
        <el-table-column prop="batchNo" label="批次号" min-width="180" />
        <el-table-column prop="batchName" label="批次名称" min-width="160" />
        <el-table-column prop="grade" label="年级" width="100" />
        <el-table-column prop="studentCount" label="学生数" width="100" />
        <el-table-column prop="bedCount" label="候选床位" width="100" />
        <el-table-column prop="successCount" label="成功数" width="100" />
        <el-table-column prop="strategy" label="策略" min-width="130" />
        <el-table-column prop="operateTime" label="执行时间" min-width="170" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Download" @click="handleExport(row)">导出</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <span>共 {{ total }} 条</span>
        <el-pagination v-model:current-page="searchForm.pageNo" v-model:page-size="searchForm.pageSize"
          :page-sizes="[10, 20, 50]" layout="sizes, prev, pager, next" :total="total"
          @size-change="loadList" @current-change="loadList" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" title="新建自动分配" width="760px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="130px">
        <el-form-item label="批次名称" prop="batchName"><el-input v-model="form.batchName" /></el-form-item>
        <el-form-item label="年级" prop="grade"><el-input v-model="form.grade" /></el-form-item>
        <el-form-item label="专业ID集合"><el-input v-model="form.majorIdsText" placeholder="多个 ID 用英文逗号分隔" /></el-form-item>
        <el-form-item label="待分配学生ID" prop="studentIdsText"><el-input v-model="form.studentIdsText" type="textarea" /></el-form-item>
        <el-form-item label="候选床位ID" prop="bedIdsText"><el-input v-model="form.bedIdsText" type="textarea" /></el-form-item>
        <el-form-item label="分配策略">
          <el-select v-model="form.strategy">
            <el-option label="性别分组+专业聚合" value="GENDER_MAJOR" />
            <el-option label="仅性别分组" value="GENDER" />
          </el-select>
        </el-form-item>
        <el-form-item label="跨专业补齐"><el-switch v-model="form.allowCrossMajorFill" /></el-form-item>
        <el-form-item label="原因"><el-input v-model="form.reason" type="textarea" /></el-form-item>
      </el-form>
      <el-alert v-if="precheck" :type="precheck.canSubmit ? 'success' : 'error'" :closable="false" class="precheck-alert">
        <template #title>
          空床 {{ precheck.availableBedCount }} / 学生 {{ precheck.studentCount }}，
          男生 {{ precheck.maleStudentCount }} / 男床 {{ precheck.maleAvailableBedCount }}，
          女生 {{ precheck.femaleStudentCount }} / 女床 {{ precheck.femaleAvailableBedCount }}。
          {{ precheck.message }}
        </template>
      </el-alert>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button @click="handlePrecheck">预检</el-button>
        <el-button type="primary" @click="handleExecute">执行分配</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-container { min-height: 100vh; background: #f5f7fa; padding: 24px; }
.content-wrapper { max-width: 1280px; margin: 0 auto; background: #fff; border-radius: 8px; padding: 24px; }
.toolbar { display: flex; flex-wrap: wrap; gap: 12px; margin-bottom: 16px; }
.toolbar .el-input { width: 220px; }
.pagination-wrapper { display: flex; justify-content: space-between; align-items: center; margin-top: 16px; }
.precheck-alert { margin-top: 12px; }
</style>
