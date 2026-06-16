package com.lcx.campus.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcx.campus.domain.dto.StaffUserDto;
import com.lcx.campus.domain.po.Staff;
import com.lcx.campus.domain.po.User;
import com.lcx.campus.domain.po.UserIdentity;
import com.lcx.campus.domain.query.StaffQuery;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.enums.UserType;
import com.lcx.campus.exception.common.DataOperationException;
import com.lcx.campus.mapper.StaffMapper;
import com.lcx.campus.service.IStaffService;
import com.lcx.campus.service.IUserIdentityService;
import com.lcx.campus.service.IUserService;
import com.lcx.campus.utils.SecurityUtils;
import com.lcx.campus.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 职工服务实现。
 */
@Service
public class StaffServiceImpl extends ServiceImpl<StaffMapper, Staff> implements IStaffService {

    @Resource
    private IUserService userService;

    @Resource
    private IUserIdentityService userIdentityService;

    @Override
    public PageVo<Staff> pageStaff(StaffQuery query) {
        Page<Staff> page = lambdaQuery()
                .eq(query.getUniversityId() != null, Staff::getUniversityId, query.getUniversityId())
                .eq(query.getDeptId() != null, Staff::getDeptId, query.getDeptId())
                .like(StringUtils.hasText(query.getStaffName()), Staff::getStaffName, query.getStaffName())
                .eq(StringUtils.hasText(query.getStaffType()), Staff::getStaffType, query.getStaffType())
                .eq(query.getPositionStatus() != null, Staff::getPositionStatus, query.getPositionStatus())
                .page(query.toMpPage());
        return PageVo.of(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addStaff(StaffUserDto staffUserDto) {
        User user = new User();
        BeanUtils.copyProperties(staffUserDto, user);
        Long userId = userService.creatUserIfNotExist(user);
        if (userId == null) {
            throw new DataOperationException("职工账号创建失败");
        }
        Staff staff = new Staff();
        BeanUtils.copyProperties(staffUserDto, staff);
        staff.setUserId(userId);
        staff.setTenantId(staff.getUniversityId());
        staff.setCreateBy(SecurityUtils.getUsername());
        staff.setCreateTime(LocalDateTime.now());
        save(staff);
        UserIdentity identity = userIdentityService.createIdentity(
                userId,
                staff.getUniversityId(),
                UserType.STAFF.getCode(),
                staff.getStaffId(),
                staff.getStaffName()
        );
        staff.setIdentityId(identity.getIdentityId());
        updateById(staff);
        return staff.getStaffId();
    }

    @Override
    public boolean editStaff(StaffUserDto staffUserDto) {
        Staff staff = new Staff();
        BeanUtils.copyProperties(staffUserDto, staff);
        staff.setUpdateBy(SecurityUtils.getUsername());
        staff.setUpdateTime(LocalDateTime.now());
        boolean updated = updateById(staff);
        if (!updated) {
            throw new DataOperationException("修改职工失败");
        }
        return true;
    }
}
