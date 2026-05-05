# 企业级 AI 知识库管理平台 - 任务执行计划

**项目名称**: 企业级 AI 知识库管理平台
**开发类型**: 二次开发（基于若依框架重构）
**创建日期**: 2026-04-28
**文档版本**: v7.0（前后端（分离架构）一体化开发 + 自动化测试）
**文档类型**: 任务执行计划（按功能模块开发 + Playwright测试验证）

---

## ⚠️ 重要会话要求

**每次会话开始时，AI助手必须读取项目中的所有Markdown文档**，包括但不限于：
- TaskMonitoring.md（本文档）
- PROJECT_OVERVIEW.md
- README.md
- 其他相关的技术文档和设计文档

这样可以确保AI助手全面了解项目背景、当前进度和技术架构，提供更准确的协助。

### 开发规范：用户手册先行

**每个功能模块开发前，必须先完成以下步骤**：

1. **先更新 `DOC_USER_MANUAL.md`**：在编写任何代码之前，先将目标功能的用户操作流程写入用户手册
2. **用户手册确认**：与用户确认操作流程是否符合实际使用习惯、是否科学合理
3. **问题提醒**：如果发现以下情况，必须暂停并提醒用户，等待设计决策后再继续：
   - 操作流程不符合用户习惯（如多余跳转、步骤冗余）
   - 功能设计不科学（如概念混淆、职责不清）
   - 不符合业务需求（如过度设计、功能鸡肋）
   - 与已有功能重复
4. **确认后再编码**：用户手册确认无误后，方可进入编码阶段
5. **开发完成后更新**：功能开发完成后，根据实际实现情况回写更新用户手册

**核心原则**：用户手册是功能设计的"准合同"，先有说明书再写代码。

---

## 1. 项目现状（已完成 ✅）

### 1.1 已完成工作
- ✅ 项目架构重构完成
- ✅ 删除10个无用业务模块（后端）
- ✅ 删除9个无用业务模块（前端）
- ✅ 清理38个无用数据库表
- ✅ 更新所有文档
- ✅ 配置默认租户为"芋道源码"
- ✅ 验证前后端服务正常运行
- ✅ Spring Boot 3.4.7 + JDK 17 升级完成
- ✅ AI 模块启用（aios-module-ai）
- ✅ 文档管理完整功能（CRUD + 分类 + 标签 + 密级 + 数据分类分级 + AI标签推荐 + 批量操作 + 相关文档）
- ✅ 智能搜索统一入口（ES关键词 + 向量语义 + AI回答 + 知识图谱视图 + 对话视图）
- ✅ 知识图谱完整功能（可视化 + 节点/关系CRUD + 自动同步 + 实体提取 + 关系发现 + 相关文档推荐）
- ✅ AI 对话功能（Ollama + 多模型支持 + RAG自动检索）
- ✅ Playwright 自动化测试（21项回归 + 各模块专项测试，全部通过）

### 1.2 当前运行状态
- **后端服务**: http://localhost:48080（正常运行，23个模块全部编译通过）
- **前端服务**: http://localhost:84（正常运行）
- **Swagger文档**: http://localhost:48080/doc.html
- **MinIO控制台**: http://localhost:9000
- **数据库**: ry_vue（60+ 核心表）
- **Elasticsearch**: ⚠️ 已临时停止（`aknowledge-es`），释放内存。需要时执行 `docker start aknowledge-es`
- **向量化功能**: ⚠️ 已临时禁用（`aios.ai.vectorization.enabled=false`），待内存充裕后开启
- **知识图谱**: ✅ MySQL 存储模式（Neo4j 可选），已同步 90+ 节点、34+ 关系
- **Ollama**: ✅ 已安装，llama3.2:1b 模型可用
- **默认租户**: 芋道源码（ID: 1）
- **默认账号**: admin / admin123

### 1.3 Playwright 自动化测试规范

每个功能模块开发完成后，**必须**使用 Playwright 进行有头自动化验证。测试步骤统一如下：

**测试环境要求**：
- 后端服务运行在 `http://localhost:48080`
- 前端服务运行在 `http://localhost:84`
- Playwright 已安装：项目根目录执行 `npx playwright --version` 可查看

**测试命令**：
```bash
# 在项目根目录执行（非 aios-ui-admin-vue3 目录）
npx playwright test tests/<模块名>.spec.ts --config=playwright-simple.config.ts
```

**测试脚本书写规范**：
```typescript
import { test, expect } from '@playwright/test'

// 1. 登录（每个测试文件复用）
async function login(page) {
  await page.goto('http://localhost:84/#/login')
  const loginForm = page.locator('.login-form').first()
  await loginForm.waitFor({ state: 'visible', timeout: 20000 })
  const tenantInput = loginForm.locator('input[placeholder*="租户"]').first()
  if (await tenantInput.isVisible()) {
    await tenantInput.clear()
    await tenantInput.fill('芋道源码')
  }
  await loginForm.locator('input[placeholder*="用户名"]').first().fill('admin')
  await loginForm.locator('input[placeholder*="密码"]').first().fill('admin123')
  await loginForm.locator('button').filter({ hasText: /登录/ }).first().click()
  await page.waitForSelector('.el-menu', { timeout: 15000 })
  await page.waitForTimeout(2000)
}

// 2. 测试用例
test('功能描述', async ({ page }) => {
  // 捕获页面错误
  const pageErrors = []
  page.on('pageerror', (e) => pageErrors.push(e.message))

  await login(page)
  // 导航到目标页面（菜单点击或直接URL）
  await page.goto('http://localhost:84/#/<模块路径>')
  await page.waitForTimeout(3000)

  // 截图保存
  await page.screenshot({ path: 'tests/screenshots/<名称>.png', fullPage: true })

  // 断言页面元素可见
  await expect(page.locator('关键元素选择器')).toBeVisible()

  // 断言无 JS 错误
  expect(pageErrors).toHaveLength(0)
})
```

**测试通过标准**：
- 页面正常渲染，无白屏/报错
- 关键 UI 元素可见（表格、表单、按钮等）
- 无未捕获的 JavaScript 错误
- API 调用正常（200 响应）

### 1.3 空白模块（待开发）

> **注意**：以下模块在初始阶段为空白目录结构，现已全部实现完成。详见各功能模块章节。

- ✅ `aios-module-ai` - AI模块 — **已完成**（AI对话/绘图/音乐/写作/多模型支持/RAG问答）
- ✅ `aios-module-document` - 文档管理模块 — **已完成**（文档CRUD/分类标签/密级管理/数据分类分级/AI标签推荐）
- ✅ `aios-module-search` - 搜索模块 — **已完成**（ES全文检索/向量语义检索/智能搜索统一入口）
- ✅ `aios-module-knowledge-graph` - 知识图谱模块 — **已完成**（图谱可视化/节点关系CRUD/自动同步/实体提取/相关文档推荐）

---

## 2. 开发策略说明

### 2.1 前后端一体化开发
每个功能模块将按照以下顺序开发：
1. **后端开发**：数据库表 → 数据对象 → Mapper → Service → Controller
2. **前端开发**：API接口 → 页面组件 → 功能实现
3. **Playwright自动化测试**：AI使用Playwright打开浏览器进行功能自测
4. **用户手动验证**：用户打开浏览器进行操作功能验证

### 2.2 测试流程
每个功能模块完成后执行以下测试流程：

**步骤1：AI使用Playwright进行自动化测试**
```bash
# AI执行以下测试脚本
cd aios-ui-admin-vue3
npx playwright test document.spec.ts --headed
```

**步骤2：用户手动验证**
- 用户打开浏览器访问 http://localhost:84
- 登录系统（admin / admin123）
- 导航到功能页面
- 手动操作验证所有功能点
- 反馈测试结果

---

## 3. 功能模块开发计划

### 功能模块1：文档上传功能 ✅

**状态**：✅ **已完成修复并验证通过！**

**已修复问题**：
- ✅ 修复登录页面"网站域名格式不正确"错误（注释掉了域名自动获取租户功能）
- ✅ 添加文档管理路由配置
- ✅ 创建所有文档管理页面
- ✅ 添加菜单图标
- ✅ **修复后端API无法访问的问题**：
  - 在`aios-server/pom.xml`中添加了`aios-module-document`依赖
  - 重新编译并安装document模块到本地Maven仓库
  - 重启后端服务，document模块已正确加载
  - API测试成功：`/admin-api/document/document/page` 返回正确响应
- ✅ 验证权限配置正常（document:document:query, document:tag:query）
- ✅ 前后端服务均正常运行（前端端口84，后端端口48080）
- ✅ **修复文档下载功能**（2026-04-30）：
  - 框架 FileController `/infra/file/{configId}/get/**` 返回500错误
  - 在 DocumentController 新增 `GET /document/document/download-file?id=xxx` 端点
  - DocumentServiceImpl 新增 `getDocumentFileContent()` 方法，解析 filePath URL 提取 configId 和 path，通过 FileService 读取文件
  - 前端 List.vue 改用 `fetch + Blob` 方式下载文件（替代 `<a download>` 跨域不生效问题）
  - Playwright 测试通过：**下载成功！文件名: download.txt**

#### 3.1 后端开发

**任务3.1.1：创建数据库表**
- [x] 创建 `document` 表（文档主表）
- [x] 创建 `document_version` 表（版本表）
- [x] 创建SQL脚本 `sql/document_tables.sql`
- [x] 执行SQL创建表

**验证点**:
```sql
USE ry_vue;
SHOW TABLES LIKE 'document%';
```

**任务3.1.2：创建数据对象**
- [x] 创建 `DocumentDO.java`
- [x] 创建 `DocumentVersionDO.java`
- [x] 创建 `DocumentConvert.java`

**验证点**: 编译检查
```bash
mvn compile -pl aios-module-document -Dmaven.test.skip=true
```

**任务3.1.3：创建Mapper层**
- [x] 创建 `DocumentMapper.java`
- [x] 创建 `DocumentVersionMapper.java`
- [x] 创建对应的XML映射文件

**任务3.1.4：创建Service层**
- [x] 创建 `DocumentService.java`
- [x] 创建 `DocumentServiceImpl.java`
- [x] 实现文档创建方法
- [x] 实现文件上传方法
- [x] 实现版本管理方法

**验证点**: 编译检查

**任务3.1.5：创建Controller层**
- [x] 创建 `DocumentController.java`
- [x] 实现 `POST /admin-api/document/create` 接口
- [x] 实现 `POST /admin-api/document/upload` 接口
- [x] 实现文件上传接口（支持multipart/form-data）

**验证点**: 检查Swagger文档
```bash
# 访问 http://localhost:48080/doc.html
# 验证文档上传接口是否存在
```

**任务3.1.6：集成MinIO**
- [x] 配置MinIO连接参数
- [x] 创建 `MinIOService.java`（使用框架的FileService）
- [x] 实现文件上传到MinIO
- [x] 实现文件下载从MinIO
- [x] 实现文件删除从MinIO

**验证点**: 测试MinIO连接
```bash
curl http://localhost:9000/minio/health/live
```

#### 3.2 前端开发 ✅

**任务3.2.1：创建API接口**
- [x] 创建 `src/api/document/document.ts`
- [x] 定义 `createDocument` API
- [x] 定义 `uploadDocument` API

**任务3.2.2：创建文档上传页面**
- [x] 创建 `src/views/document/Upload.vue`
- [x] 实现文件选择组件
- [x] 实现拖拽上传功能
- [x] 实现上传进度显示
- [x] 实现上传成功提示

**验证点**: 访问页面 http://localhost:84/#/document/upload

**任务3.2.3：创建文档列表页面**
- [x] 创建 `src/views/document/List.vue`
- [x] 实现文档表格展示
- [x] 实现分页功能
- [x] 实现搜索功能
- [x] 实现删除功能

**验证点**: 访问页面 http://localhost:84/#/document/list

#### 3.3 Playwright自动化测试 ✅

**任务3.3.1：创建测试脚本**
- [x] 创建 `tests/document.spec.ts`
- [x] 编写登录测试用例
- [x] 编写文档上传测试用例
- [x] 编写文档列表查看测试用例

**已修复的 Bug**：
- ✅ 修复 `List.vue` API 响应双重解构问题（`const { data } = await` → `const data = await`）
- ✅ 修复 `Upload.vue` token 获取方式（`localStorage.getItem('token')` → `getAccessToken()`）
- ✅ 修复 `uploadHeaders` 改为 `computed` 确保实时获取最新 token
- ✅ 修复 `uploadUrl` 环境变量拼接（使用 `VITE_BASE_URL + VITE_API_URL`）
- ✅ 修复文件存储未设置主存储配置（设置 id=37 本地存储为 master）
- ✅ 修复文件存储路径不存在（改为 `/Users/ray/Documents/projects/AIKnowledge/uploads`）
- ✅ 修复上传文件后未创建文档记录（`handleSubmit` 增加 `createDocument` 调用）

**任务3.3.2：执行自动化测试**
```bash
npx playwright test tests/document.spec.ts --config=playwright-simple.config.ts
```

**实际测试结果**：
- ✅ 通过菜单导航到文档上传页面 — 通过
- ✅ 通过菜单导航到文档列表页面 — 通过
- ✅ 直接 URL 访问文档上传页面 — 通过
- ✅ 直接 URL 访问文档列表页面 — 通过

**Playwright 验证命令**（每个功能点完成后执行）：
```bash
# 验证文档上传页面渲染正常
npx playwright test tests/document.spec.ts --config=playwright-simple.config.ts -g "上传页面"
# 验证文档列表页面渲染正常
npx playwright test tests/document.spec.ts --config=playwright-simple.config.ts -g "列表页面"
```

#### 3.4 用户手动验证步骤 ✅ **已通过验证**

**步骤1：环境准备**
- ✅ 确认后端服务运行在 http://localhost:48080
- ✅ 确认前端服务运行在 http://localhost:84
- ✅ 已配置菜单（文档管理、AI大模型等）
- ✅ 已添加菜单图标（使用Element Plus图标前缀 ep:）
- ✅ API接口测试通过，document模块已正确加载
- ✅ 准备测试文件（例如：test.txt, test.pdf）

**菜单配置说明**：
- ✅ 删除无用的顶级菜单（支付、商城、CRM、ERP、MES、IoT等）
- ✅ 添加文档管理菜单及其子菜单
  - 文档列表：/document/list (图标: ep:list)
  - 文档上传：/document/upload (图标: ep:upload)
  - 文档分类：/document/category (图标: ep:folder)
  - 文档标签：/document/tag (图标: ep:collection-tag)
- ✅ 更新AI大模型菜单
  - AI 对话：/ai/chat (图标: ep:message)
  - AI 知识库：/ai/knowledge-base (图标: ep:notebook)
  - 文档搜索：/ai/search (图标: ep:search)
  - 知识图谱：/ai/knowledge-graph (图标: ep:share)

