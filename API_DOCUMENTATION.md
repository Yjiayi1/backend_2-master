# 装修设计平台后端接口文档

## 项目概览

- **项目名称**: decoration-platform（装修设计平台）
- **技术栈**: Spring Boot 3.2.5 / Java 17 / MyBatis 3.0.3 / MySQL
- **服务端口**: 8080
- **认证方式**: JWT Bearer Token（24小时过期）
- **密码加密**: MD5 + 固定盐值

---

## 系统架构

### 请求处理流程

```
客户端请求 → CORS过滤 → AuthInterceptor（JWT校验 + 角色校验）→ Controller → Service → Mapper → MySQL
```

### 统一响应格式

```json
{
  "code": 0,        // 0=成功，非0=失败
  "message": "success",
  "data": {}        // 返回数据
}
```

### 分页响应格式

```json
{
  "list": [],
  "total": 100,
  "page": 1,
  "pageSize": 10
}
```

### 角色体系

| 角色 | 说明 |
|------|------|
| client | 业主/客户 |
| designer | 设计师 |
| team | 施工团队 |
| supervisor | 监理 |
| admin | 管理员 |

### 免认证接口

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/upload`

---

## 接口详情

### 1. 认证模块 AuthController (`/api/auth`)

#### 1.1 用户注册
- **POST** `/api/auth/register`
- **请求体**: `{phone, password, code, role}`
- **响应**: `{userId, token}`
- **流程**:
  1. 校验手机号唯一性
  2. MD5加盐加密密码
  3. 创建用户记录
  4. 根据角色创建 designer_profiles 或 team_profiles
  5. 生成JWT返回

#### 1.2 用户登录
- **POST** `/api/auth/login`
- **请求体**: `{phone, password}`
- **响应**: `{token, userId, role, nickname}`
- **流程**:
  1. 根据手机号查询用户
  2. 校验密码
  3. 校验账户状态为 active
  4. 生成JWT返回

#### 1.3 退出登录
- **POST** `/api/auth/logout`
- **需要认证**: 是
- **说明**: 当前为空实现，预留 Redis Token 失效逻辑

---

### 2. 用户模块 UserController (`/api/user`)

#### 2.1 修改密码
- **PUT** `/api/user/password`
- **请求体**: `{oldPassword, newPassword}`
- **流程**: 校验旧密码 → 更新为新密码

#### 2.2 获取个人资料
- **GET** `/api/user/profile`
- **响应**: User 对象（不含 passwordHash）

#### 2.3 更新个人资料
- **PUT** `/api/user/profile`
- **请求体**: `{nickname, avatar, gender, region}`

#### 2.4 获取收藏列表
- **GET** `/api/user/favorites?page=1&pageSize=10`
- **角色**: client
- **响应**: 分页的作品列表

#### 2.5 获取房屋信息
- **GET** `/api/user/house-profile`
- **角色**: client
- **响应**: HouseProfile 对象

#### 2.6 更新房屋信息
- **PUT** `/api/user/house-profile`
- **角色**: client
- **请求体**: HouseProfile JSON
- **流程**: 存在则更新，不存在则创建

---

### 3. 设计浏览模块 DesignController (`/api/designs`)

#### 3.1 浏览设计作品
- **GET** `/api/designs?style=&houseType=&areaMin=&areaMax=&status=&page=1&pageSize=10`
- **流程**:
  1. 动态SQL拼接筛选条件（风格、户型、面积区间）
  2. 默认筛选：已发布 + 审核通过 + 未下架
  3. 标记当前用户是否已收藏

#### 3.2 获取设计详情
- **GET** `/api/designs/{id}`
- **响应**: Work 对象（含收藏状态）

#### 3.3 收藏设计
- **POST** `/api/designs/{id}/favorite`
- **角色**: client
- **流程**: 校验作品存在 → 校验未重复收藏 → 插入收藏记录

#### 3.4 取消收藏
- **DELETE** `/api/designs/{id}/favorite`
- **角色**: client

---

### 4. 设计师工作台 DesignerController (`/api/designer`)

#### 4.1 发布作品
- **POST** `/api/designer/works`
- **角色**: designer
- **请求体**: `{title, cover, images[], style, houseType, area, description}`
- **响应**: `{id}`
- **流程**: 创建作品（review_status=pending）→ 保存图片（含排序）

#### 4.2 保存草稿
- **POST** `/api/designer/works/draft`
- **角色**: designer
- **请求体**: 同上
- **流程**: 创建作品（status=draft）

#### 4.3 更新作品
- **PUT** `/api/designer/works/{id}`
- **角色**: designer
- **流程**: 校验所有权 → 更新作品信息 → 如有新图片则替换

#### 4.4 删除作品
- **DELETE** `/api/designer/works/{id}`
- **角色**: designer
- **流程**: 校验所有权 → 硬删除

#### 4.5 更新作品标签
- **PUT** `/api/designer/works/{id}/tags`
- **角色**: designer
- **请求体**: `{tags[]}`
- **流程**: 删除旧标签 → 批量插入新标签

#### 4.6 获取我的作品列表
- **GET** `/api/designer/works?page=1&pageSize=10`
- **角色**: designer

#### 4.7 浏览需求列表
- **GET** `/api/designer/requirements?page=1&pageSize=10`
- **角色**: designer
- **说明**: 查看公开的客户需求

---

### 5. 需求模块 RequirementController (`/api/requirements`)

#### 5.1 提交需求
- **POST** `/api/requirements`
- **角色**: client
- **请求体**: `{area, houseType, style, budgetMin, budgetMax, expectedDuration, photos[]}`
- **响应**: `{id}`

#### 5.2 获取需求列表
- **GET** `/api/requirements?page=1&pageSize=10&status=&teamId=`
- **角色**: client/designer/team/admin
- **流程**:
  - client：仅看自己的需求
  - designer/team：看所有非草稿需求
  - 支持 teamId 筛选（通过 orders 子查询）

#### 5.3 获取需求详情
- **GET** `/api/requirements/{id}`

#### 5.4 更新需求状态
- **PUT** `/api/requirements/{id}/status`
- **请求体**: `{status}`

#### 5.5 更新需求
- **PUT** `/api/requirements/{id}`
- **角色**: client
- **流程**: 校验所有权 → 更新内容

#### 5.6 删除需求
- **DELETE** `/api/requirements/{id}`
- **角色**: client
- **流程**: 校验所有权 → 硬删除

---

### 6. 方案模块 PlanController (`/api/plans`)

#### 6.1 提交方案
- **POST** `/api/plans`
- **角色**: designer
- **请求体**: `{requirementId, title, description}`
- **响应**: `{id}`
- **流程**: 创建方案（status=submitted）→ 创建初始版本（version=1）

#### 6.2 获取方案列表
- **GET** `/api/plans?requirementId=&page=1&pageSize=10`

#### 6.3 获取方案详情
- **GET** `/api/plans/{id}`

#### 6.4 上传效果图
- **POST** `/api/plans/{id}/renderings`
- **角色**: designer
- **请求体**: `{images[]}`
- **流程**: 获取最新版本 → 插入渲染图

#### 6.5 上传布局图
- **POST** `/api/plans/{id}/layouts`
- **角色**: designer
- **请求体**: `{images[]}`
- **流程**: 获取最新版本 → 插入布局图

#### 6.6 创建新版本
- **POST** `/api/plans/{id}/versions`
- **角色**: designer
- **请求体**: `{description, images[]}`
- **响应**: `{id}`
- **流程**: 版本号递增 → 方案状态变为 revising

#### 6.7 获取版本列表
- **GET** `/api/plans/{id}/versions`

#### 6.8 添加评论
- **POST** `/api/plans/{id}/versions/{versionId}/comments`
- **角色**: client
- **请求体**: `{content}`

#### 6.9 获取评论列表
- **GET** `/api/plans/{id}/versions/{versionId}/comments`

#### 6.10 确认方案
- **POST** `/api/plans/{id}/confirm`
- **角色**: client
- **流程**: 方案状态变为 confirmed

---

### 7. 咨询/聊天模块 ConsultationController (`/api/consultations`)

#### 7.1 创建咨询
- **POST** `/api/consultations`
- **角色**: client
- **请求体**: `{targetType, targetId, requirementId, title}`
- **响应**: `{id}`

#### 7.2 获取咨询列表
- **GET** `/api/consultations?page=1&pageSize=10&type=&status=`
- **角色**: client/designer/team
- **流程**（动态SQL按角色过滤）:
  - client：client_id = 当前用户
  - designer：target_type='designer' AND target_id = 当前用户
  - team：target_type='team' AND target_id = 当前用户

#### 7.3 获取消息列表
- **GET** `/api/consultations/{id}/messages?page=1&pageSize=10`
- **响应**: 分页消息（含发送者昵称、头像）

#### 7.4 发送消息
- **POST** `/api/consultations/{id}/messages`
- **请求体**: `{content, type, attachments}`

#### 7.5 确认咨询
- **POST** `/api/consultations/{id}/confirm`
- **角色**: client
- **请求体**: `{targetType}`
- **流程**: 咨询状态变为 confirmed

#### 7.6 标记已读
- **PUT** `/api/consultations/{id}/read`
- **流程**: 将非本人发送的消息标记为已读

#### 7.7 获取未读消息数
- **GET** `/api/consultations/unread-count`
- **响应**: `{count}`

---

### 8. 订单模块 OrderController (`/api/orders`)

#### 8.1 创建订单
- **POST** `/api/orders`
- **角色**: client
- **请求体**: `{teamId, planId}`
- **响应**: `{id}`
- **流程**: 创建订单（status=pending_team）

#### 8.2 获取订单列表
- **GET** `/api/orders?page=1&pageSize=10&status=`
- **角色**: client/team/admin
- **流程**: 按角色过滤（client看自己的，team看分配给自己的）

#### 8.3 获取施工计划
- **GET** `/api/orders/{id}/construction-plan`
- **角色**: client/team
- **响应**: 施工计划 + 里程碑列表

#### 8.4 提交施工计划
- **POST** `/api/orders/{id}/construction-plan`
- **角色**: team
- **请求体**: `{startDate, endDate, milestones[{name, plannedDate}]}`

#### 8.5 确认施工计划
- **POST** `/api/orders/{id}/construction-plan/confirm`
- **角色**: client
- **流程**: 订单状态变为 in_progress

#### 8.6 获取监理记录
- **GET** `/api/orders/{id}/supervision-records`
- **角色**: client
- **响应**: 施工节点列表

#### 8.7 获取施工进度
- **GET** `/api/orders/{id}/progress`
- **角色**: client
- **响应**: `{percentage, nodes[]}`（已完成/总数 计算百分比）

#### 8.8 确认施工节点
- **POST** `/api/orders/{id}/nodes/{nodeId}/confirm`
- **角色**: client

#### 8.9 提交问题/投诉
- **POST** `/api/orders/{id}/issues`
- **角色**: client
- **请求体**: `{content, images[]}`
- **响应**: `{id}`

#### 8.10 回复问题
- **PUT** `/api/orders/{id}/issues/{issueId}`
- **角色**: team
- **请求体**: `{status, reply}`

---

### 9. 监理模块 SupervisionController (`/api/supervision/projects`)

#### 9.1 获取项目列表
- **GET** `/api/supervision/projects?page=1&pageSize=10`
- **角色**: supervisor/admin
- **响应**: 进行中的订单列表

#### 9.2 获取项目详情
- **GET** `/api/supervision/projects/{id}`
- **角色**: supervisor/admin
- **响应**: 订单信息 + 施工节点列表

#### 9.3 添加施工节点
- **POST** `/api/supervision/projects/{id}/nodes`
- **角色**: supervisor
- **请求体**: `{name, planDate, actualDate, status}`
- **响应**: `{id}`

#### 9.4 上传节点照片
- **POST** `/api/supervision/projects/{id}/nodes/{nodeId}/photos`
- **角色**: supervisor
- **请求体**: `{images[]}`

#### 9.5 验收记录
- **PUT** `/api/supervision/projects/{id}/nodes/{nodeId}/acceptance`
- **角色**: supervisor
- **请求体**: `{result, comment}`

---

### 10. 施工团队模块 TeamController (`/api/teams`)

#### 10.1 获取团队信息
- **GET** `/api/teams/{id}`
- **响应**: 团队资料 + 标签列表

#### 10.2 更新团队资料
- **PUT** `/api/teams/{id}`
- **角色**: team
- **请求体**: TeamProfile JSON

#### 10.3 更新团队标签
- **PUT** `/api/teams/{id}/tags`
- **角色**: team
- **请求体**: `{tags[]}`
- **流程**: 删除旧标签 → 批量插入新标签

#### 10.4 添加案例
- **POST** `/api/teams/{id}/cases`
- **角色**: team
- **请求体**: `{title, description, images[]}`

#### 10.5 获取案例列表
- **GET** `/api/teams/{id}/cases`

#### 10.6 更新案例
- **PUT** `/api/teams/{id}/cases/{caseId}`
- **角色**: team
- **请求体**: `{title, description}`

#### 10.7 删除案例
- **DELETE** `/api/teams/{id}/cases/{caseId}`
- **角色**: team

#### 10.8 浏览需求列表
- **GET** `/api/teams/requirements?page=1&pageSize=10`
- **角色**: team

---

### 11. 首页模块 HomeController (`/api/home`)

#### 11.1 客户首页
- **GET** `/api/home/client`
- **角色**: client
- **响应**: `{recommendDesigns[]}` — 最新6个已发布设计

#### 11.2 设计师首页
- **GET** `/api/home/designer`
- **角色**: designer
- **响应**: `{pendingConsultations, worksCount, publishedCount}`

#### 11.3 团队首页
- **GET** `/api/home/team`
- **角色**: team
- **响应**: `{pendingConsultations, inProgressProjects}`

#### 11.4 管理员首页
- **GET** `/api/home/admin`
- **角色**: admin
- **响应**: `{pendingReview, totalOrders}`

---

### 12. 管理模块 AdminController (`/api/admin`)

#### 12.1 审核作品
- **PUT** `/api/admin/works/{id}/review`
- **角色**: admin
- **请求体**: `{result, reason}` — result: pass/reject

#### 12.2 下架作品
- **PUT** `/api/admin/works/{id}/takedown`
- **角色**: admin
- **请求体**: `{reason}`

#### 12.3 获取设计师列表
- **GET** `/api/admin/designers?page=1&pageSize=10`
- **角色**: admin

#### 12.4 获取设计师详情
- **GET** `/api/admin/designers/{id}`
- **角色**: admin

#### 12.5 启用/禁用设计师
- **PUT** `/api/admin/designers/{id}/status`
- **角色**: admin
- **请求体**: `{status}` — active/disabled

#### 12.6 佣金配置（设计师）
- **GET** `/api/admin/commission/designer` — 获取配置
- **PUT** `/api/admin/commission/designer` — 设置费率 `{rate}`

#### 12.7 佣金配置（团队）
- **GET** `/api/admin/commission/team` — 获取配置
- **PUT** `/api/admin/commission/team` — 设置费率 `{rate}`

#### 12.8 统计接口
- **GET** `/api/admin/stats/orders?startDate=&endDate=` — 订单统计
- **GET** `/api/admin/stats/revenue` — 营收统计
- **GET** `/api/admin/stats/commission` — 佣金统计

---

### 13. 计费模块 BillingController (`/api/billing`)

#### 13.1 计算基础费用
- **POST** `/api/billing/base-fee`
- **请求体**: `{area}`
- **响应**: `{fee}`
- **流程**: 根据面积匹配 fee_rules 表中的阶梯费率

#### 13.2 计算监理费用
- **POST** `/api/billing/supervision-fee`
- **请求体**: `{area}`
- **响应**: `{fee}`

---

### 14. 文件上传 UploadController (`/api/upload`)

#### 14.1 上传文件
- **POST** `/api/upload`（multipart/form-data）
- **无需认证**
- **参数**: file（最大10MB）
- **响应**: `{url}` — 格式 `/uploads/<uuid>.<ext>`
- **存储路径**: `./uploads/` 目录，通过静态资源映射对外提供访问

---

## 数据库表结构

| 序号 | 表名 | 说明 |
|------|------|------|
| 1 | users | 用户账户（手机号、密码、角色、昵称、头像等） |
| 2 | designer_profiles | 设计师扩展信息（简介、技能、评分） |
| 3 | team_profiles | 团队扩展信息（公司名、描述、城市、规模） |
| 4 | team_tags | 团队服务标签 |
| 5 | team_cases | 团队案例 |
| 6 | team_case_images | 团队案例图片 |
| 7 | works | 设计作品 |
| 8 | work_images | 作品图片 |
| 9 | work_tags | 作品标签 |
| 10 | favorites | 用户收藏 |
| 11 | requirements | 客户需求 |
| 12 | requirement_photos | 需求参考图片 |
| 13 | house_profiles | 客户房屋信息 |
| 14 | consultations | 咨询会话 |
| 15 | messages | 聊天消息 |
| 16 | plans | 设计方案 |
| 17 | plan_versions | 方案版本 |
| 18 | plan_version_images | 方案版本图片（效果图/布局图） |
| 19 | plan_comments | 方案评论 |
| 20 | orders | 施工订单 |
| 21 | construction_plans | 施工计划 |
| 22 | construction_milestones | 施工里程碑 |
| 23 | construction_nodes | 施工节点 |
| 24 | node_photos | 节点照片 |
| 25 | issues | 问题/投诉 |
| 26 | issue_images | 问题图片 |
| 27 | fee_rules | 阶梯费率规则 |
| 28 | commission_rules | 平台佣金规则 |
| 29 | order_fees | 订单费用记录 |

---

## 核心业务流程

### 装修全流程

```
客户发布需求 → 设计师/团队浏览需求 → 建立咨询沟通
    → 设计师提交方案 → 客户评论/修改 → 客户确认方案
    → 客户创建订单（选择施工团队）→ 团队提交施工计划
    → 客户确认施工计划 → 订单进入施工阶段
    → 监理添加施工节点/上传照片/验收
    → 客户确认节点/提交问题 → 施工完成
