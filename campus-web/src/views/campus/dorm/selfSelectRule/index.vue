<script setup>
import { ref } from 'vue'
import { Plus, Search, Refresh, Delete, Edit } from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'
import { addDormSelfSelectRule, editDormSelfSelectRule, deleteDormSelfSelectRule, pageDormSelfSelectRule } from '@/api/campus/dorm'

const searchForm = ref({ grade: '', instituteId: null, majorId: null, pageNo: 1, pageSize: 10 })
const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref(null)
const form = ref({})

const rules = {
  ruleName: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
  grade: [{ required: true, message: '请输入年级', trigger: 'blur' }],
  instituteId: [{ required: true, message: '请输入学院ID', trigger: 'blur' }],
  majorId: [{ required: true, message: '请输入专业ID', trigger: 'blur' }],
  timeRange: [{ required: true, message: '请选择开放时间段', trigger: 'change' }],
  buildingIdsText: [{ required: true, message: '请输入楼栋ID范围', trigger: 'blur' }]
}

const statusText = (row) => {
  const now = Date.now()
  const start = new Date(row.startTime).getTime()
  const end = new Date(row.endTime).getTime()
  if (now < start) return '未开始'
  if (now <= end) return '进行中'
  return '已结束'
}

const canEdit = (row) => statusText(row) === '未开始'

const loadList = async () => {
  loading.value = true
  try {
    const res = await pageDormSelfSelectRule(searchForm.value)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const openAdd = () => {
  form.value = {
    ruleName: '',
    grade: '',
    instituteId: null,
    majorId: null,
    timeRange: [],
    buildingIdsText: '',
    roomIdsText: '',
    remark: ''
  }
  dialogVisible.value = true
}

const openEdit = (row) => {
  form.value = {
    ...row,
    timeRange: [row.startTime, row.endTime],
    buildingIdsText: '',
    roomIdsText: ''
  }
  dialogVisible.value = true
}

const parseIds = (text) => {
  if (!text) return []
  return text.split(',').map(item => Number(item.trim())).filter(Boolean)
}

const submitForm = () => {
  formRef.value?.validate(async (valid) => {
    if (!valid) return
    const payload = {
      ...form.value,
      startTime: form.value.timeRange[0],
      endTime: form.value.timeRange[1],
      buildingIds: parseIds(form.value.buildingIdsText),
      roomIds: parseIds(form.value.roomIdsText)
    }
    if (payload.ruleId) {
      await editDormSelfSelectRule(payload)
    } else {
      await addDormSelfSelectRule(payload)
    }
    dialogVisible.value = false
    loadList()
  })
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确认删除该自选规则吗？', '提示')
  await deleteDormSelfSelectRule(row.ruleId)
  loadList()
}

const handleSearch = () => {
  searchForm.value.pageNo = 1
  loadList()
}

const handleReset = () => {
  searchForm.value = { grade: '', instituteId: null, majorId: null, pageNo: 1, pageSize: 10 }
  loadList()
}

loadList()
</script>

<template>
  <div class="page-container">
    <div class="content-wrapper">
      <div class="toolbar">
        <el-input v-model="searchForm.grade" placeholder="年级" clearable />
        <el-input-number v-model="searchForm.instituteId" placeholder="学院ID" controls-position="right" />
        <el-input-number v-model="searchForm.majorId" placeholder="专业ID" controls-position="right" />
        <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
        <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        <el-button type="primary" :icon="Plus" @click="openAdd">新增规则</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData">
        <el-table-column prop="ruleName" label="规则名称" min-width="160" />
        <el-table-column prop="grade" label="年级" width="100" />
        <el-table-column prop="instituteId" label="学院ID" width="110" />
        <el-table-column prop="majorId" label="专业ID" width="110" />
        <el-table-column prop="startTime" label="开始时间" min-width="170" />
        <el-table-column prop="endTime" label="结束时间" min-width="170" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">{{ statusText(row) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" :disabled="!canEdit(row)" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" :icon="Delete" :disabled="!canEdit(row)" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="form.ruleId ? '编辑自选规则' : '新增自选规则'" width="680px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="规则名称" prop="ruleName"><el-input v-model="form.ruleName" /></el-form-item>
        <el-form-item label="年级" prop="grade"><el-input v-model="form.grade" /></el-form-item>
        <el-form-item label="学院ID" prop="instituteId"><el-input-number v-model="form.instituteId" controls-position="right" /></el-form-item>
        <el-form-item label="专业ID" prop="majorId"><el-input-number v-model="form.majorId" controls-position="right" /></el-form-item>
        <el-form-item label="开放时间" prop="timeRange">
          <el-date-picker v-model="form.timeRange" type="datetimerange" value-format="YYYY-MM-DDTHH:mm:ss" start-placeholder="开始时间" end-placeholder="结束时间" />
        </el-form-item>
        <el-form-item label="楼栋ID" prop="buildingIdsText"><el-input v-model="form.buildingIdsText" placeholder="多个 ID 用英文逗号分隔" /></el-form-item>
        <el-form-item label="房间ID"><el-input v-model="form.roomIdsText" placeholder="为空表示楼栋下全部房间可选" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-container { min-height: 100vh; background: #f5f7fa; padding: 24px; }
.content-wrapper { max-width: 1280px; margin: 0 auto; background: #fff; border-radius: 8px; padding: 24px; }
.toolbar { display: flex; flex-wrap: wrap; gap: 12px; margin-bottom: 16px; align-items: center; }
.toolbar .el-input { width: 180px; }
.pagination-wrapper { display: flex; justify-content: space-between; align-items: center; margin-top: 16px; }
</style>
