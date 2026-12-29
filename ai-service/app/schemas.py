"""HTTP 请求/响应与 Agent 结构化输出的 Pydantic 模型。"""
from typing import Optional

from pydantic import BaseModel, Field


class EstimateRequest(BaseModel):
    """估价请求：前端把商品信息发过来。"""

    title: str = Field(..., description="商品标题")
    description: str = Field("", description="商品描述")
    category: Optional[str] = Field(None, description="品类，如 手机/笔记本/相机")
    brand: Optional[str] = Field(None, description="品牌")
    model: Optional[str] = Field(None, description="型号")
    condition: Optional[str] = Field(None, description="成色描述，如 99新/9成新")
    original_price: Optional[float] = Field(None, description="购入原价(元)")
    flaws: Optional[str] = Field(None, description="瑕疵/维修情况")
    images: list[str] = Field(default_factory=list, description="图片 URL 列表（MVP 暂不解析图像）")


class ExtractedAttributes(BaseModel):
    """Node 1 抽取出的结构化属性。"""

    brand: Optional[str] = None
    model: Optional[str] = None
    category: Optional[str] = None
    condition: Optional[str] = None
    condition_level: Optional[int] = Field(None, description="成色等级 1-10，10 为全新")
    flaws: Optional[list[str]] = None
    completeness: Optional[str] = Field(None, description="配件齐全度")
    missing_info: list[str] = Field(default_factory=list, description="不足以估价的缺失信息")
    question: Optional[str] = Field(None, description="若信息不足，向用户追问的问题")


class PriceEstimate(BaseModel):
    """Node 4 生成的估价结论。"""

    price_range_low: float = Field(..., description="估价区间下界(元)")
    price_range_high: float = Field(..., description="估价区间上界(元)")
    suggested_price: float = Field(..., description="建议售价(元)")
    confidence: str = Field(..., description="置信度：高/中/低")
    condition_note: str = Field(..., description="成色说明")
    reasoning: list[str] = Field(default_factory=list, description="估价依据")
    comparable_references: list[str] = Field(default_factory=list, description="参考行情来源")


class EstimateResponse(BaseModel):
    """估价接口统一响应。"""

    status: str = Field(..., description="ok | need_more_info | error")
    question: Optional[str] = Field(None, description="信息不足时的追问")
    extracted: Optional[ExtractedAttributes] = None
    estimate: Optional[PriceEstimate] = None
    report: Optional[str] = Field(None, description="格式化后的报告文本")
    error: Optional[str] = None
