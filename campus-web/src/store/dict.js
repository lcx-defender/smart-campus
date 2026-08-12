import { defineStore } from 'pinia'

export const useDictStore = defineStore('dict', {
  state: () => ({ cache: {} }),
  actions: {
    getDict(dictType) {
      return Object.prototype.hasOwnProperty.call(this.cache, dictType) ? this.cache[dictType] : undefined
    },
    setDict(dictType, options) {
      this.cache[dictType] = Array.isArray(options) ? options : []
    },
    removeDict(dictType) {
      delete this.cache[dictType]
    },
    clearDict() {
      this.cache = {}
    }
  }
})
