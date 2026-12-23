from sqlalchemy import Column, Integer, Date, ForeignKey
from database import Base

class VisitLog(Base):
      __tablename__ = "visit_logs"

      id = Column(Integer, primary_key=True, index=True)
      user_id = Column(Integer, ForeignKey("users.id"), nullable=False)  # 被访问的展馆主人
      visitor_id = Column(Integer, ForeignKey("users.id"), nullable=True)  # 访问者，未登录为 NULL
      visit_date = Column(Date, nullable=False)
      count = Column(Integer, default=1)