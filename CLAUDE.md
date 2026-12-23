# Seen 项目 — 个人展馆

## 当前焦点
D13 全部完成。下一步 = **Android APP**（D14~D19）。
部署还没做。

## 快速启动
```bash
# 后端
cd F:/Seen/backend && python main.py     # :8001

# 前端
cd F:/Seen/web/vue-project && npm run dev  # :5173
```

## 技术栈
- **后端:** FastAPI + SQLAlchemy + MySQL (`root:1234@localhost:3306/seen`)
- **前端:** Vue 3 + Vite + TypeScript + Axios
- **Android:** AGP 8.7.3, Java/XML, minSdk 26, targetSdk 35
- **鉴权:** JWT (HS256, 7天), header `Authorization: Bearer <token>`
- **密码:** bcrypt
- **图片上传:** 10MB 限制, jpg/png/gif/webp, 存 `backend/uploads/images/`

## 目录地图
```
F:/Seen/
├── backend/
│   ├── main.py          # 入口，挂载所有 router
│   ├── database.py      # MySQL 连接
│   ├── config.py        # UPLOAD_DIR
│   ├── models/          # SQLAlchemy: user, work, section, comment, like, favorite, visit_log
│   ├── schemas/         # Pydantic: auth, user, work, section, interaction
│   ├── routers/         # auth, user, work, section, interaction, dashboard, upload, gallery
│   └── utils/           # jwt.py, password.py, deps.py (get_current_user)
├── web/vue-project/src/
│   ├── api/index.ts     # 所有 API 调用 + token 拦截器
│   ├── router/index.ts  # 8条路由
│   └── views/           # Home, Login, WorkDetail, Leaderboard, Gallery, CreateWork, Dashboard, Profile
├── android/
│   ├── build.gradle.kts # AGP 8.7.3
│   ├── settings.gradle.kts # 阿里云镜像
│   └── app/
│       ├── build.gradle.kts # appcompat 1.7.0, material 1.12.0
│       └── src/main/java/com/seen/app/MainActivity.java # 空壳，无业务逻辑
```

## API 快速索引 (prefix: /api)
| 路径 | 要点 |
|---|---|
| POST /auth/register, /auth/login | `{username, password}` → `{access_token, username, user_id}` |
| GET /user/me, PUT /user/me | 需要登录, 更新 `{avatar?, bio?}` |
| POST /work | 创建 `{type:"image"|"text", title, ...}` |
| GET /work/{id} | 公开, 自动 +1 浏览 |
| GET /work | 我的作品列表 (需登录) |
| PUT\|DELETE /work/{id} | 仅自己 |
| POST\|GET /interaction/like/{id} | 切换点赞, 需要登录 |
| POST\|GET /interaction/favorite/{id} | 切换收藏, 需要登录 |
| POST /interaction/comment/{id} | `{content}`, 需要登录 |
| GET /interaction/comment/{id} | 公开, 分页 `?page=&page_size=` |
| DELETE /interaction/comment/{cid} | 仅自己 |
| GET /interaction/favorite | 我的收藏列表 (需登录) |
| POST /section | 创建分区 (需登录) |
| GET /section/my | 我的分区列表 |
| PUT\|DELETE /section/{id} | 仅自己 |
| GET /gallery/{user_id} | 公开展馆 `?section_id=` |
| GET /dashboard/stats\|trend\|hot-works | 我的数据 (需登录) |
| GET /dashboard/public/ranking | 排行榜 `?period=week\|month&top_n=20` |
| GET /dashboard/public/hot-works | 全站热门 |
| POST /upload/image | multipart, 需登录 → `{url, filename}` |

## 数据库表速查
**users:** id, username, password_hash, avatar, bio, created_at
**works:** id, user_id, section_id?, type, title, description, content, images, cover, view_count, like_count, favorite_count, comment_count, created_at
**sections:** id, user_id, name, description, cover, sort_order, created_at
**comments/likes/favorites:** id, user_id, work_id, created_at
**visit_logs:** id, user_id(被访), visitor_id(访客/null), visit_date, count

## Android APP 完成 (2026-06-04)
- **技术栈:** Kotlin + Jetpack Compose + Material 3 + Retrofit + Coil
- **Gradle:** AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2025.01.01
- **28 个 .kt 文件**，8 个页面全部完成，对接后端 API

### 页面清单
| 页面 | 路由 | 功能 |
|---|---|---|
| 登录/注册 | `login` | JWT 认证，token 持久化 |
| 首页 | `home` | 热门作品流，双列网格，下拉刷新 |
| 作品详情 | `work/{id}` | 图片/文字展示，点赞/收藏/评论 |
| 发布作品 | `create` | 图片/文字切换，分区选择 |
| 个人中心 | `profile` | 信息编辑，作品/收藏列表，分区管理 |
| 排行榜 | `leaderboard` | 周/月切换，1-20排名 |
| 数据看板 | `dashboard` | 统计卡片，趋势图，热门作品 |
| 展馆 | `gallery/{id}` | 用户主页，分区筛选 |

### 架构
- **网络层:** Retrofit + OkHttp, AuthInterceptor 自动带 token
- **状态管理:** ViewModel + StateFlow, Compose 响应式重组
- **图片加载:** Coil (AsyncImage)
- **导航:** Navigation Compose, 底部导航 + FAB

### ✅ 已全部实现 (D14 完成)
- [x] 图片选择 + 上传（ActivityResultContracts.GetContent + Retrofit multipart）
- [x] 头像上传（图片选择 → 上传 → 更新用户资料）
- [x] 分页/无限滚动（后端加 page/page_size，Android ViewModel 支持 loadMore）
- [x] 修复收藏列表类型不匹配（后端返回 WorkResponse 而非 WorkFavoriteItem）
- [x] 构建通过（APK 已生成, 18MB debug, Gradle 8.11 + AGP 8.7.3）
- [x] 清理旧 XML 布局（Compose 不需要 activity_main.xml）

### 后续
- 部署上线（未开始）
- 暗色主题进一步适配（可选）

### 注意事项
- 模拟器调试用 `10.0.2.2:8001` 访问本机后端
- 真机调试需改 RetrofitClient.kt 中的 BASE_URL 为电脑局域网 IP
