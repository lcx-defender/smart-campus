package com.lcx.campus.controller;

import com.lcx.campus.domain.query.OperateLogQuery;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.service.IOperateLogService;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;

/**
 * 操作日志控制器。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@RestController
@RequestMapping("/operate-log")
public class OperateLogController {

    @Resource
    private IOperateLogService operateLogService;

    /**
     * 分页查询操作日志。
     *
     * @param operateLog 查询条件
     * @return 分页结果
     */
    @PreAuthorize("hasAnyAuthority('monitor:operatelog:list')")
    @PostMapping("/pageList")
    public Result pageList(@RequestBody OperateLogQuery query) {
        return Result.success("操作日志分页查询成功", operateLogService.pageList(query));
    }

    /**
     * 删除操作日志。
     *
     * @param operateIds 操作日志 ID 数组
     * @return 删除结果
     */
    @PreAuthorize("hasAnyAuthority('monitor:operatelog:remove')")
    @DeleteMapping("/remove/{operateIds}")
    public Result remove(@PathVariable Long[] operateIds) {
        return operateLogService.removeByIds(Arrays.asList(operateIds)) ? Result.success("删除成功") : Result.fail("删除失败");
    }

    /**
     * 清空操作日志。
     *
     * @return 清空结果
     */
    @PreAuthorize("hasAnyAuthority('monitor:operatelog:remove')")
    @DeleteMapping("/removeAll")
    public Result removeAll() {
        operateLogService.clean();
        return Result.success("清空成功");
    }
}
