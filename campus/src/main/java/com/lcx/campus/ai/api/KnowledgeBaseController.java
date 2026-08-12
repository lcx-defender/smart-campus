package com.lcx.campus.ai.api;

import com.lcx.campus.ai.api.dto.knowledge.KnowledgeBaseDetailsView;
import com.lcx.campus.ai.api.dto.knowledge.KnowledgeBasePageRequest;
import com.lcx.campus.ai.api.dto.knowledge.KnowledgeBasePageView;
import com.lcx.campus.ai.api.dto.knowledge.KnowledgeBaseSaveRequest;
import com.lcx.campus.ai.api.dto.knowledge.KnowledgeBaseStatusRequest;
import com.lcx.campus.ai.application.KnowledgeBaseApplicationService;
import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.BusinessType;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai/knowledge-base")
public class KnowledgeBaseController {

    private final KnowledgeBaseApplicationService service;

    public KnowledgeBaseController(KnowledgeBaseApplicationService service) {
        this.service = service;
    }

    @PostMapping("/page")
    @PreAuthorize("hasAuthority('ai:knowledge:list')")
    public Result page(@RequestBody KnowledgeBasePageRequest request) {
        return Result.success("知识库分页查询成功", KnowledgeBasePageView.from(
                service.page(request.getName(), request.getStatus(), request.getPageNo(), request.getPageSize())));
    }

    @GetMapping("/{knowledgeBaseId}")
    @PreAuthorize("hasAuthority('ai:knowledge:query')")
    public Result detail(@PathVariable Long knowledgeBaseId) {
        return Result.success("知识库详情查询成功",
                KnowledgeBaseDetailsView.from(service.detail(knowledgeBaseId)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ai:knowledge:add')")
    @Log(title = "知识库新增", businessType = BusinessType.INSERT)
    public Result create(@Valid @RequestBody KnowledgeBaseSaveRequest request) {
        Long id = service.create(request.getName(), request.getDescription(), request.getIsSchoolWide(),
                request.getRoleIds(), request.getDepartmentIds());
        return Result.success("知识库新增成功", id);
    }

    @PutMapping("/{knowledgeBaseId}")
    @PreAuthorize("hasAuthority('ai:knowledge:edit')")
    @Log(title = "知识库修改", businessType = BusinessType.UPDATE)
    public Result update(@PathVariable Long knowledgeBaseId,
                         @Valid @RequestBody KnowledgeBaseSaveRequest request) {
        service.update(knowledgeBaseId, request.getName(), request.getDescription(), request.getIsSchoolWide(),
                request.getRoleIds(), request.getDepartmentIds());
        return Result.success("知识库修改成功");
    }

    @PutMapping("/{knowledgeBaseId}/status")
    @PreAuthorize("hasAuthority('ai:knowledge:edit')")
    @Log(title = "知识库状态修改", businessType = BusinessType.UPDATE)
    public Result changeStatus(@PathVariable Long knowledgeBaseId,
                               @Valid @RequestBody KnowledgeBaseStatusRequest request) {
        service.changeStatus(knowledgeBaseId, request.getStatus());
        return Result.success("知识库状态修改成功");
    }

    @DeleteMapping("/{knowledgeBaseId}")
    @PreAuthorize("hasAuthority('ai:knowledge:remove')")
    @Log(title = "知识库删除", businessType = BusinessType.DELETE)
    public Result delete(@PathVariable Long knowledgeBaseId) {
        service.delete(knowledgeBaseId);
        return Result.success("知识库删除成功");
    }
}
