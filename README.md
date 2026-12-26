# Seen · 个人艺术展馆

一个面向创作者的个人作品展馆平台：发布图片 / 文字作品，自定义分区，点赞、收藏、评论，并带访问量看板与排行榜。Web 端功能完整，另附一套 Android 客户端。

- **在线体验**：https://seen.twocreate.cn （演示账号 `twocreate / twocreate123`）
- **Android APK**：https://seen.twocreate.cn/downloads/seen-app.apk

## 功能

- **用户**：注册 / 登录（JWT）、个人资料与头像、个人展馆主页
- **作品**：图片作品（多图上传）、文字作品、封面、所属分区
- **展馆**：自定义分区（插画 / 摄影 / 设计等）、作品归类、公开分享链接
- **互动**：点赞、收藏、评论、访问量统计
- **看板**：访问量 / 点赞 / 收藏统计、近 7 日趋势、作品热度排行
- **官网**：首页热门推荐、全站排行榜、作品详情页、展馆主页
- **Android**：Kotlin + Jetpack Compose 客户端（列表、详情、图片浏览，较粗糙）

## 技术栈

| 层 | 选型 |
| --- | --- |
| 服务端 | FastAPI、SQLAlchemy 2.0、SQLite / MySQL |
| Web | Vue 3 + Vite + TypeScript + Axios |
| Android | Kotlin + Jetpack Compose + Material 3 + Retrofit + Coil |
| 鉴权 | JWT（HS256），bcrypt 存密码 |

## 快速开始

```bash
# 后端（默认 SQLite，首次启动自动初始化演示数据）
cd backend
pip install -r requirements.txt
python seed.py
python -m uvicorn main:app --host 0.0.0.0 --port 8001

# 前端
cd web/vue-project
npm install
npm run dev        # http://localhost:5173，/api 代理到 8001
```

演示账号：`twocreate / twocreate123`、`demo_artist / demo123`

## 部署

`render.yaml` 已配置成单服务：构建前端后由 FastAPI 同时托管页面与接口。

```bash
# 重新构建前端
cd web/vue-project && npm run build
rm -rf ../../backend/web_dist && cp -r dist ../../backend/web_dist
```

> 演示环境使用 SQLite，磁盘为临时存储；重新部署或实例重启后数据会回到初始演示数据。

## 目录

```
backend/            FastAPI 服务、模型、路由、种子数据、前端构建产物 web_dist
web/vue-project/    Vue 3 前端
android/            Android 客户端
deploy/             Docker Compose / Nginx 部署脚本
render.yaml         Render 部署配置
```
