package com.lcx.campus.controller;

import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.dto.DormBedAssignDto;
import com.lcx.campus.domain.dto.DormBedBatchAssignDto;
import com.lcx.campus.domain.dto.DormBedChangeDto;
import com.lcx.campus.domain.dto.DormBedCheckoutDto;
import com.lcx.campus.domain.dto.DormBedGenerateDto;
import com.lcx.campus.domain.dto.DormBedOpenSelfSelectDto;
import com.lcx.campus.domain.dto.DormBedSelfSelectDto;
import com.lcx.campus.domain.po.DormBed;
import com.lcx.campus.domain.query.DormBedAssignmentRecordQuery;
import com.lcx.campus.domain.query.DormBedQuery;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.service.IDormBedService;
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
 * 宿舍床位管理控制器。
 */
@RestController
@RequestMapping("/dorm/bed")
public class DormBedController {

    @Resource
    private IDormBedService dormBedService;

    /**
     * 分页查询宿舍床位。
     *
     * @param query 查询参数
     * @return 床位分页数据
     */
    @PreAuthorize("hasAnyAuthority('dorm:bed:list')")
    @PostMapping("/pageList")
    public Result pageList(@RequestBody DormBedQuery query) {
        return Result.success("床位分页查询成功", dormBedService.pageList(query));
    }

    /**
     * 查询学生可自选的宿舍床位。
     *
     * @param query 查询参数
     * @return 可自选床位分页数据
     */
    @PreAuthorize("hasAnyAuthority('dorm:bed:self-select')")
    @GetMapping("/self-select/list")
    public Result selfSelectList(DormBedQuery query) {
        return Result.success("可自选床位查询成功", dormBedService.selfSelectPage(query));
    }

    /**
     * 获取宿舍床位详情。
     *
     * @param bedId 床位ID
     * @return 床位详情
     */
    @PreAuthorize("hasAnyAuthority('dorm:bed:list')")
    @GetMapping("/{bedId}")
    public Result getInfo(@PathVariable Long bedId) {
        return Result.success("床位详情查询成功", dormBedService.getAccessibleBed(bedId));
    }

    /**
     * 新增宿舍床位。
     *
     * @param bed 床位信息
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:bed:add')")
    @Log(title = "新增宿舍床位", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public Result add(@Validated @RequestBody DormBed bed) {
        return dormBedService.addBed(bed) ? Result.success("添加成功", null) : Result.fail("添加失败");
    }

    /**
     * 按房间容量批量生成床位。
     *
     * @param dto 生成参数
     * @return 生成数量
     */
    @PreAuthorize("hasAnyAuthority('dorm:bed:add')")
    @Log(title = "批量生成宿舍床位", businessType = BusinessType.INSERT)
    @PostMapping("/batchGenerate")
    public Result batchGenerate(@Validated @RequestBody DormBedGenerateDto dto) {
        return Result.success("生成成功", dormBedService.batchGenerate(dto));
    }

