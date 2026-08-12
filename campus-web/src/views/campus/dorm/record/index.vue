<script setup>
import { ref } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import { pageDormAssignmentRecord } from '@/api/campus/dorm'
import { DICT_TYPES } from '@/constants/dictTypes.js'
import { useDict } from '@/utils/dict.js'
import DictTag from '@/components/DictTag/index.vue'

const { [DICT_TYPES.DORM_ASSIGNMENT_OPERATE_TYPE]: operateTypeOptions } = useDict(
  DICT_TYPES.DORM_ASSIGNMENT_OPERATE_TYPE
)

const searchForm = ref({ studentKeyword: '', operateType: null, batchNo: '', pageNo: 1, pageSize: 10 })
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

const loadList = async () => {
  loading.value = true
  try {
    const res = await pageDormAssignmentRecord(searchForm.value)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  searchForm.value.pageNo = 1
  loadList()
}

const handleReset = () => {
  searchForm.value = { studentKeyword: '', operateType: null, batchNo: '', pageNo: 1, pageSize: 10 }
  loadList()
}

loadList()
</script>

<template>
  <div class="page-container">
    <div class="content-wrapper">
      <div class="toolbar">
        <el-input v-model="searchForm.studentKeyword" placeholder="学生姓名/学号" clearable />
        <el-select v-model="searchForm.operateType" placeholder="操作类型" clearable>
          <el-option v-for="item in operateTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-input v-model="searchForm.batchNo" placeholder="批次号" clearable />
        <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
        <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData">
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="studentName" label="姓名" width="120" />
        <el-table-column label="操作类型" width="120">
          <template #default="{ row }"><DictTag :options="operateTypeOptions" :value="row.operateType" /></template>
        </el-table-column>
        <el-table-column prop="batchNo" label="批次号" min-width="160" />
        <el-table-column label="原床位" min-width="180">
          <template #default="{ row }">{{ row.fromBuildingName || '' }} {{ row.fromRoomNo || '' }} {{ row.fromBedNo ? `${row.fromBedNo}号床` : '' }}</template>
        </el-table-column>
        <el-table-column label="目标床位" min-width="180">
          <template #default="{ row }">{{ row.toBuildingName || '' }} {{ row.toRoomNo || '' }} {{ row.toBedNo ? `${row.toBedNo}号床` : '' }}</template>
        </el-table-column>
        <el-table-column prop="reason" label="原因" min-width="160" show-overflow-tooltip />
        <el-table-column prop="operateBy" label="操作人" width="120" />
        <el-table-column prop="operateTime" label="操作时间" min-width="170" />
      </el-table>
      <div class="pagination-wrapper">
        <span>共 {{ total }} 条</span>
        <el-pagination v-model:current-page="searchForm.pageNo" v-model:page-size="searchForm.pageSize"
          :page-sizes="[10, 20, 50]" layout="sizes, prev, pager, next" :total="total"
          @size-change="loadList" @current-change="loadList" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.page-container { min-height: 100vh; background: #f5f7fa; padding: 24px; }
.content-wrapper { max-width: 1280px; margin: 0 auto; background: #fff; border-radius: 8px; padding: 24px; }
.toolbar { display: flex; flex-wrap: wrap; gap: 12px; margin-bottom: 16px; }
.toolbar .el-input, .toolbar .el-select { width: 220px; }
.pagination-wrapper { display: flex; justify-content: space-between; align-items: center; margin-top: 16px; }
</style>
