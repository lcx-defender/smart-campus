package com.lcx.campus.controller;

import com.lcx.campus.constant.HttpStatus;
import com.lcx.campus.domain.po.DormBuilding;
import com.lcx.campus.domain.vo.DormBuildingStatsVo;
import com.lcx.campus.domain.vo.DormBuildingTreeVo;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.service.IDormBuildingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DormBuildingControllerTest {

    @Mock
    private IDormBuildingService dormBuildingService;

    private DormBuildingController controller;

    @BeforeEach
    void setUp() {
        controller = new DormBuildingController();
        ReflectionTestUtils.setField(controller, "dormBuildingService", dormBuildingService);
    }

    @Test
    void addReturnsSuccessWhenBuildingIsCreated() {
        DormBuilding building = new DormBuilding();
        when(dormBuildingService.addBuilding(building)).thenReturn(true);

        Result result = controller.add(building);

        assertEquals(HttpStatus.SUCCESS, result.getCode());
        verify(dormBuildingService).addBuilding(building);
    }

    @Test
    void statsReturnsServiceResult() {
        DormBuildingStatsVo stats = new DormBuildingStatsVo();
        when(dormBuildingService.getBuildingStats(1L)).thenReturn(stats);

        Result result = controller.stats(1L);

        assertEquals(HttpStatus.SUCCESS, result.getCode());
        assertSame(stats, result.getData());
        verify(dormBuildingService).getBuildingStats(1L);
    }

    @Test
    void treeReturnsBuildingAggregate() {
        DormBuildingTreeVo tree = new DormBuildingTreeVo();
        when(dormBuildingService.getBuildingTree(1L)).thenReturn(tree);

        Result result = controller.tree(1L);

        assertEquals(HttpStatus.SUCCESS, result.getCode());
        assertSame(tree, result.getData());
        verify(dormBuildingService).getBuildingTree(1L);
    }
}
