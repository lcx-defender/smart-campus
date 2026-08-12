package com.lcx.campus.controller;

import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.dto.DictTypeSaveDto;
import com.lcx.campus.domain.query.DictTypeQuery;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.service.IDictTypeService;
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
 * 字典类型管理控制器。
 */
@RestController
@RequestMapping("/dict-type")
public class DictTypeController {

    @Resource
    private IDictTypeService dictTypeService;

    @PostMapping("/pageList")
    @PreAuthorize("hasAuthority('system:dict:list')")
    public Result pageList(@RequestBody DictTypeQuery query) {
        return Result.success("字典类型分页查询成功", dictTypeService.pageList(query));
    }

    @GetMapping("/{dictId}")
    @PreAuthorize("hasAuthority('system:dict:query')")
    public Result getInfo(@PathVariable Long dictId) {
        return Result.success("字典类型详情查询成功", dictTypeService.getInfo(dictId));
    }

    @GetMapping("/options")
    @PreAuthorize("hasAuthority('system:dict:list')")
    public Result options() {
        return Result.success("字典类型选项查询成功", dictTypeService.options());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('system:dict:add')")
    @Log(title = "字典类型新增", businessType = BusinessType.INSERT)
    public Result add(@Valid @RequestBody DictTypeSaveDto dto) {
        dictTypeService.add(dto);
        return Result.success("字典类型新增成功");
    }

    @PutMapping
    @PreAuthorize("hasAuthority('system:dict:edit')")
    @Log(title = "字典类型修改", businessType = BusinessType.UPDATE)
    public Result update(@Valid @RequestBody DictTypeSaveDto dto) {
        dictTypeService.update(dto);
        return Result.success("字典类型修改成功");
    }

    @DeleteMapping("/{dictIds}")
    @PreAuthorize("hasAuthority('system:dict:remove')")
    @Log(title = "字典类型删除", businessType = BusinessType.DELETE)
    public Result delete(@PathVariable Long[] dictIds) {
        dictTypeService.delete(dictIds);
        return Result.success("字典类型删除成功");
    }

    @PostMapping("/refresh-cache")
    @PreAuthorize("hasAuthority('system:dict:remove')")
    @Log(title = "字典缓存刷新", businessType = BusinessType.UPDATE)
    public Result refreshCache() {
        dictTypeService.refreshCache();
        return Result.success("字典缓存刷新成功");
    }
}
