import { describe, expect, it } from 'vitest'
import { getDictLabel, normalizeDictValue } from './dict.js'

describe('dictionary helpers', () => {
  const options = [{ value: 1, label: '正常' }]

  it('keeps numeric codes numeric and resolves labels', () => {
    expect(normalizeDictValue('1')).toBe(1)
    expect(getDictLabel(options, 1)).toBe('正常')
  })

  it('falls back to the original value when no option matches', () => {
    expect(getDictLabel(options, 9)).toBe('9')
    expect(getDictLabel(options, null)).toBe('')
  })
})