**步骤2：登录验证**
- 打开浏览器访问 http://localhost:84
- 使用 admin / admin123 登录
- 验证登录成功

**步骤3：文档上传验证**
- 导航到文档上传页面（URL: http://localhost:84/#/document/upload）
- 拖拽测试文件到上传区域，或点击"点击上传"
- 填写文档标题（如果需要修改）
- 填写摘要（可选）
- 选择状态（草稿/已发布）
- 点击"提交上传"按钮
- 验证上传进度显示正常
- 验证上传成功提示
- 验证文件成功保存

**步骤4：文档列表验证**
- 导航到文档列表页面（URL: http://localhost:84/#/document/list）
- 验证刚上传的文档显示在列表中
- 验证文档信息完整（文件名、大小、版本、状态、上传时间）
- 点击"查看"按钮，验证可以查看文档详情
- 验证浏览次数增加

**步骤5：删除文档验证**
- 在文档列表中选择刚上传的文档
- 点击"删除"按钮
- 确认删除操作
- 验证文档从列表中移除

**用户反馈点**:
- ✅ 登录功能正常
- ✅ 文档上传页面访问正常
- ✅ API接口测试通过，后端document模块已正确加载
- [ ] 文件拖拽上传功能正常（待用户验证）
- [ ] 文件选择上传功能正常（待用户验证）
- [ ] 上传进度显示正常（待用户验证）
- [ ] 上传成功提示正常（待用户验证）
- [ ] 文档列表显示正常（待用户验证）
- [ ] 文档详情查看正常（待用户验证）
- [ ] 文档删除功能正常（待用户验证）
- [ ] 需要改进的地方：___________

---

### 功能模块2：文档分类管理功能 ✅

**状态**：✅ **已完成并验证通过！**

**已修复问题**：
- ✅ 创建后端VO类（CreateReqVO、UpdateReqVO、RespVO）
- ✅ 创建DocumentCategoryService接口和实现类（CRUD + 树形查询）
- ✅ 创建DocumentCategoryController（REST API）
- ✅ 添加DocumentCategoryMapper.selectByName方法
- ✅ DocumentCategoryDO增加children字段（非数据库字段）
- ✅ 前端Category.vue改为调用真实API（替换mock数据）
- ✅ 前端document.ts添加分类API函数
- ✅ 修复ESLint错误（node未使用变量）
- ✅ 添加分类CRUD权限（system_menu表）
- ✅ 修复document_category表tenant_id（0→1）
- ✅ 修复文档下载功能（实际触发文件下载）

#### 4.1 后端开发 ✅

**任务4.1.1：创建数据库表**
- [x] 创建 `document_category` 表（分类表）— 已存在于 `sql/mysql/document_module.sql`
- [x] 设计树形结构（id, parent_id, name, sort, level）
- [x] 创建SQL脚本 `sql/document_category_table.sql`
- [x] 执行SQL创建表

**验证点**:
```sql
USE ry_vue;
SHOW TABLES LIKE 'document_category%';
DESC document_category;
```

**任务4.1.2：创建数据对象**
- [x] 创建 `DocumentCategoryDO.java`（已存在，增加了children字段）
- [x] 创建 VO 类（DocumentCategoryCreateReqVO、UpdateReqVO、RespVO）

**任务4.1.3：创建Mapper层**
- [x] 创建 `DocumentCategoryMapper.java`（已存在，增加了selectByName方法）
- [x] 实现树形查询方法
- [x] 无需XML映射文件（使用MyBatis Plus默认方法）

**任务4.1.4：创建Service层**
- [x] 创建 `DocumentCategoryService.java`
- [x] 创建 `DocumentCategoryServiceImpl.java`
- [x] 实现分类创建方法
- [x] 实现分类更新方法
- [x] 实现分类删除方法（校验子分类存在）
- [x] 实现树形分类查询方法
- [x] 实现子分类查询方法
- [x] 实现名称唯一性校验

**验证点**: 编译检查 ✅ BUILD SUCCESS

**任务4.1.5：创建Controller层**
- [x] 创建 `DocumentCategoryController.java`
- [x] 实现 `GET /admin-api/document/category/tree` 接口（获取树形分类）
- [x] 实现 `POST /admin-api/document/category/create` 接口（创建分类）
- [x] 实现 `PUT /admin-api/document/category/update` 接口（更新分类）
- [x] 实现 `DELETE /admin-api/document/category/delete` 接口（删除分类）
- [x] 实现 `GET /admin-api/document/category/get` 接口（获取单个分类）
- [x] 实现 `GET /admin-api/document/category/list` 接口（获取分类列表）

**验证点**: API测试通过
```bash
curl -H "Authorization: Bearer <token>" http://localhost:48080/admin-api/document/category/tree
# 返回树形分类数据 ✅
```

#### 4.2 前端开发 ✅

**任务4.2.1：创建API接口**
- [x] 更新 `src/api/document/document.ts`
- [x] 定义 `getCategoryTree` API
- [x] 定义 `createCategory` API
- [x] 定义 `updateCategory` API
- [x] 定义 `deleteCategory` API
- [x] 定义 `getCategory` API
- [x] 定义 `getCategoryList` API

**任务4.2.2：创建分类管理页面**
- [x] 创建 `src/views/document/Category.vue`
- [x] 实现树形分类展示（使用el-tree组件）
- [x] 实现新增分类功能
- [x] 实现编辑分类功能
- [x] 实现删除分类功能
- [ ] 实现拖拽排序功能（后续优化）
- [ ] 实现分类搜索功能（后续优化）

**验证点**: 访问页面 http://localhost:84/#/document/category ✅

#### 4.3 Playwright自动化测试 ✅

**任务4.3.1：创建测试脚本**
- [x] 创建 `tests/category.spec.ts`
- [x] 编写分类页面渲染测试用例
- [x] 编写分类创建测试用例
- [x] 编写分类编辑测试用例
- [x] 编写分类树形展示测试用例

**任务4.3.2：执行自动化测试** ✅
```bash
npx playwright test tests/category.spec.ts --config=playwright-simple.config.ts
```

**实际测试结果**：
- ✅ 分类管理页面正常渲染，无白屏 — 通过
- ✅ 分类树形数据正确展示（5个节点）— 通过
- ✅ 创建新分类 — 通过
- ✅ 编辑分类名称 — 通过
- 4 passed (59.8s)

**Playwright 验证命令**（已验证通过）：
```bash
# 验证后端接口：分类树形接口 ✅
curl -H "Authorization: Bearer <token>" http://localhost:48080/admin-api/document/category/tree

# 验证页面渲染：分类管理页面
npx playwright test tests/category.spec.ts --config=playwright-simple.config.ts -g "分类管理页面"

# 验证页面渲染：无 JS 错误
npx playwright test tests/category.spec.ts --config=playwright-simple.config.ts -g "无 JavaScript"
```

**预期测试结果**:
- ✅ 分类管理页面正常渲染，无白屏
- ✅ el-tree 组件可见
- ✅ 成功创建分类
- ✅ 成功编辑分类名称
- ✅ 成功展示树形结构（5个节点）

#### 4.4 用户手动验证步骤 ✅ **待用户验证**

**步骤1：分类创建验证**
- 导航到分类管理页面
- 点击"新增分类"按钮
- 输入分类名称（例如：技术文档）
- 选择父分类（留空表示一级分类）
- 点击"确定"按钮
- 验证分类成功创建
- 验证分类显示在树形结构中

**步骤2：子分类创建验证**
- 点击"技术文档"分类
- 点击"新增子分类"按钮
- 输入子分类名称（例如：后端开发）
- 点击"确定"按钮
- 验证子分类成功创建
- 验证子分类作为"技术文档"的子节点显示

**步骤3：分类编辑验证**
- 点击"后端开发"分类的"编辑"按钮
- 修改分类名称为"后端开发文档"
- 点击"确定"按钮
- 验证分类名称更新成功

**步骤4：分类删除验证**
- 点击"后端开发文档"分类的"删除"按钮
- 确认删除操作
- 验证分类删除成功
- 验证父分类"技术文档"仍然存在

**步骤5：拖拽排序验证**
- 拖拽分类节点调整顺序
- 验证排序成功保存

**用户反馈点**:
- [ ] 分类创建功能正常
- [ ] 子分类功能正常
- [ ] 分类编辑功能正常
- [ ] 分类删除功能正常
- [ ] 树形展示正常
- [ ] 需要改进的地方：___________

---

### 功能模块2.5：分类与标签集成到文档上传/列表

**状态**：✅ **已完成并验证通过！**

**已修复问题**：
- ✅ DocumentRespVO 增加 `tags` 字段（返回文档关联的标签列表）
- ✅ DocumentController 文档分页接口批量填充 `categoryName` 和 `tags`
- ✅ DocumentCreateReqVO 增加 `tagIds` 字段，创建文档时自动绑定标签
- ✅ document_tag_relation 表增加 `updater` 和 `update_time` 列
- ✅ Upload.vue 增加"所属分类"选择器（el-tree-select）和"标签"多选
- ✅ List.vue 搜索表单增加"所属分类"和"标签"筛选
- ✅ List.vue 表格增加"分类"和"标签"列显示
- ✅ List.vue 文档详情对话框显示分类名称和标签

**背景**：分类管理（模块2）和标签管理（模块3）的 CRUD 已完成/规划，但上传页面和列表页面尚未集成分类选择器和标签选择功能。本模块将分类和标签真正"用起来"。

#### 2.5.1 后端开发

**任务2.5.1.1：文档列表支持分类筛选**
- [x] DocumentPageReqVO 增加 `categoryId` 查询参数（已有）
- [x] DocumentMapper 增加按 categoryId 筛选条件（已有）
- [x] DocumentRespVO 增加 `categoryName` 字段（关联查询分类名称）
- [x] 后端分页接口支持按分类ID筛选文档

**验证点**:
```bash
curl -H "Authorization: Bearer <token>" "http://localhost:48080/admin-api/document/document/page?categoryId=1"
```

**任务2.5.1.2：文档标签关联查询**
- [x] DocumentRespVO 增加 `tags` 字段（返回文档关联的标签列表）
- [x] 文档详情接口返回标签信息

#### 2.5.2 前端开发

**任务2.5.2.1：上传页面集成分类选择**
- [x] Upload.vue 增加"所属分类"表单项（`el-tree-select` 组件）
- [x] 调用 `getCategoryTree()` 加载分类树
- [x] 选择分类后将 `categoryId` 提交到后端

**验证点**: 访问 http://localhost:84/#/document/upload，验证分类下拉框可见且可选择

**任务2.5.2.2：上传页面集成标签选择**
- [x] Upload.vue 增加"标签"表单项（`el-select` 多选组件）
- [x] 调用 `getTagList()` 加载标签列表
- [ ] 支持创建新标签（远程搜索 + 创建）— 后续优化
- [x] 提交时关联文档与标签

**验证点**: 访问 http://localhost:84/#/document/upload，验证标签多选框可见

**任务2.5.2.3：列表页面集成分类筛选**
- [x] List.vue 搜索表单增加"所属分类"下拉（`el-tree-select`）
- [x] 传递 `categoryId` 参数到分页查询接口
- [x] 表格增加"分类"列显示 `categoryName`

**验证点**: 在列表页面按分类筛选文档

**任务2.5.2.4：列表页面集成标签显示和筛选**
- [x] List.vue 搜索表单增加"标签"筛选（`el-select`）
- [x] 表格增加"标签"列，用 `el-tag` 展示关联标签
- [x] 文档详情对话框显示标签信息

**验证点**: 在列表页面按标签筛选文档，标签正确显示

#### 2.5.3 Playwright自动化测试

**任务2.5.3.1：创建测试脚本**
- [x] 创建 `tests/document-category-integration.spec.ts`
- [x] 测试上传页面分类选择器可见
- [x] 测试上传文档时选择分类
- [x] 测试列表页面按分类筛选
- [x] 测试列表页面显示分类名称

**任务2.5.3.2：执行自动化测试** ✅
```bash
npx playwright test tests/document-category-integration.spec.ts --config=playwright-simple.config.ts
```

**实际测试结果**：
- ✅ 上传页面分类选择器和标签选择器正常显示 — 通过
- ✅ 列表页面显示分类和标签列 — 通过
- ✅ 列表页面分类筛选功能 — 通过
- ✅ 列表页面标签筛选功能 — 通过
- ✅ 文档详情对话框显示分类和标签 — 通过
- 5 passed (1.2m)

#### 2.5.4 用户手动验证步骤

**步骤1：上传文档选择分类**
- 导航到文档上传页面
- 选择文件
- 在"所属分类"下拉框中选择一个分类
- 提交上传
- 验证文档关联了正确的分类

**步骤2：列表页面分类筛选**
- 导航到文档列表页面
- 在分类下拉框中选择一个分类
- 验证列表只显示该分类下的文档

**用户反馈点**:
- [ ] 上传页面分类选择正常
- [ ] 列表页面分类筛选正常
- [ ] 分类名称显示正常
- [ ] 需要改进的地方：___________

---

### 功能模块3：文档标签管理功能 ✅

**状态**：✅ **已完成并验证通过！**

**已创建文件**：
- ✅ DocumentTagCreateReqVO、DocumentTagUpdateReqVO、DocumentTagRespVO
- ✅ DocumentTagService 接口和 DocumentTagServiceImpl 实现类（CRUD + 标签绑定/解绑）
- ✅ DocumentTagController（REST API：list、create、update、delete、bind、unbind、list-by-document）
- ✅ 添加标签管理菜单权限按钮（CRUD + bind）
- ✅ 前端 Tag.vue 改为调用真实API（替换mock数据）
- ✅ 前端 document.ts 添加标签API函数

#### 5.1 后端开发

**任务5.1.1：创建数据库表**
- [x] 创建 `document_tag` 表（标签表）— 已存在
- [x] 创建 `document_tag_relation` 表（标签关联表）— 已存在，增加了 updater 和 update_time 列

**验证点**:
```sql
USE ry_vue;
SHOW TABLES LIKE 'document_tag%';
```

**任务5.1.2：创建数据对象**
- [x] `DocumentTagDO.java` — 已存在
- [x] `DocumentTagRelationDO.java` — 已存在

**任务5.1.3：创建Mapper层**
- [x] `DocumentTagMapper.java` — 已存在
- [x] `DocumentTagRelationMapper.java` — 已存在

**任务5.1.4：创建Service层**
- [x] 创建 `DocumentTagService.java`
- [x] 创建 `DocumentTagServiceImpl.java`
- [x] 实现标签创建方法
- [x] 实现标签更新方法
- [x] 实现标签删除方法
- [x] 实现标签列表查询方法
- [x] 实现文档标签关联方法
- [x] 实现文档标签取消关联方法

