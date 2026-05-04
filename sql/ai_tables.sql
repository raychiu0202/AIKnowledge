-- =============================================
-- AI 模块数据库表（功能模块5：AI对话）
-- =============================================

USE ry_vue;

-- 1. AI API 密钥表
CREATE TABLE IF NOT EXISTS `ai_api_key` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `name` varchar(255) NOT NULL COMMENT '名称',
  `api_key` varchar(255) NOT NULL COMMENT 'API 密钥',
  `platform` varchar(64) NOT NULL COMMENT 'AI 平台（TongYi/YiYan/DeepSeek/ZhiPu/Ollama/OpenAI 等）',
  `url` varchar(512) DEFAULT NULL COMMENT 'API 地址（Ollama/自部署时需要）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态（0=开启，1=关闭）',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI API 密钥表';

-- 2. AI 模型表
CREATE TABLE IF NOT EXISTS `ai_model` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `key_id` bigint NOT NULL COMMENT 'API 密钥编号',
  `name` varchar(255) NOT NULL COMMENT '模型名称',
  `model` varchar(128) NOT NULL COMMENT '模型标识（如 llama3, glm-4 等）',
  `platform` varchar(64) NOT NULL COMMENT 'AI 平台',
  `type` tinyint NOT NULL COMMENT '模型类型（1=聊天 2=图片 3=语音 4=视频 5=向量 6=重排）',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态（0=开启，1=关闭）',
  `temperature` double DEFAULT NULL COMMENT '温度参数',
  `max_tokens` int DEFAULT NULL COMMENT '单条回复最大 Token 数',
  `max_contexts` int DEFAULT NULL COMMENT '上下文最大 Message 数',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI 模型表';

-- 3. AI 聊天角色表
CREATE TABLE IF NOT EXISTS `ai_chat_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `name` varchar(255) NOT NULL COMMENT '角色名称',
  `avatar` varchar(512) DEFAULT NULL COMMENT '头像 URL',
  `category` varchar(128) DEFAULT NULL COMMENT '分类',
  `description` varchar(512) DEFAULT NULL COMMENT '描述',
  `system_message` text DEFAULT NULL COMMENT '角色设定（System Prompt）',
  `user_id` bigint DEFAULT NULL COMMENT '创建用户编号（NULL 表示系统内置）',
  `model_id` bigint DEFAULT NULL COMMENT '关联模型编号',
  `knowledge_ids` json DEFAULT NULL COMMENT '关联知识库编号列表',
  `tool_ids` json DEFAULT NULL COMMENT '关联工具编号列表',
  `mcp_client_names` json DEFAULT NULL COMMENT 'MCP 客户端名称列表',
  `public_status` bit(1) NOT NULL DEFAULT b'1' COMMENT '是否公开（0=私有，1=公开）',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态（0=开启，1=关闭）',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI 聊天角色表';

-- 4. AI 聊天对话表
CREATE TABLE IF NOT EXISTS `ai_chat_conversation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `user_id` bigint NOT NULL COMMENT '用户编号',
  `title` varchar(255) NOT NULL DEFAULT '新对话' COMMENT '对话标题',
  `pinned` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否置顶',
  `pinned_time` datetime DEFAULT NULL COMMENT '置顶时间',
  `role_id` bigint DEFAULT NULL COMMENT '角色编号',
  `model_id` bigint DEFAULT NULL COMMENT '模型编号',
  `model` varchar(128) DEFAULT NULL COMMENT '模型标识',
  `system_message` text DEFAULT NULL COMMENT '角色设定',
  `temperature` double DEFAULT NULL COMMENT '温度参数',
  `max_tokens` int DEFAULT NULL COMMENT '单条回复最大 Token 数',
  `max_contexts` int DEFAULT NULL COMMENT '上下文最大 Message 数',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI 聊天对话表';

