"""组装 LangGraph 估价 Agent：StateGraph + 条件边（信息不足 → 追问/结束）。"""
from langgraph.graph import END, START, StateGraph

from .nodes import (
    analyze_input,
    estimate,
    format_report,
    retrieve_knowledge,
    search_market,
)
from .state import AgentState


def route_after_analyze(state: dict) -> str:
    """信息不足则直接结束（返回追问），否则进入检索。"""
    return "end" if state.get("need_more_info") else "retrieve"


def build_graph():
    g = StateGraph(AgentState)
    g.add_node("analyze", analyze_input)
    g.add_node("retrieve", retrieve_knowledge)
    g.add_node("market", search_market)
    g.add_node("estimate", estimate)
    g.add_node("format", format_report)

    g.add_edge(START, "analyze")
    g.add_conditional_edges(
        "analyze", route_after_analyze, {"end": END, "retrieve": "retrieve"}
    )
    g.add_edge("retrieve", "market")
    g.add_edge("market", "estimate")
    g.add_edge("estimate", "format")
    g.add_edge("format", END)

    return g.compile()


graph = build_graph()
