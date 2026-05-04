# 企业级 AI 知识库管理平台 - 项目概述

## 项目简介

**企业级 AI 知识库管理平台** 是一个基于 Spring Boot + MyBatis Plus + Vue3 的智能知识管理系统，集成了文档管理、智能搜索、知识图谱和 AI 问答功能。

### 项目特色

- 🚀 **企业级架构** - 基于 Spring Boot 3.4.7 和 Vue3 构建
- 🔧 **模块化设计** - 支持水平扩展和微服务拆分
- 📊 **多租户架构** - 内置多租户支持
- 🔒 **安全认证** - 基于 JWT 的权限管理
- 📱 **响应式设计** - 支持 PC、移动端适配
- 🔧 **代码生成** - 自动生成前后端代码
- 🔍 **智能搜索** - 统一搜索入口（ES 关键词检索 + 向量语义检索 + AI 回答），文档上传即自动向量化
- 🧠 **知识图谱** - 基于 Neo4j 的实体关系建模
- 🤖 **AI 集成** - 集成 Spring AI 和 Ollama 本地大模型

## 技术栈

### 后端技术
- **核心框架**：Spring Boot 3.4.7（已集成 Spring AI 1.1.2）
- **ORM 框架**：MyBatis Plus 3.5.7
- **安全框架**：Spring Security + JWT
- **多数据源**：Dynamic DataSource 3.6.1
- **缓存框架**：Redis + Redisson 3.32.0
- **连接池**：HikariCP + Druid 1.2.23
- **搜索引擎**：Elasticsearch 7.17.x
- **图数据库**：Neo4j 4.4.x
- **AI 框架**：Spring AI 1.1.2 + Ollama（已启用）
- **对象存储**：MinIO 8.5.7
- **文档生成**：Swagger / Knife4j

### 前端技术
- **核心框架**：Vue 3 + TypeScript
- **UI 框架**：Element Plus 2.11.1
- **状态管理**：Pinia 2.1.7
- **路由管理**：Vue Router 4.4.5
- **HTTP 客户端**：Axios 1.9.0
- **构建工具**：Vite 5.1.4
- **图表组件**：ECharts 5.5.0

### 开发工具
- **项目构建**：Maven 3.9+
- **版本控制**：Git
- **开发工具**：IDEA / VSCode
- **API 测试**：Postman / Apifox

## 项目结构

```
AIKnowledge/
├── aios-dependencies/          # 依赖管理
├── aios-framework/            # 核心框架
│   ├── aios-spring-boot-starter-biz-data-permission/  # 数据权限
│   ├── aios-spring-boot-starter-biz-tenant/           # 多租户
│   ├── aios-spring-boot-starter-excel/               # Excel处理
│   ├── aios-spring-boot-starter-job/                 # 定时任务
│   ├── aios-spring-boot-starter-mq/                 # 消息队列
│   ├── aios-spring-boot-starter-mybatis/             # MyBatis增强
│   ├── aios-spring-boot-starter-protection/          # 安全防护
│   ├── aios-spring-boot-starter-redis/               # Redis增强
│   ├── aios-spring-boot-starter-security/            # 安全认证
│   └── aios-spring-boot-starter-web/                 # Web增强
├── aios-server/                # 主服务（启动入口）
├── aios-module-system/        # 系统管理模块
├── aios-module-infra/          # 基础设施模块
├── aios-module-ai/             # AI 模块
├── aios-module-document/       # 文档管理模块
├── aios-module-search/         # 搜索模块
├── aios-module-knowledge-graph/# 知识图谱模块
├── aios-ui-admin-vue3/        # 前端 Vue3
├── sql/                        # 数据库脚本
└── script/                     # 部署脚本
```

## 核心功能

### 1. 系统管理
- **用户管理**：用户信息、角色权限、部门管理
- **菜单管理**：动态菜单配置、权限控制
- **角色管理**：角色授权、数据权限
- **字典管理**：系统字典、业务字典
- **参数配置**：系统参数、业务配置
- **通知公告**：系统通知、公告管理
- **操作日志**：操作记录、日志查询
- **登录日志**：登录记录、异常监控
- **在线用户**：在线状态、踢人下线

