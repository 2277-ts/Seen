from fastapi import APIRouter

router = APIRouter(prefix='/api/interaction', tags=['互动'])

from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from database import get_db
from models import Like, Comment, Favorite, Work, User
from schemas.interaction import (
      LikeResponse,
      CommentCreateRequest,
      CommentListResponse,
      CommentResponse,
      FavoriteResponse,
  )
from schemas.work import WorkResponse
from utils.deps import get_current_user
from typing import List

router = APIRouter(prefix='/api/interaction', tags=['互动'])




@router.post("/like/{work_id}", response_model=LikeResponse)
def toggle_like(
      work_id: int,
      db: Session = Depends(get_db),
      current_user: User = Depends(get_current_user),
  ):
      work = db.query(Work).filter(Work.id == work_id).first()
      if not work:
          raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="作品不存在")

      existing = db.query(Like).filter(
          Like.user_id == current_user.id, Like.work_id == work_id
      ).first()

      if existing:
          db.delete(existing)
          work.like_count = max(0, work.like_count - 1)
          db.commit()
          return LikeResponse(is_liked=False, like_count=work.like_count)
      else:
          db.add(Like(user_id=current_user.id, work_id=work_id))
          work.like_count += 1
          db.commit()
          return LikeResponse(is_liked=True, like_count=work.like_count)


@router.get("/like/{work_id}", response_model=LikeResponse)
def get_like_status(
      work_id: int,
      db: Session = Depends(get_db),
      current_user: User = Depends(get_current_user),
  ):
      work = db.query(Work).filter(Work.id == work_id).first()
      if not work:
          raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="作品不存在")

      existing = db.query(Like).filter(
          Like.user_id == current_user.id, Like.work_id == work_id
      ).first()

      return LikeResponse(is_liked=existing is not None, like_count=work.like_count)


  # ========== 评论 ==========

@router.post("/comment/{work_id}", response_model=CommentResponse)
def create_comment(
      work_id: int,
      req: CommentCreateRequest,
      db: Session = Depends(get_db),
      current_user: User = Depends(get_current_user),
  ):
      work = db.query(Work).filter(Work.id == work_id).first()
      if not work:
          raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="作品不存在")
      if not req.content.strip():
          raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="评论内容不能为空")

      comment = Comment(user_id=current_user.id, work_id=work_id, content=req.content)
      db.add(comment)
      work.comment_count += 1
      db.commit()
      db.refresh(comment)

      return CommentResponse(
          id=comment.id,
          user_id=comment.user_id,
          work_id=comment.work_id,
          content=comment.content,
          created_at=comment.created_at,
          username=current_user.username,
          avatar=current_user.avatar,
      )


@router.get("/comment/{work_id}")
def get_comments(
      work_id: int,
      page: int = 1,
      page_size: int = 20,
      db: Session = Depends(get_db),
  ):
      work = db.query(Work).filter(Work.id == work_id).first()
      if not work:
          raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="作品不存在")

      total = db.query(Comment).filter(Comment.work_id == work_id).count()
      comments = (
          db.query(Comment)
          .filter(Comment.work_id == work_id)
          .order_by(Comment.created_at.desc())
          .offset((page - 1) * page_size)
          .limit(page_size)
          .all()
      )

      result = []
      for c in comments:
          user = db.query(User).filter(User.id == c.user_id).first()
          result.append(CommentResponse(
              id=c.id,
              user_id=c.user_id,
              work_id=c.work_id,
              content=c.content,
              created_at=c.created_at,
              username=user.username if user else "已注销",
              avatar=user.avatar if user else "",
          ))

      return {"total": total, "comments": result}


@router.delete("/comment/{comment_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_comment(
      comment_id: int,
      db: Session = Depends(get_db),
      current_user: User = Depends(get_current_user),
  ):
      comment = db.query(Comment).filter(Comment.id == comment_id).first()
      if not comment:
          raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="评论不存在")
      if comment.user_id != current_user.id:
          raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="只能删除自己的评论")

      work = db.query(Work).filter(Work.id == comment.work_id).first()
      if work:
          work.comment_count = max(0, work.comment_count - 1)

      db.delete(comment)
      db.commit()


  # ========== 收藏 ==========

@router.post("/favorite/{work_id}", response_model=FavoriteResponse)
def toggle_favorite(
      work_id: int,
      db: Session = Depends(get_db),
      current_user: User = Depends(get_current_user),
  ):
      work = db.query(Work).filter(Work.id == work_id).first()
      if not work:
          raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="作品不存在")

      existing = db.query(Favorite).filter(
          Favorite.user_id == current_user.id, Favorite.work_id == work_id
      ).first()

      if existing:
          db.delete(existing)
          work.favorite_count = max(0, work.favorite_count - 1)
          db.commit()
          return FavoriteResponse(is_favorited=False, favorite_count=work.favorite_count)
      else:
          db.add(Favorite(user_id=current_user.id, work_id=work_id))
          work.favorite_count += 1
          db.commit()
          return FavoriteResponse(is_favorited=True, favorite_count=work.favorite_count)


@router.get("/favorite/{work_id}", response_model=FavoriteResponse)
def get_favorite_status(
    work_id: int,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user),
):
    work = db.query(Work).filter(Work.id == work_id).first()
    if not work:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="作品不存在")

    existing = db.query(Favorite).filter(
        Favorite.user_id == current_user.id, Favorite.work_id == work_id
    ).first()

    return FavoriteResponse(is_favorited=existing is not None, favorite_count=work.favorite_count)


@router.get("/favorite")
def get_my_favorites(
      page: int = 1,
      page_size: int = 50,
      db: Session = Depends(get_db),
      current_user: User = Depends(get_current_user),
  ):
      query = db.query(Favorite).filter(Favorite.user_id == current_user.id).order_by(Favorite.created_at.desc())
      total = query.count()
      favorites = query.offset((page - 1) * page_size).limit(page_size).all()

      result = []
      for fav in favorites:
          work = db.query(Work).filter(Work.id == fav.work_id).first()
          if work:
              result.append(work)

      return {"total": total, "items": result}

