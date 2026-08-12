-- AI 助手、知识库管理页面及接口权限；不自动绑定角色，避免扩大既有授权。
INSERT INTO sys_menu (menu_name, icon, order_num, perms, parent_id, component, router_path, menu_type,
                      menu_status, is_cache, route_name, query_param, is_frame, create_by, create_time,
                      update_by, update_time, remark)
SELECT 'AI 助手', 'chat-ai', 30, '', 0, 'Layout', 'ai', 'M', '0', 0, 'Ai', '', 1,
       'system', NOW(), '', NULL, '校园知识 Agent'
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE route_name = 'Ai' AND menu_type = 'M');

INSERT INTO sys_menu (menu_name, icon, order_num, perms, parent_id, component, router_path, menu_type,
                      menu_status, is_cache, route_name, query_param, is_frame, create_by, create_time,
                      update_by, update_time, remark)
SELECT '知识库管理', '#', 1, 'ai:knowledge:list', parent.menu_id, 'ai/knowledge/index', 'knowledge', 'C',
       '0', 0, 'AiKnowledge', '', 1, 'system', NOW(), '', NULL, '知识库、可见范围和文档管理'
FROM sys_menu parent WHERE parent.route_name = 'Ai' AND parent.menu_type = 'M'
AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms = 'ai:knowledge:list');

INSERT INTO sys_menu (menu_name, icon, order_num, perms, parent_id, component, router_path, menu_type,
                      menu_status, is_cache, route_name, query_param, is_frame, create_by, create_time,
                      update_by, update_time, remark)
SELECT permission_name, '#', order_no, permission_code, parent.menu_id, '', '#', 'F', '0', 0, '', '', 1,
       'system', NOW(), '', NULL, permission_name
FROM sys_menu parent
JOIN (
    SELECT '知识库查询' permission_name, 1 order_no, 'ai:knowledge:query' permission_code
    UNION ALL SELECT '知识库新增', 2, 'ai:knowledge:add'
    UNION ALL SELECT '知识库修改', 3, 'ai:knowledge:edit'
    UNION ALL SELECT '知识库删除', 4, 'ai:knowledge:remove'
) permissions
WHERE parent.perms = 'ai:knowledge:list' AND parent.menu_type = 'C'
AND NOT EXISTS (SELECT 1 FROM sys_menu existing WHERE existing.perms = permissions.permission_code);

INSERT INTO sys_menu (menu_name, icon, order_num, perms, parent_id, component, router_path, menu_type,
                      menu_status, is_cache, route_name, query_param, is_frame, create_by, create_time,
                      update_by, update_time, remark)
SELECT '知识问答', 'chat-ai', 2, 'ai:chat:use', parent.menu_id, 'ai/chat/index', 'chat', 'C',
       '0', 0, 'AiChat', '', 1, 'system', NOW(), '', NULL, '多会话校园知识问答'
FROM sys_menu parent WHERE parent.route_name = 'Ai' AND parent.menu_type = 'M'
AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms = 'ai:chat:use');
