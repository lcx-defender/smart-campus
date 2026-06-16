package com.lcx.campus.service;

import com.lcx.campus.domain.po.Role;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lcx.campus.domain.po.Menu;
import com.lcx.campus.domain.po.User;
import com.lcx.campus.domain.query.RoleQuery;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.domain.vo.RoleMenusVo;

import java.util.List;

/**
 * <p>
 * 角色信息表 服务类
 * </p>
 *
 * @author 刘传星
 * @since 2025-03-04
 */
public interface IRoleService extends IService<Role> {

    List<Role> selectRoleByUserId(Long userId);

    List<Role> selectRoleByIdentityId(Long identityId);

    boolean isAdmin(Long userId);

    boolean isAdminIdentity(Long identityId);

    List<Role> getCurrentRole();

    PageVo<Role> getPageList(RoleQuery query);

    List<Menu> getMenusByRoleId(Long roleId);


    /**
     * 通过用户id获取角色信息
     */
    List<Role> getUserRole(Long userId);

    /**
     * 给角色分配菜单权限
     */
    boolean grantRoleMenus(RoleMenusVo roleMenusVo);

    /**
     * 查询角色被授予的用户
     */
    List<User> getUsersByRoleId(Long roleId);

    /**
     * 解绑角色对应的所有用户
     */
    boolean unbindRoleUsers(Long roleId);

    boolean deleteRoles(Long[] roleIds);
}