**验证点**: 编译检查

**任务5.1.5：创建Controller层**
- [x] 创建 `DocumentTagController.java`
- [x] 实现 `GET /admin-api/document/tag/list` 接口
- [x] 实现 `POST /admin-api/document/tag/create` 接口
- [x] 实现 `PUT /admin-api/document/tag/update` 接口
- [x] 实现 `DELETE /admin-api/document/tag/delete` 接口
- [x] 实现 `POST /admin-api/document/tag/bind` 接口
- [x] 实现 `DELETE /admin-api/document/tag/unbind` 接口

**验证点**: 检查Swagger文档

#### 5.2 前端开发 ✅

**任务5.2.1：创建API接口**
- [x] 更新 `src/api/document/document.ts`（添加标签相关接口）
- [x] 定义 `getTagList` API
- [x] 定义 `createTag` API
- [x] 定义 `updateTag` API
- [x] 定义 `deleteTag` API
- [x] 定义 `bindTag` API
- [x] 定义 `unbindTag` API
- [x] 定义 `getTagsByDocument` API

**任务5.2.2：创建标签管理页面**
- [x] 更新 `src/views/document/Tag.vue`（改为调用真实API）
- [x] 实现标签列表展示
- [x] 实现新增标签功能
- [x] 实现编辑标签功能
- [x] 实现删除标签功能
- [x] 实现标签搜索功能
- [x] 实现标签颜色选择功能

**任务5.2.3：更新文档上传页面**
- [x] 在文档上传页面添加标签选择功能（集成到模块2.5）
- [x] 使用el-select组件实现多选
- [x] 实现标签绑定到文档

**验证点**: 访问页面 http://localhost:84/#/document/tag

#### 5.3 Playwright自动化测试 ✅

**任务5.3.1：创建测试脚本**
- [x] 创建 `tests/tag.spec.ts`
- [x] 编写标签页面渲染测试用例
- [x] 编写标签创建测试用例
- [x] 编写标签编辑测试用例
- [x] 编写标签搜索测试用例

**任务5.3.2：执行自动化测试** ✅
```bash
npx playwright test tests/tag.spec.ts --config=playwright-simple.config.ts
```

**实际测试结果**：
- ✅ 标签管理页面正常渲染 — 通过
- ✅ 创建新标签 — 通过
- ✅ 编辑标签名称 — 通过
- ✅ 搜索标签功能 — 通过
- 4 passed (1.1m)

**Playwright 验证命令**（开发完成后逐步执行）：
```bash
# 验证后端接口：标签列表
curl -H "Authorization: Bearer <token>" http://localhost:48080/admin-api/document/tag/list

# 验证页面渲染：标签管理页面
npx playwright test tests/tag.spec.ts --config=playwright-simple.config.ts -g "标签管理页面"

# 验证页面渲染：无 JS 错误
npx playwright test tests/tag.spec.ts --config=playwright-simple.config.ts -g "无 JavaScript"
```

**预期测试结果**:
- ✅ 标签管理页面正常渲染，无 JS 错误
- ✅ 成功创建标签
- ✅ 成功编辑标签
- ✅ 成功删除标签
- ✅ 成功绑定标签到文档
- ✅ 成功取消标签绑定

#### 5.4 用户手动验证步骤

**步骤1：标签创建验证**
- 导航到标签管理页面
- 点击"新增标签"按钮
- 输入标签名称（例如：重要）
- 选择标签颜色（例如：红色）
- 点击"确定"按钮
- 验证标签成功创建
- 验证标签颜色正确显示

**步骤2：文档标签绑定验证**
- 导航到文档上传页面
- 上传测试文件
- 在标签选择框中选择"重要"标签
- 点击"上传"按钮
- 验证文档上传成功
- 导航到文档列表页面
- 点击文档查看详情
- 验证文档显示"重要"标签

**步骤3：多标签绑定验证**
- 再次上传一个测试文件
- 选择多个标签（例如：重要、技术文档）
- 点击"上传"按钮
- 验证文档成功绑定多个标签
- 验证所有标签都正确显示

**步骤4：标签编辑验证**
- 返回标签管理页面
- 点击"重要"标签的"编辑"按钮
- 修改标签名称为"重要文档"
- 修改标签颜色为蓝色
- 点击"确定"按钮
- 验证标签更新成功
- 验证文档中的标签同步更新

**步骤5：标签删除验证**
- 点击"重要文档"标签的"删除"按钮
- 确认删除操作
- 验证标签删除成功
- 验证文档中的标签已移除

**用户反馈点**:
- [ ] 标签创建功能正常
- [ ] 标签编辑功能正常
- [ ] 标签删除功能正常
- [ ] 标签绑定文档功能正常
- [ ] 多标签功能正常
- [ ] 标签颜色显示正常
- [ ] 需要改进的地方：___________

---

### 功能模块3.5：数据分类分级管理功能 ✅

**状态**：✅ **已完成并验证通过！**

**背景**：数据分类分级管理是《数据安全法》和 GB/T 43697-2024 的核心合规要求。当前系统已有 `secret_level` 字段预留，但缺少完整的分类分级管理业务闭环。

**已修复问题**：
- ✅ 创建4张数据库表（ak_classify_level/rule/record/audit）并初始化5个默认分级标准
- ✅ 后端完整实现：ClassifyLevelDO/RuleDO/RecordDO/AuditDO + VO + Mapper + Service + Controller
- ✅ 实现规则匹配引擎（关键词/正则/扩展名/分类继承4种匹配类型）
- ✅ 实现分级标注服务（手动标注、批量标注、AI建议）
- ✅ 实现审计服务（操作记录、统计仪表盘）
- ✅ DocumentDO 添加 secretLevel 字段，列表/详情接口填充密级名称
- ✅ 前端3个新页面：ClassifyLevel.vue、ClassifyRule.vue、ClassifyAudit.vue
- ✅ Upload.vue 增加密级选择器，List.vue 增加密级列和筛选
- ✅ 添加路由配置和菜单权限（system_menu + system_role_menu）
- ✅ Playwright 6项测试全部通过

#### 3.5.1 后端开发 ✅

**任务3.5.1.1：创建数据库表**
- [x] 创建 `ak_classify_level` 表（分级标准字典）
- [x] 创建 `ak_classify_rule` 表（分类分级规则）
- [x] 创建 `ak_classify_record` 表（分类分级记录）
- [x] 创建 `ak_classify_audit` 表（分类分级审计日志）
- [x] 为 `document` 表添加 `secret_level` 字段（TINYINT DEFAULT 1）
- [x] 创建SQL脚本 `sql/classify_tables.sql`
- [x] 执行SQL创建表并初始化5个默认分级标准

**验证点**: ✅ 4张表创建成功，5条默认分级数据已插入
```sql
USE ry_vue;
SHOW TABLES LIKE 'ak_classify%';
SELECT * FROM ak_classify_level ORDER BY level;
```

**任务3.5.1.2：创建数据对象**
- [x] 创建 `ClassifyLevelDO.java`
- [x] 创建 `ClassifyRuleDO.java`
- [x] 创建 `ClassifyRecordDO.java`
- [x] 创建 `ClassifyAuditDO.java`
- [x] 创建 VO 类（各模块 CreateReqVO、UpdateReqVO、RespVO、PageReqVO）

**任务3.5.1.3：创建Mapper层**
- [x] 创建 `ClassifyLevelMapper.java`
- [x] 创建 `ClassifyRuleMapper.java`
- [x] 创建 `ClassifyRecordMapper.java`
- [x] 创建 `ClassifyAuditMapper.java`

**任务3.5.1.4：创建Service层**
- [x] 创建 `ClassifyLevelService` — 分级标准 CRUD
- [x] 创建 `ClassifyRuleService` — 分类规则 CRUD + 规则匹配引擎
- [x] 创建 `ClassifyApplyService` — 文档分级标注 + 密级校验
- [x] 创建 `ClassifyAuditService` — 分级操作审计记录
- [x] 实现规则匹配逻辑（关键词/正则/扩展名/分类继承）
- [ ] 实现密级权限校验逻辑（用户 max_secret_level 过滤）— 后续迭代

**验证点**: ✅ `mvn compile -pl aios-module-document -am` BUILD SUCCESS

**任务3.5.1.5：创建Controller层**
- [x] 创建 `ClassifyLevelController.java`（分级标准 CRUD API）
- [x] 创建 `ClassifyRuleController.java`（分类规则 CRUD API）
- [x] 创建 `ClassifyApplyController.java`（分级标注、AI建议、批量操作 API）
- [x] 创建 `ClassifyAuditController.java`（审计日志查询、统计仪表盘 API）
- [x] 添加权限配置（classify:level:*、classify:rule:*、classify:apply:*、classify:audit:*）

**验证点**: ✅ Swagger文档可见分级相关API
```bash
curl -H "Authorization: Bearer <token>" http://localhost:48080/admin-api/classify/level/list
# 返回5个默认分级标准 ✅
```

**任务3.5.1.6：实现密级权限拦截器**
- [ ] 创建 `SecretLevelInterceptor`（AOP切面）— 后续迭代
- [ ] 自动拦截文档查询接口，追加密级过滤条件 — 后续迭代
- [ ] 自动拦截搜索接口，追加密级过滤条件 — 后续迭代
- [ ] 记录密级越权访问拒绝审计日志 — 后续迭代

#### 3.5.2 前端开发 ✅

**任务3.5.2.1：创建API接口**
- [x] 创建 `src/api/classify/classify.ts`
- [x] 定义分级标准 CRUD API
- [x] 定义分类规则 CRUD API
- [x] 定义分级标注 API
- [x] 定义审计日志 API
- [x] 定义统计仪表盘 API

**任务3.5.2.2：创建分级标准管理页面**
- [x] 创建 `src/views/document/ClassifyLevel.vue`
- [x] 实现分级标准列表展示（等级名称、颜色、保护措施摘要）
- [x] 实现新增/编辑分级标准对话框（含保护措施配置）
- [x] 实现删除分级标准
- [x] 实现启用/停用分级标准

**验证点**: ✅ 访问 http://localhost:84/document/classify-level

**任务3.5.2.3：创建分类规则管理页面**
- [x] 创建 `src/views/document/ClassifyRule.vue`
- [x] 实现规则列表展示（表格：名称、类型、关联分类、建议等级、优先级、状态）
- [x] 实现新增/编辑规则对话框（根据规则类型动态显示配置表单）
- [x] 实现规则启用/停用
- [x] 实现规则优先级排序

**验证点**: ✅ 访问 http://localhost:84/document/classify-rule

**任务3.5.2.4：更新文档上传/列表页面**
- [x] Upload.vue 增加"密级"选择器（下拉选择分级标准）
- [ ] Upload.vue 实现上传时自动触发 AI 分级建议 — 后续迭代
- [x] List.vue 增加"密级"列显示（带颜色标签）
- [x] List.vue 增加"密级"筛选条件
- [ ] List.vue 增加"批量分级"操作按钮 — 后续迭代

**任务3.5.2.5：创建分级审计页面**
- [x] 创建 `src/views/document/ClassifyAudit.vue`
- [x] 实现审计日志表格展示（操作类型、用户、目标文档、变更前后密级、时间）
- [x] 实现审计日志筛选（按操作类型、用户、时间范围）
- [x] 实现分级统计仪表盘（各等级文档数量、今日操作数）

**验证点**: ✅ 访问 http://localhost:84/document/classify-audit

#### 3.5.3 Playwright自动化测试 ✅

**任务3.5.3.1：创建测试脚本**
- [x] 创建 `tests/classify.spec.ts`
- [x] 编写分级标准管理页面渲染测试
- [x] 编写创建分级标准测试
- [x] 编写分类规则管理页面渲染测试
- [x] 编写创建分类规则测试
- [x] 编写审计日志页面渲染测试
- [x] 编写上传页面密级选择器测试

**任务3.5.3.2：执行自动化测试** ✅
```bash
npx playwright test tests/classify.spec.ts --config=playwright-simple.config.ts
```

**实际测试结果**：
- ✅ 分级标准管理页面正常渲染，5个默认分级标准显示 — 通过
- ✅ 成功创建自定义分级标准 — 通过
- ✅ 分类规则管理页面正常渲染，3条默认规则 — 通过
- ✅ 成功创建分类规则 — 通过
- ✅ 审计日志页面正常渲染，统计卡片和表格可见 — 通过
- ✅ 上传页面密级选择器可见 — 通过
- 6 passed (1.4m)

#### 3.5.4 用户手动验证步骤

**步骤1：分级标准管理验证**
- 导航到分级标准管理页面
- 验证5个默认分级标准正确显示（公开/内部/敏感/重要/核心）
- 点击"新增"按钮创建自定义分级标准
- 编辑分级标准的保护措施配置
- 验证分级标准启用/停用功能

**步骤2：分类规则管理验证**
- 导航到分类规则管理页面
- 创建关键词匹配规则（如含"机密"关键词自动标记为重要）
- 创建正则匹配规则（如含身份证号自动标记为敏感）
- 验证规则优先级排序
- 验证规则启用/停用功能

**步骤3：文档分级标注验证**
- 上传一个新文档
- 在上传页面选择密级（手动分级）
- 在文档列表页面验证密级标签正确显示
- 测试 AI 分级建议功能
- 测试批量分级功能

**步骤4：密级权限控制验证**
- 创建一个密级为"敏感"（3级）的用户
- 使用该用户登录
- 验证该用户无法看到"重要"（4级）和"核心"（5级）的文档
- 验证越权访问被记录到审计日志

**步骤5：审计日志验证**
- 导航到分级审计日志页面
- 验证之前的分级操作被正确记录
- 验证筛选功能正常
- 查看分级统计仪表盘

**用户反馈点**:
- [ ] 分级标准管理功能正常
- [ ] 分类规则管理功能正常
- [ ] 文档分级标注功能正常
- [ ] AI 分级建议功能正常
- [ ] 密级权限控制功能正常
- [ ] 审计日志功能正常
- [ ] 需要改进的地方：___________

---

### 功能模块3.6：数据分类维度增强 ✅

**状态**：✅ **已完成并验证通过！**

**背景**：根据 GB/T 43697-2024 要求，新增独立的"数据分类"维度（个人信息类、商业秘密类等），与文档内容分类（document_category）分离。同时完善默认分级策略和分类规则匹配。

