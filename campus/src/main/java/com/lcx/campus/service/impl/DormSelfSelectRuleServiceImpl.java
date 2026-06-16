package com.lcx.campus.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcx.campus.domain.dto.DormSelfSelectRuleSaveDto;
import com.lcx.campus.domain.po.DormSelfSelectRule;
import com.lcx.campus.domain.po.DormSelfSelectRuleBuilding;
import com.lcx.campus.domain.po.DormSelfSelectRuleRoom;
import com.lcx.campus.domain.query.DormSelfSelectRuleQuery;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.exception.dorm.DormDataNotFoundException;
import com.lcx.campus.exception.dorm.DormInvalidRequestException;
import com.lcx.campus.exception.dorm.DormStateException;
import com.lcx.campus.mapper.DormSelfSelectRuleBuildingMapper;
import com.lcx.campus.mapper.DormSelfSelectRuleMapper;
import com.lcx.campus.mapper.DormSelfSelectRuleRoomMapper;
import com.lcx.campus.service.IDormSelfSelectRuleService;
import com.lcx.campus.utils.SecurityUtils;
import com.lcx.campus.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class DormSelfSelectRuleServiceImpl extends ServiceImpl<DormSelfSelectRuleMapper, DormSelfSelectRule> implements IDormSelfSelectRuleService {

    @Resource
    private DormSelfSelectRuleBuildingMapper buildingMapper;
    @Resource
    private DormSelfSelectRuleRoomMapper roomMapper;

    @Override
    public PageVo<DormSelfSelectRule> pageRule(DormSelfSelectRuleQuery query) {
        Long tenantId = SecurityUtils.getTenantId();
        Page<DormSelfSelectRule> page = lambdaQuery()
                .eq(tenantId != null, DormSelfSelectRule::getTenantId, tenantId)
                .eq(query.getMajorId() != null, DormSelfSelectRule::getMajorId, query.getMajorId())
                .eq(query.getInstituteId() != null, DormSelfSelectRule::getInstituteId, query.getInstituteId())
                .eq(StringUtils.hasText(query.getGrade()), DormSelfSelectRule::getGrade, query.getGrade())
                .page(query.toMpPage());
        return PageVo.of(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addRule(DormSelfSelectRuleSaveDto dto) {
        validateRule(dto, false);
        DormSelfSelectRule rule = new DormSelfSelectRule();
        BeanUtils.copyProperties(dto, rule);
        rule.setTenantId(SecurityUtils.getTenantId());
        rule.setCreateBy(SecurityUtils.getUsername());
        rule.setCreateTime(LocalDateTime.now());
        save(rule);
        saveScope(rule.getRuleId(), dto);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean editRule(DormSelfSelectRuleSaveDto dto) {
        DormSelfSelectRule old = getById(dto.getRuleId());
        if (old == null) {
            throw new DormDataNotFoundException("自选规则不存在");
        }
        if (!LocalDateTime.now().isBefore(old.getStartTime())) {
            throw new DormStateException("规则已开始或已结束，不允许编辑");
        }
        validateRule(dto, true);
        DormSelfSelectRule rule = new DormSelfSelectRule();
        BeanUtils.copyProperties(dto, rule);
        rule.setTenantId(old.getTenantId());
        rule.setUpdateBy(SecurityUtils.getUsername());
        rule.setUpdateTime(LocalDateTime.now());
        updateById(rule);
        buildingMapper.delete(Wrappers.<DormSelfSelectRuleBuilding>lambdaQuery().eq(DormSelfSelectRuleBuilding::getRuleId, dto.getRuleId()));
        roomMapper.delete(Wrappers.<DormSelfSelectRuleRoom>lambdaQuery().eq(DormSelfSelectRuleRoom::getRuleId, dto.getRuleId()));
        saveScope(dto.getRuleId(), dto);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRule(Long ruleId) {
        DormSelfSelectRule rule = getById(ruleId);
        if (rule == null) {
            return true;
        }
        if (!LocalDateTime.now().isBefore(rule.getStartTime())) {
            throw new DormStateException("规则已开始或已结束，不允许删除");
        }
        buildingMapper.delete(Wrappers.<DormSelfSelectRuleBuilding>lambdaQuery().eq(DormSelfSelectRuleBuilding::getRuleId, ruleId));
        roomMapper.delete(Wrappers.<DormSelfSelectRuleRoom>lambdaQuery().eq(DormSelfSelectRuleRoom::getRuleId, ruleId));
        return removeById(ruleId);
    }

    private void validateRule(DormSelfSelectRuleSaveDto dto, boolean update) {
        if (!dto.getStartTime().isBefore(dto.getEndTime())) {
            throw new DormInvalidRequestException("开始时间必须早于结束时间");
        }
        Long overlap = lambdaQuery()
                .eq(DormSelfSelectRule::getTenantId, SecurityUtils.getTenantId())
                .eq(DormSelfSelectRule::getGrade, dto.getGrade())
                .eq(DormSelfSelectRule::getInstituteId, dto.getInstituteId())
                .eq(DormSelfSelectRule::getMajorId, dto.getMajorId())
                .ne(update && dto.getRuleId() != null, DormSelfSelectRule::getRuleId, dto.getRuleId())
                .lt(DormSelfSelectRule::getStartTime, dto.getEndTime())
                .gt(DormSelfSelectRule::getEndTime, dto.getStartTime())
                .count();
        if (overlap > 0) {
            throw new DormStateException("同一学生范围的自选时间段不能重叠");
        }
    }

    private void saveScope(Long ruleId, DormSelfSelectRuleSaveDto dto) {
        dto.getBuildingIds().forEach(buildingId -> buildingMapper.insert(new DormSelfSelectRuleBuilding().setRuleId(ruleId).setBuildingId(buildingId)));
        if (dto.getRoomIds() != null) {
            dto.getRoomIds().forEach(roomId -> roomMapper.insert(new DormSelfSelectRuleRoom().setRuleId(ruleId).setRoomId(roomId)));
        }
    }
}