```

### 作品发布流程

```
设计师创建作品 → 提交审核（review_status=pending）
    → 管理员审核（pass/reject）→ 审核通过则公开展示
    → 管理员可随时下架（takedown）
```

---

## 已知问题与说明

### 1. supervisor 角色注册

注册接口 `/api/auth/register` 对 `role` 参数没有白名单校验，传入 `supervisor` 可以成功创建账户。但注册逻辑仅为 `designer` 和 `team` 创建扩展资料表，supervisor 注册后不会创建任何关联 profile。技术上能注册，但缺少专门的初始化流程。

### 2. 需求（requirement）的草稿状态

`requirements` 表的 `status` 字段默认值为 `open`，但代码中确实存在 `draft` 状态。`RequirementMapper.xml` 中 designer/team 查询条件明确写了 `AND status != 'draft'`，用于过滤草稿。需求的完整状态流转为：`draft` → `open` → `confirmed` / `cancelled`。注意：`PUT /api/requirements/{id}/status` 接口对 status 值没有枚举校验，可传入任意字符串。

### 3. 订单完结逻辑缺失

订单状态设计为 `pending_team` → `in_progress` → `completed`，但目前代码中唯一调用 `orderMapper.updateStatus` 的地方仅处理了 `pending_team → in_progress`（客户确认施工计划时触发，见 `OrderController.java:135`）。没有任何接口或逻辑将订单状态更新为 `completed`——既没有"所有节点确认完毕自动完结"的判断，也没有手动完结的接口。这是一个功能缺口。

---

## 技术实现要点

- **认证机制**: 自定义 AuthInterceptor + JWT，非 Spring Security
- **上下文传递**: ThreadLocal 的 UserContext 存储 userId/role
- **动态SQL**: MyBatis XML 中通过 `<if>` 标签实现条件查询
- **角色校验**: 自定义 `@RequireRole` 注解 + 拦截器校验
- **文件存储**: 本地磁盘存储，UUID 重命名
- **全局异常处理**: GlobalExceptionHandler 统一处理 BusinessException
- **CORS**: 允许所有来源 `*`，支持 GET/POST/PUT/DELETE/OPTIONS
