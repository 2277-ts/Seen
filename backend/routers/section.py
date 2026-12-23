from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from database import get_db
from models import Section
from schemas.section import CreateSectionRequest, UpdateSectionRequest, SectionResponse
from utils.deps import get_current_user
from models import User
from typing import List

router = APIRouter(prefix="/api/section", tags=["分区"])


@router.post("", response_model=SectionResponse, status_code=status.HTTP_201_CREATED)
def create_section(
    req: CreateSectionRequest,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user),
):
    section = Section(
        user_id=current_user.id,
        name=req.name,
        description=req.description,
        cover=req.cover,
        sort_order=req.sort_order,
    )
    db.add(section)
    db.commit()
    db.refresh(section)
    return section


@router.get("/my", response_model=List[SectionResponse])
def get_my_sections(
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user),
):
    sections = db.query(Section).filter(Section.user_id == current_user.id).order_by(Section.sort_order).all()
    return sections


@router.put("/{section_id}", response_model=SectionResponse)
def update_section(
    section_id: int,
    req: UpdateSectionRequest,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user),
):
    section = db.query(Section).filter(Section.id == section_id).first()
    if not section:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="分区不存在")
    if section.user_id != current_user.id:
        raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="只能修改自己的分区")

    if req.name is not None:
        section.name = req.name
    if req.description is not None:
        section.description = req.description
    if req.cover is not None:
        section.cover = req.cover
    if req.sort_order is not None:
        section.sort_order = req.sort_order
    db.commit()
    db.refresh(section)
    return section


@router.delete("/{section_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_section(
    section_id: int,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user),
):
    section = db.query(Section).filter(Section.id == section_id).first()
    if not section:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="分区不存在")
    if section.user_id != current_user.id:
        raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="只能删除自己的分区")
    db.delete(section)
    db.commit()
