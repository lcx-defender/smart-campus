package com.lcx.campus.ai.api;

import com.lcx.campus.ai.api.dto.conversation.ConversationSaveRequest;
import com.lcx.campus.ai.application.ConversationApplicationService;
import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.BusinessType;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai/conversation")
public class AiConversationController {
    private final ConversationApplicationService service;

    public AiConversationController(ConversationApplicationService service) { this.service = service; }

    @PostMapping
    @Log(title = "AI会话新增", businessType = BusinessType.INSERT)
    public Result create(@Valid @RequestBody(required = false) ConversationSaveRequest request) {
        return Result.success("会话创建成功", service.create(request == null ? null : request.title()));
    }

    @GetMapping
    public Result page(@RequestParam(required = false) Integer pageNo,
                       @RequestParam(required = false) Integer pageSize) {
        return Result.success("会话分页查询成功", service.page(pageNo, pageSize));
    }

    @PutMapping("/{conversationId}")
    @Log(title = "AI会话重命名", businessType = BusinessType.UPDATE)
    public Result rename(@PathVariable Long conversationId,
                         @Valid @RequestBody ConversationSaveRequest request) {
        service.rename(conversationId, request.title());
        return Result.success("会话重命名成功");
    }

    @GetMapping("/{conversationId}/message")
    public Result messages(@PathVariable Long conversationId,
                           @RequestParam(required = false) Integer pageNo,
                           @RequestParam(required = false) Integer pageSize) {
        return Result.success("会话消息查询成功", service.messages(conversationId, pageNo, pageSize));
    }

    @DeleteMapping("/{conversationId}")
    @Log(title = "AI会话删除", businessType = BusinessType.DELETE)
    public Result delete(@PathVariable Long conversationId) {
        service.delete(conversationId);
        return Result.success("会话历史已物理删除，操作审计保留");
    }
}
