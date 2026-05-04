# 企业级 AI 知识库管理平台 - 数据库设计文档（合并版）

**版本**：1.2
**日期**：2026-05-04
**数据库**：MySQL 8.0+
**文档类型**：数据库设计规范文档

> **升级提示**：Spring Boot 3.x 升级已完成（2026-05-03），AI 模块已启用。知识库相关表（`ai_knowledge`、`ai_knowledge_document`、`ai_knowledge_segment`）待创建。

**文档说明**：
- 本文档合并了AIOS系统管理和AIknowledgeDocs知识库功能的数据库设计
- 数据库变更必须先更新本文档，再执行 SQL 脚本
- 新增表或修改表结构时请及时更新本文档

---

## 1. 数据库概述

### 1.1 数据库基本信息

| 属性 | 值 |
|------|-----|
| 数据库名称 | `ak_db` |
| 字符集 | `utf8mb4` |
| 排序规则 | `utf8mb4_unicode_ci` |
| 时区 | `+08:00` |

### 1.2 命名规范

**表命名**：
- 系统管理表以 `sys_` 为前缀（用户、角色、权限、部门等）
- 知识库业务表以 `ak_` 为前缀（文档、分类、标签等）
- 使用小写字母和下划线
- 名词复数形式

**字段命名**：
- 使用小写字母和下划线
- 布尔类型使用 `is_` 前缀
- 时间字段使用 `_time` 后缀
- ID 字段使用 `*_id` 后缀

**索引命名**：
- 普通索引：`idx_表名_字段名`
- 唯一索引：`uk_表名_字段名`
- 全文索引：`ft_表名_字段名`

### 1.3 表分类

| 分类 | 说明 | 表前缀 |
|------|------|--------|
| 系统用户管理 | 用户、角色、权限相关 | `sys_user`, `sys_role`, `sys_menu` |
| 系统部门管理 | 部门组织架构 | `sys_dept` |
| 文档管理 | 文档、分类、标签相关 | `ak_doc`, `ak_category`, `ak_tag` |
| 数据分类分级 | 分级标准、规则、记录、审计 | `ak_classify_level`, `ak_classify_rule`, `ak_classify_record`, `ak_classify_audit` |
| 搜索相关 | 文档切片、向量相关 | `ak_doc_chunk` |
| AI 问答 | 对话历史、推荐相关 | `ak_chat_history`, `ak_recommendation` |
| 知识库（内部） | 系统默认知识库配置、文档分段、向量化数据 | `ai_knowledge`, `ai_knowledge_document`, `ai_knowledge_segment` |
| 知识图谱 | 图谱节点、关系相关 | `ak_graph_node`, `ak_graph_relation` |
| 系统管理 | 审计日志、配置相关 | `sys_oper_log`, `sys_login_log`, `sys_config` |

---

## 2. 系统用户管理相关表（来自AIOS）

### 2.1 用户表 (sys_user)

**表说明**：存储用户基本信息

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| user_id | BIGINT | - | NO | AUTO_INCREMENT | 用户ID |
| username | VARCHAR | 30 | NO | - | 用户名 |
| password | VARCHAR | 100 | NO | - | 密码 |
| nick_name | VARCHAR | 30 | NO | - | 用户昵称 |
| user_type | TINYINT | - | NO | 1 | 用户类型 |
| email | VARCHAR | 50 | YES | '' | 用户邮箱 |
| phonenumber | VARCHAR | 11 | YES | '' | 手机号码 |
| sex | CHAR | 1 | YES | '0' | 性别 |
| avatar | VARCHAR | 100 | YES | '' | 头像地址 |
| status | CHAR | 1 | NO | '0' | 帐号状态（0正常 1停用） |
| del_flag | CHAR | 1 | NO | '0' | 删除标志（0正常 1删除） |
| login_ip | VARCHAR | 128 | YES | '' | 最后登录IP |
| login_date | DATETIME | - | YES | NULL | 最后登录时间 |
| dept_id | BIGINT | - | YES | NULL | 部门ID |
| create_by | VARCHAR | 64 | YES | '' | 创建者 |
| create_time | DATETIME | - | YES | NULL | 创建时间 |
| update_by | VARCHAR | 64 | YES | '' | 更新者 |
| update_time | DATETIME | - | YES | NULL | 更新时间 |
| remark | VARCHAR | 500 | YES | NULL | 备注信息 |

**索引**：
```sql
PRIMARY KEY (`user_id`)
UNIQUE KEY `uk_username` (`username`)
KEY `idx_dept_id` (`dept_id`)
KEY `idx_email` (`email`)
KEY `idx_phonenumber` (`phonenumber`)
```

### 2.2 角色表 (sys_role)

**表说明**：存储角色信息

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| role_id | BIGINT | - | NO | AUTO_INCREMENT | 角色ID |
| role_name | VARCHAR | 30 | NO | - | 角色名称 |
| role_key | VARCHAR | 100 | NO | - | 角色权限字符串 |
| role_sort | INT | - | NO | - | 显示顺序 |
| data_scope | CHAR | 1 | NO | '1' | 数据范围（1全部 2自定 3本部门 4本部门及以下） |
| menu_check_strictly | TINYINT | - | NO | 1 | 菜单树选择项关联显示 |
| dept_check_strictly | TINYINT | - | NO | 1 | 部门树选择项关联显示 |
| status | CHAR | 1 | NO | '0' | 角色状态（0正常 1停用） |
| del_flag | CHAR | 1 | NO | '0' | 删除标志（0正常 1删除） |
| create_by | VARCHAR | 64 | YES | '' | 创建者 |
| create_time | DATETIME | - | YES | NULL | 创建时间 |
| update_by | VARCHAR | 64 | YES | '' | 更新者 |
| update_time | DATETIME | - | YES | NULL | 更新时间 |
| remark | VARCHAR | 500 | YES | NULL | 备注信息 |

**索引**：
```sql
PRIMARY KEY (`role_id`)
UNIQUE KEY `uk_role_key` (`role_key`)
KEY `idx_status` (`status`)
```

### 2.3 用户角色关联表 (sys_user_role)

**表说明**：用户与角色多对多关联

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| user_id | BIGINT | - | NO | - | 用户ID |
| role_id | BIGINT | - | NO | - | 角色ID |

