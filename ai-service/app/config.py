"""应用配置：从环境变量 / .env 读取，集中管理各类服务的 Key 与地址。"""
from functools import lru_cache

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(
        env_file=".env", env_file_encoding="utf-8", extra="ignore"
    )

    # DeepSeek 对话模型
    deepseek_api_key: str = ""
    deepseek_base_url: str = "https://api.deepseek.com"
    deepseek_model: str = "deepseek-chat"

    # SiliconFlow 向量化（BGE-m3）
    siliconflow_api_key: str = ""
    siliconflow_base_url: str = "https://api.siliconflow.cn/v1"
    embedding_model: str = "BAAI/bge-m3"

    # Chroma 向量库
    chroma_persist_dir: str = "./chroma-data"
    collection_name: str = "market_knowledge"

    @property
    def rag_enabled(self) -> bool:
        """只有配置了 embedding key 才启用 RAG，否则退化为纯 LLM 估价。"""
        return bool(self.siliconflow_api_key)


@lru_cache
def get_settings() -> Settings:
    return Settings()
