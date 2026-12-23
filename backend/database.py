import os
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker, declarative_base

# 优先读环境变量，支持 PostgreSQL / MySQL / SQLite
# Render 部署时设置 DATABASE_URL=postgresql://...
DATABASE_URL = os.getenv("DATABASE_URL", "sqlite:///./seen.db")

# SQLite 需要 check_same_thread=False
connect_args = {}
if DATABASE_URL.startswith("sqlite"):
    connect_args["check_same_thread"] = False

engine = create_engine(DATABASE_URL, connect_args=connect_args)
SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)
Base = declarative_base()


def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()