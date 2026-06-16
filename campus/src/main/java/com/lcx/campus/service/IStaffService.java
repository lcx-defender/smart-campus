package com.lcx.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lcx.campus.domain.dto.StaffUserDto;
import com.lcx.campus.domain.po.Staff;
import com.lcx.campus.domain.query.StaffQuery;
import com.lcx.campus.domain.vo.PageVo;

public interface IStaffService extends IService<Staff> {

    PageVo<Staff> pageStaff(StaffQuery query);

    Long addStaff(StaffUserDto staffUserDto);

    boolean editStaff(StaffUserDto staffUserDto);
}
