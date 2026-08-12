package com.lcx.campus.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 字典类型列表项。
 */
@Data
public class DictTypeVo {

    private Long dictId;
    private String dictName;
    private String dictType;
    private Integer status;
    private Long dataCount;
    private LocalDateTime createTime;
    private String remark;
}
