-- 补齐公寓管理下的宿管操作权限。
-- 本脚本仅新增权限菜单，不创建角色，也不建立角色与权限的绑定关系。

-- 执行前确认“公寓管理”菜单唯一；结果必须为 1。
SELECT COUNT(*) AS apartment_menu_count
FROM sys_menu
WHERE perms = 'dorm:building:list'
  AND menu_type = 'C';

INSERT INTO sys_menu (
    menu_name,
    icon,
    order_num,
    perms,
    parent_id,
    component,
    router_path,
    menu_type,
    menu_status,
    is_cache,
    route_name,
    query_param,
    is_frame,
    create_by,
    create_time,
    update_by,
    update_time,
    remark
)
SELECT
    '自选开放配置',
    '#',
    12,
    'dorm:bed:self-config',
    parent.menu_id,
    '',
    '#',
    'F',
    '0',
    0,
    '',
    '',
    1,
    'system',
    NOW(),
    '',
    NULL,
    '配置学生自选宿舍的开放与关闭'
FROM sys_menu parent
WHERE parent.perms = 'dorm:building:list'
  AND parent.menu_type = 'C'
  AND (
      SELECT COUNT(*)
      FROM sys_menu
      WHERE perms = 'dorm:building:list'
        AND menu_type = 'C'
  ) = 1
  AND NOT EXISTS (
      SELECT 1
      FROM sys_menu existing
      WHERE existing.perms = 'dorm:bed:self-config'
  );

INSERT INTO sys_menu (
    menu_name,
    icon,
    order_num,
    perms,
    parent_id,
    component,
    router_path,
    menu_type,
    menu_status,
    is_cache,
    route_name,
    query_param,
    is_frame,
    create_by,
    create_time,
    update_by,
    update_time,
    remark
)
SELECT
    '床位分配管理',
    '#',
    13,
    'dorm:bed:assign',
    parent.menu_id,
    '',
    '#',
    'F',
    '0',
    0,
    '',
    '',
    1,
    'system',
    NOW(),
    '',
    NULL,
    '办理床位分配、批量分配、退宿和调宿'
FROM sys_menu parent
WHERE parent.perms = 'dorm:building:list'
  AND parent.menu_type = 'C'
  AND (
      SELECT COUNT(*)
      FROM sys_menu
      WHERE perms = 'dorm:building:list'
        AND menu_type = 'C'
  ) = 1
  AND NOT EXISTS (
      SELECT 1
      FROM sys_menu existing
      WHERE existing.perms = 'dorm:bed:assign'
  );
