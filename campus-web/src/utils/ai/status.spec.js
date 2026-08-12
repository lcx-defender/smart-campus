import { describe, expect, it } from 'vitest'
import { assertIntegerEnumCode, documentStatusLabel } from './status.js'

describe('AI integer status contract', () => {
  it('accepts integers and rejects string, enum name, decimal and null', () => {
    expect(documentStatusLabel(4)).toBe('已启用')
    for (const value of ['4', 'ACTIVE', 4.5, null]) {
      expect(() => assertIntegerEnumCode(value, 'status')).toThrow()
    }
  })
})
