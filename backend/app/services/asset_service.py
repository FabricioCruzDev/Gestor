from sqlalchemy import select
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session

from app.models.asset import Asset
from app.models.enums import AssetType
from app.schemas.asset import AssetCreate, AssetUpdate
from app.core.exceptions import AssetAlreadyExistsError, AssetNotFoundError


# Create
def create_asset(db: Session, asset_data: AssetCreate) -> Asset:
    existing_asset = db.scalar(
        select(Asset).where(
            Asset.ticker == asset_data.ticker
        )
    )

    if existing_asset:
        raise AssetAlreadyExistsError(
            f"O ativo {asset_data.ticker} já está cadastrado."
        )

    asset = Asset(**asset_data.model_dump(mode="json"))

    try:
        db.add(asset)
        db.commit()
        db.refresh(asset)

        return asset

    except IntegrityError as exc:
        db.rollback()

        constraint_name = getattr(
            getattr(exc.orig, "diag", None),
            "constraint_name",
            ""
        )

        if "ticker" in constraint_name.lower():
            raise AssetAlreadyExistsError(
                f"O ativo {asset_data.ticker} já está cadastrado."
            ) from exc

        raise


#  Get
def get_assets(db: Session) -> list[Asset]:
    return list(
        db.scalars(
            select(Asset)
            .where(Asset.is_active.is_(True))
            .order_by(Asset.ticker)
        ).all()
    )


# Get by ID
def get_asset(db: Session, asset_id: int) -> Asset:
    asset = db.get(Asset, asset_id)

    if asset is None:
        raise AssetNotFoundError(
            f"Ativo com ID {asset_id} não encontrado."
        )

    return asset


#  Update
def update_asset(db: Session, asset_id: int, asset_data: AssetUpdate) -> Asset:
    asset = get_asset(db, asset_id)

    update_data = asset_data.model_dump(
        exclude_unset=True,
        mode="json",
    )

    if "ticker" in update_data:
        existing_asset = db.scalar(
            select(Asset).where(
                Asset.ticker == update_data["ticker"],
                Asset.id != asset_id,
            )
        )

        if existing_asset:
            raise AssetAlreadyExistsError(
                f"O ativo {update_data.ticker} já está cadastrado."                
            )

    for field, value in update_data.items():
        setattr(asset, field, value)

    try:
        db.commit()
        db.refresh(asset)

        return asset

    except IntegrityError as exc:
        db.rollback()

        raise AssetAlreadyExistsError(
            "Não foi possível atualizar: conflito com um ativo existente."
        ) from exc


# Delete
def delete_asset(db: Session, asset_id: int) -> None:
    asset = get_asset(db, asset_id)

    asset.is_active = False

    try:
        db.commit()
    except Exception:
        db.rollback()
        raise