package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典数据分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DictDataQuery extends PageQuery {

    /**
     * 字典标签。
     */
    private String dictLabel;

    /**
     * 字典类型。
     */
    private String dictType;

    /**
     * 字典状态。
     */
    private Integer dictStatus;
}
