package com.lcx.campus.service;

import com.lcx.campus.domain.po.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lcx.campus.domain.dto.LoginBody;
import com.lcx.campus.domain.dto.PasswordBody;
import com.lcx.campus.domain.query.UserQuery;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.domain.vo.UserRolesVo;
import jakarta.servlet.http.HttpServletRequest;

/**
 * <p>
 * 用户信息表 服务类
 * </p>
 *
 * @author 刘传星
 * @since 2025-03-04
 */
public interface IUserService extends IService<User> {
    User selectUserByUserName(String userName);

    String loginByUsername(LoginBody user);

    boolean updateUserProfile(User user);

    User getSelfInfo();

    boolean updatePassword(PasswordBody passwordBody, HttpServletRequest request);

    boolean resetPassword(PasswordBody passwordBody);

    Long addUserOfAdmin(User user);

    /**
     * 创建用户如果不存在当前信息用户
     * @param user
     * @return 用户ID
     */
    Long creatUserIfNotExist(User user);

    /**
     * 用户修改个人信息，只允许个人修改 nickname、email、phone、sex 这四个字段，根据uderId更新
     */
    boolean updateSelfInfo(User user);


    boolean updateUser(User user);

    /**
     * 分页查询所有自己部门之下的用户信息
     * 通过用户昵称、用户类型、邮箱、手机号、用户状态去多条件查询
     */
    PageVo<User> pageUserList(UserQuery query);

    /**
     * 管理员修改用户角色信息
     */
    boolean updateUserRoles(UserRolesVo userRolesVo);

    String loginByStudentId(LoginBody loginBody);
}