**索引**：
```sql
PRIMARY KEY (`user_id`, `role_id`)
KEY `idx_role_id` (`role_id`)
```

### 2.4 权限菜单表 (sys_menu)

**表说明**：存储菜单权限信息

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| menu_id | BIGINT | - | NO | AUTO_INCREMENT | 菜单ID |
| menu_name | VARCHAR | 50 | NO | - | 菜单名称 |
| parent_id | BIGINT | - | YES | 0 | 父菜单ID |
| order_num | INT | - | YES | 0 | 显示顺序 |
| path | VARCHAR | 200 | YES | '' | 路由地址 |
| component | VARCHAR | 255 | YES | NULL | 组件路径 |
| query | VARCHAR | 255 | YES | NULL | 路由参数 |
| is_frame | INT | - | YES | 1 | 是否为外链（0是 1否） |
| is_cache | INT | - | YES | 0 | 是否缓存（0缓存 1不缓存） |
| menu_type | CHAR | 1 | YES | '' | 菜单类型（M目录 C菜单 F按钮） |
| visible | INT | - | YES | 1 | 菜单状态（0隐藏 1显示） |
| status | CHAR | 1 | YES | '0' | 菜单状态（0正常 1停用） |
| perms | VARCHAR | 100 | YES | NULL | 权限标识 |
| icon | VARCHAR | 100 | YES | '#' | 菜单图标 |
| create_by | VARCHAR | 64 | YES | '' | 创建者 |
| create_time | DATETIME | - | YES | NULL | 创建时间 |
| update_by | VARCHAR | 64 | YES | '' | 更新者 |
| update_time | DATETIME | - | YES | NULL | 更新时间 |
| remark | VARCHAR | 500 | YES | NULL | 备注信息 |

**索引**：
```sql
PRIMARY KEY (`menu_id`)
KEY `idx_parent_id` (`parent_id`)
```

### 2.5 角色菜单关联表 (sys_role_menu)

**表说明**：角色与菜单多对多关联

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| role_id | BIGINT | - | NO | - | 角色ID |
| menu_id | BIGINT | - | NO | - | 菜单ID |

**索引**：
```sql
PRIMARY KEY (`role_id`, `menu_id`)
KEY `idx_menu_id` (`menu_id`)
```

### 2.6 部门表 (sys_dept)

**表说明**：存储组织架构部门信息

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| dept_id | BIGINT | - | NO | AUTO_INCREMENT | 部门ID |
| dept_name | VARCHAR | 30 | NO | - | 部门名称 |
| parent_id | BIGINT | - | YES | 0 | 父部门ID |
| ancestors | VARCHAR | 500 | YES | '' | 祖级列表 |
| order_num | INT | - | NO | 0 | 显示顺序 |
| leader | VARCHAR | 20 | YES | '' | 负责人 |
| phone | VARCHAR | 11 | YES | '' | 联系电话 |
| email | VARCHAR | 50 | YES | '' | 邮箱 |
| status | CHAR | 1 | NO | '0' | 部门状态（0正常 1停用） |
| del_flag | CHAR | 1 | NO | '0' | 删除标志（0正常 1删除） |
| create_by | VARCHAR | 64 | YES | '' | 创建者 |
| create_time | DATETIME | - | YES | NULL | 创建时间 |
| update_by | VARCHAR | 64 | YES | '' | 更新者 |
| update_time | DATETIME | - | YES | NULL | 更新时间 |

**索引**：
```sql
PRIMARY KEY (`dept_id`)
KEY `idx_parent_id` (`parent_id`)
KEY `idx_status` (`status`)
```

---

## 3. 文档管理相关表（来自AIknowledgeDocs）

### 3.1 文档主表 (ak_doc)

**表说明**：存储文档元数据信息

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| name | VARCHAR | 255 | NO | - | 文档名称 |
| type | VARCHAR | 50 | YES | NULL | 文件类型（pdf、doc、docx等） |
| size | BIGINT | - | YES | NULL | 文件大小（字节） |
| minio_path | VARCHAR | 500 | YES | NULL | MinIO存储路径 |
| preview_path | VARCHAR | 500 | YES | NULL | 预览文件路径 |
| version | VARCHAR | 20 | NO | '1.0' | 版本号 |
| secret_level | TINYINT | - | NO | 1 | 密级（1-5） |
| category_id | BIGINT | - | YES | NULL | 分类ID |
| uploader_id | BIGINT | - | NO | - | 上传者ID（关联sys_user.user_id） |
| upload_time | DATETIME | - | YES | NULL | 上传时间 |
| md5 | VARCHAR | 64 | YES | NULL | 文件MD5 |
| status | TINYINT | - | NO | 1 | 状态（1正常 2处理中 3失败） |
| view_count | INT | - | NO | 0 | 查看次数 |
| download_count | INT | - | NO | 0 | 下载次数 |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |
| deleted | TINYINT | - | NO | 0 | 是否删除（0否 1是） |

**索引**：
```sql
PRIMARY KEY (`id`)
KEY `idx_category_id` (`category_id`)
KEY `idx_uploader_id` (`uploader_id`)
KEY `idx_upload_time` (`upload_time`)
KEY `idx_md5` (`md5`)
KEY `idx_secret_level` (`secret_level`)
```

### 3.2 文档内容表 (ak_doc_content)

**表说明**：存储文档纯文本内容（用于搜索）

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| doc_id | BIGINT | - | NO | - | 文档ID（主键） |
| plain_text | LONGTEXT | - | YES | NULL | 纯文本内容 |
| html_content | LONGTEXT | - | YES | NULL | HTML格式内容 |
| extract_time | DATETIME | - | YES | NULL | 提取时间 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**：
```sql
PRIMARY KEY (`doc_id`)
FULLTEXT KEY `ft_plain_text` (`plain_text`) WITH PARSER ngram
```

### 3.3 文档版本表 (ak_doc_version)

**表说明**：存储文档历史版本

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| doc_id | BIGINT | - | NO | - | 文档ID |
| version | VARCHAR | 20 | NO | - | 版本号 |
| minio_path | VARCHAR | 500 | YES | NULL | MinIO存储路径 |
| size | BIGINT | - | YES | NULL | 文件大小 |
| uploader_id | BIGINT | - | NO | - | 上传者ID |
| upload_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 上传时间 |
| comment | VARCHAR | 500 | YES | NULL | 版本说明 |

