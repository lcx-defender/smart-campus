export const KNOWLEDGE_BASE_STATUS = Object.freeze(new Map([[0, '启用'], [1, '停用']]))
export const DOCUMENT_STATUS = Object.freeze(new Map([
  [0, '已上传'], [1, '解析中'], [2, '切块中'], [3, '索引中'], [4, '已启用'],
  [5, '失败'], [6, '需要 OCR'], [7, '已停用']
]))

export function assertIntegerEnumCode(value, fieldName) {
  if (!Number.isInteger(value)) throw new TypeError(`${fieldName} 必须是整数 number`)
  return value
}

export function enumLabel(map, value, fieldName = 'status') {
  assertIntegerEnumCode(value, fieldName)
  if (!map.has(value)) throw new RangeError(`${fieldName} 存在未知状态码: ${value}`)
  return map.get(value)
}

export const documentStatusLabel = value => enumLabel(DOCUMENT_STATUS, value, 'documentStatus')
export const knowledgeBaseStatusLabel = value => enumLabel(KNOWLEDGE_BASE_STATUS, value, 'knowledgeBaseStatus')
