import request from '@/utils/request.js'
import { postSse } from '@/utils/ai/sse.js'

export const createConversation = title => request.post('/ai/conversation', { title })
export const pageConversation = params => request.get('/ai/conversation', { params })
export const renameConversation = (id, title) => request.put(`/ai/conversation/${id}`, { title })
export const pageMessage = (id, params) => request.get(`/ai/conversation/${id}/message`, { params })
export const deleteConversation = id => request.delete(`/ai/conversation/${id}`)
export const answerConversation = (id, data, options) => postSse(`/ai/conversation/${id}/answer`, data, options)
