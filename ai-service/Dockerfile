FROM python:3.13-slim
WORKDIR /app

# 国内构建加速：pip 走清华镜像（可用 --build-arg 覆盖）
ARG PIP_INDEX_URL=https://pypi.tuna.tsinghua.edu.cn/simple

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt -i ${PIP_INDEX_URL}

COPY app ./app
COPY seed.py ./
COPY seed_data ./seed_data
COPY entrypoint.sh /entrypoint.sh
RUN chmod +x /entrypoint.sh

ENV CHROMA_PERSIST_DIR=/app/chroma-data
EXPOSE 8000
ENTRYPOINT ["/entrypoint.sh"]
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
