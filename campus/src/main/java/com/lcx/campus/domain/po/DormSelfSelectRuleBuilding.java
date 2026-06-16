package com.lcx.campus.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 宿舍自选规则与楼栋关联实体。
 */
@Data
@Accessors(chain = true)
@TableName("dorm_self_select_rule_building")
public class DormSelfSelectRuleBuilding {

    /**
     * 规则 ID。
     */
    private Long ruleId;

    /**
     * 楼栋 ID。
     */
    private Long buildingId;
}
