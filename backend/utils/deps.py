from fastapi import Depends, HTTPException, status
from fastapi.security import HTTPBearer, HTTPAuthorizationCredentials
from sqlalchemy.orm import Session
from database import get_db
from utils.jwt import verify_token
from models import User

security = HTTPBearer()

def get_current_user(
      credentials: HTTPAuthorizationCredentials = Depends(security),
      db: Session = Depends(get_db),
  ) -> User:
      token = credentials.credentials
      payload = verify_token(token)
      if payload is None:
          raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="无效的token")

      username = payload.get("sub")
      if username is None:
          raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="无效的token")

      user = db.query(User).filter(User.username == username).first()
      if user is None:
          raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="用户不存在")
      return user
