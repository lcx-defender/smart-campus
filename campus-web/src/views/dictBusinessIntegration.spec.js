import { describe, expect, it } from 'vitest'
import { readFileSync } from 'node:fs'
import { resolve } from 'node:path'

const pages = [
  'src/views/system/user/index.vue',
  'src/views/system/role/index.vue',
  'src/views/system/dept/index.vue',
  'src/views/campus/student/index.vue',
  'src/views/campus/teacher/index.vue',
  'src/views/campus/leaveInfo/index.vue'
]

describe('business pages dictionary integration', () => {
  it.each(pages)('%s uses shared dictionary infrastructure', file => {
    const source = readFileSync(resolve(process.cwd(), file), 'utf8')
    expect(source).toContain('DICT_TYPES')
    expect(source).toContain('useDict')
    expect(source).not.toMatch(/const\s+(sexMap|userStatusTagMap|academicStatusMap|positionStatusMap|leaveTypeMap|approvalStatusMap)\b/)
  })
})
