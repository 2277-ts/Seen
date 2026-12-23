import os
import uuid
from fastapi import APIRouter, Depends, HTTPException, UploadFile, File
from sqlalchemy.orm import Session
from database import get_db
from utils.deps import get_current_user
from models import User
from config import UPLOAD_DIR

router = APIRouter(prefix="/api/upload", tags=["文件上传"])

  # 允许的图片格式
ALLOWED_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif", ".webp"}
MAX_FILE_SIZE = 10 * 1024 * 1024  # 10MB


@router.post("/image")
def upload_image(
      file: UploadFile = File(...),
      current_user: User = Depends(get_current_user),
  ):
      # 检查文件扩展名
      ext = os.path.splitext(file.filename)[1].lower()
      if ext not in ALLOWED_EXTENSIONS:
          raise HTTPException(
              status_code=400,
              detail=f"不支持的图片格式: {ext}，仅支持 {ALLOWED_EXTENSIONS}"
          )

      # 读取文件内容
      content = file.file.read()

      # 检查文件大小
      if len(content) > MAX_FILE_SIZE:
          raise HTTPException(
              status_code=400,
              detail="文件大小超过限制（最大 10MB）"
          )

      # 生成唯一文件名
      new_filename = f"{uuid.uuid4().hex}{ext}"
      save_path = os.path.join(UPLOAD_DIR, "images", new_filename)

      # 写入文件
      with open(save_path, "wb") as f:
          f.write(content)

      # 返回可访问的 URL 路径
      return {
          "url": f"/uploads/images/{new_filename}",
          "filename": new_filename
      }