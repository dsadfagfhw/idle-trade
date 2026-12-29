# 估闲 · AI 二手闲置交易平台 — 架构与设计

## 1. 总体架构

```
                        浏览器 (Vue 3 + Element Plus)
                                │  HTTPS
                                ▼
                         Nginx (反向代理 / 静态资源)
                    ┌───────────┼───────────────┐
                    ▼           ▼               ▼
           Spring Boot 后端    前端静态资源      AI 服务 (FastAPI)
           (业务/交易/鉴权)                      (LangGraph 估价/导购)
                    │                           │
       ┌────────────┼───────────┐               │
       ▼            ▼           ▼               ▼
     MySQL       Redis      RabbitMQ         Chroma(向量库)
   (业务数据)   (缓存/锁)    (异步/延迟队列)   + DeepSeek(LLM)
       ▼
     MinIO (图片对象存储)
```

关键设计：**AI 服务与后端解耦成两个进程**，通过 HTTP（同步请求）+ RabbitMQ（异步任务）协作。
这样 LangChain/LangGraph 的 Python 生态不会被 Java 后端绑架，也天然形成了「慢 AI 任务」与「快业务响应」的异步边界。

## 2. 技术栈决策

| 决策 | 选择 | 理由 |
|---|---|---|
| 后端框架 | Spring Boot 3.5.x（而非 4.x） | MyBatis-Plus / Redisson / Knife4j 等生态兼容性最好、教程覆盖最广，先求稳 |
| ORM | MyBatis-Plus | 国内主流、面试常见 |
| 鉴权 | Spring Security + JWT | 标准、面试认可度高 |
| 分布式锁 | Redisson（Phase 3 加） | 处理下单并发超卖 |
| LLM | DeepSeek（deepseek-chat） | 便宜、国内可直连 |
| Embedding | BGE-m3（经 SiliconFlow / 本地） | 中文检索效果好，DeepSeek 无 embeddings API |
| 向量库 | Chroma（MVP）→ Milvus（扩展） | MVP 轻量，后期可平滑迁移 |
| 图片存储 | MinIO | 自托管、S3 兼容、Docker 一键起 |

## 3. 后端模块划分（按包分层，单体起步）

```
com.zyk.idletrade
├── common        # 统一返回 Result / 全局异常 / 常量 / 工具
├── config        # Security / Redis / RabbitMQ / MinIO / MyBatis-Plus 配置
├── auth          # 登录注册、JWT 签发与校验
├── user          # 用户信息、关注关系、信用分
├── goods         # 商品(闲置)发布、分类、搜索、图片
├── ai            # AI 估价/鉴定请求的编排、异步任务、结果回写
├── trade         # 订单、交易状态机、并发控制、延迟取消
└── message       # 通知、MQ 生产者/消费者
```

## 4. AI 估价 / 鉴定 Agent 设计（LangGraph）

核心卖点。用户发布闲置时，可选「AI 估价」，Agent 多步执行：

```
State: { item 描述/型号/成色/购入价/照片, 检索结果, 市场数据, 估价结论, 报告 }

Node 1  analyze_input     解析输入：归一化描述、抽取关键属性(品牌/型号/成色/瑕疵)
                          ──若信息不足，转「追问」分支(人工在环)──▶ 向用户提问
Node 2  retrieve_knowledge RAG 检索：在「行情知识库」+「平台历史商品」中检索相似物
Node 3  search_market     工具调用(可选)：联网搜当前市场价 / 查平台历史成交价
Node 4  estimate          综合生成：估价区间、依据、建议售价、成色说明
Node 5  format_report     结构化输出 JSON（前端渲染估价报告）
```

- 用 `StateGraph` + 条件边（信息不足 → 追问 → 回到 analyze），能充分体现 LangGraph 的**状态机 + 多步 Agent + 工具调用 + 人在环**。
- RAG 知识库：品牌/型号/真伪鉴别点/成色标准/行情区间，需要你后续沉淀种子数据（这是本项目最关键的数据资产）。

## 5. 核心异步流程（RabbitMQ）

| 场景 | 机制 |
|---|---|
| 发布后 AI 描述/估价 | 生产者投递 → AI 服务消费 → 回写结果 → 前端轮询/WebSocket 推送 |
| 下单后库存/订单 | 订单创建 → 异步扣减库存 → 消息可靠投递 + 幂等 |
| 未付款超时取消 | 延迟队列（死信 / 延迟交换机）→ 关闭订单、回滚库存 |
| 系统通知 | 关注/成交/被点赞 → 异步发站内信 + 推送 |

## 6. 关键难点（也是面试亮点）

1. **并发超卖**：Redisson 分布式锁 / Redis 原子扣减 + 数据库乐观锁兜底。
2. **消息可靠性**：生产者 confirm、消费者手动 ack、幂等消费（唯一键 + 状态机）。
3. **订单状态机**：待付款 → 已付款 → 待发货 → 已发货 → 已完成 / 已取消，严格校验状态流转。
4. **AI 估价准确性**：RAG 数据质量 + 工具调用实时行情 + 输出结构化校验。
5. **AI 任务异步化**：慢 AI 请求不阻塞业务线程，走 MQ + 结果回写。

## 7. MVP 分期路线

- **Phase 0**：骨架 + docker-compose 基础设施（本仓库）
- **Phase 1**：注册登录(JWT) + 商品发布(MinIO 图片) + 列表/详情/搜索
- **Phase 2**：AI 估价 Agent（FastAPI + LangGraph + RAG）+ MQ 异步任务
- **Phase 3**：交易（下单/状态机/并发锁/延迟取消）
- **Phase 4**：社交 + AI 导购 + 通知
- **Phase 5**：Docker 化部署 + Nginx + Linux + 监控(Actuator/Prometheus)
