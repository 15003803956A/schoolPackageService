# 校园快递代取服务 API 文档

## 1. 基本约定

- Base URL：`/api`
- 默认响应格式统一为：

```json
{
  "code": 0,
  "message": "ok",
  "data": {}
}
```

- `code === 0` 表示成功，其余表示失败
- 前端默认使用 Mock 数据开发，可通过 `VITE_USE_MOCK=false` 切换真实后端
- 登录态通过请求头传递：

```http
Authorization: Bearer <token>
```

## 2. 枚举定义

### 2.1 用户状态 `UserStatus`

- `active`：正常
- `disabled`：已停用

### 2.2 任务状态 `TaskStatus`

- `open`：待接单
- `claimed`：进行中
- `completed`：已完成

### 2.3 问题反馈状态 `FeedbackIssueStatus`

- `pending`：待处理
- `resolved`：已处理

## 3. 核心数据结构

### 3.1 用户 `User`

```json
{
  "id": "user_xxx",
  "username": "xiaoming",
  "email": "xiaoming@campus.test",
  "status": "active",
  "createdAt": "2026-04-09T11:00:00"
}
```

### 3.2 登录会话 `AuthSession`

```json
{
  "token": "mock-token:user_xxx:1710000000000",
  "user": {
    "id": "user_xxx",
    "username": "xiaoming",
    "email": "xiaoming@campus.test",
    "status": "active",
    "createdAt": "2026-04-09T11:00:00"
  }
}
```

### 3.3 任务 `Task`

```json
{
  "id": "task_xxx",
  "title": "南门快递代取",
  "pickupLocation": "东区菜鸟驿站",
  "pickupCode": "A1286",
  "deliveryLocation": "5号宿舍楼大厅",
  "contact": "微信：xiaoming",
  "deadline": "2026-04-09T18:00:00",
  "reward": 6,
  "description": "包裹较轻，麻烦顺路带一下",
  "status": "open",
  "publisherId": "user_xxx",
  "publisherName": "xiaoming",
  "assigneeId": null,
  "assigneeName": null,
  "createdAt": "2026-04-09T12:00:00",
  "updatedAt": "2026-04-09T12:00:00",
  "completedAt": null
}
```

### 3.4 通知 `AppNotification`

```json
{
  "id": "notice_xxx",
  "content": "今晚驿站闭站时间提前到 20:00，请及时取件。",
  "publishAt": "2026-04-09T18:30:00",
  "createdById": "user_admin",
  "createdByName": "admin"
}
```

### 3.5 常见问题 `FaqEntry`

```json
{
  "id": "faq_xxx",
  "question": "任务完成后还能看到历史记录吗？",
  "answer": "可以，在“我的任务-已完成”中继续查看。",
  "createdAt": "2026-04-09T12:53:00"
}
```

### 3.6 问题反馈 `FeedbackIssue`

```json
{
  "id": "issue_xxx",
  "content": "希望增加筛选方式",
  "createdById": "user_xxx",
  "createdByName": "xiaoming",
  "createdAt": "2026-04-09T14:10:00",
  "status": "pending",
  "reply": "",
  "repliedAt": "",
  "repliedById": "",
  "repliedByName": "",
  "addedToFaq": false
}
```

## 4. 认证模块

### 4.1 注册

- `POST /auth/register`

请求体：

```json
{
  "username": "xiaoming",
  "email": "xiaoming@campus.test",
  "password": "campus123"
}
```

规则：

- 用户名不能为空
- 用户名不能重复
- 邮箱不能重复
- `admin` 为保留用户名，不能注册
- 密码长度必须大于 6 位

成功响应示例：

```json
{
  "code": 0,
  "message": "注册成功",
  "data": {
    "token": "mock-token:user_xxx:1710000000000",
    "user": {
      "id": "user_xxx",
      "username": "xiaoming",
      "email": "xiaoming@campus.test",
      "status": "active",
      "createdAt": "2026-04-09T11:00:00"
    }
  }
}
```

### 4.2 登录

- `POST /auth/login`

请求体：

```json
{
  "username": "xiaoming",
  "password": "campus123"
}
```

规则：

- 用户名和密码必须匹配
- 被停用账号禁止登录

### 4.3 获取当前登录用户

