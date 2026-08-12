import { describe, expect, it } from 'vitest'
import { readFileSync } from 'node:fs'
import { resolve } from 'node:path'

describe('dormitory dictionary integration', () => {
  it.each(['apartment/index.vue', 'record/index.vue'])('%s uses shared numeric dictionaries', file => {
    const source = readFileSync(resolve(process.cwd(), 'src/views/campus/dorm', file), 'utf8')
    expect(source).toContain('DICT_TYPES')
    expect(source).toContain('useDict')
    expect(source).not.toMatch(/const\s+(bedStatusMap|roomStatusMap|buildingGenderMap|operateTypeMap)\b/)
  })

  it('keeps state machine button checks numeric', () => {
    const source = readFileSync(resolve(process.cwd(), 'src/views/campus/dorm/apartment/index.vue'), 'utf8')
    expect(source).toContain('bed.status === 0')
    expect(source).toContain('bed.status === 2')
  })
})
