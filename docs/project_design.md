# 项目设计文档 - 英语阅读+听力训练系统

## 1. 系统架构

```mermaid
flowchart TD
    subgraph Client["客户端"]
        FA["管理后台\n(Vue 3 + Element Plus)\nPort: 13081"]
        FU["学员端\n(Vue 3 + Element Plus)\nPort: 13082"]
    end

    subgraph Backend["后端服务"]
        API["Spring Boot API\n(JDK 1.8 + Maven)\nPort: 13080"]
        SEC["Spring Security\n+ JWT"]
        MATCH["智能匹配引擎\n(词汇水平 → 材料推荐)"]
    end

    subgraph DataLayer["数据层"]
        PG["PostgreSQL 15\n(持久化存储)\nPort: 15432"]
        RD["Redis 7\n(缓存 + 会话)\nPort: 16379"]
        FS["文件存储\n(/data/uploads)"]
    end

    FA -->|HTTP/REST| API
    FU -->|HTTP/REST| API
    API --> SEC
    API --> MATCH
    API --> PG
    API --> RD
    API --> FS
```

## 2. 数据模型

```mermaid
erDiagram
    SYS_USER ||--o{ LEARNING_RECORD : "学习"
    SYS_USER ||--o{ TEST_RECORD : "测试"
    SYS_USER ||--o{ FAVORITE_WORD : "收藏"
    
    VOCABULARY_LEVEL ||--o{ VOCABULARY : "包含"
    VOCABULARY_LEVEL ||--o{ READING_MATERIAL : "分级"
    VOCABULARY_LEVEL ||--o{ LISTENING_MATERIAL : "分级"
    
    CATEGORY ||--o{ READING_MATERIAL : "分类"
    CATEGORY ||--o{ LISTENING_MATERIAL : "分类"
    
    READING_MATERIAL ||--o{ QUESTION : "配套测试"
    LISTENING_MATERIAL ||--o{ QUESTION : "配套测试"
    
    VOCABULARY ||--o{ FAVORITE_WORD : "被收藏"

    SYS_USER {
        bigint id PK
        varchar username UK
        varchar password
        varchar nickname
        varchar role
        varchar vocabulary_level
        int status
    }
    
    VOCABULARY {
        bigint id PK
        varchar word
        varchar phonetic
        text meaning
        bigint level_id FK
        int difficulty
        int status
    }
    
    READING_MATERIAL {
        bigint id PK
        varchar title
        text content
        bigint category_id FK
        bigint level_id FK
        int difficulty
        int status
    }
    
    LISTENING_MATERIAL {
        bigint id PK
        varchar title
        varchar audio_url
        text transcript
        bigint level_id FK
        int difficulty
        int duration
        int status
    }
    
    QUESTION {
        bigint id PK
        varchar material_type
        bigint material_id
        text question_text
        varchar correct_answer
        int score
    }
```

## 3. 接口清单

### 认证模块
- `POST /api/auth/login` — 用户登录（返回 JWT Token）
- `POST /api/auth/register` — 学员注册

### 管理端 — 仪表盘
- `GET /api/admin/dashboard/stats` — 获取统计概览

### 管理端 — 词汇管理
- `GET /api/admin/vocabulary` — 词汇分页列表
- `GET /api/admin/vocabulary/levels` — 获取所有词汇等级
- `POST /api/admin/vocabulary` — 新增词汇
- `PUT /api/admin/vocabulary/{id}` — 更新词汇
- `DELETE /api/admin/vocabulary/{id}` — 删除词汇
- `PUT /api/admin/vocabulary/{id}/status` — 审核词汇

### 管理端 — 阅读管理
- `GET /api/admin/reading` — 阅读材料分页列表
- `POST /api/admin/reading` — 新增阅读材料
- `PUT /api/admin/reading/{id}` — 更新阅读材料
- `DELETE /api/admin/reading/{id}` — 删除阅读材料
- `PUT /api/admin/reading/{id}/publish` — 发布
- `PUT /api/admin/reading/{id}/unpublish` — 下架

### 管理端 — 听力管理
- `GET /api/admin/listening` — 听力材料分页列表
- `POST /api/admin/listening/upload-audio` — 上传音频文件
- `POST /api/admin/listening` — 新增听力材料
- `PUT /api/admin/listening/{id}` — 更新听力材料
- `DELETE /api/admin/listening/{id}` — 删除听力材料
- `PUT /api/admin/listening/{id}/publish` — 发布
- `PUT /api/admin/listening/{id}/unpublish` — 下架

### 管理端 — 用户管理
- `GET /api/admin/users` — 用户分页列表
- `PUT /api/admin/users/{id}` — 更新用户
- `PUT /api/admin/users/{id}/status` — 启用/禁用
- `DELETE /api/admin/users/{id}` — 删除用户

### 管理端 — 测试题管理
- `GET /api/admin/questions` — 获取材料的测试题
- `POST /api/admin/questions` — 新增测试题
- `PUT /api/admin/questions/{id}` — 更新测试题
- `DELETE /api/admin/questions/{id}` — 删除测试题

### 学员端 — 阅读
- `GET /api/student/reading` — 阅读材料列表（已发布）
- `GET /api/student/reading/{id}` — 阅读材料详情
- `GET /api/student/reading/recommend` — 智能推荐阅读

### 学员端 — 听力
- `GET /api/student/listening` — 听力材料列表
- `GET /api/student/listening/{id}` — 听力材料详情
- `GET /api/student/listening/recommend` — 智能推荐听力

