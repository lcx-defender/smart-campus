-- 数据字典数值编码迁移
-- 影响范围：字典表及首批接入字典的业务状态字段。
-- 执行前必须备份数据库，并确认下列 migration_anomaly_count 全部为 0；否则停止执行并先订正数据。
-- 回滚仅恢复字段类型和索引，不删除已写入的字典数据；回滚前同样必须备份。
-- 示例：ALTER TABLE `sys_dict_data` MODIFY COLUMN `dict_value` varchar(100) NULL DEFAULT '' COMMENT '字典键值';

-- 字符型字段必须为 0~255 的纯数字，数值字段也必须位于该范围。
SELECT 'sys_dict_data.dict_value' AS migration_field, COUNT(*) AS migration_anomaly_count FROM `sys_dict_data`
WHERE `dict_value` IS NULL OR TRIM(`dict_value`) = '' OR TRIM(`dict_value`) NOT REGEXP '^[0-9]+$' OR CAST(TRIM(`dict_value`) AS UNSIGNED) > 255
UNION ALL SELECT 'sys_user.sex', COUNT(*) FROM `sys_user` WHERE `sex` IS NOT NULL AND (TRIM(`sex`) = '' OR TRIM(`sex`) NOT REGEXP '^[0-9]+$' OR CAST(TRIM(`sex`) AS UNSIGNED) > 255)
UNION ALL SELECT 'sys_user.user_status', COUNT(*) FROM `sys_user` WHERE `user_status` IS NOT NULL AND (TRIM(`user_status`) = '' OR TRIM(`user_status`) NOT REGEXP '^[0-9]+$' OR CAST(TRIM(`user_status`) AS UNSIGNED) > 255)
UNION ALL SELECT 'sys_role.role_status', COUNT(*) FROM `sys_role` WHERE TRIM(`role_status`) = '' OR TRIM(`role_status`) NOT REGEXP '^[0-9]+$' OR CAST(TRIM(`role_status`) AS UNSIGNED) > 255
UNION ALL SELECT 'sys_dept.status', COUNT(*) FROM `sys_dept` WHERE TRIM(`status`) = '' OR TRIM(`status`) NOT REGEXP '^[0-9]+$' OR CAST(TRIM(`status`) AS UNSIGNED) > 255
UNION ALL SELECT 'leave_info.leave_type', COUNT(*) FROM `leave_info` WHERE TRIM(`leave_type`) = '' OR TRIM(`leave_type`) NOT REGEXP '^[0-9]+$' OR CAST(TRIM(`leave_type`) AS UNSIGNED) > 255
UNION ALL SELECT 'leave_info.approval_status', COUNT(*) FROM `leave_info` WHERE TRIM(`approval_status`) = '' OR TRIM(`approval_status`) NOT REGEXP '^[0-9]+$' OR CAST(TRIM(`approval_status`) AS UNSIGNED) > 255
UNION ALL SELECT 'student.academic_status', COUNT(*) FROM `student` WHERE `academic_status` IS NOT NULL AND (`academic_status` < 0 OR `academic_status` > 255)
UNION ALL SELECT 'teacher.position_status', COUNT(*) FROM `teacher` WHERE `position_status` IS NOT NULL AND (TRIM(`position_status`) = '' OR TRIM(`position_status`) NOT REGEXP '^[0-9]+$' OR CAST(TRIM(`position_status`) AS UNSIGNED) > 255)
UNION ALL SELECT 'staff.position_status', COUNT(*) FROM `staff` WHERE `position_status` IS NOT NULL AND (`position_status` < 0 OR `position_status` > 255)
UNION ALL SELECT 'dorm_building.building_gender', COUNT(*) FROM `dorm_building` WHERE `building_gender` < 0 OR `building_gender` > 255
UNION ALL SELECT 'dorm_building.status', COUNT(*) FROM `dorm_building` WHERE TRIM(`status`) = '' OR TRIM(`status`) NOT REGEXP '^[0-9]+$' OR CAST(TRIM(`status`) AS UNSIGNED) > 255
UNION ALL SELECT 'dorm_room.status', COUNT(*) FROM `dorm_room` WHERE TRIM(`status`) = '' OR TRIM(`status`) NOT REGEXP '^[0-9]+$' OR CAST(TRIM(`status`) AS UNSIGNED) > 255
UNION ALL SELECT 'dorm_bed.status', COUNT(*) FROM `dorm_bed` WHERE TRIM(`status`) = '' OR TRIM(`status`) NOT REGEXP '^[0-9]+$' OR CAST(TRIM(`status`) AS UNSIGNED) > 255
UNION ALL SELECT 'dorm_bed_assignment_record.operate_type', COUNT(*) FROM `dorm_bed_assignment_record` WHERE `operate_type` < 0 OR `operate_type` > 255;

