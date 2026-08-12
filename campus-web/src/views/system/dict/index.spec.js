import { describe, expect, it } from 'vitest'
import { readFileSync } from 'node:fs'
import { resolve } from 'node:path'

describe('dictionary management page contract', () => {
  it('implements type list and drawer without frontend permission checks or export', () => {
    const source = readFileSync(resolve(process.cwd(), 'src/views/system/dict/index.vue'), 'utf8')
    expect(source).toContain('pageDictTypes')
    expect(source).toContain('DictDataDrawer')
    expect(source).not.toContain('checkPermi')
    expect(source).toContain('dataCount')
    expect(source).not.toMatch(/exportDict|导出/)
  })
})
