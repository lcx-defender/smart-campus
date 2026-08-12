package com.lcx.campus.ai.domain.model;

import java.util.List;

public record IndexChunk(
        String chunkId,
        String content,
        FloatVector vector,
        Integer pageNumber,
        String sectionPath,
        Integer isSchoolWide,
        List<Long> roleIds,
        List<Long> deptIds) {

    public IndexChunk {
        roleIds = List.copyOf(roleIds);
        deptIds = List.copyOf(deptIds);
    }
}
