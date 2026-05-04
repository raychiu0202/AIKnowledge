# 企业级 AI 知识库管理平台 - 接口设计文档（合并版）

**版本**：1.2
**日期**：2026-05-04
**基础URL**：http://localhost:48080/admin-api
**文档地址**：http://localhost:48080/doc.html
**认证方式**：Bearer Token (Sa-Token)

> **升级提示**：Spring Boot 3.x 升级已完成（2026-05-03），AI 模块已启用。知识库管理接口（`/admin-api/ai/knowledge/*`）待数据库表创建后可用。

**文档说明**：
- 本文档合并了AIOS系统管理API和AIknowledgeDocs知识库业务API
- 前端开发时请严格按照本文档定义的接口进行对接
- 如需调整接口设计，请先更新本文档，再前后端同步实现

---

## 1. 接口规范

### 1.1 通用规范

**协议**：HTTP/1.1 + HTTPS（生产环境）
**数据格式**：JSON
**字符编码**：UTF-8
**时间格式**：ISO 8601 (`yyyy-MM-dd'T'HH:mm:ss.SSSZ`)
**时区**：UTC

### 1.2 统一响应结构

```json
{
  "code": 0,
  "msg": "success",
  "data": {}
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| code | int | 状态码，0 表示成功，非 0 表示失败 |
| msg | string | 响应消息 |
| data | object/array | 响应数据 |

### 1.3 状态码定义

| code | msg | 说明 |
|------|-----|------|
| 0 | success | 成功 |
| 401 | 未认证 | 未登录或 Token 无效 |
| 403 | 无权限 | 没有访问权限 |
| 404 | 资源不存在 | 请求的资源不存在 |
| 500 | 服务器错误 | 服务器内部错误 |
| 1001 | 参数错误 | 请求参数不合法 |
| 1002 | 用户名已存在 | 用户名已存在，不能重复创建 |
| 1003 | 邮箱已存在 | 邮箱已存在 |
| 1004 | 手机号已存在 | 手机号已存在 |
| 1005 | 文件上传失败 | 文件上传失败 |
| 1006 | 文件类型不支持 | 不支持的文件类型 |
| 1007 | AI 服务不可用 | AI 服务暂时不可用 |
| 1008 | 搜索服务异常 | 搜索服务异常 |

### 1.4 分页参数

```json
{
  "pageNum": 1,
  "pageSize": 20
}
```

- pageNum：页码，从 1 开始
- pageSize：每页大小，默认 20，最大 100

### 1.5 分页响应

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "total": 100,
    "list": [],
    "pageNum": 1,
    "pageSize": 20
  }
}
```

### 1.6 认证方式

**Bearer Token 认证**

在请求头中添加：
```
Authorization: Bearer <token>
```

---

## 2. 认证模块（auth）

### 2.1 用户登录

**接口**：`POST /system/auth/login`

**请求头**：
```
Content-Type: application/json
```

**请求参数**：
```json
{
  "username": "admin",
  "password": "admin123",
  "uuid": "captcha_uuid",
  "code": "1234"
}
```

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "token": "satoken_eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": 1,
    "username": "admin",
    "nickName": "管理员",
    "avatar": "https://example.com/avatar.jpg",
    "deptId": 103,
    "deptName": "技术部",
    "roles": ["admin"],
    "permissions": ["*:*:*"]
  }
}
```

### 2.2 用户登出

**接口**：`POST /system/auth/logout`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": null
}
```

### 2.3 获取当前用户信息

**接口**：`GET /system/auth/get-permission-info`

**请求头**：
```
Authorization: Bearer <token>
```

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "user": {
      "id": 1,
      "username": "admin",
      "nickname": "管理员",
      "avatar": "https://example.com/avatar.jpg",
      "deptId": 103,
      "deptName": "技术部"
    },
    "roles": ["admin"],
    "permissions": ["system:user:list", "system:user:create"],
    "menus": [
      {
        "id": 1,
        "name": "系统管理",
        "path": "/system",
        "component": "Layout",
        "redirect": "/system/user",
        "meta": {
          "title": "系统管理",
          "icon": "system",
          "noCache": false
        },
        "children": []
      }
    ]
  }
}
```

### 2.4 修改密码

**接口**：`PUT /system/auth/update-password`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "oldPassword": "admin123",
  "newPassword": "newpass123"
}
```

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": null
}
```

### 2.5 获取验证码

**接口**：`GET /system/captcha/image`

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "uuid": "123456789",
    "img": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUg..."
  }
}
```

---

## 3. 系统管理模块（system）

### 3.1 用户管理

#### 3.1.1 获取用户列表

**接口**：`GET /system/user/page`