-- 5. AI 聊天消息表
CREATE TABLE IF NOT EXISTS `ai_chat_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `conversation_id` bigint NOT NULL COMMENT '对话编号',
  `reply_id` bigint DEFAULT NULL COMMENT '回复消息编号',
  `type` varchar(32) NOT NULL COMMENT '消息类型（USER/ASSISTANT/SYSTEM/FUNCTION）',
  `user_id` bigint NOT NULL COMMENT '用户编号',
  `role_id` bigint DEFAULT NULL COMMENT '角色编号',
  `model` varchar(128) DEFAULT NULL COMMENT '模型标识',
  `model_id` bigint DEFAULT NULL COMMENT '模型编号',
  `content` longtext DEFAULT NULL COMMENT '消息内容',
  `reasoning_content` longtext DEFAULT NULL COMMENT '推理内容',
  `use_context` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否使用上下文',
  `segment_ids` json DEFAULT NULL COMMENT '知识库段落编号列表',
  `web_search_pages` json DEFAULT NULL COMMENT '联网搜索结果',
  `attachment_urls` json DEFAULT NULL COMMENT '附件 URL 列表',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_conversation_id` (`conversation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI 聊天消息表';

-- 6. AI 工具表
CREATE TABLE IF NOT EXISTS `ai_tool` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `name` varchar(255) NOT NULL COMMENT '工具名称（Bean 名称）',
  `description` varchar(512) DEFAULT NULL COMMENT '工具描述',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态（0=开启，1=关闭）',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI 工具表';

-- =============================================
-- 初始化数据：Ollama 本地模型（开箱即用）
-- =============================================

-- 初始化 Ollama API Key
INSERT INTO `ai_api_key` (`name`, `api_key`, `platform`, `url`, `status`, `creator`, `updater`) VALUES
('本地 Ollama', 'ollama', 'Ollama', 'http://127.0.0.1:11434', 0, '1', '1');

-- 初始化 Ollama 聊天模型
INSERT INTO `ai_model` (`key_id`, `name`, `model`, `platform`, `type`, `sort`, `status`, `temperature`, `max_tokens`, `max_contexts`, `creator`, `updater`) VALUES
(1, 'Llama 3 (本地)', 'llama3', 'Ollama', 1, 0, 0, 0.7, 4096, 10, '1', '1');

-- =============================================
-- 补充修复（2026-05-03）
-- =============================================

-- 为 AI 表添加 tenant_id（多租户支持）
ALTER TABLE ai_api_key ADD COLUMN tenant_id bigint NOT NULL DEFAULT 1 COMMENT '租户编号';
ALTER TABLE ai_model ADD COLUMN tenant_id bigint NOT NULL DEFAULT 1 COMMENT '租户编号';
ALTER TABLE ai_chat_role ADD COLUMN tenant_id bigint NOT NULL DEFAULT 1 COMMENT '租户编号';
ALTER TABLE ai_chat_conversation ADD COLUMN tenant_id bigint NOT NULL DEFAULT 1 COMMENT '租户编号';
ALTER TABLE ai_chat_message ADD COLUMN tenant_id bigint NOT NULL DEFAULT 1 COMMENT '租户编号';
ALTER TABLE ai_tool ADD COLUMN tenant_id bigint NOT NULL DEFAULT 1 COMMENT '租户编号';

-- JSON 列改为 LONGTEXT（避免空 List 序列化问题）
ALTER TABLE ai_chat_message MODIFY COLUMN segment_ids longtext DEFAULT NULL COMMENT '知识库段落编号列表';
ALTER TABLE ai_chat_message MODIFY COLUMN web_search_pages longtext DEFAULT NULL COMMENT '联网搜索结果';
ALTER TABLE ai_chat_message MODIFY COLUMN attachment_urls longtext DEFAULT NULL COMMENT '附件 URL 列表';
ALTER TABLE ai_chat_role MODIFY COLUMN knowledge_ids longtext DEFAULT NULL COMMENT '关联知识库编号列表';
ALTER TABLE ai_chat_role MODIFY COLUMN tool_ids longtext DEFAULT NULL COMMENT '关联工具编号列表';
ALTER TABLE ai_chat_role MODIFY COLUMN mcp_client_names longtext DEFAULT NULL COMMENT 'MCP 客户端名称列表';

-- 更新模型为实际安装的 llama3.2:1b
UPDATE ai_model SET name = 'Llama 3.2 1B (本地)', model = 'llama3.2:1b' WHERE id = 1;
