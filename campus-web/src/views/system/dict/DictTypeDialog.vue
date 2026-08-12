<script setup>
import { reactive, ref, watch } from 'vue'
import { addDictType, updateDictType } from '@/api/system/dict.js'

const props = defineProps({ modelValue: Boolean, data: { type: Object, default: null } })
const emit = defineEmits(['update:modelValue', 'saved'])
const formRef = ref()
const form = reactive({ dictId: null, dictName: '', dictType: '', status: 1, remark: '' })
const rules = {
  dictName: [{ required: true, message: '请输入字典名称', trigger: 'blur' }],
  dictType: [{ required: true, pattern: /^[a-z][a-z0-9_]*$/, message: '请输入小写字母、数字和下划线', trigger: 'blur' }]
}
watch(() => props.modelValue, visible => {
  if (visible) Object.assign(form, { dictId: null, dictName: '', dictType: '', status: 1, remark: '' }, props.data || {})
})
const submit = async () => {
  await formRef.value.validate()
  await (form.dictId ? updateDictType(form) : addDictType(form))
  emit('update:modelValue', false)
  emit('saved')
}
</script>

<template>
  <el-dialog :model-value="modelValue" :title="form.dictId ? '编辑字典类型' : '新增字典类型'" width="520px" @close="$emit('update:modelValue', false)">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
      <el-form-item label="字典名称" prop="dictName"><el-input v-model="form.dictName" maxlength="100" /></el-form-item>
      <el-form-item label="字典类型" prop="dictType"><el-input v-model="form.dictType" maxlength="100" /></el-form-item>
      <el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio :value="1">正常</el-radio><el-radio :value="0">停用</el-radio></el-radio-group></el-form-item>
      <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" maxlength="500" /></el-form-item>
    </el-form>
    <template #footer><el-button @click="$emit('update:modelValue', false)">取消</el-button><el-button type="primary" @click="submit">确定</el-button></template>
  </el-dialog>
</template>
