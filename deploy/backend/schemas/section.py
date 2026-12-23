from pydantic import BaseModel
from datetime import datetime
from typing import Optional


class CreateSectionRequest(BaseModel):
    name: str
    description: Optional[str] = ""
    cover: Optional[str] = ""
    sort_order: Optional[int] = 0


class UpdateSectionRequest(BaseModel):
    name: Optional[str] = None
    description: Optional[str] = None
    cover: Optional[str] = None
    sort_order: Optional[int] = None


class SectionResponse(BaseModel):
    id: int
    user_id: int
    name: str
    description: str
    cover: str
    sort_order: int
    created_at: datetime

    model_config = {"from_attributes": True}
