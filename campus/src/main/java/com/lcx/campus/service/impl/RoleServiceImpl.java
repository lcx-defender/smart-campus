package com.lcx.campus.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcx.campus.constant.Constants;
import com.lcx.campus.domain.po.Menu;
import com.lcx.campus.domain.po.Role;
import com.lcx.campus.domain.po.User;
import com.lcx.campus.domain.query.RoleQuery;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.domain.vo.RoleMenusVo;
import com.lcx.campus.exception.common.DataNotFoundException;
import com.lcx.campus.exception.common.DataOperationException;
import com.lcx.campus.exception.common.ForbiddenOperationException;
import com.lcx.campus.mapper.IdentityRoleMapper;
import com.lcx.campus.mapper.MenuMapper;
import com.lcx.campus.mapper.RoleMapper;
import com.lcx.campus.mapper.RoleMenuMapper;
import com.lcx.campus.service.IRoleService;
import com.lcx.campus.utils.SecurityUtils;
import com.lcx.campus.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * 角色服务实现。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements IRoleService {

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private RoleMenuMapper roleMenuMapper;

    @Resource
    private MenuMapper menuMapper;

    @Resource
    private IdentityRoleMapper identityRoleMapper;

    @Override
    public List<Role> selectRoleByUserId(Long userId) {
        return roleMapper.selectRoleByUserId(userId);
    }

    @Override
    public List<Role> selectRoleByIdentityId(Long identityId) {
        return roleMapper.selectRoleByIdentityId(identityId);
    }

    @Override
    public boolean isAdmin(Long userId) {
        List<Role> roles = selectRoleByUserId(userId);
        for (Role role : roles) {
            if (Constants.SUPER_ADMIN.equals(role.getRoleKey())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isAdminIdentity(Long identityId) {
        List<Role> roles = selectRoleByIdentityId(identityId);
        for (Role role : roles) {
            if (Constants.SUPER_ADMIN.equals(role.getRoleKey())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<Role> getCurrentRole() {
        Long identityId = SecurityUtils.getIdentityId();
        return selectRoleByIdentityId(identityId);
    }

    @Override
    public PageVo<Role> getPageList(RoleQuery role) {
        Page<Role> queryPage = role.toMpPage();
        Page<Role> resPage = lambdaQuery()
                .like(StringUtils.hasText(role.getRoleName()), Role::getRoleName, role.getRoleName())
                .like(StringUtils.hasText(role.getRoleKey()), Role::getRoleKey, role.getRoleKey())
                .eq(StringUtils.hasText(role.getRoleStatus()), Role::getRoleStatus, role.getRoleStatus())
                .page(queryPage);
        return PageVo.of(resPage);
    }

    @Override
    public List<Menu> getMenusByRoleId(Long roleId) {
        Role role = roleMapper.selectById(roleId);
        if (StringUtils.isNull(role)) {
            throw new DataNotFoundException("角色不存在");
        }
        if (Constants.SUPER_ADMIN.equals(role.getRoleKey())) {
            return menuMapper.selectMenuList(new Menu());
        }
        return menuMapper.selectMenusByRoleId(roleId);
    }

    @Override
    public List<Role> getUserRole(Long userId) {
        return roleMapper.selectRoleByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean grantRoleMenus(RoleMenusVo roleMenusVo) {
        Role role = roleMapper.selectById(roleMenusVo.getRoleId());
        if (StringUtils.isNull(role)) {
            throw new DataNotFoundException("角色不存在");
        }
        Long[] menuIds = Arrays.stream(roleMenusVo.getMenuIds())
                .distinct()
                .toArray(Long[]::new);
        List<Menu> oldMenus = menuMapper.selectMenusByRoleId(roleMenusVo.getRoleId());
        if (menuIds.length == 0) {
            if (oldMenus.isEmpty()) {
                return true;
            }
            boolean deleted = roleMenuMapper.deleteRoleMenuByRoleId(roleMenusVo.getRoleId());
            if (!deleted) {
                throw new DataOperationException("删除角色原有菜单权限失败");
            }
            return true;
        }
        List<Menu> menus = menuMapper.selectBatchIds(Arrays.asList(menuIds));
        if (menus.size() != menuIds.length) {
            throw new DataNotFoundException("有菜单不存在");
        }
        boolean deleted = roleMenuMapper.deleteRoleMenuByRoleId(roleMenusVo.getRoleId());
        if (!deleted && !oldMenus.isEmpty()) {
            throw new DataOperationException("删除角色原有菜单权限失败");
        }
        int rows = roleMenuMapper.insertBatchRoleMenu(roleMenusVo.getRoleId(), menuIds);
        if (rows != menuIds.length) {
            throw new DataOperationException("授权失败");
        }
        return true;
    }

    @Override
    public List<User> getUsersByRoleId(Long roleId) {
        return identityRoleMapper.selectUserByRoleId(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unbindRoleUsers(Long roleId) {
        Role role = roleMapper.selectById(roleId);
        if (StringUtils.isNull(role)) {
            throw new DataNotFoundException("角色不存在");
        }
        boolean deleted = identityRoleMapper.deleteByRoleId(roleId);
        if (!deleted) {
            throw new DataOperationException("解绑失败");
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRoles(Long[] roleIds) {
        roleIds = Arrays.stream(roleIds)
                .distinct()
                .toArray(Long[]::new);
        List<User> users = identityRoleMapper.selectUserByRoleIds(roleIds);
        if (!users.isEmpty()) {
            throw new ForbiddenOperationException("当前角色已被用户使用，不允许删除");
        }
        boolean hasAdmin = Arrays.stream(roleIds)
                .map(roleMapper::selectById)
                .anyMatch(role -> role != null && Constants.SUPER_ADMIN.equals(role.getRoleKey()));
        if (hasAdmin) {
            throw new ForbiddenOperationException("无法删除超级管理员角色");
        }
        roleMenuMapper.deleteRoleMenuByRoleIds(roleIds);
        boolean removed = removeBatchByIds(Arrays.asList(roleIds));
        if (!removed) {
            throw new DataOperationException("角色删除失败");
        }
        return true;
    }
}
