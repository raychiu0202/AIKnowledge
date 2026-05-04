-- 搜索相关数据库表
-- 创建日期: 2026-05-01

USE ry_vue;

-- 搜索历史表
CREATE TABLE IF NOT EXISTS `ak_search_history` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '搜索历史ID',
    `user_id` bigint NOT NULL COMMENT '用户ID',
    `keyword` varchar(500) NOT NULL COMMENT '搜索关键词',
    `search_type` varchar(20) NOT NULL DEFAULT 'keyword' COMMENT '搜索类型（keyword/semantic/mixed）',
    `result_count` int NOT NULL DEFAULT 0 COMMENT '结果数量',
    `search_time` datetime NOT NULL COMMENT '搜索时间',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_search_time` (`search_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='搜索历史表';
