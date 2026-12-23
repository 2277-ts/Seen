# Seen Backend — Dockerfile
FROM python:3.11-slim

WORKDIR /app

# 安装系统依赖
RUN apt-get update && apt-get install -y --no-install-recommends \
    gcc default-libmysqlclient-dev \
    && rm -rf /var/lib/apt/lists/*

# 安装 Python 依赖
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

# 复制后端代码
COPY . .

# 使用环境变量覆盖 database.py 中的数据库连接
ENV DATABASE_URL=""

# 启动脚本 — 如果 DATABASE_URL 环境变量设置则使用它
CMD ["sh", "-c", '\
    if [ -n "$DATABASE_URL" ]; then \
        sed -i "s|DATABASE_URL = .*|DATABASE_URL = \"$DATABASE_URL\"|" database.py; \
    fi; \
    if [ -n "$SECRET_KEY" ]; then \
        sed -i "s|SECRET_KEY = .*|SECRET_KEY = \"$SECRET_KEY\"|" utils/jwt.py; \
    fi; \
    exec uvicorn main:app --host 0.0.0.0 --port ${BACKEND_PORT:-8001} --workers 2'
