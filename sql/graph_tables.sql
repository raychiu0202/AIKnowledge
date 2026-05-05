-- =====================================================
-- 知识图谱模块 - 数据库表（全维度实体关系模型）
-- 创建日期: 2026-05-04
-- 说明: 支持 7 种实体类型 + 10 种关系类型
--       MySQL 为主存储，Neo4j 可选（高级图查询）
-- =====================================================

-- ---------------------------------------------------
-- 1. 图谱节点表（统一存储所有实体类型）
-- ---------------------------------------------------
CREATE TABLE IF NOT EXISTS `ak_graph_node` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '节点ID',
    `entity_type`     VARCHAR(32)  NOT NULL                COMMENT '实体类型：DOCUMENT/PERSON/DEPARTMENT/CONCEPT/MEDIA/CATEGORY/TAG',
    `entity_id`       BIGINT       NOT NULL                COMMENT '来源实体ID（文档ID/用户ID/分类ID等）',
    `name`            VARCHAR(255) NOT NULL                COMMENT '节点显示名称',
    `description`     VARCHAR(512) DEFAULT NULL            COMMENT '节点描述',
    `properties`      JSON         DEFAULT NULL            COMMENT '扩展属性（JSON）',
    `neo4j_id`        VARCHAR(64)  DEFAULT NULL            COMMENT 'Neo4j节点ID（可选，Neo4j启用时同步）',
    `status`          TINYINT      NOT NULL DEFAULT 0      COMMENT '状态：0正常 1停用',
    `creator`         VARCHAR(64)  DEFAULT ''              COMMENT '创建者',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         VARCHAR(64)  DEFAULT ''              COMMENT '更新者',
    `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         BIT(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       BIGINT       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_entity` (`entity_type`, `entity_id`, `deleted`, `tenant_id`),
    KEY `idx_entity_type` (`entity_type`),
    KEY `idx_name` (`name`),
    KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB COMMENT='图谱节点表';

-- ---------------------------------------------------
-- 2. 图谱关系表（统一存储所有关系类型）
-- ---------------------------------------------------
CREATE TABLE IF NOT EXISTS `ak_graph_relation` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '关系ID',
    `from_node_id`    BIGINT       NOT NULL                COMMENT '起始节点ID',
    `to_node_id`      BIGINT       NOT NULL                COMMENT '目标节点ID',
    `relation_type`   VARCHAR(64)  NOT NULL                COMMENT '关系类型：AUTHORED/EDITED/VIEWED/DOWNLOADED/BELONGS_TO/REFERENCES/SIMILAR_TO/CONTAINS_MEDIA/MENTIONS/CLASSIFIED',
    `weight`          DECIMAL(5,2) NOT NULL DEFAULT 1.00   COMMENT '关系权重/强度（0-100）',
    `properties`      JSON         DEFAULT NULL            COMMENT '扩展属性（JSON）',
    `neo4j_id`        VARCHAR(64)  DEFAULT NULL            COMMENT 'Neo4j关系ID（可选，Neo4j启用时同步）',
    `creator`         VARCHAR(64)  DEFAULT ''              COMMENT '创建者',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         VARCHAR(64)  DEFAULT ''              COMMENT '更新者',
    `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         BIT(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       BIGINT       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_relation` (`from_node_id`, `to_node_id`, `relation_type`, `deleted`),
    KEY `idx_from_node` (`from_node_id`),
    KEY `idx_to_node` (`to_node_id`),
    KEY `idx_relation_type` (`relation_type`),
    KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB COMMENT='图谱关系表';

-- ---------------------------------------------------
-- 3. 图谱菜单权限（插入系统菜单）
-- ---------------------------------------------------
-- 注意：菜单ID根据实际系统调整，这里使用占位ID
-- 图谱视图已整合到搜索页，权限复用搜索权限 'search:graph'
