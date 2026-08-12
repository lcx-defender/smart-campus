package com.lcx.campus.domain;

import com.lcx.campus.domain.dto.StaffUserDto;
import com.lcx.campus.domain.dto.StudentUser;
import com.lcx.campus.domain.dto.TeacherUser;
import com.lcx.campus.domain.po.DormBed;
import com.lcx.campus.domain.po.DormBuilding;
import com.lcx.campus.domain.po.DormRoom;
import com.lcx.campus.domain.po.Staff;
import com.lcx.campus.domain.po.Student;
import com.lcx.campus.domain.po.Teacher;
import com.lcx.campus.domain.query.DormBedQuery;
import com.lcx.campus.domain.query.DormRoomQuery;
import com.lcx.campus.domain.query.PersonUserQuery;
import com.lcx.campus.domain.query.UserQuery;
import com.lcx.campus.domain.vo.DormBedVo;
import com.lcx.campus.domain.vo.DormRoomVo;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BusinessDictionaryFieldTypeTest {

    @Test
    void allFirstBatchTransportFieldsUseInteger() throws Exception {
        List<FieldContract> fields = List.of(
                field(StudentUser.class, "sex"), field(StudentUser.class, "userStatus"),
                field(TeacherUser.class, "sex"), field(TeacherUser.class, "userStatus"),
                field(StaffUserDto.class, "sex"),
                field(PersonUserQuery.class, "sex"), field(PersonUserQuery.class, "userStatus"),
                field(UserQuery.class, "userStatus"),
                field(Student.class, "academicStatus"), field(Teacher.class, "positionStatus"),
                field(Staff.class, "positionStatus"),
                field(DormBuilding.class, "buildingGender"), field(DormBuilding.class, "status"),
                field(DormRoom.class, "status"), field(DormBed.class, "status"),
                field(DormRoomQuery.class, "status"), field(DormBedQuery.class, "status"),
                field(DormRoomVo.class, "status"), field(DormBedVo.class, "status")
        );

        fields.forEach(contract -> assertEquals(Integer.class, contract.type(), contract.description()));
    }

    private FieldContract field(Class<?> type, String name) throws Exception {
        return new FieldContract(type.getSimpleName() + "." + name, type.getDeclaredField(name).getType());
    }

    private record FieldContract(String description, Class<?> type) {
    }
}
