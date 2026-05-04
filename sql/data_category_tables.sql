-- ----------------------------
-- 数据分类维度增强（合规分类 - GB/T 43697-2024）
-- ----------------------------
SET NAMES utf8mb4;

-- ----------------------------
-- 1. 数据分类表（合规维度，区别于 document_category 内容分类）
-- ----------------------------
DROP TABLE IF EXISTS `ak_data_category`;
CREATE TABLE `ak_data_category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '数据分类ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类名称（如：个人信息类、商业秘密类）',
  `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类编码（如：PERSONAL_INFO、BUSINESS_SECRET）',
  `parent_id` bigint NOT NULL DEFAULT 0 COMMENT '父分类ID（0为顶级）',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '分类描述',
  `default_secret_level` tinyint NULL DEFAULT NULL COMMENT '默认建议密级等级（1-公开 2-内部 3-敏感 4-重要 5-核心）',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态（0启用 1停用）',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_code_tenant`(`code`, `tenant_id`, `deleted`) USING BTREE,
  INDEX `idx_parent_id`(`parent_id`) USING BTREE,
  INDEX `idx_tenant_id`(`tenant_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '数据分类表（合规维度 - GB/T 43697）';

-- ----------------------------
-- 2. 初始化数据：5个默认数据分类（对齐 GB/T 43697-2024）
-- ----------------------------
INSERT INTO `ak_data_category` (`id`, `name`, `code`, `parent_id`, `description`, `default_secret_level`, `sort`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`) VALUES
(1, '个人信息类', 'PERSONAL_INFO', 0, '包含个人身份、联系方式、生物特征等个人信息的数据', 3, 1, 0, 'admin', NOW(), 'admin', NOW(), b'0', 1),
(2, '商业秘密类', 'BUSINESS_SECRET', 0, '包含企业经营策略、技术秘密、客户资源等商业秘密数据', 4, 2, 0, 'admin', NOW(), 'admin', NOW(), b'0', 1),
(3, '经营数据类', 'BUSINESS_DATA', 0, '包含财务数据、销售数据、生产数据等企业经营数据', 3, 3, 0, 'admin', NOW(), 'admin', NOW(), b'0', 1),
(4, '公开信息类', 'PUBLIC_INFO', 0, '可对外公开的信息，如产品介绍、新闻公告等', 1, 4, 0, 'admin', NOW(), 'admin', NOW(), b'0', 1),
(5, '内部管理类', 'INTERNAL_MGMT', 0, '内部管理制度、流程文档、会议纪要等', 2, 5, 0, 'admin', NOW(), 'admin', NOW(), b'0', 1);

-- ----------------------------
-- 3. 分类规则表增加 data_category_id 字段
-- ----------------------------
ALTER TABLE `ak_classify_rule` ADD COLUMN `data_category_id` bigint NULL DEFAULT NULL COMMENT '关联数据分类ID（合规维度）' AFTER `category_id`;
ALTER TABLE `ak_classify_rule` ADD INDEX `idx_data_category_id`(`data_category_id`) USING BTREE;

-- ----------------------------
-- 4. 文档表增加 data_category_id 字段
-- ----------------------------
ALTER TABLE `document` ADD COLUMN `data_category_id` bigint NULL DEFAULT NULL COMMENT '数据分类ID（合规维度）' AFTER `secret_level`;
ALTER TABLE `document` ADD INDEX `idx_data_category_id`(`data_category_id`) USING BTREE;

-- ----------------------------
-- 5. 菜单权限：数据分类管理
-- ----------------------------
-- 数据分类菜单（二级菜单，挂在文档管理6000下）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(6140, '数据分类', '', 2, 9, 6000, 'data-category', 'ep:collection', 'document/DataCategory', 'DataCategory', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 数据分类按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(6141, '数据分类查询', 'data-category:query', 3, 1, 6140, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(6142, '数据分类创建', 'data-category:create', 3, 2, 6140, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(6143, '数据分类更新', 'data-category:update', 3, 3, 6140, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
(6144, '数据分类删除', 'data-category:delete', 3, 4, 6140, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 将数据分类权限赋予管理员角色（role_id=1）
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`) VALUES
(1, 6140, 'admin', NOW(), 'admin', NOW(), b'0', 1),
(1, 6141, 'admin', NOW(), 'admin', NOW(), b'0', 1),
(1, 6142, 'admin', NOW(), 'admin', NOW(), b'0', 1),
(1, 6143, 'admin', NOW(), 'admin', NOW(), b'0', 1),
(1, 6144, 'admin', NOW(), 'admin', NOW(), b'0', 1);