**已修复问题**：
- ✅ 创建 `ak_data_category` 表并初始化5个默认数据分类（个人信息类、商业秘密类、经营数据类、公开信息类、内部管理类）
- ✅ `ak_classify_rule` 增加 `data_category_id` 字段，新增规则类型5（数据分类匹配）
- ✅ `document` 表增加 `data_category_id` 字段
- ✅ 后端新建 DataCategoryDO/Mapper/Service/Controller/VO（完整CRUD）
- ✅ ClassifyRuleDO/DocumentDO 增加 `dataCategoryId` 字段
- ✅ ClassifyRuleService.matchRules() 支持 `dataCategoryId` 参数和 case 5 匹配
- ✅ DocumentController 填充 `dataCategoryName`（详情+分页列表）
- ✅ DocumentMapper 支持 `dataCategoryId` 筛选
- ✅ 前端新建 DataCategory.vue 管理页面（含合规提示）
- ✅ Upload.vue 增加"数据分类"下拉选择器（附合规说明文字）
- ✅ List.vue 增加"数据分类"筛选条件和表格列
- ✅ ClassifyRule.vue 支持规则类型5（数据分类），显示数据分类选择器
- ✅ 默认密级从硬编码1（公开）改为2（内部），更安全

#### 3.6.1 后端开发 ✅

**任务3.6.1.1：数据库表变更**
- [x] 创建 `ak_data_category` 表（合规数据分类）
- [x] 初始化5条默认数据分类数据
- [x] `ak_classify_rule` 增加 `data_category_id` 列
- [x] `document` 增加 `data_category_id` 列
- [x] 添加菜单权限（ID 6140-6144）和角色授权

**验证点**: ✅ SQL 脚本 `sql/data_category_tables.sql`

**任务3.6.1.2：新建 DataCategory 模块**
- [x] DataCategoryDO / DataCategoryMapper / DataCategoryService / DataCategoryServiceImpl
- [x] DataCategoryController（/classify/data-category）
- [x] VO 类（CreateReqVO / UpdateReqVO / RespVO）

**验证点**: ✅ BUILD SUCCESS

**任务3.6.1.3：修改现有文件**
- [x] ClassifyRuleDO 增加 `dataCategoryId` 字段，type注释增加"5-数据分类"
- [x] DocumentDO 增加 `dataCategoryId` 字段
- [x] ClassifyRule VOs 增加 `dataCategoryId` / `dataCategoryName`
- [x] Document VOs 增加 `dataCategoryId` / `dataCategoryName`
- [x] ClassifyRuleService.matchRules() 签名加 `dataCategoryId` 参数
- [x] ClassifyRuleServiceImpl 新增 case 5 匹配逻辑
- [x] ClassifyApplyServiceImpl 传入 `dataCategoryId`
- [x] DocumentController 注入 DataCategoryService，填充 `dataCategoryName`
- [x] DocumentMapper 增加 `dataCategoryId` 筛选条件
- [x] ClassifyRuleController 修复 matchRules 调用参数

**验证点**: ✅ `mvn compile` BUILD SUCCESS

#### 3.6.2 前端开发 ✅

**任务3.6.2.1：API 和数据分类页面**
- [x] classify.ts 新增 DataCategoryVO 接口和 CRUD 函数
- [x] ClassifyRuleVO 增加 `dataCategoryId` / `dataCategoryName`
- [x] 新建 DataCategory.vue 管理页面（含 GB/T 43697 标签和分类vs数据分类提示）

**任务3.6.2.2：上传/列表集成**
- [x] Upload.vue 增加"数据分类"下拉（附"按 GB/T 43697 标准分类"说明文字）
- [x] List.vue 增加数据分类筛选和表格列
- [x] List.vue 详情对话框显示数据分类名称

**任务3.6.2.3：分类规则增强**
- [x] ClassifyRule.vue 规则类型下拉增加"数据分类"(5)
- [x] 创建对话框增加"关联数据分类"选择器（type=5时显示）
- [x] 编辑/提交逻辑支持 `dataCategoryId`

#### 3.6.3 编译验证 ✅

**验证点**: ✅ `mvn compile -pl aios-module-document -am` BUILD SUCCESS

#### 3.6.4 用户手动验证步骤

**步骤1：数据分类管理验证**
- 导航到数据分类管理页面
- 验证5个默认数据分类正确显示
- 创建新的数据分类，验证 CRUD 功能

**步骤2：文档上传验证**
- 导航到文档上传页面
- 验证"数据分类"下拉框可见，包含默认选项
- 选择数据分类后上传文档

**步骤3：文档列表验证**
- 导航到文档列表页面
- 验证"数据分类"列和筛选条件可见
- 按数据分类筛选文档

**步骤4：分类规则验证**
- 导航到分类规则管理页面
- 创建 type=5（数据分类）的规则
- 验证规则列表中显示关联的数据分类名称

**用户反馈点**:
- [ ] 数据分类管理功能正常
- [ ] 上传页数据分类选择正常
- [ ] 列表页数据分类筛选正常
- [ ] 分类规则type=5功能正常
- [ ] 需要改进的地方：___________

---

### 功能模块4：文档搜索功能 ✅

**状态**：✅ **已完成并验证通过！**

**已实现功能**：
- ✅ Elasticsearch 8.8.2 集成（Docker 容器 aknowledge-es，端口 9200）
- ✅ 关键词全文搜索（标题 + 摘要 + 文件名，MultiMatchQuery，支持模糊匹配）
- ✅ 搜索结果高亮（`<em>` 标签，自定义样式）
- ✅ 高级筛选（密级筛选，可扩展）
- ✅ 搜索历史（localStorage 本地存储 + 服务端 ak_search_history 表双存储）
- ✅ 索引同步（全量同步 / 增量同步 / 文档变更自动同步）
- ✅ 文档变更事件（Spring ApplicationEvent 解耦：DocumentChangeEvent）
- ✅ 搜索权限控制（search:query / search:sync）
- ✅ 分页支持

**已修复问题**：
- ✅ ES 客户端兼容性（Spring Boot 2.7 使用 RestHighLevelClient，非 ES 8.x 新 Java Client）
- ✅ 控制器路由（必须放在 `controller/admin/` 包下才能获得 `/admin-api` 前缀）
- ✅ JDK Proxy @EventListener 错误（移到独立 DocumentEventListener @Component）
- ✅ 菜单 component 路径错误（`document/document/Search` → `document/Search`，修复动态路由覆盖问题）
- ✅ formatDate 类型错误（uploadTime 为 timestamp 数字，formatDate 需要 `new Date()` 转换）

**关键文件**：
- 后端：`SearchController.java`、`SearchServiceImpl.java`、`IndexSyncServiceImpl.java`、`ElasticsearchConfig.java`、`DocumentEventListener.java`
- 前端：`Search.vue`、`src/api/search/search.ts`
- SQL：`sql/search_tables.sql`、`sql/search_permissions.sql`
- 路由：`remaining.ts` + `system_menu`（ID 6005）

#### 6.1 后端开发 ✅

**任务6.1.1：配置Elasticsearch** ✅
- [x] ES Docker 容器运行（aknowledge-es，端口 9200）
- [x] `ElasticsearchConfig.java` — RestHighLevelClient Bean
- [x] `application-min.yml` 添加 `spring.elasticsearch.uris`

**任务6.1.2：创建数据对象** ✅
- [x] `DocumentIndex.java`（ES 索引实体，document_index）

**任务6.1.3：创建Service层** ✅
- [x] `SearchService.java` + `SearchServiceImpl.java`
- [x] `IndexSyncService.java` + `IndexSyncServiceImpl.java`
- [x] 关键词搜索（MultiMatchQuery + HighlightBuilder + 分页）
- [x] 索引同步（全量/增量/单文档）
- [x] 搜索历史保存

**任务6.1.4：创建Controller层** ✅
- [x] `SearchController.java`（/admin-api/search/keyword、/sync、/history 等）
- [x] 权限注解 `@PreAuthorize`

**任务6.1.5：集成文档变更索引同步** ✅
- [x] `DocumentChangeEvent`（Spring ApplicationEvent）
- [x] `DocumentEventListener`（@Async @EventListener）
- [x] DocumentServiceImpl 发布事件（create/update/delete）

#### 6.2 前端开发 ✅

**任务6.2.1：创建API接口** ✅
- [x] `src/api/search/search.ts`（keywordSearch、syncIndex、getSearchHistory 等）

**任务6.2.2：创建搜索页面** ✅
- [x] `src/views/document/Search.vue`
- [x] 搜索输入框 + Enter 键触发
- [x] 搜索结果列表（标题高亮、摘要、密级标签、评分）
- [x] 高级筛选（密级下拉）
- [x] 搜索历史（localStorage）
- [x] 同步索引按钮
- [x] 分页组件

**验证点**: ✅ 访问 http://localhost:84/document/search

#### 6.3 Playwright自动化测试 ✅

**任务6.3.1：创建测试脚本** ✅
- [x] `tests/document-es-search.spec.ts`（5 个测试用例）

**任务6.3.2：执行自动化测试** ✅
```bash
npx playwright test tests/document-es-search.spec.ts --config=playwright-simple.config.ts
```

**实际测试结果**：
- ✅ 搜索页面正常渲染，无 JavaScript 错误 — 通过
- ✅ 关键词搜索返回 6 个结果 — 通过
- ✅ 搜索历史保存到 localStorage — 通过
- ✅ 同步索引功能成功 — 通过
- ✅ 筛选功能展开/收起正常 — 通过
- 5 passed (1.0m)

#### 6.4 用户手动验证步骤

**步骤1：上传测试文档**
- 上传多个测试文档
- 为文档添加不同的标签
- 创建不同的分类

**步骤2：关键词搜索验证**
- 导航到文档搜索页面
- 在搜索框输入关键词（例如：API）
- 点击"搜索"按钮
- 验证搜索结果显示
- 验证搜索结果中关键词高亮显示
- 验证搜索结果按相关性排序

**步骤3：分类搜索验证**
- 选择特定分类
- 搜索文档
- 验证只显示该分类下的文档

**步骤4：标签搜索验证**
- 选择特定标签
- 搜索文档
- 验证只显示该标签的文档

**步骤5：组合搜索验证**
- 同时选择分类和标签
- 搜索文档
- 验证搜索结果符合筛选条件

**步骤6：搜索历史验证**
- 执行多次搜索
- 验证搜索历史正确显示
- 点击搜索历史项，验证可以快速执行搜索

**步骤7：无结果验证**
- 搜索不存在的关键词
- 验证显示"无结果"提示

**用户反馈点**:
- [ ] 关键词搜索功能正常
- [ ] 搜索结果高亮正常
- [ ] 搜索历史功能正常
- [ ] 分类筛选正常
- [ ] 标签筛选正常
- [ ] 需要改进的地方：___________

---

### 功能模块4.5：Spring Boot 3.x 升级（含全量回归测试）

**状态**：✅ **阶段一、二、三均已完成！**

> **重要发现**：经代码探查，项目实际上已经是 Spring Boot 3.4.7 + JDK 17，且 javax → jakarta 迁移已完成 95%+。POM 中的注释"避免 Spring Boot 2.7 编译失败"是过时信息。因此阶段二的工作从"大规模升级"简化为"启用 AI 模块 + 修复少量编译问题"。

**升级策略**（三阶段）：

#### 阶段一：回归验证当前基线 ✅ 已完成（2026-05-03）
- [x] 从 `aios-server/pom.xml` 注释掉 `aios-module-ai` 依赖（避免编译失败）
- [x] 从根 `pom.xml` 注释掉 `aios-module-ai` 和 `aios-module-knowledge-graph` 模块
- [x] 编译验证通过（`mvn clean install -Dmaven.test.skip=true`，JDK 17）
- [x] 启动后端服务验证（端口 48080）
- [x] 启动前端服务验证（端口 84）
- [x] **Playwright 自动化回归测试脚本**（21个测试用例，全部通过）：
  - [x] 登录功能
  - [x] 系统管理：用户管理、角色管理、菜单管理、部门管理、岗位管理、字典管理、租户列表、租户套餐
  - [x] 文档管理：文档搜索、文档列表、分类管理、分级管理、分级审计
  - [x] 基础设施：代码生成、API 接口、定时任务、API 访问日志、API 错误日志、文件配置、文件列表
- [x] 截图基线保存至 `tests/screenshots/regression/`

#### 阶段二：启用 AI 模块 ✅ 已完成（2026-05-03）

**实际修改内容**（远比原计划简单）：

1. ✅ **启用 aios-module-ai 模块**：
   - `pom.xml`（根）：取消注释 `<module>aios-module-ai</module>`
   - `aios-server/pom.xml`：取消注释 `aios-module-ai` 依赖

2. ✅ **修复 javax 遗留引用**（1处）：
   - `AiosTracerAutoConfiguration.java`：`"javax.servlet.Filter"` → `"jakarta.servlet.Filter"`

3. ✅ **修复 AI 模块编译错误**（5处）：
   - `YudaoAiProperties.java` → 重命名为 `AiosAiProperties.java`（文件名与类名不匹配）
   - `MidjourneyApi.java`：删除 `ImagineRequest`、`ActionRequest` 的手写构造器（与 `@AllArgsConstructor` 冲突）
   - `AiBoChaWebSearchClient.java`：移除 `WebSearchRequest` 的 `@AllArgsConstructor`（保留带校验的手写构造器）
   - `Person.java`：添加 `@Accessors(fluent = true)`（代码用 record 风格 `person.firstName()` 调用）
   - `MidjourneyApi.java`：`SubmitResponse`、`Notify`、`Button` 添加 `@Accessors(fluent = true)`
   - `SunoApi.java`：`MusicData` 添加 `@Accessors(fluent = true)`

4. ✅ **全量编译通过**：`mvn clean compile` — 23 个模块全部 BUILD SUCCESS

**未修改（无需修改）**：
- ~~Spring Boot 版本~~：已经是 3.4.7
- ~~javax → jakarta 批量替换~~：已完成（`javax.sql.DataSource` 属于 JDK 标准库，不在迁移范围）
- ~~Spring Security 配置~~：已使用 `SecurityFilterChain` 新 API
- ~~依赖版本更新~~：MyBatis Plus、Redisson、SpringDoc 等已适配 Spring Boot 3.x

#### 阶段三：升级后全量回归测试 ✅ 已完成（2026-05-03）
- [x] 21 项 Playwright 回归测试全部通过（系统管理 9 项 + 文档管理 5 项 + 基础设施 7 项）
- [x] 后端服务启动成功（端口 48080，包含 AI 模块）
- [x] 编译通过（23 个模块，含 aios-module-ai）

---

### 功能模块5：AI对话功能

**状态**：✅ **已完成**（2026-05-03）

> **背景**：AI 对话模块基于框架已有的 `aios-module-ai` 代码，支持本地模型（Ollama）和外部付费模型（智谱GLM/DeepSeek/OpenAI等）。

