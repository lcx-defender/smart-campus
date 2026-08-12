package com.lcx.campus.domain.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
public class StaffUserDto {
    private Long staffId;
    private Long userId;
    private Long identityId;
    private Long tenantId;
    private String password;
    private String identity;
    private String nickname;
    private String email;
    private String phone;
    private Integer sex;
    private String avatar;
    private String staffNo;
    private String staffName;
    private Long universityId;
    private Long deptId;
    private String staffType;
    private String position;
    private Integer positionStatus;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String remark;
}
