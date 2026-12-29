"""LangGraph 的五个节点实现。"""
import json
import re
from typing import Union, get_args, get_origin

from langchain_core.messages import HumanMessage, SystemMessage

from ..llm import get_chat_model
from ..rag import retrieve
from ..schemas import ExtractedAttributes, PriceEstimate
from .prompts import ANALYZE_SYSTEM, ESTIMATE_SYSTEM

# 各模型的结构化输出示例：让模型照抄「格式」，比让它读原始 JSON Schema 更稳。
ANALYZE_EXAMPLE = (
    '{"brand": "苹果", "model": "iPhone 14 Pro", "category": "手机", '
    '"condition": "95新", "condition_level": 9, "flaws": ["无拆修"], '
    '"completeness": "配件齐全", "missing_info": [], "question": null}'
)
ESTIMATE_EXAMPLE = (
    '{"price_range_low": 5000, "price_range_high": 6000, "suggested_price": 5500, '
    '"confidence": "中", "condition_note": "95新无拆修，电池健康91%", '
    '"reasoning": ["国行无拆修，成色较好", "参考同款二手行情 5000-6000"], '
    '"comparable_references": ["平台历史成交价"]}'
)


def _build_query(extracted: dict, item: dict) -> str:
    parts = [
        extracted.get("category", ""),
        extracted.get("brand", ""),
        extracted.get("model", ""),
        item.get("title", ""),
        item.get("description", ""),
    ]
    return " ".join(p for p in parts if p)


def _strip_fences(text: str) -> str:
    t = text.strip()
    if t.startswith("```"):
        t = t.strip("`")
        if t.lower().startswith("json"):
            t = t[4:]
        t = t.strip()
    return t


def _parse_json(text: str) -> dict:
    """尽力把模型输出解析成 dict：去围栏 → 直接解析 → 正则兜底。"""
    t = _strip_fences(text)
    try:
        return json.loads(t)
    except json.JSONDecodeError:
        m = re.search(r"\{.*\}", t, re.DOTALL)
        if m:
            return json.loads(m.group(0))
        raise


def _type_label(ann) -> str:
    origin = get_origin(ann)
    if origin is list:
        return "字符串数组"
    if origin is Union:
        args = [a for a in get_args(ann) if a is not type(None)]
        return (_type_label(args[0]) + " 或 null") if args else "字符串"
    return {float: "数字", int: "整数", str: "字符串", bool: "布尔"}.get(ann, "字符串")


def _describe_fields(model_cls) -> str:
    lines = []
    for name, f in model_cls.model_fields.items():
        req = "必填" if f.is_required() else "可选（无则 null）"
        desc = f.description or ""
        lines.append(f"- {name}（{_type_label(f.annotation)}，{req}）：{desc}")
    return "\n".join(lines)


def _invoke_structured(model_cls, system: str, user: str, temperature: float, example: str):
    """JSON mode + 字段清单 + 示例 → 手动解析 → Pydantic 校验。"""
    llm = get_chat_model(temperature=temperature).bind(
        response_format={"type": "json_object"}
    )
    fields = _describe_fields(model_cls)
    prompt = (
        f"{user}\n\n请只输出一个 JSON 对象，包含以下字段：\n{fields}\n\n"
        f"参考示例（值仅为示意，请按实际填写）：\n{example}\n\n"
        f"只输出 JSON 本身，不要任何解释文字，也不要包在 Markdown 代码块里。"
    )
    msg = llm.invoke([SystemMessage(content=system), HumanMessage(content=prompt)])
    data = _parse_json(msg.content or "")
    return model_cls.model_validate(data)


# ---------- Node 1: 解析输入、抽取属性 ----------
def analyze_input(state: dict) -> dict:
    item = state["item"]
    extracted = _invoke_structured(
        ExtractedAttributes,
        ANALYZE_SYSTEM,
        json.dumps(item, ensure_ascii=False),
        temperature=0.0,
        example=ANALYZE_EXAMPLE,
    )
    missing = extracted.missing_info or []
    need_more = len(missing) > 0
    question = extracted.question or (("请补充：" + "、".join(missing)) if missing else "")
    return {
        "extracted": extracted.model_dump(),
        "need_more_info": need_more,
        "question": question,
    }


# ---------- Node 2: RAG 检索行情知识 ----------
def retrieve_knowledge(state: dict) -> dict:
    extracted = state.get("extracted", {})
    query = _build_query(extracted, state["item"])
    docs = retrieve(query, top_k=5) if query.strip() else []
    return {"retrieved": docs}


# ---------- Node 3: 市场行情（MVP 用知识库检索结果替代联网搜索）----------
def search_market(state: dict) -> dict:
    # 预留联网工具调用位：可在此接入 Tavily / 爬虫等，检索实时市场价。
    # MVP 阶段直接复用 RAG 检索到的行情知识，不额外联网。
    retrieved = state.get("retrieved", [])
    market = "\n".join(d["content"] for d in retrieved) if retrieved else ""
    return {"market": market}


# ---------- Node 4: 综合估价 ----------
def estimate(state: dict) -> dict:
    extracted = state.get("extracted", {})
    market = state.get("market", "")
    ctx = f"参考行情知识：\n{market}" if market else "（无行情知识库数据，请凭常识谨慎估价）"
    user = (
        "商品属性：" + json.dumps(extracted, ensure_ascii=False) + "\n"
        "原始信息：" + json.dumps(state["item"], ensure_ascii=False) + "\n\n" + ctx
    )
    est = _invoke_structured(
        PriceEstimate, ESTIMATE_SYSTEM, user, temperature=0.2, example=ESTIMATE_EXAMPLE
    )
    return {"estimate": est.model_dump()}


# ---------- Node 5: 格式化报告 ----------
def format_report(state: dict) -> dict:
    est = state.get("estimate", {})
    extracted = state.get("extracted", {})
    brand_model = " ".join(
        x for x in [extracted.get("brand"), extracted.get("model")] if x
    ).strip()
    report = {
        "品牌/型号": brand_model or "未知",
        "成色": extracted.get("condition") or "未知",
        "估价区间": f"{est.get('price_range_low')} ~ {est.get('price_range_high')} 元",
        "建议售价": f"{est.get('suggested_price')} 元",
        "置信度": est.get("confidence", ""),
        "成色说明": est.get("condition_note", ""),
        "估价依据": est.get("reasoning", []),
        "参考来源": est.get("comparable_references", []),
    }
    return {"report": json.dumps(report, ensure_ascii=False, indent=2)}
