package com.lcx.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lcx.campus.domain.dto.DormAssignmentBatchExecuteDto;
import com.lcx.campus.domain.dto.DormAssignmentBatchPrecheckDto;
import com.lcx.campus.domain.po.DormAssignmentBatch;
import com.lcx.campus.domain.query.DormAssignmentBatchQuery;
import com.lcx.campus.domain.query.DormBedAssignmentRecordQuery;
import com.lcx.campus.domain.vo.DormAssignmentPrecheckVo;
import com.lcx.campus.domain.vo.DormBedAssignmentRecordVo;
import com.lcx.campus.domain.vo.DormBedBatchAssignResultVo;
import com.lcx.campus.domain.vo.PageVo;

import java.util.List;
import java.util.Map;

public interface IDormAssignmentBatchService extends IService<DormAssignmentBatch> {
    PageVo<DormAssignmentBatch> pageBatch(DormAssignmentBatchQuery query);
    DormAssignmentPrecheckVo precheck(DormAssignmentBatchPrecheckDto dto);
    DormBedBatchAssignResultVo execute(DormAssignmentBatchExecuteDto dto);
    Map<String, Object> detail(Long batchId);
    List<DormBedAssignmentRecordVo> exportRecords(DormBedAssignmentRecordQuery query);
}
