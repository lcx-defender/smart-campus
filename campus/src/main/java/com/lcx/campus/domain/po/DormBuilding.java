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
 * 宿舍楼栋实体。
 *
 * @author 刘传星
 * @since 2026-03-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("dorm_building")
public class DormBuilding implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 楼栋 ID。
     */
    @TableId(value = "building_id", type = IdType.AUTO)
    private Long buildingId;

    /**
     * 所属高校 ID，关联 dept 院校数据。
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
     * 楼栋性别限制，0 表示混住或未定，1 表示男生宿舍，2 表示女生宿舍。
     */
    private Integer buildingGender;

    /**
     * 总楼层数。
     */
    private Integer totalFloors;

    /**
     * 楼栋状态，0 表示正常，1 表示停用。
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
