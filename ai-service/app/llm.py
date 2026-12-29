"""DeepSeek 对话模型工厂（OpenAI 兼容协议，走 langchain-openai）。"""
from langchain_openai import ChatOpenAI

from .config import get_settings


def get_chat_model(temperature: float = 0.2) -> ChatOpenAI:
    s = get_settings()
    if not s.deepseek_api_key:
        raise RuntimeError(
            "未配置 DEEPSEEK_API_KEY，请复制 .env.example 为 .env 并填入密钥。"
        )
    return ChatOpenAI(
        model=s.deepseek_model,
        api_key=s.deepseek_api_key,
        base_url=s.deepseek_base_url,
        temperature=temperature,
        timeout=60,
        max_retries=2,
    )
