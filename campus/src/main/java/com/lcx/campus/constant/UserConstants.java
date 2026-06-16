package com.lcx.campus.constant;

/**
 * 用户常量信息
 *
 * @author 刘传星
 * @since 2024-04-10
 */
public class UserConstants {
    /**
     * 默认头像
     */
    public static final String DEFAULT_AVATAR = "https://greet-freshman.oss-cn-shanghai.aliyuncs.com/default-avatar.png";
    /**
     * 平台内系统用户的唯一标志
     */
    public static final String SYS_USER = "SYS_USER";

    /**
     * 正常状态
     */
    public static final String NORMAL = "0";

    /**
     * 异常状态
     */
    public static final String EXCEPTION = "1";

    /**
     * 用户封禁状态
     */
    public static final String USER_DISABLE = "1";

    /**
     * 用户身份正常状态
     */
    public static final String IDENTITY_STATUS_NORMAL = "0";

    /**
     * 默认身份标识：是
     */
    public static final String IDENTITY_DEFAULT_YES = "1";

    /**
     * 默认身份标识：否
     */
    public static final String IDENTITY_DEFAULT_NO = "0";

    /**
     * 角色正常状态
     */
    public static final String ROLE_NORMAL = "0";

    /**
     * 角色封禁状态
     */
    public static final String ROLE_DISABLE = "1";

    /**
     * 部门正常状态
     */
    public static final String DEPT_NORMAL = "0";

    /**
     * 部门停用状态
     */
    public static final String DEPT_DISABLE = "0";

    /**
     * 字典正常状态
     */
    public static final String DICT_NORMAL = "0";

    /**
     * 是否为系统默认（是）
     */
    public static final String YES = "Y";

    /**
     * 是否菜单外链（是）
     */
    public static final String YES_FRAME = "0";

    /**
     * 是否菜单外链（否）
     */
    public static final String NO_FRAME = "1";

    /**
     * 菜单类型（目录）
     */
    public static final String TYPE_DIR = "M";

    /**
     * 菜单类型（菜单）
     */
    public static final String TYPE_MENU = "C";

    /**
     * 菜单类型（按钮）
     */
    public static final String TYPE_BUTTON = "F";

    /**
     * Layout组件标识
     */
    public final static String LAYOUT = "Layout";

    /**
     * ParentView组件标识
     */
    public final static String PARENT_VIEW = "ParentView";

    /**
     * InnerLink组件标识
     */
    public final static String INNER_LINK = "InnerLink";

    /**
     * 校验是否唯一的返回标识
     */
    public final static boolean UNIQUE = true;
    public final static boolean NOT_UNIQUE = false;

    /**
     * 菜单根节点父 ID
     */
    public static final int MENU_ROOT_PARENT_ID = 0;

    /**
     * 菜单缓存开启标识
     */
    public static final int MENU_CACHE_ENABLED = 1;

    /**
     * 前端路由无重定向标识
     */
    public static final String NO_REDIRECT = "noRedirect";

    /**
     * 用户名长度限制
     */
    public static final int USERNAME_MIN_LENGTH = 2;
    public static final int USERNAME_MAX_LENGTH = 20;

    /**
     * 密码长度限制
     */
    public static final int PASSWORD_MIN_LENGTH = 5;
    public static final int PASSWORD_MAX_LENGTH = 20;
}

