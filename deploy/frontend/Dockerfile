# Seen Frontend — Dockerfile
# 多阶段构建：先用 nginx 官方镜像，复制前端构建产物

FROM nginx:alpine

# 复制 nginx 配置
COPY nginx/seen.conf /etc/nginx/conf.d/default.conf

# 复制前端构建产物
COPY frontend/dist /usr/share/nginx/html

# 检查配置
RUN nginx -t

EXPOSE 80 443
