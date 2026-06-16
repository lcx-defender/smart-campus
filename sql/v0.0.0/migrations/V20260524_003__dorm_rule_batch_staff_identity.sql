-- 补齐自选规则、自动分配批次相关表。

CREATE TABLE IF NOT EXISTS dorm_self_select_rule
(
    rule_id      BIGINT NOT NULL AUTO_INCREMENT COMMENT '自选规则ID',
    tenant_id    BIGINT NOT NULL COMMENT '租户ID，本轮等同学校ID',
    rule_name    VARCHAR(100) NOT NULL COMMENT '规则名称',
    grade        VARCHAR(20) NOT NULL COMMENT '年级',
    institute_id BIGINT NOT NULL COMMENT '学院ID',
    major_id     BIGINT NOT NULL COMMENT '专业ID',
    start_time   DATETIME NOT NULL COMMENT '开始时间',
    end_time     DATETIME NOT NULL COMMENT '结束时间',
    create_by    VARCHAR(64) NULL COMMENT '创建者',
    create_time  DATETIME NULL COMMENT '创建时间',
    update_by    VARCHAR(64) NULL COMMENT '更新者',
    update_time  DATETIME NULL COMMENT '更新时间',
    remark       VARCHAR(500) NULL COMMENT '备注',
    PRIMARY KEY (rule_id),
    KEY idx_dorm_self_rule_scope (tenant_id, grade, institute_id, major_id, start_time, end_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '宿舍自选规则表';

CREATE TABLE IF NOT EXISTS dorm_self_select_rule_building
(
    rule_id     BIGINT NOT NULL COMMENT '自选规则ID',
    building_id BIGINT NOT NULL COMMENT '楼栋ID',
    PRIMARY KEY (rule_id, building_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '宿舍自选规则楼栋范围表';

CREATE TABLE IF NOT EXISTS dorm_self_select_rule_room
(
    rule_id BIGINT NOT NULL COMMENT '自选规则ID',
    room_id BIGINT NOT NULL COMMENT '房间ID',
    PRIMARY KEY (rule_id, room_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '宿舍自选规则房间范围表';

CREATE TABLE IF NOT EXISTS dorm_assignment_batch
(
    batch_id      BIGINT NOT NULL AUTO_INCREMENT COMMENT '分配批次ID',
    tenant_id     BIGINT NULL COMMENT '租户ID，本轮等同学校ID',
    batch_no      VARCHAR(64) NOT NULL COMMENT '批次号',
    batch_name    VARCHAR(100) NULL COMMENT '批次名称',
    grade         VARCHAR(20) NULL COMMENT '年级',
    student_count INT NOT NULL DEFAULT 0 COMMENT '待分配学生数',
    bed_count     INT NOT NULL DEFAULT 0 COMMENT '可用床位数',
    success_count INT NOT NULL DEFAULT 0 COMMENT '成功分配数',
    strategy      VARCHAR(50) NULL COMMENT '分配策略',
    status        VARCHAR(20) NULL COMMENT '批次状态',
    operate_by    VARCHAR(64) NULL COMMENT '操作人',
    operate_time  DATETIME NULL COMMENT '操作时间',
    remark        VARCHAR(500) NULL COMMENT '备注',
    PRIMARY KEY (batch_id),
    UNIQUE KEY uk_dorm_assignment_batch_no (batch_no),
    KEY idx_dorm_assignment_batch_tenant (tenant_id, operate_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '宿舍自动分配批次表';

CREATE TABLE IF NOT EXISTS dorm_assignment_batch_student
(
    batch_id            BIGINT NOT NULL COMMENT '分配批次ID',
    tenant_id           BIGINT NULL COMMENT '租户ID，本轮等同学校ID',
    student_id          BIGINT NOT NULL COMMENT '学生账号ID',
    student_identity_id BIGINT NULL COMMENT '学生身份ID',
    PRIMARY KEY (batch_id, student_id),
    KEY idx_dorm_assignment_batch_student_tenant (tenant_id, student_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '宿舍自动分配批次学生范围表';

CREATE TABLE IF NOT EXISTS dorm_assignment_batch_bed
(
    batch_id  BIGINT NOT NULL COMMENT '分配批次ID',
    tenant_id BIGINT NULL COMMENT '租户ID，本轮等同学校ID',
    bed_id    BIGINT NOT NULL COMMENT '床位ID',
    PRIMARY KEY (batch_id, bed_id),
    KEY idx_dorm_assignment_batch_bed_tenant (tenant_id, bed_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '宿舍自动分配批次床位范围表';

-- 菜单主键为自增字段，增量脚本不得显式指定 menu_id。
-- 如开发库已执行过旧脚本产生 200-209 固定 ID，这里先按本模块权限和路由清理，再恢复自增序列。
DROP TEMPORARY TABLE IF EXISTS tmp_dorm_role_menu_perms;
CREATE TEMPORARY TABLE tmp_dorm_role_menu_perms AS
SELECT DISTINCT rm.role_id, m.perms
FROM sys_role_menu rm
JOIN sys_menu m ON rm.menu_id = m.menu_id
WHERE m.perms IN (
        'dorm:building:list',
        'dorm:building:add',
        'dorm:building:edit',
        'dorm:building:remove',
        'dorm:room:list',
        'dorm:room:add',
        'dorm:room:edit',
        'dorm:room:remove',
        'dorm:bed:list',
        'dorm:bed:add',
        'dorm:bed:edit',
        'dorm:bed:remove',
        'dorm:self-select-rule:list',
        'dorm:assignment:list',
        'dorm:bed:record:list',
        'dorm:self-select-rule:add',
        'dorm:self-select-rule:edit',
        'dorm:self-select-rule:remove',
        'dorm:assignment:add',
        'dorm:assignment:export'
    );

DELETE FROM sys_role_menu
WHERE menu_id IN (
    SELECT menu_id
    FROM sys_menu
    WHERE perms IN (
        'dorm:building:list',
        'dorm:building:add',
        'dorm:building:edit',
        'dorm:building:remove',
        'dorm:room:list',
        'dorm:room:add',
        'dorm:room:edit',
        'dorm:room:remove',
        'dorm:bed:list',
        'dorm:bed:add',
        'dorm:bed:edit',
        'dorm:bed:remove',
        'dorm:self-select-rule:list',
        'dorm:assignment:list',
        'dorm:bed:record:list',
        'dorm:self-select-rule:add',
        'dorm:self-select-rule:edit',
        'dorm:self-select-rule:remove',
        'dorm:assignment:add',
        'dorm:assignment:export'
    )
       OR (
           menu_name = '宿舍管理'
           AND router_path = 'dorm'
           AND component = 'ParentView'
           AND menu_type = 'M'
       )
);

DELETE FROM sys_menu
WHERE perms IN (
    'dorm:building:list',
    'dorm:building:add',
    'dorm:building:edit',
    'dorm:building:remove',
    'dorm:room:list',
    'dorm:room:add',
    'dorm:room:edit',
    'dorm:room:remove',
    'dorm:bed:list',
    'dorm:bed:add',
    'dorm:bed:edit',
    'dorm:bed:remove',
    'dorm:self-select-rule:list',
    'dorm:assignment:list',
    'dorm:bed:record:list',
    'dorm:self-select-rule:add',
    'dorm:self-select-rule:edit',
    'dorm:self-select-rule:remove',
    'dorm:assignment:add',
    'dorm:assignment:export'
);

DELETE FROM sys_menu
WHERE menu_name = '宿舍管理'
  AND router_path = 'dorm'
  AND component = 'ParentView'
  AND menu_type = 'M';

SET @next_menu_id := (SELECT COALESCE(MAX(menu_id), 0) + 1 FROM sys_menu);
SET @reset_menu_ai_sql := CONCAT('ALTER TABLE sys_menu AUTO_INCREMENT = ', @next_menu_id);
PREPARE reset_menu_ai_stmt FROM @reset_menu_ai_sql;
EXECUTE reset_menu_ai_stmt;
DEALLOCATE PREPARE reset_menu_ai_stmt;

SET @campus_parent_id := (
    SELECT menu_id
    FROM sys_menu
    WHERE router_path = 'campus'
      AND parent_id = 0
      AND menu_type = 'M'
    LIMIT 1
);

INSERT INTO sys_menu
(menu_name, icon, order_num, perms, parent_id, component, router_path, menu_type, menu_status, is_cache, route_name, query_param, is_frame, create_by, create_time, update_by, update_time, remark)
VALUES
('宿舍管理', 'house', 3, '', COALESCE(@campus_parent_id, 3), 'ParentView', 'dorm', 'M', '0', 0, 'Dorm', '', 1, '', NOW(), '', NULL, '宿舍管理父菜单');
SET @dorm_menu_id := LAST_INSERT_ID();

INSERT INTO sys_menu
(menu_name, icon, order_num, perms, parent_id, component, router_path, menu_type, menu_status, is_cache, route_name, query_param, is_frame, create_by, create_time, update_by, update_time, remark)
VALUES
('公寓管理', 'building', 1, 'dorm:building:list', @dorm_menu_id, 'campus/dorm/apartment/index', 'apartment', 'C', '0', 0, 'DormApartment', '', 1, '', NOW(), '', NULL, '公寓楼栋、房间、床位管理');
SET @apartment_menu_id := LAST_INSERT_ID();

INSERT INTO sys_menu
(menu_name, icon, order_num, perms, parent_id, component, router_path, menu_type, menu_status, is_cache, route_name, query_param, is_frame, create_by, create_time, update_by, update_time, remark)
VALUES
('楼栋新增', '#', 1, 'dorm:building:add', @apartment_menu_id, '', '#', 'F', '0', 0, '', '', 1, '', NOW(), '', NULL, ''),
('楼栋修改', '#', 2, 'dorm:building:edit', @apartment_menu_id, '', '#', 'F', '0', 0, '', '', 1, '', NOW(), '', NULL, ''),
('楼栋删除', '#', 3, 'dorm:building:remove', @apartment_menu_id, '', '#', 'F', '0', 0, '', '', 1, '', NOW(), '', NULL, ''),
('房间查询', '#', 4, 'dorm:room:list', @apartment_menu_id, '', '#', 'F', '0', 0, '', '', 1, '', NOW(), '', NULL, ''),
('房间新增', '#', 5, 'dorm:room:add', @apartment_menu_id, '', '#', 'F', '0', 0, '', '', 1, '', NOW(), '', NULL, ''),
('房间修改', '#', 6, 'dorm:room:edit', @apartment_menu_id, '', '#', 'F', '0', 0, '', '', 1, '', NOW(), '', NULL, ''),
('房间删除', '#', 7, 'dorm:room:remove', @apartment_menu_id, '', '#', 'F', '0', 0, '', '', 1, '', NOW(), '', NULL, ''),
('床位查询', '#', 8, 'dorm:bed:list', @apartment_menu_id, '', '#', 'F', '0', 0, '', '', 1, '', NOW(), '', NULL, ''),
('床位新增', '#', 9, 'dorm:bed:add', @apartment_menu_id, '', '#', 'F', '0', 0, '', '', 1, '', NOW(), '', NULL, ''),
('床位修改', '#', 10, 'dorm:bed:edit', @apartment_menu_id, '', '#', 'F', '0', 0, '', '', 1, '', NOW(), '', NULL, ''),
('床位删除', '#', 11, 'dorm:bed:remove', @apartment_menu_id, '', '#', 'F', '0', 0, '', '', 1, '', NOW(), '', NULL, '');

INSERT INTO sys_menu
(menu_name, icon, order_num, perms, parent_id, component, router_path, menu_type, menu_status, is_cache, route_name, query_param, is_frame, create_by, create_time, update_by, update_time, remark)
VALUES
('自选规则', 'time', 2, 'dorm:self-select-rule:list', @dorm_menu_id, 'campus/dorm/selfSelectRule/index', 'self-select-rule', 'C', '0', 0, 'DormSelfSelectRule', '', 1, '', NOW(), '', NULL, '宿舍自选规则配置');
SET @self_select_rule_menu_id := LAST_INSERT_ID();

INSERT INTO sys_menu
(menu_name, icon, order_num, perms, parent_id, component, router_path, menu_type, menu_status, is_cache, route_name, query_param, is_frame, create_by, create_time, update_by, update_time, remark)
VALUES
('自动分配', 'operation', 3, 'dorm:assignment:list', @dorm_menu_id, 'campus/dorm/assignment/index', 'assignment', 'C', '0', 0, 'DormAssignment', '', 1, '', NOW(), '', NULL, '宿舍自动分配批次');
SET @assignment_menu_id := LAST_INSERT_ID();

INSERT INTO sys_menu
(menu_name, icon, order_num, perms, parent_id, component, router_path, menu_type, menu_status, is_cache, route_name, query_param, is_frame, create_by, create_time, update_by, update_time, remark)
VALUES
('分配记录', 'list', 4, 'dorm:bed:record:list', @dorm_menu_id, 'campus/dorm/record/index', 'record', 'C', '0', 0, 'DormAssignmentRecord', '', 1, '', NOW(), '', NULL, '宿舍分配记录'),
('自选规则新增', '#', 1, 'dorm:self-select-rule:add', @self_select_rule_menu_id, '', '#', 'F', '0', 0, '', '', 1, '', NOW(), '', NULL, ''),
('自选规则修改', '#', 2, 'dorm:self-select-rule:edit', @self_select_rule_menu_id, '', '#', 'F', '0', 0, '', '', 1, '', NOW(), '', NULL, ''),
('自选规则删除', '#', 3, 'dorm:self-select-rule:remove', @self_select_rule_menu_id, '', '#', 'F', '0', 0, '', '', 1, '', NOW(), '', NULL, ''),
('自动分配新增', '#', 1, 'dorm:assignment:add', @assignment_menu_id, '', '#', 'F', '0', 0, '', '', 1, '', NOW(), '', NULL, ''),
('自动分配导出', '#', 2, 'dorm:assignment:export', @assignment_menu_id, '', '#', 'F', '0', 0, '', '', 1, '', NOW(), '', NULL, '');

INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT tmp.role_id, menu.menu_id
FROM tmp_dorm_role_menu_perms tmp
JOIN sys_menu menu ON menu.perms = tmp.perms;

DROP TEMPORARY TABLE IF EXISTS tmp_dorm_role_menu_perms;
