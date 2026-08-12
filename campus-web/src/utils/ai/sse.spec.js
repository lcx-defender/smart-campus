import { describe, expect, it } from 'vitest'
import { SseParser } from './sse.js'

describe('SSE parser', () => {
  it('handles Chinese split across chunks and multiple events in one chunk', () => {
    const events = [], parser = new SseParser(event => events.push(event))
    const bytes = new TextEncoder().encode('event: answer\ndata: {"type":1,"content":"你好"}\n\nevent: answer\ndata: {"type":3}\n\n')
    parser.push(bytes.slice(0, 37)); parser.push(bytes.slice(37)); parser.finish()
    expect(events.map(e => e.data.type)).toEqual([1, 3])
    expect(events[0].data.content).toBe('你好')
  })
})
