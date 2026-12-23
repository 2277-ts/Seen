from pydantic import BaseModel
from datetime import datetime
from typing import Optional, List


class LikeResponse(BaseModel):
    is_liked: bool
    like_count: int


class CommentCreateRequest(BaseModel):
    content: str


class CommentResponse(BaseModel):
    id: int
    user_id: int
    work_id: int
    content: str
    created_at: datetime
    username: str  # 前端需要显示评论者名字
    avatar: str

    model_config = {"from_attributes": True}


class CommentListResponse(BaseModel):
    total: int
    comments: List[CommentResponse]


class FavoriteResponse(BaseModel):
    is_favorited: bool
    favorite_count: int


class WorkFavoriteItem(BaseModel):
    id: int
    work_id: int
    title: str
    cover: str
    created_at: datetime

    model_config = {"from_attributes": True}