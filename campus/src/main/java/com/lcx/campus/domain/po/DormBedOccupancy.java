package com.lcx.campus.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 宿舍床位入住实体，记录学生当前有效入住关系。
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("dorm_bed_occupancy")
public class DormBedOccupancy implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 入住记录 ID。
     */
    @TableId(value = "occupancy_id", type = IdType.AUTO)
    private Long occupancyId;

    /**
     * 租户或学校 ID。
     */
    private Long tenantId;

    /**
     * 床位 ID。
     */
    private Long bedId;

    /**
     * 学生身份 ID。
     */
    private Long studentIdentityId;

    /**
     * 学生用户 ID。
     */
    private Long studentUserId;

    /**
     * 入住时间。
     */
    private LocalDateTime checkInTime;

    /**
     * 来源类型，例如手动分配、自选或批量分配。
     */
    private String sourceType;

    /**
     * 创建人。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    private LocalDateTime createTime;

    /**
     * 备注。
     */
    private String remark;
}
