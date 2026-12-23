from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from datetime import date
from typing import List, Optional
from schemas.work import CreateWorkRequest, WorkResponse, UpdateWorkRequest, WorkListItem, PaginatedWorkList
from database import get_db
from models import Work, VisitLog, User
from schemas.work import CreateWorkRequest, WorkResponse, UpdateWorkRequest, WorkListItem, PaginatedWorkList
from utils.deps import get_current_user

router = APIRouter(prefix="/api/work", tags=["作品"])


@router.post("", response_model=WorkResponse, status_code=status.HTTP_201_CREATED)
def create_work(
    req: CreateWorkRequest,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user),
):
    work_data = {
        "user_id": current_user.id,
        "type": req.type,
        "title": req.title,
        "description": req.description,
        "content": req.content,
        "images": req.images,
        "cover": req.cover,
    }
    if req.section_id is not None:
        work_data["section_id"] = req.section_id
    work = Work(**work_data)
    db.add(work)
    db.commit()
    db.refresh(work)
    return work


@router.get("/{work_id}", response_model=WorkResponse)
def get_work(
      work_id: int,
      db: Session = Depends(get_db),
  ):
      work = db.query(Work).filter(Work.id == work_id).first()
      if not work:
          raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="作品不存在")

      # 访问量 +1
      work.view_count += 1

      # 记录访问日志（每日一条）
      today = date.today()
      log = db.query(VisitLog).filter(
          VisitLog.user_id == work.user_id,
          VisitLog.visit_date == today,
      ).first()
      if log:
          log.count += 1
      else:
          db.add(VisitLog(
              user_id=work.user_id,
              visitor_id=None,
              visit_date=today,
              count=1,
          ))

      db.commit()
      return work


@router.get("", response_model=PaginatedWorkList)
def list_my_works(
    page: int = 1,
    page_size: int = 20,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user),
):
    """获取当前用户的作品列表（分页）"""
    query = db.query(Work).filter(Work.user_id == current_user.id).order_by(Work.created_at.desc())
    total = query.count()
    works = query.offset((page - 1) * page_size).limit(page_size).all()
    return PaginatedWorkList(total=total, works=works)


@router.put("/{work_id}", response_model=WorkResponse)
def update_work(
    work_id: int,
    req: UpdateWorkRequest,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user),
):
    work = db.query(Work).filter(Work.id == work_id).first()
    if not work:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="作品不存在")
    if work.user_id != current_user.id:
        raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="只能编辑自己的作品")

    update_data = req.model_dump(exclude_unset=True)
    for field, value in update_data.items():
        setattr(work, field, value)
    db.commit()
    db.refresh(work)
    return work


@router.delete("/{work_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_work(
    work_id: int,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user),
):
    work = db.query(Work).filter(Work.id == work_id).first()
    if not work:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="作品不存在")
    if work.user_id != current_user.id:
        raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="只能删除自己的作品")
    db.delete(work)
    db.commit()
