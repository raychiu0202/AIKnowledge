# 企业级 AI 知识库管理平台 - 软件设计说明书（SDD）

**版本**：4.0
**日期**：2026-05-05
**技术基线**：后端：OpenJDK 17 + Spring Boot 3.4.7 + Spring AI 1.1.2  前端：Vue 3

---

## 1. 引言

### 1.1 编写目的
本文档是企业级 AI 知识库管理平台的软件设计说明书，定义系统的软件架构、模块划分、核心设计决策及接口规范。

**核心目标**：
- 确保系统具备**高内聚低耦合、可独立演进、可拆分为微服务**的能力
- 指导开发团队进行模块化实现
- 为架构师提供微服务拆分决策依据
- 为运维人员提供私有化部署指南

### 1.2 适用范围
- **开发团队**：遵循本文档进行模块化实现
- **架构师**：基于本文档进行微服务拆分决策
- **运维人员**：根据部署架构说明进行私有化部署
- **测试团队**：根据接口规范进行测试用例设计
- **产品经理**：了解系统功能边界和技术限制

### 1.3 设计原则
1. **前后端分离**：前后端独立开发、独立部署，通过 REST API 交互
2. **模块化设计**：每个业务模块职责单一，降低耦合度
3. **可扩展性**：支持水平扩展，支持微服务拆分
4. **安全性**：认证授权、数据加密、审计日志
5. **性能优先**：缓存策略、异步处理、负载均衡

### 1.4 术语与缩略语
| 术语 | 说明 |
|------|------|
| RAG | Retrieval-Augmented Generation，检索增强生成 |
| Ollama | 本地大模型运行框架 |
| MinIO | 兼容 S3 的私有化对象存储 |
| ES | Elasticsearch |
| Neo4j | 图数据库 |
| JWT | JSON Web Token，用于认证 |
| RBAC | Role-Based Access Control，基于角色的访问控制 |

---

## 2. 系统总体架构

### 2.1 逻辑分层视图

