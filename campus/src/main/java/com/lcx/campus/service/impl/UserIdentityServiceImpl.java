package com.lcx.campus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lcx.campus.constant.SqlConstants;
import com.lcx.campus.constant.UserConstants;
import com.lcx.campus.domain.dto.LoginUser;
import com.lcx.campus.domain.po.UserIdentity;
import com.lcx.campus.exception.auth.AuthContextException;
import com.lcx.campus.mapper.RoleMapper;
import com.lcx.campus.mapper.UserIdentityMapper;
import com.lcx.campus.service.IMenuService;
import com.lcx.campus.service.IUserIdentityService;
import com.lcx.campus.utils.SecurityUtils;
import com.lcx.campus.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserIdentityServiceImpl implements IUserIdentityService {

    @Resource
    private UserIdentityMapper userIdentityMapper;
    @Resource
    private IMenuService menuService;
    @Resource
    private RoleMapper roleMapper;
    @Resource
    private JwtTokenServiceImpl jwtTokenService;

    @Override
    public UserIdentity createIdentity(Long userId, Long tenantId, String userType, Long profileId, String displayName) {
        UserIdentity existingIdentity = userIdentityMapper.selectOne(
                new LambdaQueryWrapper<UserIdentity>()
                        .eq(UserIdentity::getUserId, userId)
                        .eq(tenantId != null, UserIdentity::getTenantId, tenantId)
                        .isNull(tenantId == null, UserIdentity::getTenantId)
                        .eq(UserIdentity::getUserType, userType)
                        .eq(UserIdentity::getProfileId, profileId)
                        .last(SqlConstants.LIMIT_ONE)
        );
        if (StringUtils.isNotNull(existingIdentity)) {
            return existingIdentity;
        }

        List<UserIdentity> availableIdentities = userIdentityMapper.selectAvailableByUserId(userId);
        UserIdentity identity = new UserIdentity()
                .setUserId(userId)
                .setTenantId(tenantId)
                .setUserType(userType)
                .setProfileId(profileId)
                .setDisplayName(displayName)
                .setIdentityStatus(UserConstants.IDENTITY_STATUS_NORMAL)
                .setIsDefault(availableIdentities.isEmpty()
                        ? UserConstants.IDENTITY_DEFAULT_YES
                        : UserConstants.IDENTITY_DEFAULT_NO)
                .setCreateTime(LocalDateTime.now());
        userIdentityMapper.insert(identity);
        return identity;
    }

    @Override
    public UserIdentity getDefaultAvailableIdentity(Long userId) {
        List<UserIdentity> identities = userIdentityMapper.selectAvailableByUserId(userId);
        return identities.isEmpty() ? null : identities.get(0);
    }

    @Override
    public List<UserIdentity> listCurrentUserIdentities() {
        return userIdentityMapper.selectAvailableByUserId(SecurityUtils.getUserId());
    }

    @Override
    public String switchCurrentIdentity(Long identityId) {
        UserIdentity identity = userIdentityMapper.selectById(identityId);
        if (identity == null || !UserConstants.IDENTITY_STATUS_NORMAL.equals(identity.getIdentityStatus())
                || !identity.getUserId().equals(SecurityUtils.getUserId())) {
            throw new AuthContextException("身份不存在或不可用");
        }
        LoginUser loginUser = SecurityUtils.getLoginUser();
        loginUser.setIdentityId(identity.getIdentityId());
        loginUser.setTenantId(identity.getTenantId());
        loginUser.setCurrentUserType(identity.getUserType());
        loginUser.setDisplayName(identity.getDisplayName());
        loginUser.setPermissions(menuService.selectMenuPermsByIdentityId(identity.getIdentityId()));
        loginUser.getUser().setRoles(roleMapper.selectRoleByIdentityId(identity.getIdentityId()));
        jwtTokenService.delLoginUser(loginUser.getTokenUUID());
        return jwtTokenService.createToken(loginUser);
    }
}
