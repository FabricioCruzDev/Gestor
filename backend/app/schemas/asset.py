from datetime import datetime
from app.models.enums import AssetType

from pydantic import (
    BaseModel,
    ConfigDict,
    Field,
    field_validator,
    model_validator,
    )


class AssetCreate(BaseModel):
    ticker: str = Field(min_length=1, max_length=10)
    name: str = Field(min_length=1, max_length=150)
    asset_type: AssetType
    sector: str | None = Field(default=None, max_length=100)

    model_config = ConfigDict(str_strip_whitespace=True)

    @field_validator("ticker")
    @classmethod
    def normalize_ticker(cls, value: str) -> str:
        return value.upper()

class AssetUpdate(BaseModel):
    ticker: str | None = Field(default=None, min_length=1, max_length=10)
    name: str | None = Field(default=None, min_length=1, max_length=150)
    asset_type: AssetType | None = None
    sector: str | None = Field(default=None, max_length=100)
    is_active: bool | None = None

    model_config = ConfigDict(str_strip_whitespace=True)

    @field_validator("ticker")
    @classmethod
    def normalize_ticker(cls, value: str | None) -> str | None:
        return value.upper() if value else value

class AssetResponse(BaseModel):
    id: int
    ticker: str
    name: str
    asset_type: AssetType
    sector: str | None
    is_active: bool
    created_at: datetime

    model_config = ConfigDict(from_attributes=True)