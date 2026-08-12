# 装修设计平台 后端接口文档

> 基础路径：`/api`  
> 认证方式：请求头携带 `Authorization: Bearer <token>`  
> 通用响应格式：`{ "code": 0, "message": "success", "data": ... }`

---

## 一、认证模块 `/api/auth`

### POST /api/auth/register

注册新用户。

**请求体：**
```json
{
  "phone": "13800000001",
  "password": "123456",
  "code": "1234",
  "role": "client"  // client | designer | team
}
```

**响应：**
```json
{
  "code": 0,
  "data": {
    "token": "jwt-token-string",
    "user": { "id": 1, "phone": "...", "role": "client", "nickname": null }
  }
}
```

---

### POST /api/auth/login

用户登录。

**请求体：**
```json
{
  "phone": "13800000001",
  "password": "123456"
}
```

**响应：** 同注册接口。

---

### POST /api/auth/logout

退出登录（需认证）。

**响应：**
```json
{ "code": 0, "message": "success" }
```

---

## 二、用户模块 `/api/user`

### GET /api/user/profile

获取当前用户信息。

**响应：**
```json
{
  "code": 0,
  "data": {
    "id": 1,
    "phone": "13800000001",
    "role": "client",
    "nickname": "张三",
    "avatar": "/uploads/xxx.jpg",
    "gender": "male",
    "region": "北京"
  }
}
```

---

### PUT /api/user/profile

修改用户资料。

**请求体：**
```json
{
  "nickname": "新昵称",
  "avatar": "/uploads/new.jpg",
  "gender": "male",
  "region": "上海"
}
```

---

### PUT /api/user/password

修改密码。

**请求体：**
```json
{
  "oldPassword": "123456",
  "newPassword": "654321"
}
```

---

### GET /api/user/favorites

获取客户收藏的设计作品列表。

**权限：** client

**参数：** `page`(默认1), `pageSize`(默认10)

**响应：** 分页的 Work 列表。

---

### GET /api/user/house-profile

获取客户房屋资料。

**权限：** client

**响应：**
```json
{
  "code": 0,
  "data": {
    "id": 1,
    "userId": 1,
    "address": "xx小区x栋x号",
    "area": 120.5,
    "houseType": "三室两厅",
    "floor": "12",
    "hasElevator": true,
    "decorationStatus": "毛坯"
  }
}
```

---

### PUT /api/user/house-profile

新增或修改房屋资料。

**权限：** client

**请求体：**
```json
{
  "address": "xx小区x栋x号",
  "area": 120.5,
  "houseType": "三室两厅",
  "floor": "12",
  "hasElevator": true,
  "decorationStatus": "毛坯"
}
```

---

## 三、需求模块 `/api/requirements`

### POST /api/requirements

客户提交装修需求。

**权限：** client

**请求体：**
```json
{
  "area": 120.0,
  "houseType": "三室两厅",
  "style": "现代简约",
  "budgetMin": 100000,
  "budgetMax": 200000,
  "expectedDuration": 90,
  "photos": ["/uploads/a.jpg", "/uploads/b.jpg"]
}
```

**响应：**
```json
{ "code": 0, "data": { "id": 1 } }
```

---

### GET /api/requirements

获取需求列表（分页）。

**权限：** client, designer, team, admin

**参数：**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 默认1 |
| pageSize | int | 否 | 默认10 |
| status | string | 否 | 按状态筛选：open, confirmed, cancelled |
| teamId | long | 否 | 按关联团队筛选 |

**响应：** 分页的 Requirement 列表。

---

### GET /api/requirements/{id}

获取需求详情。

---

### PUT /api/requirements/{id}

修改需求。

**权限：** client

**请求体：** 同创建接口（不含 photos）。

---

### PUT /api/requirements/{id}/status

变更需求状态。

**权限：** client, designer, team, admin

**请求体：**
```json
{ "status": "confirmed" }
```

**合法状态值：** draft, open, confirmed, cancelled

