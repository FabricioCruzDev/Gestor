from fastapi import FastAPI
from fastapi.exceptions import RequestValidationError

from app.api.routes import health, root, assets
from app.core.config import settings
from app.core.exceptions import AssetAlreadyExistsError, AssetNotFoundError
from app.core.exception_handlers import (
    validation_exception_handler,
    asset_already_exists_handler,
    asset_not_found_handler,
    internal_server_error_handler,
)


app = FastAPI(
    title=settings.app_name,
    description=settings.app_description,
    version=settings.app_version
)

# Exception handlers
app.add_exception_handler(
    RequestValidationError,
    validation_exception_handler,
)

app.add_exception_handler(
    AssetNotFoundError,
    asset_not_found_handler
)

app.add_exception_handler(
    AssetAlreadyExistsError,
    asset_already_exists_handler
)

app.add_exception_handler(
    Exception,
    internal_server_error_handler
)

#Routers
app.include_router(health.router)
app.include_router(root.router)
app.include_router(assets.router)