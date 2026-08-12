package com.lcx.campus.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcx.campus.domain.po.LoginInfo;
import com.lcx.campus.domain.po.OperateLog;
import com.lcx.campus.domain.query.LoginInfoQuery;
import com.lcx.campus.domain.query.OperateLogQuery;
import com.lcx.campus.mapper.LoginInfoMapper;
import com.lcx.campus.mapper.OperateLogMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SuppressWarnings("unchecked")
class LogListOrderingTest {

    @Test
    void operationLogsOrderNewestFirstWithStableIdTieBreaker() {
        initializeTableInfo(OperateLog.class);
        OperateLogMapper mapper = mock(OperateLogMapper.class);
        when(mapper.selectPage(any(Page.class), any(Wrapper.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        OperateLogServiceImpl service = new OperateLogServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", mapper);

        service.pageList(new OperateLogQuery());

        ArgumentCaptor<Wrapper<OperateLog>> wrapperCaptor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectPage(any(Page.class), wrapperCaptor.capture());
        assertDescendingOrder(wrapperCaptor.getValue().getSqlSegment(), "create_time", "operate_id");
    }

    @Test
    void loginLogsOrderNewestFirstWithStableIdTieBreaker() {
        initializeTableInfo(LoginInfo.class);
        LoginInfoMapper mapper = mock(LoginInfoMapper.class);
        when(mapper.selectPage(any(Page.class), any(Wrapper.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        LoginInfoServiceImpl service = new LoginInfoServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", mapper);

        service.getLoginInfoList(new LoginInfoQuery());

        ArgumentCaptor<Wrapper<LoginInfo>> wrapperCaptor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectPage(any(Page.class), wrapperCaptor.capture());
        assertDescendingOrder(wrapperCaptor.getValue().getSqlSegment(), "login_time", "info_id");
    }

    private void assertDescendingOrder(String sqlSegment, String timeColumn, String idColumn) {
        String normalized = sqlSegment.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        int orderPosition = normalized.indexOf("order by");
        int timePosition = normalized.indexOf(timeColumn + " desc", orderPosition);
        int idPosition = normalized.indexOf(idColumn + " desc", timePosition);
        assertTrue(orderPosition >= 0 && timePosition > orderPosition && idPosition > timePosition,
                () -> "日志排序必须先按时间倒序，再按主键倒序，实际 SQL：" + sqlSegment);
    }

    private void initializeTableInfo(Class<?> entityType) {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        assistant.setCurrentNamespace(getClass().getName());
        TableInfoHelper.initTableInfo(assistant, entityType);
    }
}
