export class SseParser {
  constructor(onEvent) { this.onEvent = onEvent; this.decoder = new TextDecoder(); this.buffer = '' }
  push(bytes) { this.buffer += this.decoder.decode(bytes, { stream: true }); this.drain() }
  finish() { this.buffer += this.decoder.decode(); this.drain(true) }
  drain(flush = false) {
    const blocks = this.buffer.split(/\r?\n\r?\n/); this.buffer = flush ? '' : blocks.pop()
    for (const block of blocks) {
      if (!block.trim()) continue
      let event = 'message'; const data = []
      for (const line of block.split(/\r?\n/)) {
        if (line.startsWith('event:')) event = line.slice(6).trim()
        if (line.startsWith('data:')) data.push(line.slice(5).trimStart())
      }
      const raw = data.join('\n'); this.onEvent({ event, data: raw ? JSON.parse(raw) : null })
    }
  }
}

export async function postSse(url, body, { signal, onEvent }) {
  const token = getToken()
  const response = await fetch(`${import.meta.env.VITE_APP_BASE_API}${url}`, {
    method: 'POST', headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: token } : {}) },
    body: JSON.stringify(body), signal
  })
  if (!response.ok || !response.body) throw new Error(`SSE 请求失败: ${response.status}`)
  const parser = new SseParser(onEvent), reader = response.body.getReader()
  while (true) { const { done, value } = await reader.read(); if (done) break; parser.push(value) }
  parser.finish()
}
import { getToken } from '@/utils/token.js'