**状态流转规则：**
| 当前状态 | 允许流转到 |
|----------|-----------|
| draft | open |
| open | confirmed, cancelled |
| confirmed | （终态，不可再变更） |
| cancelled | （终态，不可再变更） |

**错误响应：**
- 传入非法状态值：`{ "code": 400, "message": "非法状态值" }`
- 非法状态流转：`{ "code": 400, "message": "不允许的状态流转: OPEN -> DRAFT" }`

---

### DELETE /api/requirements/{id}

删除需求。

**权限：** client

---

## 四、咨询模块 `/api/consultations`

### POST /api/consultations

客户发起咨询。

**权限：** client

**请求体：**
```json
{
  "targetType": "designer",
  "targetId": 2,
  "requirementId": 1,
  "title": "关于客厅设计方案咨询"
}
```

**响应：**
```json
{ "code": 0, "data": { "id": 1 } }
```

---

### GET /api/consultations

获取咨询列表（分页）。

**权限：** client, designer, team

**参数：**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 默认1 |
| pageSize | int | 否 | 默认10 |
| type | string | 否 | 按目标类型筛选：designer, team |
| status | string | 否 | 按状态筛选：open, confirmed |

---

### GET /api/consultations/{id}/messages

获取咨询消息列表（分页）。

**参数：** `page`, `pageSize`

**响应：** 分页的 Message 列表，每条包含 `senderName`, `senderAvatar`。

---

### POST /api/consultations/{id}/messages

发送消息。

**权限：** client, designer, team

**请求体：**
```json
{
  "content": "你好，想咨询一下",
  "type": "text",
  "attachments": "[\"url1\",\"url2\"]"
}
```

> `type` 可选：text, image, file。  
> `attachments` 为 JSON 字符串格式的附件 URL 数组。

---

### POST /api/consultations/{id}/confirm

客户确认咨询（确定合作意向）。

**权限：** client

**请求体：**
```json
{ "targetType": "designer" }
```

---

### PUT /api/consultations/{id}/read

标记咨询中的消息为已读。

**权限：** client, designer, team

---

### GET /api/consultations/unread-count

获取当前用户未读消息总数。

**权限：** client, designer, team

**响应：**
```json
{ "code": 0, "data": { "count": 5 } }
```

---

## 五、设计方案模块 `/api/plans`

### POST /api/plans

设计师提交方案。

**权限：** designer

**请求体：**
```json
{
  "requirementId": 1,
  "title": "现代简约风格方案",
  "description": "方案描述..."
}
```

**响应：**
```json
{ "code": 0, "data": { "id": 1 } }
```

---

### GET /api/plans

获取方案列表（按需求查询）。

**参数：** `requirementId`(必填), `page`, `pageSize`

---

### GET /api/plans/{id}

获取方案详情。

---

### POST /api/plans/{id}/renderings

上传效果图。

**权限：** designer

**请求体：**
```json
{ "images": ["/uploads/r1.jpg", "/uploads/r2.jpg"] }
```

---

### POST /api/plans/{id}/layouts

上传户型图。

**权限：** designer

**请求体：**
```json
{ "images": ["/uploads/l1.jpg"] }
```

---

### POST /api/plans/{id}/versions

提交新版本。

**权限：** designer

**请求体：**
```json
{
  "description": "第二版修改说明",
  "images": ["/uploads/v2-1.jpg"]
}
```

**响应：**
```json
{ "code": 0, "data": { "id": 1 } }
```

---

### GET /api/plans/{id}/versions

获取方案所有版本列表。

---

### POST /api/plans/{id}/versions/{versionId}/comments

客户对方案版本添加评论。

**权限：** client

**请求体：**
```json
{ "content": "客厅部分需要调整..." }
```

---

### GET /api/plans/{id}/versions/{versionId}/comments

获取某版本的评论列表。

---

### POST /api/plans/{id}/confirm

客户确认方案。

**权限：** client

---