**索引**：
```sql
PRIMARY KEY (`id`)
UNIQUE KEY `uk_doc_version` (`doc_id`, `version`)
KEY `idx_doc_id` (`doc_id`)
KEY `idx_upload_time` (`upload_time`)
```

### 3.4 分类表 (ak_category)

**表说明**：存储文档分类树

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| name | VARCHAR | 100 | NO | - | 分类名称 |
| parent_id | BIGINT | - | NO | 0 | 父分类ID |
| level | INT | - | NO | 1 | 层级 |
| path | VARCHAR | 500 | YES | NULL | 分类路径 |
| icon | VARCHAR | 100 | YES | NULL | 图标 |
| sort | INT | - | NO | 0 | 排序 |
| doc_count | INT | - | NO | 0 | 文档数量（冗余） |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |
| deleted | TINYINT | - | NO | 0 | 是否删除（0否 1是） |

**索引**：
```sql
PRIMARY KEY (`id`)
KEY `idx_parent_id` (`parent_id`)
KEY `idx_level` (`level`)
```

### 3.5 标签表 (ak_tag)

**表说明**：存储标签信息

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| name | VARCHAR | 50 | NO | - | 标签名称（唯一） |
| color | VARCHAR | 20 | YES | NULL | 标签颜色 |
| doc_count | INT | - | NO | 0 | 文档数量（冗余） |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**：
```sql
PRIMARY KEY (`id`)
UNIQUE KEY `uk_name` (`name`)
```

### 3.6 文档标签关联表 (ak_doc_tag)

**表说明**：文档与标签多对多关联

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| doc_id | BIGINT | - | NO | - | 文档ID |
| tag_id | BIGINT | - | NO | - | 标签ID |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |

**索引**：
```sql
PRIMARY KEY (`id`)
UNIQUE KEY `uk_doc_tag` (`doc_id`, `tag_id`)
KEY `idx_tag_id` (`tag_id`)
```

---

## 3.7 数据分类分级管理相关表

### 3.7.1 数据分级标准表 (ak_classify_level)

**表说明**：存储数据安全分级标准定义

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| name | VARCHAR | 30 | NO | - | 等级名称（公开/内部/敏感/重要/核心） |
| code | VARCHAR | 20 | NO | - | 等级编码（public/internal/sensitive/important/core） |
| level | TINYINT | - | NO | - | 等级序号（1-5） |
| description | VARCHAR | 500 | YES | NULL | 等级描述 |
| protection_measures | JSON | - | YES | NULL | 保护措施配置（加密、审计、下载控制等） |
| color | VARCHAR | 20 | YES | NULL | 前端展示颜色 |
| icon | VARCHAR | 50 | YES | NULL | 前端展示图标 |
| status | TINYINT | - | NO | 0 | 状态（0启用 1停用） |
| sort | INT | - | NO | 0 | 排序 |
| creator | VARCHAR | 64 | YES | '' | 创建者 |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| updater | VARCHAR | 64 | YES | '' | 更新者 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |
| deleted | BIT | 1 | NO | b'0' | 是否删除 |
| tenant_id | BIGINT | - | NO | 0 | 租户编号 |

**索引**：
```sql
PRIMARY KEY (`id`)
UNIQUE KEY `uk_code` (`code`)
UNIQUE KEY `uk_level` (`level`)
KEY `idx_status` (`status`)
```

**protection_measures JSON 示例**：
```json
{
  "encryptAtRest": true,
  "encryptInTransit": true,
  "auditAccess": true,
  "allowDownload": false,
  "allowPreview": true,
  "watermark": true,
  "retentionDays": 365,
  "dataMasking": ["phone", "email", "idCard"]
}
```

### 3.7.2 分类分级规则表 (ak_classify_rule)

**表说明**：存储数据分类分级匹配规则

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| name | VARCHAR | 100 | NO | - | 规则名称 |
| category_id | BIGINT | - | YES | NULL | 关联分类ID（空表示全局规则） |
| level_id | BIGINT | - | NO | - | 建议的分级等级 |
| rule_type | VARCHAR | 20 | NO | - | 规则类型（keyword/regex/extension/category） |
| rule_config | JSON | - | NO | - | 规则配置 |
| priority | INT | - | NO | 0 | 优先级（数字越大优先级越高） |
| description | VARCHAR | 500 | YES | NULL | 规则说明 |
| status | TINYINT | - | NO | 0 | 状态（0启用 1停用） |
| creator | VARCHAR | 64 | YES | '' | 创建者 |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| updater | VARCHAR | 64 | YES | '' | 更新者 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |
| deleted | BIT | 1 | NO | b'0' | 是否删除 |
| tenant_id | BIGINT | - | NO | 0 | 租户编号 |

**索引**：
```sql
PRIMARY KEY (`id`)
KEY `idx_category_id` (`category_id`)
KEY `idx_level_id` (`level_id`)
KEY `idx_rule_type` (`rule_type`)
KEY `idx_status` (`status`)
```

**rule_config JSON 示例**：
```json
// keyword 类型
{"keywords": ["机密", "绝密", "内部资料", "仅限内部使用"], "matchMode": "any"}

// regex 类型
{"pattern": "\\b\\d{17}[\\dXx]\\b", "description": "身份证号"}

// extension 类型
{"extensions": [".doc", ".pdf", ".xlsx"]}

// category 类型
{"categoryIds": [1, 2, 3], "inheritFromParent": true}
```

### 3.7.3 分类分级记录表 (ak_classify_record)

