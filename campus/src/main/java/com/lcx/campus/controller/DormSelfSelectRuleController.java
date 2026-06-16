package com.lcx.campus.controller;

import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.dto.DormSelfSelectRuleSaveDto;
import com.lcx.campus.domain.query.DormSelfSelectRuleQuery;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.service.IDormSelfSelectRuleService;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 宿舍自选规则管理控制器。
 */
@RestController
@RequestMapping("/dorm/self-select-rule")
public class DormSelfSelectRuleController {

    @Resource
    private IDormSelfSelectRuleService ruleService;

    /**
     * 分页查询宿舍自选规则。
     *
     * @param query 查询参数
     * @return 自选规则分页数据
     */
    @PreAuthorize("hasAnyAuthority('dorm:self-select-rule:list')")
    @PostMapping("/pageList")
    public Result pageList(@RequestBody DormSelfSelectRuleQuery query) {
        return Result.success("自选规则分页查询成功", ruleService.pageRule(query));
    }

    /**
     * 新增宿舍自选规则。
     *
     * @param dto 自选规则保存参数
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:self-select-rule:add')")
    @Log(title = "新增自选规则", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public Result add(@Validated @RequestBody DormSelfSelectRuleSaveDto dto) {
        return ruleService.addRule(dto) ? Result.success("新增成功") : Result.fail("新增失败");
    }

    /**
     * 修改宿舍自选规则。
     *
     * @param dto 自选规则保存参数
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:self-select-rule:edit')")
    @Log(title = "修改自选规则", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public Result edit(@Validated @RequestBody DormSelfSelectRuleSaveDto dto) {
        return ruleService.editRule(dto) ? Result.success("修改成功") : Result.fail("修改失败");
    }

    /**
     * 删除宿舍自选规则。
     *
     * @param ruleId 自选规则ID
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:self-select-rule:remove')")
    @Log(title = "删除自选规则", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ruleId}")
    public Result delete(@PathVariable Long ruleId) {
        return ruleService.deleteRule(ruleId) ? Result.success("删除成功") : Result.fail("删除失败");
    }
}
