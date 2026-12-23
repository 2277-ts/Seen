from sqlalchemy import Column,Integer,String,Text,ForeignKey,DateTime
from sqlalchemy.sql import func
from database import Base

class Work(Base):
    __tablename__ = 'works'

    id = Column(Integer,primary_key=True,index=True)
    user_id = Column(Integer,ForeignKey("users.id"),nullable=True)
    section_id = Column(Integer,ForeignKey('sections.id'),nullable=True)
    type = Column(String(20),nullable=False)
    title = Column(String(200),nullable=False)
    description = Column(Text, default="")
    content = Column(Text, default="")  # 文字作品的正文
    images = Column(Text, default="")  # 图片作品的多张图，用逗号分隔路径
    cover = Column(String(255), default="")
    view_count = Column(Integer, default=0)
    like_count = Column(Integer, default=0)
    favorite_count = Column(Integer, default=0)
    comment_count = Column(Integer, default=0)
    created_at = Column(DateTime, server_default=func.now())
