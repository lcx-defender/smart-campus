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
 * 操作日志实体，记录后台业务接口调用过程。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("sys_operate_log")
public class OperateLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 日志主键。
     */
    @TableId(value = "operate_id", type = IdType.AUTO)
    private Long operateId;

    /**
     * 操作模块标题。
     */
    private String title;

    /**
     * 业务类型，0 其他，1 新增，2 修改，3 删除，4 查询，5 授权，6 导出，7 导入，8 强退。
     */
    private Integer businessType;

    /**
     * 调用方法名称。
     */
    private String method;

    /**
     * HTTP 请求方式。
     */
    private String requestMethod;

    /**
     * 操作类别，0 其他，1 后台用户，2 手机端用户。
     */
    private Integer operatorType;

    /**
     * 操作人员 ID。
     */
    private Long userId;

    /**
     * 请求 URL。
     */
    private String operateUrl;

    /**
     * 主机地址。
     */
    private String operateIp;

    /**
     * 操作地点。
     */
    private String operateLocation;

    /**
     * 请求参数。
     */
    private String operateParam;

    /**
     * 返回参数。
     */
    private String jsonResult;

    /**
     * 操作状态，0 表示正常，1 表示异常。
     */
    private Integer operateStatus;

    /**
     * 错误消息。
     */
    private String errorMsg;

    /**
     * 操作时间。
     */
    private LocalDateTime createTime;

    /**
     * 接口耗时，单位毫秒。
     */
    private Long costTime;

    /**
     * 查询开始时间，仅用于筛选。
     */

    /**
     * 查询结束时间，仅用于筛选。
     */
}
