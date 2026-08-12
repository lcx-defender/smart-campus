package com.lcx.campus.database;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataDictionaryMigrationContractTest {

    private static final String MIGRATION_RELATIVE_PATH =
            "sql/v0.1.0/migrations/V20260812_001__numeric_data_dictionary.sql";

    @Test
    void migrationUsesNumericDictionaryCodesAndInitializesAllApprovedTypes() throws IOException {
        String sql = Files.readString(findProjectRoot().resolve(MIGRATION_RELATIVE_PATH))
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");

        assertTrue(sql.contains("modify column `dict_value` tinyint unsigned"));
        assertTrue(sql.contains("add column `dict_sort` smallint unsigned"));
        assertTrue(sql.contains("modify column `is_default` tinyint unsigned"));
        assertTrue(sql.contains("modify column `dict_status` tinyint unsigned"));
        assertTrue(sql.contains("add column `status` tinyint unsigned"));
        assertTrue(sql.contains("uk_sys_dict_data_type_value"));
        assertTrue(sql.contains("idx_sys_dict_data_query"));

        List<String> dictTypes = List.of(
                "sys_normal_disable",
                "sys_user_sex",
                "sys_user_status",
                "campus_leave_type",
                "campus_approval_status",
                "campus_academic_status",
                "campus_position_status",
                "dorm_building_gender",
                "dorm_resource_status",
                "dorm_bed_status",
                "dorm_assignment_operate_type"
        );
        dictTypes.forEach(dictType -> assertTrue(sql.contains("'" + dictType + "'"), dictType));

        assertTrue(sql.contains("(0, '男', 0, 'sys_user_sex'"));
        assertTrue(sql.contains("(0, '待审批', 0, 'campus_approval_status'"));
        assertTrue(sql.contains("(7, '肄业', 7, 'campus_academic_status'"));
        assertTrue(sql.contains("(6, '调宿', 6, 'dorm_assignment_operate_type'"));
        assertFalse(sql.matches("(?s).*insert into `?sys_dict_data`?.*'(male|female|active|inactive)'.*"));
    }

    @Test
    void emptyDictionaryTablesDoNotUseHistoricalContentMigration() throws IOException {
        String sql = Files.readString(findProjectRoot().resolve(MIGRATION_RELATIVE_PATH))
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");

        assertFalse(sql.contains("'sys_dict_data.dict_value' as migration_field"));
        assertFalse(sql.contains("update `sys_dict_data` set `is_default`"));
        assertFalse(sql.contains("left join `sys_dict_type` target"));
        assertFalse(sql.contains("left join `sys_dict_data` target"));
        assertTrue(sql.contains("insert into `sys_dict_type`"));
        assertTrue(sql.contains("insert into `sys_dict_data`"));
    }

    @Test
    void migrationUnifiesTheFirstBatchOfBusinessColumnsAsUnsignedNumericCodes() throws IOException {
        String sql = Files.readString(findProjectRoot().resolve(MIGRATION_RELATIVE_PATH))
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");

        List<String> requiredColumns = List.of(
                "alter table `sys_user` modify column `sex` tinyint unsigned",
                "alter table `sys_user` modify column `user_status` tinyint unsigned",
                "alter table `sys_role` modify column `role_status` tinyint unsigned",
                "alter table `sys_dept` modify column `status` tinyint unsigned",
                "alter table `leave_info` modify column `leave_type` tinyint unsigned",
                "alter table `leave_info` modify column `approval_status` tinyint unsigned",
                "alter table `student` modify column `academic_status` tinyint unsigned",
                "alter table `teacher` modify column `position_status` tinyint unsigned",
                "alter table `staff` modify column `position_status` tinyint unsigned",
                "alter table `dorm_building` modify column `building_gender` tinyint unsigned",
                "alter table `dorm_building` modify column `status` tinyint unsigned",
                "alter table `dorm_room` modify column `status` tinyint unsigned",
                "alter table `dorm_bed` modify column `status` tinyint unsigned",
                "alter table `dorm_bed_assignment_record` modify column `operate_type` tinyint unsigned"
        );
        requiredColumns.forEach(fragment -> assertTrue(sql.contains(fragment), fragment));
    }

    private Path findProjectRoot() {
        Path current = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        while (current != null) {
            if (Files.isDirectory(current.resolve("campus")) && Files.isDirectory(current.resolve("sql"))) {
                return current;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("无法定位项目根目录");
    }
}