**请求头**：
```
Authorization: Bearer <token>
```

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | Integer | 否 | 页码，默认 1 |
| pageSize | Integer | 否 | 每页大小，默认 10 |
| username | String | 否 | 用户名 |
| nickname | String | 否 | 昵称 |
| deptId | Long | 否 | 部门 ID |
| status | Integer | 否 | 状态（0正常 1停用） |
| createTime | String[] | 否 | 创建时间范围 |

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "total": 100,
    "list": [
      {
        "id": 1,
        "username": "admin",
        "nickname": "管理员",
        "deptId": 103,
        "deptName": "技术部",
        "postIds": [1],
        "email": "admin@example.com",
        "mobile": "13800138000",
        "sex": 1,
        "avatar": "https://example.com/avatar.jpg",
        "status": 0,
        "loginDate": "2026-04-25 10:00:00",
        "createTime": "2026-01-01 12:00:00"
      }
    ]
  }
}
```

#### 3.1.2 获取用户详情

**接口**：`GET /system/user/get/{id}`

**请求头**：
```
Authorization: Bearer <token>
```

**路径参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 用户 ID |

#### 3.1.3 新增用户

**接口**：`POST /system/user/create`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "username": "zhangsan",
  "password": "test123",
  "nickname": "张三",
  "deptId": 103,
  "postIds": [1],
  "email": "zhangsan@example.com",
  "mobile": "13900139000",
  "sex": 1,
  "status": 0,
  "remark": "测试用户"
}
```

#### 3.1.4 修改用户

**接口**：`PUT /system/user/update`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "id": 100,
  "nickname": "张三丰",
  "deptId": 104,
  "email": "zhangsanfeng@example.com",
  "mobile": "13900139001",
  "status": 0
}
```

#### 3.1.5 删除用户

**接口**：`DELETE /system/user/delete`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "ids": [100, 101]
}
```

#### 3.1.6 导出用户

**接口**：`GET /system/user/export-excel`

**请求头**：
```
Authorization: Bearer <token>
```

**响应**：Excel 文件流

#### 3.1.7 获取导入模板

**接口**：`GET /system/user/get-import-template`

**响应**：Excel 模板文件流

#### 3.1.8 导入用户

**接口**：`POST /system/user/import`

**请求头**：
```
Content-Type: multipart/form-data
Authorization: Bearer <token>
```

**请求参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| file | File | 是 | Excel 文件 |
| updateSupport | Boolean | 否 | 是否更新支持，默认 false |

### 3.2 角色管理

#### 3.2.1 获取角色列表

**接口**：`GET /system/role/page`

**请求头**：
```
Authorization: Bearer <token>
```

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | Integer | 否 | 页码，默认 1 |
| pageSize | Integer | 否 | 每页大小，默认 10 |
| name | String | 否 | 角色名称 |
| code | String | 否 | 角色编码 |
| status | Integer | 否 | 状态（0正常 1停用） |
| createTime | String[] | 否 | 创建时间范围 |

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "total": 10,
    "list": [
      {
        "id": 1,
        "name": "超级管理员",
        "code": "super_admin",
        "sort": 0,
        "dataScope": 1,
        "dataScopeDeptIds": [],
        "status": 0,
        "type": 1,
        "remark": "超级管理员",
        "createTime": "2026-01-01 10:00:00"
      }
    ]
  }
}
```

#### 3.2.2 获取角色详情

**接口**：`GET /system/role/get/{id}`

#### 3.2.3 新增角色

**接口**：`POST /system/role/create`

**请求参数**：
```json
{
  "name": "测试角色",
  "code": "test",
  "sort": 1,
  "dataScope": 1,
  "status": 0,
  "remark": "测试角色"
}
```

#### 3.2.4 修改角色

**接口**：`PUT /system/role/update`

**请求参数**：
```json
{
  "id": 100,
  "name": "测试角色修改",
  "code": "test",
  "sort": 2,
  "status": 0
}
```

#### 3.2.5 删除角色

**接口**：`DELETE /system/role/delete`

**请求参数**：
```json
{
  "ids": [100, 101]
}
```

#### 3.2.6 获取所有角色列表

**接口**：`GET /system/role/simple-list`

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": [
    {
      "id": 1,
      "name": "超级管理员",
      "code": "super_admin"
    },
    {
      "id": 2,
      "name": "普通用户",
      "code": "user"
    }
  ]
}
```

### 3.3 菜单管理

#### 3.3.1 获取菜单列表

**接口**：`GET /system/menu/list`

