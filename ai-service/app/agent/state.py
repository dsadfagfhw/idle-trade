"""LangGraph 的共享状态（AgentState）。"""
from typing import TypedDict


class AgentState(TypedDict, total=False):
    item: dict            # 原始商品信息
    extracted: dict       # Node1 抽取的结构化属性
    retrieved: list       # Node2 RAG 检索结果
    market: str           # Node3 市场行情（可选）
    estimate: dict        # Node4 估价结论
    report: str           # Node5 格式化报告
    need_more_info: bool  # 是否需要向用户追问
    question: str         # 追问内容
