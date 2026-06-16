package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 操作日志分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OperateLogQuery extends PageQuery {

    private String title;
    private Integer businessType;
    private String requestMethod;
    private Integer operatorType;
    private Long userId;
    private String operateUrl;
    private String operateIp;
    private Integer operateStatus;
    private LocalDateTime beginTime;
    private LocalDateTime endTime;
}