**请求头**：
```
Authorization: Bearer <token>
```

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| name | String | 否 | 菜单名称 |
| status | Integer | 否 | 状态（0正常 1停用） |

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": [
    {
      "id": 1,
      "name": "系统管理",
      "permission": "",
      "type": 1,
      "sort": 10,
      "parentId": 0,
      "path": "system",
      "icon": "system",
      "component": "",
      "componentName": "",
      "status": 0,
      "visible": true,
      "keepAlive": true,
      "alwaysShow": true,
      "creator": "",
      "createTime": "2026-01-01 10:00:00",
      "children": []
    }
  ]
}
```

#### 3.3.2 获取菜单详情

**接口**：`GET /system/menu/get/{id}`

#### 3.3.3 新增菜单

**接口**：`POST /system/menu/create`

**请求参数**：
```json
{
  "name": "测试菜单",
  "permission": "test:list",
  "type": 2,
  "sort": 1,
  "parentId": 1,
  "path": "test",
  "icon": "test",
  "component": "test/index",
  "status": 0
}
```

#### 3.3.4 修改菜单

**接口**：`PUT /system/menu/update`

**请求参数**：
```json
{
  "id": 100,
  "name": "测试菜单修改",
  "permission": "test:list",
  "sort": 2
}
```

#### 3.3.5 删除菜单

**接口**：`DELETE /system/menu/delete/{id}`

### 3.4 部门管理

#### 3.4.1 获取部门列表

**接口**：`GET /system/dept/list`

**请求头**：
```
Authorization: Bearer <token>
```

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| name | String | 否 | 部门名称 |
| status | Integer | 否 | 状态（0正常 1停用） |

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": [
    {
      "id": 100,
      "name": "技术部",
      "parentId": 0,
      "sort": 0,
      "leaderUserId": 1,
      "phone": "13800138000",
      "email": "tech@example.com",
      "status": 0,
      "createTime": "2026-01-01 10:00:00",
      "children": []
    }
  ]
}
```

#### 3.4.2 获取部门详情

**接口**：`GET /system/dept/get/{id}`

#### 3.4.3 新增部门

**接口**：`POST /system/dept/create`

**请求参数**：
```json
{
  "name": "测试部门",
  "parentId": 100,
  "sort": 1,
  "leaderUserId": 1,
  "phone": "13800138001",
  "email": "test@example.com",
  "status": 0
}
```

#### 3.4.4 修改部门

**接口**：`PUT /system/dept/update`

**请求参数**：
```json
{
  "id": 101,
  "name": "测试部门修改",
  "parentId": 100,
  "sort": 2
}
```

#### 3.4.5 删除部门

**接口**：`DELETE /system/dept/delete/{id}`

---

## 4. 文档管理模块（doc）

### 4.1 上传文档

**接口**：`POST /doc/upload`

**请求头**：
```
Content-Type: multipart/form-data
Authorization: Bearer <token>
```

**请求参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| file | File | 是 | 文件对象 |
| categoryId | Long | 否 | 分类 ID |
| tags | String | 否 | 标签，多个用逗号分隔 |
| secretLevel | Integer | 否 | 密级，默认 1 |

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "id": 1001,
    "name": "产品手册.pdf",
    "type": "pdf",
    "size": 2048576,
    "minioPath": "docs/2026/04/25/xxx.pdf",
    "previewPath": "docs/2026/04/25/xxx_preview.html",
    "version": "1.0",
    "secretLevel": 1,
    "categoryId": 10,
    "categoryName": "产品文档",
    "tags": ["产品", "手册"],
    "uploaderId": 1,
    "uploaderName": "管理员",
    "uploadTime": "2026-04-25 10:00:00",
    "md5": "d41d8cd98f00b204e9800998ecf8427e",
    "status": 1
  }
}
```

### 4.2 获取文档详情

**接口**：`GET /doc/get/{id}`

**请求头**：
```
Authorization: Bearer <token>
```

**路径参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 文档 ID |

### 4.3 下载文档

**接口**：`GET /doc/download/{id}`

**请求头**：
```
Authorization: Bearer <token>
```

**响应**：文件流（binary）

### 4.4 预览文档

**接口**：`GET /doc/preview/{id}`

**请求头**：
```
Authorization: Bearer <token>
```

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| format | String | 否 | 返回格式：html（默认）、text |

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "content": "<html>...</html>",
    "format": "html"
  }
}
```

### 4.5 更新文档

**接口**：`PUT /doc/update`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "id": 1001,
  "name": "产品手册 v2.0.pdf",
  "categoryId": 11,
  "tags": ["产品", "手册", "v2.0"],
  "secretLevel": 2
}
```

### 4.6 删除文档

**接口**：`DELETE /doc/delete/{id}`

**请求头**：
```
Authorization: Bearer <token>
```

### 4.7 获取文档版本列表

**接口**：`GET /doc/version/list/{docId}`

**请求头**：
```
Authorization: Bearer <token>
```

### 4.8 查询文档列表

**接口**：`GET /doc/page`

**请求头**：
```
Authorization: Bearer <token>
```

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | Integer | 否 | 页码，默认 1 |
| pageSize | Integer | 否 | 每页大小，默认 20 |
| keyword | String | 否 | 关键词 |
| categoryId | Long | 否 | 分类 ID |
| tags | String | 否 | 标签，多个用逗号分隔 |
| secretLevel | Integer | 否 | 密级 |
| uploaderId | Long | 否 | 上传者 ID |
| startTime | String | 否 | 开始时间 |
| endTime | String | 否 | 结束时间 |

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "total": 100,
    "list": [
      {
        "id": 1001,
        "name": "产品手册.pdf",
        "type": "pdf",
        "size": 2048576,
        "version": "1.0",
        "secretLevel": 1,
        "categoryId": 10,
        "categoryName": "产品文档",
        "tags": ["产品", "手册"],
        "uploaderId": 1,
        "uploaderName": "管理员",
        "uploadTime": "2026-04-25 10:00:00"
      }
    ]
  }
}
```

