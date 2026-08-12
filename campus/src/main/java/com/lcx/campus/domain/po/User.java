package com.lcx.campus.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * 用户信息。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("sys_user")
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID。
     */
    @TableId(value = "user_id", type = IdType.AUTO)
    @NotNull(message = "用户ID不能为空", groups = {User.UpdateUserGroup.class})
    private Long userId;

    /**
     * 用户昵称。
     */
    private String nickname;

    /**
     * 登录账号或身份证号。
     */
    @NotNull(message = "身份证号不能为空", groups = {User.AddUserGroup.class})
    private String identity;

    /**
     * 用户邮箱。
     */
    private String email;

    /**
     * 手机号码。
     */
    private String phone;

    /**
     * 用户性别，取值来自数据字典。
     */
    private Integer sex;

    /**
     * 头像地址。
     */
    private String avatar;

    /**
     * 登录密码。
     */
    @NotNull(message = "密码不能为空", groups = {User.AddUserGroup.class})
    private String password;

    /**
     * 账号状态，取值来自数据字典。
     */
    private Integer userStatus;

    /**
     * 最后登录IP。
     */
    private String loginIp;

    /**
     * 最后登录地点。
     */
    private String loginLocation;

    /**
     * 创建人。
     */
    private String createBy;

    /**
     * 注册时间。
     */
    private LocalDateTime createTime;

    /**
     * 更新人。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    private LocalDateTime updateTime;

    /**
     * 备注。
     */
    private String remark;

    /**
     * 用户角色列表，不映射数据库字段。
     */
    @TableField(exist = false)
    private List<Role> roles;

    /**
     * 用户菜单列表，不映射数据库字段。
     */
    @TableField(exist = false)
    private Set<Menu> menus;

    /**
     * 新增用户校验分组。
     */
    public interface AddUserGroup {}

    /**
     * 更新用户校验分组。
     */
    public interface UpdateUserGroup {}

    /**
     * 更新头像校验分组。
     */
    public interface UpdateAvatarGroup {}
}
