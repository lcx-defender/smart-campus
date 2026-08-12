<script setup>
import { reactive, ref, watch } from 'vue'
import { ElMessageBox } from 'element-plus'
import { addDictData, deleteDictData, pageDictData, updateDictData } from '@/api/system/dict.js'
import { useDictStore } from '@/store/dict.js'
import DictTag from '@/components/DictTag/index.vue'

const props = defineProps({ modelValue: Boolean, dictType: { type: Object, default: null } })
const emit = defineEmits(['update:modelValue'])
const dictStore = useDictStore()
const rows = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const query = reactive({ pageNo: 1, pageSize: 10, dictType: '', dictLabel: '', dictStatus: null })
const form = reactive({ dictCode: null, dictSort: 0, dictLabel: '', dictValue: 0, dictType: '', listClass: '', isDefault: 0, dictStatus: 1, remark: '' })
const styleOptions = ['', 'primary', 'success', 'info', 'warning', 'danger']

const load = async () => {
  if (!query.dictType) return
  const response = await pageDictData(query)
  rows.value = response.data.list || []
  total.value = response.data.total || 0
}
watch([() => props.modelValue, () => props.dictType], ([visible, type]) => {
  if (visible && type) { query.dictType = type.dictType; query.pageNo = 1; load() }
})
const edit = row => {
  Object.assign(form, { dictCode: null, dictSort: 0, dictLabel: '', dictValue: 0, dictType: query.dictType, listClass: '', isDefault: 0, dictStatus: 1, remark: '' }, row || {})
  dialogVisible.value = true
}
const save = async () => {
  await (form.dictCode ? updateDictData(form) : addDictData(form))
  dictStore.removeDict(form.dictType)
  dialogVisible.value = false
  load()
}
const remove = async row => {
  await ElMessageBox.confirm(`确认删除“${row.dictLabel}”吗？`, '提示', { type: 'warning' })
  await deleteDictData(row.dictCode)
  dictStore.removeDict(row.dictType)
  load()
}
</script>

<template>
  <el-drawer :model-value="modelValue" :title="`${dictType?.dictName || ''}数据项`" size="72%" @close="$emit('update:modelValue', false)">
    <div class="toolbar"><el-input v-model="query.dictLabel" placeholder="标签" clearable style="width: 220px" /><el-button type="primary" @click="load">查询</el-button><el-button type="primary" @click="edit()">新增数据项</el-button></div>
    <el-table :data="rows">
      <el-table-column prop="dictSort" label="排序" width="80" /><el-table-column prop="dictLabel" label="中文标签" />
      <el-table-column prop="dictValue" label="编码" width="90" />
      <el-table-column label="样式"><template #default="{ row }"><DictTag :options="[{ value: row.dictValue, label: row.dictLabel, listClass: row.listClass }]" :value="row.dictValue" /></template></el-table-column>
      <el-table-column label="默认" width="80"><template #default="{ row }">{{ row.isDefault === 1 ? '是' : '否' }}</template></el-table-column>
      <el-table-column label="状态" width="80"><template #default="{ row }">{{ row.dictStatus === 1 ? '正常' : '停用' }}</template></el-table-column>
      <el-table-column label="操作" width="140"><template #default="{ row }"><el-button link type="primary" @click="edit(row)">编辑</el-button><el-button link type="danger" @click="remove(row)">删除</el-button></template></el-table-column>
    </el-table>
    <el-pagination v-model:current-page="query.pageNo" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" @change="load" />
    <el-dialog v-model="dialogVisible" append-to-body :title="form.dictCode ? '编辑数据项' : '新增数据项'" width="560px">
      <el-alert v-if="form.dictCode" title="修改编码可能影响历史数据回显，请确认枚举和业务数据同步调整" type="warning" :closable="false" show-icon />
      <el-form :model="form" label-width="90px">
        <el-form-item label="中文标签"><el-input v-model="form.dictLabel" maxlength="100" /></el-form-item>
        <el-form-item label="数值编码"><el-input-number v-model="form.dictValue" :min="0" :max="255" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.dictSort" :min="0" :max="65535" /></el-form-item>
        <el-form-item label="回显样式"><el-select v-model="form.listClass"><el-option v-for="style in styleOptions" :key="style" :label="style || '默认'" :value="style" /></el-select><DictTag :options="[{ value: form.dictValue, label: form.dictLabel || '样式预览', listClass: form.listClass }]" :value="form.dictValue" /></el-form-item>
        <el-form-item label="默认项"><el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.dictStatus" :active-value="1" :inactive-value="0" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" maxlength="500" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="save">确定</el-button></template>
    </el-dialog>
  </el-drawer>
</template>

<style scoped>
.toolbar { display: flex; gap: 8px; margin-bottom: 16px; }
.el-pagination { justify-content: flex-end; margin-top: 16px; }
</style>
