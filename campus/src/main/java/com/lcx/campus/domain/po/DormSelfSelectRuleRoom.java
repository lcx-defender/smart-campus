package com.lcx.campus.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 宿舍自选规则与房间关联实体。
 */
@Data
@Accessors(chain = true)
@TableName("dorm_self_select_rule_room")
public class DormSelfSelectRuleRoom {

    /**
     * 规则 ID。
     */
    private Long ruleId;

    /**
     * 房间 ID。
     */
    private Long roomId;
}
