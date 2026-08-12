import { describe, expect, it } from 'vitest'
import { readFileSync } from 'node:fs'
import { resolve } from 'node:path'

describe('dictionary data drawer contract', () => {
  it('uses bounded numeric fields and does not edit cssClass', () => {
    const source = readFileSync(resolve(process.cwd(), 'src/views/system/dict/DictDataDrawer.vue'), 'utf8')
    expect(source).toContain(':max="255"')
    expect(source).toContain(':max="65535"')
    expect(source).toContain('修改编码可能影响历史数据回显')
    expect(source).toContain('listClass')
    expect(source).not.toContain('v-model="form.cssClass"')
  })
})
