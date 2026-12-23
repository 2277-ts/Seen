from sqlalchemy import Column,Integer,String,Text,ForeignKey,DateTime
from sqlalchemy.sql import func
from database import Base
class Section(Base):
    __tablename__ = 'sections'
    id = Column(Integer,primary_key=True,index=True)
    user_id = Column(Integer,ForeignKey('users.id'))
    name = Column(String(100),nullable=False)
    description = Column(Text,default='')
    cover = Column(String(255),default='')
    sort_order = Column(Integer,default=0)
    created_at = Column(DateTime,server_default=func.now())