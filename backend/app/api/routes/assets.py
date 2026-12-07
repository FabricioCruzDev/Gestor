from fastapi import APIRouter, Depends, status
from sqlalchemy.orm import Session

from app.core.database import get_db
from app.schemas.asset import AssetCreate, AssetUpdate, AssetResponse
from app.services import asset_service
from app.models.enums import AssetType

router = APIRouter(
    prefix="/assets",
    tags=["Assets"],
)


# Create
@router.post(
    "/",
    response_model=AssetResponse,
    status_code=status.HTTP_201_CREATED,
)
def create_asset(asset_data: AssetCreate, db: Session = Depends(get_db)):
    return asset_service.create_asset(db, asset_data)


@router.get("/types", response_model=list[AssetType])
def get_asset_types():
    return [asset_type.value for asset_type in AssetType]


# Get
@router.get(
    "/",
    response_model=list[AssetResponse],
)
def get_assets(db: Session = Depends(get_db)):
    return asset_service.get_assets(db)


# Get by id
@router.get(
    "/{asset_id}",
    response_model=AssetResponse,
)
def get_asset(asset_id: int, db: Session = Depends(get_db)):
    return asset_service.get_asset(db, asset_id)


# Update
@router.patch(
    "/{asset_id}",
    response_model=AssetResponse,
)
def update_asset(
    asset_id: int,
    asset_data: AssetUpdate,
    db: Session = Depends(get_db)
):
    return asset_service.update_asset(
        db,
        asset_id,
        asset_data,
    )


# Delete
@router.delete(
    "/{asset_id}",
    status_code=status.HTTP_204_NO_CONTENT,
)
def delete_asset(asset_id: int, db: Session = Depends(get_db)):
    asset_service.delete_asset(db, asset_id)