UPDATE `sys_dict_data`
SET `is_default` = CASE WHEN UPPER(TRIM(`is_default`)) IN ('Y', '1') THEN '1' ELSE '0' END
WHERE `is_default` IS NULL OR `is_default` NOT IN ('0', '1');

ALTER TABLE `sys_dict_type`
    ADD COLUMN `status` tinyint unsigned NOT NULL DEFAULT 1 COMMENT '字典类型状态：1正常 0停用' AFTER `dict_type`;

ALTER TABLE `sys_dict_data`
    ADD COLUMN `dict_sort` smallint unsigned NOT NULL DEFAULT 0 COMMENT '字典排序' AFTER `dict_code`,
    MODIFY COLUMN `dict_label` varchar(100) NOT NULL DEFAULT '' COMMENT '字典标签',
    MODIFY COLUMN `dict_value` tinyint unsigned NOT NULL COMMENT '字典数值编码',
    MODIFY COLUMN `dict_type` varchar(100) NOT NULL DEFAULT '' COMMENT '字典类型',
    MODIFY COLUMN `is_default` tinyint unsigned NOT NULL DEFAULT 0 COMMENT '是否默认：1是 0否',
    MODIFY COLUMN `dict_status` tinyint unsigned NOT NULL DEFAULT 1 COMMENT '字典数据状态：1正常 0停用',
    ADD UNIQUE INDEX `uk_sys_dict_data_type_value` (`dict_type`, `dict_value`),
    ADD INDEX `idx_sys_dict_data_query` (`dict_type`, `dict_status`, `dict_sort`, `dict_code`);

ALTER TABLE `sys_user` MODIFY COLUMN `sex` tinyint unsigned NULL DEFAULT 0 COMMENT '用户性别：0男 1女 2保密';
ALTER TABLE `sys_user` MODIFY COLUMN `user_status` tinyint unsigned NULL DEFAULT 0 COMMENT '账号状态：0正常 1封禁 2删除';
ALTER TABLE `sys_role` MODIFY COLUMN `role_status` tinyint unsigned NOT NULL DEFAULT 1 COMMENT '角色状态：1正常 0停用';
ALTER TABLE `sys_dept` MODIFY COLUMN `status` tinyint unsigned NOT NULL DEFAULT 1 COMMENT '部门状态：1正常 0停用';
ALTER TABLE `leave_info` MODIFY COLUMN `leave_type` tinyint unsigned NOT NULL COMMENT '请假类型：1住宿请假 2课堂请假';
ALTER TABLE `leave_info` MODIFY COLUMN `approval_status` tinyint unsigned NOT NULL DEFAULT 0 COMMENT '审批状态：0待审批 1已通过 2已驳回 3已撤销';
ALTER TABLE `student` MODIFY COLUMN `academic_status` tinyint unsigned NULL DEFAULT NULL COMMENT '学籍状态：0未注册 1在籍 2保留学籍 3休学 4退学 5毕业 6结业 7肄业';
ALTER TABLE `teacher` MODIFY COLUMN `position_status` tinyint unsigned NULL DEFAULT NULL COMMENT '职位状态：0在职 1停职 2离职';
ALTER TABLE `staff` MODIFY COLUMN `position_status` tinyint unsigned NULL DEFAULT NULL COMMENT '职位状态：0在职 1停职 2离职';
ALTER TABLE `dorm_building` MODIFY COLUMN `building_gender` tinyint unsigned NOT NULL DEFAULT 0 COMMENT '楼栋性别限制：0未配置 1男生 2女生';
ALTER TABLE `dorm_building` MODIFY COLUMN `status` tinyint unsigned NOT NULL DEFAULT 0 COMMENT '楼栋状态：0正常 1维护中 2停用';
ALTER TABLE `dorm_room` MODIFY COLUMN `status` tinyint unsigned NOT NULL DEFAULT 0 COMMENT '房间状态：0正常 1维修中 2停用';
ALTER TABLE `dorm_bed` MODIFY COLUMN `status` tinyint unsigned NOT NULL DEFAULT 0 COMMENT '床位状态：0空闲 1已入住 2锁定 3维修';
ALTER TABLE `dorm_bed_assignment_record` MODIFY COLUMN `operate_type` tinyint unsigned NOT NULL COMMENT '操作类型：1学生自选 2自动分配 3管理员分配 4批量分配 5退宿 6调宿';