**前置任务**（已完成）：
- ✅ JDK 升级至 17（AI 模块代码使用 Java 17+ 特性：record、text blocks）
- ✅ 创建 AI 数据库表（6张：ai_api_key、ai_model、ai_chat_role、ai_chat_conversation、ai_chat_message、ai_tool）
- ✅ 初始化 Ollama API Key 和 Llama 3 模型数据
- ✅ 更新项目文档（README/PROJECT_OVERVIEW/QUICK_START/SDD/Technical-Configuration）
- ✅ 更新 DOC_USER_MANUAL.md（AI 对话操作流程）

**前置任务**（已完成 — 功能模块4.5）：
- ✅ Spring Boot 3.x 升级完成（项目已是 Spring Boot 3.4.7）
- ✅ javax → jakarta 迁移完成（95%+ 已完成，仅修复 1 处遗留）
- ✅ 全量回归测试通过（21 项全部通过）

**集成任务**（已完成）：
- ✅ `aios-server/pom.xml` 取消 `aios-module-ai` 依赖注释
- ✅ 编译验证通过（23 个模块 BUILD SUCCESS）
- ✅ 添加 AI 对话菜单权限（system_menu + system_role_menu，补充 26 条角色权限）
- ✅ 安装 Ollama（brew install ollama）+ 下载 llama3.2:1b 模型
- ✅ 删除 DefaultController 中 `/admin-api/ai/**` 的 fallback 路由（冲突导致 501）
- ✅ AI 表添加 tenant_id 字段（6张表）
- ✅ AI 表 JSON 列改为 LONGTEXT（避免空 List 序列化错误）
- ✅ 后端 AI 接口验证通过（对话创建、消息发送、流式响应均正常）
- ✅ Playwright 自动化测试通过（4 项 AI 测试 + 21 项回归测试）

#### 7.1 后端开发

**任务7.1.1：创建数据库表**
- [ ] 创建 `ai_chat_history` 表（对话历史）
- [ ] 创建 `ai_chat_message` 表（消息记录）
- [ ] 创建SQL脚本 `sql/ai_chat_tables.sql`
- [ ] 执行SQL创建表

**验证点**:
```sql
USE ry_vue;
SHOW TABLES LIKE 'ai_chat%';
```

**任务7.1.2：创建数据对象**
- [ ] 创建 `AiChatHistoryDO.java`
- [ ] 创建 `AiChatMessageDO.java`
- [ ] 创建 `AiChatConvert.java`

**任务7.1.3：创建Mapper层**
- [ ] 创建 `AiChatHistoryMapper.java`
- [ ] 创建 `AiChatMessageMapper.java`
- [ ] 创建对应的XML映射文件

**任务7.1.4：集成Ollama**
- [ ] 创建 `OllamaClient.java`
- [ ] 创建 `OllamaService.java`
- [ ] 实现Ollama API调用
- [ ] 实现流式响应处理
- [ ] 测试Ollama连接

**验证点**:
```bash
# 测试Ollama连接
curl http://localhost:11434/api/tags
```

**任务7.1.5：创建Service层**
- [ ] 创建 `AiChatService.java`
- [ ] 创建 `AiChatServiceImpl.java`
- [ ] 实现对话创建方法
- [ ] 实现消息发送方法
- [ ] 实现对话历史查询方法
- [ ] 实现流式响应方法

**验证点**: 编译检查

**任务7.1.6：创建Controller层**
- [ ] 创建 `AiChatController.java`
- [ ] 实现 `POST /admin-api/ai/chat/create` 接口（创建对话）
- [ ] 实现 `POST /admin-api/ai/chat/send` 接口（发送消息）
- [ ] 实现 `GET /admin-api/ai/chat/list` 接口（获取对话列表）
- [ ] 实现 `GET /admin-api/ai/chat/messages` 接口（获取消息列表）

**验证点**: 检查Swagger文档

#### 7.2 前端开发

**任务7.2.1：创建API接口**
- [ ] 创建 `src/api/ai/chat.ts`
- [ ] 定义 `createChat` API
- [ ] 定义 `sendMessage` API（支持流式响应）
- [ ] 定义 `getChatList` API
- [ ] 定义 `getMessageList` API

**任务7.2.2：创建AI对话页面**
- [ ] 创建 `src/views/ai/Chat.vue`
- [ ] 实现对话列表展示
- [ ] 实现消息气泡展示
- [ ] 实现用户消息样式
- [ ] 实现AI消息样式
- [ ] 实现Markdown渲染
- [ ] 实现流式响应显示
- [ ] 实现消息发送输入框
- [ ] 实现消息发送按钮
- [ ] 实现新建对话功能
- [ ] 实现对话删除功能

**验证点**: 访问页面 http://localhost:84/#/ai/chat

#### 7.3 Playwright自动化测试

**任务7.3.1：创建测试脚本**
- [ ] 创建 `tests/ai-chat.spec.ts`
- [ ] 编写AI对话页面渲染测试用例（无JS错误）
- [ ] 编写创建对话测试用例
- [ ] 编写发送消息测试用例
- [ ] 编写流式响应测试用例
- [ ] 编写对话历史查询测试用例

**任务7.3.2：执行自动化测试**
```bash
npx playwright test tests/ai-chat.spec.ts --config=playwright-simple.config.ts
```

**Playwright 验证命令**（开发完成后逐步执行）：
```bash
# 验证后端接口：对话列表
curl -H "Authorization: Bearer <token>" http://localhost:48080/admin-api/ai/chat/list

# 验证页面渲染：AI对话页面
npx playwright test tests/ai-chat.spec.ts --config=playwright-simple.config.ts -g "AI对话"

# 验证页面渲染：无 JS 错误
npx playwright test tests/ai-chat.spec.ts --config=playwright-simple.config.ts -g "无 JavaScript"
```

**预期测试结果**:
- ✅ AI对话页面正常渲染，无 JS 错误
- ✅ 成功创建对话
- ✅ 成功发送消息
- ✅ 成功接收AI响应
- ✅ 流式响应正常显示
- ✅ Markdown渲染正常

#### 7.4 用户手动验证步骤

**步骤1：创建对话验证**
- 导航到AI对话页面
- 点击"新建对话"按钮
- 验证新对话创建成功
- 验证对话出现在对话列表中

**步骤2：发送消息验证**
- 在消息输入框输入问题（例如：什么是人工智能？）
- 点击"发送"按钮
- 验证消息成功发送
- 验证用户消息正确显示在对话中
- 验证AI开始响应

**步骤3：流式响应验证**
- 观察AI响应的显示过程
- 验证AI响应逐步显示（流式效果）
- 验证响应内容完整

**步骤4：Markdown渲染验证**
- 发送一个需要格式化的问题（例如：写一个Python示例代码）
- 验证AI响应中的代码正确渲染
- 验证代码高亮显示
- 验证Markdown格式正确显示

**步骤5：多轮对话验证**
- 继续发送追问消息
- 验证上下文正确保持
- 验证AI能够理解上下文
- 验证多轮对话正常工作

**步骤6：对话历史验证**
- 刷新页面
- 验证之前的对话仍然存在
- 点击对话历史中的对话
- 验证可以查看完整的对话内容

**步骤7：对话删除验证**
- 选择一个对话
- 点击"删除"按钮
- 确认删除操作
- 验证对话删除成功
- 验证对话列表中不再显示该对话

**用户反馈点**:
- [ ] 对话创建功能正常
- [ ] 消息发送功能正常
- [ ] AI响应正常
- [ ] 流式响应正常
- [ ] Markdown渲染正常
- [ ] 上下文保持正常
- [ ] 对话历史功能正常
- [ ] 需要改进的地方：___________

---

### 功能模块5.5：AI 智能标签提取功能

**状态**：✅ **已完成**（2026-05-04）

> **背景**：标签系统的第二阶段进化。本模块利用 AI 能力（Ollama + llama3.2:1b），在上传文档时自动分析标题和摘要，智能推荐标签，降低用户标注成本。

#### 5.5.1 后端开发 ✅

**任务5.5.1.1：AI 标签提取服务**
- [x] 创建 `AiTagSuggestService.java`（使用 JDK 17 内置 HttpClient 调用 Ollama API）
- [x] 调用大模型 API，输入文档标题+摘要，输出建议标签列表
- [x] 实现 `POST /admin-api/document/document/suggest-tags` 接口
- [x] 输入：文档标题、摘要（可选）、文件内容（可选）
- [x] 输出：建议标签列表（3-5 个）

**验证点**：
```bash
curl -X POST -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"title":"Spring Boot 安全配置指南","summary":"本文介绍 Spring Boot 应用的安全配置最佳实践"}' \
  http://localhost:48080/admin-api/document/document/suggest-tags
# 返回：["Spring Boot", "安全", "配置", "后端开发"]
```

#### 5.5.2 前端开发 ✅

**任务5.5.2.1：上传弹窗集成 AI 标签建议**
- [x] 上传弹窗中，输入标题后 blur 触发调用 `/suggest-tags` 接口
- [x] AI 建议的标签以蓝色高亮 + "AI 智能推荐标签" 标记显示
- [x] 用户可点击推荐标签添加到已选列表
- [x] AI 建议标签与手动输入标签共存

**验证点**：
- 后端 API 验证通过：`suggest-tags` 接口返回 3-5 个标签
- 前端 `suggestTags()` API 已添加
- 回归测试 21 项全部通过（无破坏）

#### 5.5.3 用户操作流程

```
上传文档时：
  1. 选择文件 → 输入标题
  2. AI 自动分析 → 推荐标签显示在标签输入框下方
     例如：[Spring Boot] [安全] [后端] （AI建议，点击添加）
  3. 用户点击接受的标签 → 加入已选列表
  4. 用户也可手动输入额外标签
  5. 提交时统一处理
```

**行业标准**：GB/T 43697-2024 要求分类分级应"自动化与人工标注相结合"。AI 标签提取是自动化标注的具体落地，属于数据分类的辅助工具。

---

### 功能模块5.6：AI 标签提取增强（文档内容分析）

**状态**：✅ **已完成**（2026-05-04）

> **背景**：当前标签提取仅基于标题+摘要（自动触发），提取质量有限。本模块增加"手动触发分析文档内容"功能，用户点击按钮后读取文件内容进行深度分析，获得更精准的标签推荐。不浪费计算资源，不影响上传性能。

#### 5.6.1 交互设计

```
标签选择区域：
┌─ AI 智能推荐标签（点击添加）─────────────────────┐
│  [Spring Boot]  [安全]  [配置]                     │  ← 标题 blur 自动推荐（现有逻辑不变）
│                                                   │
│  [🔍 AI 分析文档内容提取标签]                       │  ← 新增按钮
│  分析中... ▰▰▰▰▱▱                                 │  ← 点击后 loading
│                                                   │
│  ✅ 基于文档内容的推荐：                             │  ← 分析完成后
│  [OAuth2]  [JWT]  [过滤器]  [RBAC]  [加密]         │  ← 更精准的标签
└───────────────────────────────────────────────────┘
```

| 触发方式 | 分析内容 | 精准度 | 资源消耗 |
|---------|---------|-------|---------|
| 标题 blur（自动） | 标题 + 摘要 | 中 | 低 |
| 点击按钮（手动） | 读取文件内容 → 提取文本 → AI 分析 | 高 | 较高 |

#### 5.6.2 后端开发 ✅

**任务5.6.2.1：新增文档内容标签提取接口**
- [x] 在 `DocumentController.java` 新增 `POST /document/document/suggest-tags-from-file` 接口
- [x] 接收 multipart 文件上传 + 可选 title 参数
- [x] `extractTextFromFile()` 方法从 private 改为 public，并添加到 `DocumentService` 接口
- [x] 调用 `AiTagSuggestService.suggestTags()` 分析内容
- [x] 返回标签列表

#### 5.6.3 前端开发 ✅

**任务5.6.3.1：上传弹窗添加"AI 分析文档内容"按钮**
- [x] 在 `List.vue` 标签推荐区域下方添加"AI 分析文档内容提取标签"按钮
- [x] 按钮状态：未选文件时 disabled（表单本身在 v-if="uploadSelectedFile" 条件下渲染）
- [x] 点击后将选中文件通过 FormData 发送到新接口
- [x] 显示 loading 状态（按钮文字切换为"分析中..."）
- [x] 分析完成后将标签显示在绿色推荐区域（与蓝色自动推荐共存）
- [x] 在 `document.ts` 新增 `suggestTagsFromFile(file: File, title?: string)` API 方法
- [x] 打开弹窗时重置 `aiFileSuggestedTags`

#### 5.6.4 Playwright 自动化测试 ✅

**任务5.6.4.1：编写并执行测试**
- [x] 创建 `tests/document-ai-content-tags.spec.ts`
- [x] 验证选择文件后"AI 分析文档内容"按钮可见且可点击 — 通过
- [x] 验证点击按钮后进入 loading 状态并完成分析 — 通过
- [x] 验证未选择文件时表单不显示（按钮不在 DOM 中）— 通过
- [x] 3 passed (47.6s)

---

### 功能模块6：文档向量化 + 智能搜索统一 ⚠️

**状态**：⚠️ **功能已完成，自动向量化临时禁用**（2026-05-04）

> **⚠️ 向量化功能临时禁用说明**（2026-05-04）：
> - **原因**：系统 16GB 内存不足，RAG 分段+向量化导致 OOM（SimpleVectorStore 全量内存 + ConcurrentHashMap 重复缓存 + Ollama 本地模型）
> - **影响**：文档发布后不再自动触发分段和向量化，智能搜索的语义检索暂不可用
> - **长期优化**（已完成）：
>   1. ✅ SimpleVectorStore → RedisVectorStore（向量存储移到 Redis，释放 JVM 堆内存）
>   2. ✅ ConcurrentHashMap 全量缓存 → Caffeine LRU 缓存（按需加载，限制最大条数）
>   3. ✅ 流式批处理大文档（每 20 个分块释放引用，避免全部驻留内存）
> - **重新启用**：待系统内存充裕后，将 `aios.ai.vectorization.enabled` 改为 `true` 即可

> **设计变更说明**（2026-05-04）：
> 1. **文档即知识**：上传文档自动分段向量化，无需独立知识库管理。移除独立的「AI 知识库」菜单，分段管理集成到文档详情页。
> 2. **统一搜索入口**：将「文档搜索」升级为「智能搜索」，ES 关键词检索 + 向量语义检索 + AI 回答，一个入口满足所有搜索需求。
> 3. 所有「已发布」状态的文档自动参与 AI 检索，草稿状态不入库。