- `GET /auth/profile`

请求头：

```http
Authorization: Bearer <token>
```

规则：

- token 无效时返回 401
- 被停用账号视为登录失效

## 5. 任务模块

### 5.1 获取任务列表

- `GET /tasks`

说明：

- 返回全量任务列表
- 前端会基于 `status`、`publisherId`、`assigneeId` 在不同页面做二次过滤
- 仪表盘“每日订单量变化”折线图使用本接口的 `createdAt` 按天聚合，无单独图表接口

### 5.2 获取任务详情

- `GET /tasks/:id`

### 5.3 发布任务

- `POST /tasks`

请求体：

```json
{
  "title": "南门快递代取",
  "pickupLocation": "东区菜鸟驿站",
  "pickupCode": "A1286",
  "deliveryLocation": "5号宿舍楼大厅",
  "contact": "微信：xiaoming",
  "deadline": "2026-04-09T18:00:00",
  "reward": 6,
  "description": "包裹较轻，麻烦顺路带一下"
}
```

当前前端约定：

- 前端会提交完整字段
- `pickupCode` 为必填字段
- Mock 当前至少校验：
  - `title`
  - `pickupLocation`
  - `pickupCode`
  - `deliveryLocation`
- 建议真实后端将 `contact`、`deadline`、`reward` 一并做服务端校验

权限：

- 仅登录且状态正常的用户可发布

### 5.4 接取任务

- `POST /tasks/:id/claim`

规则：

- 仅登录且状态正常的用户可接取
- 不能接自己发布的任务
- 仅 `status === open` 可接取

### 5.5 完成任务

- `POST /tasks/:id/complete`

规则：

- 仅登录且状态正常的用户可操作
- 仅接单人可标记完成

### 5.6 编辑任务

- `PUT /tasks/:id`

请求体为部分更新：

```json
{
  "title": "更新后的标题",
  "pickupLocation": "新的取件位置",
  "pickupCode": "B3021",
  "deliveryLocation": "新的送达位置",
  "contact": "新的联系方式",
  "deadline": "2026-04-09T20:00:00",
  "reward": 8,
  "description": "新的补充说明"
}
```

说明：

- 当前前端将该接口用于管理员编辑任务
- 更新后需同步刷新 `updatedAt`

### 5.7 删除任务

- `DELETE /tasks/:id`

规则：

- 管理员可删除任意任务
- 普通用户仅可删除自己发布的任务
- 普通用户只能删除 `status === open` 的任务
- 若任务已被接取，普通用户删除应失败

成功响应示例：

```json
{
  "code": 0,
  "message": "任务已删除",
  "data": true
}
```

### 5.8 强制完成任务

- `POST /tasks/:id/force-complete`

规则：

- 仅管理员可用
- 如果任务尚无接单人，Mock 会将管理员本身写入 `assigneeId / assigneeName` 后再完成

## 6. 用户模块

### 6.1 获取用户列表

- `GET /users`

返回字段：

- `id`
- `username`
- `email`
- `status`
- `createdAt`

说明：

- 返回的是脱敏后的用户数据，不包含密码
- 当前前端用于管理员用户管理页

### 6.2 修改用户状态

- `PATCH /users/:id/status`

请求体：

```json
{
  "status": "disabled"
}
```

状态枚举：

- `active`
- `disabled`

规则：

- 当前前端按管理员接口使用
- `admin` 账号不能被停用

### 6.3 更新个人信息

- `PUT /users/:id/profile`

请求体：

```json
{
  "username": "xiaoming",
  "email": "xiaoming@campus.test",
  "password": "newpassword123"
}
```

规则：

- `password` 可选，不传或传空表示不修改密码
- 用户名不能为空
- 用户名和邮箱都不能重复
- 不能修改为 `admin`
- 若传入新密码，则长度必须大于 6 位
- 用户名修改成功后，需要同步更新任务中的：
  - `publisherName`
  - `assigneeName`

## 7. 统计模块

### 7.1 获取仪表盘统计

- `GET /stats`

