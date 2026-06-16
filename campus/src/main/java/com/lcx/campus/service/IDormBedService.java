package com.lcx.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lcx.campus.domain.dto.DormBedAssignDto;
import com.lcx.campus.domain.dto.DormBedBatchAssignDto;
import com.lcx.campus.domain.dto.DormBedChangeDto;
import com.lcx.campus.domain.dto.DormBedCheckoutDto;
import com.lcx.campus.domain.dto.DormBedGenerateDto;
import com.lcx.campus.domain.dto.DormBedOpenSelfSelectDto;
import com.lcx.campus.domain.dto.DormBedSelfSelectDto;
import com.lcx.campus.domain.po.DormBed;
import com.lcx.campus.domain.query.DormBedAssignmentRecordQuery;
import com.lcx.campus.domain.query.DormBedQuery;
import com.lcx.campus.domain.vo.DormBedAssignmentRecordVo;
import com.lcx.campus.domain.vo.DormBedBatchAssignResultVo;
import com.lcx.campus.domain.vo.DormBedVo;
import com.lcx.campus.domain.vo.PageVo;

public interface IDormBedService extends IService<DormBed> {

    PageVo<DormBedVo> pageList(DormBedQuery query);

    PageVo<DormBedVo> selfSelectPage(DormBedQuery query);

    DormBed getAccessibleBed(Long bedId);

    boolean addBed(DormBed bed);

    Integer batchGenerate(DormBedGenerateDto dto);

    boolean updateBed(DormBed bed);

    boolean lockBed(Long bedId);

    boolean unlockBed(Long bedId);

    boolean deleteBeds(Long[] bedIds);

    boolean openSelfSelect(DormBedOpenSelfSelectDto dto);

    boolean closeSelfSelect(DormBedOpenSelfSelectDto dto);

    boolean assignBed(DormBedAssignDto dto);

    boolean selfSelectBed(DormBedSelfSelectDto dto);

    DormBedBatchAssignResultVo batchAssignBed(DormBedBatchAssignDto dto);

    boolean checkoutBed(DormBedCheckoutDto dto);

    boolean changeBed(DormBedChangeDto dto);

    PageVo<DormBedAssignmentRecordVo> recordPage(DormBedAssignmentRecordQuery query);
}