-- 使用稳定 dict_type 判重，不显式指定自增主键。
INSERT INTO `sys_dict_type` (`dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `remark`)
SELECT source.dict_name, source.dict_type, 1, 'system', NOW(), source.remark
FROM (
    SELECT '通用启停' dict_name, 'sys_normal_disable' dict_type, '全平台通用启停状态' remark
    UNION ALL SELECT '用户性别', 'sys_user_sex', '与 SexType 数值编码对齐'
    UNION ALL SELECT '用户状态', 'sys_user_status', '与 UserStatus 数值编码对齐'
    UNION ALL SELECT '请假类型', 'campus_leave_type', '与 LeaveType 数值编码对齐'
    UNION ALL SELECT '审批状态', 'campus_approval_status', '与 ApprovalStatus 数值编码对齐'
    UNION ALL SELECT '学籍状态', 'campus_academic_status', '学生学籍状态'
    UNION ALL SELECT '职位状态', 'campus_position_status', '教师及职工职位状态'
    UNION ALL SELECT '宿舍楼性别属性', 'dorm_building_gender', '宿舍楼入住性别限制'
    UNION ALL SELECT '宿舍资源状态', 'dorm_resource_status', '楼栋与房间通用资源状态'
    UNION ALL SELECT '宿舍床位状态', 'dorm_bed_status', '床位使用状态'
    UNION ALL SELECT '宿舍分配操作类型', 'dorm_assignment_operate_type', '床位分配记录操作类型'
) source
LEFT JOIN `sys_dict_type` target ON target.`dict_type` = source.dict_type
WHERE target.`dict_id` IS NULL;

-- 编码均为数值；英文仅用于稳定的 dict_type，不作为 dict_value。
INSERT INTO `sys_dict_data`
    (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `list_class`, `is_default`, `dict_status`, `create_by`, `create_time`)
SELECT source.dict_sort, source.dict_label, source.dict_value, source.dict_type,
       source.list_class, source.is_default, 1, 'system', NOW()
FROM (
    SELECT 0 dict_sort, '停用' dict_label, 0 dict_value, 'sys_normal_disable' dict_type, 'danger' list_class, 0 is_default
    UNION ALL SELECT 1, '正常', 1, 'sys_normal_disable', 'success', 1
    UNION ALL SELECT 0, '男', 0, 'sys_user_sex', 'primary', 1
    UNION ALL SELECT 1, '女', 1, 'sys_user_sex', 'danger', 0
    UNION ALL SELECT 2, '保密', 2, 'sys_user_sex', 'info', 0
    UNION ALL SELECT 0, '正常', 0, 'sys_user_status', 'success', 1
    UNION ALL SELECT 1, '封禁', 1, 'sys_user_status', 'warning', 0
    UNION ALL SELECT 2, '删除', 2, 'sys_user_status', 'danger', 0
    UNION ALL SELECT 1, '住宿请假', 1, 'campus_leave_type', 'primary', 1
    UNION ALL SELECT 2, '课堂请假', 2, 'campus_leave_type', 'info', 0
    UNION ALL SELECT 0, '待审批', 0, 'campus_approval_status', 'warning', 1
    UNION ALL SELECT 1, '已通过', 1, 'campus_approval_status', 'success', 0
    UNION ALL SELECT 2, '已驳回', 2, 'campus_approval_status', 'danger', 0
    UNION ALL SELECT 3, '已撤销', 3, 'campus_approval_status', 'info', 0
    UNION ALL SELECT 0, '未注册', 0, 'campus_academic_status', 'info', 1
    UNION ALL SELECT 1, '在籍', 1, 'campus_academic_status', 'success', 0
    UNION ALL SELECT 2, '保留学籍', 2, 'campus_academic_status', 'primary', 0
    UNION ALL SELECT 3, '休学', 3, 'campus_academic_status', 'warning', 0
    UNION ALL SELECT 4, '退学', 4, 'campus_academic_status', 'danger', 0
    UNION ALL SELECT 5, '毕业', 5, 'campus_academic_status', 'success', 0
    UNION ALL SELECT 6, '结业', 6, 'campus_academic_status', 'warning', 0
    UNION ALL SELECT 7, '肄业', 7, 'campus_academic_status', 'danger', 0
    UNION ALL SELECT 0, '在职', 0, 'campus_position_status', 'success', 1
    UNION ALL SELECT 1, '停职', 1, 'campus_position_status', 'warning', 0
    UNION ALL SELECT 2, '离职', 2, 'campus_position_status', 'info', 0
    UNION ALL SELECT 0, '未配置', 0, 'dorm_building_gender', 'info', 1
    UNION ALL SELECT 1, '男生', 1, 'dorm_building_gender', 'primary', 0
    UNION ALL SELECT 2, '女生', 2, 'dorm_building_gender', 'danger', 0
    UNION ALL SELECT 0, '正常', 0, 'dorm_resource_status', 'success', 1
    UNION ALL SELECT 1, '维护中', 1, 'dorm_resource_status', 'warning', 0
    UNION ALL SELECT 2, '停用', 2, 'dorm_resource_status', 'danger', 0
    UNION ALL SELECT 0, '空闲', 0, 'dorm_bed_status', 'success', 1
    UNION ALL SELECT 1, '已入住', 1, 'dorm_bed_status', 'warning', 0
    UNION ALL SELECT 2, '锁定', 2, 'dorm_bed_status', 'info', 0
    UNION ALL SELECT 3, '维修', 3, 'dorm_bed_status', 'danger', 0
    UNION ALL SELECT 1, '学生自选', 1, 'dorm_assignment_operate_type', 'primary', 1
    UNION ALL SELECT 2, '自动分配', 2, 'dorm_assignment_operate_type', 'success', 0
    UNION ALL SELECT 3, '管理员分配', 3, 'dorm_assignment_operate_type', 'primary', 0
    UNION ALL SELECT 4, '批量分配', 4, 'dorm_assignment_operate_type', 'success', 0
    UNION ALL SELECT 5, '退宿', 5, 'dorm_assignment_operate_type', 'warning', 0
    UNION ALL SELECT 6, '调宿', 6, 'dorm_assignment_operate_type', 'info', 0
) source
LEFT JOIN `sys_dict_data` target
       ON target.`dict_type` = source.dict_type AND target.`dict_value` = source.dict_value
WHERE target.`dict_code` IS NULL;
