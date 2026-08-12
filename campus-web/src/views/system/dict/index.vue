<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'
import { deleteDictTypes, pageDictTypes, refreshDictCache } from '@/api/system/dict.js'
import { checkPermi } from '@/utils/permission.js'
import { useDictStore } from '@/store/dict.js'
import DictTypeDialog from './DictTypeDialog.vue'
import DictDataDrawer from './DictDataDrawer.vue'

const dictStore = useDictStore()
const loading = ref(false)
const rows = ref([])
const total = ref(0)
const selected = ref([])
const dialogVisible = ref(false)
const editing = ref(null)
const drawerVisible = ref(false)
const activeType = ref(null)
const query = reactive({ dictName: '', dictType: '', status: null, pageNo: 1, pageSize: 10 })

const load = async () => {
  loading.value = true
  try {
    const response = await pageDictTypes(query)
    rows.value = response.data.list || []
    total.value = response.data.total || 0
  } finally {
    loading.value = false
  }
}

const search = () => { query.pageNo = 1; load() }
const reset = () => {
  Object.assign(query, { dictName: '', dictType: '', status: null, pageNo: 1, pageSize: 10 })
  load()
}
const openDialog = row => { editing.value = row || null; dialogVisible.value = true }
const openData = row => { activeType.value = row; drawerVisible.value = true }
const remove = async row => {
  const targets = row ? [row] : selected.value
  if (!targets.length) return ElMessage.warning('请选择要删除的字典类型')
  if (targets.some(item => Number(item.dataCount) > 0)) return ElMessage.warning('请先删除类型下的数据项')
  await ElMessageBox.confirm(`确认删除 ${targets.length} 个字典类型吗？`, '提示', { type: 'warning' })
  await deleteDictTypes(targets.map(item => item.dictId))
  await load()
}
const refreshCache = async () => {
  await refreshDictCache()
  dictStore.clearDict()
  ElMessage.success('字典缓存已刷新')
}

onMounted(load)
</script>

<template>
  <div class="dict-page">
    <el-card shadow="never">
      <el-form :inline="true" :model="query">
        <el-form-item label="字典名称"><el-input v-model="query.dictName" clearable /></el-form-item>
        <el-form-item label="字典类型"><el-input v-model="query.dictType" clearable /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable style="width: 120px">
            <el-option label="正常" :value="1" /><el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
          <el-button :icon="Refresh" @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
      <div class="toolbar">
        <el-button v-if="checkPermi(['system:dict:add'])" type="primary" :icon="Plus" @click="openDialog()">新增</el-button>
        <el-button v-if="checkPermi(['system:dict:remove'])" type="danger" :icon="Delete" @click="remove()">删除</el-button>
        <el-button v-if="checkPermi(['system:dict:remove'])" :icon="Refresh" @click="refreshCache">刷新缓存</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" @selection-change="selected = $event">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="dictName" label="字典名称" />
        <el-table-column prop="dictType" label="字典类型" min-width="190" />
        <el-table-column prop="dataCount" label="数据项" width="90" />
        <el-table-column label="状态" width="90"><template #default="{ row }">{{ row.status === 1 ? '正常' : '停用' }}</template></el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="{ row }">
            <el-button link type="primary" @click="openData(row)">数据项</el-button>
            <el-button v-if="checkPermi(['system:dict:edit'])" link type="primary" :icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-button v-if="checkPermi(['system:dict:remove'])" link type="danger" :disabled="Number(row.dataCount) > 0" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="query.pageNo" v-model:page-size="query.pageSize" :total="total" layout="total, sizes, prev, pager, next" @change="load" />
    </el-card>
    <DictTypeDialog v-model="dialogVisible" :data="editing" @saved="load" />
    <DictDataDrawer v-model="drawerVisible" :dict-type="activeType" />
  </div>
</template>

<style scoped>
.dict-page { padding: 20px; }
.toolbar { display: flex; gap: 8px; margin-bottom: 16px; }
.el-pagination { justify-content: flex-end; margin-top: 16px; }
</style>