    /**
     * 修改宿舍床位。
     *
     * @param bed 床位信息
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:bed:edit')")
    @Log(title = "修改宿舍床位", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public Result edit(@Validated @RequestBody DormBed bed) {
        return dormBedService.updateBed(bed) ? Result.success("修改成功") : Result.fail("修改失败");
    }

    /**
     * 锁定宿舍床位。
     *
     * @param bedId 床位ID
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:bed:edit')")
    @Log(title = "锁定宿舍床位", businessType = BusinessType.UPDATE)
    @PutMapping("/lock/{bedId}")
    public Result lock(@PathVariable Long bedId) {
        return dormBedService.lockBed(bedId) ? Result.success("锁定成功") : Result.fail("锁定失败");
    }

    /**
     * 解锁宿舍床位为空闲状态。
     *
     * @param bedId 床位ID
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:bed:edit')")
    @Log(title = "解锁宿舍床位", businessType = BusinessType.UPDATE)
    @PutMapping("/unlock/{bedId}")
    public Result unlock(@PathVariable Long bedId) {
        return dormBedService.unlockBed(bedId) ? Result.success("解锁成功") : Result.fail("解锁失败");
    }

    /**
     * 批量删除宿舍床位。
     *
     * @param bedIds 床位ID数组
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:bed:remove')")
    @Log(title = "批量删除宿舍床位", businessType = BusinessType.DELETE)
    @DeleteMapping("/{bedIds}")
    public Result remove(@PathVariable Long[] bedIds) {
        return dormBedService.deleteBeds(bedIds) ? Result.success("删除成功") : Result.fail("删除失败");
    }

    /**
     * 开放学生自选床位。
     *
     * @param dto 床位ID列表
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:bed:self-config')")
    @Log(title = "开放学生自选床位", businessType = BusinessType.UPDATE)
    @PostMapping("/self-select/open")
    public Result openSelfSelect(@Validated @RequestBody DormBedOpenSelfSelectDto dto) {
        return dormBedService.openSelfSelect(dto) ? Result.success("开放成功") : Result.fail("开放失败");
    }

    /**
     * 关闭学生自选床位。
     *
     * @param dto 床位ID列表
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:bed:self-config')")
    @Log(title = "关闭学生自选床位", businessType = BusinessType.UPDATE)
    @PostMapping("/self-select/close")
    public Result closeSelfSelect(@Validated @RequestBody DormBedOpenSelfSelectDto dto) {
        return dormBedService.closeSelfSelect(dto) ? Result.success("关闭成功") : Result.fail("关闭失败");
    }

    /**
     * 学生自选宿舍床位。
     *
     * @param dto 自选参数
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:bed:self-select')")
    @Log(title = "学生自选宿舍床位", businessType = BusinessType.UPDATE)
    @PostMapping("/self-select/choose")
    public Result selfSelect(@Validated @RequestBody DormBedSelfSelectDto dto) {
        return dormBedService.selfSelectBed(dto) ? Result.success("自选成功") : Result.fail("自选失败");
    }

    /**
     * 分配宿舍床位。
     *
     * @param dto 分配参数
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:bed:assign')")
    @Log(title = "分配宿舍床位", businessType = BusinessType.UPDATE)
    @PostMapping("/assign")
    public Result assign(@Validated @RequestBody DormBedAssignDto dto) {
        return dormBedService.assignBed(dto) ? Result.success("分配成功") : Result.fail("分配失败");
    }

    /**
     * 批量分配宿舍床位。
     *
     * @param dto 批量分配参数
     * @return 批量分配结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:bed:assign')")
    @Log(title = "批量分配宿舍床位", businessType = BusinessType.UPDATE)
    @PostMapping("/batchAssign")
    public Result batchAssign(@Validated @RequestBody DormBedBatchAssignDto dto) {
        return Result.success("批量分配成功", dormBedService.batchAssignBed(dto));
    }

    /**
     * 学生退宿。
     *
     * @param dto 退宿参数
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:bed:assign')")
    @Log(title = "学生退宿", businessType = BusinessType.UPDATE)
    @PostMapping("/checkout")
    public Result checkout(@Validated @RequestBody DormBedCheckoutDto dto) {
        return dormBedService.checkoutBed(dto) ? Result.success("退宿成功") : Result.fail("退宿失败");
    }

    /**
     * 学生调宿。
     *
     * @param dto 调宿参数
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:bed:assign')")
    @Log(title = "学生调宿", businessType = BusinessType.UPDATE)
    @PostMapping("/change")
    public Result change(@Validated @RequestBody DormBedChangeDto dto) {
        return dormBedService.changeBed(dto) ? Result.success("调宿成功") : Result.fail("调宿失败");
    }

    /**
     * 分页查询宿舍床位分配记录。
     *
     * @param query 查询参数
     * @return 分配记录分页数据
     */
    @PreAuthorize("hasAnyAuthority('dorm:bed:record:list')")
    @PostMapping("/record/pageList")
    public Result recordPage(@RequestBody DormBedAssignmentRecordQuery query) {
        return Result.success("床位分配记录查询成功", dormBedService.recordPage(query));
    }
}
