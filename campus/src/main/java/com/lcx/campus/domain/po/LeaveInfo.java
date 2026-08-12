package com.lcx.campus.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 请假信息实体，记录学生住宿请假或课堂请假申请。
 *
 * @author 刘传星
 * @since 2025-05-20
 */
@TableName(value = "leave_info")
@Data
public class LeaveInfo implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * 请假信息 ID。
     */
    @TableId(type = IdType.AUTO)
    @NotNull(message = "请假信息 ID 不能为空", groups = {update.class})
    private Long leaveInfoId;

    /**
     * 请假类型，1 表示住宿请假，2 表示课堂请假。
     */
    @NotNull(message = "请假类型不能为空")
    private Integer leaveType;

    /**
     * 请假开始时间。
     */
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    /**
     * 请假结束时间。
     */
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    /**
     * 紧急联系人。
     */
    @NotNull(message = "紧急联系人不能为空")
    private String emergencyContact;

    /**
     * 请假期间去向。
     */
    @NotNull(message = "去向不能为空")
    private String destination;

    /**
     * 请假事由。
     */
    @NotNull(message = "请假事由不能为空")
    private String reason;

    /**
     * 请假附件地址列表。
     */
    private List<String> attachmentUrls;

    /**
     * 审批人 userId。
     */
    private String approver;

    /**
     * 审批状态，0 表示待审批，1 表示通过，2 表示驳回。
     */
    private Integer approvalStatus;

    /**
     * 审批时间。
     */
    private LocalDateTime approvalTime;

    /**
     * 创建时间。
     */
    private LocalDateTime createTime;

    /**
     * 申请人 userId。
     */
    private String applicant;

    /**
     * 更新校验分组。
     */
    public interface update {
    }
}
