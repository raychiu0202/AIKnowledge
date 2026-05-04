-- 搜索模块菜单权限
-- 创建日期: 2026-05-01

USE ry_vue;

-- 获取文档搜索菜单ID（已存在，菜单路径 /document/search）
-- 先查找文档搜索菜单是否存在
SET @search_menu_id = (SELECT id FROM system_menu WHERE path = 'search' AND parent_id = (SELECT id FROM system_menu WHERE path = 'document' LIMIT 1) LIMIT 1);

-- 如果搜索菜单不存在，创建
-- 注意：实际菜单已存在于文档管理菜单下，这里只添加权限按钮

-- 查找文档管理的菜单ID（父菜单）
SET @doc_parent_id = (SELECT id FROM system_menu WHERE path = 'document' AND type = 1 LIMIT 1);

-- 查找文档搜索菜单
SET @search_page_id = (SELECT id FROM system_menu WHERE path = 'search' AND parent_id = @doc_parent_id LIMIT 1);

-- 如果搜索页面菜单不存在，插入
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, status, component_name, creator, create_time, updater, update_time, deleted)
SELECT '文档搜索', '', 2, 50, @doc_parent_id, 'search', 'ep:search', 'document/Search', 0, 'DocumentSearch', 'admin', NOW(), 'admin', NOW(), b'0'
-- NOTE: component must be 'document/Search' (NOT 'document/document/Search')
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE path = 'search' AND parent_id = @doc_parent_id);

-- 重新获取搜索菜单ID
SET @search_page_id = (SELECT id FROM system_menu WHERE path = 'search' AND parent_id = @doc_parent_id LIMIT 1);

-- 搜索查询权限
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, status, creator, create_time, updater, update_time, deleted)
SELECT '搜索查询', 'search:query', 3, 1, @search_page_id, '', '', '', 0, '', 'admin', NOW(), 'admin', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'search:query');

-- 搜索同步权限
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, status, creator, create_time, updater, update_time, deleted)
SELECT '搜索同步', 'search:sync', 3, 2, @search_page_id, '', '', '', 0, '', 'admin', NOW(), 'admin', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'search:sync');

-- 给超级管理员角色（ID=1）授予搜索权限
SET @search_query_id = (SELECT id FROM system_menu WHERE permission = 'search:query' LIMIT 1);
SET @search_sync_id = (SELECT id FROM system_menu WHERE permission = 'search:sync' LIMIT 1);

INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, @search_query_id, 'admin', NOW(), 'admin', NOW(), b'0', 1
FROM DUAL WHERE @search_query_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM system_role_menu WHERE role_id = 1 AND menu_id = @search_query_id);

INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, @search_sync_id, 'admin', NOW(), 'admin', NOW(), b'0', 1
FROM DUAL WHERE @search_sync_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM system_role_menu WHERE role_id = 1 AND menu_id = @search_sync_id);

-- 如果搜索页面菜单也是新的，也授权
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, @search_page_id, 'admin', NOW(), 'admin', NOW(), b'0', 1
FROM DUAL WHERE @search_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM system_role_menu WHERE role_id = 1 AND menu_id = @search_page_id);
