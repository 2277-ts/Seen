import os

  # 项目根目录
BASE_DIR = os.path.dirname(os.path.abspath(__file__))

  # 上传文件存放目录
UPLOAD_DIR = os.path.join(BASE_DIR, "uploads")
  # 确保目录存在
os.makedirs(UPLOAD_DIR, exist_ok=True)
os.makedirs(os.path.join(UPLOAD_DIR, "images"), exist_ok=True)
os.makedirs(os.path.join(UPLOAD_DIR, "avatars"), exist_ok=True)