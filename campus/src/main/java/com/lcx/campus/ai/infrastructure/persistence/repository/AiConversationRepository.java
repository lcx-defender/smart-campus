package com.lcx.campus.ai.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcx.campus.ai.domain.model.Conversation;
import com.lcx.campus.ai.domain.model.ConversationMessage;
import com.lcx.campus.ai.domain.model.ConversationPage;
import com.lcx.campus.ai.infrastructure.persistence.mapper.*;
import com.lcx.campus.ai.infrastructure.persistence.po.*;
import com.lcx.campus.ai.port.ConversationStorePort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;

@Repository
public class AiConversationRepository implements ConversationStorePort {
    private final AiConversationMapper conversationMapper;
    private final AiMessageMapper messageMapper;
    private final AiMessageCitationMapper citationMapper;
    private final AiAnswerFeedbackMapper feedbackMapper;

    public AiConversationRepository(AiConversationMapper conversationMapper, AiMessageMapper messageMapper,
                                    AiMessageCitationMapper citationMapper, AiAnswerFeedbackMapper feedbackMapper) {
        this.conversationMapper = conversationMapper;
        this.messageMapper = messageMapper;
        this.citationMapper = citationMapper;
        this.feedbackMapper = feedbackMapper;
    }

    @Override
    public Long create(Long tenantId, Long userId, String title, Integer status) {
        AiConversationPo po = new AiConversationPo();
        po.setTenantId(tenantId); po.setUserId(userId); po.setTitle(title); po.setStatus(status);
        po.setCreateTime(LocalDateTime.now()); po.setUpdateTime(po.getCreateTime());
        conversationMapper.insert(po);
        return po.getConversationId();
    }

    @Override
    public Optional<Conversation> find(Long tenantId, Long userId, Long conversationId) {
        return Optional.ofNullable(conversationMapper.selectOne(ownerConversation(tenantId, userId, conversationId)))
                .map(this::toConversation);
    }

    @Override
    public ConversationPage<Conversation> page(Long tenantId, Long userId, int pageNo, int pageSize) {
        Page<AiConversationPo> page = conversationMapper.selectPage(Page.of(pageNo, pageSize),
                new QueryWrapper<AiConversationPo>().eq("tenant_id", tenantId).eq("user_id", userId)
                        .orderByDesc("update_time").orderByDesc("conversation_id"));
        return new ConversationPage<>(page.getTotal(), page.getPages(),
                page.getRecords().stream().map(this::toConversation).toList());
    }

    @Override
    public ConversationPage<ConversationMessage> messages(Long tenantId, Long userId, Long conversationId,
                                                          int pageNo, int pageSize) {
        Page<AiMessagePo> page = messageMapper.selectPage(Page.of(pageNo, pageSize),
                messageOwner(tenantId, userId, conversationId).orderByAsc("create_time").orderByAsc("message_id"));
        return new ConversationPage<>(page.getTotal(), page.getPages(),
                page.getRecords().stream().map(this::toMessage).toList());
    }

    @Override
    public List<ConversationMessage> recentMessages(Long tenantId, Long userId, Long conversationId, int limit) {
        List<AiMessagePo> rows = messageMapper.selectList(messageOwner(tenantId, userId, conversationId)
                .orderByDesc("message_id").last("LIMIT " + Math.max(1, limit)));
        List<AiMessagePo> chronological = new ArrayList<>(rows);
        Collections.reverse(chronological);
        return chronological.stream().map(this::toMessage).toList();
    }

    @Override
    public void rename(Long tenantId, Long userId, Long conversationId, String title) {
        AiConversationPo changes = new AiConversationPo();
        changes.setTitle(title); changes.setUpdateTime(LocalDateTime.now());
        conversationMapper.update(changes, new UpdateWrapper<AiConversationPo>().eq("tenant_id", tenantId)
                .eq("user_id", userId).eq("conversation_id", conversationId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDomain(Long tenantId, Long userId, Long conversationId) {
        feedbackMapper.delete(new QueryWrapper<AiAnswerFeedbackPo>().eq("tenant_id", tenantId)
                .eq("user_id", userId).eq("conversation_id", conversationId));
        citationMapper.delete(new QueryWrapper<AiMessageCitationPo>().eq("tenant_id", tenantId)
                .eq("user_id", userId).eq("conversation_id", conversationId));
        messageMapper.delete(messageOwner(tenantId, userId, conversationId));
        conversationMapper.delete(ownerConversation(tenantId, userId, conversationId));
    }

    private QueryWrapper<AiConversationPo> ownerConversation(Long tenantId, Long userId, Long conversationId) {
        return new QueryWrapper<AiConversationPo>().eq("tenant_id", tenantId).eq("user_id", userId)
                .eq("conversation_id", conversationId);
    }
    private QueryWrapper<AiMessagePo> messageOwner(Long tenantId, Long userId, Long conversationId) {
        return new QueryWrapper<AiMessagePo>().eq("tenant_id", tenantId).eq("user_id", userId)
                .eq("conversation_id", conversationId);
    }
    private Conversation toConversation(AiConversationPo po) {
        return new Conversation(po.getConversationId(), po.getTenantId(), po.getUserId(), po.getTitle(), po.getStatus(),
                po.getLastMessageTime(), po.getCreateTime(), po.getUpdateTime());
    }
    private ConversationMessage toMessage(AiMessagePo po) {
        return new ConversationMessage(po.getMessageId(), po.getConversationId(), po.getRoleCode(), po.getStatus(),
                po.getContent(), po.getErrorCode(), po.getErrorMessage(), po.getCreateTime(), po.getUpdateTime());
    }
}