### 4.9 批量删除文档

**接口**：`DELETE /doc/delete-batch`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "ids": [1001, 1002, 1003]
}
```

---

## 5. 数据分类分级管理模块（classify）

### 5.1 查询分级标准列表

**接口**：`GET /classify/level/list`

**请求头**：
```
Authorization: Bearer <token>
```

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| status | Integer | 否 | 状态过滤（0启用 1停用） |

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": [
    {
      "id": 1,
      "name": "公开",
      "code": "public",
      "level": 1,
      "description": "可对外公开的一般性数据",
      "protectionMeasures": {
        "encryptAtRest": false,
        "encryptInTransit": true,
        "auditAccess": false,
        "allowDownload": true,
        "allowPreview": true,
        "watermark": false
      },
      "color": "#52c41a",
      "icon": "ep:unlock",
      "status": 0,
      "sort": 1
    }
  ]
}
```

### 5.2 创建分级标准

**接口**：`POST /classify/level/create`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "name": "敏感",
  "code": "sensitive",
  "level": 3,
  "description": "包含敏感信息的数据",
  "protectionMeasures": {
    "encryptAtRest": true,
    "encryptInTransit": true,
    "auditAccess": true,
    "allowDownload": false,
    "allowPreview": true,
    "watermark": true
  },
  "color": "#faad14",
  "icon": "ep:warning",
  "sort": 3
}
```

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": 3
}
```

### 5.3 更新分级标准

**接口**：`PUT /classify/level/update`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "id": 3,
  "name": "敏感",
  "description": "包含敏感信息的数据，泄露后会造成较大损失",
  "protectionMeasures": {
    "encryptAtRest": true,
    "encryptInTransit": true,
    "auditAccess": true,
    "allowDownload": false,
    "allowPreview": true,
    "watermark": true
  },
  "color": "#faad14"
}
```

### 5.4 删除分级标准

**接口**：`DELETE /classify/level/delete`

**请求参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 分级标准 ID |

### 5.5 查询分类分级规则列表

**接口**：`GET /classify/rule/page`

**请求头**：
```
Authorization: Bearer <token>
```

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | Integer | 否 | 页码，默认 1 |
| pageSize | Integer | 否 | 每页大小，默认 20 |
| name | String | 否 | 规则名称（模糊搜索） |
| ruleType | String | 否 | 规则类型过滤 |
| levelId | Long | 否 | 分级等级过滤 |
| status | Integer | 否 | 状态过滤 |

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "total": 10,
    "list": [
      {
        "id": 1,
        "name": "含机密关键词自动标记为重要",
        "categoryId": null,
        "levelId": 4,
        "levelName": "重要",
        "ruleType": "keyword",
        "ruleConfig": {
          "keywords": ["机密", "绝密", "内部资料"],
          "matchMode": "any"
        },
        "priority": 10,
        "description": "文档内容含机密类关键词时自动建议标记为重要等级",
        "status": 0,
        "createTime": "2026-05-01 10:00:00"
      }
    ]
  }
}
```

### 5.6 创建分类分级规则

**接口**：`POST /classify/rule/create`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "name": "含身份证号标记为敏感",
  "categoryId": null,
  "levelId": 3,
  "ruleType": "regex",
  "ruleConfig": {
    "pattern": "\\b\\d{17}[\\dXx]\\b",
    "description": "身份证号"
  },
  "priority": 20,
  "description": "文档内容包含身份证号时自动建议标记为敏感等级"
}
```

### 5.7 更新分类分级规则

**接口**：`PUT /classify/rule/update`

**请求参数**：
```json
{
  "id": 1,
  "name": "含机密关键词自动标记为重要",
  "levelId": 4,
  "ruleConfig": {
    "keywords": ["机密", "绝密", "内部资料", "仅限内部"],
    "matchMode": "any"
  },
  "priority": 15,
  "status": 0
}
```

### 5.8 删除分类分级规则

**接口**：`DELETE /classify/rule/delete`

**请求参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 规则 ID |

### 5.9 AI 辅助分级建议

**接口**：`POST /classify/suggest`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "targetType": "document",
  "targetId": 1001
}
```

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "suggestedLevelId": 3,
    "suggestedLevelName": "敏感",
    "confidence": 0.85,
    "reason": "文档内容包含身份证号码等个人敏感信息",
    "matchedRules": [
      {
        "ruleId": 2,
        "ruleName": "含身份证号标记为敏感",
        "matchDetail": "在第3页发现身份证号匹配"
      }
    ]
  }
}
```

### 5.10 对文档应用分级

**接口**：`POST /classify/document/apply`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "targetType": "document",
  "targetId": 1001,
  "levelId": 3,
  "classifyType": "manual",
  "remark": "文档包含个人敏感信息"
}
```

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "recordId": 1,
    "reviewStatus": 1,
    "message": "分级已应用"
  }
}
```

> **说明**：若 level >= 3（敏感及以上），`reviewStatus` 返回 0（待审核），需审批人审核通过后生效。

### 5.11 批量应用分级

**接口**：`POST /classify/document/batch-apply`

**请求参数**：
```json
{
  "targetType": "document",
  "targetIds": [1001, 1002, 1003],
  "levelId": 2,
  "classifyType": "manual"
}
```

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "successCount": 3,
    "failCount": 0,
    "results": [
      {"targetId": 1001, "success": true, "recordId": 1},
      {"targetId": 1002, "success": true, "recordId": 2},
      {"targetId": 1003, "success": true, "recordId": 3}
    ]
  }
}
```

