package com.lcx.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lcx.campus.domain.po.OperateLog;
import com.lcx.campus.domain.query.OperateLogQuery;
import com.lcx.campus.domain.vo.PageVo;

/**
 * 操作日志记录服务。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
public interface IOperateLogService extends IService<OperateLog> {

    boolean insertOperateLog(OperateLog operLog);

    PageVo<OperateLog> pageList(OperateLogQuery query);

    void clean();
}
