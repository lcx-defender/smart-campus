package com.lcx.campus.ai.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.lcx.campus.ai.domain.model.KnowledgeBase;
import com.lcx.campus.ai.infrastructure.persistence.mapper.AiKnowledgeBaseDeptMapper;
import com.lcx.campus.ai.infrastructure.persistence.mapper.AiKnowledgeBaseMapper;
import com.lcx.campus.ai.infrastructure.persistence.mapper.AiKnowledgeBaseRoleMapper;
import com.lcx.campus.ai.infrastructure.persistence.po.AiKnowledgeBasePo;
import com.lcx.campus.ai.infrastructure.persistence.repository.AiKnowledgeBaseRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Collection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiRepositoryTenantIsolationTest {

    @Test
    void findByIdAlwaysFiltersTenantAndKnowledgeBaseId() {
        AiKnowledgeBaseMapper mapper = mock(AiKnowledgeBaseMapper.class);
        AiKnowledgeBasePo expected = new AiKnowledgeBasePo();
        expected.setKnowledgeBaseId(21L);
        expected.setTenantId(7L);
        when(mapper.selectOne(any(Wrapper.class))).thenReturn(expected);
        AiKnowledgeBaseRepository repository = new AiKnowledgeBaseRepository(mapper,
                mock(AiKnowledgeBaseRoleMapper.class), mock(AiKnowledgeBaseDeptMapper.class));

        assertThat(repository.findById(7L, 21L)).contains(new KnowledgeBase(
                21L, 7L, null, null, null, null, null, null));

        ArgumentCaptor<Wrapper<AiKnowledgeBasePo>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectOne(captor.capture());
        Wrapper<AiKnowledgeBasePo> wrapper = captor.getValue();
        assertThat(wrapper.getSqlSegment()).contains("tenant_id").contains("knowledge_base_id");
        AbstractWrapper<?, ?, ?> abstractWrapper = (AbstractWrapper<?, ?, ?>) wrapper;
        Collection<Object> values = abstractWrapper.getParamNameValuePairs().values();
        assertThat(values).contains(7L, 21L);
    }
}
