-- 文档切片表（语义搜索核心表）
-- 存储文档分块及其向量数据，用于语义检索

USE ry_vue;

CREATE TABLE IF NOT EXISTS `ak_doc_chunk` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '切片ID',
  `doc_id` bigint NOT NULL COMMENT '文档ID',
  `chunk_index` int NOT NULL COMMENT '切片序号（从0开始）',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '切片内容',
  `embedding` json DEFAULT NULL COMMENT '向量数据（JSON数组，768维 nomic-embed-text）',
  `page_number` int DEFAULT NULL COMMENT '页码（预留）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_doc_chunk_index` (`doc_id`, `chunk_index`),
  INDEX `idx_doc_id` (`doc_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文档切片表（语义搜索）';

-- 补丁：添加租户字段（框架自动过滤需要）
ALTER TABLE ak_doc_chunk ADD COLUMN IF NOT EXISTS tenant_id bigint NOT NULL DEFAULT 0 COMMENT '租户编号';
ALTER TABLE ak_doc_chunk ADD INDEX IF NOT EXISTS idx_tenant_id (tenant_id);
