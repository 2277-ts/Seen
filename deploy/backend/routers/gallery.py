from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from database import get_db
from models import User, Section, Work
from typing import Optional

router = APIRouter(prefix="/api/gallery", tags=["展馆"])


@router.get("/{user_id}")
def get_user_gallery(
        user_id: int,
        section_id: Optional[int] = None,
        db: Session = Depends(get_db),
):
    """获取某个用户的公开展馆主页"""
    user = db.query(User).filter(User.id == user_id).first()
    if not user:
        raise HTTPException(status_code=404, detail="用户不存在")

    sections = db.query(Section).filter(Section.user_id == user_id).order_by(Section.sort_order).all()

    query = db.query(Work).filter(Work.user_id == user_id)
    if section_id:
        query = query.filter(Work.section_id == section_id)
    works = query.order_by(Work.created_at.desc()).limit(50).all()

    return {
        "user": {
            "id": user.id,
            "username": user.username,
            "avatar": user.avatar,
            "bio": user.bio,
        },
        "sections": [
            {
                "id": s.id,
                "name": s.name,
                "description": s.description,
                "cover": s.cover,
            }
            for s in sections
        ],
        "works": [
            {
                "id": w.id,
                "title": w.title,
                "type": w.type,
                "description": w.description,
                "cover": w.cover,
                "images": w.images,
                "view_count": w.view_count,
                "like_count": w.like_count,
                "favorite_count": w.favorite_count,
                "comment_count": w.comment_count,
                "created_at": w.created_at.isoformat(),
            }
            for w in works
        ],
    }