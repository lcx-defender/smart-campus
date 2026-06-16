package com.lcx.campus.controller;

import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.po.DormBuilding;
import com.lcx.campus.domain.query.DormBuildingQuery;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.service.IDormBuildingService;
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
 * 宿舍楼栋管理控制器。
 *
 * @author 刘传星
 * @since 2026-03-15
 */
@RestController
@RequestMapping("/dorm/building")
public class DormBuildingController {

    @Resource
    private IDormBuildingService dormBuildingService;

    /**
     * 分页查询宿舍楼栋。
     *
     * @param buildingQuery 查询参数
     * @return 楼栋分页数据
     */
    @PreAuthorize("hasAnyAuthority('dorm:building:list')")
    @PostMapping("/pageList")
    public Result pageList(@RequestBody DormBuildingQuery buildingQuery) {
        return Result.success("楼栋分页查询成功", dormBuildingService.pageList(buildingQuery));
    }

    /**
     * 获取宿舍楼栋详情。
     *
     * @param buildingId 楼栋ID
     * @return 楼栋详情
     */
    @PreAuthorize("hasAnyAuthority('dorm:building:list')")
    @GetMapping("/{buildingId}")
    public Result getInfo(@PathVariable("buildingId") Long buildingId) {
        return Result.success("楼栋详情查询成功", dormBuildingService.getAccessibleBuilding(buildingId));
    }

    /**
     * 新增宿舍楼栋。
     *
     * @param building 楼栋信息
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:building:add')")
    @Log(title = "新增宿舍楼栋", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public Result add(@Validated @RequestBody DormBuilding building) {
        return dormBuildingService.addBuilding(building) ? Result.success("添加成功", null) : Result.fail("添加失败");
    }

    /**
     * 修改宿舍楼栋。
     *
     * @param building 楼栋信息
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:building:edit')")
    @Log(title = "修改宿舍楼栋管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public Result edit(@Validated @RequestBody DormBuilding building) {
        return dormBuildingService.updateBuilding(building) ? Result.success("修改成功") : Result.fail("修改失败");
    }

    /**
     * 获取宿舍楼栋统计。
     *
     * @param buildingId 楼栋ID
     * @return 楼栋统计
     */
    @PreAuthorize("hasAnyAuthority('dorm:building:list')")
    @GetMapping("/{buildingId}/stats")
    public Result stats(@PathVariable Long buildingId) {
        return Result.success("楼栋统计查询成功", dormBuildingService.getBuildingStats(buildingId));
    }

    /**
     * 获取宿舍楼栋房间床位树。
     *
     * @param buildingId 楼栋ID
     * @return 楼栋树结构
     */
    @PreAuthorize("hasAnyAuthority('dorm:building:list')")
    @GetMapping("/{buildingId}/tree")
    public Result tree(@PathVariable Long buildingId) {
        return Result.success("楼栋结构查询成功", dormBuildingService.getBuildingTree(buildingId));
    }

    /**
     * 批量删除宿舍楼栋。
     *
     * @param buildingIds 楼栋ID数组
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:building:remove')")
    @Log(title = "批量删除宿舍楼栋", businessType = BusinessType.DELETE)
    @DeleteMapping("/{buildingIds}")
    public Result remove(@PathVariable Long[] buildingIds) {
        return dormBuildingService.deleteBuildings(buildingIds) ? Result.success("删除成功") : Result.fail("删除失败");
    }
}
