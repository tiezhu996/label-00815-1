# 英语阅读+听力训练系统

基于 Spring Boot + Vue 3 + PostgreSQL 的全栈英语学习平台，支持阅读训练、听力训练、智能匹配推荐和 Docker 离线交付。

## 1. How to Run

### 使用 Docker（推荐）

```bash
docker-compose up --build -d
```

启动后访问:
- 管理后台: http://localhost:8081
- 学员端: http://localhost:8082
- 后端 API: http://localhost:8080

### 本地开发

**后端**
```bash
cd backend
mvn spring-boot:run
```

**管理后台前端**
```bash
cd frontend-admin
npm install
npm run dev
```

**学员端前端**
```bash
cd frontend-user
npm install
npm run dev
```

**数据库**
- 启动 PostgreSQL（端口 5432，库名 english_learning）
- 执行 `database-postgresql/init.sql` 初始化数据

**Redis**
- 启动 Redis（端口 6379，密码 redis123）

## 2. Services

| 服务 | 端口 | 说明 |
|------|------|------|
| 管理后台 | 8081 | Vue 3 + Element Plus 管理端 |
| 学员端 | 8082 | Vue 3 + Element Plus 学员端 |
| 后端 API | 8080 | Spring Boot (JDK 1.8) |
| PostgreSQL | 5432 | 数据库 |
| Redis | 6379 | 缓存 |

## 3. 测试账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | admin123 | 拥有所有管理权限 |
| 普通用户 | user | user123 | 学员基本功能权限 |

## 4. 题目内容

请基于以下技术栈开发"英语阅读+听力训练系统"，并支持Docker离线交付： 
【技术栈约束】 
- 后端：Spring Boot（适配JDK 1.8.0_451）、Maven 3.9.11、Java 1.8语法； 
- 前端：Vue（适配Node.js v22.17.0）； 
- 数据库：PostgreSQL； 
- 部署：Docker容器化，支持离线环境交付使用； 
- 新增核心：听力功能全流程（音频上传/播放/配套测试/学习记录）。 

【核心开发要求】 
1. 架构设计： 
- 明确Spring Boot后端服务层、词库匹配引擎层、Vue前端交互层的职责边界； 
- 划分管理端/学员端模块，输出分层架构图（文字描述+模块交互逻辑）； 
- 保障架构可维护性，适配JDK 1.8的特性约束。 

2. 核心模块实现： 
- 分级词库构建：设计词库分级规则（如小学/初中/高中/大学），实现词库增删改查的Spring Boot接口； 
- 智能匹配算法：用Java 1.8实现"文本/听力材料-词库"匹配算法（输入学员词汇水平，输出匹配的阅读/听力材料），优化检索效率； 
- 听力模块：实现音频文件上传（存储路径落PostgreSQL）、前端Vue音频播放（适配主流浏览器）、听力测试题批改逻辑。 

3. 管理端功能（Spring Boot+Vue）： 
- 管理员账号CRUD（基于Spring Security）； 
- 词库/阅读材料/听力材料的审核、分类、难度分级管理； 
- 学员学习数据统计：用ECharts实现词汇掌握率、阅读完成率、听力完成率的图表展示，数据从PostgreSQL查询。 

4. 学员端功能（Spring Boot+Vue）： 
- 基于JWT的注册登录、个人中心（展示词汇/阅读/听力学习记录）； 
- 阅读/听力材料按难度/主题检索（PostgreSQL索引优化）； 
- 阅读/听力过程中陌生词汇一键查询、收藏（Redis缓存优化，适配离线场景）； 
- 阅读/听力测试题作答+即时批改，自动生成学习报告。 

5. 数据库设计： 
- 输出PostgreSQL建表SQL（词库表、阅读材料表、听力材料表、学员信息表、学习记录表），包含字段、类型、主键/外键、索引； 
- 优化表关联与索引，支撑词库匹配的实时性； 
- 设计离线场景下的数据存储策略（如本地缓存兜底）。 

6. 测试方案： 
- 输出词库匹配准确率测试用例、功能完整性测试用例（含听力）、并发性能测试用例（基于JMH/Postman）； 
- 验证离线部署的可用性。 

7. Docker离线交付： 
- 编写后端Dockerfile（基于JDK 1.8镜像）、前端Dockerfile（基于Node.js v22.17.0镜像）、PostgreSQL Dockerfile； 
- 编写docker-compose.yml，实现前后端+数据库一键启动； 
- 说明离线依赖包的打包方式（Maven离线仓库、Node.js离线包）。

## 5. 文档索引

| 文档 | 路径 |
|------|------|
| 系统设计 | `docs/project_design.md` |
| API 接口 | `docs/api_documentation.md` |
| 测试方案 | `docs/test_plan.md`（含词库匹配、功能完整性、JMH/Postman 并发性能） |
| Postman 集合 | `docs/postman/english-learning-api-tests.json` |