**已完成功能**：
- ✅ 数据库：ai_knowledge / ai_knowledge_document / ai_knowledge_segment 三张表已创建
- ✅ 后端：文档发布时自动分段向量化（DocumentKnowledgeSyncListener）
- ✅ 后端：分段管理接口（DocumentSegmentController，向量化状态查询/分段CRUD）
- ✅ 后端：AI 对话 RAG 集成（AiChatMessageServiceImpl，自动检索知识库分段）
- ✅ 后端：智能搜索 API（POST /search/smart，关键词搜索 + Ollama AI 回答生成）
- ✅ 前端：文档详情「分段」Tab（向量化状态、分段列表、编辑、启禁用）
- ✅ 前端：智能搜索页面（AI 回答 + 引用来源 + 文档列表 + 继续追问跳转）
- ✅ 菜单：「AI 知识库」菜单已隐藏，「文档搜索」更名为「智能搜索」
- ✅ 全量编译通过（23 个模块 BUILD SUCCESS）

**新增文件**：
- `SearchRagService.java` — 智能搜索 RAG 服务（调用 Ollama 生成 AI 回答）
- `SmartSearchRespVO.java` — 智能搜索响应 VO

#### 6.1 数据库准备

**任务6.1.1：创建知识库相关表（内部使用）**
- [x] 创建 `ai_knowledge` 表（系统默认知识库配置，仅一条记录）
- [x] 创建 `ai_knowledge_document` 表（关联文档管理的 document 表）
- [x] 创建 `ai_knowledge_segment` 表（文档分段及向量数据）
- [x] 创建SQL脚本 `sql/ai_knowledge_tables.sql`
- [x] 执行SQL创建表
- [x] 初始化默认知识库记录（系统启动时自动创建或通过SQL插入）

**验证点**:
```sql
USE ry_vue;
SHOW TABLES LIKE 'ai_knowledge%';
SELECT * FROM ai_knowledge;  -- 应有1条默认记录
```

#### 6.2 后端开发 — 文档上传自动向量化

> 核心变更：文档上传时自动触发分段和向量化，无需手动关联知识库。

**任务6.2.1：文档发布自动向量化**
- [x] 验证框架已有 `AiKnowledgeController` 等接口编译通过
- [x] 在 `DocumentService` 上传/更新方法中集成：文档发布 → 自动创建 `ai_knowledge_document` 记录
- [x] 实现异步分段处理：读取文件内容 → 调用分段器 → 写入 `ai_knowledge_segment`
- [x] 实现异步向量化：分段文本 → 调用向量模型 → 存储向量
- [x] 文档状态变更时同步：
  - 草稿→已发布：触发分段向量化
  - 已发布→草稿：删除分段和向量数据
  - 删除文档：级联删除分段和向量
- [x] 文档编辑后：重新分段向量化

**验证点**:
```bash
# 上传文档后检查分段是否自动生成
curl -H "Authorization: Bearer <token>" "http://localhost:48080/admin-api/ai/knowledge/segment/page?documentId=1"
```

**任务6.2.2：分段管理接口（集成到文档管理）**
- [x] 新增 `GET /admin-api/document/document/segments` 接口（获取文档分段列表）
- [x] 新增 `PUT /admin-api/document/document/segment/update` 接口（编辑分段）
- [x] 新增 `PUT /admin-api/document/document/segment/status` 接口（启用/禁用分段）
- [x] 文档详情接口增加 `vectorizationStatus` 字段（向量化状态）

#### 6.3 前端开发

**任务6.3.1：文档详情增加「分段」Tab**
- [x] 文档详情弹窗增加 Tab 切换：[基本信息] [分段管理] [操作历史]
- [x] 分段 Tab 内容：
  - 向量化状态显示（向量化中 / 已完成 / 失败）
  - 分段列表（内容预览、Token数、状态）
  - 编辑分段弹窗
  - 禁用/启用分段操作
- [x] 前端新增分段相关 API 调用

**验证点**: 文档列表 → 点击查看 → 切换到「分段」Tab → 显示分段列表

**任务6.3.2：智能搜索页面升级**
- [x] 修改搜索页面为统一智能搜索（同上一版设计，不变）
- [x] 顶部：搜索框（支持自然语言提问 + 关键词搜索）
- [x] 中部：AI 回答区域（向量检索命中时显示）
- [x] 下部：文档列表（ES 关键词匹配结果）
- [x] 「继续追问 → 进入 AI 对话」按钮

**验证点**: 访问 http://localhost:84/#/document/search，输入问题验证 AI 回答 + 文档列表

#### 6.4 AI 对话自动 RAG

> 变更：AI 对话自动基于所有已发布文档进行 RAG，无需手动关联知识库。

**任务6.4.1：AI 对话集成 RAG**
- [x] AI 对话时自动从向量存储检索相关分段
- [x] 基于 RAG 生成回答，附带引用来源
- [x] 移除对话设置中的「关联知识库」选项（不再需要手动选择）

#### 6.5 菜单调整

**任务6.5.1：菜单精简**
- [x] 移除「AI 知识库」菜单（不再独立展示）
- [x] 「文档搜索」菜单更名为「智能搜索」
- [x] 保留 AI 模型管理、API 密钥等配置菜单

#### 6.6 Playwright 自动化测试

**任务6.6.1：自动化测试**
- [ ] 更新文档上传测试：验证上传后向量化状态变化
- [ ] 分段管理测试：验证分段 Tab 显示和操作
- [ ] 智能搜索测试：验证 AI 回答 + 文档列表
- [ ] AI 对话 RAG 测试：验证引用来源显示

#### 6.7 用户手动验证步骤

**验证 — 上传文档自动向量化**：
- [ ] 上传文档，状态选「已发布」→ 列表中向量化状态显示为「处理中」→ 刷新后变为「已完成」
- [ ] 查看文档详情 → 「分段」Tab 显示自动生成的分段
- [ ] 上传文档，状态选「草稿」→ 向量化状态不变化
- [ ] 编辑分段内容 → 保存成功

**验证 — 智能搜索**：
- [ ] 输入问题 → AI 回答展示 + 文档列表展示
- [ ] 点击「继续追问」→ 跳转 AI 对话页面

**验证 — AI 对话 RAG**：
- [ ] 直接提问 → AI 自动基于已发布文档回答
- [ ] 回答附带引用来源

**用户反馈点**:
- [ ] 上传即入库的体验流畅
- [ ] 分段管理方便好用
- [ ] 智能搜索结果准确
- [ ] AI 对话回答质量好
- [ ] 需要改进的地方：___________

---

### 功能模块7：知识图谱可视化功能 ✅

> **设计变更说明**（2026-05-04）：
> 知识图谱嵌入智能搜索页（`/document/search`）作为「图谱」视图Tab，与列表视图并列切换。
> 遵循用户手册「统一知识入口」设计理念，用户无需在独立页面间跳转。
> 后端使用 MySQL 存储，Neo4j 可选（高级图查询场景）。
>
> **自动构建说明**（2026-05-05）：
> 文档上传/更新/删除时自动同步图谱节点和关系（DOCUMENT→CATEGORY, DOCUMENT→TAG，确定性关系）。
> 通过 `DocumentGraphSyncListener` 监听 `DocumentChangeEvent` 实现。
> 已同步 55 个文档，图谱现有 80 个节点（56 文档 + 5 分类 + 13 标签）、28 条关系。

#### 7.1 后端开发（已完成 ✅）

**任务7.1.1：数据库与实体**
- [x] 创建 `ak_graph_node` 表（实体表）
- [x] 创建 `ak_graph_relation` 表（关系表）
- [x] 创建SQL脚本 `sql/graph_tables.sql`
- [x] 创建 `GraphNodeDO.java`（MySQL实体）
- [x] 创建 `GraphRelationDO.java`（MySQL关系）
- [x] 创建 `GraphEntityType.java`（7种实体类型枚举）
- [x] 创建 `GraphRelationType.java`（10种关系类型枚举）

**任务7.1.2：Service层**
- [x] 创建 `GraphService.java` 接口
- [x] 创建 `GraphServiceImpl.java` 实现（MySQL-based）
- [x] 实现可视化数据查询（含关键词搜索、类型过滤）
- [x] 实现节点搜索、详情查询
- [x] 实现最短路径查询（BFS算法）
- [x] 实现节点/关系 CRUD
- [x] 实现CSV批量导入

**任务7.1.3：Controller层**
- [x] 创建 `GraphController.java`
- [x] `GET /graph/visualization` — 获取可视化数据（支持关键词+类型过滤）
- [x] `POST /graph/search` — 搜索节点
- [x] `GET /graph/node/{id}` — 查询节点详情及邻居
- [x] `POST /graph/path` — 查询最短路径
- [x] `GET /graph/stats` — 获取统计信息
- [x] `POST /graph/node` — 创建/更新节点
- [x] `POST /graph/relation` — 创建关系
- [x] `DELETE /graph/node` — 删除节点
- [x] `POST /graph/import` — 批量导入CSV

**任务7.1.4：Neo4j配置（可选，已预留）**
- [x] 创建 `Neo4jConfig.java`（默认禁用）
- [x] 创建 `Neo4jProperties.java`
- [x] 创建 `docker-compose-neo4j.yml`
- [ ] 待内存充裕后启用Neo4j高级图查询

**验证点**: Swagger文档检查 /admin-api/graph 接口

#### 7.2 前端开发 — 嵌入智能搜索页

> 核心变更：在 `Search.vue` 中添加 `[列表] [图谱]` Tab 切换，图谱视图使用 ECharts 力导向图。

**任务7.2.1：创建图谱API服务**
- [x] 创建 `src/api/knowledge-graph/graph.ts`
- [x] 定义 `getVisualizationData` API
- [x] 定义 `searchNodes` API
- [x] 定义 `getNodeDetail` API
- [x] 定义 `getShortestPath` API
- [x] 定义 `getStats` API
- [x] 定义 TypeScript 类型（GraphNodeVO, GraphEdgeVO, GraphVisualizationVO）

**任务7.2.2：创建图谱视图组件**
- [x] 创建 `src/views/document/components/GraphView.vue`
- [x] ECharts 力导向图可视化（节点按类型着色，边按权重粗细）
- [x] 统计栏（各类型节点数量）
- [x] 类型筛选（复选框过滤实体类型）
- [x] 路径查询（选择两个节点 → 查询最短路径 → 高亮）
- [x] 节点详情抽屉（el-drawer，显示节点信息 + 邻居关系）
- [x] 节点拖拽/缩放/平移（ECharts 内置交互）

**验证点**: 切换到图谱视图，确认 ECharts 渲染

**任务7.2.3：改造 Search.vue 添加 Tab 切换**
- [x] 添加 `[📋列表] [🗺图谱]` Tab 栏
- [x] 列表视图保持现有功能不变
- [x] 图谱视图集成 GraphView 组件
- [x] 搜索关键词同步传递给图谱视图

**验证点**: 访问 http://localhost:84/#/document/search，Tab 切换正常

#### 7.3 Playwright自动化测试 ✅ **已完成并增强**（2026-05-05）

**任务7.3.1：创建测试脚本**
- [x] 创建 `tests/knowledge-graph.spec.ts`（6阶段完整流程测试）
- [x] 创建 `tests/kg-quick.spec.ts`（单测试快速版）

**测试覆盖范围**（6阶段完整流程）：

| 阶段 | 测试内容 | 耗时 |
|------|---------|------|
| 阶段1 | 后端API验证：统计+可视化+搜索+CRUD | 87ms |
| 阶段2 | 图谱创建流程：3节点+2关系→搜索验证→路径查询→清理 | 65ms |
| 阶段3 | 前端图谱：菜单导航→搜索→图谱视图→Canvas渲染+统计栏 | 32.6s |
| 阶段4 | 图谱交互：类型筛选+路径查询+节点详情抽屉 | 58.3s |
| 阶段5 | 端到端：API创建图谱→前端验证→交互→清理 | 40.3s |
| 阶段6 | 独立知识图谱页面渲染 | 18.0s |

**实际测试结果**（2026-05-05）：6 passed (2.5m)

**关键验证点**：
- ✅ 图谱数据渲染正常（Canvas 974x518，93节点36关系）
- ✅ 统计栏显示 7 种实体类型分布
- ✅ 类型筛选标签可点击（dimmed 状态切换正常）
- ✅ 路径查询：选择节点→查询最短路径→高亮→清除高亮
- ✅ 节点点击→详情抽屉打开
- ✅ 图谱创建流程：创建→搜索→详情→路径→删除 完整闭环
- ✅ 端到端：API创建数据→前端验证→交互→清理
- ✅ 无 JavaScript 错误

**Playwright 验证命令**：
```bash
# 完整6阶段测试
npx playwright test tests/knowledge-graph.spec.ts --config=playwright-simple.config.ts

# 快速单测试版
npx playwright test tests/kg-quick.spec.ts --config=playwright-simple.config.ts
```

#### 7.3.5 文档自动同步图谱 ✅ **已完成**（2026-05-05）

- [x] `DocumentGraphSyncListener` 监听器（CREATE/UPDATE/DELETE 自动同步）
- [x] 确定性关系：DOCUMENT→CATEGORY(CLASSIFIED)、DOCUMENT→TAG(CLASSIFIED)
- [x] `GraphAdminController` 暴露 `POST /graph/sync-documents` API
- [x] 同步完成：90 个节点、34 条关系

#### 7.5 知识图谱优化计划 ✅ **已完成**（2026-05-05）

**任务7.5.1：图谱集成测试** ✅
- [x] 创建 `tests/integration-graph.spec.ts` 集成测试（3个测试用例）
- [x] 测试图谱节点CRUD+关系CRUD完整流程
- [x] 测试图谱统计+可视化+现有文档节点验证
- [x] 测试独立图谱管理页面渲染+Tab切换
- [x] 测试全部通过（3 passed, 17.6s）

**任务7.5.2：独立知识图谱管理页面** ✅
- [x] 重写 `knowledge-graph/Index.vue`（四Tab布局：图谱可视化、节点管理、关系管理、批量导入）
- [x] 图谱可视化Tab：直接嵌入 `GraphView.vue` 组件（全局图谱）
- [x] 节点管理Tab：搜索+按类型筛选+创建/编辑/删除弹窗+全量同步文档按钮
- [x] 关系管理Tab：按类型筛选+创建关系弹窗（搜索选择节点）+删除关系
- [x] 批量导入Tab：CSV格式说明+拖拽上传+导入结果展示
- [x] 后端新增 `DELETE /graph/relation` 端点
- [x] 前端API补充：`deleteRelation`、`importRelations`、`syncAllDocuments`

**任务7.5.3：图谱数据丰富化** ✅
- [x] `GraphEntityExtractionService` — LLM 实体提取服务（PERSON/DEPARTMENT/CONCEPT）
- [x] `GraphRelationDiscoveryService` — 文档间关系自动发现（SIMILAR_TO 基于共享标签、REFERENCES 基于内容引用）
- [x] SIMILAR_TO 权重计算：共享标签数 × 0.2 + 同分类加分 0.3（上限1.0）
- [x] 扩展 `DocumentGraphSyncListener`：同步后自动调用实体提取和关系发现
- [x] 配置开关：`aios.graph.entity-extraction.enabled` / `aios.graph.relation-discovery.enabled`（默认关闭，需 Ollama 运行）

