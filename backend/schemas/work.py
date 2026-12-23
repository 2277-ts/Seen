from pydantic import BaseModel
from datetime import datetime
from typing import Optional, List


class CreateWorkRequest(BaseModel):
    section_id: Optional[int] = None
    type: str  # "image" 或 "text"
    title: str
    description: Optional[str] = ""
    content: Optional[str] = ""
    images: Optional[str] = ""
    cover: Optional[str] = ""


class CreateWorkRequest(BaseModel):
    section_id: Optional[int] = None
    type: str  # "image" 或 "text"
    title: str
    description: Optional[str] = ""
    content: Optional[str] = ""
    images: Optional[str] = ""
    cover: Optional[str] = ""


class UpdateWorkRequest(BaseModel):
    section_id: Optional[int] = None
    title: Optional[str] = None
    description: Optional[str] = None
    content: Optional[str] = None
    images: Optional[str] = None
    cover: Optional[str] = None


class WorkResponse(BaseModel):
    id: int
    user_id: int
    section_id: Optional[int] = None
    type: str
    title: str
    description: str
    content: str
    images: str
    cover: str
    view_count: int
    like_count: int
    favorite_count: int
    comment_count: int
    created_at: datetime

    model_config = {"from_attributes": True}


class WorkListItem(BaseModel):
    id: int
    section_id: Optional[int] = None
    type: str
    title: str
    description: str
    cover: str
    images: str
    view_count: int
    like_count: int
    favorite_count: int
    comment_count: int
    created_at: datetime

    model_config = {"from_attributes": True}


class PaginatedWorkList(BaseModel):
    total: int
    works: List[WorkListItem]


class PaginatedWorksResponse(BaseModel):
    total: int
    items: List[WorkResponse]
