from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session
from database import get_db
from models import User
from schemas.user import UserInfoResponse, UpdateUserRequest
from utils.deps import get_current_user

router = APIRouter(prefix="/api/user", tags=["用户"])


@router.get("/me", response_model=UserInfoResponse)
def get_my_info(current_user: User = Depends(get_current_user)):
    return current_user


@router.put("/me", response_model=UserInfoResponse)
def update_my_info(
    req: UpdateUserRequest,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user),
):
    if req.avatar is not None:
        current_user.avatar = req.avatar
    if req.bio is not None:
        current_user.bio = req.bio
    db.commit()
    db.refresh(current_user)
    return current_user