**表说明**：存储数据分类分级操作记录

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| target_type | VARCHAR | 20 | NO | - | 目标类型（document/knowledge_base） |
| target_id | BIGINT | - | NO | - | 目标ID |
| level_id | BIGINT | - | NO | - | 分级等级 |
| category_id | BIGINT | - | YES | NULL | 分类ID |
| classify_type | VARCHAR | 20 | NO | - | 分级方式（manual/auto/suggest） |
| classifier_id | BIGINT | - | NO | - | 分级操作人 |
| classify_time | DATETIME | - | NO | - | 分级时间 |
| review_status | TINYINT | - | NO | 0 | 审核状态（0待审核 1已通过 2已驳回） |
| reviewer_id | BIGINT | - | YES | NULL | 审核人 |
| review_time | DATETIME | - | YES | NULL | 审核时间 |
| review_remark | VARCHAR | 500 | YES | NULL | 审核备注 |
| creator | VARCHAR | 64 | YES | '' | 创建者 |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| updater | VARCHAR | 64 | YES | '' | 更新者 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |
| deleted | BIT | 1 | NO | b'0' | 是否删除 |
| tenant_id | BIGINT | - | NO | 0 | 租户编号 |

**索引**：
```sql
PRIMARY KEY (`id`)
KEY `idx_target` (`target_type`, `target_id`)
KEY `idx_classifier` (`classifier_id`)
KEY `idx_review_status` (`review_status`)
KEY `idx_classify_time` (`classify_time`)
```

### 3.7.4 分类分级审计日志表 (ak_classify_audit)

**表说明**：存储分类分级操作的审计日志

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| user_id | BIGINT | - | NO | - | 操作用户ID |
| operation | VARCHAR | 50 | NO | - | 操作类型（classify/reclassify/review/access_deny） |
| target_type | VARCHAR | 20 | YES | NULL | 目标类型 |
| target_id | BIGINT | YES | NULL | 目标ID |
| old_level_id | BIGINT | YES | NULL | 变更前分级 |
| new_level_id | BIGINT | YES | NULL | 变更后分级 |
| ip | VARCHAR | 45 | YES | NULL | 操作IP |
| detail | TEXT | - | YES | NULL | 操作详情（JSON） |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 操作时间 |
| tenant_id | BIGINT | - | NO | 0 | 租户编号 |

**索引**：
```sql
PRIMARY KEY (`id`)
KEY `idx_user_time` (`user_id`, `create_time`)
KEY `idx_operation` (`operation`)
KEY `idx_target` (`target_type`, `target_id`)
KEY `idx_create_time` (`create_time`)
```

---

## 4. 搜索相关表（来自AIknowledgeDocs）

### 4.1 文档切片表 (ak_doc_chunk)

**表说明**：存储文档切片和向量数据

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| doc_id | BIGINT | - | NO | - | 文档ID |
| chunk_index | INT | - | NO | 0 | 切片序号 |
| content | TEXT | - | NO | - | 切片内容 |
| embedding | JSON | - | YES | NULL | 向量数据（JSON数组） |
| page_number | INT | - | YES | NULL | 页码 |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**：
```sql
PRIMARY KEY (`id`)
UNIQUE KEY `uk_doc_chunk_index` (`doc_id`, `chunk_index`)
KEY `idx_doc_id` (`doc_id`)
FULLTEXT KEY `ft_content` (`content`) WITH PARSER ngram
```

### 4.2 搜索历史表 (ak_search_history)

**表说明**：存储用户搜索历史

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| user_id | BIGINT | - | NO | - | 用户ID（关联sys_user.user_id） |
| keyword | VARCHAR | 200 | YES | NULL | 搜索关键词 |
| search_type | VARCHAR | 20 | NO | - | 搜索类型（keyword、semantic、mixed） |
| result_count | INT | - | YES | NULL | 结果数量 |
| search_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 搜索时间 |

**索引**：
```sql
PRIMARY KEY (`id`)
KEY `idx_user_id` (`user_id`)
KEY `idx_search_time` (`search_time`)
```

---

## 5. AI 问答相关表（来自AIknowledgeDocs）

### 5.1 对话历史表 (ak_chat_history)

**表说明**：存储AI对话历史

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| user_id | BIGINT | - | NO | - | 用户ID（关联sys_user.user_id） |
| type | VARCHAR | 20 | NO | - | 对话类型（chat、rag） |
| question | TEXT | - | NO | - | 问题 |
| answer | TEXT | - | YES | NULL | 回答 |
| references | JSON | - | YES | NULL | 引用文档（JSON数组） |
| model | VARCHAR | 50 | YES | NULL | 使用的模型 |
| prompt_tokens | INT | - | YES | NULL | Prompt tokens |
| completion_tokens | INT | - | YES | NULL | Completion tokens |
| total_tokens | INT | - | YES | NULL | 总tokens |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |

**索引**：
```sql
PRIMARY KEY (`id`)
KEY `idx_user_id` (`user_id`)
KEY `idx_type` (`type`)
KEY `idx_create_time` (`create_time`)
```

### 5.2 推荐记录表 (ak_recommendation)

**表说明**：存储智能推荐记录

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| user_id | BIGINT | - | NO | - | 用户ID（关联sys_user.user_id） |
| strategy | VARCHAR | 50 | NO | - | 推荐策略（userBehavior、semanticSimilarity、hybrid） |
| trigger_doc_id | BIGINT | - | YES | NULL | 触发推荐文档ID |
| recommended_doc_id | BIGINT | - | NO | - | 推荐文档ID |
| score | DECIMAL | 5,4 | YES | NULL | 推荐分数 |
| reason | VARCHAR | 500 | YES | NULL | 推荐原因 |
| is_clicked | TINYINT | - | NO | 0 | 是否点击（1是 0否） |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |

**索引**：
```sql
PRIMARY KEY (`id`)
KEY `idx_user_id` (`user_id`)
KEY `idx_trigger_doc_id` (`trigger_doc_id`)
KEY `idx_recommended_doc_id` (`recommended_doc_id`)
KEY `idx_create_time` (`create_time`)
```

---

## 5.5 知识库相关表（系统内部使用）

> **设计理念：文档即知识**。以下表作为系统内部实现，不暴露独立的知识库管理界面。系统启动时自动创建默认知识库，文档发布时自动关联和分段向量化。

### 5.5.1 知识库表 (ai_knowledge)

