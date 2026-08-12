import { onMounted, reactive, toRefs } from 'vue'
import { getDictOptions } from '@/api/system/dict.js'
import { useDictStore } from '@/store/dict.js'

export const normalizeDictValue = value => {
  if (value === null || value === undefined || value === '') return value
  const numeric = Number(value)
  return Number.isInteger(numeric) ? numeric : value
}

export const getDictLabel = (options, value) => {
  if (value === null || value === undefined || value === '') return ''
  const normalized = normalizeDictValue(value)
  const option = (options || []).find(item => normalizeDictValue(item.value) === normalized)
  return option?.label ?? String(value)
}

export const useDict = (...dictTypes) => {
  const dictStore = useDictStore()
  const state = reactive(Object.fromEntries(dictTypes.map(type => [type, dictStore.getDict(type) || []])))

  const load = async dictType => {
    const cached = dictStore.getDict(dictType)
    if (cached !== undefined) {
      state[dictType] = cached
      return cached
    }
    const response = await getDictOptions(dictType)
    const options = (response.data || []).map(item => ({
      ...item,
      value: normalizeDictValue(item.value)
    }))
    dictStore.setDict(dictType, options)
    state[dictType] = options
    return options
  }

  const reload = async dictType => {
    dictStore.removeDict(dictType)
    return load(dictType)
  }

  onMounted(() => Promise.all(dictTypes.map(load)))
  return { ...toRefs(state), loadDict: load, reloadDict: reload }
}
