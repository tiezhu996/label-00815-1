# 英语阅读+听力训练系统 - 测试方案与测试用例

> 本文档响应 Prompt 输出要求 6：输出词库匹配准确率测试用例、功能完整性测试用例（含听力）、并发性能测试用例（基于 JMH/Postman），并验证离线部署的可用性。

---

## 1. 测试方案概述

### 1.1 测试目标

| 测试类型 | 目标 |
|---------|------|
| 词库匹配准确率 | 验证智能匹配算法根据学员词汇水平推荐材料的准确性与合理性 |
| 功能完整性 | 覆盖管理端/学员端核心流程，重点验证听力全流程 |
| 并发性能 | 使用 JMH 进行接口/算法压测，使用 Postman 进行 API 负载测试 |
| 离线部署 | 验证 Docker 离线环境下的可用性 |

### 1.2 测试范围

- **后端**：Spring Boot API（认证、词库、阅读、听力、测试、学习记录）
- **算法**：MatchingService 推荐算法、词库匹配逻辑
- **部署**：docker-compose 离线镜像启动与基本连通性

### 1.3 测试环境

| 项目 | 要求 |
|------|------|
| JDK | 1.8.0_451 |
| 数据库 | PostgreSQL 15 |
| Redis | 7.x |
| 端口 | 后端 8080，管理端 8081，学员端 8082 |

---

## 2. 词库匹配准确率测试用例

### 2.1 匹配算法说明

系统通过 `MatchingService` 实现：
- 根据 `vocabularyLevel`（小学 ELEMENTARY / 初中 MIDDLE_SCHOOL / 高中 HIGH_SCHOOL / 大学 COLLEGE）查询对应 `VocabularyLevel`
- 获取当前等级及相邻等级的材料（`getTargetLevelIds`）
- 排除用户已学习过的材料
- 按未学习优先、难度匹配度排序

### 2.2 测试用例

| 用例编号 | 用例名称 | 前置条件 | 输入 | 预期结果 |
|---------|---------|---------|------|---------|
| VM-01 | 小学等级推荐阅读 | 数据库有等级 1 的阅读材料 | userId=2, vocabularyLevel=ELEMENTARY, limit=6 | 返回材料 levelId 为 1 或相邻等级，status=1 |
| VM-02 | 初中等级推荐听力 | 数据库有等级 2 的听力材料 | userId=2, vocabularyLevel=MIDDLE_SCHOOL, limit=6 | 返回材料 levelId 为 2 或相邻等级 |
| VM-03 | 未学习材料优先 | 用户有阅读记录 materialId=1 | userId=2, vocabularyLevel=MIDDLE_SCHOOL | 推荐列表中 materialId=1 靠后或不在前 6 |
| VM-04 | 无效等级返回空 | - | vocabularyLevel=INVALID | 返回空列表 |
| VM-05 | 新用户推荐 | 无学习记录 | userId=999, vocabularyLevel=HIGH_SCHOOL | 返回该等级材料，按 viewCount 排序 |

### 2.3 执行步骤（API 验证）

```bash
# 1. 登录获取 Token（测试账号见 README：user/user123）
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"user123"}'
# 记录返回的 token

# 2. 调用推荐阅读（词库匹配）
curl -X GET "http://localhost:8080/api/student/reading/recommend?limit=6" \
  -H "Authorization: Bearer <TOKEN>"

# 3. 调用推荐听力
curl -X GET "http://localhost:8080/api/student/listening/recommend?limit=6" \
  -H "Authorization: Bearer <TOKEN>"
```

### 2.4 验收标准

- 推荐材料 `levelId` 与用户 `vocabularyLevel` 映射的等级一致或相邻
- 已学习材料优先排在后面
- 空/非法等级返回 `[]`，不抛异常

---

## 3. 功能完整性测试用例（含听力）

### 3.1 管理端功能

