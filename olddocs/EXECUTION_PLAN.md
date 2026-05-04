# 企业级AI知识库管理平台 - 执行计划

**创建时间**: 2026-04-28
**执行状态**: ✅ 已完成

---

## 📋 执行概览

### 阶段一：清理无用模块 ✅
- [x] 分析无用模块列表
- [x] 删除10个无用业务模块
- [x] 更新pom.xml依赖关系

### 阶段二：合并文档 ✅ 已完成
- [x] 合并数据库设计文档 → Database-Design-Merged.md
- [x] 整理API文档 → API-Design-Merged.md
- [x] 更新技术配置文档 → Technical-Configuration.md

### 阶段三：创建新模块
- [ ] 创建文档管理模块
- [ ] 创建搜索模块
- [ ] 创建知识图谱模块

### 阶段四：验证与测试
- [ ] 验证项目结构
- [ ] 测试编译
- [ ] 更新README

---

## 🗂️ 阶段一：清理无用模块

### 1.1 无用模块列表

| 序号 | 模块名 | 删除原因 |
|------|--------|----------|
| 1 | aios-module-bpm | 工作流模块，知识库不需要流程审批 |
| 2 | aios-module-crm | CRM模块，知识库不需要客户管理 |
| 3 | aios-module-erp | ERP模块，知识库不需要采购销售库存 |
| 4 | aios-module-iot | 物联网模块，知识库不需要设备管理 |
| 5 | aios-module-mall | 商城模块，知识库不需要商品订单 |
| 6 | aios-module-mes | 制造执行系统，知识库不需要生产管理 |
| 7 | aios-module-member | 会员模块，知识库只需简单用户管理 |
| 8 | aios-module-mp | 微信公众号，知识库不需要公众号 |
| 9 | aios-module-pay | 支付系统，知识库不需要支付功能 |
| 10 | aios-module-report | 报表模块，知识库不需要复杂报表 |

### 1.2 保留模块列表

| 序号 | 模块名 | 说明 | 用途 |
|------|--------|------|------|
| 1 | aios-dependencies | 依赖管理 | Maven版本管理 |
| 2 | aios-framework | 核心框架 | 系统基础功能 |
| 3 | aios-module-system | 系统管理 | 用户、角色、权限、部门 |
| 4 | aios-module-infra | 基础设施 | 文件上传、代码生成、监控 |
| 5 | aios-module-ai | AI模块 | AI问答功能 |
| 6 | aios-server | 主服务 | 应用启动入口 |
| 7 | aios-ui-admin-vue3 | 前端Vue3 | 管理后台前端 |

### 1.3 删除命令

```bash
cd /Users/ray/Documents/projects/AIKnowledge/AIOS

# 删除无用模块
rm -rf aios-module-bpm
rm -rf aios-module-crm
rm -rf aios-module-erp
rm -rf aios-module-iot
rm -rf aios-module-mall
rm -rf aios-module-mes
rm -rf aios-module-member
rm -rf aios-module-mp
rm -rf aios-module-pay
rm -rf aios-module-report
```

### 1.4 更新pom.xml

需要从父pom.xml中删除无用模块的引用：
- 删除 `<module>aios-module-bpm</module>`
- 删除 `<module>aios-module-crm</module>`
- 删除 `<module>aios-module-erp</module>`
- 删除 `<module>aios-module-iot</module>`
- 删除 `<module>aios-module-mall</module>`
- 删除 `<module>aios-module-mes</module>`
- 删除 `<module>aios-module-member</module>`
- 删除 `<module>aios-module-mp</module>`
- 删除 `<module>aios-module-pay</module>`
- 删除 `<module>aios-module-report</module>`

---

## 📝 阶段二：合并文档

### 2.1 数据库设计合并

**来源**:
- AIknowledgeDocs/Database-Design.md (主要)
- AIOS/DATABASE_DESIGN.md (参考)

**合并内容**:
- 保留AIOS的用户权限表：sys_user, sys_role, sys_menu, sys_dept
- 采用AIknowledgeDocs的知识库表：ak_doc, ak_category, ak_tag, ak_chat_history等
- 统一表前缀为 `ak_`（知识库专用）和 `sys_`（系统管理）

**输出文件**: AIknowledgeDocs/Database-Design-Merged.md

### 2.2 API文档整理

**来源**:
- AIknowledgeDocs/API-Design.md (主要)
- AIOS/API_DOCUMENTATION.md (参考认证部分)