### 5.12 分级审计日志查询

**接口**：`GET /classify/audit/page`

**请求头**：
```
Authorization: Bearer <token>
```

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | Integer | 否 | 页码，默认 1 |
| pageSize | Integer | 否 | 每页大小，默认 20 |
| operation | String | 否 | 操作类型过滤 |
| targetType | String | 否 | 目标类型过滤 |
| userId | Long | 否 | 操作用户过滤 |
| startTime | String | 否 | 开始时间 |
| endTime | String | 否 | 结束时间 |

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "total": 50,
    "list": [
      {
        "id": 1,
        "userId": 1,
        "username": "admin",
        "operation": "classify",
        "targetType": "document",
        "targetId": 1001,
        "targetName": "产品手册.pdf",
        "oldLevelName": null,
        "newLevelName": "敏感",
        "ip": "192.168.1.100",
        "detail": null,
        "createTime": "2026-05-01 10:30:00"
      }
    ]
  }
}
```

### 5.13 分级统计仪表盘

**接口**：`GET /classify/dashboard`

**请求头**：
```
Authorization: Bearer <token>
```

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "totalDocuments": 1000,
    "classifiedCount": 850,
    "unclassifiedCount": 150,
    "levelDistribution": [
      {"levelId": 1, "levelName": "公开", "count": 300, "percentage": 30.0},
      {"levelId": 2, "levelName": "内部", "count": 400, "percentage": 40.0},
      {"levelId": 3, "levelName": "敏感", "count": 100, "percentage": 10.0},
      {"levelId": 4, "levelName": "重要", "count": 40, "percentage": 4.0},
      {"levelId": 5, "levelName": "核心", "count": 10, "percentage": 1.0}
    ],
    "pendingReviewCount": 5,
    "recentClassifyCount": 20
  }
}
```

---

## 6. 智能搜索模块（search）

> **设计变更**：搜索模块升级为统一智能搜索入口，一次请求同时返回 AI 回答（基于知识库向量检索）和文档列表（基于 ES 关键词检索）。

### 6.1 统一智能搜索（推荐使用）

**接口**：`POST /document/search/smart`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "keyword": "年假怎么休？",
  "categoryIds": [10, 11],
  "tags": [],
  "secretLevel": null,
  "dataCategoryId": null,
  "pageNum": 1,
  "pageSize": 20
}
```

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "aiAnswer": {
      "answer": "根据《员工手册》第三章，入职满一年可享受带薪休假，工龄1-5年享5天...",
      "references": [
        {
          "docId": 1001,
          "title": "员工手册 v2.0",
          "segmentId": 12,
          "segmentContent": "第三章 考勤管理 第十条...",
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
          "categoryName": "规章制度",
          "tags": ["人事"],
          "secretLevel": 2,
          "uploadTime": "2026-04-25 10:00:00",
          "score": 0.95
        }
      ]
    }
  }
}
```

**说明**：
- `aiAnswer`：条件返回，仅当知识库有匹配结果时返回（相似度 >= 阈值）
- `documents`：ES 关键词检索结果，始终返回
- 用户无需区分使用哪种搜索技术，统一入口

### 6.2 关键词搜索（内部接口）

**接口**：`POST /search/keyword`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "keyword": "性能优化",
  "categoryIds": [10, 11],
  "tags": ["优化"],
  "secretLevel": 1,
  "pageNum": 1,
  "pageSize": 20
}
```

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "total": 50,
    "list": [
      {
        "docId": 1001,
        "title": "系统性能优化指南",
        "content": "本文档介绍了系统性能优化的方法和技巧...",
        "highlight": "<em>性能优化</em>的方法和技巧",
        "categoryName": "技术文档",
        "tags": ["优化"],
        "secretLevel": 1,
        "uploadTime": "2026-04-25 10:00:00",
        "score": 0.95
      }
    ]
  }
}
```

### 6.2 语义搜索

**接口**：`POST /search/semantic`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "query": "如何提高系统性能",
  "categoryIds": [10, 11],
  "secretLevel": 1,
  "pageNum": 1,
  "pageSize": 20
}
```

### 6.3 混合搜索

**接口**：`POST /search/mixed`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "keyword": "性能优化",
  "query": "如何提高系统性能",
  "alpha": 0.7,
  "categoryIds": [10, 11],
  "tags": ["优化"],
  "secretLevel": 1,
  "pageNum": 1,
  "pageSize": 20
}
```

### 6.4 同步索引

