import request from '@/utils/request.js'

export const pageDormBuilding = (data) => request.post('/dorm/building/pageList', data)
export const getDormBuilding = (buildingId) => request.get(`/dorm/building/${buildingId}`)
export const getDormBuildingTree = (buildingId) => request.get(`/dorm/building/${buildingId}/tree`)
export const addDormBuilding = (data) => request.post('/dorm/building/add', data)
export const editDormBuilding = (data) => request.put('/dorm/building/edit', data)
export const deleteDormBuilding = (buildingIds) => request.delete(`/dorm/building/${buildingIds}`)

export const pageDormRoom = (data) => request.post('/dorm/room/pageList', data)
export const getDormRoom = (roomId) => request.get(`/dorm/room/${roomId}`)
export const addDormRoom = (data) => request.post('/dorm/room/add', data)
export const editDormRoom = (data) => request.put('/dorm/room/edit', data)
export const deleteDormRoom = (roomIds) => request.delete(`/dorm/room/${roomIds}`)

export const pageDormBed = (data) => request.post('/dorm/bed/pageList', data)
export const getDormBed = (bedId) => request.get(`/dorm/bed/${bedId}`)
export const addDormBed = (data) => request.post('/dorm/bed/add', data)
export const editDormBed = (data) => request.put('/dorm/bed/edit', data)
export const deleteDormBed = (bedIds) => request.delete(`/dorm/bed/${bedIds}`)
export const batchGenerateDormBed = (data) => request.post('/dorm/bed/batchGenerate', data)
export const lockDormBed = (bedId) => request.put(`/dorm/bed/lock/${bedId}`)
export const unlockDormBed = (bedId) => request.put(`/dorm/bed/unlock/${bedId}`)

export const addDormSelfSelectRule = (data) => request.post('/dorm/self-select-rule/add', data)
export const editDormSelfSelectRule = (data) => request.put('/dorm/self-select-rule/edit', data)
export const deleteDormSelfSelectRule = (ruleId) => request.delete(`/dorm/self-select-rule/${ruleId}`)
export const pageDormSelfSelectRule = (data) => request.post('/dorm/self-select-rule/pageList', data)

export const pageDormAssignmentBatch = (data) => request.post('/dorm/assignment-batch/pageList', data)
export const precheckDormAssignment = (data) => request.post('/dorm/assignment-batch/precheck', data)
export const executeDormAssignment = (data) => request.post('/dorm/assignment-batch/execute', data)
export const getDormAssignmentBatchDetail = (batchId) => request.get(`/dorm/assignment-batch/${batchId}`)
export const exportDormAssignmentBatch = (data) => request({
  url: '/dorm/assignment-batch/export',
  method: 'post',
  data,
  responseType: 'blob'
})

export const pageDormAssignmentRecord = (data) => request.post('/dorm/bed/record/pageList', data)
