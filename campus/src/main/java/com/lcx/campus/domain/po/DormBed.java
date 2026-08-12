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
 * 宿舍床位实体。
 *
 * @author 刘传星
 * @since 2026-03-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("dorm_bed")
public class DormBed implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 床位 ID。
     */
    @TableId(value = "bed_id", type = IdType.AUTO)
    private Long bedId;

    /**
     * 所属房间 ID。
     */
    private Long roomId;

    /**
     * 床位号。
     */
    private Integer bedNo;

    /**
     * 入住学生用户 ID，为空表示未分配。
     */
    private Long studentId;

    /**
     * 床位状态，0 表示空闲，1 表示已入住，2 表示锁定或维修中。
     */
    private Integer status;

    /**
     * 是否开放学生自选，0 表示关闭，1 表示开放。
     */
    private String selfSelectEnabled;

    /**
     * 删除标志，0 表示存在，2 表示逻辑删除。
     */
    private String delFlag;

    /**
     * 创建人。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    private LocalDateTime createTime;

    /**
     * 更新人。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    private LocalDateTime updateTime;

    /**
     * 备注。
     */
    private String remark;
}
