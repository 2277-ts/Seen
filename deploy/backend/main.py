from fastapi import FastAPI
from fastapi.staticfiles import StaticFiles
from fastapi.middleware.cors import CORSMiddleware
from database import engine, Base
from models import *
from routers import auth, user, work, section, interaction, dashboard, upload, gallery
from config import UPLOAD_DIR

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


@app.get("/")
def root():
    return {"message": "Seen API is running"}


app.include_router(auth.router)
app.include_router(user.router)
app.include_router(work.router)
app.include_router(section.router)
app.include_router(interaction.router)
app.include_router(dashboard.router)
app.include_router(upload.router)
app.include_router(gallery.router)