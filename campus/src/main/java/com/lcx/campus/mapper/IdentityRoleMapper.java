package com.lcx.campus.mapper;

import com.lcx.campus.domain.po.IdentityRole;
import com.lcx.campus.domain.po.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface IdentityRoleMapper {

    int insertBatch(@Param("identityId") Long identityId,
                    @Param("tenantId") Long tenantId,
                    @Param("userId") Long userId,
                    @Param("roleIds") List<Long> roleIds);

    boolean deleteByIdentityId(@Param("identityId") Long identityId);

    boolean deleteByRoleId(@Param("roleId") Long roleId);

    List<IdentityRole> selectByIdentityId(@Param("identityId") Long identityId);

    List<IdentityRole> selectByRoleId(@Param("roleId") Long roleId);

    List<IdentityRole> selectByRoleIds(@Param("roleIds") Long[] roleIds);

    List<User> selectUserByRoleId(@Param("roleId") Long roleId);

    List<User> selectUserByRoleIds(@Param("roleIds") Long[] roleIds);
}
