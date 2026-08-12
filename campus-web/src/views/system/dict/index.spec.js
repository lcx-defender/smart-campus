import { describe, expect, it } from 'vitest'
import { readFileSync } from 'node:fs'
import { resolve } from 'node:path'

describe('dictionary management page contract', () => {
  it('implements type list, permissions, drawer and no export', () => {
    const source = readFileSync(resolve(process.cwd(), 'src/views/system/dict/index.vue'), 'utf8')
    expect(source).toContain('pageDictTypes')
    expect(source).toContain('DictDataDrawer')
    expect(source).toContain('checkPermi')
    expect(source).toContain('dataCount')
    expect(source).not.toMatch(/exportDict|导出/)
  })
})
