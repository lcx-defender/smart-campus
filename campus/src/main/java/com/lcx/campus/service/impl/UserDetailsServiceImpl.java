package com.lcx.campus.service.impl;

import com.lcx.campus.domain.po.User;
import com.lcx.campus.domain.dto.LoginUser;
import com.lcx.campus.domain.po.UserIdentity;
import com.lcx.campus.enums.UserStatus;
import com.lcx.campus.mapper.UserIdentityMapper;
import com.lcx.campus.mapper.UserMapper;
import com.lcx.campus.service.IMenuService;
import com.lcx.campus.service.IRoleService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * <p>
 *
 * </p>
 *
 * @author 刘传星
 * @since 2025-03-05
 */
@Service
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

    @Resource
    private UserMapper userMapper;
    @Resource
    private UserIdentityMapper userIdentityMapper;
    @Resource
    private IMenuService menuService;
    @Resource
    private IRoleService roleService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userMapper.selectUserByUserName(username);
        if(user == null) {
            log.info("登录用户：{} 不存在.", username);
            throw new UsernameNotFoundException("用户不存在");
        }
        if (user.getUserStatus().equals(UserStatus.DISABLE.getCode())) {
            log.info("登录用户：{} 已被停用.", username);
            throw new UsernameNotFoundException("用户已被停用");
        }
        if (user.getUserStatus().equals(UserStatus.DELETED.getCode())) {
            log.info("登录用户：{} 已注销.", username);
            throw new UsernameNotFoundException("用户已注销");
        }
        UserIdentity identity = selectLoginIdentity(user);
        user.setMenus(menuService.selectMenuByIdentityId(identity.getIdentityId()));
        user.setRoles(roleService.selectRoleByIdentityId(identity.getIdentityId()));
        return createLoginUser(user, identity);
    }

    private UserIdentity selectLoginIdentity(User user) {
        return userIdentityMapper.selectAvailableByUserId(user.getUserId())
                .stream()
                .findFirst()
                .orElseThrow(() -> new UsernameNotFoundException("账号没有可用身份"));
    }

    private UserDetails createLoginUser(User user, UserIdentity identity) {
        // 查询用户权限菜单
        Set<String> permissions = menuService.selectMenuPermsByIdentityId(identity.getIdentityId());
        return new LoginUser(user, identity.getIdentityId(), identity.getTenantId(), identity.getUserType(),
                identity.getDisplayName(), permissions);
    }
}
