package com.lcx.campus.controller;

import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.po.DictData;
import com.lcx.campus.domain.query.DictDataQuery;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.service.IDictDataService;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 字典数据管理控制器。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@RestController
@RequestMapping("/dict-data")
public class DictDataController {

    @Resource
    private IDictDataService dictDataService;

    /**
     * 分页查询字典数据。
     *
     * @param dictData 查询条件
     * @return 分页结果
     */
    @GetMapping("/pageList")
    @PreAuthorize("hasAnyAuthority('system:dict:list')")
    @Log(title = "字典数据分页查询", businessType = BusinessType.QUERY)
    public Result pageList(@RequestBody DictDataQuery query) {
        return Result.success("字典数据分页查询成功", dictDataService.pageList(query));
    }

    /**
     * 查询字典数据详情。
     *
     * @param dictCode 字典编码
     * @return 字典数据详情
     */
    @GetMapping("/getInfo/{dictCode}")
    @PreAuthorize("hasAnyAuthority('system:dict:query')")
    @Log(title = "字典数据查询", businessType = BusinessType.QUERY)
    public Result getInfo(@PathVariable Long dictCode) {
        return Result.success("字典数据详情查询成功", dictDataService.getInfo(dictCode));
    }

    /**
     * 根据字典类型查询字典数据。
     *
     * @param dictType 字典类型
     * @return 字典数据列表
     */
    @GetMapping("/type/{dictType}")
    @PreAuthorize("hasAnyAuthority('system:dict:query')")
    @Log(title = "字典数据查询", businessType = BusinessType.QUERY)
    public Result dictType(@PathVariable String dictType) {
        return Result.success("字典数据查询成功", dictDataService.dictType(dictType));
    }

    /**
     * 新增字典数据。
     *
     * @param dictData 字典数据
     * @return 新增结果
     */
    @PostMapping("/add")
    @PreAuthorize("hasAnyAuthority('system:dict:add')")
    @Log(title = "字典数据新增", businessType = BusinessType.INSERT)
    public Result add(@Validated @RequestBody DictData dictData) {
        dictDataService.add(dictData);
        return Result.success("新增成功");
    }

    /**
     * 修改字典数据。
     *
     * @param dictData 字典数据
     * @return 修改结果
     */
    @PutMapping("/update")
    @PreAuthorize("hasAnyAuthority('system:dict:edit')")
    @Log(title = "字典数据修改", businessType = BusinessType.UPDATE)
    public Result update(@Validated @RequestBody DictData dictData) {
        dictDataService.updateDict(dictData);
        return Result.success("修改成功");
    }

    /**
     * 删除字典数据。
     *
     * @param dictCodes 字典编码数组
     * @return 删除结果
     */
    @DeleteMapping("/delete/{dictCodes}")
    @PreAuthorize("hasAnyAuthority('system:dict:remove')")
    @Log(title = "字典数据删除", businessType = BusinessType.DELETE)
    public Result deleteDictDataByIds(@PathVariable Long[] dictCodes) {
        dictDataService.deleteDictDataByIds(dictCodes);
        return Result.success("删除成功");
    }
}
