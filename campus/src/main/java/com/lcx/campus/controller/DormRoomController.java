package com.lcx.campus.controller;

import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.po.DormRoom;
import com.lcx.campus.domain.query.DormRoomQuery;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.service.IDormRoomService;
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
 * 宿舍房间管理控制器。
 */
@RestController
@RequestMapping("/dorm/room")
public class DormRoomController {

    @Resource
    private IDormRoomService dormRoomService;

    /**
     * 分页查询宿舍房间。
     *
     * @param query 查询参数
     * @return 房间分页数据
     */
    @PreAuthorize("hasAnyAuthority('dorm:room:list')")
    @PostMapping("/pageList")
    public Result pageList(@RequestBody DormRoomQuery query) {
        return Result.success("房间分页查询成功", dormRoomService.pageList(query));
    }

    /**
     * 获取宿舍房间详情。
     *
     * @param roomId 房间ID
     * @return 房间详情
     */
    @PreAuthorize("hasAnyAuthority('dorm:room:list')")
    @GetMapping("/{roomId}")
    public Result getInfo(@PathVariable Long roomId) {
        return Result.success("房间详情查询成功", dormRoomService.getAccessibleRoom(roomId));
    }

    /**
     * 新增宿舍房间。
     *
     * @param room 房间信息
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:room:add')")
    @Log(title = "新增宿舍房间", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public Result add(@Validated @RequestBody DormRoom room) {
        return dormRoomService.addRoom(room) ? Result.success("添加成功", null) : Result.fail("添加失败");
    }

    /**
     * 修改宿舍房间。
     *
     * @param room 房间信息
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:room:edit')")
    @Log(title = "修改宿舍房间", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public Result edit(@Validated @RequestBody DormRoom room) {
        return dormRoomService.updateRoom(room) ? Result.success("修改成功") : Result.fail("修改失败");
    }

    /**
     * 批量删除宿舍房间。
     *
     * @param roomIds 房间ID数组
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('dorm:room:remove')")
    @Log(title = "批量删除宿舍房间", businessType = BusinessType.DELETE)
    @DeleteMapping("/{roomIds}")
    public Result remove(@PathVariable Long[] roomIds) {
        return dormRoomService.deleteRooms(roomIds) ? Result.success("删除成功") : Result.fail("删除失败");
    }
}
