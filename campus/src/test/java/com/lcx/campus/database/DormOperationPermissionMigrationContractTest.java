package com.lcx.campus.database;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DormOperationPermissionMigrationContractTest {

    private static final String MIGRATION_PATH =
            "sql/v0.1.0/migrations/V20260812_002__complete_dorm_operation_permissions.sql";

    @Test
    void migrationAddsOnlyDormManagerPermissionsUnderApartmentMenu() throws IOException {
        String sql = Files.readString(findProjectRoot().resolve(MIGRATION_PATH))
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");

        assertTrue(sql.contains("'dorm:building:list'"));
        assertTrue(sql.contains("'dorm:bed:self-config'"));
        assertTrue(sql.contains("'dorm:bed:assign'"));
        assertTrue(sql.contains("not exists"));
        assertTrue(sql.contains("menu_type"));
        assertFalse(sql.contains("'dorm:bed:self-select'"));
        assertFalse(sql.contains("sys_role_menu"));
        assertFalse(sql.contains("sys_identity_role"));
        assertFalse(sql.contains("insert into `sys_role`"));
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
