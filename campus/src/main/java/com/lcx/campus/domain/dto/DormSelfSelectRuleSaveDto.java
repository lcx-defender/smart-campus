package com.lcx.campus.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 宿舍自选规则保存请求参数。
 */
@Data
public class DormSelfSelectRuleSaveDto {
    /**
     * 自选规则ID。
     */
    private Long ruleId;

    /**
     * 规则名称。
     */
    @NotBlank(message = "规则名称不能为空")
    private String ruleName;

    /**
     * 年级。
     */
    @NotBlank(message = "年级不能为空")
    private String grade;

    /**
     * 学院ID。
     */
    @NotNull(message = "学院不能为空")
    private Long instituteId;

    /**
     * 专业ID。
     */
    @NotNull(message = "专业不能为空")
    private Long majorId;

    /**
     * 自选开始时间。
     */
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    /**
     * 自选结束时间。
     */
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    /**
     * 楼栋ID列表。
     */
    @NotEmpty(message = "楼栋范围不能为空")
    private List<Long> buildingIds;

    /**
     * 房间ID列表。
     */
    private List<Long> roomIds;

    /**
     * 备注。
     */
    private String remark;
}