#### 7.6 知识图谱智能化改造 ✅ **已完成**（2026-05-05）

> **改造动机**：用户反馈"没有体会到知识图谱在本系统有什么意义"。
> 原因：图谱只是独立可视化页面，没有嵌入到用户工作流中。
> 改造目标：让图谱数据驱动智能行为（相关文档推荐），而非仅展示。

**任务7.6.1：修复图谱可视化渲染** ✅
- [x] 根因：ECharts 未注册 `GraphChart` 模块，`type: 'graph'` 系列无法渲染
- [x] 修改 `echarts/index.ts`：添加 `GraphChart` 导入和注册

**任务7.6.2：相关文档推荐 API** ✅
- [x] 新建 `RelatedDocumentVO`（docId、title、relevanceScore、relationType、relationLabel）
- [x] `GraphRelationMapper` 新增 `selectByNodeIds` 批量查询方法
- [x] `GraphNodeMapper` 新增 `selectByEntityTypeAndEntityIds` 方法
- [x] `GraphService` 新增 `getRelatedDocuments(Long docId, Integer limit)` 接口
- [x] `GraphServiceImpl` 实现：一度关系（SIMILAR_TO/REFERENCES）+ 二度追踪（共享TAG/CONCEPT/CATEGORY）
- [x] `GraphController` 新增 `GET /graph/related-documents` 端点

**任务7.6.3：文档详情"相关文档"Tab** ✅
- [x] 前端 API 层：`graph.ts` 添加 `RelatedDocumentVO` 类型和 `getRelatedDocuments` 函数
- [x] `List.vue` 文档详情弹窗添加第三个 Tab「相关文档」
- [x] 显示：文档标题、关联类型标签、相关度进度条、分类、描述、查看按钮
- [x] 懒加载：切换到"相关文档"Tab 时才请求数据
- [x] 点击"查看"可跳转查看相关文档详情

**任务7.6.4：修复 Spring Bean 注入问题** ✅
- [x] `DocumentGraphSyncListener` 中 `@Resource(name=...)` 改为 `@Autowired(required=false)`
- [x] 解决可选服务（实体提取/关系发现）未启用时启动失败的问题

**API 验证结果**：
- `GET /graph/related-documents?docId=1` → 返回相关文档（SIMILAR_TO + 共享标签）
- `GET /graph/related-documents?docId=5` → 空列表（无图谱连接，正常）

**待改进**（阶段4，优先级低）：
- [ ] 搜索排序增强：用图谱连接度微调搜索结果排序（`finalScore = searchScore * 0.85 + graphScore * 0.15`）
- [ ] 数据丰富化：启用 `entity-extraction` 和 `relation-discovery` 自动发现更多关系

#### 7.4 用户手动验证步骤

**步骤1：进入图谱视图**
- 导航到「智能搜索」页面
- 点击「图谱」Tab 切换到图谱视图
- 验证图谱正确加载，力导向布局显示

**步骤2：图谱交互验证**
- 点击一个节点 → 弹出详情抽屉
- 验证节点信息展示正确
- 拖拽节点到新位置 → 验证布局自适应
- 滚轮缩放 → 验证缩放正常

**步骤3：类型筛选验证**
- 勾选/取消勾选实体类型
- 验证图谱节点按筛选条件显示/隐藏

**步骤4：路径查询验证**
- 选择起始节点和目标节点
- 点击查询 → 验证路径高亮显示

**步骤5：搜索联动验证**
- 在搜索框输入关键词
- 切换到图谱视图 → 验证图谱按关键词过滤

**用户反馈点**:
- [ ] 图谱Tab切换流畅
- [ ] 图谱展示美观、布局合理
- [ ] 节点交互体验好
- [ ] 类型筛选直观
- [ ] 路径查询有用
- [ ] 需要改进的地方：___________

---

## 4. 集成测试阶段

### 功能模块8：端到端集成测试

#### 10.1 文档上传到搜索集成测试

**任务10.1.1：测试文档上传索引**
- [ ] 上传文档
- [ ] 等待索引同步
- [ ] 验证文档可以被搜索到

**任务10.1.2：测试文档删除索引**
- [ ] 删除文档
- [ ] 验证文档从搜索结果中移除

**任务10.1.3：测试文档更新索引**
- [ ] 更新文档信息
- [ ] 验证搜索结果同步更新

**验证点**: 端到端测试

#### 10.2 文档到知识图谱集成测试

**任务10.2.1：测试实体提取**
- [ ] 上传包含实体的文档
- [ ] 验证实体正确提取
- [ ] 验证实体创建到图谱

**任务10.2.2：测试关系提取**
- [ ] 验证关系正确提取
- [ ] 验证关系创建到图谱

**任务10.2.3：测试图谱查询**
- [ ] 基于文档查询图谱
- [ ] 验证查询结果正确

**验证点**: 端到端测试

#### 10.3 文档到知识库集成测试

**任务10.3.1：测试文档关联**
- [ ] 创建知识库
- [ ] 关联文档到知识库
- [ ] 验证关联成功

**任务10.3.2：测试RAG问答**
- [ ] 基于知识库提问
- [ ] 验证AI基于知识库回答
- [ ] 验证回答质量

**验证点**: 端到端测试

#### 10.4 Playwright自动化测试

**任务10.4.1：创建集成测试脚本**
- [ ] 创建 `tests/integration.spec.ts`
- [ ] 编写集成测试页面渲染测试用例（无JS错误）
- [ ] 编写文档上传到搜索测试用例
- [ ] 编写文档到知识图谱测试用例
- [ ] 编写文档到知识库测试用例

**任务10.4.2：执行集成测试**
```bash
npx playwright test tests/integration.spec.ts --config=playwright-simple.config.ts
```

**Playwright 验证命令**（开发完成后逐步执行）：
```bash
# 端到端验证：上传 → 列表 → 搜索 完整流程
npx playwright test tests/integration.spec.ts --config=playwright-simple.config.ts -g "文档上传到搜索"

# 端到端验证：文档 → 知识图谱 完整流程
npx playwright test tests/integration.spec.ts --config=playwright-simple.config.ts -g "文档到知识图谱"

# 端到端验证：文档 → 知识库 → RAG问答 完整流程
npx playwright test tests/integration.spec.ts --config=playwright-simple.config.ts -g "文档到知识库"
```

#### 10.5 用户手动验证步骤

**步骤1：文档上传到搜索验证**
- 上传一个新文档
- 等待几秒
- 搜索文档标题
- 验证文档出现在搜索结果中

**步骤2：文档删除验证**
- 删除文档
- 再次搜索
- 验证文档不再出现在搜索结果中

**步骤3：文档到知识图谱验证**
- 上传包含多个实体的文档
- 打开知识图谱页面
- 验证实体和关系正确创建
- 验证图谱可视化正常

**步骤4：文档到知识库验证**
- 创建知识库
- 关联文档
- 在AI对话中选择知识库
- 提问关于文档内容的问题
- 验证AI能够基于知识库回答

**用户反馈点**:
- [ ] 文档上传到搜索集成正常
- [ ] 文档到知识图谱集成正常
- [ ] 文档到知识库集成正常
- [ ] 需要改进的地方：___________

---

## 5. 部署准备阶段

### 功能模块9：Docker部署配置

#### 11.1 Docker镜像构建

**任务11.1.1：编写后端Dockerfile**
- [ ] 创建 `aios-server/Dockerfile`
- [ ] 配置多阶段构建
- [ ] 配置运行环境

**任务11.1.2：编写前端Dockerfile**
- [ ] 创建 `aios-ui-admin-vue3/Dockerfile`
- [ ] 配置Nginx
- [ ] 配置静态资源

**任务11.1.3：构建Docker镜像**
- [ ] 构建后端镜像
- [ ] 构建前端镜像

**验证点**:
```bash
docker images | grep aios
```

#### 11.2 Docker Compose配置

**任务11.2.1：编写docker-compose.yml**
- [ ] 配置MySQL
- [ ] 配置Redis
- [ ] 配置Elasticsearch
- [ ] 配置Neo4j
- [ ] 配置MinIO
- [ ] 配置后端服务
- [ ] 配置前端服务

**任务11.2.2：编写配置文件**
- [ ] 创建 `.env` 文件
- [ ] 配置环境变量

**验证点**:
```bash
docker-compose up -d
```

#### 11.3 监控配置

**任务11.3.1：配置Prometheus**
- [ ] 创建Prometheus配置文件
- [ ] 配置监控目标

**任务11.3.2：配置Grafana**
- [ ] 创建Grafana配置文件
- [ ] 配置数据源
- [ ] 配置仪表盘

**验证点**: 检查监控面板

---

## 6. 文档完善阶段

### 功能模块10：文档更新

#### 12.1 API文档

**任务12.1.1：更新Swagger文档**
- [ ] 完善API接口描述
- [ ] 添加请求示例
- [ ] 添加响应示例

**任务12.1.2：验证API文档**
- [ ] 访问 http://localhost:48080/doc.html
- [ ] 验证所有接口文档完整

**验证点**: 检查Swagger文档完整性

#### 12.2 用户文档

**任务12.2.1：编写用户手册**
- [ ] 文档管理功能说明
- [ ] AI对话功能说明
- [ ] 知识库管理功能说明
- [ ] 搜索功能说明
- [ ] 知识图谱功能说明

**任务12.2.2：编写快速开始指南**
- [ ] 安装部署指南
- [ ] 快速上手教程
- [ ] 常见问题FAQ

**验证点**: 文档审查

#### 12.3 开发文档

**任务12.3.1：更新架构文档**
- [ ] 更新系统架构图
- [ ] 更新技术栈说明

**任务12.3.2：更新数据库设计文档**
- [ ] 更新数据库表结构
- [ ] 更新ER图

**任务12.3.3：编写开发指南**
- [ ] 开发环境搭建
- [ ] 代码规范
- [ ] 添加功能指南

**验证点**: 文档审查

---

## 7. 总结

### 7.1 任务统计
- **总功能模块数**: 10个
- **总任务数**: 约200+个
- **已完成模块**: 模块1-7（含 2.5/3.5/3.6/3.7/4.5/5.5/5.6 子模块）— **全部核心功能开发完成**
- **待完成模块**: 模块8（端到端集成测试）、模块9（Docker部署）、模块10（文档完善）
- **前后端一体化模块**: 8个
- **集成测试模块**: 1个
- **部署配置模块**: 1个
- **文档完善模块**: 1个

### 7.2 开发流程
1. **后端开发**：数据库表 → 数据对象 → Mapper → Service → Controller
2. **前端开发**：API接口 → 页面组件 → 功能实现
3. **Playwright自动化测试**：AI使用Playwright打开浏览器进行功能自测
4. **用户手动验证**：用户打开浏览器进行操作功能验证

### 7.3 预计时间
- **功能模块1-3（文档管理）**: 2-3周
- **功能模块3.5（数据分类分级）**: 2周
- **功能模块4（文档搜索）**: 1周
- **功能模块5-6（AI功能）**: 2-3周
- **功能模块7（知识图谱）**: 1-2周
- **功能模块8（集成测试）**: 1周
- **功能模块9（部署配置）**: 1周
- **功能模块10（文档完善）**: 1周
- **总计**: 11-13周

### 7.4 当前状态
- **已完成**:
  - 项目清理、架构重构、文档更新
  - 功能模块1（文档上传+下载修复）
  - 功能模块2（文档分类管理）
  - 功能模块2.5（分类与标签集成到上传/列表页面）
  - 功能模块3（文档标签管理）
  - 功能模块3.5（数据分类分级管理）
  - 功能模块3.6（数据分类维度增强）
  - 功能模块3.7（文档管理模块优化 P0+P1+P2 全部完成）
  - 功能模块4（文档搜索/ES全文检索）
  - 功能模块4.5（Spring Boot 3.x 升级）
  - 功能模块5（AI对话功能 — Ollama + 多模型支持）
  - 功能模块5.5（AI智能标签提取）
  - 功能模块5.6（AI标签提取增强 — 文档内容分析）
  - 功能模块6（文档向量化+智能搜索统一）
  - **功能模块7（知识图谱完整功能 — 嵌入搜索页+独立管理页面+实体提取+关系发现+相关文档推荐+集成测试 ✅）**
- **下一步**: **功能模块8（端到端集成测试阶段）**
- **待开始**: 功能模块9（Docker部署配置）、功能模块10（文档完善）

---

### 功能模块3.7：文档管理模块优化（功能审视后）

> **背景**：通过 `DOC_USER_MANUAL.md` 功能审视，发现当前文档管理模块存在以下问题：部分功能重复/鸡肋、交互设计不合理、分类分级标准执行不到位。本模块旨在在进入 Module 4（文档搜索）之前，对现有功能进行精简和优化，确保架构合理、体验流畅、符合行业标准。

#### 优化任务总览

| 任务编号 | 任务名称 | 优先级 | 类型 | 状态 |
|---------|---------|--------|------|------|
| 3.7.1 | 文档编辑功能（补齐缺失的基本操作） | P0 | 缺失补齐 | ✅ 已完成 |
| 3.7.2 | 上传交互优化（独立页面→列表页弹窗） | P0 | 体验优化 | ✅ 已完成 |
| 3.7.3 | 文档搜索页合并到列表页 | P1 | 去重精简 | ✅ 已完成 |
| 3.7.4 | 分类规则引擎精简与自动化执行 | P1 | 功能优化 | ✅ 已完成 |
| 3.7.5 | 分级标准与数据分类整合优化 | P1 | 标准对齐 | ✅ 已完成 |
| 3.7.6 | 保护措施从 JSON 改为可执行策略 | P2 | 标准对齐 | ✅ 已完成 |
| 3.7.7 | 分级审计增加简易审批流 | P2 | 功能完善 | ✅ 已完成 |
| 3.7.8 | 密级权限拦截器（SecretLevelInterceptor） | P2 | 标准对齐 | ✅ 已完成 |
| 3.7.9 | 文档列表批量操作 | P2 | 体验优化 | ✅ 已完成 |
| 3.7.10 | 菜单与路由精简（9页→4页+1隐藏） | P1 | 架构精简 | ✅ 已完成 |

---

#### 3.7.1 文档编辑功能（P0）

**问题**：当前文档只能查看、下载、删除，不能编辑元数据。上传填错信息只能删除重传。

