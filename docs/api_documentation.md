# API 接口文档 - 英语阅读+听力训练系统

## 基础信息

| 项目 | 值 |
|------|-----|
| Base URL | `http://localhost:13080/api` |
| 认证方式 | JWT Bearer Token |
| 请求格式 | `application/json; charset=utf-8` |
| 响应格式 | `application/json; charset=utf-8` |

## 统一响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

## 分页响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [],
    "total": 100,
    "current": 1,
    "size": 10,
    "pages": 10
  }
}
```

## 认证接口

### POST /api/auth/login
登录并获取 JWT Token。

**请求体:**
```json
{ "username": "admin", "password": "admin123" }
```

**响应:**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "userId": 1,
    "username": "admin",
    "nickname": "系统管理员",
    "role": "ADMIN",
    "avatar": null
  }
}
```

### POST /api/auth/register
学员注册。

**请求体:**
```json
{
  "username": "newuser",
  "password": "password123",
  "nickname": "新用户",
  "email": "new@example.com",
  "vocabularyLevel": "MIDDLE_SCHOOL"
}
```

## 管理端接口 (需 ADMIN 角色)

### GET /api/admin/dashboard/stats
获取仪表盘统计数据。

### GET /api/admin/vocabulary?current=1&size=10&keyword=&levelId=&status=
词汇分页列表。

### POST /api/admin/vocabulary
新增词汇。

### PUT /api/admin/vocabulary/{id}/status?status=1
审核/取消审核词汇。

### GET /api/admin/reading?current=1&size=10&keyword=&levelId=&categoryId=&status=
阅读材料分页列表。

### POST /api/admin/listening/upload-audio
上传音频文件（multipart/form-data，字段名 file）。

### GET /api/admin/users?current=1&size=10&keyword=&role=
用户分页列表。

## 学员端接口 (需 STUDENT/ADMIN 角色)

### GET /api/student/reading/recommend?limit=6
获取智能推荐阅读材料。

### GET /api/student/listening/recommend?limit=6
获取智能推荐听力材料。

### POST /api/student/learning/record
保存学习记录。

**请求体:**
```json
{
  "materialType": "READING",
  "materialId": 1,
  "progress": 80,
  "duration": 300
}
```

### GET /api/student/test/questions?materialType=READING&materialId=1
获取测试题（不含答案）。

### POST /api/student/test/submit
提交测试答案并获取批改结果。

**请求体:**
```json
{
  "materialType": "READING",
  "materialId": 1,
  "answers": [
    { "questionId": 1, "answer": "B" },
    { "questionId": 2, "answer": "C" }
  ],
  "timeSpent": 180
}
```

### POST /api/student/favorites?vocabularyId=1&note=笔记
收藏词汇。

### GET /api/student/vocabulary/search?word=apple
精确查词。

### GET /api/student/learning/overview
获取学习概览统计。
