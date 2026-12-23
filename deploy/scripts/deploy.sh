#!/bin/bash
# ============================================
# Seen — 一键部署脚本
# 在云服务器上执行此脚本
# ============================================

set -e

echo "🚀 Seen 部署脚本启动"
echo "========================"

# ── 0. 检查是否为 root ──
if [ "$EUID" -ne 0 ]; then
  echo "❌ 请用 root 用户执行: sudo bash deploy.sh"
  exit 1
fi

# ── 1. 安装 Docker ──
echo ""
echo "📦 1/6 安装 Docker..."
if ! command -v docker &> /dev/null; then
  curl -fsSL https://get.docker.com | bash
  systemctl enable docker
  systemctl start docker
  echo "   ✅ Docker 安装完成"
else
  echo "   ✅ Docker 已安装 ($(docker --version))"
fi

# ── 2. 安装 Docker Compose ──
echo ""
echo "📦 2/6 检查 Docker Compose..."
if ! docker compose version &> /dev/null; then
  apt-get update
  apt-get install -y docker-compose-plugin
  echo "   ✅ Docker Compose 安装完成"
else
  echo "   ✅ Docker Compose 已安装 ($(docker compose version))"
fi

# ── 3. 创建目录结构并复制文件 ──
echo ""
echo "📁 3/6 准备项目文件..."
DEPLOY_DIR="/opt/seen"
mkdir -p "$DEPLOY_DIR"
# 注意：需要提前将 deploy/ 目录上传到服务器
echo "   ✅ 部署目录: $DEPLOY_DIR"

# ── 4. 配置环境变量 ──
echo ""
echo "⚙️  4/6 配置环境变量..."
ENV_FILE="$DEPLOY_DIR/.env"
if [ ! -f "$ENV_FILE" ]; then
  # 如果 .env 不存在，交互式输入
  read -p "   请输入域名 (your-domain.com): " DOMAIN
  read -sp "   请输入 MySQL root 密码: " MYSQL_PASS
  echo ""

  cat > "$ENV_FILE" << EOF
# Seen 生产配置
MYSQL_ROOT_PASSWORD=${MYSQL_PASS:-Seen@2024!}
MYSQL_DATABASE=seen
MYSQL_USER=seen
MYSQL_PASSWORD=${MYSQL_PASS:-Seen@2024!}
SECRET_KEY=$(openssl rand -hex 32)
DOMAIN=${DOMAIN:-your-domain.com}
ADMIN_EMAIL=admin@${DOMAIN}
EOF
  echo "   ✅ .env 已生成"
else
  echo "   ✅ .env 已存在，跳过"
  source "$ENV_FILE"
fi

source "$ENV_FILE"

# ── 5. 部署服务 ──
echo ""
echo "🐳 5/6 启动 Docker 服务..."
cd "$DEPLOY_DIR"
docker compose pull
docker compose up -d --build
echo "   ✅ 服务已启动"

# ── 6. 检查服务状态 ──
echo ""
echo "🔍 6/6 检查服务状态..."
sleep 5
docker compose ps
echo ""

echo "========================"
echo "✅ Seen 部署完成！"
echo ""
echo "访问地址: http://${DOMAIN:-your-domain.com}"
echo ""
echo "📋 后续步骤："
echo "  1. 配置 DNS 解析（将域名指向服务器 IP）"
echo "  2. 执行 SSL 证书脚本: bash setup-ssl.sh"
echo "  3. 检查后端 API: curl http://localhost:${BACKEND_PORT:-8001}/"
echo "========================"