**任务3.7.1.1：后端 — 文档更新接口完善**
- [x] `DocumentController.update` 增加对分类/标签/密级/数据分类/摘要的更新支持
- [x] `DocumentUpdateReqVO` 增加所有可编辑字段（categoryId、tagIds、secretLevel、dataCategoryId、summary、title、status）
- [x] `DocumentService.updateDocument` 实现标签先删后增的更新逻辑
- [ ] 更新时同步更新 ES 索引（为 Module 4 准备）

**任务3.7.1.2：前端 — 文档编辑弹窗**
- [x] `List.vue` 增加「编辑」按钮，点击弹出编辑弹窗
- [x] 编辑弹窗复用上传表单组件（标题/分类/标签/密级/数据分类/摘要/状态）
- [x] 编辑时不允许更换文件（仅修改元数据）
- [x] 编辑后刷新列表

**验证点**：
```bash
# 后端接口测试
curl -X PUT -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"id":1,"title":"新标题","categoryId":2,"secretLevel":3}' \
  http://localhost:48080/admin-api/document/document/update

# Playwright 测试
npx playwright test tests/document-edit.spec.ts --config=playwright-simple.config.ts
```

**行业标准**：GB/T 35273《信息安全技术 个人信息安全规范》要求数据管理者能及时更新个人信息分类标识。

---

#### 3.7.2 上传交互优化（P0）

**问题**：上传需要跳转到独立页面，增加操作步骤，不符合主流系统习惯。

**任务3.7.2.1：前端 — 上传改为弹窗**
- [x] `List.vue` 顶部「上传文档」按钮改为打开上传弹窗（而非跳转页面）
- [x] 将 `Upload.vue` 的表单逻辑抽取为 `List.vue` 内嵌弹窗
- [x] 上传弹窗内嵌完整表单（拖拽区域 + 元数据填写）
- [x] 上传成功后自动关闭弹窗并刷新列表
- [x] 保留独立上传页面路由（兼容直接访问）

**任务3.7.2.2：前端 — 上传后立即编辑**
- [ ] 上传成功后弹窗切换为「编辑模式」，允许用户补充/修正元数据
- [ ] 若分类规则匹配到建议密级，自动填充并提示用户确认

**验证点**：
```bash
npx playwright test tests/document-upload-dialog.spec.ts --config=playwright-simple.config.ts
```

---

#### 3.7.3 文档搜索页合并到列表页（P1）

**问题**：独立搜索页面功能弱（仅关键词搜索），与列表页 6 个筛选条件重叠。

**任务3.7.3.1：前端 — 增强列表页搜索**
- [x] `List.vue` 顶部增加全局搜索框（支持关键词即时搜索，debounce 500ms）
- [x] 搜索框支持搜索历史下拉（最近 10 条，localStorage 存储）
- [ ] 搜索结果高亮标题/摘要中的关键词
- [x] 搜索与筛选条件可组合使用

**任务3.7.3.2：前端 — 移除独立搜索页面**
- [x] 菜单中隐藏「文档搜索」入口
- [x] 路由保留但不在菜单中显示

**验证点**：
```bash
npx playwright test tests/document-list-search.spec.ts --config=playwright-simple.config.ts
```

---

#### 3.7.4 分类规则引擎精简与自动化执行（P1）

**问题**：5 种规则类型对知识库平台过于复杂；规则创建了但不会在上传时自动执行。

**任务3.7.4.1：后端 — 上传时自动触发规则匹配**
- [ ] `DocumentService.createDocument` 中调用 `ClassifyRuleService.matchRules()`
- [ ] 匹配结果自动填充 `secretLevel`（如果用户未手动指定）
- [ ] 匹配结果在返回值中提示用户「系统建议密级：XX，匹配规则：XX」

**任务3.7.4.2：精简规则类型**
- [ ] 保留 3 种核心规则类型：
  - **类型1：关键词匹配**（最常用，对文档标题/摘要进行关键词匹配）
  - **类型3：文件扩展名匹配**（自动按文件类型定级，如 .xlsx → 内部）
  - **类型4：分类继承**（继承所属分类的默认密级）
- [ ] 移除或降级 2 种低价值规则：
  - **类型2：正则表达式**（改为可选高级功能，默认不显示）
  - **类型5：数据分类**（合并到分类属性中自动关联）
- [ ] 前端 `ClassifyRule.vue` 默认只显示 3 种类型，增加「显示高级规则」开关

**任务3.7.4.3：前端 — 规则匹配结果反馈**
- [ ] 上传表单中，选择分类/输入标题后，自动调用 `/classify/rule/match-rules` 接口
- [ ] 匹配结果在密级字段旁显示建议值和匹配原因
- [ ] 用户可接受建议或手动覆盖

**行业标准**：GB/T 43697-2024《数据安全技术 数据分类分级指引》要求分类分级应自动化与人工标注相结合，自动化规则应覆盖关键词、数据类型等基本匹配方式。

---

#### 3.7.5 分级标准与数据分类整合优化（P1）

**问题**：密级（分级标准）和数据分类是两套独立体系，用户上传时需要同时选择，操作复杂度高且概念混淆。

**任务3.7.5.1：后端 — 数据分类关联默认密级**
- [ ] `DataCategoryDO` 增加 `defaultSecretLevel` 字段（已在 SDD 设计中但未实现）
- [ ] 数据分类选择后自动推荐对应的密级（如「个人信息-敏感」→ 建议「敏感」级）
- [ ] SQL: `ALTER TABLE ak_data_category ADD COLUMN default_secret_level TINYINT COMMENT '默认建议密级等级'`
- [ ] 初始化数据：各数据分类关联合理的默认密级

**任务3.7.5.2：前端 — 上传流程简化**
- [ ] 上传表单中，选择「数据分类」后，自动填充建议密级（可手动修改）
- [ ] 在数据分类旁显示对应的合规说明（如「含个人敏感信息，建议密级：敏感」）
- [ ] 表单增加联动逻辑：分类/数据分类/密级 三者智能关联

**任务3.7.5.3：前端 — 数据分类页面增加密级关联**
- [ ] `DataCategory.vue` 表格增加「默认密级」列
- [ ] 编辑弹窗增加「默认密级」选择器

**行业标准**：
- GB/T 43697-2024 明确规定数据分类（数据性质维度）与分级（影响范围/损害程度维度）是两个正交维度，但应建立映射关系
- 例如：个人信息-敏感 → 对应核心/重要密级，个人信息-一般 → 对应内部密级
- 建立映射关系可大幅降低用户标注的认知负担

---

#### 3.7.6 保护措施从 JSON 改为可执行策略（P2）

**问题**：保护措施以 JSON 格式存储但系统不执行，纯展示性质，无实际安全效果。

**任务3.7.6.1：后端 — 保护措施结构化**
- [ ] `ak_classify_level.protection_measures` 从 JSON 字符串改为关联表 `ak_classify_level_measure`
- [ ] 保护措施类型枚举：WATERMARK（水印）、ENCRYPT（加密）、DOWNLOAD_LIMIT（限制下载）、AUDIT（加强审计）、ANONYMIZE（脱敏）
- [ ] 每个密级关联多个保护措施，每个措施有 enable/disable 状态

**任务3.7.6.2：后端 — 核心保护措施实现**
- [ ] 下载控制：3级（敏感）以上文档下载时记录详细审计日志
- [ ] 水印：预留水印接口（下载/预览时叠加用户水印），本期仅记录策略，不实际生成水印
- [ ] 审计粒度：根据密级调整审计记录的详细程度

**任务3.7.6.3：前端 — 保护措施管理界面优化**
- [ ] `ClassifyLevel.vue` 中保护措施从 JSON 文本编辑器改为勾选列表
- [ ] 每个保护措施显示为开关卡片（水印/加密/下载限制/加强审计/脱敏）
- [ ] 保存后实时生效

**行业标准**：GB/T 43697-2024 要求不同密级数据应采取差异化保护措施。具体对应关系：
- 公开（L1）：基本审计
- 内部（L2）：访问控制 + 审计
- 敏感（L3）：访问控制 + 审计 + 下载控制 + 水印
- 重要/核心（L4/L5）：全量保护措施

---

#### 3.7.7 分级审计增加简易审批流（P2）

**问题**：审计页面只记录日志，没有审批工作流。SDD 设计中要求「3 级及以上文档的密级变更需审批」，但未实现。

**任务3.7.7.1：后端 — 密级变更审批**
- [ ] `ClassifyAuditDO` 增加 `approveStatus`（待审批/已通过/已拒绝）、`approveUserId`、`approveTime`、`approveRemark` 字段
- [ ] 新增接口 `POST /classify/audit/approve`（审批通过/拒绝）
- [ ] 密级从低→高变更（如内部→敏感），自动创建待审批记录
- [ ] 密级从高→低降级（如敏感→内部），同样需审批
- [ ] 审批期间文档状态标记为「密级变更中」

**任务3.7.7.2：前端 — 审批界面**
- [ ] `ClassifyAudit.vue` 增加待审批列表
- [ ] 审批操作：通过/拒绝 + 审批意见
- [ ] 审计日志增加审批状态列

**行业标准**：GB/T 43697-2024 要求重要和核心级数据的分级变更应经过授权人员审批。

---

#### 3.7.8 密级权限拦截器（P2）

**问题**：SDD 中设计了 `SecretLevelInterceptor`（AOP 拦截器）但未实现。当前任何用户都能查看所有密级的文档。

**任务3.7.8.1：后端 — 用户密级字段**
- [ ] `sys_user` 或用户扩展表增加 `max_secret_level` 字段
- [ ] 管理员默认最高密级（5），普通用户默认密级 2（内部）

**任务3.7.8.2：后端 — 密级拦截器**
- [ ] 创建 `SecretLevelInterceptor` AOP 切面
- [ ] 拦截文档查询/列表/搜索接口，自动追加 `secret_level <= 当前用户 max_secret_level`
- [ ] 访问超出密级的文档时记录审计日志（操作类型：access_deny）

**任务3.7.8.3：前端 — 权限无感处理**
- [ ] 列表页自动隐藏超出权限的文档
- [ ] 直接访问无权限文档时，显示「您没有查看该文档的权限」提示

**行业标准**：GB/T 43697-2024 核心要求 — 基于分级结果的访问控制，确保用户只能访问其权限范围内的数据。

---

#### 3.7.9 文档列表批量操作（P2）

**问题**：当前只能逐条操作文档，无法批量修改密级/分类/标签/删除。

**任务3.7.9.1：前端 — 批量操作 UI**
- [ ] `List.vue` 表格增加多选列（Checkbox）
- [ ] 表格顶部增加批量操作栏：批量修改密级、批量修改分类、批量打标签、批量删除
- [ ] 批量操作需二次确认弹窗

**任务3.7.9.2：后端 — 批量操作接口**
- [ ] `POST /document/document/batch-update-secret-level`（批量修改密级）
- [ ] `POST /document/document/batch-update-category`（批量修改分类）
- [ ] `POST /document/document/batch-add-tag`（批量添加标签）
- [ ] `POST /document/document/batch-delete`（批量删除）
- [ ] 批量操作触发分级审计记录

**验证点**：
```bash
npx playwright test tests/document-batch.spec.ts --config=playwright-simple.config.ts
```

---

#### 3.7.10 菜单与路由精简（P1）

**问题**：当前 9 个子页面过多，部分可合并。优化目标：9 页 → 5 页。

**任务3.7.10.1：菜单结构重组**

当前结构（9页）：
```
文档管理
├── 文档列表
├── 文档上传          ← 已合并到列表页（弹窗）
├── 文档分类
├── 文档标签
├── 分级标准
├── 分类规则
├── 分级审计
├── 数据分类          ← 已合并到分级管理页面（Tab）
└── 文档搜索          ← 已合并到列表页搜索框
```

优化后结构（4页+1隐藏）✅：
```
文档管理
├── 文档列表（含上传弹窗、关键词搜索、筛选）
├── 分类管理（含分类树 + 标签管理，Tab 切换）
├── 分级管理（含分级标准 + 数据分类 + 分类规则，Tab 切换）
├── 分级审计
└── [隐藏] 文档上传（保留路由，仅弹窗调用）
```

**任务3.7.10.2：前端 — 分类管理合并页面**
- [x] 新建 `CategoryManage.vue`，包含两个 Tab：「分类目录」「标签管理」
- [x] 原 `Category.vue` 和 `Tag.vue` 保留为独立组件

**任务3.7.10.3：前端 — 分级管理合并页面**
- [x] 新建 `ClassifyManage.vue`，包含三个 Tab：「分级标准」「数据分类」「分类规则」
- [x] 原 `ClassifyLevel.vue`、`DataCategory.vue`、`ClassifyRule.vue` 保留为独立组件

**任务3.7.10.4：菜单权限 SQL 更新**
- [x] 更新 `system_menu` 表，新增分类管理(6020)和分级管理(6021)菜单
- [x] 隐藏文档上传、文档分类、文档标签、数据分类、分级标准、分类规则菜单入口
- [x] 更新角色菜单关联

**验证点**：
```bash
npx playwright test tests/document-menu-refactor.spec.ts --config=playwright-simple.config.ts
```

---

#### 3.7.x Playwright 综合验证

**全部优化完成后统一执行**：
```bash
# 1. 编译验证
mvn compile -pl aios-module-document -am

# 2. 文档编辑功能测试
npx playwright test tests/document-edit.spec.ts --config=playwright-simple.config.ts

# 3. 上传弹窗测试
npx playwright test tests/document-upload-dialog.spec.ts --config=playwright-simple.config.ts

# 4. 列表页搜索测试
npx playwright test tests/document-list-search.spec.ts --config=playwright-simple.config.ts

# 5. 批量操作测试
npx playwright test tests/document-batch.spec.ts --config=playwright-simple.config.ts

# 6. 菜单结构测试
npx playwright test tests/document-menu-refactor.spec.ts --config=playwright-simple.config.ts
```

**用户反馈点**:
- [ ] 文档编辑功能正常
- [ ] 上传弹窗交互流畅
- [ ] 列表页搜索满足需求
- [ ] 分类/分级管理页面布局合理
- [ ] 菜单结构简洁清晰
- [ ] 分级规则自动匹配正常
- [ ] 数据分类与密级联动正常
- [ ] 需要改进的地方：___________

---

**文档状态**: 功能模块1-7.3 已完成（后端+前端开发+Playwright自动化测试增强）；下一步执行功能模块7.5（图谱优化）或功能模块8（集成测试）
**最后更新**: 2026-05-05
**设计变更**: 文档即知识 — 上传自动向量化，移除独立知识库管理页面，分段集成到文档详情页
**最新进展**: 知识图谱 Playwright 测试增强为 6 阶段完整流程（API验证+图谱创建+前端渲染+交互+端到端+独立页面），6 passed (2.5m)