**接口**：`POST /search/sync`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "syncType": "full",
  "docIds": [1001, 1002]
}
```

### 6.5 搜索历史

**接口**：`GET /search/history`

**请求头**：
```
Authorization: Bearer <token>
```

---

## 7. AI 问答模块（ai）

### 7.1 普通对话

**接口**：`POST /ai/chat`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "message": "你好",
  "model": "qwen2:7b",
  "temperature": 0.7,
  "maxTokens": 1000
}
```

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "message": "你好！有什么可以帮助你的吗？",
    "model": "qwen2:7b",
    "usage": {
      "promptTokens": 10,
      "completionTokens": 20,
      "totalTokens": 30
    },
    "timestamp": "2026-04-25 10:00:00"
  }
}
```

### 7.2 RAG 问答

**接口**：`POST /ai/rag`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "question": "如何配置产品 X 的告警阈值？",
  "topK": 5,
  "categoryIds": [10, 11],
  "model": "qwen2:7b",
  "temperature": 0.7
}
```

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "answer": "根据《产品 X 配置指南》第 3.2 节，告警阈值配置步骤如下...",
    "references": [
      {
        "docId": 1001,
        "title": "产品 X 配置指南",
        "chunkId": 5001,
        "chunkContent": "告警阈值位于设置->告警->阈值范围...",
        "similarity": 0.95,
        "page": 32
      }
    ],
    "model": "qwen2:7b",
    "usage": {
      "promptTokens": 500,
      "completionTokens": 300,
      "totalTokens": 800
    }
  }
}
```

### 7.3 智能推荐

**接口**：`POST /ai/recommend`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "strategy": "userBehavior",
  "docId": 1001,
  "topN": 10
}
```

### 7.4 手动触发切片和向量化

**接口**：`POST /ai/chunk/refresh`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "docIds": [1001, 1002],
  "force": false
}
```

### 7.5 获取模型列表

**接口**：`GET /ai/models`

**请求头**：
```
Authorization: Bearer <token>
```

### 7.6 健康检查

**接口**：`GET /ai/health`

**请求头**：
```
Authorization: Bearer <token>
```

### 7.7 对话历史

**接口**：`GET /ai/chat/history`

**请求头**：
```
Authorization: Bearer <token>
```

---

## 7.8 文档分段管理（集成到文档管理模块）

> **设计理念：文档即知识**。文档发布后自动分段向量化，分段管理集成到文档详情页，无需独立的知识库管理界面。

### 7.8.1 分段查看与管理

| 接口 | 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|------|
| 获取文档分段列表 | GET | `/document/document/segments` | `document:document:query` | 获取指定文档的分段列表 |
| 编辑分段 | PUT | `/document/document/segment/update` | `document:document:update` | 编辑分段内容 |
| 更新分段状态 | PUT | `/document/document/segment/status` | `document:document:update` | 启用/禁用分段 |

**获取文档分段列表请求**：
```
GET /document/document/segments?documentId=1&pageNum=1&pageSize=20
```

**响应参数**：
```json
{
  "code": 0,
  "data": {
    "total": 8,
    "list": [
      {
        "id": 1,
        "documentId": 1,
        "content": "第一章 总则 第一条 为规范公司管理...",
        "tokens": 780,
        "status": 0,
        "createTime": "2026-05-04 10:00:00"
      }
    ],
    "vectorizationStatus": "COMPLETED"
  }
}
```

### 7.8.2 自动向量化机制（内部调用）

以下流程由系统自动执行，无需前端调用：

- 文档发布（草稿→已发布）→ 自动创建分段 → 调用向量模型 → 存储向量
- 文档编辑 → 重新分段向量化
- 文档删除 → 级联删除分段和向量
- 文档取消发布（已发布→草稿）→ 删除分段和向量

---

## 8. 知识图谱模块（graph）

### 8.1 查询节点邻居

**接口**：`GET /graph/node/{id}/neighbors`

**请求头**：
```
Authorization: Bearer <token>
```

**路径参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 节点 ID |

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| depth | Integer | 否 | 深度，默认 1，最大 3 |

### 8.2 查询最短路径

**接口**：`POST /graph/path`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "fromId": 1001,
  "toId": 2001,
  "maxDepth": 5
}
```

### 8.3 添加关系

**接口**：`POST /graph/relation`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "fromId": 1001,
  "toId": 2001,
  "relationType": "REFERENCES",
  "properties": {
    "page": 10
  }
}
```

### 8.4 图谱可视化数据

**接口**：`GET /graph/visualization`

**请求头**：
```
Authorization: Bearer <token>
```

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| label | String | 否 | 节点标签过滤 |
| limit | Integer | 否 | 返回数量，默认 100 |

### 8.5 图谱搜索

**接口**：`POST /graph/search`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "keyword": "产品 X",
  "nodeLabels": ["Document", "Product"],
  "limit": 20
}
```

---

## 9. 管理后台模块（admin）

### 9.1 仪表盘统计

**接口**：`GET /admin/dashboard`

