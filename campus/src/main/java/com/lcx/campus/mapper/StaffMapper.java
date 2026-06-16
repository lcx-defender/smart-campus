package com.lcx.campus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lcx.campus.domain.po.Staff;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface StaffMapper extends BaseMapper<Staff> {

    Staff selectByIdentityId(@Param("identityId") Long identityId);
}