**表说明**：存储系统默认知识库配置（通常仅1条记录，全局配置向量模型和检索参数）

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| name | VARCHAR | 100 | NO | - | 知识库名称 |
| description | VARCHAR | 500 | YES | NULL | 知识库描述 |
| embedding_model_id | BIGINT | - | NO | - | 向量模型编号（关联 ai_model.id） |
| embedding_model | VARCHAR | 100 | YES | NULL | 模型标识（冗余字段） |
| top_k | INT | - | NO | 4 | 检索时返回的相似分段数 |
| similarity_threshold | DOUBLE | - | NO | 0.5 | 相似度阈值 |
| status | TINYINT | - | NO | 0 | 状态（0启用 1停用） |
| creator | VARCHAR | 64 | YES | '' | 创建者 |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| updater | VARCHAR | 64 | YES | '' | 更新者 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |
| deleted | BIT | - | NO | 0 | 是否删除 |
| tenant_id | BIGINT | - | NO | 1 | 租户编号 |

**索引**：
```sql
PRIMARY KEY (`id`)
KEY `idx_embedding_model_id` (`embedding_model_id`)
KEY `idx_tenant_id` (`tenant_id`)
```

### 5.5.2 知识库文档表 (ai_knowledge_document)

**表说明**：存储已发布文档的分段元数据，关联文档管理的 document 表。文档发布时自动创建记录，删除时级联清除。

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| knowledge_id | BIGINT | - | NO | - | 知识库编号（关联 ai_knowledge.id） |
| name | VARCHAR | 200 | NO | - | 文档名称 |
| url | VARCHAR | 500 | YES | NULL | 文件 URL |
| content | LONGTEXT | YES | NULL | 文档内容 |
| content_length | INT | - | YES | 0 | 文档长度（字符数） |
| tokens | INT | - | YES | 0 | 文档 Token 数量 |
| segment_max_tokens | INT | - | NO | 800 | 分段最大 Token 数 |
| retrieval_count | INT | - | NO | 0 | 被召回次数 |
| status | TINYINT | - | NO | 0 | 状态（0启用 1停用） |
| creator | VARCHAR | 64 | YES | '' | 创建者 |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| updater | VARCHAR | 64 | YES | '' | 更新者 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |
| deleted | BIT | - | NO | 0 | 是否删除 |
| tenant_id | BIGINT | - | NO | 1 | 租户编号 |

**索引**：
```sql
PRIMARY KEY (`id`)
KEY `idx_knowledge_id` (`knowledge_id`)
KEY `idx_tenant_id` (`tenant_id`)
```

### 5.5.3 知识库分段表 (ai_knowledge_segment)

**表说明**：存储文档自动切分的分段及其向量化数据。通过文档详情的「分段」Tab 管理。

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| document_id | BIGINT | - | NO | - | 文档编号（关联 ai_knowledge_document.id） |
| knowledge_id | BIGINT | - | NO | - | 知识库编号（关联 ai_knowledge.id） |
| content | TEXT | - | NO | - | 分段内容 |
| tokens | INT | - | YES | 0 | 分段 Token 数 |
| status | TINYINT | - | NO | 0 | 状态（0启用 1停用） |
| creator | VARCHAR | 64 | YES | '' | 创建者 |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| updater | VARCHAR | 64 | YES | '' | 更新者 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |
| deleted | BIT | - | NO | 0 | 是否删除 |
| tenant_id | BIGINT | - | NO | 1 | 租户编号 |

**索引**：
```sql
PRIMARY KEY (`id`)
KEY `idx_document_id` (`document_id`)
KEY `idx_knowledge_id` (`knowledge_id`)
KEY `idx_tenant_id` (`tenant_id`)
```

---

## 6. 知识图谱相关表（来自AIknowledgeDocs）

### 6.1 图谱节点表 (ak_graph_node)

**表说明**：存储图谱节点信息（与Neo4j同步）

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| node_id | VARCHAR | 50 | NO | - | Neo4j节点ID |
| label | VARCHAR | 50 | NO | - | 节点标签（Document、Product等） |
| name | VARCHAR | 200 | NO | - | 节点名称 |
| properties | JSON | - | YES | NULL | 节点属性（JSON对象） |
| source_doc_id | BIGINT | - | YES | NULL | 来源文档ID |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**：
```sql
PRIMARY KEY (`id`)
UNIQUE KEY `uk_node_id` (`node_id`)
KEY `idx_label` (`label`)
KEY `idx_source_doc_id` (`source_doc_id`)
```

### 6.2 图谱关系表 (ak_graph_relation)

**表说明**：存储图谱关系信息（与Neo4j同步）

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| relation_id | VARCHAR | 50 | NO | - | Neo4j关系ID |
| from_node_id | VARCHAR | 50 | NO | - | 起始节点ID |
| to_node_id | VARCHAR | 50 | NO | - | 目标节点ID |
| relation_type | VARCHAR | 50 | NO | - | 关系类型（REFERENCES等） |
| properties | JSON | - | YES | NULL | 关系属性（JSON对象） |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |

**索引**：
```sql
PRIMARY KEY (`id`)
UNIQUE KEY `uk_relation_id` (`relation_id`)
KEY `idx_from_node` (`from_node_id`)
KEY `idx_to_node` (`to_node_id`)
KEY `idx_relation_type` (`relation_type`)
```

---

## 7. 系统管理相关表（来自AIOS和AIknowledgeDocs）

### 7.1 操作日志表 (sys_oper_log)

**表说明**：存储用户操作日志

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 日志主键 |
| title | VARCHAR | 50 | YES | '' | 操作模块 |
| business_type | INT | - | NO | 0 | 业务类型（0其它 1新增 2修改 3删除） |
| method | VARCHAR | 100 | YES | '' | 请求方法 |
| request_method | VARCHAR | 10 | YES | '' | 请求方式 |
| operator_type | INT | - | NO | 0 | 操作类别（0其它 1后台用户 2手机端用户） |
| oper_name | VARCHAR | 50 | YES | '' | 操作人员 |
| dept_name | VARCHAR | 50 | YES | '' | 部门名称 |
| oper_url | VARCHAR | 255 | YES | '' | 请求URL |
| oper_ip | VARCHAR | 128 | YES | '' | 操作地址 |
| oper_location | VARCHAR | 255 | YES | '' | 操作地点 |
| oper_param | VARCHAR | 2000 | YES | '' | 请求参数 |
| json_result | VARCHAR | 2000 | YES | '' | 返回参数 |
| status | INT | - | NO | 0 | 操作状态（0正常 1异常） |
| error_msg | VARCHAR | 2000 | YES | '' | 错误消息 |
| oper_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 操作时间 |
| cost_time | BIGINT | - | YES | 0 | 消耗时间(毫秒) |

