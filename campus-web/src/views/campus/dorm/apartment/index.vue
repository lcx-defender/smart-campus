<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessageBox } from 'element-plus'
import { Delete, Edit, Lock, MagicStick, Plus, Refresh, Search, Unlock } from '@element-plus/icons-vue'
import {
  addDormBed,
  addDormBuilding,
  addDormRoom,
  batchGenerateDormBed,
  deleteDormBed,
  deleteDormBuilding,
  deleteDormRoom,
  editDormBed,
  editDormBuilding,
  editDormRoom,
  getDormBuildingTree,
  lockDormBed,
  pageDormBuilding,
  unlockDormBed
} from '@/api/campus/dorm'
import { DICT_TYPES } from '@/constants/dictTypes.js'
import { getDictLabel, useDict } from '@/utils/dict.js'
import DictTag from '@/components/DictTag/index.vue'

const {
  [DICT_TYPES.DORM_BUILDING_GENDER]: buildingGenderOptions,
  [DICT_TYPES.DORM_RESOURCE_STATUS]: dormResourceStatusOptions,
  [DICT_TYPES.DORM_BED_STATUS]: dormBedStatusOptions
} = useDict(
  DICT_TYPES.DORM_BUILDING_GENDER,
  DICT_TYPES.DORM_RESOURCE_STATUS,
  DICT_TYPES.DORM_BED_STATUS
)

const searchForm = ref({ buildingName: '', pageNo: 1, pageSize: 10 })
const buildingList = ref([])
const buildingTotal = ref(0)
const selectedBuilding = ref(null)
const floorTree = ref([])
const loading = ref(false)
const treeLoading = ref(false)

const buildingDialogVisible = ref(false)
const roomDialogVisible = ref(false)
const bedDialogVisible = ref(false)
const submitting = ref(false)

const buildingFormRef = ref()
const roomFormRef = ref()
const bedFormRef = ref()

const buildingForm = reactive({
  buildingId: null,
  campusName: '',
  buildingName: '',
  buildingGender: 0,
  totalFloors: 1,
  status: 0,
  remark: ''
})

const roomForm = reactive({
  roomId: null,
  buildingId: null,
  floorNum: 1,
  roomNo: '',
  roomType: 4,
  status: 0,
  remark: ''
})

const bedForm = reactive({
  bedId: null,
  roomId: null,
  bedNo: 1,
  status: 0,
  remark: ''
})

