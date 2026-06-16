package com.lcx.campus.controller;

import com.lcx.campus.domain.po.DictType;
import com.lcx.campus.domain.query.DictTypeQuery;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.service.IDictTypeService;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 字典类型管理控制器。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@RestController
@RequestMapping("/dict-type")
public class DictTypeController {

    @Resource
    private IDictTypeService dictTypeService;

    /**
     * 分页查询字典类型。
     *
     * @param dictType 查询条件
     * @return 分页结果
     */
    @GetMapping("/pageList")
    @PreAuthorize("hasAnyAuthority('system:dict:list')")
    public Result pageList(@RequestBody DictTypeQuery query) {
        return Result.success("字典类型分页查询成功", dictTypeService.pageList(query));
    }

    /**
     * 查询字典类型详情。
     *
     * @param dictId 字典类型 ID
     * @return 字典类型详情
     */
    @GetMapping("/getDictType/{dictId}")
    @PreAuthorize("hasAnyAuthority('system:dict:query')")
    public Result getDictType(@PathVariable Long dictId) {
        return Result.success("字典类型详情查询成功", dictTypeService.getById(dictId));
    }

    /**
     * 新增字典类型。
     *
     * @param dictType 字典类型信息
     * @return 新增结果
     */
    @PostMapping("/addDictType")
    @PreAuthorize("hasAnyAuthority('system:dict:add')")
    public Result addDictType(@RequestBody DictType dictType) {
        dictTypeService.addDictType(dictType);
        return Result.success("添加成功", null);
    }

    /**
     * 刷新字典缓存。
     *
     * @return 刷新结果
     */
    @PostMapping("/refreshCache")
    @PreAuthorize("hasAnyAuthority('system:dict:remove')")
    public Result refreshCache() {
        dictTypeService.refreshCache();
        return Result.success("刷新缓存成功");
    }
}
