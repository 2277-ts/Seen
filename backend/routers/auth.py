from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from database import get_db
from models import User
from schemas.auth import RegisterRequest, LoginRequest, AuthResponse
from utils.password import hash_password, verify_password
from utils.jwt import create_access_token

router = APIRouter(prefix='/api/auth', tags=['认证'])


@router.post('/register', response_model=AuthResponse)
def register(req: RegisterRequest, db: Session = Depends(get_db)):
      existing = db.query(User).filter(User.username == req.username).first()
      if existing:
          raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="用户名已存在")

      user = User(username=req.username, password_hash=hash_password(req.password))
      db.add(user)
      db.commit()
      db.refresh(user)

      token = create_access_token({"sub": user.username, "id": user.id})
      return AuthResponse(access_token=token, username=user.username, user_id=user.id)


@router.post('/login', response_model=AuthResponse)
def login(req: LoginRequest, db: Session = Depends(get_db)):
      user = db.query(User).filter(User.username == req.username).first()
      if not user or not verify_password(req.password, user.password_hash):
          raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="用户名或密码错误")

      token = create_access_token({"sub": user.username, "id": user.id})
      return AuthResponse(access_token=token, username=user.username, user_id=user.id)