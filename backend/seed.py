"""初始化演示数据 — 部署时自动运行"""
import os
import shutil
import sys

# 确保能找到 backend 下的模块
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from sqlalchemy import text
from database import engine, Base, SessionLocal
from utils.password import hash_password
from models import User, Section, Work, Comment, Like, Favorite

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
UPLOAD_IMG_DIR = os.path.join(BASE_DIR, "uploads", "images")
SEED_DIR = os.path.join(BASE_DIR, "seed_images")

# 建表
Base.metadata.create_all(bind=engine)

db = SessionLocal()

# 检查是否已有数据，避免重复插入
existing = db.execute(text("SELECT COUNT(*) FROM users")).scalar()
if existing and existing > 0:
    print("数据库已有数据，跳过 seed")
    db.close()
    raise SystemExit(0)

# ===== 演示图片 =====
os.makedirs(UPLOAD_IMG_DIR, exist_ok=True)
img = {}
for i in range(1, 5):
    name = f"seed-{i}.jpg"
    src = os.path.join(SEED_DIR, name)
    dst = os.path.join(UPLOAD_IMG_DIR, name)
    if os.path.exists(src):
        shutil.copyfile(src, dst)
    img[i] = f"/uploads/images/{name}"

# ===== 用户 =====
admin = User(
    username="twocreate",
    password_hash=hash_password("twocreate123"),
    bio="写代码，也剪片子 · 个人展馆",
)
artist = User(
    username="demo_artist",
    password_hash=hash_password("demo123"),
    bio="热爱艺术与设计",
)
db.add_all([admin, artist])
db.commit()

# ===== 分区 =====
sections = [
    Section(user_id=admin.id, name="插画", description="数字插画与风格练习", sort_order=1),
    Section(user_id=admin.id, name="设计", description="视觉与合成尝试", sort_order=2),
    Section(user_id=admin.id, name="摄影", description="记录生活里的光影", sort_order=3),
]
db.add_all(sections)
db.commit()

# ===== 作品 =====
works = [
    Work(
        user_id=admin.id, section_id=sections[0].id, type="image",
        title="暗夜流光",
        description="数字插画练习：人物与光线的交错。",
        images=img[1], cover=img[1],
        view_count=128, like_count=23, comment_count=1,
    ),
    Work(
        user_id=admin.id, section_id=sections[0].id, type="image",
        title="天鹅湖畔",
        description="用画面留住一个安静的下午。",
        images=img[2], cover=img[2],
        view_count=210, like_count=42, comment_count=1,
    ),
    Work(
        user_id=admin.id, section_id=sections[1].id, type="image",
        title="墨龙",
        description="纹身与水墨质感的合成尝试。",
        images=img[3], cover=img[3],
        view_count=97, like_count=15, comment_count=0,
    ),
    Work(
        user_id=admin.id, section_id=sections[0].id, type="image",
        title="童趣",
        description="一组治愈系的儿童插画。",
        images=img[4], cover=img[4],
        view_count=67, like_count=11, comment_count=1,
    ),
]
db.add_all(works)
db.commit()

# ===== 互动数据 =====
comments = [
    Comment(user_id=artist.id, work_id=works[0].id, content="这张画好有感觉！"),
    Comment(user_id=artist.id, work_id=works[1].id, content="光影处理得真好"),
    Comment(user_id=artist.id, work_id=works[3].id, content="很治愈的画面"),
]
db.add_all(comments)
db.commit()

likes = [Like(user_id=artist.id, work_id=w.id) for w in works]
db.add_all(likes)
db.commit()

favorites = [
    Favorite(user_id=artist.id, work_id=works[0].id),
    Favorite(user_id=artist.id, work_id=works[1].id),
]
db.add_all(favorites)
db.commit()

print("Seen 演示数据初始化完成")
print("  演示账号: twocreate / twocreate123")
print("  演示账号: demo_artist / demo123")
db.close()