```text
┌─────────────────────────────────────────────────────────────┐
│                      接入层（多端 API）                       │
│         Web │ 移动端 │ 企业微信 │ OA/ERP 回调               │
└──────────────────────────┬──────────────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────────┐
│         （后期）网关层：认证 / 路由 / 限流 / 审计             │
└──────────────────────────┬──────────────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────────┐
│                        业务模块层                             │
│  ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐    │
│  │  Auth  │ │ Doc    │ │ Search │ │  AI    │ │  Graph │    │
│  │ 权限   │ │ 文档   │ │ 搜索   │ │ 问答   │ │ 图谱   │    │
│  └────────┘ └────────┘ └────────┘ └────────┘ └────────┘    │
│  ┌────────────────────────────────────────────────────┐     │
│  │                  Admin (后台管理聚合)                │     │
│  └────────────────────────────────────────────────────┘     │
└──────────────────────────┬──────────────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────────┐
│                     基础设施层                                │
│  MySQL │ Redis │ MinIO │ Elasticsearch │ Neo4j │ Ollama     │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 模块依赖原则（可拆分微服务）
- **单向依赖**：业务模块 → `ak-common` + `ak-domain` + `ak-infrastructure`（接口）
- **业务模块之间零直接依赖**：通过 **Feign + 服务发现** 或 **事件总线** 交互（后期）
- **数据隔离**：每个业务模块拥有自己的数据库表前缀或独立库（为分库分表留余地）

---

## 3. 模块设计（微服务就绪）

### 3.1 模块清单与职责

| 模块名 | 包路径示例 | 职责 | 拆分后微服务名称 | 启动入口 |
|--------|-----------|------|----------------|----------|
| `aios-dependencies` | `cn.iocoder.aios` | 依赖版本管理（BOM） | 无（jar 包） | - |
| `aios-framework` | `cn.iocoder.aios.framework` | 核心框架：安全认证、MyBatis配置、Web基础、Redis等 | 无（jar 包） | - |
| `aios-module-system` | `cn.iocoder.aios.module.system` | 用户、角色、权限、部门、字典、租户管理 | `system-service` | - |
| `aios-module-infra` | `cn.iocoder.aios.module.infra` | 文件上传、代码生成、定时任务、监控、日志 | `infra-service` | - |
| `aios-module-document` | `cn.iocoder.aios.module.document` | 文档上传/下载/预览、分类标签、密级管理、数据分类分级、AI标签推荐 | `document-service` | - |
| `aios-module-search` | `cn.iocoder.aios.module.search` | ES全文检索、向量语义检索、智能搜索（统一入口）、索引同步 | `search-service` | - |
| `aios-module-ai` | `cn.iocoder.aios.module.ai` | AI对话、绘图、音乐、写作、多模型支持(20+平台)、RAG问答、知识库管理 | `ai-service` | - |
| `aios-module-knowledge-graph` | `cn.iocoder.aios.module.graph` | 知识图谱可视化、节点/关系CRUD、路径查询、自动同步、实体提取、关系发现 | `graph-service` | - |
| `aios-server` | `cn.iocoder.aios.server` | 单体模式启动器（组合所有模块） | 无（单体入口） | `AiosServerApplication` |
| `aios-ui-admin-vue3` | - | Vue 3 前端管理后台 | 无（独立前端） | `pnpm dev` |

### 3.2 模块详细设计

#### 3.2.1 `ak-common` —— 通用基础库
- **核心类**：
  - `Result<T>`、`PageResult<T>`：统一响应
  - `BaseException`、`ErrorCode`：异常体系
  - `JsonUtil`、`BeanCopyUtil`、`IdGenerator`（雪花算法）
  - `WebLogAspect`：日志切面
- **对外接口**：无，仅内部依赖

#### 3.2.2 `ak-domain` —— 领域模型
- **实体（JPA / MyBatis-Plus）**：
  - `Doc`、`DocVersion`、`DocContent`
  - `Category`、`Tag`、`DocTag`
  - `User`、`Role`、`Permission`
  - `AuditLog`
  - `DocChunk`
  - `GraphNode`、`GraphRelation`（用于图谱数据传输）
- **DTO**：各模块输入输出对象（如 `DocUploadDTO`、`SearchQueryDTO`）
- **事件**：`DocUploadEvent`、`DocDeleteEvent`、`ChunkReadyEvent`（用于异步解耦）

#### 3.2.3 `ak-infrastructure` —— 基础设施层
- **提供接口适配器**：
  - `FileStorage`：抽象 MinIO / OSS
  - `CacheService`：封装 Redis
  - `SearchEngine`：抽象 ES 操作（读写分离）
  - `VectorStore`：抽象向量存储（ES 或 Milvus）
  - `GraphDatabase`：抽象 Neo4j 操作
- **配置类**：自动配置各客户端 Bean，支持 `@ConditionalOnProperty` 按需启用

#### 3.2.4 `ak-auth` —— 认证与权限模块
- **核心 API**：
  - `POST /auth/login`：用户名密码登录，返回 JWT
  - `POST /auth/logout`：黑名单处理
  - `GET /auth/current`：获取当前用户信息及权限列表
  - `POST /auth/check`：权限校验接口（供网关调用）
- **数据库表**：`user`, `role`, `permission`, `user_role`, `role_permission`
- **安全过滤器**：JWT 解析 + 上下文填充（SecurityContextHolder）
- **依赖**：`ak-common`, `ak-domain`, `ak-infrastructure`

#### 3.2.5 `aios-module-document` —— 文档管理模块
- **核心 API**：
  - `POST /document/document/create`：创建文档（含文件上传）
  - `GET /document/document/page`：文档分页查询（支持分类/标签/密级/数据分类/关键词筛选）
  - `GET /document/document/get`：获取文档详情
  - `PUT /document/document/update`：更新文档元数据
  - `DELETE /document/document/delete`：删除文档（软删除）
  - `GET /document/document/download-file`：下载文件
  - `POST /document/document/suggest-tags`：AI 标签建议（基于标题+摘要）
  - `POST /document/document/suggest-tags-from-file`：AI 标签建议（基于文件内容）
  - `GET /document/document/segments`：获取文档分段列表
  - `PUT /document/document/segment/update`：编辑分段
  - `PUT /document/document/segment/status`：启用/禁用分段
  - `GET /document/category/tree`：分类树形查询
  - `POST/PUT/DELETE /document/category/*`：分类 CRUD
  - `GET /document/tag/list`：标签列表
  - `POST/PUT/DELETE /document/tag/*`：标签 CRUD + 绑定/解绑
  - `GET/POST/PUT/DELETE /classify/level/*`：分级标准 CRUD
  - `GET/POST/PUT/DELETE /classify/rule/*`：分类规则 CRUD + 匹配引擎
  - `GET/POST/PUT/DELETE /classify/data-category/*`：合规数据分类 CRUD
  - `POST /classify/apply/*`：文档分级标注
  - `GET /classify/audit/page`：分级审计日志
  - `GET /classify/dashboard`：分级统计仪表盘
- **业务流程**：
  - 上传 → 保存 MinIO → 入库 → 发布 `DocumentChangeEvent`（异步触发 ES 索引同步 + 图谱同步 + 向量化）
- **密级权限**：`SecretLevelInterceptor`（AOP）自动过滤超出用户密级的数据
- **依赖**：`aios-framework`

#### 3.2.6 `aios-module-search` —— 智能搜索模块（统一入口）
- **设计理念**：面向用户提供**统一搜索入口**，底层同时执行 ES 关键词检索 + 知识库向量语义检索 + AI 回答生成，技术细节对用户透明。类似 Google AI Overview 模式。搜索页支持三种视图（列表/图谱/对话）。
- **核心 API**：
  - `POST /search/keyword`：关键词搜索（ES 全文检索，MultiMatchQuery + 高亮）
  - `POST /search/semantic`：语义搜索（向量检索）
  - `POST /search/mixed`：混合搜索（关键词 + 向量）
  - `POST /search/smart`：**统一智能搜索**（一次请求，返回 AI 回答 + 文档列表）
    - 入参：关键词/问题、筛选条件（分类/标签/密级/数据分类）、分页
    - 返回：`aiAnswer`（AI 总结回答 + 引用来源）+ `documents`（ES 关键词匹配文档列表）
  - `POST /search/sync`：同步索引（全量/增量/单文档）
  - `GET /search/history`：搜索历史
  - `POST /search/vectorize`：文档向量化
- **工作流程**：
  1. 用户输入问题/关键词 → 同时触发 ES 检索 + 向量检索
  2. 向量检索命中 → 调用 AI 生成总结回答 + 引用来源
  3. ES 检索命中 → 返回关键词匹配的文档列表（标题高亮、相关度排序）
  4. 合并返回 → 前端上方显示 AI 回答，下方显示文档列表
- **事件驱动**：监听 `DocumentChangeEvent`，文档变更时自动同步 ES 索引
- **依赖**：`aios-framework`, `aios-module-ai`（可选，向量检索时调用）

#### 3.2.7 `aios-module-ai` —— AI 模块
- **设计理念：文档即知识**。上传文档自动分段向量化，无需独立知识库管理。所有「已发布」文档自动参与 AI 检索。
- **核心 API**：
  - `POST /ai/chat/conversation/create`：创建对话
  - `POST /ai/chat/conversation/delete`：删除对话
  - `GET /ai/chat/conversation/my-page`：我的对话列表
  - `POST /ai/chat/message/send`：发送消息（支持 SSE 流式响应）
  - `GET /ai/chat/message/list`：消息历史
  - AI 绘图、音乐、写作等 Controller
  - AI 知识库管理（内部使用）：`/ai/knowledge/*`
  - API 密钥管理：`/ai/api-key/*`
  - 模型管理：`/ai/model/*`
  - 角色管理：`/ai/chat-role/*`
- **多模型支持**（20+ 平台）：
  - 国内：通义千问、文心一言、讯飞星火、智谱GLM、DeepSeek
  - 国外：OpenAI、Claude、Gemini、Ollama、Midjourney、Suno
- **自动向量化流程**：
  1. 用户上传文档并发布 → 触发 `DocumentChangeEvent`
  2. 异步监听器 `DocumentKnowledgeSyncListener`：提取文本 → 分段 → 调用向量模型 → 存储向量
  3. 向量化状态回写到文档记录（向量化中/已完成/失败）
  4. 文档删除 → 级联删除分段和向量
  5. 文档编辑 → 重新分段向量化
- **内部组件**：
  - `AiChatMessageServiceImpl`：对话消息服务（含 RAG 自动检索）
  - `DocumentKnowledgeSyncListener`：文档发布自动向量化
  - `AiKnowledgeDocumentService`：文档自动分段管理
  - `AiKnowledgeSegmentService`：分段 CRUD
  - `AiTagSuggestService`：AI 标签推荐服务
  - `SearchRagService`：智能搜索 RAG 服务
- **全局配置**：向量模型、分段大小、Top K、相似度阈值在系统设置中统一配置
- **⚠️ 向量化临时禁用**：因 16GB 内存不足导致 OOM，已优化为 RedisVectorStore + Caffeine LRU 缓存，待内存充裕后通过配置开关重新启用
- **依赖**：`aios-framework`, Spring AI 1.1.2

#### 3.2.8 `aios-module-knowledge-graph` —— 知识图谱模块
- **核心 API**：
  - `GET /graph/visualization`：获取可视化数据（支持关键词+类型过滤）
  - `POST /graph/search`：搜索节点
  - `GET /graph/node/{id}`：查询节点详情及邻居
  - `POST /graph/path`：最短路径查询（BFS算法）
  - `GET /graph/stats`：统计信息
  - `GET /graph/related-documents`：相关文档推荐（一度+二度关系追踪）
  - `POST /graph/node`：创建/更新节点
  - `POST /graph/relation`：创建关系
  - `DELETE /graph/node`：删除节点
  - `DELETE /graph/relation`：删除关系
  - `POST /graph/import`：批量导入CSV
  - `POST /graph/sync-documents`：全量同步文档到图谱
- **数据模型**（MySQL 存储，Neo4j 可选）：
  - 实体类型（7种）：DOCUMENT、PERSON、DEPARTMENT、CONCEPT、MEDIA、CATEGORY、TAG
  - 关系类型（10种）：AUTHORED、EDITED、VIEWED、DOWNLOADED、BELONGS_TO、REFERENCES、SIMILAR_TO、CONTAINS_MEDIA、MENTIONS、CLASSIFIED
  - 数据库表：`ak_graph_node`、`ak_graph_relation`
- **自动同步**：`DocumentGraphSyncListener` 监听 `DocumentChangeEvent`，文档创建/更新/删除时自动同步图谱
- **智能化服务**（可选，需 Ollama 运行）：
  - `GraphEntityExtractionService`：LLM 实体提取（PERSON/DEPARTMENT/CONCEPT）
  - `GraphRelationDiscoveryService`：文档间关系自动发现（SIMILAR_TO、REFERENCES）
- **依赖**：`aios-framework`, 可选依赖 Ollama

#### 3.2.9 `aios-module-document` 中的分类分级子模块

> 分类分级功能集成在 `aios-module-document` 模块中，而非独立模块。

- **核心 API**：见 3.2.5 节 classify 相关 API
- **内部组件**：
  - `ClassifyLevelService`：分级标准 CRUD + 保护措施管理
  - `ClassifyRuleService`：分类规则 CRUD + 规则匹配引擎（关键词/正则/扩展名/分类继承/数据分类 5种类型）
  - `ClassifyApplyService`：文档分级标注 + 密级校验 + 变更审批流
  - `DataCategoryService`：合规数据分类 CRUD（个人信息类、商业秘密类等，对齐 GB/T 43697）
  - `ClassifyAuditService`：分级操作审计记录（标注、变更、访问拒绝）
  - `SecretLevelInterceptor`：AOP 拦截器，自动过滤超出用户密级的数据
- **数据库表**：`ak_classify_level`, `ak_classify_rule`, `ak_classify_record`, `ak_classify_audit`, `ak_data_category`
- **安全机制**：
  - 用户密级权限：扩展 `max_secret_level` 字段
  - 查询自动过滤：所有文档/搜索接口追加 `secret_level <= 用户max_secret_level`
  - 变更审批：3 级及以上文档的密级变更需审批

#### 3.2.10 `aios-module-system` —— 系统管理模块
- **核心功能**：用户管理、角色管理、菜单管理、部门管理、岗位管理、字典管理、租户管理
- **数据库表**：`system_users`, `system_role`, `system_menu`, `system_dept`, `system_dict_type` 等
- **依赖**：`aios-framework`

#### 3.2.11 `aios-server` —— 单体启动器
- **作用**：单体模式下组合引入所有业务模块，启动一个 Spring Boot 应用
- **类**：`AiosServerApplication`（`@SpringBootApplication`）
- **配置**：`application-minimal.yml` 包含所有模块配置
- **微服务拆分时**：直接拆分各业务模块为独立 Spring Boot 应用

#### 3.2.12 网关（后期）
- **技术栈**：Spring Cloud Gateway + Nacos
- **功能**：路由转发、统一认证（JWT 验证）、限流、熔断、日志记录

#### 3.2.13 `ak-frontend` —— 前端应用
- **技术栈**：
  - 框架：Vue 3 + TypeScript
  - 构建工具：Vite 5.x
  - 路由：Vue Router 4
  - 状态管理：Pinia
  - UI 组件库：Element Plus
  - 图表：ECharts 5.x
  - 图谱可视化：AntV G6
  - HTTP 客户端：Axios
  - 表单验证：VueUse + Zod
  - 样式：CSS Modules + Tailwind CSS
  - 代码规范：ESLint + Prettier
- **核心页面**：
  - 登录页：用户登录、JWT Token 管理
  - 首页/仪表盘：统计图表、快捷入口
  - 文档管理：文档列表、上传、预览、下载、版本管理
  - 文档详情：文档信息、引用列表、相关推荐
  - 搜索页面：统一智能搜索（ES + 向量 + AI 回答）、搜索历史
  - AI 对话：普通对话、RAG 问答（关联知识库）、对话历史
  - 知识图谱：图谱可视化、节点查询、关系查询
  - 用户中心：个人信息、密码修改
  - 管理后台：用户管理、角色权限、分类管理、标签管理、系统配置、审计日志
- **核心功能模块**：
  - **认证模块**：登录、登出、Token 刷新、权限校验
  - **文档模块**：文件上传（支持分片）、拖拽上传、批量上传、文件预览、版本对比
  - **搜索模块**：统一智能搜索（ES 关键词 + 向量语义 + AI 回答）、搜索建议、搜索历史
  - **AI 模块**：流式对话、Markdown 渲染、代码高亮、引用文档展示、RAG（关联知识库）
  - **图谱模块**：力导向图布局、节点拖拽、缩放、路径查询
  - **通知模块**：WebSocket 实时通知、消息列表、消息已读状态
  - **主题模块**：亮色/暗色主题切换
- **依赖**：无（独立前端应用，通过 REST API 与后端交互）
- **启动入口**：`npm run dev`（开发）、`npm run build`（构建）
- **构建工具**：Vite 5.x（支持 Vue 3 和 TypeScript）

---

## 4. 前端架构设计

### 4.1 技术架构

```text
┌─────────────────────────────────────────────────────────────┐
│                      前端应用（Vue 3）                        │
│  ┌──────────────────────────────────────────────────────┐   │
│  │               路由层（Vue Router）                     │   │
│  └───────────────────┬──────────────────────────────────┘   │
│                      │                                       │
│  ┌───────────────────▼──────────────────────────────────┐   │
│  │               页面层（Pages/Views）                    │   │
│  │  Login  Dashboard  Doc  Search  AI  Graph  Admin      │   │
│  └───────────────────┬──────────────────────────────────┘   │
│                      │                                       │
│  ┌───────────────────▼──────────────────────────────────┐   │
│  │               组件层（Components）                      │   │
│  │  Layout  Header  Sidebar  Upload  Table  Form  Chat   │   │
│  └───────────────────┬──────────────────────────────────┘   │
│                      │                                       │
│  ┌───────────────────▼──────────────────────────────────┐   │
│  │               业务层（Composables/Services）           │   │
│  │  useAuth  useDocument  useSearch  useAI              │   │
│  └───────────────────┬──────────────────────────────────┘   │
│                      │                                       │
│  ┌───────────────────▼──────────────────────────────────┐   │
│  │               状态层（Pinia Store）                    │   │
│  │  authStore  userStore  documentStore  appStore       │   │
│  └───────────────────┬──────────────────────────────────┘   │
│                      │                                       │
│  ┌───────────────────▼──────────────────────────────────┐   │
│  │               网络层（Axios）                          │   │
│  │  请求拦截、响应拦截、错误处理、Token 注入               │   │
│  └───────────────────┬──────────────────────────────────┘   │
│                      │                                       │
│  └───────────────────▼──────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                         │
                         ▼
              ┌─────────────────────┐
              │  后端 REST API      │
              │  /auth /doc /search │
              │  /ai /graph /admin  │
              └─────────────────────┘
```

### 4.2 目录结构

```text
ak-frontend/
├── public/                 # 静态资源
│   ├── favicon.ico
│   └── index.html
├── src/
│   ├── api/                # API 接口
│   │   ├── auth.ts
│   │   ├── document.ts
│   │   ├── search.ts
│   │   ├── ai.ts
│   │   ├── graph.ts
│   │   └── admin.ts
│   ├── assets/             # 资源文件
│   │   ├── images/
│   │   └── styles/
│   ├── components/         # 公共组件
│   │   ├── Layout/
│   │   │   ├── Header.vue
│   │   │   ├── Sidebar.vue
│   │   │   └── index.ts
│   │   ├── Upload/
│   │   │   ├── FileUploader.vue
│   │   │   ├── UploadProgress.vue
│   │   │   └── index.ts
│   │   ├── Chat/
│   │   │   ├── ChatMessage.vue
│   │   │   ├── ChatInput.vue
│   │   │   └── index.ts
│   │   ├── Search/
│   │   │   ├── SearchInput.vue
│   │   │   ├── SearchResult.vue
│   │   │   └── index.ts
│   │   └── Graph/
│   │       ├── GraphVisualization.vue
│   │       └── index.ts
│   ├── composables/        # 组合式函数（Vue 3 Composition API）
│   │   ├── useAuth.ts
│   │   ├── useDocument.ts
│   │   ├── useSearch.ts
│   │   ├── useAI.ts
│   │   ├── useGraph.ts
│   │   └── useWebSocket.ts
│   ├── layouts/            # 布局组件
│   │   ├── MainLayout.vue
│   │   └── AuthLayout.vue
│   ├── views/              # 页面组件
│   │   ├── Login/
│   │   │   └── index.vue
│   │   ├── Dashboard/
│   │   │   ├── index.vue
│   │   │   └── components/
│   │   ├── Document/
│   │   │   ├── List/
│   │   │   ├── Detail/
│   │   │   ├── Upload/
│   │   │   └── Versions/
│   │   ├── Search/
│   │   │   ├── index.vue
│   │   │   └── components/
│   │   ├── AI/
│   │   │   ├── Chat/
│   │   │   └── History/
│   │   ├── Graph/
│   │   │   ├── index.vue
│   │   │   └── components/
│   │   ├── User/
│   │   │   ├── Profile/
│   │   │   └── Password/
│   │   └── Admin/
│   │       ├── Users/
│   │       ├── Roles/
│   │       ├── Categories/
│   │       ├── Tags/
│   │       ├── Config/
│   │       └── Audit/
│   ├── router/             # 路由配置
│   │   └── index.ts
│   ├── stores/             # 状态管理（Pinia）
│   │   ├── auth.ts
│   │   ├── user.ts
│   │   ├── document.ts
│   │   ├── app.ts
│   │   └── modules/
│   ├── types/              # TypeScript 类型定义
│   │   ├── auth.ts
│   │   ├── document.ts
│   │   ├── search.ts
│   │   ├── ai.ts
│   │   ├── graph.ts
│   │   └── common.ts
│   ├── utils/              # 工具函数
│   │   ├── request.ts      # Axios 封装
│   │   ├── storage.ts      # LocalStorage 封装
│   │   ├── format.ts       # 格式化函数
│   │   ├── validate.ts     # 验证函数
│   │   └── download.ts     # 下载函数
│   ├── constants/          # 常量
│   │   ├── api.ts
│   │   ├── config.ts
│   │   └── enums.ts
│   ├── App.vue
│   ├── main.ts
│   └── vite-env.d.ts
├── .env.development        # 开发环境变量
├── .env.production         # 生产环境变量
├── .eslintrc.cjs
├── .prettierrc
├── index.html
├── package.json
├── tsconfig.json
├── tsconfig.node.json
└── vite.config.ts
```

### 4.3 核心页面设计

#### 4.3.1 登录页

**路由**：`/login`

**功能**：
- 用户名/密码登录
- 记住密码
- 错误提示
- 登录成功后跳转到首页

**技术要点**：
- 表单验证（Zod）
- Token 存储到 LocalStorage
- 自动跳转到上次访问的页面

#### 4.3.2 仪表盘

**路由**：`/dashboard`

**功能**：
- 文档统计（总数、今日上传、分类分布）
- AI 问答统计（总次数、今日次数）
- 热门文档 Top 10
- 热门标签 Top 10
- 最近活动列表
- 数据趋势图表（ECharts）

**技术要点**：
- 使用 React Query 获取统计数据
- ECharts 渲染图表
- 自动刷新（每 5 分钟）

#### 4.3.3 文档管理

**路由**：
- `/documents` - 文档列表
- `/documents/:id` - 文档详情
- `/documents/upload` - 上传文档
- `/documents/:id/versions` - 版本历史

**功能**：
- 文档列表：分页、搜索、筛选（分类、标签、密级）、排序
- 文档上传：拖拽上传、批量上传、分片上传、进度显示
- 文档预览：PDF、Word、Excel 在线预览
- 文档下载：单文件下载、批量下载
- 文档编辑：修改元数据、更新分类和标签
- 版本管理：查看历史版本、版本对比、回滚
- 批量操作：批量删除、批量移动分类、批量打标签

**技术要点**：
- 分片上传（大文件）
- 上传进度（WebSocket）
- 文件预览（iframe 或 PDF.js）
- 拖拽排序

#### 4.3.4 智能搜索页面（统一入口）

**路由**：`/document/search`

**设计理念**：统一搜索入口，用户无需区分 ES 关键词检索和向量语义检索。类似 Google AI Overview 模式，上方 AI 回答 + 下方文档列表。

**功能**：
- 统一搜索框：支持关键词搜索 + 自然语言提问
- AI 回答区域（条件显示）：基于知识库检索生成总结回答，附带引用来源
- 文档列表：ES 关键词匹配结果，关键词高亮，相关度排序
- 高级筛选：分类、标签、密级、时间范围、数据分类
- 搜索历史：历史记录、清空历史
- 追问跳转：点击「继续追问」跳转至 AI 对话页面

**技术要点**：
- 防抖搜索（500ms）
- 并行请求：ES 检索 + 向量检索同时发出
- AI 回答流式渲染（SSE）
- 结果高亮（正则替换）
- URL 参数同步（分享搜索结果）

#### 4.3.4a 文档详情 — 分段管理（Tab）

**路由**：嵌入文档详情弹窗中（/document/list → 查看 → 分段 Tab）

**功能**：
- 向量化状态显示：向量化中 / 已完成 / 失败
- 分段列表：内容预览、Token 数、状态
- 编辑分段：修正自动切分错误
- 禁用/启用分段：控制参与检索的分段
- 权限：所有有文档查看权限的用户可查看，编辑需文档编辑权限

#### 4.3.5 AI 对话

**路由**：
- `/ai/chat` - AI 对话
- `/ai/history` - 对话历史

**功能**：
- 对话界面：气泡式对话、Markdown 渲染、代码高亮
- RAG 问答：引用文档展示、文档来源跳转
- 流式响应：SSE（Server-Sent Events）或 WebSocket
- 对话历史：历史会话列表、会话切换、删除会话
- 参数调节：Temperature、Top K、Max Tokens

**技术要点**：
- 流式响应处理
- Markdown 渲染（react-markdown）
- 代码高亮（prismjs / highlight.js）
- 自动滚动到底部
- 复制对话内容

#### 4.3.6 知识图谱

**路由**：`/graph`

**功能**：
- 图谱可视化：力导向图布局、节点拖拽、缩放平移
- 节点查询：按名称搜索节点、节点类型筛选
- 路径查询：两个节点之间的最短路径
- 邻居查询：查看节点的邻居节点和关系
- 全局搜索：在图谱中搜索节点和关系
- 图谱统计：节点数量、关系数量、类型分布

**技术要点**：
- AntV G6 渲染图谱
- 力导向布局（force）
- 节点拖拽交互
- 缩放和平移
- 节点 tooltip
- 边点击事件

#### 4.3.7 用户中心

**路由**：
- `/user/profile` - 个人信息
- `/user/password` - 修改密码

**功能**：
- 个人信息：查看和修改个人信息、头像上传
- 修改密码：旧密码验证、新密码设置、密码强度检测

**技术要点**：
- 表单验证
- 头像上传
- 密码强度检测

#### 4.3.8 管理后台

**路由**：
- `/admin/users` - 用户管理
- `/admin/roles` - 角色管理
- `/admin/categories` - 分类管理
- `/admin/tags` - 标签管理
- `/admin/config` - 系统配置
- `/admin/audit` - 审计日志
- `/admin/system` - 系统状态

**功能**：
- 用户管理：用户列表、创建用户、编辑用户、删除用户、角色分配、启用/禁用
- 角色管理：角色列表、创建角色、编辑角色、删除角色、权限分配
- 分类管理：分类树、创建分类、编辑分类、删除分类、拖拽排序
- 标签管理：标签列表、创建标签、编辑标签、删除标签、颜色设置
- 系统配置：查看配置、修改配置、配置分组
- 审计日志：日志查询、日志详情、日志导出
- 系统状态：服务状态、存储使用、性能指标

**技术要点**：
- 权限控制（路由守卫）
- 表格分页、排序、筛选
- 批量操作
- 数据导出（Excel）

### 4.4 核心组件设计

#### 4.4.1 布局组件

**MainLayout**：
- 顶部导航栏（Header）
- 侧边栏菜单（Sidebar）
- 主内容区域（Content）
- 面包屑导航（Breadcrumb）
- 全局消息提示（Notification）
- 全局加载状态（Spin）

**AuthLayout**：
- 简洁的登录/注册布局
- 居中表单
- 背景图片或渐变

#### 4.4.2 文件上传组件

**FileUploader**：
- 拖拽上传
- 点击上传
- 文件预览
- 文件大小和类型校验
- 分片上传
- 上传进度显示
- 上传成功/失败提示

**UploadProgress**：
- 实时进度条
- 上传速度
- 剩余时间
- 暂停/继续/取消

#### 4.4.3 对话组件

**ChatMessage**：
- 用户消息（右侧）
- AI 消息（左侧）
- Markdown 渲染
- 代码高亮
- 复制按钮
- 引用文档展示

**ChatInput**：
- 多行输入框
- 发送按钮
- 清空按钮
- 历史记录（上箭头）
- 字符数统计

#### 4.4.4 智能搜索组件

**SmartSearchInput**：
- 统一搜索输入框（支持关键词 + 自然语言提问）
- 搜索建议（下拉）
- 搜索历史（下拉）
- 清空按钮
- 搜索按钮

**AiAnswerCard**：
- AI 生成的总结回答
- 引用来源列表（文档名称 + 分段编号，可点击跳转）
- 「继续追问 → 进入 AI 对话」按钮
- 条件显示：仅知识库有匹配结果时展示

**SearchResult**：
- 文档结果卡片（ES 关键词匹配）
- 标题高亮
- 摘要高亮
- 相关度分数
- 文档元数据
- 快速预览

#### 4.4.5 图谱组件

**GraphVisualization**：
- AntV G6 图谱
- 力导向布局
- 节点拖拽
- 缩放和平移
- 节点 tooltip
- 边点击事件
- 工具栏（缩放、适应屏幕、导出）

### 4.5 状态管理设计

#### 4.5.1 Pinia Store

**authStore**：
```typescript
// src/stores/auth.ts
import { defineStore } from 'pinia';
import { ref, computed } from 'vue';

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(null);
  const user = ref<UserInfo | null>(null);
  const permissions = ref<string[]>([]);

  const isAuthenticated = computed(() => !!token.value);

  function setToken(newToken: string) {
    token.value = newToken;
  }

  function setUser(newUser: UserInfo) {
    user.value = newUser;
  }

  function setPermissions(newPermissions: string[]) {
    permissions.value = newPermissions;
  }

  function logout() {
    token.value = null;
    user.value = null;
    permissions.value = [];
  }

  return {
    token,
    user,
    permissions,
    isAuthenticated,
    setToken,
    setUser,
    setPermissions,
    logout,
  };
});
```

**userStore**：
```typescript
// src/stores/user.ts
import { defineStore } from 'pinia';
import { ref } from 'vue';

export const useUserStore = defineStore('user', () => {
  const currentUser = ref<UserInfo | null>(null);

  function updateProfile(data: Partial<UserInfo>) {
    if (currentUser.value) {
      currentUser.value = { ...currentUser.value, ...data };
    }
  }

  return {
    currentUser,
    updateProfile,
  };
});
```

**appStore**：
```typescript
// src/stores/app.ts
import { defineStore } from 'pinia';
import { ref } from 'vue';

export const useAppStore = defineStore('app', () => {
  const isDark = ref(false);
  const sidebarCollapsed = ref(false);
  const notifications = ref<Notification[]>([]);
  const unreadCount = computed(() =>
    notifications.value.filter(n => !n.isRead).length
  );

  function toggleTheme() {
    isDark.value = !isDark.value;
  }

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value;
  }

  function addNotification(notification: Notification) {
    notifications.value.unshift(notification);
  }

  function markAsRead(id: string) {
    const notification = notifications.value.find(n => n.id === id);
    if (notification) {
      notification.isRead = true;
    }
  }

  function markAllAsRead() {
    notifications.value.forEach(n => n.isRead = true);
  }

  function clearNotification(id: string) {
    notifications.value = notifications.value.filter(n => n.id !== id);
  }

  return {
    isDark,
    sidebarCollapsed,
    notifications,
    unreadCount,
    toggleTheme,
    toggleSidebar,
    addNotification,
    markAsRead,
    markAllAsRead,
    clearNotification,
  };
});
```

#### 4.5.2 数据获取（使用 Composables）

**文档列表**：
```typescript
// src/composables/useDocument.ts
import { ref, computed } from 'vue';
import { fetchDocuments } from '@/api/document';

export function useDocumentList() {
  const documents = ref<Document[]>([]);
  const loading = ref(false);
  const total = ref(0);
  const page = ref(1);
  const size = ref(20);

  const totalPages = computed(() => Math.ceil(total.value / size.value));

  async function loadDocuments(filters?: DocumentFilters) {
    loading.value = true;
    try {
      const response = await fetchDocuments({
        page: page.value,
        size: size.value,
        ...filters,
      });
      documents.value = response.records;
      total.value = response.total;
    } catch (error) {
      console.error('Failed to load documents:', error);
    } finally {
      loading.value = false;
    }
  }

  return {
    documents,
    loading,
    total,
    page,
    size,
    totalPages,
    loadDocuments,
  };
}
```

**文档详情**：
```typescript
export function useDocumentDetail(id: number) {
  const document = ref<Document | null>(null);
  const loading = ref(false);

  async function loadDetail() {
    if (!id) return;
    loading.value = true;
    try {
      document.value = await fetchDocumentDetail(id);
    } catch (error) {
      console.error('Failed to load document detail:', error);
    } finally {
      loading.value = false;
    }
  }

  return {
    document,
    loading,
    loadDetail,
  };
}
```

### 4.6 路由设计

#### 4.6.1 路由配置

```typescript
// src/router/index.ts
import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login/index.vue'),
    meta: { requiresAuth: false, title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard/index.vue'),
        meta: { title: '仪表盘', permission: 'dashboard:view' }
      },
      {
        path: 'documents',
        children: [
          {
            path: '',
            name: 'DocumentList',
            component: () => import('@/views/Document/List/index.vue'),
            meta: { title: '文档列表', permission: 'doc:view' }
          },
          {
            path: 'upload',
            name: 'DocumentUpload',
            component: () => import('@/views/Document/Upload/index.vue'),
            meta: { title: '上传文档', permission: 'doc:upload' }
          },
          {
            path: ':id',
            name: 'DocumentDetail',
            component: () => import('@/views/Document/Detail/index.vue'),
            meta: { title: '文档详情', permission: 'doc:view' }
          },
          {
            path: ':id/versions',
            name: 'DocumentVersions',
            component: () => import('@/views/Document/Versions/index.vue'),
            meta: { title: '版本历史', permission: 'doc:view' }
          }
        ]
      },
      {
        path: 'search',
        name: 'SmartSearch',
        component: () => import('@/views/document/Search.vue'),
        meta: { title: '智能搜索', permission: 'search:view' }
      },
      {
        path: 'ai',
        children: [
          {
            path: 'chat',
            name: 'AIChat',
            component: () => import('@/views/AI/Chat/index.vue'),
            meta: { title: 'AI 对话', permission: 'ai:chat' }
          }
        ]
      },
      {
        path: 'graph',
        name: 'Graph',
        component: () => import('@/views/Graph/index.vue'),
        meta: { title: '知识图谱', permission: 'graph:view' }
      },
      {
        path: 'user',
        children: [
          {
            path: 'profile',
            name: 'UserProfile',
            component: () => import('@/views/User/Profile/index.vue'),
            meta: { title: '个人信息' }
          },
          {
            path: 'password',
            name: 'UserPassword',
            component: () => import('@/views/User/Password/index.vue'),
            meta: { title: '修改密码' }
          }
        ]
      },
      {
        path: 'admin',
        children: [
          {
            path: 'users',
            name: 'AdminUsers',
            component: () => import('@/views/Admin/Users/index.vue'),
            meta: { title: '用户管理', permission: 'user:view' }
          },
          {
            path: 'roles',
            name: 'AdminRoles',
            component: () => import('@/views/Admin/Roles/index.vue'),
            meta: { title: '角色管理', permission: 'role:view' }
          },
          {
            path: 'categories',
            name: 'AdminCategories',
            component: () => import('@/views/Admin/Categories/index.vue'),
            meta: { title: '分类管理', permission: 'category:view' }
          },
          {
            path: 'tags',
            name: 'AdminTags',
            component: () => import('@/views/Admin/Tags/index.vue'),
            meta: { title: '标签管理', permission: 'tag:view' }
          },
          {
            path: 'config',
            name: 'AdminConfig',
            component: () => import('@/views/Admin/Config/index.vue'),
            meta: { title: '系统配置', permission: 'system:config' }
          },
          {
            path: 'audit',
            name: 'AdminAudit',
            component: () => import('@/views/Admin/Audit/index.vue'),
            meta: { title: '审计日志', permission: 'system:audit' }
          },
          {
            path: 'system',
            name: 'AdminSystem',
            component: () => import('@/views/Admin/System/index.vue'),
            meta: { title: '系统状态', permission: 'system:status' }
          }
        ]
      }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

// 全局前置守卫
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore();
  const { token, permissions } = authStore;

  // 检查是否需要认证
  if (to.meta.requiresAuth && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } });
    return;
  }

  // 检查权限
  if (to.meta.permission && !permissions.includes(to.meta.permission as string)) {
    next({ name: 'Dashboard' }); // 跳转到首页或无权限页面
    return;
  }

  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 企业级 AI 知识库管理平台`;
  }

  next();
});

export default router;
```

#### 4.6.2 路由守卫说明

**认证守卫**：
- 在全局前置守卫中检查 Token 是否存在
- 未登录用户访问需要认证的路由时，重定向到登录页
- 登录后跳转到原访问页面

**权限守卫**：
- 检查用户是否拥有路由所需的权限
- 无权限时跳转到首页或显示无权限页面

**元信息（meta）**：
- `requiresAuth`: 是否需要登录
- `title`: 页面标题
- `permission`: 所需权限

### 4.7 API 设计

#### 4.7.1 Axios 封装

```typescript
// src/utils/request.ts
import axios, { AxiosInstance, AxiosError, InternalAxiosRequestConfig, AxiosResponse } from 'axios';
import { ElMessage } from 'element-plus';
import { useAuthStore } from '@/stores/auth';

const request: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// 请求拦截器
request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const authStore = useAuthStore();
    if (authStore.token) {
      config.headers.Authorization = `Bearer ${authStore.token}`;
    }
    return config;
  },
  (error: AxiosError) => {
    return Promise.reject(error);
  }
);

// 响应拦截器
request.interceptors.response.use(
  (response: AxiosResponse) => {
    const { code, message: msg, data } = response.data;

    if (code === 0) {
      return data;
    } else {
      ElMessage.error(msg || '请求失败');
      return Promise.reject(new Error(msg || '请求失败'));
    }
  },
  (error: AxiosError) => {
    if (error.response?.status === 401) {
      const authStore = useAuthStore();
      authStore.logout();
      window.location.href = '/login';
    } else {
      ElMessage.error(error.message || '网络错误');
    }
    return Promise.reject(error);
  }
);

export default request;
```

#### 4.7.2 API 模块

```typescript
// src/api/auth.ts
import request from '@/utils/request';

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  userInfo: UserInfo;
  expiresIn: number;
}

export const authApi = {
  login: (data: LoginRequest) => request.post<LoginResponse>('/auth/login', data),
  logout: () => request.post('/auth/logout'),
  getCurrentUser: () => request.get<UserInfo>('/auth/current'),
  checkPermission: (resource: string, action: string) =>
    request.post<{ hasPermission: boolean }>('/auth/check', { resource, action }),
  changePassword: (data: { oldPassword: string; newPassword: string }) =>
    request.post('/auth/password/change', data),
};

// src/api/document.ts
export const documentApi = {
  upload: (file: File, data: UploadDocRequest) => {
    const formData = new FormData();
    formData.append('file', file);
    Object.entries(data).forEach(([key, value]) => {
      if (value !== undefined) {
        formData.append(key, value as string);
      }
    });
    return request.post<Document>('/doc/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
  getDetail: (id: number) => request.get<Document>(`/doc/${id}`),
  download: (id: number) => request.get(`/doc/${id}/download`, { responseType: 'blob' }),
  preview: (id: number, format: string = 'html') =>
    request.get(`/doc/${id}/preview`, { params: { format } }),
  update: (id: number, data: UpdateDocRequest) => request.put(`/doc/${id}`, data),
  delete: (id: number) => request.delete(`/doc/${id}`),
  getVersions: (id: number) => request.get<DocVersion[]>(`/doc/${id}/versions`),
  getList: (data: DocQueryRequest) => request.post<PageResult<Document>>('/doc/list', data),
  batchDelete: (ids: number[]) =>
    request.delete('/doc/batch', { data: { ids } }),
};

// 其他 API 模块类似...
```

### 4.8 WebSocket 设计

#### 4.8.1 WebSocket Composable

```typescript
// src/composables/useWebSocket.ts
import { ref, onUnmounted } from 'vue';
import { useAuthStore } from '@/stores/auth';

interface UseWebSocketOptions {
  onMessage?: (data: any) => void;
  onOpen?: () => void;
  onClose?: () => void;
  onError?: (error: Event) => void;
}

export function useWebSocket(options: UseWebSocketOptions = {}) {
  const authStore = useAuthStore();
  const ws = ref<WebSocket | null>(null);
  const isConnected = ref(false);
  const { onMessage, onOpen, onClose, onError } = options;

  function connect() {
    if (!authStore.token) return;

    const wsUrl = `${import.meta.env.VITE_WS_BASE_URL}/ws?token=${authStore.token}`;
    ws.value = new WebSocket(wsUrl);

    ws.value.onopen = () => {
      isConnected.value = true;
      onOpen?.();
    };

    ws.value.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data);
        onMessage?.(data);
      } catch (error) {
        console.error('Failed to parse WebSocket message:', error);
      }
    };

    ws.value.onclose = () => {
      isConnected.value = false;
      onClose?.();
    };

    ws.value.onerror = (error) => {
      onError?.(error);
    };
  }

  function disconnect() {
    if (ws.value) {
      ws.value.close();
      ws.value = null;
      isConnected.value = false;
    }
  }

  function send(data: any) {
    if (ws.value?.readyState === WebSocket.OPEN) {
      ws.value.send(JSON.stringify(data));
    }
  }

  // 组件卸载时断开连接
  onUnmounted(() => {
    disconnect();
  });

  // 自动连接
  connect();

  return {
    isConnected,
    send,
    connect,
    disconnect,
  };
}
```

#### 4.8.2 使用示例

```vue
<script setup lang="ts">
import { useWebSocket } from '@/composables/useWebSocket';

const { isConnected, send } = useWebSocket({
  onMessage: (data) => {
    if (data.type === 'upload_progress') {
      updateProgress(data.data.docId, data.data.progress);
    } else if (data.type === 'rag_complete') {
      appendChatMessage(data.data);
    }
  },
});

function updateProgress(docId: number, progress: number) {
  // 更新上传进度
}

function appendChatMessage(message: any) {
  // 添加聊天消息
}
</script>
```

### 4.9 性能优化

#### 4.9.1 代码分割

```typescript
// 路由懒加载（Vue Router 内置支持）
const routes: RouteRecordRaw[] = [
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      {
        path: 'dashboard',
        component: () => import('@/views/Dashboard/index.vue'),
      },
      {
        path: 'documents',
        component: () => import('@/views/Document/List/index.vue'),
      },
    ],
  },
];
```

#### 4.9.2 虚拟列表

```vue
<template>
  <el-virtual-list
    :data="documents"
    :height="600"
    :item-size="80"
    :item-key="item => item.id"
  >
    <template #default="{ item }">
      <DocumentItem :document="item" />
    </template>
  </el-virtual-list>
</template>
```

#### 4.9.3 图片懒加载

```vue
<template>
  <img
    v-lazy="document.cover"
    :alt="document.name"
    class="lazy-image"
  />
</template>
```

### 4.10 部署配置

#### 4.10.1 环境变量

```bash
# .env.development
VITE_API_BASE_URL=http://localhost:8080
VITE_WS_BASE_URL=ws://localhost:8080

# .env.production
VITE_API_BASE_URL=https://api.example.com
VITE_WS_BASE_URL=wss://api.example.com
```

#### 4.10.2 构建配置

```typescript
// vite.config.ts
import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import path from 'path';

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
    },
  },
  build: {
    outDir: 'dist',
    sourcemap: false,
    rollupOptions: {
      output: {
        manualChunks: {
          'vue-vendor': ['vue', 'vue-router', 'pinia'],
          'element-plus': ['element-plus', '@element-plus/icons-vue'],
          'chart-vendor': ['echarts', '@antv/g6'],
        },
      },
    },
    chunkSizeWarningLimit: 1000,
  },
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
      '/ws': {
        target: 'ws://localhost:8080',
        ws: true,
      },
    },
  },
});
```

---

## 5. 数据设计

### 4.1 MySQL 数据库设计

#### 4.1.1 表命名规范
- 所有表名以 `ak_` 为前缀
- 按模块分组：`ak_user`、`ak_doc`、`ak_category`、`ak_audit_log`

#### 4.1.2 核心表结构（精简）

**文档管理相关表**（`aios-module-document`）：
```sql
-- 文档主表
CREATE TABLE `document` (
  `id` bigint PRIMARY KEY AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `file_path` varchar(500),
  `file_type` varchar(50),
  `file_size` bigint,
  `category_id` bigint,
  `secret_level` tinyint DEFAULT 2,
  `data_category_id` bigint,
  `summary` text,
  `status` tinyint DEFAULT 0,
  `view_count` int DEFAULT 0,
  `download_count` int DEFAULT 0,
  -- 标准审计字段：creator, create_time, updater, update_time, deleted, tenant_id
);

-- 文档分类
CREATE TABLE `document_category` (
  `id` bigint PRIMARY KEY AUTO_INCREMENT,
  `parent_id` bigint DEFAULT 0,
  `name` varchar(100) NOT NULL,
  `sort` int DEFAULT 0,
  `description` varchar(500)
  -- 标准审计字段
);

-- 文档标签
CREATE TABLE `document_tag` (
  `id` bigint PRIMARY KEY AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  `color` varchar(20),
  `sort` int DEFAULT 0,
  `status` tinyint DEFAULT 0
  -- 标准审计字段
);

-- 文档-标签关联
CREATE TABLE `document_tag_relation` (
  `id` bigint PRIMARY KEY AUTO_INCREMENT,
  `document_id` bigint NOT NULL,
  `tag_id` bigint NOT NULL
);

-- 分级标准
CREATE TABLE `ak_classify_level` (
  `id` bigint PRIMARY KEY AUTO_INCREMENT,
  `name` varchar(30) NOT NULL,
  `code` varchar(20) NOT NULL UNIQUE,
  `level` tinyint NOT NULL UNIQUE,
  `protection_measures` json,
  `color` varchar(20),
  `status` tinyint DEFAULT 0
  -- 标准审计字段
);

-- 分类分级规则
CREATE TABLE `ak_classify_rule` (
  `id` bigint PRIMARY KEY AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `category_id` bigint,
  `data_category_id` bigint,
  `level_id` bigint NOT NULL,
  `rule_type` varchar(20) NOT NULL,
  `rule_config` json NOT NULL,
  `priority` int DEFAULT 0,
  `status` tinyint DEFAULT 0
  -- 标准审计字段
);

-- 分类分级记录
CREATE TABLE `ak_classify_record` (
  `id` bigint PRIMARY KEY AUTO_INCREMENT,
  `target_type` varchar(20) NOT NULL,
  `target_id` bigint NOT NULL,
  `level_id` bigint NOT NULL,
  `classify_type` varchar(20) NOT NULL,
  `classifier_id` bigint NOT NULL,
  `review_status` tinyint DEFAULT 0
  -- 标准审计字段
);

-- 分类分级审计日志
CREATE TABLE `ak_classify_audit` (
  `id` bigint PRIMARY KEY AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `operation` varchar(50) NOT NULL,
  `old_level_id` bigint,
  `new_level_id` bigint,
  `detail` text
  -- 标准审计字段
);

-- 数据分类（合规维度 - GB/T 43697-2024）
CREATE TABLE `ak_data_category` (
  `id` bigint PRIMARY KEY AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `code` varchar(50) NOT NULL UNIQUE,
  `default_secret_level` tinyint,
  `description` varchar(500),
  `compliance_tip` varchar(500),
  `status` tinyint DEFAULT 0
  -- 标准审计字段
);
```

**搜索相关表**（`aios-module-search`）：
```sql
-- 搜索历史
CREATE TABLE `ak_search_history` (
  `id` bigint PRIMARY KEY AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `keyword` varchar(500) NOT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

**知识图谱相关表**（`aios-module-knowledge-graph`）：
```sql
-- 图谱节点
CREATE TABLE `ak_graph_node` (
  `id` bigint PRIMARY KEY AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `entity_type` varchar(50) NOT NULL,
  `entity_id` bigint,
  `properties` json,
  `description` text
  -- 标准审计字段
);

-- 图谱关系
CREATE TABLE `ak_graph_relation` (
  `id` bigint PRIMARY KEY AUTO_INCREMENT,
  `source_id` bigint NOT NULL,
  `target_id` bigint NOT NULL,
  `relation_type` varchar(50) NOT NULL,
  `weight` double DEFAULT 1.0,
  `properties` json
  -- 标准审计字段
);
```

**AI 相关表**（`aios-module-ai`）：
```sql
-- AI API 密钥
CREATE TABLE `ai_api_key` (...);
-- AI 模型配置
CREATE TABLE `ai_model` (...);
-- AI 对话角色
CREATE TABLE `ai_chat_role` (...);
-- AI 对话会话
CREATE TABLE `ai_chat_conversation` (...);
-- AI 对话消息
CREATE TABLE `ai_chat_message` (...);
-- AI 知识库
CREATE TABLE `ai_knowledge` (...);
-- AI 知识库文档
CREATE TABLE `ai_knowledge_document` (...);
-- AI 知识库分段
CREATE TABLE `ai_knowledge_segment` (...);
```

#### 4.1.3 分库分表策略（后期）
- `ak_doc` 按 `id` 哈希分 8 库
- `ak_audit_log` 按月分表

### 4.2 Elasticsearch 索引设计

#### 4.2.1 索引 `ak_doc_index`
```json
{
  "mappings": {
    "properties": {
      "doc_id": { "type": "keyword" },
      "title": { "type": "text", "analyzer": "ik_max_word" },
      "content": { "type": "text", "analyzer": "ik_max_word" },
      "category_name": { "type": "keyword" },
      "tags": { "type": "keyword" },
      "secret_level": { "type": "byte" },
      "upload_time": { "type": "date" },
      "author": { "type": "keyword" },
      "content_vector": { "type": "dense_vector", "dims": 768 }   // Phase 2 启用
    }
  }
}
```

### 4.3 图谱模型（MySQL 存储，Neo4j 可选）

> **当前方案**：图谱数据存储在 MySQL 的 `ak_graph_node` 和 `ak_graph_relation` 表中。
> Neo4j 作为可选组件，配置 `neo4j.enabled=true` 后可启用高级图查询功能。

**实体类型（7 种）**：
- `DOCUMENT`（文档）、`PERSON`（人员）、`DEPARTMENT`（部门）、`CONCEPT`（概念）、`MEDIA`（素材）、`CATEGORY`（分类）、`TAG`（标签）

**关系类型（10 种）**：
- `AUTHORED`（创作）、`EDITED`（编辑）、`VIEWED`（浏览）、`DOWNLOADED`（下载）、`BELONGS_TO`（属于）、`REFERENCES`（引用）、`SIMILAR_TO`（相似）、`CONTAINS_MEDIA`（包含素材）、`MENTIONS`（提及）、`CLASSIFIED`（归类）

**自动同步机制**：
- 文档创建 → 自动创建 DOCUMENT 节点 + CLASSIFIED 关系（→CATEGORY, →TAG）
- 文档更新 → 更新节点属性和关系
- 文档删除 → 级联删除节点和关系

---

## 6. 接口设计

### 5.1 统一规范
- **协议**：RESTful JSON
- **时间格式**：ISO 8601 (`yyyy-MM-dd'T'HH:mm:ss.SSSZ`)
- **分页**：`page` (从1开始), `size` (默认20)
- **响应结构**：
```json
{
  "code": 0,
  "message": "success",
  "data": {},
  "timestamp": 1680000000000
}
```

### 5.2 关键 API 示例

#### 5.2.1 文档上传
```http
POST /doc/upload
Content-Type: multipart/form-data
Authorization: Bearer <jwt>

file: [binary]
categoryId: 123
tags: ["产品", "手册"]
secretLevel: 1
```

#### 5.2.2 RAG 问答
```http
POST /ai/rag
Content-Type: application/json
Authorization: Bearer <jwt>

{
  "question": "如何配置产品 X 的告警阈值？",
  "topK": 5
}

Response:
{
  "code": 0,
  "data": {
    "answer": "根据《产品 X 配置指南》第 3.2 节...",
    "references": [
      {
        "docId": 1001,
        "title": "产品 X 配置指南",
        "chunkContent": "告警阈值位于设置->告警->阈值范围..."
      }
    ]
  }
}
```

#### 5.2.3 统一智能搜索
```http
POST /search/smart
Content-Type: application/json
Authorization: Bearer <jwt>

{
  "keyword": "年假怎么休？",
  "categoryIds": [10, 11],
  "tags": [],
  "secretLevel": null,
  "page": 1,
  "size": 20
}

Response:
{
  "code": 0,
  "data": {
    "aiAnswer": {
      "answer": "根据《员工手册》第三章，入职满一年可享受带薪休假...",
      "references": [
        {
          "docId": 1001,
          "title": "员工手册 v2.0",
          "segmentId": 12,
          "segmentContent": "第三章 考勤管理...",
          "similarity": 0.92
        }
      ]
    },
    "documents": {
      "total": 5,
      "list": [
        {
          "docId": 1001,
          "title": "员工手册 v2.0",
          "highlight": "<em>年假</em>制度规定...",
          "score": 0.95
        }
      ]
    }
  }
}
```

### 5.3 模块间 Feign 接口（微服务模式）

| 调用方 | 被调用方 | Feign Client | 用途 |
|--------|----------|--------------|------|
| `ak-search` | `ak-ai` | `AiFeignClient` | 智能搜索时调用向量检索 + AI 生成回答 |
| `ak-ai` | `ak-search` | `SearchFeignClient` | RAG 问答中的文档补充检索 |
| `ak-document` | `ak-ai` | `AiFeignClient` | 文档发布时触发自动分段向量化 |
| `ak-graph` | `ak-ai` | `AiFeignClient` | 实体抽取 |
| `ak-admin` | 所有业务模块 | 各模块 Feign 客户端 | 聚合数据 |

示例：
```java
@FeignClient(name = "search-service", path = "/search")
public interface SearchFeignClient {
    @PostMapping("/semantic")
    PageResult<DocHit> semanticSearch(@RequestBody SemanticQuery query);
}
```

---

## 7. 非功能性设计

### 6.1 高并发
- **缓存**：Redis 缓存热点文档元数据（TTL 5分钟）
- **异步**：文档内容抽取、切片、向量化使用线程池 `@Async`
- **数据库连接池**：HikariCP，最大 200 连接
- **限流**：Sentinel，AI 接口 QPS = 10

### 6.2 高可用
- **无状态**：所有业务模块无会话状态，JWT 认证
- **健康检查**：`/actuator/health`，K8s 探针
- **熔断**：Resilience4j，Ollama 调用失败时降级返回“服务繁忙”

### 6.3 安全
- **传输加密**：HTTPS（生产环境）
- **敏感数据**：MinIO 存储加密，数据库密码使用 Jasypt 加密
- **防越权**：所有数据操作前校验 `user_id` 与 `secret_level`
- **数据分类分级**：
  - 数据分类（合规维度）：`ak_data_category` 表存储按数据性质分类的类别（个人信息类、商业秘密类等），对齐 GB/T 43697-2024
  - 文档分类（内容维度）：`document_category` 表存储按主题/业务归属的内容分类（技术文档、产品手册等），两者独立管理
  - 用户密级权限：`ak_user` 表扩展 `max_secret_level` 字段，控制用户可访问的最高密级
  - 密级自动过滤：`SecretLevelInterceptor`（AOP）自动拦截文档查询/搜索接口，追加 `secret_level <= 用户max_secret_level` 条件
  - 分级保护措施：不同密级对应差异化保护策略（加密强度、审计粒度、下载控制、脱敏规则），由 `ak_classify_level.protection_measures` 配置
  - 变更审批：3 级（敏感）及以上文档的密级变更需经审核人审批，审批流程记录在 `ak_classify_record` 中

### 6.4 可观测性
- **日志**：ELK 集中收集（后期），结构化 JSON 日志
- **指标**：Prometheus + Grafana（JVM、Tomcat、Redis、ES、接口耗时）
- **链路追踪**：Spring Cloud Sleuth + Zipkin（后期）

---

## 8. 部署架构

### 7.1 单体模式（Phase 1~2）
```text
┌───────────────┐
│   服务器       │
│ 4C16G 200G    │
├───────────────┤
│ ak-boot.jar   │
│ MySQL         │
│ Redis         │
│ MinIO         │
│ Ollama        │
│ (Elasticsearch可选) │
└───────────────┘
```
启动命令：`java -jar ak-boot.jar`

### 7.2 微服务模式（Phase 4+）
```text
      ┌─────────────┐
      │  Nacos      │
      │  Gateway    │
      └──────┬──────┘
             │
    ┌────────┼────────┬────────┬────────┐
    ▼        ▼        ▼        ▼        ▼
 auth    doc    search    ai     graph
service service  service service service
    │        │        │        │        │
    └────────┴────────┴────────┴────────┘
                     │
              ┌──────┴──────┐
              │ 中间件集群   │
              │ MySQL/Redis │
              │ ES/Neo4j    │
              │ MinIO/Ollama│
              └─────────────┘
```
- 每个服务独立部署 2 副本，通过 Nacos 注册发现
- 使用 Docker + Kubernetes 编排

### 7.3 环境要求
| 环境 | 最低配置 | 推荐配置 |
|------|----------|----------|
| 开发/测试 | 8G RAM, 4核 | 16G RAM, 8核 |
| 生产（单体） | 16G RAM, 8核 | 32G RAM, 16核 |
| 生产（微服务） | 32G RAM 以上集群 | 64G RAM 以上集群 |

---

## 9. 模块独立拆分检查表（微服务就绪）

| 条件 | aios-system | aios-infra | aios-document | aios-search | aios-ai | aios-graph |
|------|-------------|------------|---------------|-------------|---------|------------|
| 独立数据库表 | ✅ | ✅ | ✅ document + classify 共 10+ 表 | ✅ search_history | ✅ 9 张表 | ✅ 2 张表 |
| 无直接数据库跨库查询 | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| 对外暴露 REST API | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| 事件驱动解耦 | 无 | 无 | 发布 DocumentChangeEvent | 监听 | 监听 | 监听 |
| 可独立启动 | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| 配置外部化 | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |

> **说明**：当前为单体模式（`aios-server` 组合所有模块），所有模块通过 `DocumentChangeEvent` Spring ApplicationEvent 解耦。微服务拆分时，事件机制可替换为消息队列（RabbitMQ/Kafka）。

---

## 10. 演进路线图

```text
后端：
Phase 1 (6周)      Phase 2 (5周)      Phase 2.5 (2周)     Phase 3 (4周)       Phase 4 (5周)
─────────────      ─────────────      ────────────────    ─────────────       ─────────────
单体 ak-boot  ──→  + RAG 流水线  ──→ + 分类分级管理 ──→ + ES 全文检索 ──→ + Neo4j 知识图谱
+ MySQL 搜索        + 向量检索         + 分级标准/规则      + 多租户             + 实体抽取
+ Ollama 基础问答   + 智能推荐         + 密级权限控制       + 索引同步           + 可视化
                                       + 分级审计日志

前端：
Phase 0 (8周，与后端并行开发)
─────────────────────────────────────────────────────────────
项目搭建 → 公共组件 → 业务组件 → 页面开发 → API 对接
          → WebSocket → 测试优化 → 部署上线

整合：
─────────────────────────────────────────────────────────────
后端 API (Phase 1-3 完成) + 前端应用 (Phase 0 完成)
         ↓
    Phase 3.5 (3周) - 前后端联调测试
         ├─ 配置补充（CORS、WebSocket、Swagger）
         ├─ API 对接测试
         ├─ 全链路功能测试
         ├─ 性能测试和优化
         ├─ 安全测试
         └─ 部署架构验证
         ↓
    生产部署（单体架构）
         ↓
Phase 4 (5周) - Neo4j 知识图谱
    └─ 后端 Neo4j + 前端图谱页面 → 完整知识图谱功能
         ↓
Phase 5 (可选) - 微服务化
    └─ 后端微服务拆分 + 前端适配 → 微服务架构升级
```

**关键里程碑**：

1. **Phase 1-3 完成**：后端核心功能完成，可提供 REST API
2. **Phase 0 完成**：前端应用完成，可独立运行
3. **Phase 3.5 完成**：前后端联调通过，系统可上线
4. **Phase 4 完成**：知识图谱功能完整
5. **Phase 5 完成**：微服务架构升级（可选）

**重要说明**：

- Phase 3.5 是关键阶段，必须在 Phase 4 之前完成
- Phase 3.5 完成后，系统可作为一个完整的单体应用部署上线
- Phase 4（Neo4j）和 Phase 5（微服务）是可选的增强阶段
- 前端开发与后端开发并行进行，后端 API 完成后立即进行前端对接
- Phase 3.5 期间发现的任何问题必须修复后才能进入下一阶段

每个阶段完成后均可稳定部署到生产环境，且代码结构已经为下阶段做好准备（例如向量字段预留、图谱接口空实现）。

---

## 11. 附录

### 10.1 模块间依赖矩阵（单体模式下）

| 模块 | 依赖模块 |
|------|----------|
| `aios-server` | 所有业务模块 |
| `aios-module-document` | `aios-framework`（含分类分级子模块） |
| `aios-module-search` | `aios-framework`，事件依赖 `aios-module-document` |
| `aios-module-ai` | `aios-framework`，Spring AI 1.1.2，事件依赖 `aios-module-document` |
| `aios-module-knowledge-graph` | `aios-framework`，事件依赖 `aios-module-document` |
| `aios-module-system` | `aios-framework` |
| `aios-module-infra` | `aios-framework` |

### 10.2 关键配置示例

```yaml
# application-minimal.yml (单体模式)
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ry_vue
  redis:
    host: localhost
  elasticsearch:
    uris: http://localhost:9200
  ai:
    vectorstore:
      type: redis  # 向量存储：redis / simple
  ollama:
    base-url: http://127.0.0.1:11434

# MinIO 对象存储
minio:
  endpoint: http://localhost:9000
  access-key: minioadmin
  secret-key: minioadmin

# AI 向量化配置
aios:
  ai:
    vectorization:
      enabled: false  # 向量化临时禁用（内存不足）
  graph:
    entity-extraction:
      enabled: false  # 实体提取需 Ollama 运行
    relation-discovery:
      enabled: false  # 关系发现需 Ollama 运行

# Neo4j 图数据库（可选）
neo4j:
  enabled: false  # 默认禁用，使用 MySQL 存储图谱

# ES 搜索
elasticsearch:
  enabled: true
```

### 10.3 代码组织示例（Maven 多模块）

```xml
<!-- 父 pom -->
<groupId>cn.iocoder.aios</groupId>
<artifactId>aios</artifactId>
<version>${revision}</version>
<packaging>pom</packaging>

<modules>
    <module>aios-dependencies</module>
    <module>aios-framework</module>
    <module>aios-module-system</module>
    <module>aios-module-infra</module>
    <module>aios-module-document</module>
    <module>aios-module-search</module>
    <module>aios-module-ai</module>
    <module>aios-module-knowledge-graph</module>
    <module>aios-server</module>
</modules>
```

---

**文档状态**：实施完成，持续更新
**审核**：架构组
**文档类型**：设计指导文档

**文档维护说明**：
1. 本文档为项目的设计指导文档，定义系统架构和技术方案
2. 实施过程中如需调整设计，请先更新本文档，再进行代码实现
3. 新增功能或调整技术方案时，请及时更新相关章节
4. 定期回顾和更新设计决策，确保文档与实际实施一致
5. 技术方案变更需经过架构组审核

**修订历史**：
- v4.0 (2026-05-05)：全面更新至实际实现状态 — 模块名改为 aios-* 前缀，更新所有 API 端点、数据库表、图谱模型（MySQL存储+Neo4j可选）、前端架构
- v3.0 (2026-05-04)：添加知识图谱模块设计、智能搜索统一入口、文档向量化设计
- v2.1 (2026-05-02)：JDK 升级至 OpenJDK 17，启用 AI 模块（aios-module-ai）
- v2.0 (2026-04-28)：前端技术栈调整为 Vue 3 + TypeScript，文档角度调整为设计指导文档
- v1.0 (2026-04-24)：初始版本，基于 OpenJDK 8 设计，支持微服务拆分