const buildingRules = {
  campusName: [{ required: true, message: '请输入校区', trigger: 'blur' }],
  buildingName: [{ required: true, message: '请输入楼栋名称', trigger: 'blur' }],
  buildingGender: [{ required: true, message: '请选择楼栋性别', trigger: 'change' }],
  totalFloors: [{ required: true, message: '请输入总楼层数', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const roomRules = {
  floorNum: [{ required: true, message: '请输入楼层', trigger: 'blur' }],
  roomNo: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
  roomType: [{ required: true, message: '请输入房间容量', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const bedRules = {
  bedNo: [{ required: true, message: '请输入床位号', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const selectedBuildingId = computed(() => selectedBuilding.value?.buildingId || null)

const resetBuildingForm = () => {
  Object.assign(buildingForm, {
    buildingId: null,
    campusName: '',
    buildingName: '',
    buildingGender: 0,
    totalFloors: 1,
    status: 0,
    remark: ''
  })
}

const resetRoomForm = () => {
  Object.assign(roomForm, {
    roomId: null,
    buildingId: selectedBuildingId.value,
    floorNum: 1,
    roomNo: '',
    roomType: 4,
    status: 0,
    remark: ''
  })
}

const resetBedForm = (roomId = null) => {
  Object.assign(bedForm, {
    bedId: null,
    roomId,
    bedNo: 1,
    status: 0,
    remark: ''
  })
}

const loadBuildings = async () => {
  loading.value = true
  try {
    const res = await pageDormBuilding(searchForm.value)
    buildingList.value = res.data?.list || []
    buildingTotal.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const loadTree = async (row = selectedBuilding.value) => {
  if (!row?.buildingId) {
    floorTree.value = []
    return
  }
  selectedBuilding.value = row
  treeLoading.value = true
  try {
    const res = await getDormBuildingTree(row.buildingId)
    selectedBuilding.value = res.data?.building || row
    floorTree.value = res.data?.floors || []
  } finally {
    treeLoading.value = false
  }
}

const refreshCurrentTree = async () => {
  if (selectedBuilding.value) {
    await loadTree(selectedBuilding.value)
  }
}

const handleSearch = () => {
  searchForm.value.pageNo = 1
  loadBuildings()
}

const handleReset = () => {
  searchForm.value = { buildingName: '', pageNo: 1, pageSize: 10 }
  loadBuildings()
}

const openBuildingDialog = (row = null) => {
  resetBuildingForm()
  if (row) {
    Object.assign(buildingForm, row)
  }
  buildingDialogVisible.value = true
}

const submitBuilding = async () => {
  await buildingFormRef.value?.validate()
  submitting.value = true
  try {
    const payload = { ...buildingForm }
    if (payload.buildingId) {
      await editDormBuilding(payload)
    } else {
      await addDormBuilding(payload)
    }
    buildingDialogVisible.value = false
    await loadBuildings()
    if (payload.buildingId && selectedBuildingId.value === payload.buildingId) {
      await refreshCurrentTree()
    }
  } finally {
    submitting.value = false
  }
}

const handleDeleteBuilding = async (row) => {
  await ElMessageBox.confirm(`确认删除楼栋“${row.buildingName}”？`, '删除楼栋', { type: 'warning' })
  await deleteDormBuilding(row.buildingId)
  if (selectedBuildingId.value === row.buildingId) {
    selectedBuilding.value = null
    floorTree.value = []
  }
  await loadBuildings()
}

const getRoomEntity = (roomNode) => roomNode?.room || roomNode || {}
const getRoomBeds = (roomNode) => roomNode?.beds || []

const openRoomDialog = (roomNode = null) => {
  resetRoomForm()
  if (roomNode) {
    Object.assign(roomForm, getRoomEntity(roomNode))
  }
  roomForm.buildingId = selectedBuildingId.value
  roomDialogVisible.value = true
}

const submitRoom = async () => {
  await roomFormRef.value?.validate()
  submitting.value = true
  try {
    const payload = { ...roomForm }
    if (payload.roomId) {
      await editDormRoom(payload)
    } else {
      await addDormRoom(payload)
    }
    roomDialogVisible.value = false
    await refreshCurrentTree()
  } finally {
    submitting.value = false
  }
}

const handleDeleteRoom = async (roomNode) => {
  const room = getRoomEntity(roomNode)
  await ElMessageBox.confirm(`确认删除房间“${room.roomNo}”？`, '删除房间', { type: 'warning' })
  await deleteDormRoom(room.roomId)
  await refreshCurrentTree()
}

const openBedDialog = (roomNode, bed = null) => {
  const room = getRoomEntity(roomNode)
  resetBedForm(room.roomId)
  if (bed) {
    Object.assign(bedForm, {
      bedId: bed.bedId,
      roomId: bed.roomId,
      bedNo: bed.bedNo,
      status: bed.status,
      remark: bed.remark || ''
    })
  }
  bedDialogVisible.value = true
}

const submitBed = async () => {
  await bedFormRef.value?.validate()
  submitting.value = true
  try {
    const payload = { ...bedForm }
    if (payload.bedId) {
      await editDormBed(payload)
    } else {
      await addDormBed(payload)
    }
    bedDialogVisible.value = false
    await refreshCurrentTree()
  } finally {
    submitting.value = false
  }
}

const handleDeleteBed = async (bed) => {
  await ElMessageBox.confirm(`确认删除 ${bed.bedNo} 号床？`, '删除床位', { type: 'warning' })
  await deleteDormBed(bed.bedId)
  await refreshCurrentTree()
}

const handleBatchGenerateBeds = async (roomNode) => {
  const room = getRoomEntity(roomNode)
  await ElMessageBox.confirm(`按房间容量为“${room.roomNo}”批量生成缺失床位？`, '批量生成床位', { type: 'warning' })
  await batchGenerateDormBed({ roomId: room.roomId })
  await refreshCurrentTree()
}

const handleLockBed = async (bed) => {
  await lockDormBed(bed.bedId)
  await refreshCurrentTree()
}

const handleUnlockBed = async (bed) => {
  await unlockDormBed(bed.bedId)
  await refreshCurrentTree()
}

loadBuildings()
</script>

<template>
  <div class="page-container">
    <div class="content-wrapper">
      <div class="toolbar">
        <el-input v-model="searchForm.buildingName" placeholder="楼栋名称" clearable />
        <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
        <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        <el-button type="success" :icon="Plus" @click="openBuildingDialog()">新增公寓</el-button>
      </div>

      <div class="apartment-layout">
        <section class="building-list">
          <el-table v-loading="loading" :data="buildingList" highlight-current-row @row-click="loadTree">
            <el-table-column prop="buildingName" label="楼栋" min-width="140" />
            <el-table-column prop="campusName" label="校区" min-width="120" />
            <el-table-column prop="buildingGender" label="性别" width="90">
              <template #default="{ row }"><DictTag :options="buildingGenderOptions" :value="row.buildingGender" /></template>
            </el-table-column>
            <el-table-column prop="totalFloors" label="楼层" width="80" />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" :icon="Edit" @click.stop="openBuildingDialog(row)">编辑</el-button>
                <el-button link type="danger" :icon="Delete" @click.stop="handleDeleteBuilding(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-wrapper">
            <span>共 {{ buildingTotal }} 条</span>
            <el-pagination v-model:current-page="searchForm.pageNo" v-model:page-size="searchForm.pageSize"
              :page-sizes="[10, 20, 50]" layout="sizes, prev, pager, next" :total="buildingTotal"
              @size-change="loadBuildings" @current-change="loadBuildings" />
          </div>
        </section>

        <section class="building-detail" v-loading="treeLoading">
          <div class="detail-header">
            <h2>{{ selectedBuilding?.buildingName || '请选择楼栋' }}</h2>
            <el-button v-if="selectedBuilding" type="primary" :icon="Plus" @click="openRoomDialog()">新增房间</el-button>
          </div>
          <el-empty v-if="!selectedBuilding" description="从左侧选择楼栋查看楼层、房间和床位" />
          <el-collapse v-else>
            <el-collapse-item v-for="floor in floorTree" :key="floor.floorNum" :title="`${floor.floorNum} 层`">
              <div class="room-grid">
                <div v-for="roomNode in floor.rooms" :key="getRoomEntity(roomNode).roomId" class="room-block">
                  <div class="room-title">
                    <span>{{ getRoomEntity(roomNode).roomNo }}</span>
                    <span class="room-meta">{{ getRoomEntity(roomNode).roomType }}人间 · {{ getDictLabel(dormResourceStatusOptions, getRoomEntity(roomNode).status) }}</span>
                  </div>
                  <div class="room-actions">
                    <el-button link type="primary" :icon="Edit" @click="openRoomDialog(roomNode)">编辑</el-button>
                    <el-button link type="danger" :icon="Delete" @click="handleDeleteRoom(roomNode)">删除</el-button>
                    <el-button link type="success" :icon="Plus" @click="openBedDialog(roomNode)">新增床位</el-button>
                    <el-button link type="warning" :icon="MagicStick" @click="handleBatchGenerateBeds(roomNode)">批量生成</el-button>
                  </div>
                  <div class="bed-list">
                    <el-tag v-for="bed in getRoomBeds(roomNode)" :key="bed.bedId" class="bed-tag">
                      <span>{{ bed.bedNo }}号床 {{ getDictLabel(dormBedStatusOptions, bed.status) }} {{ bed.studentNo || bed.studentName || '' }}</span>
                      <span class="bed-actions">
                        <el-button link type="primary" :icon="Edit" @click.stop="openBedDialog(roomNode, bed)" />
                        <el-button v-if="bed.status === 0" link type="warning" :icon="Lock" @click.stop="handleLockBed(bed)" />
                        <el-button v-if="bed.status === 2" link type="success" :icon="Unlock" @click.stop="handleUnlockBed(bed)" />
                        <el-button link type="danger" :icon="Delete" @click.stop="handleDeleteBed(bed)" />
                      </span>
                    </el-tag>
                  </div>
                </div>
              </div>
            </el-collapse-item>
          </el-collapse>
        </section>
      </div>
    </div>

    <el-dialog v-model="buildingDialogVisible" :title="buildingForm.buildingId ? '编辑公寓' : '新增公寓'" width="520px">
      <el-form ref="buildingFormRef" :model="buildingForm" :rules="buildingRules" label-width="100px">
        <el-form-item label="校区" prop="campusName">
          <el-input v-model="buildingForm.campusName" placeholder="请输入校区" />
        </el-form-item>
        <el-form-item label="楼栋名称" prop="buildingName">
          <el-input v-model="buildingForm.buildingName" placeholder="请输入楼栋名称" />
        </el-form-item>
        <el-form-item label="楼栋性别" prop="buildingGender">
          <el-select v-model="buildingForm.buildingGender" placeholder="请选择">
            <el-option v-for="item in buildingGenderOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="总楼层数" prop="totalFloors">
          <el-input-number v-model="buildingForm.totalFloors" :min="1" :max="99" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="buildingForm.status">
            <el-radio v-for="item in dormResourceStatusOptions" :key="item.value" :value="item.value">{{ item.label }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="buildingForm.remark" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="buildingDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitBuilding">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="roomDialogVisible" :title="roomForm.roomId ? '编辑房间' : '新增房间'" width="520px">
      <el-form ref="roomFormRef" :model="roomForm" :rules="roomRules" label-width="100px">
        <el-form-item label="楼层" prop="floorNum">
          <el-input-number v-model="roomForm.floorNum" :min="1" :max="selectedBuilding?.totalFloors || 99" />
        </el-form-item>
        <el-form-item label="房间号" prop="roomNo">
          <el-input v-model="roomForm.roomNo" placeholder="请输入房间号" />
        </el-form-item>
        <el-form-item label="容量" prop="roomType">
          <el-input-number v-model="roomForm.roomType" :min="1" :max="12" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="roomForm.status">
            <el-radio v-for="item in dormResourceStatusOptions" :key="item.value" :value="item.value">{{ item.label }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="roomForm.remark" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roomDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitRoom">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="bedDialogVisible" :title="bedForm.bedId ? '编辑床位' : '新增床位'" width="480px">
      <el-form ref="bedFormRef" :model="bedForm" :rules="bedRules" label-width="100px">
        <el-form-item label="床位号" prop="bedNo">
          <el-input-number v-model="bedForm.bedNo" :min="1" :max="99" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="bedForm.status">
            <el-radio v-for="item in dormBedStatusOptions.filter(item => item.value !== 1)" :key="item.value" :value="item.value">{{ item.label }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="bedForm.remark" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bedDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitBed">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-container { min-height: 100vh; background: #f5f7fa; padding: 24px; }
.content-wrapper { max-width: 1440px; margin: 0 auto; background: #fff; border-radius: 8px; padding: 24px; }
.toolbar { display: flex; flex-wrap: wrap; gap: 12px; margin-bottom: 16px; }
.toolbar .el-input { width: 240px; }
.apartment-layout { display: grid; grid-template-columns: minmax(520px, 42%) 1fr; gap: 20px; }
.pagination-wrapper { display: flex; align-items: center; justify-content: space-between; margin-top: 12px; }
.detail-header { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin-bottom: 12px; }
.building-detail h2 { margin: 0; font-size: 18px; font-weight: 600; }
.room-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap: 12px; }
.room-block { border: 1px solid #e5e7eb; border-radius: 8px; padding: 12px; }
.room-title { display: flex; align-items: center; justify-content: space-between; gap: 8px; font-weight: 600; margin-bottom: 6px; }
.room-meta { color: #6b7280; font-size: 12px; font-weight: 400; white-space: nowrap; }
.room-actions { display: flex; flex-wrap: wrap; gap: 4px 8px; margin-bottom: 10px; }
.bed-list { display: flex; flex-wrap: wrap; gap: 8px; }
.bed-tag { min-height: 32px; }
.bed-actions { display: inline-flex; align-items: center; gap: 2px; margin-left: 6px; }
@media (max-width: 1100px) {
  .apartment-layout { grid-template-columns: 1fr; }
}
</style>
