package com.lcx.campus.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 菜单权限实体，对应系统菜单、目录和按钮权限配置。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("sys_menu")
@ToString
public class Menu implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 菜单 ID。
     */
    @TableId(value = "menu_id", type = IdType.AUTO)
    private Long menuId;

    /**
     * 菜单名称。
     */
    @NotBlank(message = "菜单名称不能为空")
    private String menuName;

    /**
     * 父菜单名称，仅用于页面展示。
     */
    @TableField(exist = false)
    private String parentName;

    /**
     * 父菜单 ID。
     */
    private Long parentId;

    /**
     * 菜单图标。
     */
    private String icon;

    /**
     * 显示顺序。
     */
    @NotNull(message = "显示顺序不能为空")
    private Integer orderNum;

    /**
     * 权限标识。
     */
    private String perms;

    /**
     * 前端组件路径。
     */
    private String component;

    /**
     * 子菜单列表，仅用于树形结构组装。
     */
    @TableField(exist = false)
    private List<Menu> children = new ArrayList<>();

    /**
     * 菜单类型，M 表示目录，C 表示菜单，F 表示按钮。
     */
    @NotBlank(message = "菜单类型不能为空")
    private String menuType;

    /**
     * 菜单状态，0 表示正常，1 表示停用。
     */
    private String menuStatus;

    /**
     * 路由地址。
     */
    private String routerPath;

    /**
     * 路由参数。
     */
    private String queryParam;

    /**
     * 路由名称。
     */
    private String routeName;

    /**
     * 是否为外链，0 表示是，1 表示否。
     */
    private Integer isFrame;

    /**
     * 是否缓存，0 表示缓存，1 表示不缓存。
     */
    private Integer isCache;

    /**
     * 创建人。
     */
    private String createBy;

    /**
     * 创建时间。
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
}
