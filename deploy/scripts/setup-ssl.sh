#!/bin/bash
# ============================================
# Seen — Let's Encrypt SSL 证书配置脚本
# 用法: bash setup-ssl.sh your-domain.com admin@your-domain.com
# ============================================

set -e

DOMAIN="${1:-}"
EMAIL="${2:-}"

if [ -z "$DOMAIN" ]; then
  source /opt/seen/.env 2>/dev/null || true
  DOMAIN="${DOMAIN:-}"
fi

if [ -z "$DOMAIN" ]; then
  echo "❌ 请提供域名!"
  echo "用法: bash setup-ssl.sh your-domain.com admin@your-domain.com"
  exit 1
fi

if [ -z "$EMAIL" ]; then
  EMAIL="admin@${DOMAIN}"
fi

echo "🔐 配置 SSL 证书 for $DOMAIN"
echo "============================"

# ── 1. 安装 certbot ──
echo ""
echo "📦 1/3 安装 certbot..."
if ! command -v certbot &> /dev/null; then
  apt-get update
  apt-get install -y certbot
  echo "   ✅ certbot 安装完成"
else
  echo "   ✅ certbot 已安装"
fi

# ── 2. 检查 80 端口 ──
echo ""
echo "🔍 2/3 检查 80 端口..."
# 临时停止 nginx 容器，让 certbot 使用 80 端口
cd /opt/seen
docker compose stop frontend 2>/dev/null || true

# ── 3. 申请证书 ──
echo ""
echo "🔐 3/3 申请 Let's Encrypt 证书..."
certbot certonly --standalone \
  --domain "$DOMAIN" \
  --email "$EMAIL" \
  --agree-tos \
  --non-interactive \
  --preferred-challenges http

if [ $? -eq 0 ]; then
  echo "   ✅ SSL 证书已获取!"

  # ── 更新 nginx 配置中的域名 ──
  echo ""
  echo "📝 更新 nginx 配置..."
  sed -i "s/your-domain.com/$DOMAIN/g" /opt/seen/nginx/seen.conf
  echo "   ✅ nginx 配置已更新"

  # ── 重启服务 ──
  echo ""
  echo "🐳 重新启动服务..."
  docker compose up -d --build frontend
  echo "   ✅ 服务已重启"

  # ── 配置自动续期 ──
  echo ""
  echo "🔄 配置证书自动续期..."
  echo "0 3 * * * root certbot renew --quiet && docker compose -f /opt/seen/docker-compose.yml restart frontend" \
    > /etc/cron.d/seen-certbot-renew
  echo "   ✅ 自动续期已配置（每天凌晨3点检查）"

  echo ""
  echo "========================"
  echo "✅ HTTPS 配置完成!"
  echo "访问: https://${DOMAIN}"
else
  echo "❌ SSL 证书申请失败！"
  echo "  请检查:"
  echo "  1. 域名 $DOMAIN 已指向本服务器 IP"
  echo "  2. 防火墙 80 端口已开放"
  echo "  3. 该域名没有在其它地方被占用"

  # 重启前端容器
  docker compose up -d frontend 2>/dev/null || true
  exit 1
fi
