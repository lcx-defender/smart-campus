-- 多租户账号身份模型。
-- 执行前提：已导入 campus/sql/baseline/campus.sql。
-- 关键顺序：先从 sys_user.user_type 和 sys_user_role 迁移数据，再删除旧字段/旧表。

CREATE TABLE IF NOT EXISTS user_identity
(
    identity_id     BIGINT       NOT NULL AUTO_INCREMENT COMMENT '身份ID',
    user_id         BIGINT       NOT NULL COMMENT '账号ID，关联sys_user.user_id',
    tenant_id       BIGINT       NULL COMMENT '租户ID，本轮使用学校ID',
    user_type       CHAR(1)      NOT NULL COMMENT '身份类型：0系统管理员 1教师 2学生 3职工',
    profile_id      BIGINT       NULL COMMENT '身份档案主键',
    display_name    VARCHAR(50)  NOT NULL COMMENT '身份显示名称',
    identity_status CHAR(1)      NOT NULL DEFAULT '0' COMMENT '身份状态：0正常 1停用 2历史 3退休',
    start_time      DATETIME     NULL COMMENT '身份开始时间',
    end_time        DATETIME     NULL COMMENT '身份结束时间',
    is_default      CHAR(1)      NOT NULL DEFAULT '0' COMMENT '是否默认身份：0否 1是',
    create_by       VARCHAR(64)  NULL DEFAULT '' COMMENT '创建者',
    create_time     DATETIME     NULL COMMENT '创建时间',
    update_by       VARCHAR(64)  NULL DEFAULT '' COMMENT '更新者',
    update_time     DATETIME     NULL COMMENT '更新时间',
    remark          VARCHAR(500) NULL DEFAULT '' COMMENT '备注',
    PRIMARY KEY (identity_id),
    UNIQUE KEY uk_user_identity_profile (user_id, tenant_id, user_type, profile_id),
    KEY idx_user_identity_user (user_id),
    KEY idx_user_identity_tenant_type (tenant_id, user_type)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COMMENT = '账号租户身份表';

INSERT INTO user_identity
(user_id, tenant_id, user_type, profile_id, display_name, identity_status, is_default, create_by, create_time, remark)
SELECT u.user_id,
       CASE
           WHEN u.user_type = 1 THEN t.dept_id
           WHEN u.user_type = 2 THEN s.university_id
           ELSE NULL
           END AS tenant_id,
       CAST(u.user_type AS CHAR) AS user_type,
       CASE
           WHEN u.user_type IN (1, 2) THEN u.user_id
           ELSE NULL
           END AS profile_id,
       CASE
           WHEN u.user_type = 1 THEN COALESCE(t.teacher_name, u.nickname)
           WHEN u.user_type = 2 THEN COALESCE(s.student_name, u.nickname)
           ELSE u.nickname
           END AS display_name,
       '0',
       '1',
       '',
       NOW(),
       '由旧 user_type 初始化默认身份'
FROM sys_user u
         LEFT JOIN teacher t ON t.user_id = u.user_id
         LEFT JOIN student s ON s.user_id = u.user_id
WHERE NOT EXISTS (
    SELECT 1
    FROM user_identity ui
    WHERE ui.user_id = u.user_id
      AND ui.user_type = CAST(u.user_type AS CHAR)
      AND (ui.profile_id = CASE WHEN u.user_type IN (1, 2) THEN u.user_id ELSE NULL END
        OR (ui.profile_id IS NULL AND u.user_type NOT IN (1, 2)))
);

ALTER TABLE teacher
    ADD COLUMN identity_id BIGINT NULL COMMENT '身份ID' AFTER user_id,
    ADD COLUMN tenant_id BIGINT NULL COMMENT '租户ID，本轮使用学校ID' AFTER identity_id,
    ADD KEY idx_teacher_identity (identity_id),
    ADD KEY idx_teacher_tenant (tenant_id);

UPDATE teacher t
    JOIN user_identity ui ON ui.user_id = t.user_id AND ui.user_type = '1'
SET t.identity_id = ui.identity_id,
    t.tenant_id = ui.tenant_id;

ALTER TABLE student
    ADD COLUMN identity_id BIGINT NULL COMMENT '身份ID' AFTER user_id,
    ADD COLUMN tenant_id BIGINT NULL COMMENT '租户ID，本轮使用学校ID' AFTER identity_id,
    ADD KEY idx_student_identity (identity_id),
    ADD KEY idx_student_tenant (tenant_id);

UPDATE student s
    JOIN user_identity ui ON ui.user_id = s.user_id AND ui.user_type = '2'
SET s.identity_id = ui.identity_id,
    s.tenant_id = ui.tenant_id;

CREATE TABLE IF NOT EXISTS staff
(
    staff_id        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '职工ID',
    user_id         BIGINT       NOT NULL COMMENT '账号ID',
    identity_id     BIGINT       NOT NULL COMMENT '身份ID',
    tenant_id       BIGINT       NOT NULL COMMENT '租户ID，本轮使用学校ID',
    staff_no        VARCHAR(32)  NOT NULL COMMENT '职工编号',
    staff_name      VARCHAR(50)  NOT NULL COMMENT '职工姓名',
    university_id   BIGINT       NOT NULL COMMENT '所属学校ID',
    dept_id         BIGINT       NULL COMMENT '所属部门ID，可为空',
    staff_type      VARCHAR(32)  NULL COMMENT '职工类型',
    position        VARCHAR(50)  NULL COMMENT '岗位',
    position_status INT          NULL COMMENT '职位状态',
    create_by       VARCHAR(64)  NULL DEFAULT '' COMMENT '创建者',
    create_time     DATETIME     NULL COMMENT '创建时间',
    update_by       VARCHAR(64)  NULL DEFAULT '' COMMENT '更新者',
    update_time     DATETIME     NULL COMMENT '更新时间',
    remark          VARCHAR(500) NULL DEFAULT '' COMMENT '备注',
    PRIMARY KEY (staff_id),
    UNIQUE KEY uk_staff_no_tenant (tenant_id, staff_no),
    UNIQUE KEY uk_staff_identity (identity_id),
    KEY idx_staff_user (user_id),
    KEY idx_staff_tenant_type (tenant_id, staff_type)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COMMENT = '职工表';

CREATE TABLE IF NOT EXISTS sys_identity_role
(
    identity_id BIGINT NOT NULL COMMENT '身份ID',
    tenant_id   BIGINT NULL COMMENT '租户ID',
    user_id     BIGINT NOT NULL COMMENT '账号ID',
    role_id     BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (identity_id, role_id),
    KEY idx_identity_role_user (user_id),
    KEY idx_identity_role_tenant (tenant_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COMMENT = '身份和角色关联表';

INSERT INTO sys_identity_role (identity_id, tenant_id, user_id, role_id)
SELECT ui.identity_id, ui.tenant_id, ur.user_id, ur.role_id
FROM sys_user_role ur
         JOIN user_identity ui ON ui.user_id = ur.user_id AND ui.is_default = '1';

ALTER TABLE sys_user
    DROP COLUMN user_type;

DROP TABLE IF EXISTS sys_user_role;
