from sqlalchemy import Column, Integer, ForeignKey, DateTime
from sqlalchemy.sql import func
from database import Base

class Favorite(Base):
      __tablename__ = "favorites"

      id = Column(Integer, primary_key=True, index=True)
      user_id = Column(Integer, ForeignKey("users.id"), nullable=False)
      work_id = Column(Integer, ForeignKey("works.id"), nullable=False)
      created_at = Column(DateTime, server_default=func.now())