**索引**：
```sql
PRIMARY KEY (`id`)
KEY `idx_oper_name` (`oper_name`)
KEY `idx_oper_time` (`oper_time`)
KEY `idx_status` (`status`)
```

### 7.2 登录日志表 (sys_login_log)

**表说明**：存储用户登录日志

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 访问ID |
| username | VARCHAR | 50 | YES | '' | 用户账号 |
| ipaddr | VARCHAR | 128 | YES | '' | 登录IP地址 |
| login_location | VARCHAR | 255 | YES | '' | 登录地点 |
| browser | VARCHAR | 50 | YES | '' | 浏览器类型 |
| os | VARCHAR | 50 | YES | '' | 操作系统 |
| status | CHAR | 1 | YES | '0' | 登录状态（0成功 1失败） |
| msg | VARCHAR | 255 | YES | '' | 提示消息 |
| login_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 访问时间 |

**索引**：
```sql
PRIMARY KEY (`id`)
KEY `idx_username` (`username`)
KEY `idx_login_time` (`login_time`)
```

### 7.3 系统配置表 (sys_config)

**表说明**：存储系统配置

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| config_id | BIGINT | - | NO | AUTO_INCREMENT | 参数主键 |
| config_name | VARCHAR | 100 | YES | '' | 参数名称 |
| config_key | VARCHAR | 100 | YES | '' | 参数键名 |
| config_value | VARCHAR | 500 | YES | '' | 参数键值 |
| config_type | CHAR | 1 | YES | 'N' | 系统内置（Y是 N否） |
| config_group | VARCHAR | 100 | YES | '' | 配置分组 |
| create_by | VARCHAR | 64 | YES | '' | 创建者 |
| create_time | DATETIME | - | YES | NULL | 创建时间 |
| update_by | VARCHAR | 64 | YES | '' | 更新者 |
| update_time | DATETIME | - | YES | NULL | 更新时间 |
| remark | VARCHAR | 500 | YES | NULL | 备注信息 |

**索引**：
```sql
PRIMARY KEY (`config_id`)
UNIQUE KEY `uk_config_key` (`config_key`)
KEY `idx_config_group` (`config_group`)
```

### 7.4 文件处理任务表 (ak_file_task)

**表说明**：存储文件处理任务（切片、向量化等）

| 字段名 | 类型 | 长度 | 允许NULL | 默认值 | 说明 |
|--------|------|------|----------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 主键ID |
| doc_id | BIGINT | - | NO | - | 文档ID |
| task_type | VARCHAR | 50 | NO | - | 任务类型（extract、chunk、embedding） |
| status | VARCHAR | 20 | NO | - | 状态（pending、processing、success、failed） |
| progress | INT | - | NO | 0 | 进度（0-100） |
| error_message | TEXT | - | YES | NULL | 错误信息 |
| retry_count | INT | - | NO | 0 | 重试次数 |
| start_time | DATETIME | - | YES | NULL | 开始时间 |
| end_time | DATETIME | - | YES | NULL | 结束时间 |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**：
```sql
PRIMARY KEY (`id`)
KEY `idx_doc_id` (`doc_id`)
KEY `idx_task_type` (`task_type`)
KEY `idx_status` (`status`)
KEY `idx_create_time` (`create_time`)
```

---

## 8. ER 图

### 8.1 核心关系

```
系统用户管理模块：
sys_user (1) ────── (N) sys_user_role (N) ────── (1) sys_role
sys_role (1) ────── (N) sys_role_menu (N) ────── (1) sys_menu
sys_user (N) ────── (1) sys_dept

文档管理模块：
ak_doc (1) ────── (N) ak_doc_version
ak_doc (1) ────── (N) ak_doc_tag (N) ────── (1) ak_tag
ak_doc (1) ────── (1) ak_doc_content
ak_category (1) ────── (N) ak_category
ak_doc (N) ────── (1) ak_category

数据分类分级模块：
ak_classify_level (1) ────── (N) ak_classify_rule
ak_classify_level (1) ────── (N) ak_classify_record
ak_classify_record (1) ────── (1) ak_doc (target_type=document)
sys_user (1) ────── (N) ak_classify_record (classifier_id)
sys_user (1) ────── (N) ak_classify_audit

搜索相关：
ak_doc (1) ────── (N) ak_doc_chunk
sys_user (1) ────── (N) ak_search_history

AI 问答：
sys_user (1) ────── (N) ak_chat_history
sys_user (1) ────── (N) ak_recommendation

知识图谱：
ak_doc (1) ────── (N) ak_graph_node
ak_graph_node (1) ────── (N) ak_graph_relation (N) ────── (1) ak_graph_node

系统管理：
sys_user (1) ────── (N) sys_oper_log
sys_user (1) ────── (N) sys_login_log
ak_doc (1) ────── (N) ak_file_task
```

---

## 9. 数据字典

### 9.1 枚举值

**文档类型（type）**：
- `pdf`: PDF文档
- `doc`: Word文档
- `docx`: Word文档（新格式）
- `xls`: Excel文档
- `xlsx`: Excel文档（新格式）
- `ppt`: PowerPoint文档
- `pptx`: PowerPoint文档（新格式）
- `txt`: 纯文本
- `md`: Markdown文档
- `html`: HTML文档

**密级（secret_level）**：
- `1`: 公开
- `2`: 内部
- `3`: 敏感
- `4`: 重要
- `5`: 核心

**分级编码（classify_level.code）**：
- `public`: 公开
- `internal`: 内部
- `sensitive`: 敏感
- `important`: 重要
- `core`: 核心

**规则类型（rule_type）**：
- `keyword`: 关键词匹配
- `regex`: 正则表达式匹配
- `extension`: 文件扩展名匹配
- `category`: 按分类继承

**分级方式（classify_type）**：
- `manual`: 手动分级
- `auto`: 自动分级（规则匹配）
- `suggest`: AI建议分级

**审核状态（review_status）**：
- `0`: 待审核
- `1`: 已通过
- `2`: 已驳回