返回：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "totalTasks": 12,
    "openTasks": 5,
    "claimedTasks": 4,
    "completedTasks": 3,
    "totalUsers": 8,
    "activeUsers": 7,
    "disabledUsers": 1
  }
}
```

说明：

- 当前管理员仪表盘顶部任务/用户概览卡片使用此接口
- 每日订单量折线图不依赖本接口，而是使用 `/tasks` 的 `createdAt` 前端聚合

## 8. 通知模块

### 8.1 获取通知列表

- `GET /notifications`

返回字段：

- `id`
- `content`
- `publishAt`
- `createdById`
- `createdByName`

说明：

- 用户端通知页直接展示本接口返回内容
- 未读红点目前由前端本地存储维护，没有单独已读接口

### 8.2 发送通知

- `POST /notifications`

请求体：

```json
{
  "content": "今晚驿站闭站时间提前到 20:00，请及时取件。",
  "publishAt": "2026-04-09T18:30:00"
}
```

规则：

- 仅管理员可发送
- `content` 不能为空
- `publishAt` 不能为空

### 8.3 删除通知

- `DELETE /notifications/:id`

说明：

- 当前前端按管理员删除接口使用

## 9. FAQ 与问题反馈模块

### 9.1 获取常见问题列表

- `GET /faqs`

返回字段：

- `id`
- `question`
- `answer`
- `createdAt`

说明：

- 用户端常见问题页使用本接口展示 FAQ

### 9.2 获取问题反馈列表

- `GET /feedback-issues`

说明：

- 普通用户：仅返回自己提交的问题
- 管理员：返回全部问题

返回字段：

- `id`
- `content`
- `createdById`
- `createdByName`
- `createdAt`
- `status`
- `reply`
- `repliedAt`
- `repliedById`
- `repliedByName`
- `addedToFaq`

### 9.3 提交问题反馈

- `POST /feedback-issues`

请求体：

```json
{
  "content": "我希望增加某个筛选方式"
}
```

规则：

- 仅登录且状态正常的用户可提交
- `content` 不能为空

### 9.4 处理问题反馈

- `POST /feedback-issues/:id/resolve`

请求体：

```json
{
  "reply": "已收到，我们会在后续版本评估该需求。",
  "addToFaq": true
}
```

规则：

- 仅管理员可处理
- `reply` 不能为空
- 已处理的问题不能重复处理
- 当 `addToFaq === true` 时，需要将：
  - 原问题内容写入 FAQ `question`
  - 管理员回复写入 FAQ `answer`

成功响应示例：

```json
{
  "code": 0,
  "message": "问题已处理",
  "data": {
    "issue": {
      "id": "issue_xxx",
      "content": "任务完成后还能看到历史记录吗？",
      "createdById": "user_xxx",
      "createdByName": "xiaoming",
      "createdAt": "2026-04-09T12:40:00",
      "status": "resolved",
      "reply": "可以，在“我的任务-已完成”中查看。",
      "repliedAt": "2026-04-09T12:53:00",
      "repliedById": "user_admin",
      "repliedByName": "admin",
      "addedToFaq": true
    },
    "faqEntry": {
      "id": "faq_xxx",
      "question": "任务完成后还能看到历史记录吗？",
      "answer": "可以，在“我的任务-已完成”中查看。",
      "createdAt": "2026-04-09T12:53:00"
    }
  }
}
```

## 10. 前端路由与权限约定

- 未登录用户只能访问 `/login` 与 `/register`
- 普通用户仅允许访问 `/user/*`
- 管理员仅允许访问 `/admin/*`
- 管理员识别规则当前仍由前端固定为 `username === "admin"`
- 用户端主要页面：
  - `/user/tasks`
  - `/user/publish`
  - `/user/mine`
  - `/user/profile`
  - `/user/notifications`
  - `/user/faq`
- 管理端主要页面：
  - `/admin/dashboard`
  - `/admin/tasks`
  - `/admin/notifications`
  - `/admin/users`
  - `/admin/feedback`

## 11. 当前未下沉到后端的行为

以下能力当前仍主要在前端本地实现，后端暂未定义专门接口：

- 通知已读/未读红点状态
- 同一浏览器多标签页下的“同账号不能多开”互斥逻辑
- 仪表盘每日订单量折线图的按天聚合计算

如果后端后续需要统一托管这些能力，可新增：

- 通知已读状态接口
- 会话版本 / 单点登录校验接口
- 仪表盘趋势统计接口