### 2. 文档管理
- **文档上传**：支持多种格式文档上传（Word、PDF、Excel、PPT等）
- **文档列表**：查看所有文档，支持按分类、标签、上传时间等条件筛选
- **文档详情**：查看文档详细信息，包括版本历史、标签、分类等
- **文档下载**：支持下载原始文档文件
- **文档预览**：在线预览文档内容，无需下载
- **版本管理**：管理文档版本，支持版本回退、版本对比
- **分类管理**：创建文档分类，实现文档的层次化管理
- **标签管理**：为文档添加标签，方便检索和分类管理
- **数据分类分级**：数据安全分级标准管理（公开/内部/敏感/重要/核心）、分类分级规则引擎、文档密级标注、用户密级权限控制、分级审批流程、分级审计日志

### 3. 智能搜索（统一入口）
- **统一搜索**：用户输入关键词或自然语言问题，系统同时执行 ES 关键词检索 + 向量语义检索
- **AI 回答**：基于知识库检索结果，AI 自动生成总结回答，附带引用来源
- **文档列表**：ES 关键词匹配结果，按相关性排序，关键词高亮
- **搜索历史**：记录用户的搜索历史，方便快速重复搜索
- **索引同步**：自动同步文档变更到搜索引擎索引
- **高级筛选**：支持按分类、标签、密级、数据分类等维度筛选搜索结果

### 4. 知识图谱
- **节点查询**：查询知识图谱中的实体节点信息
- **邻居查询**：查询节点的关联节点，展示节点间的关系网络
- **路径查询**：查询两个节点之间的关系路径，支持最短路径查询
- **关系管理**：管理节点之间的关系类型和权重
- **图谱可视化**：可视化展示知识图谱，支持缩放、拖拽、筛选等交互操作
- **图谱统计**：统计知识图谱的节点数、关系数、度分布等信息

### 5. AI 问答
- **普通对话**：支持与 AI 模型进行自然语言对话
- **RAG 问答**：自动基于所有已发布文档回答，附带引用来源
- **智能推荐**：基于用户行为推荐相关文档
- **对话历史**：记录用户的对话历史，支持上下文对话
- **自动向量化**：文档发布后自动分段向量化，无需手动操作知识库

### 6. 基础设施
- **文件管理**：文件上传、下载、预览，支持多种存储方式
- **代码生成**：前后端代码自动生成，支持单表、树表、主子表
- **服务监控**：JVM监控、SQL监控、缓存监控
- **定时任务**：任务调度、执行日志
- **消息通知**：站内信、邮件、短信
- **API管理**：接口文档、接口测试

## 部署方式

### 开发环境
1. 确保已安装 JDK 17+、Maven 3.9+、MySQL 5.7+、Redis 6.0+
2. 修改数据库配置文件 `application-local.yaml`
3. 导入数据库脚本到 MySQL
4. 运行后端服务：`mvn spring-boot:run -pl aios-server`
5. 启动前端服务：`npm install && npm run dev`

### 生产环境
1. 修改配置文件为生产环境配置
2. 打包后端服务：`mvn clean package -Dmaven.test.skip=true`
3. 构建前端项目：`npm run build`
4. 部署到服务器
5. 配置 Nginx 反向代理

## 开发指南

### 快速开始
1. 克隆项目代码
2. 配置数据库连接
3. 导入数据库脚本
4. 运行后端服务
5. 启动前端服务
6. 访问系统首页

### 开发规范
- 遵循 Spring Boot 开发规范
- 使用 MyBatis Plus 注解进行数据库操作
- 遵循 RESTful API 设计规范
- 统一异常处理和返回格式
- 使用代码生成器生成代码

### 扩展开发
- 继承基础模块进行功能扩展
- 使用注解进行权限控制
- 遵循模块化设计原则
- 保持代码风格一致

## 维护支持

### 问题反馈
- GitHub Issues：https://github.com/raychiu0202/AIOS/issues
- 项目仓库：https://github.com/raychiu0202/AIOS

### 更新日志
详见 `DOC_UPDATE_LOG.md`

---

*本文档最后更新时间：2026-05-04*