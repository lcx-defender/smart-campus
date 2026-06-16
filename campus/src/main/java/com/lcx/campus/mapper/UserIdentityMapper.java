package com.lcx.campus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lcx.campus.domain.po.UserIdentity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserIdentityMapper extends BaseMapper<UserIdentity> {

    List<UserIdentity> selectAvailableByUserId(@Param("userId") Long userId);
}