### 学员端 — 学习与测试
- `POST /api/student/learning/record` — 保存学习记录
- `GET /api/student/learning/recent` — 最近学习记录
- `GET /api/student/learning/overview` — 学习概览
- `GET /api/student/test/questions` — 获取测试题
- `POST /api/student/test/submit` — 提交测试答案
- `GET /api/student/test/recent` — 最近测试记录

### 学员端 — 词汇
- `GET /api/student/vocabulary/search` — 精确查词
- `GET /api/student/vocabulary/fuzzy` — 模糊搜索
- `POST /api/student/favorites` — 收藏词汇
- `DELETE /api/student/favorites/{vocabularyId}` — 取消收藏
- `GET /api/student/favorites` — 收藏列表
- `PUT /api/student/favorites/{id}/mastered` — 标记已掌握

### 学员端 — 个人中心
- `GET /api/student/profile` — 获取个人信息
- `PUT /api/student/profile` — 更新个人信息

## 4. 页面清单

### 管理后台 (frontend-admin)
| 页面 | 路由 | 功能 |
|------|------|------|
| 登录页 | /login | 管理员登录 |
| 仪表盘 | /dashboard | 数据概览 + ECharts 图表 |
| 词汇管理 | /vocabulary | 词库 CRUD + 审核 + 分级 |
| 阅读管理 | /reading | 阅读材料 CRUD + 发布 |
| 听力管理 | /listening | 听力材料 CRUD + 音频上传 |
| 学员管理 | /students | 学员信息 + 学习数据 |
| 管理员管理 | /admins | 管理员账号 CRUD |
| 分类管理 | /categories | 主题分类 CRUD |
| 测试题管理 | /questions | 测试题 CRUD |

### 学员端 (frontend-user)
| 页面 | 路由 | 功能 |
|------|------|------|
| 登录页 | /login | 学员登录 |
| 注册页 | /register | 学员注册 + 词汇等级选择 |
| 首页 | / | 学习概览 + 智能推荐 |
| 阅读列表 | /reading | 按难度/主题浏览 |
| 阅读详情 | /reading/:id | 阅读 + 查词 + 收藏 |
| 听力列表 | /listening | 按难度/主题浏览 |
| 听力详情 | /listening/:id | 播放 + 原文 + 查词 |
| 测试 | /test | 答题 + 批改 + 解析 |
| 个人中心 | /profile | 信息编辑 + 学习记录 |
| 收藏词汇 | /favorites | 生词本 + 掌握标记 |

## 5. 示例数据规划

### 核心业务实体
| 实体 | 示例条数 | 说明 |
|------|----------|------|
| 词汇等级 | 4 条 | 小学/初中/高中/大学 |
| 词库 | 25 条 | 每个等级 5-7 个单词 |
| 分类 | 10 条 | 阅读 5 个 + 听力 5 个 |
| 阅读材料 | 5 篇 | 覆盖不同等级和主题 |
| 听力材料 | 5 条 | 覆盖不同等级和类型 |
| 测试题 | 10 题 | 阅读 5 题 + 听力 5 题 |
| 用户 | 5 个 | 1 管理员 + 4 学员 |
| 学习记录 | 12 条 | 覆盖多用户多材料 |
| 测试记录 | 6 条 | 不同分数段 |
| 收藏词汇 | 9 条 | 含已掌握/未掌握 |

### 仪表盘图表数据
- 每日活跃用户：最近 7 天数据，2-3 个时间点
- 各等级学习完成：4 个等级均有数据
- 测试成绩分布：优秀/良好/及格/不及格均有记录

## 6. 前端设计规范

### 6.1 设计方向
- 美学风格：学术科技 + 毛玻璃层叠
- 设计关键词：知识、专业、清晰、层次、现代
- 管理端偏学术蓝科技感，学员端偏清新自然绿

### 6.2 色彩体系
**管理端**
- 主色 (Primary): #2563EB — 导航、按钮、链接
- 辅色 (Secondary): #7C3AED — 强调区域、徽章
- 强调色 (Accent): #F59E0B — 通知、重要操作

**学员端**
- 主色 (Primary): #10B981 — 成长、学习进度
- 辅色 (Secondary): #3B82F6 — 信息、链接
- 强调色 (Accent): #F59E0B — 成就、收藏

### 6.3 字体体系
- 标题字体: Lexend (管理端) / Quicksand (学员端) — Google Fonts
- 正文字体: Noto Sans SC — Google Fonts
- 字号阶梯: xs(12) / sm(14) / base(16) / lg(18) / xl(20) / 2xl(24)

### 6.4 间距与布局
- 基准单位: 4px
- 间距阶梯: 4/8/12/16/24/32/48/64
- 响应式断点: sm(640) / md(768) / lg(1024) / xl(1280)

### 6.5 组件规范
- 圆角: sm(4) / md(8) / lg(12) / xl(16)
- 阴影: 3 级
- 卡片: 半透明毛玻璃效果

### 6.6 动效规范
- 快速: 150ms / 中速: 250ms / 慢速: 400ms
- 缓动: cubic-bezier(0.4, 0, 0.2, 1)
- 页面入场: fadeInUp 交错动画
- 路由切换: fade + translateY

### 6.7 平台适配说明
- 目标: Web 浏览器（桌面 + 移动端响应式）
- 管理端: 1024px+ 最佳，支持侧边栏折叠
- 学员端: 375px+ 全响应式，底部 Tab 导航

### 6.8 图片与媒体资源
- 登录页背景: 学术几何网格 + 光球效果 (CSS 生成)
- 封面图: 使用 Unsplash 免费图片
- 图标: Element Plus 内置图标集
