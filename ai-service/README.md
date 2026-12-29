# ai-service — 估闲 AI 服务

估闲 · AI 二手闲置交易平台的 AI 服务，基于 **Python FastAPI + LangChain + LangGraph**。

负责：智能估价 / 鉴定 / 商品描述生成 / AI 导购等能力，通过 HTTP（同步）+ RabbitMQ（异步，待加）与 Spring Boot 后端协作。

## 目录结构

```
ai-service/
├── app/
│   ├── main.py            # FastAPI 入口，/api/ai/estimate
│   ├── config.py          # 环境变量 / .env 配置
│   ├── schemas.py         # 请求/响应与结构化输出模型
│   ├── llm.py             # DeepSeek 对话模型工厂
│   ├── rag.py             # BGE-m3 向量化 + Chroma 检索
│   └── agent/
│       ├── state.py       # LangGraph AgentState
│       ├── prompts.py     # 各节点提示词
│       ├── nodes.py       # 五个节点：analyze→retrieve→market→estimate→format
│       └── graph.py       # StateGraph 组装 + 条件边
├── seed_data/
│   └── market_knowledge.json  # 行情知识种子数据
├── seed.py                # 把种子数据向量化写入 Chroma
├── requirements.txt
└── .env.example
```

## 估价 Agent 流程（LangGraph）

```
analyze_input ──信息不足──▶ END（返回追问，人工在环）
      │ 信息充足
      ▼
retrieve_knowledge（RAG 检索行情知识）
      ▼
search_market（MVP 复用检索结果，预留联网工具位）
      ▼
estimate（综合生成估价区间/建议售价/依据）
      ▼
format_report（结构化 JSON 报告）
```

## 快速开始

```bash
# 1. 建虚拟环境 + 装依赖
python -m venv .venv
.venv/Scripts/activate          # Windows
pip install -r requirements.txt -i https://pypi.tuna.tsinghua.edu.cn/simple

# 2. 配置密钥
cp .env.example .env            # 填入 DEEPSEEK_API_KEY（必填）、SILICONFLOW_API_KEY（RAG 可选）

# 3. （可选）灌入行情知识做 RAG
python seed.py

# 4. 启动服务（8000 端口）
uvicorn app.main:app --reload --port 8000
```

验证：

```bash
curl http://localhost:8000/health
curl -X POST http://localhost:8000/api/ai/estimate \
  -H "Content-Type: application/json" \
  -d '{"title":"iPhone 14 Pro 256G 国行","description":"95新，无拆修，电池健康91%","category":"手机","brand":"苹果","model":"iPhone 14 Pro","condition":"95新","original_price":8999}'
```

> Windows 下 `curl -d` 传中文可能有编码问题（会报 body 解析失败），推荐直接用 `smoke_test.py` 一键跑通 `/health` + 估价 + 追问三条链路：
>
> ```bash
> .venv/Scripts/python.exe smoke_test.py
> ```

## 依赖的两个外部 API

| 用途 | 服务 | 模型 | 是否必须 |
|---|---|---|---|
| 估价/解析对话模型 | DeepSeek | deepseek-chat | ✅ 必须 |
| 向量化 + RAG 检索 | SiliconFlow | BAAI/bge-m3 | ⚠️ 可选（不填则退化为纯 LLM 估价） |

## Phase 2 后续（待做）

- RabbitMQ 异步任务：后端发布商品后投递 → 本服务消费 → 估价结果回写 → 前端轮询。
- 图像理解：接入多模态模型解析商品图片（当前 `images` 字段仅透传未使用）。
- 联网工具调用：`search_market` 接入 Tavily/爬虫实时行情。
- 行情知识库扩充：沉淀更多品牌/型号/成色标准/真伪鉴别点（最关键的数据资产）。
