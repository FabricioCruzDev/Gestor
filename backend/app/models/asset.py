from datetime import datetime

from sqlalchemy import CheckConstraint, Boolean, DateTime, Integer, String, func
from sqlalchemy.orm import Mapped, mapped_column

from app.core.database import Base
from app.models.enums import AssetType

class Asset(Base):
    __tablename__ = "assets"

    __table_args__ = (
        CheckConstraint(
            f"asset_type IN ({' ,'.join(repr(asset.value) for asset in AssetType)})",
            name="ck_assets_asset_type"
        ),
    )

    id: Mapped[int] = mapped_column(
        Integer,
        primary_key=True,
        index=True
    )

    ticker: Mapped[str] = mapped_column(
        String(10),
        unique=True,
        index=True
    )

    name: Mapped[str] = mapped_column(
        String(150),
        nullable=False
    )

    asset_type: Mapped[str] = mapped_column(
        String(10),
        nullable=False
    )

    sector: Mapped[str] = mapped_column(
        String(100),
        nullable=True
    )

    is_active: Mapped[bool] = mapped_column(
        Boolean,
        default=True,
        nullable=False
    )

    created_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        server_default=func.now(),
        nullable=False
    )