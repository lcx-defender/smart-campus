package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典类型分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DictTypeQuery extends PageQuery {

    /**
     * 字典名称。
     */
    private String dictName;

    /**
     * 字典类型编码。
     */
    private String dictType;

    /**
     * 字典类型状态。
     */
    private Integer status;
}
