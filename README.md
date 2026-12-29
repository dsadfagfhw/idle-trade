# 估闲 · AI 二手闲置交易平台

> 一个「AI 智能估价 + C2C 二手闲置交易」的全栈项目。人人都能发布自己的闲置物品，AI 帮你自动写描述、估价、鉴定，然后完成真实的下单交易。

## 项目定位

- **C 端、所有人都能用**：二手闲置人人都能发布、能买，校园/同城即可冷启动。
- **AI Agent 是主角**：LangGraph 驱动的「智能估价 / 鉴定 / 描述生成 / 导购」Agent，而不是贴片功能。
- **硬核交易后端**：订单状态机、并发超卖、分布式锁、消息队列异步解耦、延迟队列取消超时订单。
- **全栈技术栈**：Spring Boot + Vue 3 + MySQL + Redis + RabbitMQ + Docker + Linux + LangChain/LangGraph。

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | Java 21 · Spring Boot 3.5 · MyBatis-Plus · Spring Security + JWT · Redisson(待加) |
| 前端 | Vue 3 · Vite · TypeScript · Pinia · Element Plus |
| 存储 | MySQL 8 · Redis 7 · MinIO(图片) · Chroma(向量库，待加) |
| 消息 | RabbitMQ |
| AI | Python 3.13 · FastAPI · LangChain · LangGraph · DeepSeek |
| 部署 | Docker Compose · Nginx · Linux |

## 目录结构

```
.
├── backend/        # Spring Boot 后端（业务/交易/鉴权/消息）
├── frontend/       # Vue 3 前端
├── ai-service/     # Python FastAPI + LangGraph AI 服务
├── deploy/         # docker-compose、Dockerfile、nginx 配置
└── docs/           # 架构与设计文档
```

## 快速开始

1. 安装 [Docker Desktop](https://www.docker.com/products/docker-desktop/)。
2. 启动基础设施：`cd deploy && docker compose up -d`
3. 启动后端：`cd backend && ./mvnw spring-boot:run`
4. 启动前端：`cd frontend && npm install && npm run dev`

> 详细架构与开发路线见 [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)。

## 开发路线（MVP 分期）

- **Phase 0**：项目骨架 + 基础设施（✅ 本仓库初始化）
- **Phase 1**：用户系统（注册/登录/JWT）+ 商品发布/浏览/搜索 + 图片上传
- **Phase 2**：AI 估价/鉴定 Agent（LangGraph + RAG）+ 异步任务（RabbitMQ）
- **Phase 3**：交易系统（下单/订单状态机/并发锁/延迟取消）
- **Phase 4**：社交（关注/点赞/评论/通知）+ AI 导购
- **Phase 5**：Docker 化 + Linux 部署 + 监控
