import { beforeEach, describe, expect, it } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useDictStore } from './dict.js'

describe('dictionary store', () => {
  beforeEach(() => setActivePinia(createPinia()))

  it('stores, removes and clears dictionary options', () => {
    const store = useDictStore()
    store.setDict('test_type', [{ value: 1, label: '正常' }])
    expect(store.getDict('test_type')).toHaveLength(1)
    store.removeDict('test_type')
    expect(store.getDict('test_type')).toBeUndefined()
    store.setDict('test_type', [])
    store.clearDict()
    expect(store.getDict('test_type')).toBeUndefined()
  })
})
