-- ----------------------------
-- 数据分类分级管理模块数据库表
-- ----------------------------
SET NAMES utf8mb4;

-- ----------------------------
-- 1. 分级标准表
-- ----------------------------
DROP TABLE IF EXISTS `ak_classify_level`;
CREATE TABLE `ak_classify_level` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分级标准ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '等级名称（如：公开、内部、敏感、重要、核心）',
  `level` tinyint NOT NULL COMMENT '等级数值（1-公开 2-内部 3-敏感 4-重要 5-核心）',
  `color` varchar(7) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '#52c41a' COMMENT '颜色代码',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '等级描述',
  `protection_measures` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '保护措施摘要（JSON数组）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态（0启用 1停用）',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_level_tenant`(`level`, `tenant_id`, `deleted`) USING BTREE,
  INDEX `idx_tenant_id`(`tenant_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '分级标准表';

-- ----------------------------
-- 2. 分类规则表
-- ----------------------------
DROP TABLE IF EXISTS `ak_classify_rule`;
CREATE TABLE `ak_classify_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '规则ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '规则名称',
  `type` tinyint NOT NULL COMMENT '规则类型（1-关键词 2-正则表达式 3-扩展名 4-分类继承）',
  `match_condition` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '匹配条件（关键词/正则/扩展名/分类ID）',
  `suggest_level` tinyint NOT NULL COMMENT '建议密级等级',
  `category_id` bigint NULL DEFAULT NULL COMMENT '关联分类ID（用于分类继承规则）',
  `priority` int NOT NULL DEFAULT 0 COMMENT '优先级（数值越大优先级越高）',
  `enabled` bit(1) NOT NULL DEFAULT b'1' COMMENT '是否启用',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '规则描述',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_type`(`type`) USING BTREE,
  INDEX `idx_tenant_id`(`tenant_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '分类规则表';

-- ----------------------------
-- 3. 分类分级记录表
-- ----------------------------
DROP TABLE IF EXISTS `ak_classify_record`;
CREATE TABLE `ak_classify_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `document_id` bigint NOT NULL COMMENT '文档ID',
  `old_level` tinyint NULL DEFAULT NULL COMMENT '原密级等级',
  `new_level` tinyint NOT NULL COMMENT '新密级等级',
  `source` tinyint NOT NULL COMMENT '来源（1-手动标注 2-规则匹配 3-批量操作）',
  `rule_id` bigint NULL DEFAULT NULL COMMENT '匹配的规则ID（规则匹配时有值）',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_document_id`(`document_id`) USING BTREE,
  INDEX `idx_tenant_id`(`tenant_id`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '分类分级记录表';

-- ----------------------------
-- 4. 分类分级审计日志表
-- ----------------------------
DROP TABLE IF EXISTS `ak_classify_audit`;
CREATE TABLE `ak_classify_audit` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '审计ID',
  `action` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '操作类型（MARK-标注/BATCH-批量/RULE_MATCH-规则匹配/ACCESS_DENY-越权拒绝/LEVEL_CREATE/LEVEL_UPDATE/RULE_CREATE等）',
  `user_id` bigint NOT NULL COMMENT '操作用户ID',
  `user_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作用户名',
  `document_id` bigint NULL DEFAULT NULL COMMENT '目标文档ID',
  `document_title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '文档标题',
  `old_level` tinyint NULL DEFAULT NULL COMMENT '变更前等级',
  `new_level` tinyint NULL DEFAULT NULL COMMENT '变更后等级',
  `detail` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作详情（JSON）',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_action`(`action`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_document_id`(`document_id`) USING BTREE,
  INDEX `idx_tenant_id`(`tenant_id`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '分类分级审计日志表';

-- ----------------------------
-- 为 document 表添加密级字段
-- ----------------------------
ALTER TABLE `document` ADD COLUMN `secret_level` tinyint NOT NULL DEFAULT 1 COMMENT '密级等级（1-公开 2-内部 3-敏感 4-重要 5-核心）' AFTER `category_id`;
ALTER TABLE `document` ADD INDEX `idx_secret_level`(`secret_level`);

-- ----------------------------
-- 初始化数据：5个默认分级标准
-- ----------------------------
INSERT INTO `ak_classify_level` (`id`, `name`, `level`, `color`, `description`, `protection_measures`, `status`, `sort`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`) VALUES
(1, '公开', 1, '#52c41a', '可对外公开的数据', '["无特殊保护要求"]', 0, 1, 'admin', NOW(), 'admin', NOW(), b'0', 1),
(2, '内部', 2, '#1890ff', '仅限组织内部使用的数据', '["内部访问控制","禁止外部传输"]', 0, 2, 'admin', NOW(), 'admin', NOW(), b'0', 1),
(3, '敏感', 3, '#faad14', '包含个人隐私或商业敏感信息', '["访问权限控制","传输加密","操作审计"]', 0, 3, 'admin', NOW(), 'admin', NOW(), b'0', 1),
(4, '重要', 4, '#fa541c', '包含关键业务数据或重要秘密', '["严格访问控制","端到端加密","完整审计","定期审查"]', 0, 4, 'admin', NOW(), 'admin', NOW(), b'0', 1),
(5, '核心', 5, '#f5222d', '包含核心商业秘密或国家秘密相关数据', '["最高权限控制","多重加密","全程审计","泄露预警"]', 0, 5, 'admin', NOW(), 'admin', NOW(), b'0', 1);

-- ----------------------------
-- 初始化数据：默认分类规则
-- ----------------------------
INSERT INTO `ak_classify_rule` (`id`, `name`, `type`, `match_condition`, `suggest_level`, `category_id`, `priority`, `enabled`, `description`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`) VALUES
(1, '机密关键词规则', 1, '机密,绝密,秘密', 4, NULL, 10, b'1', '包含"机密""绝密""秘密"关键词的文档自动标记为重要', 'admin', NOW(), 'admin', NOW(), b'0', 1),
(2, '身份证号正则规则', 2, '\\d{17}[0-9Xx]', 3, NULL, 20, b'1', '包含身份证号的文档自动标记为敏感', 'admin', NOW(), 'admin', NOW(), b'0', 1),
(3, '合同文件扩展名规则', 3, 'pdf,doc,docx', 2, NULL, 5, b'1', '合同类文件自动标记为内部', 'admin', NOW(), 'admin', NOW(), b'0', 1);

-- ----------------------------
-- 菜单权限：分级标准管理
-- ----------------------------
-- 分级标准菜单（二级菜单，挂在文档管理6000下）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(6100, '分级标准', '', 2, 10, 6000, 'classify-level', 'ep:stamp', 'document/ClassifyLevel', 'ClassifyLevel', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 分级标准按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(6101, '分级标准查询', 'classify:level:query', 3, 1, 6100, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(6102, '分级标准创建', 'classify:level:create', 3, 2, 6100, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(6103, '分级标准更新', 'classify:level:update', 3, 3, 6100, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(6104, '分级标准删除', 'classify:level:delete', 3, 4, 6100, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 分类规则菜单
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(6110, '分类规则', '', 2, 11, 6000, 'classify-rule', 'ep:set-up', 'document/ClassifyRule', 'ClassifyRule', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 分类规则按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(6111, '分类规则查询', 'classify:rule:query', 3, 1, 6110, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(6112, '分类规则创建', 'classify:rule:create', 3, 2, 6110, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(6113, '分类规则更新', 'classify:rule:update', 3, 3, 6110, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(6114, '分类规则删除', 'classify:rule:delete', 3, 4, 6110, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(6115, '规则匹配', 'classify:rule:match', 3, 5, 6110, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 分级审计菜单
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(6120, '分级审计', '', 2, 12, 6000, 'classify-audit', 'ep:document', 'document/ClassifyAudit', 'ClassifyAudit', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 分级审计按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(6121, '审计日志查询', 'classify:audit:query', 3, 1, 6120, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 分级标注权限（挂在文档列表6001下）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(6130, '分级标注', 'classify:apply:mark', 3, 10, 6001, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(6131, '批量分级', 'classify:apply:batch', 3, 11, 6001, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(6132, 'AI分级建议', 'classify:apply:suggest', 3, 12, 6001, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
