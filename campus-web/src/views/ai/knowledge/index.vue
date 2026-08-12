<template>
  <div class="knowledge-page">
    <header><div><h2>知识库管理</h2><p>管理校规校纪、学生手册与规章制度，并跟踪解析/索引状态。</p></div>
      <el-button type="primary" @click="openCreate">新建知识库</el-button></header>
    <el-card shadow="never">
      <div class="toolbar"><el-input v-model="query.name" placeholder="搜索知识库" clearable @keyup.enter="loadBases" />
        <el-button @click="loadBases">查询</el-button></div>
      <el-table :data="bases" v-loading="loading" @row-click="selectBase">
        <el-table-column prop="name" label="知识库" min-width="180" />
        <el-table-column label="可见范围" min-width="160"><template #default="{ row }">
          {{ row.isSchoolWide === 1 ? '全校可见' : '按角色 / 部门' }}</template></el-table-column>
        <el-table-column label="状态" width="100"><template #default="{ row }">{{ kbLabel(row.status) }}</template></el-table-column>
        <el-table-column label="操作" width="170"><template #default="{ row }">
          <el-button link type="primary" @click.stop="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click.stop="removeBase(row)">删除</el-button>
        </template></el-table-column>
      </el-table>
    </el-card>

    <el-card v-if="selected" shadow="never" class="documents">
      <template #header><div class="card-title"><span>{{ selected.name }} · 文档</span>
        <el-upload :show-file-list="false" :before-upload="upload"><el-button type="primary">上传文档</el-button></el-upload></div></template>
      <el-table :data="documents">
        <el-table-column prop="name" label="文档" min-width="200" />
        <el-table-column label="解析/索引状态" min-width="150"><template #default="{ row }">{{ docLabel(row.status) }}</template></el-table-column>
        <el-table-column prop="currentVersionNo" label="版本" width="90" />
        <el-table-column label="操作" width="160"><template #default="{ row }">
          <el-button link @click="retry(row)">重试</el-button><el-button link type="danger" @click="removeDocument(row)">删除</el-button>
        </template></el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialog.visible" :title="dialog.id ? '编辑知识库' : '新建知识库'" width="560px">
      <el-form label-width="90px"><el-form-item label="名称"><el-input v-model="form.name" maxlength="100" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="form.description" type="textarea" /></el-form-item>
        <el-form-item label="全校可见"><el-switch v-model="schoolWide" /></el-form-item>
        <el-form-item v-if="!schoolWide" label="角色 ID"><el-input v-model="roleText" placeholder="逗号分隔" /></el-form-item>
        <el-form-item v-if="!schoolWide" label="部门 ID"><el-input v-model="deptText" placeholder="逗号分隔" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog.visible=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessageBox } from 'element-plus'
import * as api from '@/api/ai/knowledge.js'
import { assertIntegerEnumCode, documentStatusLabel, knowledgeBaseStatusLabel } from '@/utils/ai/status.js'

const loading = ref(false), bases = ref([]), documents = ref([]), selected = ref(null)
const query = reactive({ name: '', pageNo: 1, pageSize: 50 }), dialog = reactive({ visible: false, id: null })
const form = reactive({ name: '', description: '', isSchoolWide: 1 }), schoolWide = ref(true), roleText = ref(''), deptText = ref('')
const unwrap = response => response?.data ?? response
const requireInteger = value => { if (!Number.isInteger(value)) throw new TypeError('状态字段必须是整数 number'); return value }
const kbLabel = value => knowledgeBaseStatusLabel(requireInteger(value))
const docLabel = value => documentStatusLabel(requireInteger(value))
const ids = text => text.split(',').map(v => v.trim()).filter(Boolean).map(v => Number(v)).filter(Number.isInteger)
async function loadBases() { loading.value = true; try { const data = unwrap(await api.pageKnowledgeBase(query)); bases.value = data?.list ?? data?.items ?? [] } finally { loading.value = false } }
async function selectBase(row) { selected.value = row; const data = unwrap(await api.pageKnowledgeDocument(row.knowledgeBaseId, { pageNo: 1, pageSize: 100 })); documents.value = data?.list ?? data?.items ?? [] }
function openCreate() { dialog.id = null; Object.assign(form, { name: '', description: '', isSchoolWide: 1 }); schoolWide.value = true; roleText.value=''; deptText.value=''; dialog.visible=true }
async function openEdit(row) { const data = unwrap(await api.getKnowledgeBase(row.knowledgeBaseId)); dialog.id=row.knowledgeBaseId; Object.assign(form, data.knowledgeBase ?? data); schoolWide.value=form.isSchoolWide===1; roleText.value=(data.roleIds??[]).join(','); deptText.value=(data.departmentIds??[]).join(','); dialog.visible=true }
async function save() { const payload={ name: form.name, description: form.description, isSchoolWide: schoolWide.value ? 1 : 0, roleIds: schoolWide.value?[]:ids(roleText.value), departmentIds: schoolWide.value?[]:ids(deptText.value) }; assertIntegerEnumCode(payload.isSchoolWide, 'isSchoolWide'); dialog.id ? await api.updateKnowledgeBase(dialog.id,payload) : await api.createKnowledgeBase(payload); dialog.visible=false; await loadBases() }
async function removeBase(row) { await ElMessageBox.confirm('确认删除该知识库及其文档？','删除确认',{type:'warning'}); await api.deleteKnowledgeBase(row.knowledgeBaseId); selected.value=null; documents.value=[]; await loadBases() }
async function upload(file) { await api.uploadKnowledgeDocument(selected.value.knowledgeBaseId,file); await selectBase(selected.value); return false }
async function retry(row) { await api.retryKnowledgeDocument(selected.value.knowledgeBaseId,row.documentId); await selectBase(selected.value) }
async function removeDocument(row) { await ElMessageBox.confirm('确认删除该文档？','删除确认',{type:'warning'}); await api.deleteKnowledgeDocument(selected.value.knowledgeBaseId,row.documentId); await selectBase(selected.value) }
onMounted(loadBases)
</script>

<style scoped>
.knowledge-page{padding:24px;background:#f5f7fa;min-height:100%}header,.card-title,.toolbar{display:flex;align-items:center;justify-content:space-between;gap:16px}header{margin-bottom:20px}h2{margin:0 0 6px}p{margin:0;color:#64748b}.toolbar{justify-content:flex-start;margin-bottom:16px}.toolbar .el-input{max-width:320px}.documents{margin-top:20px}
</style>
