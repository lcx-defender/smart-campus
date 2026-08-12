package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 人员用户分页查询公共条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PersonUserQuery extends PageQuery {

    /**
     * 用户ID。
     */
    private Long userId;

    /**
     * 用户昵称。
     */
    private String nickname;

    /**
     * 登录账号或身份证号。
     */
    private String identity;

    /**
     * 邮箱。
     */
    private String email;

    /**
     * 手机号。
     */
    private String phone;

    /**
     * 性别。
     */
    private Integer sex;

    /**
     * 用户状态。
     */
    private Integer userStatus;

    /**
     * 部门ID。
     */
    private Long deptId;

    /**
     * 高校ID。
     */
    private Long universityId;

    /**
     * 学院ID。
     */
    private Long instituteId;

    /**
     * 专业ID。
     */
    private Long majorId;

    /**
     * 班级ID。
     */
    private Long classId;
}
