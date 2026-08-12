package com.lcx.campus.domain.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 业务字典选项。
 */
@Data
public class DictOptionVo implements Serializable {

    private Integer value;
    private String label;
    private String listClass;
    private boolean defaultOption;
}
