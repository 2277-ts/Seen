from datetime import date, timedelta
from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session
from sqlalchemy import func
from database import get_db
from models import Work, VisitLog, Like, Favorite, Comment
from utils.deps import get_current_user
from models import User

router = APIRouter(prefix="/api/dashboard", tags=["数据看板"])


@router.get("/stats")
def get_stats(
        db: Session = Depends(get_db),
        current_user: User = Depends(get_current_user),
):
    work_count = db.query(Work).filter(Work.user_id == current_user.id).count()

    total_likes = (
                      db.query(func.sum(Work.like_count))
                      .filter(Work.user_id == current_user.id)
                      .scalar()
                  ) or 0

    total_favorites = (
                          db.query(func.sum(Work.favorite_count))
                          .filter(Work.user_id == current_user.id)
                          .scalar()
                      ) or 0

    total_comments = (
                         db.query(func.sum(Work.comment_count))
                         .filter(Work.user_id == current_user.id)
                         .scalar()
                     ) or 0

    total_views = (
                      db.query(func.sum(Work.view_count))
                      .filter(Work.user_id == current_user.id)
                      .scalar()
                  ) or 0

    return {
        "work_count": work_count,
        "total_likes": int(total_likes),
        "total_favorites": int(total_favorites),
        "total_comments": int(total_comments),
        "total_views": int(total_views),
    }


@router.get("/trend")
def get_visit_trend(
        days: int = 7,
        db: Session = Depends(get_db),
        current_user: User = Depends(get_current_user),
):
    start_date = date.today() - timedelta(days=days - 1)

    records = (
        db.query(VisitLog.visit_date, func.sum(VisitLog.count).label("total"))
        .filter(
            VisitLog.user_id == current_user.id,
            VisitLog.visit_date >= start_date,
        )
        .group_by(VisitLog.visit_date)
        .order_by(VisitLog.visit_date)
        .all()
    )

    record_map = {r.visit_date: int(r.total) for r in records}

    trend = []
    for i in range(days):
        d = start_date + timedelta(days=i)
        trend.append({
            "date": d.isoformat(),
            "count": record_map.get(d, 0),
        })

    return {"trend": trend}


@router.get("/hot-works")
def get_hot_works(
        top_n: int = 10,
        db: Session = Depends(get_db),
        current_user: User = Depends(get_current_user),
):
    works = (
        db.query(Work)
        .filter(Work.user_id == current_user.id)
        .order_by(Work.view_count.desc())
        .limit(top_n)
        .all()
    )

    return [
        {
            "id": w.id,
            "title": w.title,
            "type": w.type,
            "view_count": w.view_count,
            "like_count": w.like_count,
            "favorite_count": w.favorite_count,
            "comment_count": w.comment_count,
            "cover": w.cover,
            "created_at": w.created_at.isoformat(),
        }
        for w in works
    ]


@router.get("/public/hot-works")
def get_public_hot_works(
        top_n: int = 12,
        db: Session = Depends(get_db),
):
    """公开接口：获取全站热门作品（不需要登录）"""
    works = (
        db.query(Work)
        .order_by(Work.view_count.desc())
        .limit(top_n)
        .all()
    )

    return [
        {
            "id": w.id,
            "title": w.title,
            "type": w.type,
            "view_count": w.view_count,
            "like_count": w.like_count,
            "favorite_count": w.favorite_count,
            "cover": w.cover,
            "created_at": w.created_at.isoformat(),
        }
        for w in works
    ]


@router.get("/public/ranking")
def get_public_ranking(
    period: str = "week",
    top_n: int = 20,
    db: Session = Depends(get_db),
):
    today = date.today()
    if period == "week":
        start_date = today - timedelta(days=today.weekday())
    elif period == "month":
        start_date = today.replace(day=1)
    else:
        start_date = today - timedelta(days=7)

    works = (
        db.query(Work)
        .order_by(Work.view_count.desc())
        .limit(top_n)
        .all()
    )

    return [
        {
            "rank": i + 1,
            "id": w.id,
            "title": w.title,
            "type": w.type,
            "view_count": w.view_count,
            "like_count": w.like_count,
            "favorite_count": w.favorite_count,
            "cover": w.cover,
        }
        for i, w in enumerate(works)
    ]