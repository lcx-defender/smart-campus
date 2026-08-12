import request from '@/utils/request.js'

export const pageDictTypes = data => request.post('/dict-type/pageList', data)
export const getDictType = dictId => request.get(`/dict-type/${dictId}`)
export const listDictTypeOptions = () => request.get('/dict-type/options')
export const addDictType = data => request.post('/dict-type', data)
export const updateDictType = data => request.put('/dict-type', data)
export const deleteDictTypes = dictIds => request.delete(`/dict-type/${dictIds}`)
export const refreshDictCache = () => request.post('/dict-type/refresh-cache')

export const pageDictData = data => request.post('/dict-data/pageList', data)
export const getDictData = dictCode => request.get(`/dict-data/${dictCode}`)
export const getDictOptions = dictType => request.get(`/dict-data/type/${dictType}`)
export const addDictData = data => request.post('/dict-data', data)
export const updateDictData = data => request.put('/dict-data', data)
export const deleteDictData = dictCodes => request.delete(`/dict-data/${dictCodes}`)
