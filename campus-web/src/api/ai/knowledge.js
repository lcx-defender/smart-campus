import request from '@/utils/request.js'

export const pageKnowledgeBase = data => request.post('/ai/knowledge-base/page', data)
export const getKnowledgeBase = id => request.get(`/ai/knowledge-base/${id}`)
export const createKnowledgeBase = data => request.post('/ai/knowledge-base', data)
export const updateKnowledgeBase = (id, data) => request.put(`/ai/knowledge-base/${id}`, data)
export const changeKnowledgeBaseStatus = (id, status) => request.put(`/ai/knowledge-base/${id}/status`, { status })
export const deleteKnowledgeBase = id => request.delete(`/ai/knowledge-base/${id}`)

export const pageKnowledgeDocument = (knowledgeBaseId, data) =>
  request.post(`/ai/knowledge-base/${knowledgeBaseId}/document/page`, data)
export const getKnowledgeDocument = (knowledgeBaseId, documentId) =>
  request.get(`/ai/knowledge-base/${knowledgeBaseId}/document/${documentId}`)
export const uploadKnowledgeDocument = (knowledgeBaseId, file) => {
  const data = new FormData(); data.append('file', file)
  return request.post(`/ai/knowledge-base/${knowledgeBaseId}/document`, data)
}
export const updateKnowledgeDocument = (knowledgeBaseId, documentId, file) => {
  const data = new FormData(); data.append('file', file)
  return request.put(`/ai/knowledge-base/${knowledgeBaseId}/document/${documentId}/content`, data)
}
export const changeKnowledgeDocumentStatus = (knowledgeBaseId, documentId, status) =>
  request.put(`/ai/knowledge-base/${knowledgeBaseId}/document/${documentId}/status`, { status })
export const retryKnowledgeDocument = (knowledgeBaseId, documentId) =>
  request.post(`/ai/knowledge-base/${knowledgeBaseId}/document/${documentId}/retry`)
export const deleteKnowledgeDocument = (knowledgeBaseId, documentId) =>
  request.delete(`/ai/knowledge-base/${knowledgeBaseId}/document/${documentId}`)