**请求头**：
```
Authorization: Bearer <token>
```

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "statistics": {
      "totalDocs": 10000,
      "totalUsers": 500,
      "totalQuestions": 50000,
      "todayUploadDocs": 100,
      "todayQuestions": 500
    },
    "trends": {
      "docsTrend": [80, 90, 100, 95, 110, 120, 100],
      "questionsTrend": [400, 450, 500, 480, 520, 550, 500]
    },
    "topTags": [
      {"name": "产品", "count": 2000},
      {"name": "技术", "count": 1500}
    ]
  }
}
```

### 9.2 系统状态

**接口**：`GET /admin/system/status`

**请求头**：
```
Authorization: Bearer <token>
```

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "services": [
      {
        "name": "MySQL",
        "status": "healthy",
        "version": "8.0.45"
      },
      {
        "name": "Redis",
        "status": "healthy",
        "version": "8.6.2"
      },
      {
        "name": "Elasticsearch",
        "status": "healthy",
        "version": "8.8.2"
      },
      {
        "name": "Ollama",
        "status": "healthy",
        "model": "qwen2:7b"
      }
    ]
  }
}
```

### 9.3 审计日志

**接口**：`GET /admin/audit-log/page`

**请求头**：
```
Authorization: Bearer <token>
```

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | Integer | 否 | 页码，默认 1 |
| pageSize | Integer | 否 | 每页大小，默认 20 |
| userId | Long | 否 | 用户 ID |
| username | String | 否 | 用户名 |
| operation | String | 否 | 操作类型 |
| result | String | 否 | 结果：success、failure |
| startTime | String | 否 | 开始时间 |
| endTime | String | 否 | 结束时间 |

### 9.4 系统配置

#### 9.4.1 获取系统配置

**接口**：`GET /admin/config/get`

**请求头**：
```
Authorization: Bearer <token>
```

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "ai": {
      "defaultModel": "qwen2:7b",
      "temperature": 0.7,
      "maxTokens": 1000,
      "rag": {
        "topK": 5,
        "minSimilarity": 0.7
      }
    },
    "search": {
      "defaultEngine": "elasticsearch",
      "mixedSearch": {
        "defaultAlpha": 0.7
      }
    },
    "upload": {
      "maxFileSize": 104857600,
      "allowedTypes": ["pdf", "doc", "docx", "xls", "xlsx", "txt"]
    },
    "security": {
      "jwtExpireSeconds": 7200,
      "maxLoginAttempts": 5
    }
  }
}
```

#### 9.4.2 更新系统配置

**接口**：`PUT /admin/config/update`

**请求头**：
```
Content-Type: application/json
Authorization: Bearer <token>
```

**请求参数**：
```json
{
  "ai": {
    "defaultModel": "qwen2:7b",
    "temperature": 0.8,
    "maxTokens": 1500
  },
  "search": {
    "defaultEngine": "elasticsearch"
  }
}
```

---

## 10. 文件管理模块（infra/file）

### 10.1 文件上传

**接口**：`POST /infra/file/upload`

**请求头**：
```
Content-Type: multipart/form-data
Authorization: Bearer <token>
```

**请求参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| file | File | 是 | 文件对象 |

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "url": "/api/files/20260428/123456.pdf",
    "name": "123456.pdf",
    "size": 1024000,
    "type": "application/pdf"
  }
}
```

### 10.2 文件下载

**接口**：`GET /infra/file/download/{path}`

**请求头**：
```
Authorization: Bearer <token>
```

**响应**：文件流（binary）

---

## 11. 监控管理模块（monitor）

### 11.1 获取在线用户

**接口**：`GET /monitor/online/page`

**请求头**：
```
Authorization: Bearer <token>
```

### 11.2 强退用户

**接口**：`DELETE /monitor/online/kickout/{token}`

**请求头**：
```
Authorization: Bearer <token>
```

### 11.3 获取操作日志

**接口**：`GET /monitor/oper-log/page`

**请求头**：
```
Authorization: Bearer <token>
```

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | Integer | 否 | 页码，默认 1 |
| pageSize | Integer | 否 | 每页大小，默认 20 |
| username | String | 否 | 用户名 |
| module | String | 否 | 模块标题 |
| businessType | Integer | 否 | 业务类型 |
| status | Integer | 否 | 操作状态（0正常 1异常） |
| startTime | String | 否 | 开始时间 |
| endTime | String | 否 | 结束时间 |

### 11.4 获取登录日志

**接口**：`GET /monitor/login-log/page`

**请求头**：
```
Authorization: Bearer <token>
```

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | Integer | 否 | 页码，默认 1 |
| pageSize | Integer | 否 | 每页大小，默认 20 |
| username | String | 否 | 用户名 |
| status | Integer | 否 | 登录状态（0成功 1失败） |
| startTime | String | 否 | 开始时间 |
| endTime | String | 否 | 结束时间 |

---

## 12. 字典管理模块（system/dict）

### 12.1 获取字典类型列表

**接口**：`GET /system/dict-type/page`

**请求头**：
```
Authorization: Bearer <token>
```

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | Integer | 否 | 页码，默认 1 |
| pageSize | Integer | 否 | 每页大小，默认 10 |
| name | String | 否 | 字典名称 |
| type | String | 否 | 字典类型 |
| status | Integer | 否 | 状态（0正常 1停用） |