## 六、设计作品模块 `/api/designs`

### GET /api/designs

公开的设计作品列表（分页）。

**参数：**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 默认1 |
| pageSize | int | 否 | 默认10 |
| style | string | 否 | 风格筛选 |
| houseType | string | 否 | 户型筛选 |
| areaMin | double | 否 | 最小面积 |
| areaMax | double | 否 | 最大面积 |
| status | string | 否 | 审核状态筛选：pending_review, pass, reject（管理员用） |

> 不传 status 时，默认只返回已发布且审核通过的作品。

---

### GET /api/designs/{id}

获取作品详情。

---

### POST /api/designs/{id}/favorite

收藏作品。

**权限：** client

---

### DELETE /api/designs/{id}/favorite

取消收藏。

**权限：** client

---

## 七、设计师模块 `/api/designer`

### POST /api/designer/works

设计师发布新作品。

**权限：** designer

**请求体：**
```json
{
  "title": "现代简约客厅",
  "cover": "/uploads/cover.jpg",
  "images": ["/uploads/1.jpg", "/uploads/2.jpg"],
  "style": "现代简约",
  "houseType": "三室两厅",
  "area": 120.0,
  "description": "作品描述..."
}
```

**响应：**
```json
{ "code": 0, "data": { "id": 1 } }
```

---

### POST /api/designer/works/draft

保存作品草稿。

**权限：** designer

**请求体：** 同上。

---

### PUT /api/designer/works/{id}

更新作品。

**权限：** designer

**请求体：** 同上，额外可传 `status`("draft" | "published")。

---

### DELETE /api/designer/works/{id}

删除作品。

**权限：** designer

---

### PUT /api/designer/works/{id}/tags

更新作品标签。

**权限：** designer

**请求体：**
```json
{ "tags": ["现代", "简约", "客厅"] }
```

---

### GET /api/designer/works

获取设计师自己的作品列表。

**权限：** designer

**参数：** `page`, `pageSize`

---

### GET /api/designer/requirements

设计师查看可接需求列表。

**权限：** designer

**参数：** `page`, `pageSize`

---

## 八、团队模块 `/api/teams`

### GET /api/teams/{id}

获取团队信息（含 profile 和 tags）。

**响应：**
```json
{
  "code": 0,
  "data": {
    "profile": {
      "userId": 1,
      "companyName": "XX装修公司",
      "description": "...",
      "slogan": "品质装修",
      "city": "北京",
      "teamSize": 20,
      "caseCount": 50,
      "published": true
    },
    "tags": ["全屋定制", "旧房翻新"]
  }
}
```

---

### PUT /api/teams/{id}

更新团队信息。

**权限：** team

**请求体：**
```json
{
  "companyName": "新公司名",
  "description": "新描述",
  "slogan": "新口号",
  "city": "上海",
  "teamSize": 30,
  "caseCount": 60,
  "published": true
}
```

---

### PUT /api/teams/{id}/tags

更新团队标签。

**权限：** team

**请求体：**
```json
{ "tags": ["全屋定制", "旧房翻新", "别墅装修"] }
```

---

### POST /api/teams/{id}/cases

新增团队案例。

**权限：** team

**请求体：**
```json
{
  "title": "XX小区三居室改造",
  "description": "案例描述...",
  "images": ["/uploads/c1.jpg"]
}
```

---

### GET /api/teams/{id}/cases

获取团队案例列表。

---

### PUT /api/teams/{id}/cases/{caseId}

更新案例。

**权限：** team

**请求体：**
```json
{
  "title": "更新后的标题",
  "description": "更新后的描述"
}
```

---

### DELETE /api/teams/{id}/cases/{caseId}

删除案例。

**权限：** team

---

### GET /api/teams/requirements

团队查看可接需求列表。

**权限：** team

**参数：** `page`, `pageSize`

---

## 九、订单模块 `/api/orders`

### POST /api/orders

客户创建订单。

**权限：** client

