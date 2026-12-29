"""把 seed_data/market_knowledge.json 向量化后写入 Chroma。

用法：
    python seed.py
（需要已配置 SILICONFLOW_API_KEY，否则会提示并退出。）
"""
import json

from app.rag import get_collection, get_embeddings
from app.config import get_settings


def main() -> None:
    s = get_settings()
    if not s.rag_enabled:
        print("[跳过] 未配置 SILICONFLOW_API_KEY，无法向量化，RAG 暂不可用。")
        return

    with open("seed_data/market_knowledge.json", encoding="utf-8") as f:
        data = json.load(f)

    emb = get_embeddings()
    col = get_collection()

    ids, docs, metas, vecs = [], [], [], []
    for i, item in enumerate(data):
        ids.append(f"seed-{i}")
        doc = json.dumps(item, ensure_ascii=False)
        docs.append(doc)
        metas.append(item)
        vecs.append(emb.embed_query(doc))

    col.upsert(ids=ids, documents=docs, metadatas=metas, embeddings=vecs)
    print(f"已入库 {len(ids)} 条行情知识 → collection={s.collection_name}")


if __name__ == "__main__":
    main()