## 6. 项目结构

```
english-learning/
├── backend/                    # Spring Boot 后端 (JDK 1.8)
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/english/learning/
│       ├── config/             # 配置类 (Security, CORS, Redis, JWT)
│       ├── common/             # 通用类 (Result, 全局异常, JWT工具)
│       ├── entity/             # 数据实体
│       ├── dto/                # 数据传输对象
│       ├── mapper/             # MyBatis-Plus Mapper
│       ├── service/            # 业务逻辑层
│       ├── controller/         # API 控制器
│       └── filter/             # JWT 过滤器
├── frontend-admin/             # Vue 3 管理后台
│   ├── package.json
│   ├── Dockerfile
│   └── src/
│       ├── api/                # 接口请求封装
│       ├── stores/             # Pinia 状态管理
│       ├── views/              # 页面组件
│       ├── layouts/            # 布局组件
│       ├── router/             # 路由配置
│       └── styles/             # 全局样式 + Design Tokens
├── frontend-user/              # Vue 3 学员端
│   ├── package.json
│   ├── Dockerfile
│   └── src/
│       ├── api/
│       ├── stores/
│       ├── views/
│       ├── components/         # 音频播放器, 查词弹窗等
│       ├── layouts/
│       ├── router/
│       └── styles/
├── database-postgresql/        # PostgreSQL 初始化
│   ├── Dockerfile
│   └── init.sql
├── docs/                       # 项目文档
│   ├── project_design.md       # 系统设计文档
│   ├── api_documentation.md    # API 接口文档
│   ├── test_plan.md            # 测试方案/测试用例/并发性能（JMH/Postman）
│   └── postman/                # Postman 集合
├── docker-compose.yml          # 一键启动编排
└── README.md
```

## 7. 功能清单

### 管理端功能
- [x] 管理员登录 (JWT 认证)
- [x] 数据仪表盘 (ECharts 图表展示)
- [x] 词库管理 (CRUD + 分级 + 审核)
- [x] 阅读材料管理 (CRUD + 分类 + 发布)
- [x] 听力材料管理 (CRUD + 音频上传 + 发布)
- [x] 测试题管理 (CRUD + 关联材料)
- [x] 学员管理 (查看 + 状态切换)
- [x] 管理员管理 (CRUD)
- [x] 分类管理 (阅读/听力分类)

### 学员端功能
- [x] 注册/登录 (JWT + 词汇等级选择)
- [x] 首页 (学习概览 + 智能推荐)
- [x] 阅读训练 (按难度/主题检索 + 阅读 + 查词)
- [x] 听力训练 (音频播放 + 原文对照 + 查词)
- [x] 在线测试 (阅读/听力配套题目 + 即时批改)
- [x] 词汇收藏 (一键收藏 + 掌握标记)
- [x] 个人中心 (学习记录 + 测试记录 + 信息编辑)
- [x] 智能匹配推荐 (基于词汇水平)

### 核心算法
- [x] 词库匹配引擎 (文本-词库匹配分析)
- [x] 智能推荐算法 (词汇水平 + 历史记录 + 难度偏好)
- [x] Redis 缓存优化 (词汇查询 + 收藏状态)

### 部署交付
- [x] Docker 容器化 (前后端+数据库+缓存)
- [x] docker-compose 一键启动
- [x] 离线部署支持

## 编码说明

本项目所有文件使用 UTF-8 编码，确保中文正常显示：
- 源代码：UTF-8 without BOM
- 数据库：PostgreSQL UTF8
- 配置文件：UTF-8
- Docker 容器：LANG=C.UTF-8

## 离线部署说明

### 导出 Docker 镜像
```bash
# 先构建所有镜像
docker-compose build

# 导出镜像
docker save -o english-learning-images.tar \
  label-00815-backend \
  label-00815-frontend-admin \
  label-00815-frontend-user \
  label-00815-postgres \
  redis:7-alpine \
  nginx:alpine

# 打包项目文件
tar -czf english-learning-offline.tar.gz \
  docker-compose.yml \
  english-learning-images.tar
```

### 离线环境部署
```bash
# 解压
tar -xzf english-learning-offline.tar.gz

# 加载镜像
docker load -i english-learning-images.tar

# 启动
docker-compose up -d
```

### Maven 离线仓库
```bash
cd backend
mvn dependency:go-offline -Dmaven.repo.local=./offline-repo
# 将 offline-repo 目录一起打包交付
```

### Node.js 离线包
```bash
cd frontend-admin && npm pack && cd ..
cd frontend-user && npm pack && cd ..
# 或将 node_modules 目录一起打包
```
