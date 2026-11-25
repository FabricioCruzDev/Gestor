"""add_crypto_asset_type

Revision ID: 0621c7140fe4
Revises: 3e0e1938940c
Create Date: 2026-11-25 18:45:24.736627

"""
from typing import Sequence, Union

from alembic import op
import sqlalchemy as sa


# revision identifiers, used by Alembic.
revision: str = '0621c7140fe4'
down_revision: Union[str, Sequence[str], None] = '3e0e1938940c'
branch_labels: Union[str, Sequence[str], None] = None
depends_on: Union[str, Sequence[str], None] = None


def upgrade() -> None:
    """Upgrade schema."""
    op.drop_constraint(
        "ck_assets_asset_type",
        "assets",
        type_="check"
    )

    op.create_check_constraint(
        "ck_assets_asset_type",
        "assets",
        "asset_type IN ('ACAO', 'FII', 'ETF', 'CRYPTO')"
    )


def downgrade() -> None:
    """Downgrade schema."""
    op.drop_constraint(
        "ck_assets_asset_type",
        "assets",
        type_="check"
    )

    op.create_check_constraint(
        "ck_assets_asset_type",
        "assets",
        "asset_type IN ('ACAO', 'FII', 'ETF')"
    )
