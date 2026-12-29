"""FastAPI 入口：暴露 AI 估价 HTTP 接口，与 Spring Boot 后端协作。"""
from fastapi import FastAPI

from .agent.graph import graph
from .schemas import EstimateRequest, EstimateResponse

app = FastAPI(title="估闲 AI 服务", version="0.1.0")


@app.get("/health")
def health():
    return {"status": "ok"}


@app.post("/api/ai/estimate", response_model=EstimateResponse)
def estimate(req: EstimateRequest) -> EstimateResponse:
    """同步估价（MVP）。Phase 2 后半段会改成走 RabbitMQ 异步 + 结果回写。"""
    try:
        result = graph.invoke({"item": req.model_dump()})
    except Exception as e:  # noqa: BLE001 —— 统一兜底，避免把堆栈吐给前端
        return EstimateResponse(status="error", error=str(e))

    if result.get("need_more_info"):
        return EstimateResponse(
            status="need_more_info",
            question=result.get("question"),
            extracted=result.get("extracted"),
        )
    return EstimateResponse(
        status="ok",
        estimate=result.get("estimate"),
        extracted=result.get("extracted"),
        report=result.get("report"),
    )
