package com.lcx.campus.domain.query;

import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PageQueryTest {

    @Test
    void pageSizeIsCappedAtOneThousand() {
        StudentUserQuery query = new StudentUserQuery();
        query.setPageNo(1);
        query.setPageSize(5000);

        Page<StudentUserQuery> page = query.toMpPage();

        assertEquals(1000, page.getSize());
    }

    @Test
    void sortOnlyAcceptsFieldsDeclaredByQueryModel() {
        StudentUserQuery query = new StudentUserQuery();
        query.setPageNo(1);
        query.setPageSize(10);
        query.setSort(Map.of(
                "studentName", true,
                "student_id", false,
                "drop table sys_user", true
        ));

        Page<StudentUserQuery> page = query.toMpPage();

        assertEquals(2, page.orders().size());
        assertTrue(page.orders().stream().map(OrderItem::getColumn).anyMatch("student_name"::equals));
        assertTrue(page.orders().stream().map(OrderItem::getColumn).anyMatch("student_id"::equals));
    }
}
