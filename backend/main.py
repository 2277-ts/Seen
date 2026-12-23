import os

from fastapi import FastAPI, HTTPException
from fastapi.responses import FileResponse
from fastapi.staticfiles import StaticFiles
from fastapi.middleware.cors import CORSMiddleware
from database import engine, Base
from models import *
from routers import auth, user, work, section, interaction, dashboard, upload, gallery
from config import UPLOAD_DIR

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
WEB_DIST = os.path.join(BASE_DIR, "web_dist")

Base.metadata.create_all(bind=engine)
app = FastAPI(title="Seen API")

# 允许跨域（让前端可以调用后端）
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 挂载上传目录为静态文件，让上传的图片可以直接通过 URL 访问
app.mount("/uploads", StaticFiles(directory=UPLOAD_DIR), name="uploads")

# 前端构建产物（Vue）随后端一起提供，单服务即可访问
if os.path.isdir(os.path.join(WEB_DIST, "assets")):
    app.mount(
        "/assets",
        StaticFiles(directory=os.path.join(WEB_DIST, "assets")),
        name="assets",
    )

app.include_router(auth.router)
app.include_router(user.router)
app.include_router(work.router)
app.include_router(section.router)
app.include_router(interaction.router)
app.include_router(dashboard.router)
app.include_router(upload.router)
app.include_router(gallery.router)


@app.get("/{full_path:path}")
def serve_spa(full_path: str):
    """前端 SPA 兜底：/api 之外的路径返回构建好的页面。"""
    if full_path == "api" or full_path.startswith("api/"):
        raise HTTPException(status_code=404, detail="Not Found")

    web_root = os.path.realpath(WEB_DIST)
    if os.path.isdir(web_root):
        if full_path:
            candidate = os.path.realpath(os.path.join(web_root, full_path))
            if (
                os.path.commonpath([candidate, web_root]) == web_root
                and os.path.isfile(candidate)
            ):
                return FileResponse(candidate)
        index = os.path.join(web_root, "index.html")
        if os.path.isfile(index):
            return FileResponse(index)
    return {"message": "Seen API is running"}
