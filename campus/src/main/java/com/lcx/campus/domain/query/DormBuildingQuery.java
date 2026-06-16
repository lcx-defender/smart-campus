package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 宿舍楼栋分页查询参数。
 *
 * @author 刘传星
 * @since 2026-03-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class DormBuildingQuery extends PageQuery {
    /**
     * 所属高校ID。
     */
    private Long universityId;

    /**
     * 所属校区名称。
     */
    private String campusName;

    /**
     * 楼栋名称。
     */
    private String buildingName;

    /**
     * 楼栋性别限制。
     */
    private Integer buildingGender;
}
