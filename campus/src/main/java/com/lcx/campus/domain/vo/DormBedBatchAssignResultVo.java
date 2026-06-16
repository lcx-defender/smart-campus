package com.lcx.campus.domain.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 宿舍床位批量分配结果。
 */
@Data
public class DormBedBatchAssignResultVo {
    /**
     * 成功分配数量。
     */
    private Integer successCount = 0;

    /**
     * 分配失败数量。
     */
    private Integer failCount = 0;

    /**
     * 每个学生的分配结果明细。
     */
    private List<Item> items = new ArrayList<>();

    /**
     * 记录单个学生分配成功结果。
     *
     * @param studentId 学生用户ID
     * @param bedId     床位ID
     */
    public void addSuccess(Long studentId, Long bedId) {
        successCount++;
        items.add(new Item(studentId, bedId, true, "分配成功"));
    }

    /**
     * 记录单个学生分配失败结果。
     *
     * @param studentId 学生用户ID
     * @param bedId     床位ID
     * @param reason    失败原因
     */
    public void addFail(Long studentId, Long bedId, String reason) {
        failCount++;
        items.add(new Item(studentId, bedId, false, reason));
    }

    /**
     * 单个学生的床位分配结果。
     */
    @Data
    public static class Item {
        /**
         * 学生用户ID。
         */
        private final Long studentId;

        /**
         * 床位ID。
         */
        private final Long bedId;

        /**
         * 是否分配成功。
         */
        private final Boolean success;

        /**
         * 结果原因。
         */
        private final String reason;
    }
}