**分级操作类型（classify_audit.operation）**：
- `classify`: 首次分级
- `reclassify`: 密级变更
- `review`: 审核操作
- `access_deny`: 密级越权访问拒绝

**文档状态（status）**：
- `1`: 正常
- `2`: 处理中
- `3`: 失败

**用户状态（status）**：
- `0`: 正常
- `1`: 停用

**操作类型（business_type）**：
- `0`: 其它
- `1`: 新增
- `2`: 修改
- `3`: 删除

**任务类型（task_type）**：
- `extract`: 内容提取
- `chunk`: 文档切片
- `embedding`: 向量化

**任务状态（status）**：
- `pending`: 待处理
- `processing`: 处理中
- `success`: 成功
- `failed`: 失败

**搜索类型（search_type）**：
- `keyword`: 关键词搜索
- `semantic`: 语义搜索
- `mixed`: 混合搜索

**对话类型（type）**：
- `chat`: 普通对话
- `rag`: RAG问答

**推荐策略（strategy）**：
- `userBehavior`: 用户行为
- `semanticSimilarity`: 语义相似度
- `hybrid`: 混合策略

---

## 10. 数据迁移

### 10.1 初始化脚本

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS ak_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ak_db;

-- 创建所有表（见上文各表结构）

-- 初始化管理员用户（密码：admin123）
INSERT INTO sys_user (username, password, nick_name, dept_id, status, del_flag) VALUES
('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/sSxfBNvQKOm', '管理员', 103, '0', '0');

-- 初始化角色
INSERT INTO sys_role (role_name, role_key, role_sort, status, del_flag) VALUES
('超级管理员', 'admin', 1, '0', '0'),
('普通用户', 'user', 2, '0', '0'),
('文档管理员', 'doc_admin', 3, '0', '0');

-- 初始化菜单
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, visible, status, perms) VALUES
('系统管理', 0, 1, 'system', NULL, 'M', '1', '0', ''),
('用户管理', 1, 1, 'user', 'system/user/index', 'C', '1', '0', 'system:user:list'),
('角色管理', 1, 2, 'role', 'system/role/index', 'C', '1', '0', 'system:role:list'),
('菜单管理', 1, 3, 'menu', 'system/menu/index', 'C', '1', '0', 'system:menu:list'),
('部门管理', 1, 4, 'dept', 'system/dept/index', 'C', '1', '0', 'system:dept:list'),
('知识库管理', 0, 2, 'knowledge', NULL, 'M', '1', '0', ''),
('文档管理', 6, 1, 'doc', 'knowledge/doc/index', 'C', '1', '0', 'knowledge:doc:list'),
('分类管理', 6, 2, 'category', 'knowledge/category/index', 'C', '1', '0', 'knowledge:category:list'),
('标签管理', 6, 3, 'tag', 'knowledge/tag/index', 'C', '1', '0', 'knowledge:tag:list'),
('AI问答', 0, 3, 'ai', NULL, 'M', '1', '0', ''),
('对话历史', 9, 1, 'chat', 'ai/chat/index', 'C', '1', '0', 'ai:chat:list'),
('知识图谱', 0, 4, 'graph', NULL, 'M', '1', '0', ''),
('图谱可视化', 11, 1, 'visualization', 'graph/visualization/index', 'C', '1', '0', 'graph:visualization:view');

-- 关联管理员角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 关联超级管理员菜单
INSERT INTO sys_role_menu (role_id, menu_id) SELECT 1, menu_id FROM sys_menu;

-- 初始化根分类
INSERT INTO ak_category (name, parent_id, level, path, sort, doc_count) VALUES
('根目录', 0, 0, '/', 0, 0),
('产品中心', 1, 1, '/产品中心', 1, 0),
('技术文档', 1, 1, '/技术文档', 2, 0),
('行政文档', 1, 1, '/行政文档', 3, 0);

-- 初始化标签
INSERT INTO ak_tag (name, color, doc_count) VALUES
('产品', '#1890ff', 0),
('技术', '#52c41a', 0),
('手册', '#faad14', 0),
('公告', '#f5222d', 0),
('培训', '#722ed1', 0);

-- 初始化数据分级标准
INSERT INTO ak_classify_level (name, code, level, description, protection_measures, color, icon, sort) VALUES
('公开', 'public', 1, '可对外公开的一般性数据，泄露后不会造成任何损失',
 '{"encryptAtRest":false,"encryptInTransit":true,"auditAccess":false,"allowDownload":true,"allowPreview":true,"watermark":false}',
 '#52c41a', 'ep:unlock', 1),
('内部', 'internal', 2, '仅限企业内部使用的数据，泄露后可能造成轻微损失',
 '{"encryptAtRest":false,"encryptInTransit":true,"auditAccess":true,"allowDownload":true,"allowPreview":true,"watermark":false}',
 '#1890ff', 'ep:lock', 2),
('敏感', 'sensitive', 3, '包含敏感信息的数据，泄露后会造成较大损失',
 '{"encryptAtRest":true,"encryptInTransit":true,"auditAccess":true,"allowDownload":false,"allowPreview":true,"watermark":true}',
 '#faad14', 'ep:warning', 3),
('重要', 'important', 4, '包含重要商业秘密的数据，泄露后会造成严重损失',
 '{"encryptAtRest":true,"encryptInTransit":true,"auditAccess":true,"allowDownload":false,"allowPreview":true,"watermark":true,"dataMasking":["phone","email","idCard"]}',
 '#fa541c', 'ep:shield', 4),
('核心', 'core', 5, '企业核心数据资产，泄露后会造成特别严重损失',
 '{"encryptAtRest":true,"encryptInTransit":true,"auditAccess":true,"allowDownload":false,"allowPreview":false,"watermark":true,"dataMasking":["phone","email","idCard","name","address"]}',
 '#f5222d', 'ep:secret', 5);