### 12.2 获取字典数据列表

**接口**：`GET /system/dict-data/page`

**请求头**：
```
Authorization: Bearer <token>
```

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | Integer | 否 | 页码，默认 1 |
| pageSize | Integer | 否 | 每页大小，默认 10 |
| dictType | String | 是 | 字典类型 |
| label | String | 否 | 字典标签 |
| status | Integer | 否 | 状态（0正常 1停用） |

### 12.3 根据字典类型获取字典数据

**接口**：`GET /system/dict-data/simple-list`

**请求头**：
```
Authorization: Bearer <token>
```

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| type | String | 是 | 字典类型 |

**响应参数**：
```json
{
  "code": 0,
  "msg": "success",
  "data": [
    {
      "value": "0",
      "label": "正常",
      "colorType": "success"
    },
    {
      "value": "1",
      "label": "停用",
      "colorType": "danger"
    }
  ]
}
```

---

## 13. WebSocket 接口（实时通知）

### 13.1 连接

**连接地址**：`ws://localhost:48080/ws`

**连接参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| token | String | 是 | JWT Token |

### 13.2 消息格式

**服务器推送消息**：
```json
{
  "type": "upload_progress",
  "data": {
    "docId": 1001,
    "progress": 75,
    "status": "processing"
  },
  "timestamp": 1680000000000
}
```

**消息类型**：
| 类型 | 说明 |
|------|------|
| upload_progress | 上传进度 |
| chunk_complete | 切片完成 |
| embedding_complete | 向量化完成 |
| rag_complete | RAG 问答完成 |
| system_notice | 系统通知 |

---

## 14. 接口调用示例

### 14.1 使用curl调用示例

```bash
# 用户登录
curl -X POST "http://localhost:48080/admin-api/system/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123",
    "uuid": "captcha_uuid",
    "code": "1234"
  }'

# 获取用户列表
curl -X GET "http://localhost:48080/admin-api/system/user/page?pageNum=1&pageSize=10" \
  -H "Authorization: Bearer {token}"

# 上传文档
curl -X POST "http://localhost:48080/admin-api/doc/upload" \
  -H "Authorization: Bearer {token}" \
  -F "file=@/path/to/document.pdf" \
  -F "categoryId=10" \
  -F "tags=产品,手册"

# RAG 问答
curl -X POST "http://localhost:48080/admin-api/ai/rag" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {token}" \
  -d '{
    "question": "如何配置产品 X 的告警阈值？",
    "topK": 5,
    "model": "qwen2:7b"
  }'
```

### 14.2 使用JavaScript调用示例

```javascript
// 用户登录
async function login(username, password, uuid, code) {
  const response = await fetch('/admin-api/system/auth/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ username, password, uuid, code })
  });
  const result = await response.json();
  return result;
}

// 获取用户列表
async function getUsers(token, pageNum = 1, pageSize = 10) {
  const response = await fetch(`/admin-api/system/user/page?pageNum=${pageNum}&pageSize=${pageSize}`, {
    method: 'GET',
    headers: {
      'Authorization': `Bearer ${token}`
    }
  });
  const result = await response.json();
  return result;
}

// 上传文档
async function uploadDocument(token, file, categoryId, tags) {
  const formData = new FormData();
  formData.append('file', file);
  formData.append('categoryId', categoryId);
  formData.append('tags', tags);
  
  const response = await fetch('/admin-api/doc/upload', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`
    },
    body: formData
  });
  const result = await response.json();
  return result;
}

// RAG 问答
async function ragQuestion(token, question, topK = 5) {
  const response = await fetch('/admin-api/ai/rag', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({ question, topK })
  });
  const result = await response.json();
  return result;
}
```

---

## 15. 附录

### 15.1 HTTP 方法说明

| 方法 | 说明 | 幂等性 |
|------|------|--------|
| GET | 查询资源 | 是 |
| POST | 创建资源 | 否 |
| PUT | 更新资源 | 是 |
| DELETE | 删除资源 | 是 |
| PATCH | 部分更新 | 否 |

### 15.2 常见 Content-Type

| 类型 | 说明 |
|------|------|
| application/json | JSON 格式 |
| multipart/form-data | 文件上传 |
| application/x-www-form-urlencoded | 表单提交 |

### 15.3 请求头说明

| 请求头 | 说明 |
|--------|------|
| Authorization | 认证信息 |
| Content-Type | 内容类型 |
| Accept | 期望的响应类型 |
| User-Agent | 用户代理 |
| tenant-id | 租户 ID |

---

**文档维护说明**：
1. 本文档为接口设计规范，前后端开发必须严格遵循
2. 每次接口变更时必须先更新本文档，再进行代码实现
3. 新增接口时请及时补充到本文档
4. 废弃接口时请标记并说明替代方案
5. 保持本文档与实际 API 实现的一致性

**修订历史**：
- v1.0 (2026-04-28)：合并AIOS系统管理API和AIknowledgeDocs知识库业务API，创建统一的企业级AI知识库平台接口文档
