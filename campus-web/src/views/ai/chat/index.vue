<template>
  <div class="chat-shell">
    <aside><div class="aside-head"><strong>会话</strong><el-button circle type="primary" @click="create">+</el-button></div>
      <div v-for="item in conversations" :key="item.conversationId" class="conversation" :class="{active:item.conversationId===currentId}" @click="open(item)">
        <span>{{ item.title }}</span><el-dropdown trigger="click" @click.stop><span>···</span><template #dropdown><el-dropdown-menu>
          <el-dropdown-item @click="rename(item)">重命名</el-dropdown-item><el-dropdown-item @click="remove(item)">删除</el-dropdown-item>
        </el-dropdown-menu></template></el-dropdown></div>
    </aside>
    <main><header><h2>校园知识助手</h2><p>答案仅依据你有权查看的校内知识库生成。</p></header>
      <section class="messages" ref="messageBox">
        <div v-if="!messages.length" class="empty">可以询问校规校纪、学生手册和规章制度。</div>
        <article v-for="message in messages" :key="message.key || message.messageId" :class="['message', message.roleCode===0?'user':'assistant']">
          <div class="bubble">{{ message.content }}</div>
          <details v-if="message.citations?.length"><summary>引用来源（{{ message.citations.length }}）</summary>
            <div v-for="citation in message.citations" :key="citation.chunkId" class="citation">
              文档 {{ citation.documentId }} · 版本 {{ citation.versionNo }}<span v-if="citation.pageNumber"> · 第 {{ citation.pageNumber }} 页</span><span v-if="citation.sectionPath"> · {{ citation.sectionPath }}</span>
            </div></details>
        </article>
      </section>
      <footer><el-select v-model="knowledgeBaseIds" multiple placeholder="选择知识库 ID"><el-option v-for="id in availableKbIds" :key="id" :label="`知识库 ${id}`" :value="id" /></el-select>
        <el-input v-model="question" type="textarea" :rows="3" placeholder="请输入问题" @keydown.ctrl.enter="send" />
        <div><el-button v-if="streaming" @click="stop">停止</el-button><el-button type="primary" :disabled="!question.trim()||!knowledgeBaseIds.length||streaming" @click="send">发送</el-button></div>
      </footer>
    </main>
  </div>
</template>

<script setup>
import { nextTick, onMounted, ref } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import * as api from '@/api/ai/conversation.js'
import { pageKnowledgeBase } from '@/api/ai/knowledge.js'
import { assertIntegerEnumCode } from '@/utils/ai/status.js'

const conversations=ref([]), currentId=ref(null), messages=ref([]), question=ref(''), streaming=ref(false)
const knowledgeBaseIds=ref([]), availableKbIds=ref([]), messageBox=ref(), controller=ref(null)
const unwrap=r=>r?.data??r
async function loadConversations(){const d=unwrap(await api.pageConversation({pageNo:1,pageSize:100})); conversations.value=d?.items??d?.list??[]}
async function loadKbs(){const d=unwrap(await pageKnowledgeBase({status:0,pageNo:1,pageSize:100})); const list=d?.items??d?.list??[]; availableKbIds.value=list.map(x=>x.knowledgeBaseId); if(!knowledgeBaseIds.value.length)knowledgeBaseIds.value=availableKbIds.value.slice(0,1)}
async function create(){const id=unwrap(await api.createConversation('新会话')); await loadConversations(); const item=conversations.value.find(x=>x.conversationId===id); if(item)await open(item)}
async function open(item){currentId.value=item.conversationId; const d=unwrap(await api.pageMessage(item.conversationId,{pageNo:1,pageSize:100})); messages.value=(d?.items??d?.list??[]).map(x=>({...x,citations:x.citations??[]})); scroll()}
async function rename(item){const {value}=await ElMessageBox.prompt('请输入新标题','重命名',{inputValue:item.title}); await api.renameConversation(item.conversationId,value); await loadConversations()}
async function remove(item){await ElMessageBox.confirm('会话历史将立即永久删除，操作审计仍保留。是否继续？','删除会话',{type:'warning'}); await api.deleteConversation(item.conversationId); if(currentId.value===item.conversationId){currentId.value=null;messages.value=[]} await loadConversations()}
async function send(){if(!currentId.value)await create(); const text=question.value.trim(); question.value=''; messages.value.push({key:`u-${Date.now()}`,roleCode:0,content:text}); const answer={key:`a-${Date.now()}`,roleCode:1,content:'',citations:[]};messages.value.push(answer);streaming.value=true;controller.value=new AbortController();scroll()
  try{await api.answerConversation(currentId.value,{question:text,knowledgeBaseIds:knowledgeBaseIds.value},{signal:controller.value.signal,onEvent:({data})=>{assertIntegerEnumCode(data.type,'type');assertIntegerEnumCode(data.messageStatus,'messageStatus');if(data.type===1)answer.content+=data.content??'';if(data.type===2&&data.citation)answer.citations.push(data.citation);if(data.type===5)answer.content=data.content;scroll()}})}catch(e){if(e.name!=='AbortError')ElMessage.error('回答中断，请手动重试')}finally{streaming.value=false;controller.value=null;await loadConversations()}}
function stop(){controller.value?.abort()}
function scroll(){nextTick(()=>{if(messageBox.value)messageBox.value.scrollTop=messageBox.value.scrollHeight})}
onMounted(async()=>{await Promise.all([loadConversations(),loadKbs()]);if(conversations.value[0])await open(conversations.value[0])})
</script>

<style scoped>
.chat-shell{display:grid;grid-template-columns:260px 1fr;height:calc(100vh - 84px);background:#f4f6f8}.chat-shell aside{padding:18px;background:#172033;color:#fff;overflow:auto}.aside-head,.conversation{display:flex;align-items:center;justify-content:space-between}.conversation{padding:12px;margin-top:8px;border-radius:10px;cursor:pointer;color:#cbd5e1}.conversation.active,.conversation:hover{background:#26334c;color:#fff}main{display:grid;grid-template-rows:auto 1fr auto;min-width:0}main header{padding:20px 28px;background:#fff;border-bottom:1px solid #e5e7eb}h2,p{margin:0}p{margin-top:5px;color:#64748b}.messages{padding:24px;overflow:auto}.empty{text-align:center;color:#94a3b8;margin-top:15vh}.message{display:flex;flex-direction:column;margin-bottom:18px}.message.user{align-items:flex-end}.bubble{max-width:760px;padding:13px 16px;border-radius:14px;background:#fff;white-space:pre-wrap;line-height:1.7}.user .bubble{background:#2563eb;color:#fff}.message details{max-width:760px;margin-top:8px;color:#475569}.citation{padding:6px 0;border-bottom:1px solid #e2e8f0}footer{display:grid;grid-template-columns:220px 1fr auto;gap:12px;align-items:end;padding:16px 24px;background:#fff;border-top:1px solid #e5e7eb}
</style>
