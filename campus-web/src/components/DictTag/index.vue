<template>
  <span class="dict-tag-list">
    <el-tag
      v-for="item in displayItems"
      :key="String(item.value)"
      :type="item.listClass || undefined"
      :class="item.cssClass || undefined"
      disable-transitions
    >
      {{ item.label }}
    </el-tag>
  </span>
</template>

<script setup>
import { computed } from 'vue'
import { normalizeDictValue } from '@/utils/dict.js'

const props = defineProps({
  options: { type: Array, default: () => [] },
  value: { type: [Number, String, Array], default: null }
})

const displayItems = computed(() => {
  const values = Array.isArray(props.value) ? props.value : [props.value]
  return values
    .filter(value => value !== null && value !== undefined && value !== '')
    .map(value => {
      const normalized = normalizeDictValue(value)
      return props.options.find(option => normalizeDictValue(option.value) === normalized)
        || { value: normalized, label: String(value), listClass: '' }
    })
})
</script>

<style scoped>
.dict-tag-list {
  display: inline-flex;
  flex-wrap: wrap;
  gap: 4px;
}
</style>
