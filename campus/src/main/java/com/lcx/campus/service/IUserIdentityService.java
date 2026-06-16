package com.lcx.campus.service;

import com.lcx.campus.domain.po.UserIdentity;

import java.util.List;

public interface IUserIdentityService {

    UserIdentity createIdentity(Long userId, Long tenantId, String userType, Long profileId, String displayName);

    UserIdentity getDefaultAvailableIdentity(Long userId);

    List<UserIdentity> listCurrentUserIdentities();

    String switchCurrentIdentity(Long identityId);
}
