#!/bin/sh
set -e

# 首次启动且配置了 embedding key 时，向量化种子数据（库已存在则跳过，幂等）
if [ -n "$SILICONFLOW_API_KEY" ] && [ ! -f "$CHROMA_PERSIST_DIR/chroma.sqlite3" ]; then
  echo "[ai-service] 首次启动，向量化种子数据 ..."
  python seed.py || echo "[ai-service] 种子向量化失败（RAG 暂不可用，可稍后手动执行）"
fi

exec "$@"
