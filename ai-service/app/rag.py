"""RAG：BGE-m3 向量化（经 SiliconFlow）+ Chroma 本地向量库。"""
import chromadb
from langchain_openai import OpenAIEmbeddings

from .config import get_settings


def get_embeddings() -> OpenAIEmbeddings:
    s = get_settings()
    if not s.siliconflow_api_key:
        raise RuntimeError(
            "未配置 SILICONFLOW_API_KEY，无法进行向量化。"
        )
    return OpenAIEmbeddings(
        model=s.embedding_model,
        api_key=s.siliconflow_api_key,
        base_url=s.siliconflow_base_url,
    )


def get_collection():
    s = get_settings()
    client = chromadb.PersistentClient(path=s.chroma_persist_dir)
    return client.get_or_create_collection(
        name=s.collection_name,
        metadata={"hnsw:space": "cosine"},
    )


def retrieve(query: str, top_k: int = 5) -> list[dict]:
    """向量检索行情知识。未配置 embedding 时返回空列表（纯 LLM 估价）。"""
    s = get_settings()
    if not s.rag_enabled:
        return []

    emb = get_embeddings()
    col = get_collection()
    vec = emb.embed_query(query)
    res = col.query(query_embeddings=[vec], n_results=top_k)

    docs = []
    for i, content in enumerate(res.get("documents", [[]])[0]):
        docs.append(
            {
                "content": content,
                "metadata": res.get("metadatas", [[]])[0][i]
                if res.get("metadatas")
                else {},
                "distance": res.get("distances", [[]])[0][i]
                if res.get("distances")
                else None,
            }
        )
    return docs
