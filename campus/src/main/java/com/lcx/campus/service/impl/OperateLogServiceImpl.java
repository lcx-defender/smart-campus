package com.lcx.campus.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcx.campus.domain.po.OperateLog;
import com.lcx.campus.domain.query.OperateLogQuery;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.mapper.OperateLogMapper;
import com.lcx.campus.service.IOperateLogService;
import com.lcx.campus.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 操作日志记录服务实现。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Service
public class OperateLogServiceImpl extends ServiceImpl<OperateLogMapper, OperateLog> implements IOperateLogService {

    @Resource
    private OperateLogMapper operateLogMapper;

    @Override
    public boolean insertOperateLog(OperateLog operateLog) {
        return save(operateLog);
    }

    @Override
    public PageVo<OperateLog> pageList(OperateLogQuery query) {
        Page<OperateLog> queryPage = query.toMpPage();
        Page<OperateLog> resPage = lambdaQuery()
                .eq(StringUtils.hasText(query.getTitle()), OperateLog::getTitle, query.getTitle())
                .eq(query.getBusinessType() != null, OperateLog::getBusinessType, query.getBusinessType())
                .eq(query.getOperatorType() != null, OperateLog::getOperatorType, query.getOperatorType())
                .eq(StringUtils.hasText(query.getRequestMethod()), OperateLog::getRequestMethod, query.getRequestMethod())
                .eq(query.getUserId() != null, OperateLog::getUserId, query.getUserId())
                .eq(StringUtils.hasText(query.getOperateUrl()), OperateLog::getOperateUrl, query.getOperateUrl())
                .like(StringUtils.hasText(query.getOperateIp()), OperateLog::getOperateIp, query.getOperateIp())
                .eq(query.getOperateStatus() != null, OperateLog::getOperateStatus, query.getOperateStatus())
                .ge(query.getBeginTime() != null, OperateLog::getCreateTime, query.getBeginTime())
                .le(query.getEndTime() != null, OperateLog::getCreateTime, query.getEndTime())
                .orderByDesc(OperateLog::getCreateTime, OperateLog::getOperateId)
                .page(queryPage);
        return PageVo.of(resPage);
    }

    @Override
    public void clean() {
        operateLogMapper.cleanOperateLog();
    }
}