**请求体：**
```json
{
  "planId": 1,
  "teamId": 2
}
```

**响应：**
```json
{ "code": 0, "data": { "id": 1 } }
```

---

### GET /api/orders

获取订单列表（分页，按角色自动过滤）。

**权限：** client, team, admin

**参数：**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 默认1 |
| pageSize | int | 否 | 默认10 |
| status | string | 否 | 筛选状态：pending_team, in_progress, completed |

---

### GET /api/orders/{id}/construction-plan

获取施工计划详情（含里程碑）。

**权限：** client, team

**响应：**
```json
{
  "code": 0,
  "data": {
    "id": 1,
    "order_id": 1,
    "start_date": "2026-08-01",
    "end_date": "2026-11-01",
    "confirmed_at": null,
    "milestones": [
      { "id": 1, "name": "水电改造", "planned_date": "2026-08-15" },
      { "id": 2, "name": "泥瓦施工", "planned_date": "2026-09-01" }
    ]
  }
}
```

---

### POST /api/orders/{id}/construction-plan

施工队提交施工计划。

**权限：** team

**请求体：**
```json
{
  "startDate": "2026-08-01",
  "endDate": "2026-11-01",
  "milestones": [
    { "name": "水电改造", "plannedDate": "2026-08-15" },
    { "name": "泥瓦施工", "plannedDate": "2026-09-01" }
  ]
}
```

---

### POST /api/orders/{id}/construction-plan/confirm

客户确认施工计划。

**权限：** client

---

### GET /api/orders/{id}/supervision-records

获取施工监督记录。

**权限：** client

---

### GET /api/orders/{id}/progress

获取施工进度。

**权限：** client

**响应：**
```json
{
  "code": 0,
  "data": {
    "percentage": 60,
    "nodes": [...]
  }
}
```

---

### PUT /api/orders/{id}/nodes/{nodeId}/confirm

客户验收确认施工节点。

**权限：** client

**请求体：**
```json
{
  "result": "pass",
  "comment": "符合标准"
}
```

> result: pass | reject  
> pass — 节点状态置为已确认，若订单所有节点均确认通过则自动完结订单  
> reject — 节点保持 pending，施工队需重新处理

---

### POST /api/orders/{id}/nodes

施工队添加施工节点。

**权限：** team

**请求体：**
```json
{
  "name": "水电验收",
  "planDate": "2026-08-15",
  "actualDate": null,
  "status": "pending"
}
```

**响应：**
```json
{ "code": 0, "data": { "id": 1 } }
```

---

### POST /api/orders/{id}/nodes/{nodeId}/photos

施工队上传节点照片。

**权限：** team

**请求体：**
```json
{ "images": ["/uploads/p1.jpg", "/uploads/p2.jpg"] }
```

---

### POST /api/orders/{id}/complete

手动完结订单（兜底接口）。

**权限：** client, admin

**流程：**
1. 校验订单当前状态为 in_progress
2. 校验所有施工节点均已确认通过（result=pass）
3. 校验通过则订单状态置为 completed，同时生成费用与佣金记录
4. 校验不通过返回错误并提示未确认的节点列表

**错误响应：**
- 状态不对：`{ "code": 400, "message": "订单当前状态不允许完结，需为 in_progress" }`
- 有未确认节点：`{ "code": 400, "message": "以下节点尚未确认通过: 水电验收, 泥瓦施工" }`

---

### POST /api/orders/{id}/issues

客户提交问题。

**权限：** client

**请求体：**
```json
{
  "content": "墙面有裂缝",
  "images": ["/uploads/issue1.jpg"]
}
```

---

### PUT /api/orders/{id}/issues/{issueId}

施工队处理问题。

**权限：** team

**请求体：**
```json
{
  "status": "resolved",
  "reply": "已修复"
}
```

---

## 十、计费模块 `/api/billing`

### POST /api/billing/base-fee

计算基础费用（按面积阶梯）。

**请求体：**
```json
{ "area": 120.0 }
```

