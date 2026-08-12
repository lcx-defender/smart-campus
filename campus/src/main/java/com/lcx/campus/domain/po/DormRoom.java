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
 * 宿舍房间实体。
 *
 * @author 刘传星
 * @since 2026-03-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("dorm_room")
public class DormRoom implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 房间 ID。
     */
    @TableId(value = "room_id", type = IdType.AUTO)
    private Long roomId;

    /**
     * 所属楼栋 ID。
     */
    private Long buildingId;

    /**
     * 所在楼层号。
     */
    private Integer floorNum;

    /**
     * 房间号。
     */
    private String roomNo;

    /**
     * 房间类型，通常表示几人间。
     */
    private Integer roomType;

    /**
     * 房间状态，0 表示正常，1 表示维修中，2 表示停用。
     */
    private Integer status;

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
