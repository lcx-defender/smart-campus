package com.lcx.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lcx.campus.domain.dto.DormSelfSelectRuleSaveDto;
import com.lcx.campus.domain.po.DormSelfSelectRule;
import com.lcx.campus.domain.query.DormSelfSelectRuleQuery;
import com.lcx.campus.domain.vo.PageVo;

public interface IDormSelfSelectRuleService extends IService<DormSelfSelectRule> {
    PageVo<DormSelfSelectRule> pageRule(DormSelfSelectRuleQuery query);
    boolean addRule(DormSelfSelectRuleSaveDto dto);
    boolean editRule(DormSelfSelectRuleSaveDto dto);
    boolean deleteRule(Long ruleId);
}