-- 初始化系统配置
INSERT INTO sys_config (config_name, config_key, config_value, config_type, config_group) VALUES
('AI默认模型', 'ai.defaultModel', 'qwen2:7b', 'N', 'ai'),
('AI温度参数', 'ai.temperature', '0.7', 'N', 'ai'),
('AI最大tokens', 'ai.maxTokens', '1000', 'N', 'ai'),
('RAG返回文档数量', 'ai.rag.topK', '5', 'N', 'ai'),
('RAG最小相似度', 'ai.rag.minSimilarity', '0.7', 'N', 'ai'),
('默认搜索引擎', 'search.defaultEngine', 'elasticsearch', 'N', 'search'),
('混合搜索alpha值', 'search.mixedSearch.defaultAlpha', '0.7', 'N', 'search'),
('最大文件大小', 'upload.maxFileSize', '104857600', 'N', 'upload'),
('允许的文件类型', 'upload.allowedTypes', '["pdf","doc","docx","xls","xlsx","txt"]', 'N', 'upload'),
('JWT过期时间', 'security.jwtExpireSeconds', '7200', 'N', 'security'),
('最大登录失败次数', 'security.maxLoginAttempts', '5', 'N', 'security');
```

---

## 11. 索引优化建议

### 11.1 复合索引

```sql
-- 文档查询优化
CREATE INDEX idx_doc_category_time ON ak_doc(category_id, upload_time DESC);
CREATE INDEX idx_doc_uploader_time ON ak_doc(uploader_id, upload_time DESC);

-- 搜索历史优化
CREATE INDEX idx_search_user_time ON ak_search_history(user_id, search_time DESC);

-- 操作日志优化
CREATE INDEX idx_oper_user_time ON sys_oper_log(oper_name, oper_time DESC);
CREATE INDEX idx_oper_operation_time ON sys_oper_log(business_type, oper_time DESC);

-- 对话历史优化
CREATE INDEX idx_chat_user_time ON ak_chat_history(user_id, create_time DESC);
```

### 11.2 全文索引

```sql
-- 文档内容全文索引
ALTER TABLE ak_doc_content ADD FULLTEXT INDEX ft_plain_text(plain_text) WITH PARSER ngram;

-- 切片内容全文索引
ALTER TABLE ak_doc_chunk ADD FULLTEXT INDEX ft_content(content) WITH PARSER ngram;
```

---

## 12. 性能优化建议

### 12.1 查询优化

**避免 SELECT \***：
```sql
-- 不推荐
SELECT * FROM ak_doc WHERE category_id = 10;

-- 推荐
SELECT id, name, type, upload_time FROM ak_doc WHERE category_id = 10;
```

**使用索引**：
```sql
-- 确保 WHERE 条件使用索引
SELECT * FROM ak_doc WHERE category_id = 10 AND upload_time > '2026-01-01';

-- 避免在索引列上使用函数
-- 不推荐
SELECT * FROM ak_doc WHERE YEAR(upload_time) = 2026;

-- 推荐
SELECT * FROM ak_doc WHERE upload_time >= '2026-01-01' AND upload_time < '2027-01-01';
```

### 12.2 分页优化

**传统分页（适合小数据量）**：
```sql
SELECT * FROM ak_doc ORDER BY upload_time DESC LIMIT 20 OFFSET 0;
```

**游标分页（适合大数据量）**：
```sql
-- 第一页
SELECT * FROM ak_doc WHERE upload_time < '2026-04-25 10:00:00' ORDER BY upload_time DESC LIMIT 20;

-- 下一页（使用上一页最后一条记录的 upload_time）
SELECT * FROM ak_doc WHERE upload_time < '2026-04-24 15:30:00' ORDER BY upload_time DESC LIMIT 20;
```

### 12.3 缓存策略

**热点数据缓存**：
- 用户信息：缓存5分钟
- 分类树：缓存10分钟
- 系统配置：缓存30分钟
- 文档元数据：缓存1分钟

---

## 13. 备份与恢复

### 13.1 备份脚本

```bash
#!/bin/bash

# 备份数据库
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_DIR="/backup/mysql"
DB_NAME="ak_db"

mkdir -p $BACKUP_DIR

mysqldump -u root -p$DB_PASSWORD \
  --single-transaction \
  --routines \
  --triggers \
  --events \
  $DB_NAME | gzip > $BACKUP_DIR/ak_db_$DATE.sql.gz

# 保留最近7天的备份
find $BACKUP_DIR -name "ak_db_*.sql.gz" -mtime +7 -delete
```

### 13.2 恢复脚本

```bash
#!/bin/bash

BACKUP_FILE=$1

if [ -z "$BACKUP_FILE" ]; then
  echo "Usage: $0 <backup_file>"
  exit 1
fi

gunzip < $BACKUP_FILE | mysql -u root -p$DB_PASSWORD ak_db
```

---

## 14. 安全建议

### 14.1 数据加密

**敏感字段加密**：
- 用户密码：BCrypt加密
- 敏感配置：Jasypt加密

### 14.2 访问控制

**数据库用户权限**：
```sql
-- 应用用户（仅增删改查）
CREATE USER 'ak_app'@'%' IDENTIFIED BY 'app_password';
GRANT SELECT, INSERT, UPDATE, DELETE ON ak_db.* TO 'ak_app'@'%';

-- 管理用户（所有权限）
CREATE USER 'ak_admin'@'%' IDENTIFIED BY 'admin_password';
GRANT ALL PRIVILEGES ON ak_db.* TO 'ak_admin'@'%';

-- 只读用户（仅查询）
CREATE USER 'ak_readonly'@'%' IDENTIFIED BY 'readonly_password';
GRANT SELECT ON ak_db.* TO 'ak_readonly'@'%';
```

---

## 15. 监控与告警

### 15.1 关键指标

- 数据库连接数
- 慢查询数量
- 表大小增长
- 索引使用率
- 锁等待时间

### 15.2 告警规则

- 连接数超过80%
- 慢查询超过1秒
- 表空间使用率超过90%
- 磁盘I/O等待时间超过100ms

---

**文档维护说明**：
1. 本文档为数据库设计规范，数据库变更必须遵循本文档
2. 每次表结构变更时必须先更新本文档，再执行变更脚本
3. 新增表时请及时补充到本文档
4. 废弃表时请标记并说明原因，避免误删除
5. 定期检查索引使用情况并优化
6. 数据库变更需经过DBA或技术负责人审核

**修订历史**：
- v1.0 (2026-04-28)：合并AIOS和AIknowledgeDocs数据库设计，创建统一的知识库平台数据库结构
