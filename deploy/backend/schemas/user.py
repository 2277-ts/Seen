from pydantic import BaseModel
from datetime import datetime
from typing import Optional


class UserInfoResponse(BaseModel):
    id: int
    username: str
    avatar: str
    bio: str
    created_at: datetime

    model_config = {"from_attributes": True}


class UpdateUserRequest(BaseModel):
    avatar: Optional[str] = None
    bio: Optional[str] = None
