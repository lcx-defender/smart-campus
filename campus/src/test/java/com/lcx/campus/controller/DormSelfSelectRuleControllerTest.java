package com.lcx.campus.controller;

import com.lcx.campus.constant.HttpStatus;
import com.lcx.campus.domain.dto.DormSelfSelectRuleSaveDto;
import com.lcx.campus.domain.query.DormSelfSelectRuleQuery;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.service.IDormSelfSelectRuleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DormSelfSelectRuleControllerTest {

    @Mock
    private IDormSelfSelectRuleService ruleService;

    private DormSelfSelectRuleController controller;

    @BeforeEach
    void setUp() {
        controller = new DormSelfSelectRuleController();
        ReflectionTestUtils.setField(controller, "ruleService", ruleService);
    }

    @Test
    void addRuleReturnsSuccessWhenServiceSucceeds() {
        DormSelfSelectRuleSaveDto dto = new DormSelfSelectRuleSaveDto();
        when(ruleService.addRule(dto)).thenReturn(true);

        Result result = controller.add(dto);

        assertEquals(HttpStatus.SUCCESS, result.getCode());
        verify(ruleService).addRule(dto);
    }

    @Test
    void pageListDelegatesToService() {
        DormSelfSelectRuleQuery query = new DormSelfSelectRuleQuery();
        when(ruleService.pageRule(query)).thenReturn(new PageVo<>());

        Result result = controller.pageList(query);

        assertEquals(HttpStatus.SUCCESS, result.getCode());
        verify(ruleService).pageRule(query);
    }
}
