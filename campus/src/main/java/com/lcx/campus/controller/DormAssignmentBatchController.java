package com.lcx.campus.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson2.JSON;
import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.dto.DormAssignmentBatchExecuteDto;
import com.lcx.campus.domain.dto.DormAssignmentBatchPrecheckDto;
import com.lcx.campus.domain.query.DormAssignmentBatchQuery;
import com.lcx.campus.domain.query.DormBedAssignmentRecordQuery;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.service.IDormAssignmentBatchService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/dorm/assignment-batch")
public class DormAssignmentBatchController {

    @Resource
    private IDormAssignmentBatchService batchService;

    @PreAuthorize("hasAnyAuthority('dorm:assignment:list')")
    @PostMapping("/pageList")
    public Result pageList(@RequestBody DormAssignmentBatchQuery query) {
        return Result.success("分配批次分页查询成功", batchService.pageBatch(query));
    }

    @PreAuthorize("hasAnyAuthority('dorm:assignment:add')")
    @PostMapping("/precheck")
    public Result precheck(@Validated @RequestBody DormAssignmentBatchPrecheckDto dto) {
        return Result.success("预检成功", batchService.precheck(dto));
    }

    @PreAuthorize("hasAnyAuthority('dorm:assignment:add')")
    @Log(title = "执行自动分配", businessType = BusinessType.INSERT)
    @PostMapping("/execute")
    public Result execute(@Validated @RequestBody DormAssignmentBatchExecuteDto dto) {
        return Result.success("分配成功", batchService.execute(dto));
    }

    @PreAuthorize("hasAnyAuthority('dorm:assignment:list')")
    @GetMapping("/{batchId}")
    public Result detail(@PathVariable Long batchId) {
        return Result.success("分配批次详情查询成功", batchService.detail(batchId));
    }

    @PreAuthorize("hasAnyAuthority('dorm:assignment:export')")
    @Log(title = "导出自动分配批次记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, @RequestBody DormBedAssignmentRecordQuery query) throws IOException {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("宿舍分配批次记录", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), com.lcx.campus.domain.vo.DormBedAssignmentRecordVo.class)
                    .autoCloseStream(Boolean.FALSE)
                    .sheet("分配记录")
                    .doWrite(batchService.exportRecords(query));
        } catch (Exception e) {
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            Map<String, String> map = new HashMap<>();
            map.put("status", "failure");
            map.put("message", "下载文件失败" + e.getMessage());
            response.getWriter().println(JSON.toJSONString(map));
        }
    }
}