| 用例编号 | 模块 | 用例名称 | 步骤 | 预期结果 |
|---------|------|---------|------|---------|
| F-ADM-01 | 认证 | 管理员登录 | 1. POST /api/auth/login，username=admin, password=admin123 | 返回 token、role=ADMIN |
| F-ADM-02 | 仪表盘 | 统计接口 | 1. GET /api/admin/dashboard/stats（带 token） | 返回 vocabCount、readingCount、listeningCount 等 |
| F-ADM-03 | 词库 | 分页列表 | 1. GET /api/admin/vocabulary?current=1&size=10 | 分页数据，含 levelId、status |
| F-ADM-04 | 词库 | 新增词汇 | 1. POST /api/admin/vocabulary，body 含 word、meaning、levelId | 201，列表可见新词 |
| F-ADM-05 | 阅读 | 分页+发布 | 1. GET /api/admin/reading 2. POST 发布 | 列表正常，发布后 status=1 |
| F-ADM-06 | 听力 | 分页列表 | 1. GET /api/admin/listening | 返回 audioUrl、duration |
| F-ADM-07 | 听力 | 音频上传 | 1. POST /api/admin/listening/upload-audio，multipart file | 返回 url，可播放 |
| F-ADM-08 | 听力 | 新增听力材料 | 1. POST /api/admin/listening，body 含 title、audioUrl、levelId | 201 |
| F-ADM-09 | 测试题 | 按材料查询 | 1. GET /api/admin/questions/by-material?materialType=READING&materialId=1 | 返回题目列表 |
| F-ADM-10 | 学员 | 用户列表 | 1. GET /api/admin/users?role=STUDENT | 分页学员列表 |
| F-ADM-11 | 分类 | 分类选项 | 1. GET /api/admin/categories/options?type=VOCABULARY | 返回 {id, name} 列表 |

### 3.2 学员端功能（含听力全流程）

| 用例编号 | 模块 | 用例名称 | 步骤 | 预期结果 |
|---------|------|---------|------|---------|
| F-STU-01 | 认证 | 学员注册 | 1. POST /api/auth/register，含 vocabularyLevel | 201，返回 token |
| F-STU-02 | 认证 | 学员登录 | 1. POST /api/auth/login，username=user, password=user123 | 返回 token、role=STUDENT |
| F-STU-03 | 阅读 | 推荐+详情 | 1. GET recommend 2. GET /api/student/reading/1 | 列表+详情含 content |
| F-STU-04 | 听力 | 推荐列表 | 1. GET /api/student/listening/recommend?limit=6 | 返回听力材料，含 audioUrl |
| F-STU-05 | 听力 | 听力详情 | 1. GET /api/student/listening/1 | 返回 title、audioUrl、transcript |
| F-STU-06 | 听力 | 音频播放 | 1. 前端访问 audioUrl | 音频可播放 |
| F-STU-07 | 测试 | 获取题目 | 1. GET /api/student/test/questions?materialType=READING&materialId=1 | 返回题目，无 correctAnswer |
| F-STU-08 | 测试 | 提交批改 | 1. POST /api/student/test/submit，含 answers、timeSpent | 返回 score、correctCount、answers 含 correct |
| F-STU-09 | 测试 | 听力测试 | 1. questions materialType=LISTENING 2. submit | 听力材料题目可作答并批改 |
| F-STU-10 | 学习记录 | 保存进度 | 1. POST /api/student/learning/record，progress、duration | 200 |
| F-STU-11 | 收藏 | 收藏词汇 | 1. POST /api/student/favorites?vocabularyId=1 | 200 |
| F-STU-12 | 查词 | 精确查词 | 1. GET /api/student/vocabulary/search?word=apple | 返回释义 |
| F-STU-13 | 个人中心 | 学习概览 | 1. GET /api/student/learning/overview | 含 readingCount、listeningCount、averageScore |
| F-STU-14 | 个人中心 | 测试记录 | 1. GET /api/student/test/records | 历史测试记录 |

### 3.3 听力专项验收

| 检查项 | 验证方式 | 通过标准 |
|--------|---------|---------|
| 音频上传 | 管理端上传 mp3 | 返回 URL，数据库 audio_url 有值 |
| 音频播放 | 学员端播放器 | 可播放、进度条、暂停/继续 |
| 听力测试题 | 进入听力材料测试 | 题目加载、提交后批改 |
| 原文对照 | 听力详情页 | transcript 与音频对应 |

