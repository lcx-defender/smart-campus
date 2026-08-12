package com.lcx.campus.controller;

import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.dto.DictDataSaveDto;
import com.lcx.campus.domain.query.DictDataQuery;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.service.IDictDataService;
import jakarta.annotation.Resource;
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

/**
 * 字典数据管理与业务读取控制器。
 */
@RestController
@RequestMapping("/dict-data")
public class DictDataController {

    @Resource
    private IDictDataService dictDataService;

    @PostMapping("/pageList")
    @PreAuthorize("hasAuthority('system:dict:list')")
    public Result pageList(@RequestBody DictDataQuery query) {
        return Result.success("字典数据分页查询成功", dictDataService.pageList(query));
    }

    @GetMapping("/{dictCode}")
    @PreAuthorize("hasAuthority('system:dict:query')")
    public Result getInfo(@PathVariable Long dictCode) {
        return Result.success("字典数据详情查询成功", dictDataService.getInfo(dictCode));
    }

    /**
     * 已认证用户的业务读取接口；不要求字典管理权限。
     */
    @GetMapping("/type/{dictType}")
    public Result dictType(@PathVariable String dictType) {
        return Result.success("字典数据查询成功", dictDataService.getEnabledOptions(dictType));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('system:dict:add')")
    @Log(title = "字典数据新增", businessType = BusinessType.INSERT)
    public Result add(@Valid @RequestBody DictDataSaveDto dto) {
        dictDataService.add(dto);
        return Result.success("字典数据新增成功");
    }

    @PutMapping
    @PreAuthorize("hasAuthority('system:dict:edit')")
    @Log(title = "字典数据修改", businessType = BusinessType.UPDATE)
    public Result update(@Valid @RequestBody DictDataSaveDto dto) {
        dictDataService.update(dto);
        return Result.success("字典数据修改成功");
    }

    @DeleteMapping("/{dictCodes}")
    @PreAuthorize("hasAuthority('system:dict:remove')")
    @Log(title = "字典数据删除", businessType = BusinessType.DELETE)
    public Result delete(@PathVariable Long[] dictCodes) {
        dictDataService.delete(dictCodes);
        return Result.success("字典数据删除成功");
    }
}