**响应：**
```json
{ "code": 0, "data": { "fee": 1200 } }
```

---

### POST /api/billing/supervision-fee

计算监督费用（按面积阶梯）。

**请求体：**
```json
{ "area": 120.0 }
```

**响应：**
```json
{ "code": 0, "data": { "fee": 800 } }
```

---

## 十一、文件上传 `/api/upload`

### POST /api/upload

上传文件。

**请求方式：** multipart/form-data

**参数：** `file` — 文件字段

**响应：**
```json
{ "code": 0, "data": { "url": "/uploads/xxxxx.jpg" } }
```

> 文件大小限制：10MB

---

## 十二、首页数据 `/api/home`

### GET /api/home/client

客户首页数据。

**权限：** client

**响应：**
```json
{ "code": 0, "data": { "recommendDesigns": [...] } }
```

---

### GET /api/home/designer

设计师首页数据。

**权限：** designer

**响应：**
```json
{
  "code": 0,
  "data": {
    "pendingConsultations": 3,
    "worksCount": 10,
    "publishedCount": 8
  }
}
```

---

### GET /api/home/team

施工队首页数据。

**权限：** team

**响应：**
```json
{
  "code": 0,
  "data": {
    "pendingConsultations": 2,
    "inProgressProjects": 5
  }
}
```

---

### GET /api/home/admin

管理员首页数据。

**权限：** admin

**响应：**
```json
{
  "code": 0,
  "data": {
    "pendingReview": 3,
    "totalOrders": 100
  }
}
```

---

## 十三、管理后台 `/api/admin`

### PUT /api/admin/works/{id}/review

审核作品。

**权限：** admin

**请求体：**
```json
{ "result": "pass", "reason": "" }
```

> result: pass | reject

---

### PUT /api/admin/works/{id}/takedown

下架作品。

**权限：** admin

**请求体：**
```json
{ "reason": "违规内容" }
```

---

### GET /api/admin/designers

获取设计师列表。

**权限：** admin

**参数：** `page`, `pageSize`

---

### GET /api/admin/designers/{id}

获取设计师详情。

**权限：** admin

---

### PUT /api/admin/designers/{id}/status

修改设计师状态。

**权限：** admin

**请求体：**
```json
{ "status": "disabled" }
```

---

### GET /api/admin/commission/designer

获取设计师抽成配置。

**权限：** admin

---

### PUT /api/admin/commission/designer

修改设计师抽成比例。

**权限：** admin

**请求体：**
```json
{ "rate": 0.10 }
```

---

### GET /api/admin/commission/team

获取施工队抽成配置。

**权限：** admin

---

### PUT /api/admin/commission/team

修改施工队抽成比例。

**权限：** admin

**请求体：**
```json
{ "rate": 0.08 }
```

---

### GET /api/admin/stats/orders

订单统计。

**权限：** admin

**参数：** `startDate`(可选), `endDate`(可选)

---

### GET /api/admin/stats/revenue

收入统计。

**权限：** admin

**响应：**
```json
{
  "code": 0,
  "data": {
    "completedOrders": 10,
    "totalBaseFee": 12000.00,
    "totalSupervisionFee": 8000.00,
    "totalFee": 20000.00
  }
}
```

---

### GET /api/admin/stats/commission

抽成统计。

**权限：** admin

**响应：**
```json
{
  "code": 0,
  "data": {
    "designerRules": [...],
    "teamRules": [...],
    "totalDesignerCommission": 2000.00,
    "totalTeamCommission": 1600.00
  }
}
```

---

## 分页响应格式

所有分页接口的 data 结构：

```json
{
  "list": [...],
  "total": 100,
  "page": 1,
  "pageSize": 10
}
```

---

## 错误码

| code | 说明 |
|------|------|
| 0 | 成功 |
| 400 | 参数错误 |
| 401 | 未登录或 token 失效 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 409 | 冲突（如重复收藏） |
| 500 | 服务器内部错误 |
