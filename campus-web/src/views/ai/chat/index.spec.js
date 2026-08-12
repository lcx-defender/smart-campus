import { describe, expect, it } from 'vitest'
import { readFileSync } from 'node:fs'
import { join } from 'node:path'

describe('multi conversation knowledge chat', () => {
  it('supports stream, citations and physical deletion notice without localStorage history', () => {
    const source = readFileSync(join(process.cwd(), 'src/views/ai/chat/index.vue'), 'utf8')
    expect(source).toContain('校园知识助手')
    expect(source).toContain('引用来源')
    expect(source).toContain('会话历史将立即永久删除，操作审计仍保留')
    expect(source).not.toContain('localStorage')
  })
})