---

## 4. 并发性能测试

### 4.1 Postman 负载测试

**使用 Postman Runner 或 Newman 进行并发请求。**

#### 4.1.1 准备

1. 导入 `docs/postman/english-learning-api-tests.json`
2. 设置环境变量 `baseUrl=http://localhost:8080`，`token=<登录后获取>`

#### 4.1.2 场景设计

| 场景 | 接口 | 并发数 | 迭代次数 | 预期 QPS |
|------|------|--------|----------|---------|
| 登录 | POST /api/auth/login | 10 | 100 | ≥ 50 |
| 推荐阅读 | GET /api/student/reading/recommend | 20 | 50 | ≥ 100 |
| 推荐听力 | GET /api/student/listening/recommend | 20 | 50 | ≥ 100 |
| 词汇搜索 | GET /api/student/vocabulary/search?word=apple | 30 | 100 | ≥ 150 |
| 仪表盘 | GET /api/admin/dashboard/stats | 5 | 20 | ≥ 20 |

#### 4.1.3 执行命令（Newman）

```bash
npm install -g newman newman-reporter-htmlextra
newman run docs/postman/english-learning-api-tests.json \
  -e docs/postman/env.json \
  --reporters cli,htmlextra \
  --reporter-htmlextra-export report.html
```

### 4.2 JMH 微基准测试

用于评估核心算法（词库匹配、推荐逻辑）的吞吐量与延迟。

#### 4.2.1 依赖配置

已在 `backend/pom.xml` 中添加 JMH 依赖（jmh-core、jmh-generator-annprocess）。

#### 4.2.2 运行方式

```bash
cd backend
mvn clean test-compile exec:java
```

#### 4.2.3 基准用例说明

| Benchmark | 说明 | 指标 |
|-----------|------|------|
| extractUniqueWords | 模拟 analyzeTextDifficulty 文本分词与去重 | ops/s |
| wordCount | 按空格分词统计词数 | ops/s |

#### 4.2.4 参考验收

- `extractUniqueWords`：单线程 ≥ 100,000 ops/s（纯 Java 文本处理）
- 无明显 GC 压力或 OOM

---

## 5. 离线部署可用性验证

### 5.1 验证步骤

| 步骤 | 操作 | 验收标准 |
|------|------|---------|
| 1 | 导出镜像 `docker save -o images.tar ...` | 无报错 |
| 2 | 离线环境 `docker load -i images.tar` | 镜像加载成功 |
| 3 | `docker-compose up -d` | 6 个容器运行 |
| 4 | 访问 http://localhost:8081 | 管理端可登录 |
| 5 | 访问 http://localhost:8082 | 学员端可登录 |
| 6 | 执行 F-ADM-01、F-STU-02 | 登录成功 |
| 7 | 执行 F-STU-04、F-STU-05 | 听力推荐与详情正常 |

### 5.2 检查清单

- [ ] PostgreSQL 数据已初始化（init.sql）
- [ ] Redis 可连接
- [ ] 前后端可访问后端 API（跨域正常）
- [ ] 中文显示无乱码
- [ ] 音频文件可上传、可播放

---

## 6. 测试交付物清单

| 交付物 | 路径 | 说明 |
|--------|------|------|
| 测试方案文档 | `docs/test_plan.md` | 本文档 |
| Postman 集合 | `docs/postman/english-learning-api-tests.json` | 可导入执行 |
| Postman 环境 | `docs/postman/env.json` | 环境变量模板 |
| JMH 基准 | `backend/src/test/java/.../benchmark/MatchingBenchmark.java` | 算法压测 |

---

## 7. 附录：Postman 集合结构

```
English Learning API Tests
├── 认证
│   ├── 管理员登录
│   └── 学员登录
├── 管理端
│   ├── 仪表盘统计
│   ├── 词汇列表
│   ├── 阅读列表
│   ├── 听力列表
│   └── 用户列表
├── 学员端
│   ├── 推荐阅读
│   ├── 推荐听力
│   ├── 获取测试题
│   ├── 提交测试
│   ├── 查词
│   └── 学习概览
└── 性能测试（Runner 并发）
```
