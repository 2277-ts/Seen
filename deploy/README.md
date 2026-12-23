# Seen — 部署指南

## 部署包内容 (`F:/Seen/deploy/`)

```
deploy/
├── docker-compose.yml        # 编排 MySQL + 后端 + 前端
├── .env                       # 环境变量配置模板
├── backend/                   # FastAPI 后端
│   ├── Dockerfile
│   ├── requirements.txt
│   ├── main.py + routers/ + models/ + schemas/ + utils/
├── frontend/
│   ├── Dockerfile
│   └── dist/                  # Vue 3 前端构建产物
├── nginx/
│   └── seen.conf              # Nginx 反向代理配置（含 SSL）
├── mysql/
│   └── init.sql               # 数据库表结构初始化
├── scripts/
│   ├── deploy.sh              # 一键部署脚本
│   └── setup-ssl.sh           # Let's Encrypt SSL 配置
└── seen-app.apk               # Android APK (18MB)
```

---

## 部署步骤

### 1️⃣ 购买云服务器

推荐 **腾讯云轻量应用服务器**（2核2G / 60GB / 4Mbps，约 ¥40/月）：
1. 访问 https://cloud.tencent.com/
2. 选购 **轻量应用服务器** → 镜像选 **Ubuntu 20.04 LTS**
3. 购买后记下 **公网 IP**

### 2️⃣ 上传部署包

```bash
# 把部署包传到服务器（在本地执行）
scp -r F:/Seen/deploy root@<你的服务器IP>:/opt/seen

# 如果 scp 没有，可以用 Rsync 或 FileZilla
```

### 3️⃣ 登录服务器执行部署

```bash
# SSH 登录到服务器
ssh root@<你的服务器IP>

# 进入部署目录
cd /opt/seen

# 执行一键部署
bash scripts/deploy.sh
```

脚本会自动安装 Docker + Docker Compose，然后启动所有服务。

### 4️⃣ 配置 SSL（可选，推荐）

```bash
# 确保域名已解析到服务器 IP
bash scripts/setup-ssl.sh your-domain.com admin@your-domain.com
```

### 5️⃣ 配置 Android APP

修改 `ServerConfig.kt` 中的 `BASE_URL` 为你的服务器地址：

```kotlin
// 文件: android/app/src/main/java/com/seen/app/data/api/ServerConfig.kt
var BASE_URL: String = "https://your-domain.com/"
```

然后重新构建 APK → 安装到手机上。

---

## 访问地址

| 服务 | 地址 |
|------|------|
| 前端页面 | `http://your-server-ip` |
| API | `http://your-server-ip/api/` |
| API 健康检查 | `http://your-server-ip/api/` → 404 正常 |
| MySQL | 仅内部容器访问（端口不对外暴露） |

---

## 管理命令

```bash
# 查看所有服务状态
docker compose ps

# 查看后端日志
docker compose logs -f backend

# 重启服务
docker compose restart

# 停止所有
docker compose down

# 更新后重新构建
docker compose up -d --build
```

---

## 数据持久化

| 数据 | 存储位置 | 说明 |
|------|---------|------|
| MySQL 数据 | Docker volume `mysql-data` | 删除容器不丢失 |
| 上传图片 | Docker volume `seen-uploads` | 映射到 `/app/uploads` |
| SSL 证书 | Docker volume `letsencrypt-etc` | Let's Encrypt 自动管理 |
