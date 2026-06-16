/*
 Source Host           : 192.168.88.6:3306
 Source Schema         : campus

 Target Server Type    : MySQL
 File Encoding         : 65001
*/
DROP DATABASE IF EXISTS campus;
CREATE DATABASE campus CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE campus;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for dorm_assignment_batch
-- ----------------------------
DROP TABLE IF EXISTS `dorm_assignment_batch`;
CREATE TABLE `dorm_assignment_batch`  (
  `batch_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '分配批次ID',
  `tenant_id` bigint(0) NULL DEFAULT NULL COMMENT '租户ID，本轮等同学校ID',
  `batch_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '批次号',
  `batch_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '批次名称',
  `grade` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '年级',
  `student_count` int(0) NOT NULL DEFAULT 0 COMMENT '待分配学生数',
  `bed_count` int(0) NOT NULL DEFAULT 0 COMMENT '可用床位数',
  `success_count` int(0) NOT NULL DEFAULT 0 COMMENT '成功分配数',
  `strategy` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '分配策略',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '批次状态',
  `operate_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作人',
  `operate_time` datetime(0) NULL DEFAULT NULL COMMENT '操作时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`batch_id`) USING BTREE,
  UNIQUE INDEX `uk_dorm_assignment_batch_no`(`batch_no`) USING BTREE,
  INDEX `idx_dorm_assignment_batch_tenant`(`tenant_id`, `operate_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '宿舍自动分配批次表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dorm_assignment_batch
-- ----------------------------

-- ----------------------------
-- Table structure for dorm_assignment_batch_bed
-- ----------------------------
DROP TABLE IF EXISTS `dorm_assignment_batch_bed`;
CREATE TABLE `dorm_assignment_batch_bed`  (
  `batch_id` bigint(0) NOT NULL COMMENT '分配批次ID',
  `tenant_id` bigint(0) NULL DEFAULT NULL COMMENT '租户ID，本轮等同学校ID',
  `bed_id` bigint(0) NOT NULL COMMENT '床位ID',
  PRIMARY KEY (`batch_id`, `bed_id`) USING BTREE,
  INDEX `idx_dorm_assignment_batch_bed_tenant`(`tenant_id`, `bed_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '宿舍自动分配批次床位范围表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dorm_assignment_batch_bed
-- ----------------------------

-- ----------------------------
-- Table structure for dorm_assignment_batch_student
-- ----------------------------
DROP TABLE IF EXISTS `dorm_assignment_batch_student`;
CREATE TABLE `dorm_assignment_batch_student`  (
  `batch_id` bigint(0) NOT NULL COMMENT '分配批次ID',
  `tenant_id` bigint(0) NULL DEFAULT NULL COMMENT '租户ID，本轮等同学校ID',
  `student_id` bigint(0) NOT NULL COMMENT '学生账号ID',
  `student_identity_id` bigint(0) NULL DEFAULT NULL COMMENT '学生身份ID',
  PRIMARY KEY (`batch_id`, `student_id`) USING BTREE,
  INDEX `idx_dorm_assignment_batch_student_tenant`(`tenant_id`, `student_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '宿舍自动分配批次学生范围表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dorm_assignment_batch_student
-- ----------------------------

-- ----------------------------
-- Table structure for dorm_bed
-- ----------------------------
DROP TABLE IF EXISTS `dorm_bed`;
CREATE TABLE `dorm_bed`  (
  `bed_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '床位ID',
  `room_id` bigint(0) NOT NULL COMMENT '所属房间ID',
  `bed_no` int(0) NOT NULL COMMENT '床位号',
  `student_id` bigint(0) NULL DEFAULT NULL COMMENT '历史兼容字段，不作为当前入住事实来源',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '床位状态：0空闲 1已入住 2锁定 3维修',
  `self_select_enabled` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '是否开放学生自选：0关闭 1开放',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '删除标志：0存在 2删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`bed_id`) USING BTREE,
  UNIQUE INDEX `uk_dorm_bed_no`(`room_id`, `bed_no`) USING BTREE,
  INDEX `idx_dorm_bed_room`(`room_id`) USING BTREE,
  INDEX `idx_dorm_bed_status`(`status`, `del_flag`) USING BTREE,
  INDEX `idx_dorm_bed_self_select`(`self_select_enabled`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '宿舍床位表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dorm_bed
-- ----------------------------

-- ----------------------------
-- Table structure for dorm_bed_assignment_record
-- ----------------------------
DROP TABLE IF EXISTS `dorm_bed_assignment_record`;
CREATE TABLE `dorm_bed_assignment_record`  (
  `record_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '分配记录ID',
  `student_id` bigint(0) NOT NULL COMMENT '学生账号ID',
  `tenant_id` bigint(0) NULL DEFAULT NULL COMMENT '租户ID，本轮等同学校ID',
  `student_identity_id` bigint(0) NULL DEFAULT NULL COMMENT '学生身份ID',
  `operate_type` tinyint(0) NOT NULL COMMENT '操作类型：1学生自选，2自动分配，3管理员分配，4批量分配，5退宿，6调宿',
  `batch_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '分配批次号',
  `from_bed_id` bigint(0) NULL DEFAULT NULL COMMENT '原床位ID',
  `to_bed_id` bigint(0) NULL DEFAULT NULL COMMENT '目标床位ID',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '原因，允许为空',
  `operate_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '操作人',
  `operate_time` datetime(0) NOT NULL COMMENT '操作时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`record_id`) USING BTREE,
  INDEX `idx_dorm_record_student`(`student_id`) USING BTREE,
  INDEX `idx_dorm_record_identity`(`student_identity_id`) USING BTREE,
  INDEX `idx_dorm_record_tenant_time`(`tenant_id`, `operate_time`) USING BTREE,
  INDEX `idx_dorm_record_batch`(`batch_no`) USING BTREE,
  INDEX `idx_dorm_record_type`(`operate_type`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '宿舍床位分配记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dorm_bed_assignment_record
-- ----------------------------

-- ----------------------------
-- Table structure for dorm_bed_occupancy
-- ----------------------------
DROP TABLE IF EXISTS `dorm_bed_occupancy`;
CREATE TABLE `dorm_bed_occupancy`  (
  `occupancy_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '入住关系ID',
  `tenant_id` bigint(0) NOT NULL COMMENT '租户ID，本轮等同学校ID',
  `bed_id` bigint(0) NOT NULL COMMENT '床位ID',
  `student_identity_id` bigint(0) NOT NULL COMMENT '学生身份ID',
  `student_user_id` bigint(0) NOT NULL COMMENT '学生账号ID',
  `check_in_time` datetime(0) NOT NULL COMMENT '入住时间',
  `source_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '入住来源类型',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`occupancy_id`) USING BTREE,
  UNIQUE INDEX `uk_dorm_occupancy_bed`(`bed_id`) USING BTREE,
  UNIQUE INDEX `uk_dorm_occupancy_student_identity`(`student_identity_id`) USING BTREE,
  INDEX `idx_dorm_occupancy_tenant`(`tenant_id`) USING BTREE,
  INDEX `idx_dorm_occupancy_student_user`(`student_user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '宿舍床位当前入住关系表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dorm_bed_occupancy
-- ----------------------------

-- ----------------------------
-- Table structure for dorm_building
-- ----------------------------
DROP TABLE IF EXISTS `dorm_building`;
CREATE TABLE `dorm_building`  (
  `building_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '楼栋ID',
  `university_id` bigint(0) NOT NULL COMMENT '所属学校ID，本轮等同租户ID',
  `campus_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '校区名称',
  `building_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '楼栋名称',
  `building_gender` int(0) NOT NULL DEFAULT 0 COMMENT '楼栋性别限制：0未配置 1男生 2女生',
  `total_floors` int(0) NULL DEFAULT NULL COMMENT '总楼层数',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '楼栋状态：0正常 1停用',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '删除标志：0存在 2删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`building_id`) USING BTREE,
  INDEX `idx_dorm_building_university`(`university_id`) USING BTREE,
  INDEX `idx_dorm_building_status`(`status`, `del_flag`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '宿舍楼栋表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dorm_building
-- ----------------------------

-- ----------------------------
-- Table structure for dorm_room
-- ----------------------------
DROP TABLE IF EXISTS `dorm_room`;
CREATE TABLE `dorm_room`  (
  `room_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '房间ID',
  `building_id` bigint(0) NOT NULL COMMENT '所属楼栋ID',
  `floor_num` int(0) NOT NULL COMMENT '楼层号',
  `room_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '房间号',
  `room_type` int(0) NOT NULL COMMENT '房间容量/几人间',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '房间状态：0正常 1维修中 2停用',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '删除标志：0存在 2删除',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`room_id`) USING BTREE,
  UNIQUE INDEX `uk_dorm_room_no`(`building_id`, `room_no`) USING BTREE,
  INDEX `idx_dorm_room_building_floor`(`building_id`, `floor_num`) USING BTREE,
  INDEX `idx_dorm_room_status`(`status`, `del_flag`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '宿舍房间表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dorm_room
-- ----------------------------

-- ----------------------------
-- Table structure for dorm_self_select_rule
-- ----------------------------
DROP TABLE IF EXISTS `dorm_self_select_rule`;
CREATE TABLE `dorm_self_select_rule`  (
  `rule_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '自选规则ID',
  `tenant_id` bigint(0) NOT NULL COMMENT '租户ID，本轮等同学校ID',
  `rule_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '规则名称',
  `grade` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '年级',
  `institute_id` bigint(0) NOT NULL COMMENT '学院ID',
  `major_id` bigint(0) NOT NULL COMMENT '专业ID',
  `start_time` datetime(0) NOT NULL COMMENT '开始时间',
  `end_time` datetime(0) NOT NULL COMMENT '结束时间',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`rule_id`) USING BTREE,
  INDEX `idx_dorm_self_rule_scope`(`tenant_id`, `grade`, `institute_id`, `major_id`, `start_time`, `end_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '宿舍自选规则表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dorm_self_select_rule
-- ----------------------------

-- ----------------------------
-- Table structure for dorm_self_select_rule_building
-- ----------------------------
DROP TABLE IF EXISTS `dorm_self_select_rule_building`;
CREATE TABLE `dorm_self_select_rule_building`  (
  `rule_id` bigint(0) NOT NULL COMMENT '自选规则ID',
  `building_id` bigint(0) NOT NULL COMMENT '楼栋ID',
  PRIMARY KEY (`rule_id`, `building_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '宿舍自选规则楼栋范围表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dorm_self_select_rule_building
-- ----------------------------

-- ----------------------------
-- Table structure for dorm_self_select_rule_room
-- ----------------------------
DROP TABLE IF EXISTS `dorm_self_select_rule_room`;
CREATE TABLE `dorm_self_select_rule_room`  (
  `rule_id` bigint(0) NOT NULL COMMENT '自选规则ID',
  `room_id` bigint(0) NOT NULL COMMENT '房间ID',
  PRIMARY KEY (`rule_id`, `room_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '宿舍自选规则房间范围表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dorm_self_select_rule_room
-- ----------------------------

-- ----------------------------
-- Table structure for leave_info
-- ----------------------------
DROP TABLE IF EXISTS `leave_info`;
CREATE TABLE `leave_info`  (
  `leave_info_id` bigint(0) UNSIGNED NOT NULL AUTO_INCREMENT,
  `leave_type` varchar(4) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '请假类型：\"1\" 住宿请假 \"2\" 课堂请假',
  `start_time` datetime(0) NOT NULL,
  `end_time` datetime(0) NOT NULL,
  `emergency_contact` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '紧急联系人',
  `destination` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '去向',
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '请假理由',
  `attachment_urls` varchar(255) CHARACTER SET armscii8 COLLATE armscii8_general_ci NULL DEFAULT NULL COMMENT '请假附件列表',
  `approver` bigint(0) NOT NULL,
  `approval_status` varchar(4) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '审批状态 \"0\" 待审批 \"1\" 通过 ”2“ 驳回',
  `approval_time` datetime(0) NULL DEFAULT NULL,
  `createTime` datetime(0) NOT NULL ON UPDATE CURRENT_TIMESTAMP(0),
  `applicant` bigint(20) UNSIGNED ZEROFILL NOT NULL DEFAULT 00000000000000000000 COMMENT '申请人userId',
  PRIMARY KEY (`leave_info_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of leave_info
-- ----------------------------

-- ----------------------------
-- Table structure for staff
-- ----------------------------
DROP TABLE IF EXISTS `staff`;
CREATE TABLE `staff`  (
  `staff_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '职工ID',
  `user_id` bigint(0) NOT NULL COMMENT '账号ID',
  `identity_id` bigint(0) NOT NULL COMMENT '身份ID',
  `tenant_id` bigint(0) NOT NULL COMMENT '租户ID，本轮使用学校ID',
  `staff_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '职工编号',
  `staff_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '职工姓名',
  `university_id` bigint(0) NOT NULL COMMENT '所属学校ID',
  `dept_id` bigint(0) NULL DEFAULT NULL COMMENT '所属部门ID，可为空',
  `staff_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '职工类型',
  `position` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '岗位',
  `position_status` int(0) NULL DEFAULT NULL COMMENT '职位状态',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`staff_id`) USING BTREE,
  UNIQUE INDEX `uk_staff_no_tenant`(`tenant_id`, `staff_no`) USING BTREE,
  UNIQUE INDEX `uk_staff_identity`(`identity_id`) USING BTREE,
  INDEX `idx_staff_user`(`user_id`) USING BTREE,
  INDEX `idx_staff_tenant_type`(`tenant_id`, `staff_type`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '职工表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of staff
-- ----------------------------

-- ----------------------------
-- Table structure for student
-- ----------------------------
DROP TABLE IF EXISTS `student`;
CREATE TABLE `student`  (
  `user_id` bigint(0) NOT NULL COMMENT '用户ID,逻辑外键',
  `identity_id` bigint(0) NULL DEFAULT NULL COMMENT '身份ID',
  `tenant_id` bigint(0) NULL DEFAULT NULL COMMENT '租户ID，本轮使用学校ID',
  `student_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '学号',
  `student_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '姓名',
  `university_id` bigint(0) NULL DEFAULT NULL COMMENT '学校代码',
  `institute_id` bigint(0) NULL DEFAULT NULL COMMENT '学院代码',
  `major_id` bigint(0) NULL DEFAULT NULL COMMENT '专业代码',
  `class_id` bigint(0) NULL DEFAULT NULL COMMENT '班级代码',
  `current_grade` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '当前年级',
  `admit_time` datetime(0) NULL DEFAULT NULL COMMENT '入学时间',
  `graduate_time` datetime(0) NULL DEFAULT NULL COMMENT '毕业时间',
  `political_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '政治面貌',
  `ethnic` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '民族',
  `academic_status` int(0) NULL DEFAULT NULL COMMENT '学籍状态（0未注册、1在籍、2保留学籍、3休学、4退学、5毕业、6结业、7肄业） 数据字典',
  `high_school` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '高中',
  `home_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '家庭住址',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`user_id`) USING BTREE,
  INDEX `idx_student_id`(`student_id`) USING BTREE,
  INDEX `idx_student_name`(`student_name`) USING BTREE,
  INDEX `idx_university_id`(`university_id`) USING BTREE,
  INDEX `idx_institute_id`(`institute_id`) USING BTREE,
  INDEX `idx_major_id`(`major_id`) USING BTREE,
  INDEX `idx_class_id`(`class_id`) USING BTREE,
  INDEX `idx_current_grade`(`current_grade`) USING BTREE,
  INDEX `idx_academic_status`(`academic_status`) USING BTREE,
  INDEX `idx_student_identity`(`identity_id`) USING BTREE,
  INDEX `idx_student_tenant`(`tenant_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '学生表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of student
-- ----------------------------

-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept`  (
  `dept_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '部门id',
  `parent_id` bigint(0) NOT NULL DEFAULT 0 COMMENT '父部门id',
  `level` int(0) NULL DEFAULT NULL,
  `dept_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '部门名称',
  `leader` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '负责人',
  `phone` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系电话',
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `website` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '院校官网',
  `status` char(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '1' COMMENT '部门状态 0停用,1正常',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '删除标志（0代表存在 1代表删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`dept_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '院校表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dept
-- ----------------------------
INSERT INTO `sys_dept` VALUES (1, 0, 1, '南京工程大学', NULL, NULL, NULL, NULL, '1', '0', '', '2025-04-28 13:08:24', '', NULL, NULL);
INSERT INTO `sys_dept` VALUES (2, 0, 1, '南京艺术测试学院', NULL, NULL, NULL, NULL, '1', '1', '', '2025-05-09 19:38:58', '', NULL, NULL);
INSERT INTO `sys_dept` VALUES (3, 1, 2, '计算机工程学院', '刘嘻嘻', '', '', NULL, '1', '0', '', '2025-05-14 14:08:44', '', NULL, '');
INSERT INTO `sys_dept` VALUES (4, 3, 3, '计算机科学与技术', '', '', '', NULL, '1', '0', '', NULL, '', NULL, '');
INSERT INTO `sys_dept` VALUES (5, 0, 1, '南京测试大学', '', '', '', NULL, '1', '0', '', NULL, '', NULL, '');

-- ----------------------------
-- Table structure for sys_dict_data
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_data`;
CREATE TABLE `sys_dict_data`  (
  `dict_code` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '字典编码',
  `dict_label` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '字典标签',
  `dict_value` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '字典键值',
  `dict_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '字典类型',
  `css_class` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '样式属性（其他样式扩展）',
  `list_class` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '表格回显样式',
  `is_default` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'N' COMMENT '是否默认（Y是 N否）',
  `dict_status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '状态（1正常 0停用）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`dict_code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '字典数据表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dict_data
-- ----------------------------

-- ----------------------------
-- Table structure for sys_dict_type
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_type`;
CREATE TABLE `sys_dict_type`  (
  `dict_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '字典主键',
  `dict_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '字典名称',
  `dict_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '字典类型',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`dict_id`) USING BTREE,
  UNIQUE INDEX `dict_type`(`dict_type`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '字典类型表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dict_type
-- ----------------------------

-- ----------------------------
-- Table structure for sys_identity_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_identity_role`;
CREATE TABLE `sys_identity_role`  (
  `identity_id` bigint(0) NOT NULL COMMENT '身份ID',
  `tenant_id` bigint(0) NULL DEFAULT NULL COMMENT '租户ID',
  `user_id` bigint(0) NOT NULL COMMENT '账号ID',
  `role_id` bigint(0) NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`identity_id`, `role_id`) USING BTREE,
  INDEX `idx_identity_role_user`(`user_id`) USING BTREE,
  INDEX `idx_identity_role_tenant`(`tenant_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '身份和角色关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_identity_role
-- ----------------------------
INSERT INTO `sys_identity_role` VALUES (1, NULL, 1, 1);

-- ----------------------------
-- Table structure for sys_login_info
-- ----------------------------
DROP TABLE IF EXISTS `sys_login_info`;
CREATE TABLE `sys_login_info`  (
  `info_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '访问ID',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户ID',
  `login_ip` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '登录IP地址',
  `login_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '登录地点',
  `browser` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '浏览器类型',
  `os` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '操作系统',
  `login_status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '登录状态（0成功 1失败）',
  `msg` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '提示消息',
  `login_time` datetime(0) NULL DEFAULT NULL COMMENT '访问时间',
  PRIMARY KEY (`info_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_login_time`(`login_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统登录记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_login_info
-- ----------------------------
INSERT INTO `sys_login_info` VALUES (1, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '0', '登录成功', '2026-03-11 16:22:00');
INSERT INTO `sys_login_info` VALUES (2, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '0', '登录成功', '2026-05-24 22:19:02');
INSERT INTO `sys_login_info` VALUES (3, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '0', '退出成功', '2026-05-24 23:45:53');
INSERT INTO `sys_login_info` VALUES (4, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '1', '验证码错误,应为K3tXO,提交为K3txc', '2026-05-24 23:46:10');
INSERT INTO `sys_login_info` VALUES (5, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '0', '登录成功', '2026-05-24 23:46:18');
INSERT INTO `sys_login_info` VALUES (6, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '0', '退出成功', '2026-05-25 00:06:25');
INSERT INTO `sys_login_info` VALUES (7, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '0', '登录成功', '2026-05-28 22:28:07');
INSERT INTO `sys_login_info` VALUES (8, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '0', '登录成功', '2026-05-29 12:14:14');
INSERT INTO `sys_login_info` VALUES (9, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '1', '验证码错误，应为6CCdm，提交为6CCdn', '2026-05-29 23:04:39');
INSERT INTO `sys_login_info` VALUES (10, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '0', '登录成功', '2026-05-29 23:04:51');
INSERT INTO `sys_login_info` VALUES (11, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '0', '退出成功', '2026-05-29 23:05:56');
INSERT INTO `sys_login_info` VALUES (12, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '0', '登录成功', '2026-05-29 23:06:23');
INSERT INTO `sys_login_info` VALUES (13, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '0', '退出成功', '2026-05-29 23:06:39');
INSERT INTO `sys_login_info` VALUES (14, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '0', '登录成功', '2026-05-29 23:07:11');
INSERT INTO `sys_login_info` VALUES (15, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '0', '退出成功', '2026-05-29 23:44:54');
INSERT INTO `sys_login_info` VALUES (16, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '1', '验证码错误，应为NYhEl，提交为myhei', '2026-05-29 23:45:12');
INSERT INTO `sys_login_info` VALUES (17, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '1', '验证码错误，应为fO68l，提交为fc68i', '2026-05-29 23:45:30');
INSERT INTO `sys_login_info` VALUES (18, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '0', '登录成功', '2026-05-29 23:45:37');
INSERT INTO `sys_login_info` VALUES (19, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '0', '退出成功', '2026-05-30 00:00:22');
INSERT INTO `sys_login_info` VALUES (20, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '1', '验证码错误，应为OBjht，提交为cbjht', '2026-05-30 00:00:39');
INSERT INTO `sys_login_info` VALUES (21, 1, '127.0.0.1', '内网IP', 'Chrome 14', 'Windows 10', '0', '登录成功', '2026-05-30 00:01:02');

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`  (
  `menu_id` bigint(0) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '菜单名称',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '#' COMMENT '菜单图标',
  `order_num` int(0) NULL DEFAULT 0 COMMENT '显示顺序',
  `perms` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限标识',
  `parent_id` bigint(0) NULL DEFAULT 0 COMMENT '父菜单ID',
  `component` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '组件路径',
  `router_path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '路由地址',
  `menu_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F按钮）',
  `menu_status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
  `is_cache` int(0) NULL DEFAULT 0 COMMENT '是否缓存（0缓存 1不缓存）',
  `route_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '路由名称',
  `query_param` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '路由参数',
  `is_frame` int(0) NULL DEFAULT 1 COMMENT '是否为外链（0是 1否）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 77 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜单权限表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu` VALUES (1, '系统管理', 'system', 1, '', 0, '', 'system', 'M', '0', 0, '', NULL, 1, '', '2025-04-13 23:10:42', '', '2025-04-11 15:39:38', '');
INSERT INTO `sys_menu` VALUES (2, '系统监控', 'monitor', 2, '', 0, '', 'monitor', 'M', '0', 0, '', NULL, 1, '', '2025-04-13 23:10:42', '', '2025-03-07 16:22:19', '');
INSERT INTO `sys_menu` VALUES (3, '校园业务', 'campus', 3, '', 0, '', 'campus', 'M', '0', 0, '', '', 1, '', '2025-04-13 23:10:43', '', NULL, '校园业务管理菜单');
INSERT INTO `sys_menu` VALUES (4, '用户管理', 'user-manage', 1, 'system:user:list', 1, 'system/user/index', 'user', 'C', '0', 0, '', '', 1, '', '2025-04-13 23:10:42', '', NULL, '用户管理菜单');
INSERT INTO `sys_menu` VALUES (5, '角色管理', 'peoples', 2, 'system:role:list', 1, 'system/role/index', 'role', 'C', '0', 0, '', '', 1, '', '2025-04-13 23:10:42', '', NULL, '角色管理菜单');
INSERT INTO `sys_menu` VALUES (6, '菜单管理', 'tree-table', 3, 'system:menu:list', 1, 'system/menu/index', 'menu', 'C', '0', 0, '', '', 1, '', '2025-04-13 23:10:42', '', NULL, '菜单管理菜单');
INSERT INTO `sys_menu` VALUES (7, '部门管理', 'tree', 4, 'system:dept:list', 1, 'system/dept/index', 'dept', 'C', '0', 0, '', '', 1, '', '2025-04-13 23:10:42', '', NULL, '部门管理菜单');
INSERT INTO `sys_menu` VALUES (8, '字典管理', 'dict', 5, 'system:dict:list', 1, 'system/dict/index', 'dict', 'C', '0', 0, '', '', 1, '', '2025-04-13 23:10:42', '', NULL, '字典管理菜单');
INSERT INTO `sys_menu` VALUES (9, '操作日志', 'form', 1, 'monitor:operatelog:list', 2, 'monitor/operlog/index', 'operlog', 'C', '0', 0, '', '', 1, '', '2025-04-13 23:10:43', '', NULL, '操作日志菜单');
INSERT INTO `sys_menu` VALUES (10, '登录日志', 'logininfor', 2, 'monitor:logininfo:list', 2, 'monitor/logininfo/index', 'logininfo', 'C', '0', 0, '', '', 1, '', '2025-04-13 23:10:43', '', NULL, '登录日志菜单');
INSERT INTO `sys_menu` VALUES (11, '在线用户', 'online', 3, 'monitor:online:list', 2, 'monitor/online/index', 'online', 'C', '0', 0, '', '', 1, '', '2025-04-13 23:10:43', '', NULL, '在线用户菜单');
INSERT INTO `sys_menu` VALUES (12, '教师管理', 'teacher_manage', 1, 'campus:teacher:list', 3, 'campus/teacher/index', 'teacher', 'C', '0', 0, '', '', 1, '', '2025-04-13 23:10:44', '', NULL, '教师信息管理菜单');
INSERT INTO `sys_menu` VALUES (13, '学生管理', 'student_manage', 2, 'campus:student:list', 3, 'campus/student/index', 'student', 'C', '0', 0, '', '', 1, '', '2025-04-13 23:10:44', '', NULL, '学生信息管理菜单');
INSERT INTO `sys_menu` VALUES (14, '用户新增', '#', 1, 'system:user:add', 4, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:43', '', NULL, '');
INSERT INTO `sys_menu` VALUES (15, '用户注销', '#', 2, 'system:user:remove', 4, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:44', '', NULL, '');
INSERT INTO `sys_menu` VALUES (16, '用户修改', '#', 3, 'system:user:edit', 4, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:44', '', NULL, '');
INSERT INTO `sys_menu` VALUES (17, '用户查询', '#', 4, 'system:user:query', 4, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:43', '', NULL, '');
INSERT INTO `sys_menu` VALUES (18, '重置密码', '#', 5, 'system:user:reset', 4, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:44', '', NULL, '');
INSERT INTO `sys_menu` VALUES (19, '用户封禁', '#', 6, 'system:user:ban', 4, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:44', '', NULL, '');
INSERT INTO `sys_menu` VALUES (20, '用户恢复', '#', 7, 'system:user:recover', 4, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (21, '分配角色', '#', 8, 'system:user:grant', 4, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:44', '', NULL, '');
INSERT INTO `sys_menu` VALUES (22, '角色新增', '#', 1, 'system:role:add', 5, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (23, '角色删除', '#', 2, 'system:role:remove', 5, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (24, '角色修改', '#', 3, 'system:role:edit', 5, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (25, '角色查询', '#', 4, 'system:role:query', 5, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (26, '分配权限', '#', 5, 'system:role:grant', 5, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (27, '解绑用户', '#', 6, 'system:role:unbind', 5, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (28, '菜单新增', '#', 1, 'system:menu:add', 6, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:46', '', NULL, '');
INSERT INTO `sys_menu` VALUES (29, '菜单删除', '#', 2, 'system:menu:remove', 6, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:46', '', NULL, '');
INSERT INTO `sys_menu` VALUES (30, '菜单修改', '#', 3, 'system:menu:edit', 6, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:46', '', NULL, '');
INSERT INTO `sys_menu` VALUES (31, '菜单查询', '#', 4, 'system:menu:query', 6, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:45', '', NULL, '');
INSERT INTO `sys_menu` VALUES (32, '部门新增', '#', 1, 'system:dept:add', 7, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:46', '', NULL, '');
INSERT INTO `sys_menu` VALUES (33, '部门删除', '#', 2, 'system:dept:remove', 7, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:47', '', NULL, '');
INSERT INTO `sys_menu` VALUES (34, '部门修改', '#', 3, 'system:dept:edit', 7, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:46', '', NULL, '');
INSERT INTO `sys_menu` VALUES (35, '部门查询', '#', 4, 'system:dept:query', 7, '', '', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:46', '', NULL, '');
INSERT INTO `sys_menu` VALUES (36, '字典新增', '#', 1, 'system:dict:add', 8, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:47', '', NULL, '');
INSERT INTO `sys_menu` VALUES (37, '字典删除', '#', 2, 'system:dict:remove', 8, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:47', '', NULL, '');
INSERT INTO `sys_menu` VALUES (38, '字典修改', '#', 3, 'system:dict:edit', 8, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:47', '', NULL, '');
INSERT INTO `sys_menu` VALUES (39, '字典查询', '#', 4, 'system:dict:query', 8, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:47', '', NULL, '');
INSERT INTO `sys_menu` VALUES (40, '操作删除', '#', 1, 'monitor:operatelog:remove', 9, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:48', '', NULL, '');
INSERT INTO `sys_menu` VALUES (41, '操作查询', '#', 2, 'monitor:operatelog:list', 9, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:47', '', NULL, '');
INSERT INTO `sys_menu` VALUES (42, '登录删除', '#', 1, 'monitor:logininfo:remove', 10, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:48', '', NULL, '');
INSERT INTO `sys_menu` VALUES (43, '登录查询', '#', 2, 'monitor:logininfo:query', 10, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:48', '', NULL, '');
INSERT INTO `sys_menu` VALUES (44, '在线查询', '#', 1, 'monitor:online:query', 11, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:48', '', NULL, '');
INSERT INTO `sys_menu` VALUES (45, '批量强退', '#', 2, 'monitor:online:batchLogout', 11, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:49', '', NULL, '');
INSERT INTO `sys_menu` VALUES (46, '单条强退', '#', 3, 'monitor:online:forceLogout', 11, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:49', '', NULL, '');
INSERT INTO `sys_menu` VALUES (47, '教师新增', '#', 1, 'campus:teacher:add', 12, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:48', '', NULL, '');
INSERT INTO `sys_menu` VALUES (48, '教师删除', '#', 2, 'campus:teacher:remove', 12, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:48', '', NULL, '');
INSERT INTO `sys_menu` VALUES (49, '教师修改', '#', 3, 'campus:teacher:edit', 12, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:48', '', NULL, '');
INSERT INTO `sys_menu` VALUES (50, '教师查询', '#', 4, 'campus:teacher:query', 12, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:48', '', NULL, '');
INSERT INTO `sys_menu` VALUES (51, '学生新增', '#', 1, 'campus:student:add', 13, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:48', '', NULL, '');
INSERT INTO `sys_menu` VALUES (52, '学生批量', '#', 2, 'campus:student:add', 13, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:48', '', NULL, '');
INSERT INTO `sys_menu` VALUES (53, '学生删除', '#', 3, 'campus:student:remove', 13, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:48', '', NULL, '');
INSERT INTO `sys_menu` VALUES (54, '学生修改', '#', 4, 'campus:student:edit', 13, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:48', '', NULL, '');
INSERT INTO `sys_menu` VALUES (55, '学生查询', '#', 5, 'campus:student:query', 13, '', ' ', 'F', '0', 0, '', '', 1, '', '2025-04-13 23:10:48', '', NULL, '');
INSERT INTO `sys_menu` VALUES (56, '导出学生', '', 0, 'campus:student:export', 13, '', '', 'F', '0', 0, '', '', 1, '', NULL, '', NULL, '');
INSERT INTO `sys_menu` VALUES (57, '宿舍管理', 'house', 3, '', 3, 'ParentView', 'dorm', 'M', '0', 0, 'Dorm', '', 1, '', '2026-05-29 23:58:20', '', NULL, '宿舍管理父菜单');
INSERT INTO `sys_menu` VALUES (58, '公寓管理', 'building', 1, 'dorm:building:list', 57, 'campus/dorm/apartment/index', 'apartment', 'C', '0', 0, 'DormApartment', '', 1, '', '2026-05-29 23:58:20', '', NULL, '公寓楼栋、房间、床位管理');
INSERT INTO `sys_menu` VALUES (59, '楼栋新增', '#', 1, 'dorm:building:add', 58, '', '#', 'F', '0', 0, '', '', 1, '', '2026-05-29 23:58:20', '', NULL, '');
INSERT INTO `sys_menu` VALUES (60, '楼栋修改', '#', 2, 'dorm:building:edit', 58, '', '#', 'F', '0', 0, '', '', 1, '', '2026-05-29 23:58:20', '', NULL, '');
INSERT INTO `sys_menu` VALUES (61, '楼栋删除', '#', 3, 'dorm:building:remove', 58, '', '#', 'F', '0', 0, '', '', 1, '', '2026-05-29 23:58:20', '', NULL, '');
INSERT INTO `sys_menu` VALUES (62, '房间查询', '#', 4, 'dorm:room:list', 58, '', '#', 'F', '0', 0, '', '', 1, '', '2026-05-29 23:58:20', '', NULL, '');
INSERT INTO `sys_menu` VALUES (63, '房间新增', '#', 5, 'dorm:room:add', 58, '', '#', 'F', '0', 0, '', '', 1, '', '2026-05-29 23:58:20', '', NULL, '');
INSERT INTO `sys_menu` VALUES (64, '房间修改', '#', 6, 'dorm:room:edit', 58, '', '#', 'F', '0', 0, '', '', 1, '', '2026-05-29 23:58:20', '', NULL, '');
INSERT INTO `sys_menu` VALUES (65, '房间删除', '#', 7, 'dorm:room:remove', 58, '', '#', 'F', '0', 0, '', '', 1, '', '2026-05-29 23:58:20', '', NULL, '');
INSERT INTO `sys_menu` VALUES (66, '床位查询', '#', 8, 'dorm:bed:list', 58, '', '#', 'F', '0', 0, '', '', 1, '', '2026-05-29 23:58:20', '', NULL, '');
INSERT INTO `sys_menu` VALUES (67, '床位新增', '#', 9, 'dorm:bed:add', 58, '', '#', 'F', '0', 0, '', '', 1, '', '2026-05-29 23:58:20', '', NULL, '');
INSERT INTO `sys_menu` VALUES (68, '床位修改', '#', 10, 'dorm:bed:edit', 58, '', '#', 'F', '0', 0, '', '', 1, '', '2026-05-29 23:58:20', '', NULL, '');
INSERT INTO `sys_menu` VALUES (69, '床位删除', '#', 11, 'dorm:bed:remove', 58, '', '#', 'F', '0', 0, '', '', 1, '', '2026-05-29 23:58:20', '', NULL, '');
INSERT INTO `sys_menu` VALUES (70, '自选规则', 'time', 2, 'dorm:self-select-rule:list', 57, 'campus/dorm/selfSelectRule/index', 'self-select-rule', 'C', '0', 0, 'DormSelfSelectRule', '', 1, '', '2026-05-29 23:58:20', '', NULL, '宿舍自选规则配置');
INSERT INTO `sys_menu` VALUES (71, '自动分配', 'operation', 3, 'dorm:assignment:list', 57, 'campus/dorm/assignment/index', 'assignment', 'C', '0', 0, 'DormAssignment', '', 1, '', '2026-05-29 23:58:20', '', NULL, '宿舍自动分配批次');
INSERT INTO `sys_menu` VALUES (72, '分配记录', 'list', 4, 'dorm:bed:record:list', 57, 'campus/dorm/record/index', 'record', 'C', '0', 0, 'DormAssignmentRecord', '', 1, '', '2026-05-29 23:58:20', '', NULL, '宿舍分配记录');
INSERT INTO `sys_menu` VALUES (73, '自选规则新增', '#', 1, 'dorm:self-select-rule:add', 70, '', '#', 'F', '0', 0, '', '', 1, '', '2026-05-29 23:58:20', '', NULL, '');
INSERT INTO `sys_menu` VALUES (74, '自选规则修改', '#', 2, 'dorm:self-select-rule:edit', 70, '', '#', 'F', '0', 0, '', '', 1, '', '2026-05-29 23:58:20', '', NULL, '');
INSERT INTO `sys_menu` VALUES (75, '自选规则删除', '#', 3, 'dorm:self-select-rule:remove', 70, '', '#', 'F', '0', 0, '', '', 1, '', '2026-05-29 23:58:20', '', NULL, '');
INSERT INTO `sys_menu` VALUES (76, '自动分配新增', '#', 1, 'dorm:assignment:add', 71, '', '#', 'F', '0', 0, '', '', 1, '', '2026-05-29 23:58:20', '', NULL, '');
INSERT INTO `sys_menu` VALUES (77, '自动分配导出', '#', 2, 'dorm:assignment:export', 71, '', '#', 'F', '0', 0, '', '', 1, '', '2026-05-29 23:58:20', '', NULL, '');

-- ----------------------------
-- Table structure for sys_operate_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_operate_log`;
CREATE TABLE `sys_operate_log`  (
  `operate_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '日志主键',
  `business_type` int(0) NULL DEFAULT 0 COMMENT '业务类型（0其它 1新增 2修改 3删除 4查询 5授权 6导出 7导入 8强退）数据字典',
  `method` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '方法名称',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '业务名称',
  `request_method` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '请求方式,PUT,POST,GET,DELETE',
  `operator_type` int(0) NULL DEFAULT 0 COMMENT '操作类别（0其它 1后台用户 2手机端用户）数据字典',
  `user_id` bigint(0) NOT NULL COMMENT '操作人员ID',
  `operate_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '请求URL',
  `operate_ip` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '主机地址',
  `operate_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '操作地点',
  `operate_param` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '请求参数',
  `json_result` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '返回参数',
  `operate_status` int(0) NULL DEFAULT 0 COMMENT '操作状态（0正常 1异常）',
  `error_msg` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '错误消息',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '操作时间',
  `cost_time` bigint(0) NULL DEFAULT 0 COMMENT '消耗时间',
  PRIMARY KEY (`operate_id`) USING BTREE,
  INDEX `idx_sys_op_log_bt`(`business_type`) USING BTREE,
  INDEX `idx_sys_op_log_s`(`operate_status`) USING BTREE,
  INDEX `idx_sys_op_log_ot`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 66 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '操作日志记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_operate_log
-- ----------------------------
INSERT INTO `sys_operate_log` VALUES (1, 4, 'com.lcx.campus.controller.DeptController.getDeptList()', '获取部门列表', 'POST', 1, 1, '/dept/getDeptList', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程测试大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-09 19:38:58\",\"delFlag\":\"0\",\"deptId\":2,\"deptName\":\"南京艺术测试学院\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-14 14:08:44\",\"delFlag\":\"0\",\"deptId\":3,\"deptName\":\"计算机工程学院\",\"email\":\"\",\"leader\":\"刘嘻嘻\",\"level\":2,\"parentId\":1,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":4,\"deptName\":\"计算机科学与技术\",\"email\":\"\",\"leader\":\"\",\"level\":3,\"parentId\":3,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-03-11 16:16:33', 23);
INSERT INTO `sys_operate_log` VALUES (2, 4, 'com.lcx.campus.controller.DeptController.treeSelect()', '获取部门选择菜单', 'GET', 1, 1, '/dept/treeSelect', '127.0.0.1', '内网IP', '{}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"计算机科学与技术\",\"value\":4}],\"disabled\":false,\"label\":\"计算机工程学院\",\"value\":3}],\"disabled\":false,\"label\":\"南京工程测试大学\",\"value\":1},{\"children\":[],\"disabled\":false,\"label\":\"南京艺术测试学院\",\"value\":2},{\"children\":[],\"disabled\":false,\"label\":\"南京测试大学\",\"value\":5}],\"message\":\"success\"}', 0, '', '2026-03-11 16:16:33', 24);
INSERT INTO `sys_operate_log` VALUES (3, 4, 'com.lcx.campus.controller.TeacherController.pageTeacherUser()', '查询教师用户列表', 'POST', 1, 1, '/teacher/pageTeacherUser', '127.0.0.1', '内网IP', '{\"pageNo\":1,\"pageSize\":10}', '{\"code\":200,\"data\":{\"list\":[],\"pages\":0,\"total\":0},\"message\":\"查询成功\"}', 0, '', '2026-03-11 16:16:33', 55);
INSERT INTO `sys_operate_log` VALUES (4, 4, 'com.lcx.campus.controller.DeptController.treeSelect()', '获取部门选择菜单', 'GET', 1, 1, '/dept/treeSelect', '127.0.0.1', '内网IP', '{}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"计算机科学与技术\",\"value\":4}],\"disabled\":false,\"label\":\"计算机工程学院\",\"value\":3}],\"disabled\":false,\"label\":\"南京工程测试大学\",\"value\":1},{\"children\":[],\"disabled\":false,\"label\":\"南京艺术测试学院\",\"value\":2},{\"children\":[],\"disabled\":false,\"label\":\"南京测试大学\",\"value\":5}],\"message\":\"success\"}', 0, '', '2026-03-11 16:16:34', 3);
INSERT INTO `sys_operate_log` VALUES (5, 4, 'com.lcx.campus.controller.DeptController.getDeptList()', '获取部门列表', 'POST', 1, 1, '/dept/getDeptList', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程测试大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-09 19:38:58\",\"delFlag\":\"0\",\"deptId\":2,\"deptName\":\"南京艺术测试学院\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-14 14:08:44\",\"delFlag\":\"0\",\"deptId\":3,\"deptName\":\"计算机工程学院\",\"email\":\"\",\"leader\":\"刘嘻嘻\",\"level\":2,\"parentId\":1,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":4,\"deptName\":\"计算机科学与技术\",\"email\":\"\",\"leader\":\"\",\"level\":3,\"parentId\":3,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-03-11 16:16:34', 3);
INSERT INTO `sys_operate_log` VALUES (6, 4, 'com.lcx.campus.controller.DeptController.getDeptList()', '获取部门列表', 'POST', 1, 1, '/dept/getDeptList', '127.0.0.1', '内网IP', '{\"children\":[],\"parentId\":0}', '{\"code\":200,\"data\":[{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程测试大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-09 19:38:58\",\"delFlag\":\"0\",\"deptId\":2,\"deptName\":\"南京艺术测试学院\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-03-11 16:16:34', 10);
INSERT INTO `sys_operate_log` VALUES (7, 4, 'com.lcx.campus.controller.StudentController.pageStudentUser()', '分页查询学生用户信息', 'POST', 1, 1, '/student/pageStudentUser', '127.0.0.1', '内网IP', '{\"pageNo\":1,\"pageSize\":10}', '{\"code\":200,\"data\":{\"list\":[],\"pages\":0,\"total\":0},\"message\":\"查询成功\"}', 0, '', '2026-03-11 16:16:34', 14);
INSERT INTO `sys_operate_log` VALUES (8, 4, 'com.lcx.campus.controller.UserOnlineController.getUserOnlinePage()', '获取在线用户分页列表', 'POST', 1, 1, '/user-online/getPageList', '127.0.0.1', '内网IP', '{\"pageNo\":1,\"pageSize\":10}', '{\"code\":200,\"data\":{\"list\":[{\"browser\":\"Chrome 14\",\"ipaddr\":\"127.0.0.1\",\"loginLocation\":\"内网IP\",\"loginTime\":1773216671097,\"os\":\"Windows 10\",\"tokenId\":\"0b63e146-8943-4d53-b81f-6da766fc9109\",\"userId\":1}],\"pages\":0,\"total\":1},\"message\":\"success\"}', 0, '', '2026-03-11 16:21:20', 34);
INSERT INTO `sys_operate_log` VALUES (9, 3, 'com.lcx.campus.controller.UserOnlineController.forceLogout()', '强制退出用户', 'DELETE', 1, 1, '/user-online/forceLogout/0b63e146-8943-4d53-b81f-6da766fc9109', '127.0.0.1', '内网IP', '\"0b63e146-8943-4d53-b81f-6da766fc9109\"', '{\"code\":200,\"message\":\"强制退出成功\"}', 0, '', '2026-03-11 16:21:29', 3);
INSERT INTO `sys_operate_log` VALUES (10, 4, 'com.lcx.campus.controller.UserOnlineController.getUserOnlinePage()', '获取在线用户分页列表', 'POST', 1, 1, '/user-online/getPageList', '127.0.0.1', '内网IP', '{\"pageNo\":1,\"pageSize\":10}', '{\"code\":200,\"data\":{\"list\":[{\"browser\":\"Chrome 14\",\"ipaddr\":\"127.0.0.1\",\"loginLocation\":\"内网IP\",\"loginTime\":1773217319921,\"os\":\"Windows 10\",\"tokenId\":\"a419879a-1de2-4f7c-bbf4-151eabc0dd15\",\"userId\":1}],\"pages\":0,\"total\":1},\"message\":\"success\"}', 0, '', '2026-03-11 16:24:52', 3);
INSERT INTO `sys_operate_log` VALUES (11, 0, 'com.lcx.campus.controller.FileUploadController.uploadAvatar()', '上传头像', 'POST', 1, 1, '/upload/avatar', '127.0.0.1', '内网IP', '', '{\"code\":200,\"data\":\"https://greet-freshman.oss-cn-shanghai.aliyuncs.com/upload/avatar/2026/03/11/69b12bcc19a4dc46cec80a2c\",\"message\":\"success\"}', 0, '', '2026-03-11 16:46:04', 316);
INSERT INTO `sys_operate_log` VALUES (12, 4, 'com.lcx.campus.controller.DeptController.selectDeptTreeList()', '获取部门树型列表', 'POST', 1, 1, '/dept/selectDeptTree', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":4,\"deptName\":\"计算机科学与技术\",\"email\":\"\",\"leader\":\"\",\"level\":3,\"parentId\":3,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"createBy\":\"\",\"createTime\":\"2025-05-14 14:08:44\",\"delFlag\":\"0\",\"deptId\":3,\"deptName\":\"计算机工程学院\",\"email\":\"\",\"leader\":\"刘嘻嘻\",\"level\":2,\"parentId\":1,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程测试大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-09 19:38:58\",\"delFlag\":\"0\",\"deptId\":2,\"deptName\":\"南京艺术测试学院\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-05-24 22:19:36', 19);
INSERT INTO `sys_operate_log` VALUES (13, 3, 'com.lcx.campus.controller.DeptController.deleteDept()', '部门删除', 'DELETE', 1, 1, '/dept/deleteDept/2', '127.0.0.1', '内网IP', '2', '{\"code\":200,\"message\":\"部门删除成功\"}', 0, '', '2026-05-24 22:19:41', 9);
INSERT INTO `sys_operate_log` VALUES (14, 4, 'com.lcx.campus.controller.DeptController.selectDeptTreeList()', '获取部门树型列表', 'POST', 1, 1, '/dept/selectDeptTree', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":4,\"deptName\":\"计算机科学与技术\",\"email\":\"\",\"leader\":\"\",\"level\":3,\"parentId\":3,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"createBy\":\"\",\"createTime\":\"2025-05-14 14:08:44\",\"delFlag\":\"0\",\"deptId\":3,\"deptName\":\"计算机工程学院\",\"email\":\"\",\"leader\":\"刘嘻嘻\",\"level\":2,\"parentId\":1,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程测试大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-05-24 22:19:41', 3);
INSERT INTO `sys_operate_log` VALUES (15, 4, 'com.lcx.campus.controller.DeptController.treeSelect()', '获取部门选择菜单', 'GET', 1, 1, '/dept/treeSelect', '127.0.0.1', '内网IP', '{}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"计算机科学与技术\",\"value\":4}],\"disabled\":false,\"label\":\"计算机工程学院\",\"value\":3}],\"disabled\":false,\"label\":\"南京工程测试大学\",\"value\":1},{\"children\":[],\"disabled\":false,\"label\":\"南京测试大学\",\"value\":5}],\"message\":\"success\"}', 0, '', '2026-05-24 22:19:47', 7);
INSERT INTO `sys_operate_log` VALUES (16, 2, 'com.lcx.campus.controller.DeptController.updateDept()', '部门更新', 'PUT', 1, 1, '/dept/updateDept', '127.0.0.1', '内网IP', '{\"children\":[{\"children\":[{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":4,\"deptName\":\"计算机科学与技术\",\"email\":\"\",\"leader\":\"\",\"level\":3,\"parentId\":3,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"createBy\":\"\",\"createTime\":\"2025-05-14 14:08:44\",\"delFlag\":\"0\",\"deptId\":3,\"deptName\":\"计算机工程学院\",\"email\":\"\",\"leader\":\"刘嘻嘻\",\"level\":2,\"parentId\":1,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"}', '{\"code\":200,\"message\":\"部门修改成功\"}', 0, '', '2026-05-24 22:19:53', 11);
INSERT INTO `sys_operate_log` VALUES (17, 4, 'com.lcx.campus.controller.DeptController.selectDeptTreeList()', '获取部门树型列表', 'POST', 1, 1, '/dept/selectDeptTree', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":4,\"deptName\":\"计算机科学与技术\",\"email\":\"\",\"leader\":\"\",\"level\":3,\"parentId\":3,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"createBy\":\"\",\"createTime\":\"2025-05-14 14:08:44\",\"delFlag\":\"0\",\"deptId\":3,\"deptName\":\"计算机工程学院\",\"email\":\"\",\"leader\":\"刘嘻嘻\",\"level\":2,\"parentId\":1,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-05-24 22:19:53', 2);
INSERT INTO `sys_operate_log` VALUES (18, 2, 'com.lcx.campus.controller.UserController.updateUser()', '修改用户信息', 'PUT', 1, 1, '/user/updateUser', '127.0.0.1', '内网IP', '{\"avatar\":\"https://greet-freshman.oss-cn-shanghai.aliyuncs.com/upload/avatar/2026/03/11/69b12bcc19a4dc46cec80a2c\",\"createBy\":\"\",\"createTime\":\"2025-03-05 22:03:23\",\"email\":\"123456@qq.com\",\"identity\":\"360123\",\"loginIp\":\"127.0.0.1\",\"loginLocation\":\"内网IP\",\"nickname\":\"lcx_defender\",\"phone\":\"180000000\",\"remark\":\"\",\"sex\":\"0\",\"updateBy\":\"\",\"updateTime\":\"2026-05-24 22:19:02\",\"userId\":1,\"userStatus\":\"0\"}', '{\"code\":0,\"message\":\"管理员账户仅可自行修改\"}', 0, '', '2026-05-24 22:20:18', 2);
INSERT INTO `sys_operate_log` VALUES (19, 2, 'com.lcx.campus.controller.UserController.updateUser()', '修改用户信息', 'PUT', 1, 1, '/user/updateUser', '127.0.0.1', '内网IP', '{\"avatar\":\"https://greet-freshman.oss-cn-shanghai.aliyuncs.com/upload/avatar/2026/03/11/69b12bcc19a4dc46cec80a2c\",\"createBy\":\"\",\"createTime\":\"2025-03-05 22:03:23\",\"email\":\"123456@qq.com\",\"identity\":\"360123\",\"loginIp\":\"127.0.0.1\",\"loginLocation\":\"内网IP\",\"nickname\":\"lcx_defender\",\"phone\":\"180000000\",\"remark\":\"\",\"sex\":\"0\",\"updateBy\":\"\",\"updateTime\":\"2026-05-24 22:19:02\",\"userId\":1,\"userStatus\":\"0\"}', '{\"code\":0,\"message\":\"管理员账户仅可自行修改\"}', 0, '', '2026-05-24 22:23:20', 2);
INSERT INTO `sys_operate_log` VALUES (20, 2, 'com.lcx.campus.controller.UserController.updateUser()', '修改用户信息', 'PUT', 1, 1, '/user/updateUser', '127.0.0.1', '内网IP', '{\"avatar\":\"https://greet-freshman.oss-cn-shanghai.aliyuncs.com/upload/avatar/2026/03/11/69b12bcc19a4dc46cec80a2c\",\"createBy\":\"\",\"createTime\":\"2025-03-05 22:03:23\",\"email\":\"123456@qq.com\",\"identity\":\"360123\",\"loginIp\":\"127.0.0.1\",\"loginLocation\":\"内网IP\",\"nickname\":\"lcx_defender\",\"phone\":\"180000000\",\"remark\":\"\",\"sex\":\"0\",\"updateBy\":\"\",\"updateTime\":\"2026-05-24 22:19:02\",\"userId\":1,\"userStatus\":\"0\"}', '{\"code\":0,\"message\":\"管理员账户仅可自行修改\"}', 0, '', '2026-05-24 22:24:07', 15);
INSERT INTO `sys_operate_log` VALUES (21, 2, 'com.lcx.campus.controller.UserController.updateUser()', '修改用户信息', 'PUT', 1, 1, '/user/updateUser', '127.0.0.1', '内网IP', '{\"avatar\":\"https://greet-freshman.oss-cn-shanghai.aliyuncs.com/upload/avatar/2026/03/11/69b12bcc19a4dc46cec80a2c\",\"createBy\":\"\",\"createTime\":\"2025-03-05 22:03:23\",\"email\":\"123456@qq.com\",\"identity\":\"360123\",\"loginIp\":\"127.0.0.1\",\"loginLocation\":\"内网IP\",\"nickname\":\"lcx_defender\",\"phone\":\"180000000\",\"remark\":\"\",\"sex\":\"0\",\"updateBy\":\"\",\"updateTime\":\"2026-05-24 22:19:02\",\"userId\":1,\"userStatus\":\"0\"}', '{\"code\":0,\"message\":\"管理员账户仅可自行修改\"}', 0, '', '2026-05-24 22:37:23', 15);
INSERT INTO `sys_operate_log` VALUES (22, 2, 'com.lcx.campus.controller.UserController.updateUser()', '修改用户信息', 'PUT', 1, 1, '/user/updateUser', '127.0.0.1', '内网IP', '{\"avatar\":\"https://greet-freshman.oss-cn-shanghai.aliyuncs.com/upload/avatar/2026/03/11/69b12bcc19a4dc46cec80a2c\",\"createBy\":\"\",\"createTime\":\"2025-03-05 22:03:23\",\"email\":\"123456@qq.com\",\"identity\":\"360123\",\"loginIp\":\"127.0.0.1\",\"loginLocation\":\"内网IP\",\"nickname\":\"lcx_defender\",\"phone\":\"180000000\",\"remark\":\"\",\"sex\":\"0\",\"updateBy\":\"\",\"updateTime\":\"2026-05-24 22:19:02\",\"userId\":1,\"userStatus\":\"0\"}', '{\"code\":0,\"message\":\"管理员账户仅可自行修改\"}', 0, '', '2026-05-24 22:37:41', 3);
INSERT INTO `sys_operate_log` VALUES (23, 4, 'com.lcx.campus.controller.DeptController.selectDeptTreeList()', '获取部门树型列表', 'POST', 1, 1, '/dept/selectDeptTree', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":4,\"deptName\":\"计算机科学与技术\",\"email\":\"\",\"leader\":\"\",\"level\":3,\"parentId\":3,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"createBy\":\"\",\"createTime\":\"2025-05-14 14:08:44\",\"delFlag\":\"0\",\"deptId\":3,\"deptName\":\"计算机工程学院\",\"email\":\"\",\"leader\":\"刘嘻嘻\",\"level\":2,\"parentId\":1,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-05-24 22:52:01', 7);
INSERT INTO `sys_operate_log` VALUES (24, 4, 'com.lcx.campus.controller.MenuController.getMenuTree()', '获取菜单列表', 'POST', 1, 1, '/menu/getMenuTree', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:43\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":14,\"menuName\":\"用户新增\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":1,\"parentId\":4,\"perms\":\"system:user:add\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\"\",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":15,\"menuName\":\"用户注销\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":2,\"parentId\":4,\"perms\":\"system:user:remove\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\"\",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":16,\"menuName\":\"用户修改\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":3,\"parentId\":4,\"perms\":\"system:user:edit\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\"\",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:43\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":17,\"menuName\":\"用户查询\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":4,\"parentId\":4,\"perms\":\"system:user:query\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\"\",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":18,\"menuName\":\"重置密码\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":5,\"parentId\":4,\"perms\":\"system:user:reset\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\"\",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":19,\"menuName\":\"用户封禁\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":6,\"parentId\":4,\"perms\":\"system:user:ban\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\" \",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:45\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":20,\"menuNa', 0, '', '2026-05-24 22:52:04', 8);
INSERT INTO `sys_operate_log` VALUES (25, 4, 'com.lcx.campus.controller.DeptController.treeSelect()', '获取部门选择菜单', 'GET', 1, 1, '/dept/treeSelect', '127.0.0.1', '内网IP', '{}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"计算机科学与技术\",\"value\":4}],\"disabled\":false,\"label\":\"计算机工程学院\",\"value\":3}],\"disabled\":false,\"label\":\"南京工程大学\",\"value\":1},{\"children\":[],\"disabled\":false,\"label\":\"南京测试大学\",\"value\":5}],\"message\":\"success\"}', 0, '', '2026-05-24 23:03:19', 16);
INSERT INTO `sys_operate_log` VALUES (26, 4, 'com.lcx.campus.controller.DeptController.getDeptList()', '获取部门列表', 'POST', 1, 1, '/dept/getDeptList', '127.0.0.1', '内网IP', '{\"children\":[],\"parentId\":0}', '{\"code\":200,\"data\":[{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-09 19:38:58\",\"delFlag\":\"1\",\"deptId\":2,\"deptName\":\"南京艺术测试学院\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-05-24 23:03:19', 13);
INSERT INTO `sys_operate_log` VALUES (27, 4, 'com.lcx.campus.controller.DeptController.getDeptList()', '获取部门列表', 'POST', 1, 1, '/dept/getDeptList', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-09 19:38:58\",\"delFlag\":\"1\",\"deptId\":2,\"deptName\":\"南京艺术测试学院\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-14 14:08:44\",\"delFlag\":\"0\",\"deptId\":3,\"deptName\":\"计算机工程学院\",\"email\":\"\",\"leader\":\"刘嘻嘻\",\"level\":2,\"parentId\":1,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":4,\"deptName\":\"计算机科学与技术\",\"email\":\"\",\"leader\":\"\",\"level\":3,\"parentId\":3,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-05-24 23:03:19', 12);
INSERT INTO `sys_operate_log` VALUES (28, 4, 'com.lcx.campus.controller.StudentController.pageStudentUser()', '分页查询学生用户信息', 'POST', 1, 1, '/student/pageStudentUser', '127.0.0.1', '内网IP', '{\"pageNo\":1,\"pageSize\":10}', '{\"code\":200,\"data\":{\"list\":[],\"pages\":0,\"total\":0},\"message\":\"查询成功\"}', 0, '', '2026-05-24 23:03:19', 26);
INSERT INTO `sys_operate_log` VALUES (29, 4, 'com.lcx.campus.controller.DeptController.treeSelect()', '获取部门选择菜单', 'GET', 1, 1, '/dept/treeSelect', '127.0.0.1', '内网IP', '{}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"计算机科学与技术\",\"value\":4}],\"disabled\":false,\"label\":\"计算机工程学院\",\"value\":3}],\"disabled\":false,\"label\":\"南京工程大学\",\"value\":1},{\"children\":[],\"disabled\":false,\"label\":\"南京测试大学\",\"value\":5}],\"message\":\"success\"}', 0, '', '2026-05-24 23:03:20', 13);
INSERT INTO `sys_operate_log` VALUES (30, 4, 'com.lcx.campus.controller.DeptController.getDeptList()', '获取部门列表', 'POST', 1, 1, '/dept/getDeptList', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-09 19:38:58\",\"delFlag\":\"1\",\"deptId\":2,\"deptName\":\"南京艺术测试学院\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-14 14:08:44\",\"delFlag\":\"0\",\"deptId\":3,\"deptName\":\"计算机工程学院\",\"email\":\"\",\"leader\":\"刘嘻嘻\",\"level\":2,\"parentId\":1,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":4,\"deptName\":\"计算机科学与技术\",\"email\":\"\",\"leader\":\"\",\"level\":3,\"parentId\":3,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-05-24 23:03:20', 13);
INSERT INTO `sys_operate_log` VALUES (31, 4, 'com.lcx.campus.controller.TeacherController.pageTeacherUser()', '查询教师用户列表', 'POST', 1, 1, '/teacher/pageTeacherUser', '127.0.0.1', '内网IP', '{\"pageNo\":1,\"pageSize\":10}', '{\"code\":200,\"data\":{\"list\":[],\"pages\":0,\"total\":0},\"message\":\"查询成功\"}', 0, '', '2026-05-24 23:03:20', 10);
INSERT INTO `sys_operate_log` VALUES (32, 4, 'com.lcx.campus.controller.DeptController.selectDeptTreeList()', '获取部门树型列表', 'POST', 1, 1, '/dept/selectDeptTree', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":4,\"deptName\":\"计算机科学与技术\",\"email\":\"\",\"leader\":\"\",\"level\":3,\"parentId\":3,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"createBy\":\"\",\"createTime\":\"2025-05-14 14:08:44\",\"delFlag\":\"0\",\"deptId\":3,\"deptName\":\"计算机工程学院\",\"email\":\"\",\"leader\":\"刘嘻嘻\",\"level\":2,\"parentId\":1,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-05-24 23:03:22', 3);
INSERT INTO `sys_operate_log` VALUES (33, 4, 'com.lcx.campus.controller.MenuController.getMenuTree()', '获取菜单列表', 'POST', 1, 1, '/menu/getMenuTree', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:43\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":14,\"menuName\":\"用户新增\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":1,\"parentId\":4,\"perms\":\"system:user:add\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\"\",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":15,\"menuName\":\"用户注销\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":2,\"parentId\":4,\"perms\":\"system:user:remove\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\"\",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":16,\"menuName\":\"用户修改\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":3,\"parentId\":4,\"perms\":\"system:user:edit\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\"\",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:43\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":17,\"menuName\":\"用户查询\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":4,\"parentId\":4,\"perms\":\"system:user:query\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\"\",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":18,\"menuName\":\"重置密码\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":5,\"parentId\":4,\"perms\":\"system:user:reset\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\"\",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":19,\"menuName\":\"用户封禁\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":6,\"parentId\":4,\"perms\":\"system:user:ban\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\" \",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:45\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":20,\"menuNa', 0, '', '2026-05-25 00:04:41', 17);
INSERT INTO `sys_operate_log` VALUES (34, 4, 'com.lcx.campus.controller.DeptController.getDeptList()', '获取部门列表', 'POST', 1, 1, '/dept/getDeptList', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-09 19:38:58\",\"delFlag\":\"1\",\"deptId\":2,\"deptName\":\"南京艺术测试学院\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-14 14:08:44\",\"delFlag\":\"0\",\"deptId\":3,\"deptName\":\"计算机工程学院\",\"email\":\"\",\"leader\":\"刘嘻嘻\",\"level\":2,\"parentId\":1,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":4,\"deptName\":\"计算机科学与技术\",\"email\":\"\",\"leader\":\"\",\"level\":3,\"parentId\":3,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-05-25 00:05:42', 9);
INSERT INTO `sys_operate_log` VALUES (35, 4, 'com.lcx.campus.controller.DeptController.treeSelect()', '获取部门选择菜单', 'GET', 1, 1, '/dept/treeSelect', '127.0.0.1', '内网IP', '{}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"计算机科学与技术\",\"value\":4}],\"disabled\":false,\"label\":\"计算机工程学院\",\"value\":3}],\"disabled\":false,\"label\":\"南京工程大学\",\"value\":1},{\"children\":[],\"disabled\":false,\"label\":\"南京测试大学\",\"value\":5}],\"message\":\"success\"}', 0, '', '2026-05-25 00:05:42', 15);
INSERT INTO `sys_operate_log` VALUES (36, 4, 'com.lcx.campus.controller.TeacherController.pageTeacherUser()', '查询教师用户列表', 'POST', 1, 1, '/teacher/pageTeacherUser', '127.0.0.1', '内网IP', '{\"pageNo\":1,\"pageSize\":10}', '{\"code\":200,\"data\":{\"list\":[],\"pages\":0,\"total\":0},\"message\":\"查询成功\"}', 0, '', '2026-05-25 00:05:42', 17);
INSERT INTO `sys_operate_log` VALUES (37, 4, 'com.lcx.campus.controller.DeptController.getDeptList()', '获取部门列表', 'POST', 1, 1, '/dept/getDeptList', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-09 19:38:58\",\"delFlag\":\"1\",\"deptId\":2,\"deptName\":\"南京艺术测试学院\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-14 14:08:44\",\"delFlag\":\"0\",\"deptId\":3,\"deptName\":\"计算机工程学院\",\"email\":\"\",\"leader\":\"刘嘻嘻\",\"level\":2,\"parentId\":1,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":4,\"deptName\":\"计算机科学与技术\",\"email\":\"\",\"leader\":\"\",\"level\":3,\"parentId\":3,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-05-25 00:05:44', 3);
INSERT INTO `sys_operate_log` VALUES (38, 4, 'com.lcx.campus.controller.DeptController.treeSelect()', '获取部门选择菜单', 'GET', 1, 1, '/dept/treeSelect', '127.0.0.1', '内网IP', '{}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"计算机科学与技术\",\"value\":4}],\"disabled\":false,\"label\":\"计算机工程学院\",\"value\":3}],\"disabled\":false,\"label\":\"南京工程大学\",\"value\":1},{\"children\":[],\"disabled\":false,\"label\":\"南京测试大学\",\"value\":5}],\"message\":\"success\"}', 0, '', '2026-05-25 00:05:44', 3);
INSERT INTO `sys_operate_log` VALUES (39, 4, 'com.lcx.campus.controller.DeptController.getDeptList()', '获取部门列表', 'POST', 1, 1, '/dept/getDeptList', '127.0.0.1', '内网IP', '{\"children\":[],\"parentId\":0}', '{\"code\":200,\"data\":[{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-09 19:38:58\",\"delFlag\":\"1\",\"deptId\":2,\"deptName\":\"南京艺术测试学院\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-05-25 00:05:44', 3);
INSERT INTO `sys_operate_log` VALUES (40, 4, 'com.lcx.campus.controller.StudentController.pageStudentUser()', '分页查询学生用户信息', 'POST', 1, 1, '/student/pageStudentUser', '127.0.0.1', '内网IP', '{\"pageNo\":1,\"pageSize\":10}', '{\"code\":200,\"data\":{\"list\":[],\"pages\":0,\"total\":0},\"message\":\"查询成功\"}', 0, '', '2026-05-25 00:05:44', 11);
INSERT INTO `sys_operate_log` VALUES (41, 4, 'com.lcx.campus.controller.MenuController.getMenuTree()', '获取菜单列表', 'POST', 1, 1, '/menu/getMenuTree', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:43\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":14,\"menuName\":\"用户新增\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":1,\"parentId\":4,\"perms\":\"system:user:add\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\"\",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":15,\"menuName\":\"用户注销\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":2,\"parentId\":4,\"perms\":\"system:user:remove\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\"\",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":16,\"menuName\":\"用户修改\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":3,\"parentId\":4,\"perms\":\"system:user:edit\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\"\",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:43\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":17,\"menuName\":\"用户查询\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":4,\"parentId\":4,\"perms\":\"system:user:query\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\"\",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":18,\"menuName\":\"重置密码\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":5,\"parentId\":4,\"perms\":\"system:user:reset\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\"\",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":19,\"menuName\":\"用户封禁\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":6,\"parentId\":4,\"perms\":\"system:user:ban\",\"queryParam\":\"\",\"remark\":\"\",\"routeName\":\"\",\"routerPath\":\" \",\"updateBy\":\"\"},{\"children\":[],\"component\":\"\",\"createBy\":\"\",\"createTime\":\"2025-04-13 23:10:45\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":20,\"menuNa', 0, '', '2026-05-25 00:05:55', 7);
INSERT INTO `sys_operate_log` VALUES (42, 4, 'com.lcx.campus.controller.MenuController.treeSelect()', '获取菜单下拉树列表', 'GET', 1, 1, '/menu/treeSelect', '127.0.0.1', '内网IP', '{}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"用户新增\",\"value\":14},{\"children\":[],\"disabled\":false,\"label\":\"用户注销\",\"value\":15},{\"children\":[],\"disabled\":false,\"label\":\"用户修改\",\"value\":16},{\"children\":[],\"disabled\":false,\"label\":\"用户查询\",\"value\":17},{\"children\":[],\"disabled\":false,\"label\":\"重置密码\",\"value\":18},{\"children\":[],\"disabled\":false,\"label\":\"用户封禁\",\"value\":19},{\"children\":[],\"disabled\":false,\"label\":\"用户恢复\",\"value\":20},{\"children\":[],\"disabled\":false,\"label\":\"分配角色\",\"value\":21}],\"disabled\":false,\"label\":\"用户管理\",\"value\":4},{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"角色新增\",\"value\":22},{\"children\":[],\"disabled\":false,\"label\":\"角色删除\",\"value\":23},{\"children\":[],\"disabled\":false,\"label\":\"角色修改\",\"value\":24},{\"children\":[],\"disabled\":false,\"label\":\"角色查询\",\"value\":25},{\"children\":[],\"disabled\":false,\"label\":\"分配权限\",\"value\":26},{\"children\":[],\"disabled\":false,\"label\":\"解绑用户\",\"value\":27}],\"disabled\":false,\"label\":\"角色管理\",\"value\":5},{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"菜单新增\",\"value\":28},{\"children\":[],\"disabled\":false,\"label\":\"菜单删除\",\"value\":29},{\"children\":[],\"disabled\":false,\"label\":\"菜单修改\",\"value\":30},{\"children\":[],\"disabled\":false,\"label\":\"菜单查询\",\"value\":31}],\"disabled\":false,\"label\":\"菜单管理\",\"value\":6},{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"部门新增\",\"value\":32},{\"children\":[],\"disabled\":false,\"label\":\"部门删除\",\"value\":33},{\"children\":[],\"disabled\":false,\"label\":\"部门修改\",\"value\":34},{\"children\":[],\"disabled\":false,\"label\":\"部门查询\",\"value\":35}],\"disabled\":false,\"label\":\"部门管理\",\"value\":7},{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"字典新增\",\"value\":36},{\"children\":[],\"disabled\":false,\"label\":\"字典删除\",\"value\":37},{\"children\":[],\"disabled\":false,\"label\":\"字典修改\",\"value\":38},{\"children\":[],\"disabled\":false,\"label\":\"字典查询\",\"value\":39}],\"disabled\":false,\"label\":\"字典管理\",\"value\":8}],\"disabled\":false,\"label\":\"系统管理\",\"value\":1},{\"children\":[{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"操作删除\",\"value\":40},{\"children\":[],\"dis', 0, '', '2026-05-25 00:06:11', 4);
INSERT INTO `sys_operate_log` VALUES (43, 4, 'com.lcx.campus.controller.UserOnlineController.getUserOnlinePage()', '获取在线用户分页列表', 'POST', 1, 1, '/user-online/getPageList', '127.0.0.1', '内网IP', '{\"pageNo\":1,\"pageSize\":10}', '{\"code\":200,\"data\":{\"list\":[{\"browser\":\"Chrome 14\",\"ipaddr\":\"127.0.0.1\",\"loginLocation\":\"内网IP\",\"loginTime\":1779978486723,\"os\":\"Windows 10\",\"tokenId\":\"5b76ecb5-a9e2-4339-812c-8ac7c6907bef\",\"userId\":1}],\"pages\":1,\"total\":1},\"message\":\"success\"}', 0, '', '2026-05-28 22:28:27', 18);
INSERT INTO `sys_operate_log` VALUES (44, 4, 'com.lcx.campus.controller.UserOnlineController.getUserOnlinePage()', '获取在线用户分页列表', 'POST', 1, 1, '/user-online/getPageList', '127.0.0.1', '内网IP', '{\"pageNo\":1,\"pageSize\":10}', '{\"code\":200,\"data\":{\"list\":[{\"browser\":\"Chrome 14\",\"ipaddr\":\"127.0.0.1\",\"loginLocation\":\"内网IP\",\"loginTime\":1779978486723,\"os\":\"Windows 10\",\"tokenId\":\"5b76ecb5-a9e2-4339-812c-8ac7c6907bef\",\"userId\":1}],\"pages\":1,\"total\":1},\"message\":\"success\"}', 0, '', '2026-05-28 22:29:10', 2);
INSERT INTO `sys_operate_log` VALUES (45, 4, 'com.lcx.campus.controller.UserOnlineController.getUserOnlinePage()', '获取在线用户分页列表', 'POST', 1, 1, '/user-online/getPageList', '127.0.0.1', '内网IP', '{\"pageNo\":1,\"pageSize\":10}', '{\"code\":200,\"data\":{\"list\":[{\"browser\":\"Chrome 14\",\"ipaddr\":\"127.0.0.1\",\"loginLocation\":\"内网IP\",\"loginTime\":1779978486723,\"os\":\"Windows 10\",\"tokenId\":\"5b76ecb5-a9e2-4339-812c-8ac7c6907bef\",\"userId\":1}],\"pages\":1,\"total\":1},\"message\":\"success\"}', 0, '', '2026-05-28 22:29:38', 1);
INSERT INTO `sys_operate_log` VALUES (46, 4, 'com.lcx.campus.controller.MenuController.getMenuTree()', '获取菜单列表', 'POST', 1, 1, '/menu/getMenuTree', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"component\":\"\",\"createTime\":\"2025-04-13 23:10:43\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":14,\"menuName\":\"用户新增\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":1,\"parentId\":4,\"perms\":\"system:user:add\",\"queryParam\":\"\",\"routeName\":\"\",\"routerPath\":\"\"},{\"children\":[],\"component\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":15,\"menuName\":\"用户注销\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":2,\"parentId\":4,\"perms\":\"system:user:remove\",\"queryParam\":\"\",\"routeName\":\"\",\"routerPath\":\"\"},{\"children\":[],\"component\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":16,\"menuName\":\"用户修改\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":3,\"parentId\":4,\"perms\":\"system:user:edit\",\"queryParam\":\"\",\"routeName\":\"\",\"routerPath\":\"\"},{\"children\":[],\"component\":\"\",\"createTime\":\"2025-04-13 23:10:43\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":17,\"menuName\":\"用户查询\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":4,\"parentId\":4,\"perms\":\"system:user:query\",\"queryParam\":\"\",\"routeName\":\"\",\"routerPath\":\"\"},{\"children\":[],\"component\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":18,\"menuName\":\"重置密码\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":5,\"parentId\":4,\"perms\":\"system:user:reset\",\"queryParam\":\"\",\"routeName\":\"\",\"routerPath\":\"\"},{\"children\":[],\"component\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":19,\"menuName\":\"用户封禁\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":6,\"parentId\":4,\"perms\":\"system:user:ban\",\"queryParam\":\"\",\"routeName\":\"\",\"routerPath\":\" \"},{\"children\":[],\"component\":\"\",\"createTime\":\"2025-04-13 23:10:45\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":20,\"menuName\":\"用户恢复\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":7,\"parentId\":4,\"perms\":\"system:user:recover\",\"queryParam\":\"\",\"routeName\":\"\",\"routerPath\":\" \"},{\"children\":[],\"component\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuI', 0, '', '2026-05-29 12:14:37', 12);
INSERT INTO `sys_operate_log` VALUES (47, 4, 'com.lcx.campus.controller.UserOnlineController.getUserOnlinePage()', '获取在线用户分页列表', 'POST', 1, 1, '/user-online/getPageList', '127.0.0.1', '内网IP', '{\"pageNo\":1,\"pageSize\":10}', '{\"code\":200,\"data\":{\"list\":[{\"browser\":\"Chrome 14\",\"ipaddr\":\"127.0.0.1\",\"loginLocation\":\"内网IP\",\"loginTime\":1780028054377,\"os\":\"Windows 10\",\"tokenId\":\"9c8e1bda-ee88-412c-8923-7e98cdecb501\",\"userId\":1}],\"pages\":1,\"total\":1},\"message\":\"success\"}', 0, '', '2026-05-29 12:15:59', 14);
INSERT INTO `sys_operate_log` VALUES (48, 4, 'com.lcx.campus.controller.DeptController.getDeptList()', '获取部门列表', 'POST', 1, 1, '/dept/getDeptList', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-09 19:38:58\",\"delFlag\":\"1\",\"deptId\":2,\"deptName\":\"南京艺术测试学院\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-14 14:08:44\",\"delFlag\":\"0\",\"deptId\":3,\"deptName\":\"计算机工程学院\",\"email\":\"\",\"leader\":\"刘嘻嘻\",\"level\":2,\"parentId\":1,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":4,\"deptName\":\"计算机科学与技术\",\"email\":\"\",\"leader\":\"\",\"level\":3,\"parentId\":3,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-05-29 12:16:04', 8);
INSERT INTO `sys_operate_log` VALUES (49, 4, 'com.lcx.campus.controller.DeptController.treeSelect()', '获取部门选择菜单', 'GET', 1, 1, '/dept/treeSelect', '127.0.0.1', '内网IP', '{}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"计算机科学与技术\",\"value\":4}],\"disabled\":false,\"label\":\"计算机工程学院\",\"value\":3}],\"disabled\":false,\"label\":\"南京工程大学\",\"value\":1},{\"children\":[],\"disabled\":false,\"label\":\"南京测试大学\",\"value\":5}],\"message\":\"success\"}', 0, '', '2026-05-29 12:16:04', 11);
INSERT INTO `sys_operate_log` VALUES (50, 4, 'com.lcx.campus.controller.TeacherController.pageTeacherUser()', '查询教师用户列表', 'POST', 1, 1, '/teacher/pageTeacherUser', '127.0.0.1', '内网IP', '{\"pageNo\":1,\"pageSize\":10}', '{\"code\":200,\"data\":{\"list\":[],\"pages\":0,\"total\":0},\"message\":\"查询成功\"}', 0, '', '2026-05-29 12:16:04', 14);
INSERT INTO `sys_operate_log` VALUES (51, 4, 'com.lcx.campus.controller.DeptController.selectDeptTreeList()', '获取部门树形列表', 'POST', 1, 1, '/dept/selectDeptTree', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":4,\"deptName\":\"计算机科学与技术\",\"email\":\"\",\"leader\":\"\",\"level\":3,\"parentId\":3,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"createBy\":\"\",\"createTime\":\"2025-05-14 14:08:44\",\"delFlag\":\"0\",\"deptId\":3,\"deptName\":\"计算机工程学院\",\"email\":\"\",\"leader\":\"刘嘻嘻\",\"level\":2,\"parentId\":1,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-05-29 12:16:44', 3);
INSERT INTO `sys_operate_log` VALUES (52, 4, 'com.lcx.campus.controller.MenuController.treeSelect()', '获取菜单下拉树列表', 'GET', 1, 1, '/menu/treeSelect', '127.0.0.1', '内网IP', '{}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"用户新增\",\"value\":14},{\"children\":[],\"disabled\":false,\"label\":\"用户注销\",\"value\":15},{\"children\":[],\"disabled\":false,\"label\":\"用户修改\",\"value\":16},{\"children\":[],\"disabled\":false,\"label\":\"用户查询\",\"value\":17},{\"children\":[],\"disabled\":false,\"label\":\"重置密码\",\"value\":18},{\"children\":[],\"disabled\":false,\"label\":\"用户封禁\",\"value\":19},{\"children\":[],\"disabled\":false,\"label\":\"用户恢复\",\"value\":20},{\"children\":[],\"disabled\":false,\"label\":\"分配角色\",\"value\":21}],\"disabled\":false,\"label\":\"用户管理\",\"value\":4},{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"角色新增\",\"value\":22},{\"children\":[],\"disabled\":false,\"label\":\"角色删除\",\"value\":23},{\"children\":[],\"disabled\":false,\"label\":\"角色修改\",\"value\":24},{\"children\":[],\"disabled\":false,\"label\":\"角色查询\",\"value\":25},{\"children\":[],\"disabled\":false,\"label\":\"分配权限\",\"value\":26},{\"children\":[],\"disabled\":false,\"label\":\"解绑用户\",\"value\":27}],\"disabled\":false,\"label\":\"角色管理\",\"value\":5},{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"菜单新增\",\"value\":28},{\"children\":[],\"disabled\":false,\"label\":\"菜单删除\",\"value\":29},{\"children\":[],\"disabled\":false,\"label\":\"菜单修改\",\"value\":30},{\"children\":[],\"disabled\":false,\"label\":\"菜单查询\",\"value\":31}],\"disabled\":false,\"label\":\"菜单管理\",\"value\":6},{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"部门新增\",\"value\":32},{\"children\":[],\"disabled\":false,\"label\":\"部门删除\",\"value\":33},{\"children\":[],\"disabled\":false,\"label\":\"部门修改\",\"value\":34},{\"children\":[],\"disabled\":false,\"label\":\"部门查询\",\"value\":35}],\"disabled\":false,\"label\":\"部门管理\",\"value\":7},{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"字典新增\",\"value\":36},{\"children\":[],\"disabled\":false,\"label\":\"字典删除\",\"value\":37},{\"children\":[],\"disabled\":false,\"label\":\"字典修改\",\"value\":38},{\"children\":[],\"disabled\":false,\"label\":\"字典查询\",\"value\":39}],\"disabled\":false,\"label\":\"字典管理\",\"value\":8}],\"disabled\":false,\"label\":\"系统管理\",\"value\":1},{\"children\":[{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"操作删除\",\"value\":40},{\"children\":[],\"dis', 0, '', '2026-05-29 12:17:21', 4);
INSERT INTO `sys_operate_log` VALUES (53, 4, 'com.lcx.campus.controller.MenuController.treeSelect()', '获取菜单下拉树列表', 'GET', 1, 1, '/menu/treeSelect', '127.0.0.1', '内网IP', '{}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"用户新增\",\"value\":14},{\"children\":[],\"disabled\":false,\"label\":\"用户注销\",\"value\":15},{\"children\":[],\"disabled\":false,\"label\":\"用户修改\",\"value\":16},{\"children\":[],\"disabled\":false,\"label\":\"用户查询\",\"value\":17},{\"children\":[],\"disabled\":false,\"label\":\"重置密码\",\"value\":18},{\"children\":[],\"disabled\":false,\"label\":\"用户封禁\",\"value\":19},{\"children\":[],\"disabled\":false,\"label\":\"用户恢复\",\"value\":20},{\"children\":[],\"disabled\":false,\"label\":\"分配角色\",\"value\":21}],\"disabled\":false,\"label\":\"用户管理\",\"value\":4},{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"角色新增\",\"value\":22},{\"children\":[],\"disabled\":false,\"label\":\"角色删除\",\"value\":23},{\"children\":[],\"disabled\":false,\"label\":\"角色修改\",\"value\":24},{\"children\":[],\"disabled\":false,\"label\":\"角色查询\",\"value\":25},{\"children\":[],\"disabled\":false,\"label\":\"分配权限\",\"value\":26},{\"children\":[],\"disabled\":false,\"label\":\"解绑用户\",\"value\":27}],\"disabled\":false,\"label\":\"角色管理\",\"value\":5},{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"菜单新增\",\"value\":28},{\"children\":[],\"disabled\":false,\"label\":\"菜单删除\",\"value\":29},{\"children\":[],\"disabled\":false,\"label\":\"菜单修改\",\"value\":30},{\"children\":[],\"disabled\":false,\"label\":\"菜单查询\",\"value\":31}],\"disabled\":false,\"label\":\"菜单管理\",\"value\":6},{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"部门新增\",\"value\":32},{\"children\":[],\"disabled\":false,\"label\":\"部门删除\",\"value\":33},{\"children\":[],\"disabled\":false,\"label\":\"部门修改\",\"value\":34},{\"children\":[],\"disabled\":false,\"label\":\"部门查询\",\"value\":35}],\"disabled\":false,\"label\":\"部门管理\",\"value\":7},{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"字典新增\",\"value\":36},{\"children\":[],\"disabled\":false,\"label\":\"字典删除\",\"value\":37},{\"children\":[],\"disabled\":false,\"label\":\"字典修改\",\"value\":38},{\"children\":[],\"disabled\":false,\"label\":\"字典查询\",\"value\":39}],\"disabled\":false,\"label\":\"字典管理\",\"value\":8}],\"disabled\":false,\"label\":\"系统管理\",\"value\":1},{\"children\":[{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"操作删除\",\"value\":40},{\"children\":[],\"dis', 0, '', '2026-05-29 12:17:36', 3);
INSERT INTO `sys_operate_log` VALUES (54, 4, 'com.lcx.campus.controller.DeptController.selectDeptTreeList()', '获取部门树形列表', 'POST', 1, 1, '/dept/selectDeptTree', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":4,\"deptName\":\"计算机科学与技术\",\"email\":\"\",\"leader\":\"\",\"level\":3,\"parentId\":3,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"createBy\":\"\",\"createTime\":\"2025-05-14 14:08:44\",\"delFlag\":\"0\",\"deptId\":3,\"deptName\":\"计算机工程学院\",\"email\":\"\",\"leader\":\"刘嘻嘻\",\"level\":2,\"parentId\":1,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-05-29 12:18:25', 4);
INSERT INTO `sys_operate_log` VALUES (55, 4, 'com.lcx.campus.controller.MenuController.getMenuTree()', '获取菜单列表', 'POST', 1, 1, '/menu/getMenuTree', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"component\":\"\",\"createTime\":\"2025-04-13 23:10:43\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":14,\"menuName\":\"用户新增\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":1,\"parentId\":4,\"perms\":\"system:user:add\",\"queryParam\":\"\",\"routeName\":\"\",\"routerPath\":\"\"},{\"children\":[],\"component\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":15,\"menuName\":\"用户注销\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":2,\"parentId\":4,\"perms\":\"system:user:remove\",\"queryParam\":\"\",\"routeName\":\"\",\"routerPath\":\"\"},{\"children\":[],\"component\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":16,\"menuName\":\"用户修改\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":3,\"parentId\":4,\"perms\":\"system:user:edit\",\"queryParam\":\"\",\"routeName\":\"\",\"routerPath\":\"\"},{\"children\":[],\"component\":\"\",\"createTime\":\"2025-04-13 23:10:43\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":17,\"menuName\":\"用户查询\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":4,\"parentId\":4,\"perms\":\"system:user:query\",\"queryParam\":\"\",\"routeName\":\"\",\"routerPath\":\"\"},{\"children\":[],\"component\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":18,\"menuName\":\"重置密码\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":5,\"parentId\":4,\"perms\":\"system:user:reset\",\"queryParam\":\"\",\"routeName\":\"\",\"routerPath\":\"\"},{\"children\":[],\"component\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":19,\"menuName\":\"用户封禁\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":6,\"parentId\":4,\"perms\":\"system:user:ban\",\"queryParam\":\"\",\"routeName\":\"\",\"routerPath\":\" \"},{\"children\":[],\"component\":\"\",\"createTime\":\"2025-04-13 23:10:45\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuId\":20,\"menuName\":\"用户恢复\",\"menuStatus\":\"0\",\"menuType\":\"F\",\"orderNum\":7,\"parentId\":4,\"perms\":\"system:user:recover\",\"queryParam\":\"\",\"routeName\":\"\",\"routerPath\":\" \"},{\"children\":[],\"component\":\"\",\"createTime\":\"2025-04-13 23:10:44\",\"icon\":\"#\",\"isCache\":0,\"isFrame\":1,\"menuI', 0, '', '2026-05-29 12:18:26', 3);
INSERT INTO `sys_operate_log` VALUES (56, 2, 'com.lcx.campus.controller.UserController.updatePassword()', '修改个人密码', 'PUT', 1, 1, '/user/updatePassword', '127.0.0.1', '内网IP', '{}', '{\"code\":200,\"message\":\"修改成功，请重新登录\"}', 0, '', '2026-05-29 23:05:56', 218);
INSERT INTO `sys_operate_log` VALUES (57, 2, 'com.lcx.campus.controller.UserController.updatePassword()', '修改个人密码', 'PUT', 1, 1, '/user/updatePassword', '127.0.0.1', '内网IP', '{}', '{\"code\":200,\"message\":\"修改成功，请重新登录\"}', 0, '', '2026-05-29 23:06:39', 208);
INSERT INTO `sys_operate_log` VALUES (58, 4, 'com.lcx.campus.controller.DeptController.getDeptList()', '获取部门列表', 'POST', 1, 1, '/dept/getDeptList', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-09 19:38:58\",\"delFlag\":\"1\",\"deptId\":2,\"deptName\":\"南京艺术测试学院\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-14 14:08:44\",\"delFlag\":\"0\",\"deptId\":3,\"deptName\":\"计算机工程学院\",\"email\":\"\",\"leader\":\"刘嘻嘻\",\"level\":2,\"parentId\":1,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":4,\"deptName\":\"计算机科学与技术\",\"email\":\"\",\"leader\":\"\",\"level\":3,\"parentId\":3,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-05-29 23:39:52', 16);
INSERT INTO `sys_operate_log` VALUES (59, 4, 'com.lcx.campus.controller.DeptController.treeSelect()', '获取部门选择菜单', 'GET', 1, 1, '/dept/treeSelect', '127.0.0.1', '内网IP', '{}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"计算机科学与技术\",\"value\":4}],\"disabled\":false,\"label\":\"计算机工程学院\",\"value\":3}],\"disabled\":false,\"label\":\"南京工程大学\",\"value\":1},{\"children\":[],\"disabled\":false,\"label\":\"南京测试大学\",\"value\":5}],\"message\":\"success\"}', 0, '', '2026-05-29 23:39:52', 17);
INSERT INTO `sys_operate_log` VALUES (60, 4, 'com.lcx.campus.controller.TeacherController.pageTeacherUser()', '查询教师用户列表', 'POST', 1, 1, '/teacher/pageTeacherUser', '127.0.0.1', '内网IP', '{\"pageNo\":1,\"pageSize\":10}', '{\"code\":200,\"data\":{\"list\":[],\"pages\":0,\"total\":0},\"message\":\"查询成功\"}', 0, '', '2026-05-29 23:39:52', 65);
INSERT INTO `sys_operate_log` VALUES (61, 4, 'com.lcx.campus.controller.DeptController.treeSelect()', '获取部门选择菜单', 'GET', 1, 1, '/dept/treeSelect', '127.0.0.1', '内网IP', '{}', '{\"code\":200,\"data\":[{\"children\":[{\"children\":[{\"children\":[],\"disabled\":false,\"label\":\"计算机科学与技术\",\"value\":4}],\"disabled\":false,\"label\":\"计算机工程学院\",\"value\":3}],\"disabled\":false,\"label\":\"南京工程大学\",\"value\":1},{\"children\":[],\"disabled\":false,\"label\":\"南京测试大学\",\"value\":5}],\"message\":\"success\"}', 0, '', '2026-05-29 23:39:53', 4);
INSERT INTO `sys_operate_log` VALUES (62, 4, 'com.lcx.campus.controller.DeptController.getDeptList()', '获取部门列表', 'POST', 1, 1, '/dept/getDeptList', '127.0.0.1', '内网IP', '{\"children\":[]}', '{\"code\":200,\"data\":[{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-09 19:38:58\",\"delFlag\":\"1\",\"deptId\":2,\"deptName\":\"南京艺术测试学院\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-14 14:08:44\",\"delFlag\":\"0\",\"deptId\":3,\"deptName\":\"计算机工程学院\",\"email\":\"\",\"leader\":\"刘嘻嘻\",\"level\":2,\"parentId\":1,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":4,\"deptName\":\"计算机科学与技术\",\"email\":\"\",\"leader\":\"\",\"level\":3,\"parentId\":3,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-05-29 23:39:53', 3);
INSERT INTO `sys_operate_log` VALUES (63, 4, 'com.lcx.campus.controller.DeptController.getDeptList()', '获取部门列表', 'POST', 1, 1, '/dept/getDeptList', '127.0.0.1', '内网IP', '{\"children\":[],\"parentId\":0}', '{\"code\":200,\"data\":[{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-04-28 13:08:24\",\"delFlag\":\"0\",\"deptId\":1,\"deptName\":\"南京工程大学\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"createTime\":\"2025-05-09 19:38:58\",\"delFlag\":\"1\",\"deptId\":2,\"deptName\":\"南京艺术测试学院\",\"level\":1,\"parentId\":0,\"status\":\"1\",\"updateBy\":\"\"},{\"children\":[],\"createBy\":\"\",\"delFlag\":\"0\",\"deptId\":5,\"deptName\":\"南京测试大学\",\"email\":\"\",\"leader\":\"\",\"level\":1,\"parentId\":0,\"phone\":\"\",\"remark\":\"\",\"status\":\"1\",\"updateBy\":\"\"}],\"message\":\"success\"}', 0, '', '2026-05-29 23:39:53', 14);
INSERT INTO `sys_operate_log` VALUES (64, 4, 'com.lcx.campus.controller.StudentController.pageStudentUser()', '分页查询学生用户信息', 'POST', 1, 1, '/student/pageStudentUser', '127.0.0.1', '内网IP', '{\"pageNo\":1,\"pageSize\":10}', '{\"code\":200,\"data\":{\"list\":[],\"pages\":0,\"total\":0},\"message\":\"查询成功\"}', 0, '', '2026-05-29 23:39:53', 20);
INSERT INTO `sys_operate_log` VALUES (65, 1, 'com.lcx.campus.controller.DormBuildingController.add()', '新增宿舍楼栋', 'POST', 1, 1, '/dorm/building/add', '127.0.0.1', '内网IP', '{\"buildingGender\":2,\"buildingName\":\"翠园1幢\",\"campusName\":\"江宁校区\",\"remark\":\"\",\"status\":\"0\",\"totalFloors\":11}', '', 1, '所属高校不能为空', '2026-05-29 23:57:40', 2);
INSERT INTO `sys_operate_log` VALUES (66, 1, 'com.lcx.campus.controller.DormBuildingController.add()', '新增宿舍楼栋', 'POST', 1, 1, '/dorm/building/add', '127.0.0.1', '内网IP', '{\"buildingGender\":2,\"buildingName\":\"翠园1幢\",\"campusName\":\"江宁校区\",\"remark\":\"\",\"status\":\"0\",\"totalFloors\":6}', '', 1, '所属高校不能为空', '2026-05-30 00:01:31', 0);

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `role_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色名称',
  `role_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色权限字符串',
  `role_status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色状态（0正常 1停用） 数据字典',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`role_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, '顶级管理员', 'admin', '1', '', '2025-03-07 16:06:33', '', '2025-03-07 16:06:36', NULL);
INSERT INTO `sys_role` VALUES (2, '南京测试大学负责人', 'university_admin', '1', '1', '2025-05-12 00:22:11', '1', '2025-05-12 14:41:14', NULL);
INSERT INTO `sys_role` VALUES (3, '南京测试大学计算机工程学院辅导员', 'counselor', '1', '1', '2025-05-12 14:40:01', '', NULL, NULL);

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`  (
  `role_id` bigint(0) NOT NULL COMMENT '角色ID',
  `menu_id` bigint(0) NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`, `menu_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色和菜单关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
INSERT INTO `sys_role_menu` VALUES (2, 3);
INSERT INTO `sys_role_menu` VALUES (3, 3);
INSERT INTO `sys_role_menu` VALUES (3, 12);
INSERT INTO `sys_role_menu` VALUES (3, 13);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `user_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `identity` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '身份证号',
  `nickname` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户昵称',
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '用户邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '手机号码-适应国际化号码',
  `sex` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '用户性别（0男 1女 2未知）数据字典',
  `avatar` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '头像地址',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '密码',
  `user_status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '帐号状态（0正常 1封禁 2删除）数据字典',
  `login_ip` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '最后登录IP',
  `login_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '最后登录地点',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `unique_identity`(`identity`) USING BTREE,
  UNIQUE INDEX `unique_email`(`email`) USING BTREE,
  UNIQUE INDEX `unique_phone`(`phone`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, '360123', 'lcx_defender', '123456@qq.com', '180000000', '0', 'https://greet-freshman.oss-cn-shanghai.aliyuncs.com/upload/avatar/2026/03/11/69b12bcc19a4dc46cec80a2c', '$2a$10$uMJk8qlCvCXiWcMareYdoe9b8TiiNyT.z6Uj72xc4cKzcrbtoQP6i', '0', '127.0.0.1', '内网IP', '', '2025-03-05 22:03:23', '', '2026-05-30 00:01:02', '');

-- ----------------------------
-- Table structure for teacher
-- ----------------------------
DROP TABLE IF EXISTS `teacher`;
CREATE TABLE `teacher`  (
  `user_id` bigint(0) NOT NULL COMMENT '用户ID,逻辑外键',
  `identity_id` bigint(0) NULL DEFAULT NULL COMMENT '身份ID',
  `tenant_id` bigint(0) NULL DEFAULT NULL COMMENT '租户ID，本轮使用学校ID',
  `teacher_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '教师工号',
  `teacher_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '姓名',
  `dept_id` bigint(0) NOT NULL COMMENT '部门代码-直接显示最低单位',
  `title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '职称',
  `office` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '办公室',
  `admit_time` datetime(0) NULL DEFAULT NULL COMMENT '入职时间',
  `position_status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '职位状态（0在职、1停职、2离职） 数据字典',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`user_id`) USING BTREE,
  INDEX `idx_teacher_id`(`teacher_id`) USING BTREE,
  INDEX `idx_teacher_name`(`teacher_name`) USING BTREE,
  INDEX `idx_university_id`(`dept_id`) USING BTREE,
  INDEX `idx_title`(`title`) USING BTREE,
  INDEX `idx_position_status`(`position_status`) USING BTREE,
  INDEX `idx_teacher_identity`(`identity_id`) USING BTREE,
  INDEX `idx_teacher_tenant`(`tenant_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '教师表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of teacher
-- ----------------------------

-- ----------------------------
-- Table structure for user_identity
-- ----------------------------
DROP TABLE IF EXISTS `user_identity`;
CREATE TABLE `user_identity`  (
  `identity_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '身份ID',
  `user_id` bigint(0) NOT NULL COMMENT '账号ID，关联sys_user.user_id',
  `tenant_id` bigint(0) NULL DEFAULT NULL COMMENT '租户ID，本轮使用学校ID',
  `user_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '身份类型：0系统管理员 1教师 2学生 3职工',
  `profile_id` bigint(0) NULL DEFAULT NULL COMMENT '身份档案主键',
  `display_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '身份显示名称',
  `identity_status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '身份状态：0正常 1停用 2历史 3退休',
  `start_time` datetime(0) NULL DEFAULT NULL COMMENT '身份开始时间',
  `end_time` datetime(0) NULL DEFAULT NULL COMMENT '身份结束时间',
  `is_default` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '是否默认身份：0否 1是',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`identity_id`) USING BTREE,
  UNIQUE INDEX `uk_user_identity_profile`(`user_id`, `tenant_id`, `user_type`, `profile_id`) USING BTREE,
  INDEX `idx_user_identity_user`(`user_id`) USING BTREE,
  INDEX `idx_user_identity_tenant_type`(`tenant_id`, `user_type`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '账号租户身份表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_identity
-- ----------------------------
INSERT INTO `user_identity` VALUES (1, 1, NULL, '0', NULL, 'lcx_defender', '0', NULL, NULL, '1', '', '2026-05-24 21:44:38', '', NULL, '由旧 user_type 初始化默认身份');

SET FOREIGN_KEY_CHECKS = 1;
