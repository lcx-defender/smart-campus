import { describe, expect, it } from 'vitest'
import { readFileSync } from 'node:fs'
import { join } from 'node:path'

describe('knowledge management page', () => {
  it('contains KB, scope, document and ingestion status management', () => {
    const source = readFileSync(join(process.cwd(), 'src/views/ai/knowledge/index.vue'), 'utf8')
    expect(source).toContain('知识库管理')
    expect(source).toContain('全校可见')
    expect(source).toContain('上传文档')
    expect(source).toContain('解析/索引状态')
    expect(source).toContain('Number.isInteger')
  })
})
