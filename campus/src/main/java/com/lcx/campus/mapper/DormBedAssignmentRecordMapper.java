package com.lcx.campus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcx.campus.domain.po.DormBedAssignmentRecord;
import com.lcx.campus.domain.query.DormBedAssignmentRecordQuery;
import com.lcx.campus.domain.vo.DormBedAssignmentRecordVo;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface DormBedAssignmentRecordMapper extends BaseMapper<DormBedAssignmentRecord> {
    Page<DormBedAssignmentRecordVo> selectRecordPage(Page<DormBedAssignmentRecordVo> page,
                                                     @Param("query") DormBedAssignmentRecordQuery query);
    List<DormBedAssignmentRecordVo> selectRecordList(@Param("query") DormBedAssignmentRecordQuery query);
}
