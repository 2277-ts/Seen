from sqlalchemy import Column, Integer, Text, ForeignKey, DateTime
from sqlalchemy.sql import func
from database import Base

class Comment(Base):
      __tablename__ = "comments"

      id = Column(Integer, primary_key=True, index=True)
      user_id = Column(Integer, ForeignKey("users.id"), nullable=False)
      work_id = Column(Integer, ForeignKey("works.id"), nullable=False)
      content = Column(Text, nullable=False)
      created_at = Column(DateTime, server_default=func.now())