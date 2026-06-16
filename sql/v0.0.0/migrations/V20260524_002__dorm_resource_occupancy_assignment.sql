-- 宿舍模块二版基础表。
-- 执行前提：已执行 V20260524_001__multi_tenant_user_identity.sql。
-- 当前 baseline/campus.sql 不包含宿舍楼栋、房间、床位、分配记录表，因此本脚本创建完整宿舍资源表，而不是 ALTER 不存在的表。

CREATE TABLE IF NOT EXISTS dorm_building
(
    building_id     BIGINT       NOT NULL AUTO_INCREMENT COMMENT '楼栋ID',
    university_id   BIGINT       NOT NULL COMMENT '所属学校ID，本轮等同租户ID',
    campus_name     VARCHAR(100) NULL COMMENT '校区名称',
    building_name   VARCHAR(100) NOT NULL COMMENT '楼栋名称',
    building_gender INT          NOT NULL DEFAULT 0 COMMENT '楼栋性别限制：0未配置 1男生 2女生',
    total_floors    INT          NULL COMMENT '总楼层数',
    status          CHAR(1)      NOT NULL DEFAULT '0' COMMENT '楼栋状态：0正常 1停用',
    del_flag        CHAR(1)      NOT NULL DEFAULT '0' COMMENT '删除标志：0存在 2删除',
    create_by       VARCHAR(64)  NULL DEFAULT '' COMMENT '创建者',
    create_time     DATETIME     NULL COMMENT '创建时间',
    update_by       VARCHAR(64)  NULL DEFAULT '' COMMENT '更新者',
    update_time     DATETIME     NULL COMMENT '更新时间',
    remark          VARCHAR(500) NULL DEFAULT '' COMMENT '备注',
    PRIMARY KEY (building_id),
    KEY idx_dorm_building_university (university_id),
    KEY idx_dorm_building_status (status, del_flag)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '宿舍楼栋表';

CREATE TABLE IF NOT EXISTS dorm_room
(
    room_id     BIGINT       NOT NULL AUTO_INCREMENT COMMENT '房间ID',
    building_id BIGINT       NOT NULL COMMENT '所属楼栋ID',
    floor_num   INT          NOT NULL COMMENT '楼层号',
    room_no     VARCHAR(32)  NOT NULL COMMENT '房间号',
    room_type   INT          NOT NULL COMMENT '房间容量/几人间',
    status      CHAR(1)      NOT NULL DEFAULT '0' COMMENT '房间状态：0正常 1维修中 2停用',
    del_flag    CHAR(1)      NOT NULL DEFAULT '0' COMMENT '删除标志：0存在 2删除',
    create_by   VARCHAR(64)  NULL DEFAULT '' COMMENT '创建者',
    create_time DATETIME     NULL COMMENT '创建时间',
    update_by   VARCHAR(64)  NULL DEFAULT '' COMMENT '更新者',
    update_time DATETIME     NULL COMMENT '更新时间',
    remark      VARCHAR(500) NULL DEFAULT '' COMMENT '备注',
    PRIMARY KEY (room_id),
    UNIQUE KEY uk_dorm_room_no (building_id, room_no),
    KEY idx_dorm_room_building_floor (building_id, floor_num),
    KEY idx_dorm_room_status (status, del_flag)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '宿舍房间表';

CREATE TABLE IF NOT EXISTS dorm_bed
(
    bed_id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '床位ID',
    room_id             BIGINT       NOT NULL COMMENT '所属房间ID',
    bed_no              INT          NOT NULL COMMENT '床位号',
    student_id          BIGINT       NULL COMMENT '历史兼容字段，不作为当前入住事实来源',
    status              CHAR(1)      NOT NULL DEFAULT '0' COMMENT '床位状态：0空闲 1已入住 2锁定 3维修',
    self_select_enabled CHAR(1)      NOT NULL DEFAULT '0' COMMENT '是否开放学生自选：0关闭 1开放',
    del_flag            CHAR(1)      NOT NULL DEFAULT '0' COMMENT '删除标志：0存在 2删除',
    create_by           VARCHAR(64)  NULL DEFAULT '' COMMENT '创建者',
    create_time         DATETIME     NULL COMMENT '创建时间',
    update_by           VARCHAR(64)  NULL DEFAULT '' COMMENT '更新者',
    update_time         DATETIME     NULL COMMENT '更新时间',
    remark              VARCHAR(500) NULL DEFAULT '' COMMENT '备注',
    PRIMARY KEY (bed_id),
    UNIQUE KEY uk_dorm_bed_no (room_id, bed_no),
    KEY idx_dorm_bed_room (room_id),
    KEY idx_dorm_bed_status (status, del_flag),
    KEY idx_dorm_bed_self_select (self_select_enabled)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '宿舍床位表';

CREATE TABLE IF NOT EXISTS dorm_bed_occupancy
(
    occupancy_id        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '入住关系ID',
    tenant_id           BIGINT       NOT NULL COMMENT '租户ID，本轮等同学校ID',
    bed_id              BIGINT       NOT NULL COMMENT '床位ID',
    student_identity_id BIGINT       NOT NULL COMMENT '学生身份ID',
    student_user_id     BIGINT       NOT NULL COMMENT '学生账号ID',
    check_in_time       DATETIME     NOT NULL COMMENT '入住时间',
    source_type         VARCHAR(20)  NULL COMMENT '入住来源类型',
    create_by           VARCHAR(64)  NULL DEFAULT '' COMMENT '创建者',
    create_time         DATETIME     NULL COMMENT '创建时间',
    remark              VARCHAR(500) NULL DEFAULT '' COMMENT '备注',
    PRIMARY KEY (occupancy_id),
    UNIQUE KEY uk_dorm_occupancy_bed (bed_id),
    UNIQUE KEY uk_dorm_occupancy_student_identity (student_identity_id),
    KEY idx_dorm_occupancy_tenant (tenant_id),
    KEY idx_dorm_occupancy_student_user (student_user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '宿舍床位当前入住关系表';

CREATE TABLE IF NOT EXISTS dorm_bed_assignment_record
(
    record_id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '分配记录ID',
    student_id          BIGINT       NOT NULL COMMENT '学生账号ID',
    tenant_id           BIGINT       NULL COMMENT '租户ID，本轮等同学校ID',
    student_identity_id BIGINT       NULL COMMENT '学生身份ID',
    operate_type        TINYINT      NOT NULL COMMENT '操作类型：1学生自选，2自动分配，3管理员分配，4批量分配，5退宿，6调宿',
    batch_no            VARCHAR(64)  NULL COMMENT '分配批次号',
    from_bed_id         BIGINT       NULL COMMENT '原床位ID',
    to_bed_id           BIGINT       NULL COMMENT '目标床位ID',
    reason              VARCHAR(500) NULL COMMENT '原因，允许为空',
    operate_by          VARCHAR(64)  NULL DEFAULT '' COMMENT '操作人',
    operate_time        DATETIME     NOT NULL COMMENT '操作时间',
    remark              VARCHAR(500) NULL DEFAULT '' COMMENT '备注',
    PRIMARY KEY (record_id),
    KEY idx_dorm_record_student (student_id),
    KEY idx_dorm_record_identity (student_identity_id),
    KEY idx_dorm_record_tenant_time (tenant_id, operate_time),
    KEY idx_dorm_record_batch (batch_no),
    KEY idx_dorm_record_type (operate_type)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '宿舍床位分配记录表';
