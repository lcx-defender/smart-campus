package com.lcx.campus.ai.api;

import com.lcx.campus.ai.api.dto.document.KnowledgeDocumentView;
import com.lcx.campus.ai.api.dto.document.KnowledgeDocumentDetailsView;
import com.lcx.campus.ai.api.dto.document.KnowledgeDocumentPageRequest;
import com.lcx.campus.ai.api.dto.document.KnowledgeDocumentPageView;
import com.lcx.campus.ai.api.dto.document.KnowledgeDocumentStatusRequest;
import com.lcx.campus.ai.application.KnowledgeDocumentApplicationService;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentUpload;
import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.BusinessType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/ai/knowledge-base/{knowledgeBaseId}/document")
public class KnowledgeDocumentController {

    private final KnowledgeDocumentApplicationService service;

    public KnowledgeDocumentController(KnowledgeDocumentApplicationService service) {
        this.service = service;
    }

    @PostMapping("/page")
    @PreAuthorize("hasAuthority('ai:knowledge:list')")
    public Result page(@PathVariable Long knowledgeBaseId, @RequestBody KnowledgeDocumentPageRequest request) {
        return Result.success("知识文档分页查询成功", KnowledgeDocumentPageView.from(service.page(knowledgeBaseId,
                request.getName(), request.getStatus(), request.getPageNo(), request.getPageSize())));
    }

    @GetMapping("/{documentId}")
    @PreAuthorize("hasAuthority('ai:knowledge:query')")
    public Result details(@PathVariable Long knowledgeBaseId, @PathVariable Long documentId) {
        return Result.success("知识文档详情查询成功",
                KnowledgeDocumentDetailsView.from(service.details(knowledgeBaseId, documentId)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ai:knowledge:add')")
    @Log(title = "知识文档上传", businessType = BusinessType.INSERT)
    public Result upload(@PathVariable Long knowledgeBaseId, @RequestParam("file") MultipartFile file)
            throws IOException {
        return Result.success("知识文档上传成功", KnowledgeDocumentView.from(service.upload(knowledgeBaseId, null,
                new KnowledgeDocumentUpload(file.getOriginalFilename(), file.getContentType(), file.getBytes()))));
    }

    @PutMapping("/{documentId}/content")
    @PreAuthorize("hasAuthority('ai:knowledge:edit')")
    @Log(title = "知识文档更新", businessType = BusinessType.UPDATE)
    public Result updateContent(@PathVariable Long knowledgeBaseId, @PathVariable Long documentId,
                                @RequestParam("file") MultipartFile file) throws IOException {
        return Result.success("知识文档新版本上传成功", KnowledgeDocumentView.from(service.upload(
                knowledgeBaseId, documentId,
                new KnowledgeDocumentUpload(file.getOriginalFilename(), file.getContentType(), file.getBytes()))));
    }

    @PutMapping("/{documentId}/status")
    @PreAuthorize("hasAuthority('ai:knowledge:edit')")
    @Log(title = "知识文档状态修改", businessType = BusinessType.UPDATE)
    public Result changeStatus(@PathVariable Long knowledgeBaseId, @PathVariable Long documentId,
                               @jakarta.validation.Valid @RequestBody KnowledgeDocumentStatusRequest request) {
        service.changeStatus(knowledgeBaseId, documentId, request.getStatus());
        return Result.success("知识文档状态修改成功");
    }

    @PostMapping("/{documentId}/retry")
    @PreAuthorize("hasAuthority('ai:knowledge:edit')")
    @Log(title = "知识文档重试", businessType = BusinessType.UPDATE)
    public Result retry(@PathVariable Long knowledgeBaseId, @PathVariable Long documentId) {
        service.retry(knowledgeBaseId, documentId);
        return Result.success("知识文档重试任务创建成功");
    }

    @DeleteMapping("/{documentId}")
    @PreAuthorize("hasAuthority('ai:knowledge:remove')")
    @Log(title = "知识文档删除", businessType = BusinessType.DELETE)
    public Result delete(@PathVariable Long knowledgeBaseId, @PathVariable Long documentId) {
        service.delete(knowledgeBaseId, documentId);
        return Result.success("知识文档删除成功");
    }
}