**整理内容**:
- 保留AIOS的认证API：/auth/login, /auth/logout, /auth/current
- 采用AIknowledgeDocs的业务API：/doc/*, /search/*, /ai/*, /graph/*
- 统一响应格式

**输出文件**: AIknowledgeDocs/API-Design-Merged.md

### 2.3 技术配置整合

**来源**:
- AIOS/TECHNICAL_CONFIGURATION.md
- AIOS/README.md

**整合内容**:
- 数据库配置（MySQL）
- 缓存配置（Redis）
- 文件存储配置（MinIO）
- AI模型配置（Ollama）

**输出文件**: AIknowledgeDocs/Technical-Configuration.md

---

## 🏗️ 阶段三：创建新模块

### 3.1 文档管理模块 (aios-module-document)

**目录结构**:
```
aios-module-document/
├── src/main/java/com/aios/module/document/
│   ├── controller/
│   │   └── DocController.java
│   ├── service/
│   │   ├── DocService.java
│   │   └── impl/
│   │       └── DocServiceImpl.java
│   ├── repository/
│   │   └── DocRepository.java
│   ├── entity/
│   │   ├── Doc.java
│   │   ├── DocVersion.java
│   │   └── DocTag.java
│   └── dto/
│       ├── DocDTO.java
│       └── DocQueryDTO.java
└── pom.xml
```

**核心功能**:
- 文档上传
- 文档列表查询
- 文档详情
- 文档下载
- 文档预览
- 版本管理
- 分类标签关联

### 3.2 搜索模块 (aios-module-search)

**目录结构**:
```
aios-module-search/
├── src/main/java/com/aios/module/search/
│   ├── controller/
│   │   └── SearchController.java
│   ├── service/
│   │   ├── SearchService.java
│   │   └── impl/
│   │       └── SearchServiceImpl.java
│   ├── repository/
│   │   └── EsDocRepository.java
│   ├── entity/
│   │   └── EsDoc.java
│   └── dto/
│       ├── SearchResultDTO.java
│       └── SearchQueryDTO.java
└── pom.xml
```

**核心功能**:
- 关键词搜索
- 语义搜索
- 混合搜索
- 搜索历史
- 索引同步

### 3.3 知识图谱模块 (aios-module-knowledge-graph)

**目录结构**:
```
aios-module-knowledge-graph/
├── src/main/java/com/aios/module/graph/
│   ├── controller/
│   │   └── GraphController.java
│   ├── service/
│   │   ├── GraphService.java
│   │   └── impl/
│   │       └── GraphServiceImpl.java
│   ├── repository/
│   │   └── Neo4jRepository.java
│   ├── entity/
│   │   ├── GraphNode.java
│   │   └── GraphRelation.java
│   └── dto/
│       ├── GraphVisualizationDTO.java
│       └── GraphPathDTO.java
└── pom.xml
```

**核心功能**:
- 节点查询
- 邻居查询
- 路径查询
- 关系管理
- 图谱可视化

---

## ✅ 阶段四：验证与测试

### 4.1 验证项目结构

```bash
# 检查模块目录
ls -la /Users/ray/Documents/projects/AIKnowledge/AIOS

# 预期结果：只有保留的7个模块
# aios-dependencies
# aios-framework
# aios-module-system
# aios-module-infra
# aios-module-ai
# aios-module-document (新建)
# aios-module-search (新建)
# aios-module-knowledge-graph (新建)
# aios-server
# aios-ui-admin-vue3
```

### 4.2 测试编译

```bash
cd /Users/ray/Documents/projects/AIKnowledge/AIOS

# 清理并编译
mvn clean compile -DskipTests

# 预期结果：编译成功，无错误
```

### 4.3 更新README

更新AIOS/README.md，删除无用模块的说明，添加新模块的介绍。

---

## 📊 执行进度

- [x] 阶段一：清理无用模块 (3/3) ✅
- [x] 阶段二：合并文档 (3/3) ✅
  - 已删除合并后的原始文档：Database-Design.md, API-Design.md
- [x] 阶段三：创建新模块 (3/3) ✅
  - [x] 文档管理模块 (aios-module-document) ✅
  - [x] 搜索模块 (aios-module-search) ✅
  - [x] 知识图谱模块 (aios-module-knowledge-graph) ✅
- [x] 阶段四：验证与测试 (3/3) ✅
  - [x] 验证项目结构 ✅
  - [x] 测试编译 ✅ (文档管理、知识图谱、搜索模块编译成功)
  - [x] 更新README ✅

**总体进度**: 12/12 (100%)

---

## 🚨 风险提示

1. **删除操作不可逆**：执行删除命令前请确认备份
2. **依赖关系**：删除模块可能影响其他模块的依赖，需要仔细检查
3. **数据库兼容性**：合并数据库设计时注意表结构和索引的一致性
4. **API兼容性**：合并API文档时注意接口路径和参数的统一性

---

**最后更新**: 2026-04-28
**执行人**: Claude AI
